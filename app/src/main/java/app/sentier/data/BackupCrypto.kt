/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import app.sentier.domain.tr
import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.text.Normalizer
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** Coût du calcul de la clé (Argon2id). Écrit dans chaque fichier : il pourra augmenter sans rendre les anciens illisibles. */
data class KdfParams(val memoryKib: Int, val iterations: Int, val parallelism: Int) {
    /** Bornes de lecture : un fichier piégé ne doit pas pouvoir épuiser la mémoire du téléphone. */
    val isAcceptable: Boolean
        get() = memoryKib in 8..131_072 && iterations in 1..10 && parallelism in 1..4 && memoryKib >= 8 * parallelism

    companion object {
        /** Au-dessus du minimum de l'OWASP (46 Mio et 1 passe, ou 19 Mio et 2 passes). */
        val DEFAULT = KdfParams(memoryKib = 47_104, iterations = 3, parallelism = 1)
    }
}

/** La clé calculée depuis le mot de passe, avec ce qu'il faut pour la recalculer (sel et coût, non secrets). */
class BackupKey(val bytes: ByteArray, val salt: ByteArray, val params: KdfParams)

/**
 * Chiffrement des sauvegardes, avec des briques reconnues : Argon2id (Bouncy Castle) pour tirer une clé
 * du mot de passe, puis AES-256-GCM (Android). GCM détecte toute modification du fichier.
 *
 * Format, version 1 (entiers en gros-boutiste) :
 *
 *     "DEFIJOUR" | version (1 octet) | mémoire en Kio (4) | passes (4) | parallélisme (4) | sel (16) | nonce (12) | données
 *
 * Les données sont le JSON compressé (gzip) puis chiffré, suivi de l'étiquette GCM de 16 octets.
 * L'en-tête entier est authentifié : le changer rend le fichier illisible.
 */
object BackupCrypto {
    const val VERSION = 1
    const val MIN_PASSWORD = 12
    private val MAGIC = "DEFIJOUR".toByteArray(Charsets.US_ASCII)
    private const val SALT = 16
    private const val NONCE = 12
    private const val TAG = 16
    private const val KEY = 32
    private val HEADER = MAGIC.size + 1 + 3 * 4 + SALT + NONCE
    private val random = SecureRandom()

    /** Vrai si le fichier commence comme une sauvegarde chiffrée de Défi du Jour. */
    fun isEncrypted(file: ByteArray): Boolean =
        file.size >= MAGIC.size && file.copyOf(MAGIC.size).contentEquals(MAGIC)

    /** Assez long, tapé deux fois à l'identique, et noté quelque part. */
    fun canUse(password: String, again: String, saved: Boolean): Boolean =
        password.length >= MIN_PASSWORD && again == password && saved

    /** Calcule une clé neuve, avec un sel aléatoire. Volontairement lent : à appeler hors de l'écran. */
    fun newKey(password: String, params: KdfParams = KdfParams.DEFAULT): BackupKey {
        val salt = ByteArray(SALT).also(random::nextBytes)
        return BackupKey(derive(password, salt, params), salt, params)
    }

    fun encrypt(text: String, key: BackupKey): ByteArray {
        // Un nonce neuf à chaque fichier : la même clé ne sert jamais deux fois avec le même.
        val nonce = ByteArray(NONCE).also(random::nextBytes)
        val header = ByteBuffer.allocate(HEADER)
            .put(MAGIC).put(VERSION.toByte())
            .putInt(key.params.memoryKib).putInt(key.params.iterations).putInt(key.params.parallelism)
            .put(key.salt).put(nonce)
            .array()
        val zipped = ByteArrayOutputStream().also { out ->
            GZIPOutputStream(out).use { it.write(text.toByteArray(Charsets.UTF_8)) }
        }.toByteArray()
        return header + cipher(Cipher.ENCRYPT_MODE, key.bytes, nonce, header).doFinal(zipped)
    }

    /** Déchiffre et vérifie, sans rien modifier dans l'appli. */
    fun decrypt(file: ByteArray, password: String): String {
        if (!isEncrypted(file)) throw BackupException(tr("Ce fichier n'est pas une sauvegarde de Défi du Jour.", "This file is not a Défi du Jour backup."))
        val damaged = tr("Ce fichier est abîmé ou incomplet : rien n'a été modifié.", "This file is damaged or incomplete: nothing was changed.")
        if (file.size <= MAGIC.size) throw BackupException(damaged)
        val version = file[MAGIC.size].toInt() and 0xFF
        if (version > VERSION) throw BackupException(tr("Cette sauvegarde vient d'une version plus récente de Défi du Jour. Mets l'appli à jour, puis réessaie.", "This backup comes from a newer version of Défi du Jour. Update the app, then try again."))
        if (version != VERSION || file.size < HEADER + TAG) throw BackupException(damaged)

        val buffer = ByteBuffer.wrap(file, MAGIC.size + 1, HEADER - MAGIC.size - 1)
        val params = KdfParams(buffer.getInt(), buffer.getInt(), buffer.getInt())
        if (!params.isAcceptable) throw BackupException(damaged)
        val salt = ByteArray(SALT).also { buffer.get(it) }
        val nonce = ByteArray(NONCE).also { buffer.get(it) }
        val zipped = try {
            cipher(Cipher.DECRYPT_MODE, derive(password, salt, params), nonce, file.copyOf(HEADER))
                .doFinal(file, HEADER, file.size - HEADER)
        } catch (e: GeneralSecurityException) {
            // GCM ne permet pas de distinguer les deux cas.
            throw BackupException(tr("Mot de passe faux, ou fichier abîmé. Rien n'a été modifié.", "Wrong password, or damaged file. Nothing was changed."))
        }
        return try {
            unzip(zipped)
        } catch (e: IOException) {
            throw BackupException(damaged)
        }
    }

    private fun derive(password: String, salt: ByteArray, params: KdfParams): ByteArray {
        // Forme normalisée : « é » donne la même clé quel que soit le clavier.
        val secret = Normalizer.normalize(password, Normalizer.Form.NFC).toByteArray(Charsets.UTF_8)
        val generator = Argon2BytesGenerator()
        generator.init(
            Argon2Parameters.Builder(Argon2Parameters.ARGON2_id)
                .withVersion(Argon2Parameters.ARGON2_VERSION_13)
                .withMemoryAsKB(params.memoryKib)
                .withIterations(params.iterations)
                .withParallelism(params.parallelism)
                .withSalt(salt)
                .build(),
        )
        return ByteArray(KEY).also {
            generator.generateBytes(secret, it)
            secret.fill(0)
        }
    }

    private fun cipher(mode: Int, key: ByteArray, nonce: ByteArray, header: ByteArray): Cipher =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG * 8, nonce))
            updateAAD(header)
        }

    private fun unzip(zipped: ByteArray): String {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        GZIPInputStream(ByteArrayInputStream(zipped)).use { input ->
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                if (out.size() > BackupRepository.MAX_CHARS) throw IOException("trop gros")
            }
        }
        return out.toString("UTF-8")
    }
}

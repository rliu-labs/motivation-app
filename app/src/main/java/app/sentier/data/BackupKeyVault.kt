/*
 * Sentier — appli de motivation personnelle.
 * Copyright (C) 2026 Les auteurs de Sentier
 * Licence GPL-3.0 ou ultérieure, voir le fichier LICENSE.
 */
package app.sentier.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.nio.ByteBuffer
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Protège quelques octets avec une clé qui ne quitte pas le téléphone. */
interface KeyWrapper {
    fun wrap(secret: ByteArray): ByteArray
    fun unwrap(wrapped: ByteArray): ByteArray
}

/** Clé AES créée dans Android Keystore, impossible à en extraire. */
class AndroidKeyWrapper : KeyWrapper {
    override fun wrap(secret: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(MODE).apply { init(Cipher.ENCRYPT_MODE, find() ?: create()) }
        return cipher.iv + cipher.doFinal(secret)
    }

    override fun unwrap(wrapped: ByteArray): ByteArray {
        val key = find() ?: throw IllegalStateException("clé absente")
        val cipher = Cipher.getInstance(MODE).apply { init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, wrapped, 0, IV)) }
        return cipher.doFinal(wrapped, IV, wrapped.size - IV)
    }

    private fun find(): SecretKey? = KeyStore.getInstance(STORE).apply { load(null) }.getKey(ALIAS, null) as? SecretKey

    // Pas de déverrouillage exigé : la copie se fait la nuit, téléphone verrouillé.
    private fun create(): SecretKey = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE).apply {
        init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
    }.generateKey()

    private companion object {
        const val STORE = "AndroidKeyStore"
        const val ALIAS = "sauvegarde"
        const val MODE = "AES/GCM/NoPadding"
        const val IV = 12
    }
}

/**
 * Garde de quoi faire la copie de nuit sans redemander le mot de passe : la clé calculée, enveloppée par
 * Android Keystore. Le mot de passe lui-même n'est jamais enregistré. Le fichier est rangé dans
 * noBackupFilesDir : Android ne le copie ni vers Google, ni vers un autre téléphone.
 */
class BackupKeyVault(context: Context, private val wrapper: KeyWrapper = AndroidKeyWrapper()) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "cle-sauvegarde"))

    val exists: Boolean get() = file.baseFile.exists()

    fun save(key: BackupKey) {
        val wrapped = wrapper.wrap(key.bytes)
        val data = ByteBuffer.allocate(3 * 4 + SALT + wrapped.size)
            .putInt(key.params.memoryKib).putInt(key.params.iterations).putInt(key.params.parallelism)
            .put(key.salt).put(wrapped)
            .array()
        val out = file.startWrite()
        try {
            out.write(data)
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
    }

    /** La clé, ou null s'il n'y en a pas ou si ce téléphone ne peut plus l'ouvrir. */
    fun load(): BackupKey? = runCatching {
        val buffer = ByteBuffer.wrap(file.readFully())
        val params = KdfParams(buffer.getInt(), buffer.getInt(), buffer.getInt())
        val salt = ByteArray(SALT).also { buffer.get(it) }
        val wrapped = ByteArray(buffer.remaining()).also { buffer.get(it) }
        BackupKey(wrapper.unwrap(wrapped), salt, params)
    }.getOrNull()

    private companion object {
        const val SALT = 16
    }
}

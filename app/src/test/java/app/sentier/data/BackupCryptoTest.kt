package app.sentier.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.nio.ByteBuffer

class BackupCryptoTest {
    private val light = KdfParams(memoryKib = 64, iterations = 1, parallelism = 1)
    private val password = "un mot de passé assez long"
    private val text = """{"tables":{"task":[{"title":"Appeler le dentiste"}]}}"""

    private fun rejects(file: ByteArray, pass: String = password): String {
        try {
            BackupCrypto.decrypt(file, pass)
        } catch (e: BackupException) {
            return e.message!!
        }
        fail("Le fichier aurait dû être refusé")
        throw AssertionError()
    }

    @Test
    fun roundTripWithTheRealCost() {
        val file = BackupCrypto.encrypt(text, BackupCrypto.newKey(password))
        assertTrue(BackupCrypto.isEncrypted(file))
        assertEquals(text, BackupCrypto.decrypt(file, password))
        assertEquals(1, file[8].toInt())
        assertEquals(47_104, ByteBuffer.wrap(file, 9, 4).getInt())
        assertFalse(String(file, Charsets.ISO_8859_1).contains("dentiste"))
    }

    @Test
    fun saltAndNonceAreNeverReused() {
        val key = BackupCrypto.newKey(password, light)
        val nonces = (1..200).map { BackupCrypto.encrypt(text, key).copyOfRange(37, 49).toList() }
        assertEquals(200, nonces.toSet().size)
        assertEquals(20, (1..20).map { BackupCrypto.newKey(password, light).salt.toList() }.toSet().size)
    }

    @Test
    fun samePasswordTypedOnAnotherKeyboardStillWorks() {
        val file = BackupCrypto.encrypt(text, BackupCrypto.newKey("caf\u00e9 du matin", light))
        assertEquals(text, BackupCrypto.decrypt(file, "cafe\u0301 du matin"))
    }

    @Test
    fun wrongPasswordIsRejected() {
        val file = BackupCrypto.encrypt(text, BackupCrypto.newKey(password, light))
        assertTrue(rejects(file, "un autre mot de passe").contains("Mot de passe faux"))
        assertTrue(rejects(file, "").contains("Mot de passe faux"))
    }

    /** Un octet changé n'importe où, en-tête compris, ou un fichier coupé : toujours refusé. */
    @Test
    fun anyDamageIsRejected() {
        val file = BackupCrypto.encrypt(text, BackupCrypto.newKey(password, light))
        for (i in file.indices) {
            if (i in 9..20) continue // Coût d'Argon2 : testé à part, une valeur énorme serait lente.
            rejects(file.copyOf().also { it[i] = (it[i].toInt() xor 1).toByte() })
        }
        rejects(file.copyOf().also { it[16] = 2 })
        for (size in file.indices) rejects(file.copyOf(size))
        rejects(file + 0)
        rejects(ByteArray(0))
    }

    @Test
    fun hostileCostIsRefusedBeforeAnyWork() {
        val file = BackupCrypto.encrypt(text, BackupCrypto.newKey(password, light))
        for (offset in listOf(9, 13, 17)) for (value in listOf(Int.MAX_VALUE, 0, -1)) {
            assertTrue(rejects(file.copyOf().also { ByteBuffer.wrap(it).putInt(offset, value) }).contains("abîmé"))
        }
    }

    @Test
    fun newerFormatAsksForAnUpdate() {
        val file = BackupCrypto.encrypt(text, BackupCrypto.newKey(password, light))
        assertTrue(rejects(file.copyOf().also { it[8] = 2 }).contains("plus récente"))
    }

    @Test
    fun passwordRules() {
        assertTrue(BackupCrypto.canUse("douze lettre", "douze lettre", true))
        assertFalse(BackupCrypto.canUse("onze lettre", "onze lettre", true))
        assertFalse(BackupCrypto.canUse("douze lettre", "douze Lettre", true))
        assertFalse(BackupCrypto.canUse("douze lettre", "douze lettre", false))
    }

    /** Vecteur de référence de la RFC 9106 (Argon2id) : la bibliothèque calcule bien l'algorithme attendu. */
    @Test
    fun argon2idMatchesTheRfc() {
        val generator = org.bouncycastle.crypto.generators.Argon2BytesGenerator()
        generator.init(
            org.bouncycastle.crypto.params.Argon2Parameters.Builder(org.bouncycastle.crypto.params.Argon2Parameters.ARGON2_id)
                .withVersion(0x13).withMemoryAsKB(32).withIterations(3).withParallelism(4)
                .withSalt(ByteArray(16) { 2 }).withSecret(ByteArray(8) { 3 }).withAdditional(ByteArray(12) { 4 }).build(),
        )
        val out = ByteArray(32)
        generator.generateBytes(ByteArray(32) { 1 }, out)
        assertEquals("0d640df58d78766c08c037a34a8b53c9d01ef0452d75b65eb52520e96b01e659", out.joinToString("") { "%02x".format(it) })
    }
}

package com.bgm.personal.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EncryptedBackupTest {
    @Test
    fun encryptAndDecryptRoundTrip() {
        val content = "BGM backup content".toByteArray()
        val encrypted = EncryptedBackup.encrypt(content, "correct horse battery")
        assertNotEquals(content.toList(), encrypted.toList())
        assertArrayEquals(content, EncryptedBackup.decrypt(encrypted, "correct horse battery"))
    }

    @Test
    fun wrongPasswordIsRejected() {
        val encrypted = EncryptedBackup.encrypt("backup".toByteArray(), "correct horse battery")
        assertThrows(Exception::class.java) {
            EncryptedBackup.decrypt(encrypted, "incorrect password")
        }
    }

    @Test
    fun shortPasswordIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            EncryptedBackup.encrypt("backup".toByteArray(), "short")
        }
    }
}

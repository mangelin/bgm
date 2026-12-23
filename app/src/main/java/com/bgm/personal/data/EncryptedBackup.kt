package com.bgm.personal.data

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

internal object EncryptedBackup {
    const val MIN_PASSWORD_LENGTH = 8
    private const val MAGIC = 0x42474D42 // BGMB
    private const val FORMAT_VERSION = 1
    private const val ITERATIONS = 310_000
    private const val SALT_SIZE = 16
    private const val NONCE_SIZE = 12
    private const val TAG_SIZE_BITS = 128

    fun encrypt(plainText: ByteArray, password: String): ByteArray {
        require(password.length >= MIN_PASSWORD_LENGTH) {
            "The backup password must contain at least $MIN_PASSWORD_LENGTH characters."
        }
        val salt = ByteArray(SALT_SIZE).also(SecureRandom()::nextBytes)
        val nonce = ByteArray(NONCE_SIZE).also(SecureRandom()::nextBytes)
        val headerBytes = ByteArrayOutputStream().use { buffer ->
            DataOutputStream(buffer).use { output ->
                output.writeInt(MAGIC)
                output.writeInt(FORMAT_VERSION)
                output.writeInt(ITERATIONS)
                output.write(salt)
                output.write(nonce)
            }
            buffer.toByteArray()
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(TAG_SIZE_BITS, nonce))
        cipher.updateAAD(headerBytes)
        val encrypted = cipher.doFinal(plainText)
        return headerBytes + encrypted
    }

    fun decrypt(encryptedBytes: ByteArray, password: String): ByteArray {
        val headerSize = Int.SIZE_BYTES * 3 + SALT_SIZE + NONCE_SIZE
        require(encryptedBytes.size > headerSize + TAG_SIZE_BITS / 8) { "Invalid backup file." }
        val headerBytes = encryptedBytes.copyOfRange(0, headerSize)
        val header = DataInputStream(ByteArrayInputStream(headerBytes))
        require(header.readInt() == MAGIC) { "This is not a BGM backup." }
        require(header.readInt() == FORMAT_VERSION) { "Unsupported backup format." }
        val iterations = header.readInt()
        require(iterations in 100_000..1_000_000) { "Invalid backup encryption settings." }
        val salt = ByteArray(SALT_SIZE).also(header::readFully)
        val nonce = ByteArray(NONCE_SIZE).also(header::readFully)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt, iterations), GCMParameterSpec(TAG_SIZE_BITS, nonce))
        cipher.updateAAD(headerBytes)
        return cipher.doFinal(encryptedBytes, headerSize, encryptedBytes.size - headerSize)
    }

    private fun deriveKey(password: String, salt: ByteArray, iterations: Int = ITERATIONS): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
        return try {
            SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }
}

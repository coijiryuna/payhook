package com.payhook.app.util

import java.security.SecureRandom

/**
 * Generator token webhook yang aman secara kriptografi.
 * Digunakan untuk membuat authentication token baru pada setiap webhook.
 */
object TokenGenerator {

    private const val TOKEN_LENGTH = 64
    private val CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".toCharArray()

    /**
     * Menghasilkan token heksadesimal random 64 karakter.
     */
    fun generateHexToken(): String {
        val random = SecureRandom()
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Menghasilkan token alfanumerik random.
     */
    fun generateAlphanumericToken(length: Int = TOKEN_LENGTH): String {
        val random = SecureRandom()
        return (1..length)
            .map { CHARS[random.nextInt(CHARS.size)] }
            .joinToString("")
    }
}

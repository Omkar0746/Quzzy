package com.practice.quzzy.core.common

import java.security.SecureRandom

/**
 * Generates short, readable, unique Admin IDs (e.g. ADM-7K3M9P2Q).
 * Ambiguous characters (0, O, 1, I) are omitted so IDs are easy to share manually.
 */
object AdminIdGenerator {
    private const val PREFIX = "ADM-"
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val CODE_LENGTH = 8
    private val random = SecureRandom()

    fun generate(): String = buildString(PREFIX.length + CODE_LENGTH) {
        append(PREFIX)
        repeat(CODE_LENGTH) {
            append(ALPHABET[random.nextInt(ALPHABET.length)])
        }
    }
}

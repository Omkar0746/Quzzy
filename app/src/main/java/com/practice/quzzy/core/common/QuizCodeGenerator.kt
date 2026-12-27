package com.practice.quzzy.core.common

import java.security.SecureRandom

/**
 * Generates short, shareable, unique Quiz IDs (e.g. QZ-7K3M9P).
 * Ambiguous characters (0, O, 1, I) are omitted so codes are easy to type.
 */
object QuizCodeGenerator {
    private const val PREFIX = "QZ-"
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val CODE_LENGTH = 6
    private val random = SecureRandom()

    fun generate(): String = buildString(PREFIX.length + CODE_LENGTH) {
        append(PREFIX)
        repeat(CODE_LENGTH) {
            append(ALPHABET[random.nextInt(ALPHABET.length)])
        }
    }
}

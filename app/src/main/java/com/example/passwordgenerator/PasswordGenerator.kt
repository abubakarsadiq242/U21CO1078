package com.example.passwordgenerator

import java.security.SecureRandom

/**
 * Business logic for generating secure passwords.
 * Uses SecureRandom for high randomness suitable for security purposes.
 */
class PasswordGenerator(
    private val includeUppercase: Boolean,
    private val includeLowercase: Boolean,
    private val includeNumbers: Boolean,
    private val includeSymbols: Boolean
) {
    private val uppercaseChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val lowercaseChars = "abcdefghijklmnopqrstuvwxyz"
    private val numberChars = "0123456789"
    private val symbolChars = "!@#$%^&*()-_=+[]{}|;:,.<>?"

    private val random = SecureRandom()

    /**
     * Generates a password of the specified length based on selected options.
     */
    fun generatePassword(length: Int): String {
        val charPool = buildCharacterPool()
        if (charPool.isEmpty()) return ""

        val password = StringBuilder()
        
        // Ensure at least one character from each selected category is included
        // This makes the password "guaranteed" to meet the criteria
        val requiredChars = mutableListOf<Char>()
        if (includeUppercase) requiredChars.add(uppercaseChars[random.nextInt(uppercaseChars.length)])
        if (includeLowercase) requiredChars.add(lowercaseChars[random.nextInt(lowercaseChars.length)])
        if (includeNumbers) requiredChars.add(numberChars[random.nextInt(numberChars.length)])
        if (includeSymbols) requiredChars.add(symbolChars[random.nextInt(symbolChars.length)])

        // Fill the rest of the length with random characters from the pool
        val remainingLength = length - requiredChars.size
        for (i in 0 until remainingLength) {
            password.append(charPool[random.nextInt(charPool.length)])
        }

        // Add the required characters
        password.append(requiredChars.joinToString(""))

        // Shuffle the result to avoid predictable patterns (e.g., required chars always at the end)
        return password.toString().toCharArray().apply { shuffle() }.concatToString()
    }

    /**
     * Combines the selected character sets into a single pool.
     */
    private fun buildCharacterPool(): String {
        val pool = StringBuilder()
        if (includeUppercase) pool.append(uppercaseChars)
        if (includeLowercase) pool.append(lowercaseChars)
        if (includeNumbers) pool.append(numberChars)
        if (includeSymbols) pool.append(symbolChars)
        return pool.toString()
    }
    
    /**
     * Basic strength estimation based on length and variety.
     * 0-3: Weak, 4-7: Medium, 8+: Strong (simplified logic for educational purposes)
     */
    fun calculateStrength(password: String): Int {
        if (password.length < 8) return 0
        var score = 0
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        
        return when {
            password.length >= 16 && score >= 4 -> 3 // Very Strong
            password.length >= 12 && score >= 3 -> 2 // Strong
            password.length >= 8 && score >= 2 -> 1  // Medium
            else -> 0 // Weak
        }
    }
}
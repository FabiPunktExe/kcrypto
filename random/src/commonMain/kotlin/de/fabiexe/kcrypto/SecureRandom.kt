package de.fabiexe.kcrypto

/**
 * A secure random number generator that uses the platform's preferred RNG.
 */
expect object SecureRandom {
    /**
     * Generates a sequence of random bytes and stores them in the provided byte array.
     *
     * @param byteArray The byte array to fill with random bytes.
     */
    fun nextBytes(byteArray: ByteArray)
}
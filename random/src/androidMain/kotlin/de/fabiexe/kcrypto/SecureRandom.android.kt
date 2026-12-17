package de.fabiexe.kcrypto

import java.security.SecureRandom

actual object SecureRandom {
    private val secureRandom = SecureRandom()

    actual fun nextBytes(byteArray: ByteArray) {
        secureRandom.nextBytes(byteArray)
    }
}
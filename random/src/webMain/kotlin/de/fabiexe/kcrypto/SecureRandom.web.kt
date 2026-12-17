package de.fabiexe.kcrypto

import js.typedarrays.Uint8Array
import js.typedarrays.toByteArray
import web.crypto.crypto

actual object SecureRandom {
    actual fun nextBytes(byteArray: ByteArray) {
        crypto.getRandomValues(Uint8Array(byteArray.size)).toByteArray().copyInto(byteArray)
    }
}
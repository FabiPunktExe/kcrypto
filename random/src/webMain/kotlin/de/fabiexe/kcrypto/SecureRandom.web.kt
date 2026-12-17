package de.fabiexe.kcrypto

import js.buffer.ArrayBuffer
import js.typedarrays.Uint8Array
import js.typedarrays.toByteArray
import web.crypto.crypto

actual object SecureRandom {
    actual fun nextBytes(byteArray: ByteArray) {
        nextBytes(byteArray.size).toByteArray().copyInto(byteArray)
    }

    fun nextBytes(size: Int): Uint8Array<ArrayBuffer> {
        return crypto.getRandomValues(Uint8Array(size))
    }
}
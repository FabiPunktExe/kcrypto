package de.fabiexe.kcrypto

import at.favre.lib.crypto.bcrypt.BCrypt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual suspend fun Bcrypt.hash(data: ByteArray, rounds: Int): ByteArray {
    return withContext(Dispatchers.Default) {
        BCrypt.withDefaults().hash(rounds, data)
    }
}

actual suspend fun Bcrypt.verify(data: ByteArray, hash: ByteArray): Boolean {
    return withContext(Dispatchers.Default) {
        BCrypt.verifyer().verify(data, hash).verified
    }
}
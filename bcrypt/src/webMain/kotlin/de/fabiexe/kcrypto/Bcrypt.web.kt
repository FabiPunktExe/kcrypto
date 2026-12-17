package de.fabiexe.kcrypto

actual suspend fun Bcrypt.hash(data: ByteArray, rounds: Int): ByteArray {
    return bcryptHash(data, rounds).encodeToByteArray()
}

actual suspend fun Bcrypt.verify(data: ByteArray, hash: ByteArray): Boolean {
    return bcryptVerify(data, hash.decodeToString())
}

internal expect suspend fun bcryptHash(password: ByteArray, rounds: Int): String
internal expect suspend fun bcryptVerify(password: ByteArray, hash: String): Boolean
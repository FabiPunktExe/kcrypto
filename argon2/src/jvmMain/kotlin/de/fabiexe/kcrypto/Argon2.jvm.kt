package de.fabiexe.kcrypto

import de.mkammerer.argon2.Argon2Factory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import de.mkammerer.argon2.Argon2 as Argon2Jvm

private fun createArgon2Jvm(type: Argon2.Type, hashLength: Int, saltLength: Int): Argon2Jvm {
    val type = when (type) {
        Argon2.Type.ARGON2_D -> Argon2Factory.Argon2Types.ARGON2d
        Argon2.Type.ARGON2_I -> Argon2Factory.Argon2Types.ARGON2i
        Argon2.Type.ARGON2_ID -> Argon2Factory.Argon2Types.ARGON2id
    }
    return Argon2Factory.create(type, saltLength, hashLength)
}

internal actual suspend fun hash(
    data: ByteArray,
    type: Argon2.Type,
    iterations: Int,
    memory: Int,
    parallelism: Int,
    saltLength: Int,
    hashLength: Int
): ByteArray {
    validateArgon2Parameters(iterations, memory, parallelism, saltLength, hashLength)
    val argon2 = createArgon2Jvm(type, hashLength, saltLength)
    return withContext(Dispatchers.Default) {
        argon2.hash(iterations, memory, parallelism, data).encodeToByteArray()
    }
}

internal actual suspend fun verify(data: ByteArray, hash: ByteArray): Boolean {
    val parsed = parseArgon2Hash(hash) ?: return false
    val argon2 = createArgon2Jvm(parsed.type, parsed.hash.size, parsed.salt.size)
    return argon2.verify(hash.decodeToString(), data)
}
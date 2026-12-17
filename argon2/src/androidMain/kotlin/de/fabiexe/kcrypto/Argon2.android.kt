package de.fabiexe.kcrypto

import com.lambdapioneer.argon2kt.Argon2Kt
import com.lambdapioneer.argon2kt.Argon2Mode
import com.lambdapioneer.argon2kt.Argon2Version
import java.security.SecureRandom

private val argon2Kt by lazy(::Argon2Kt)
private val secureRandom by lazy(::SecureRandom)

private fun Argon2.Type.toAndroidMode(): Argon2Mode = when (this) {
    Argon2.Type.ARGON2_D -> Argon2Mode.ARGON2_D
    Argon2.Type.ARGON2_I -> Argon2Mode.ARGON2_I
    Argon2.Type.ARGON2_ID -> Argon2Mode.ARGON2_ID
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
    val salt = ByteArray(saltLength).also(secureRandom::nextBytes)
    return argon2Kt.hash(
        type.toAndroidMode(),
        data,
        salt,
        iterations,
        memory,
        parallelism,
        hashLength,
        Argon2Version.V13
    ).encodedOutputAsByteArray()
}

internal actual suspend fun verify(data: ByteArray, hash: ByteArray): Boolean {
    val parsed = parseArgon2Hash(hash) ?: return false
    return argon2Kt.verify(parsed.type.toAndroidMode(), hash.decodeToString(), data)
}
package de.fabiexe.kcrypto

import kotlin.io.encoding.Base64

/**
 * Argon2 is a hashing algorithm designed for password hashing.
 * It is the winner of the Password Hashing Competition (PHC).
 * Argon2 is intentionally slow to prevent brute-force attacks.
 * Argon2 includes a random salt in the hash, so the same input will produce different hashes each time.
 *
 * @see [Argon2.hash] to hash data.
 * @see [Argon2.verify] to verify data against a hash.
 */
class Argon2(
    val type: Type,
    val iterations: Int,
    val memory: Int,
    val parallelism: Int,
    val saltLength: Int,
    val hashLength: Int
) : HashingAlgorithm {
    override suspend fun hash(data: ByteArray): ByteArray {
        return hash(data, type, iterations, memory, parallelism, saltLength, hashLength)
    }

    /**
     * Verify the given data against the provided hash
     *
     * @param data The input data (password) to be verified
     * @param hash The hash to compare against
     * @return `true` if the data matches the hash, `false` otherwise
     */
    suspend fun verify(data: String, hash: ByteArray): Boolean = verify(data.encodeToByteArray(), hash)

    /**
     * Verify the given data against the provided hash
     *
     * @param data The input data (password) to be verified
     * @param hash The hash to compare against
     * @return `true` if the data matches the hash, `false` otherwise
     */
    suspend fun verify(data: ByteArray, hash: String): Boolean = verify(data, hash.encodeToByteArray())

    /**
     * Verify the given data against the provided hash
     *
     * @param data The input data (password) to be verified
     * @param hash The hash to compare against
     * @return `true` if the data matches the hash, `false` otherwise
     */
    suspend fun verify(data: String, hash: String): Boolean =
        verify(data.encodeToByteArray(), hash.encodeToByteArray())

    /** The variant of the Argon2 password hashing function. */
    enum class Type(val canonicalName: String) {
        /** Argon2d uses data-dependent memory access and is suitable for side-channel-free environments. */
        ARGON2_D("argon2d"),

        /** Argon2i uses data-independent memory access and protects against side-channel attacks. */
        ARGON2_I("argon2i"),

        /** Argon2id combines Argon2i and Argon2d and is the recommended variant for password hashing. */
        ARGON2_ID("argon2id");

        companion object {
            fun fromCanonicalName(name: String): Type? = when (name) {
                ARGON2_D.canonicalName -> ARGON2_D
                ARGON2_I.canonicalName -> ARGON2_I
                ARGON2_ID.canonicalName -> ARGON2_ID
                else -> null
            }
        }
    }

    companion object {
        val Argon2_ID = Argon2(Type.ARGON2_ID, 2, 19456, 1, 32, 16)
    }
}

internal expect suspend fun hash(
    data: ByteArray,
    type: Argon2.Type,
    iterations: Int,
    memory: Int,
    parallelism: Int,
    saltLength: Int,
    hashLength: Int
): ByteArray

internal expect suspend fun verify(data: ByteArray, hash: ByteArray): Boolean

internal fun validateArgon2Parameters(
    iterations: Int,
    memory: Int,
    parallelism: Int,
    saltLength: Int,
    hashLength: Int
) {
    require(iterations >= 1) { "iterations must be at least 1" }
    require(memory >= 8L * parallelism) { "memory must be at least 8 * parallelism" }
    require(parallelism in 1..0xFFFFFF) { "parallelism must be between 1 and ${0xFFFFFF}" }
    require(saltLength >= 8) { "saltLength must be at least 8 bytes" }
    require(hashLength >= 4) { "hashLength must be at least 4 bytes" }
}

internal class Argon2Hash(
    val type: Argon2.Type,
    val iterations: Int,
    val memory: Int,
    val parallelism: Int,
    val salt: ByteArray,
    val hash: ByteArray
)

internal fun parseArgon2Hash(encoded: ByteArray): Argon2Hash? {
    if (encoded.any { it !in 0..0x7f }) {
        return null
    }

    val parts = encoded.decodeToString().split('$')
    if (parts.size != 6 || parts[0].isNotEmpty()) {
        return null
    }

    val type = Argon2.Type.fromCanonicalName(parts[1]) ?: return null
    if (parts[2] != "v=19") {
        return null
    }

    var iterations: Int? = null
    var memory: Int? = null
    var parallelism: Int? = null

    for (param in parts[3].split(',')) {
        val separator = param.indexOf('=')
        if (separator <= 0) {
            return null
        }

        val key = param.substring(0, separator)
        val value = param.substring(separator + 1).toIntOrNull() ?: return null
        if (value <= 0) {
            return null
        }

        when (key) {
            "m" -> {
                if (memory == null) {
                    memory = value
                } else {
                    return null
                }
            }

            "t" -> {
                if (iterations == null) {
                    iterations = value
                } else {
                    return null
                }
            }

            "p" -> {
                if (parallelism == null) {
                    parallelism = value
                } else {
                    return null
                }
            }

            else -> return null
        }
    }

    if (iterations == null || iterations < 1) {
        return null
    }
    if (parallelism == null || parallelism !in 1..0xFFFFFF) {
        return null
    }
    if (memory == null || memory < 8L * parallelism) {
        return null
    }

    val salt = try {
        Base64.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL).decode(parts[4])
    } catch (_: IllegalArgumentException) {
        return null
    }
    if (salt.size < 8) {
        return null
    }

    val hash = try {
        Base64.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL).decode(parts[5])
    } catch (_: IllegalArgumentException) {
        return null
    }
    if (hash.size < 4) {
        return null
    }

    return Argon2Hash(type, iterations, memory, parallelism, salt, hash)
}
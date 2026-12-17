@file:OptIn(ExperimentalForeignApi::class)

package de.fabiexe.kcrypto

import de.fabiexe.kcrypto.argon2.ARGON2_OK
import de.fabiexe.kcrypto.argon2.ARGON2_VERSION_13
import de.fabiexe.kcrypto.argon2.Argon2_d
import de.fabiexe.kcrypto.argon2.Argon2_i
import de.fabiexe.kcrypto.argon2.Argon2_id
import de.fabiexe.kcrypto.argon2.argon2_encodedlen
import de.fabiexe.kcrypto.argon2.argon2_error_message
import de.fabiexe.kcrypto.argon2.argon2_hash
import de.fabiexe.kcrypto.argon2.argon2_verify
import kotlinx.cinterop.*

private fun Argon2.Type.toCType(): UInt = when (this) {
    Argon2.Type.ARGON2_D -> Argon2_d
    Argon2.Type.ARGON2_I -> Argon2_i
    Argon2.Type.ARGON2_ID -> Argon2_id
}

private inline fun <T> ByteArray.withPinnedOrNull(block: (CPointer<ByteVar>?) -> T): T =
    if (isEmpty()) block(null) else usePinned { block(it.addressOf(0)) }

internal actual suspend fun hash(
    data: ByteArray,
    type: Argon2.Type,
    iterations: Int,
    memory: Int,
    parallelism: Int,
    saltLength: Int,
    hashLength: Int
): ByteArray {
    validateArgon2Parameters(iterations, memory, parallelism, hashLength, saltLength)

    val salt = ByteArray(saltLength).apply(SecureRandom::nextBytes)
    val cType = type.toCType()
    val encodedLength = argon2_encodedlen(
        t_cost = iterations.toUInt(),
        m_cost = memory.toUInt(),
        parallelism = parallelism.toUInt(),
        saltlen = saltLength.toUInt(),
        hashlen = hashLength.toUInt(),
        type = cType
    ).toInt()

    val encoded = ByteArray(encodedLength)
    val result = data.withPinnedOrNull { pinnedPassword ->
        salt.usePinned { pinnedSalt ->
            encoded.usePinned { pinnedEncoded ->
                argon2_hash(
                    t_cost = iterations.toUInt(),
                    m_cost = memory.toUInt(),
                    parallelism = parallelism.toUInt(),
                    pwd = pinnedPassword,
                    pwdlen = data.size.toULong(),
                    salt = pinnedSalt.addressOf(0),
                    saltlen = salt.size.toULong(),
                    hash = null,
                    hashlen = hashLength.toULong(),
                    encoded = pinnedEncoded.addressOf(0),
                    encodedlen = encoded.size.toULong(),
                    type = cType,
                    version = ARGON2_VERSION_13,
                )
            }
        }
    }
    check(result == ARGON2_OK) {
        val message = argon2_error_message(result)?.toKString() ?: "error code $result"
        "Argon2 hashing failed: $message"
    }

    val end = encoded.indexOf(0.toByte())
    return if (end != -1) {
        encoded.copyOf(end)
    } else {
        encoded
    }
}

actual suspend fun verify(data: ByteArray, hash: ByteArray): Boolean {
    val parsed = parseArgon2Hash(hash) ?: return false
    val result = data.withPinnedOrNull { pinnedData ->
        argon2_verify(
            encoded = hash.decodeToString(),
            pwd = pinnedData,
            pwdlen = data.size.toULong(),
            type = parsed.type.toCType()
        )
    }
    return result == ARGON2_OK
}
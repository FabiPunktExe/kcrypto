package de.fabiexe.kcrypto

import js.buffer.ArrayBuffer
import js.promise.await
import js.string.JsStrings.toKotlinString
import js.typedarrays.Uint8Array
import js.typedarrays.toUint8Array
import web.crypto.crypto

@OptIn(ExperimentalWasmJsInterop::class)
private fun HashWasmArgon2Options(
    @Suppress("unused") password: Uint8Array<ArrayBuffer>,
    @Suppress("unused") salt: Uint8Array<ArrayBuffer>,
    @Suppress("unused") iterations: Int,
    @Suppress("unused") parallelism: Int,
    @Suppress("unused") memorySize: Int,
    @Suppress("unused") hashLength: Int
): HashWasmArgon2Options =
    js("({ password: password, salt: salt, iterations: iterations, parallelism: parallelism, memorySize: memorySize, hashLength: hashLength, outputType: 'encoded' })")

@OptIn(ExperimentalWasmJsInterop::class)
private fun HashWasmArgon2VerifyOptions(
    @Suppress("unused") password: Uint8Array<ArrayBuffer>,
    @Suppress("unused") hash: String
): HashWasmArgon2VerifyOptions =
    js("({ password: password, hash: hash })")

@OptIn(ExperimentalWasmJsInterop::class)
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
    val password = data.toUint8Array()
    val salt = crypto.getRandomValues(Uint8Array(saltLength))
    val options = HashWasmArgon2Options(password, salt, iterations, parallelism, memory, hashLength)
    val result = when (type) {
        Argon2.Type.ARGON2_D -> hashWasmArgon2d(options)
        Argon2.Type.ARGON2_I -> hashWasmArgon2i(options)
        Argon2.Type.ARGON2_ID -> hashWasmArgon2id(options)
    }
    return result.await().toKotlinString().encodeToByteArray()
}

@OptIn(ExperimentalWasmJsInterop::class)
internal actual suspend fun verify(data: ByteArray, hash: ByteArray): Boolean {
    return try {
        val password = data.toUint8Array()
        val encoded = hash.decodeToString()
        val options = HashWasmArgon2VerifyOptions(password, encoded)
        hashWasmArgon2Verify(options).await().toBoolean()
    } catch (_: Throwable) {
        false
    }
}
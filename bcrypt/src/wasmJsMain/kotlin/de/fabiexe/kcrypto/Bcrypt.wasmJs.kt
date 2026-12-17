package de.fabiexe.kcrypto

import js.buffer.ArrayBuffer
import js.promise.await
import js.string.JsStrings.toKotlinString
import js.typedarrays.Uint8Array
import js.typedarrays.toUint8Array
import kotlin.js.toBoolean
import web.crypto.*

@OptIn(ExperimentalWasmJsInterop::class)
private fun HashWasmBcryptOptions(
    @Suppress("unused") password: Uint8Array<ArrayBuffer>,
    @Suppress("unused") salt: Uint8Array<ArrayBuffer>,
    @Suppress("unused") costFactor: Int
): HashWasmBcryptOptions =
    js("({ password: password, salt: salt, costFactor: costFactor, outputType: 'encoded' })")

@OptIn(ExperimentalWasmJsInterop::class)
private fun HashWasmBcryptVerifyOptions(
    @Suppress("unused") password: Uint8Array<ArrayBuffer>,
    @Suppress("unused") hash: String
): HashWasmBcryptVerifyOptions =
    js("({ password: password, hash: hash })")

private fun ByteArray.bcryptTruncated(): ByteArray = if (size > 72) copyOf(72) else this

@OptIn(ExperimentalWasmJsInterop::class)
internal actual suspend fun bcryptHash(password: ByteArray, rounds: Int): String {
    val salt = crypto.getRandomValues(Uint8Array(16))
    return hashWasmBcrypt(HashWasmBcryptOptions(password.bcryptTruncated().toUint8Array(), salt, rounds))
        .await()
        .toKotlinString()
}

@OptIn(ExperimentalWasmJsInterop::class)
internal actual suspend fun bcryptVerify(password: ByteArray, hash: String): Boolean {
    return try {
        hashWasmBcryptVerify(HashWasmBcryptVerifyOptions(password.bcryptTruncated().toUint8Array(), hash))
            .await()
            .toBoolean()
    } catch (_: Throwable) {
        false
    }
}
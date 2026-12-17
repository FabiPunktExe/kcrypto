@file:OptIn(ExperimentalWasmJsInterop::class)
@file:JsModule("hash-wasm")

package de.fabiexe.kcrypto

import js.promise.Promise
import kotlin.js.JsBoolean
import kotlin.js.JsString

internal external interface HashWasmArgon2Options

internal external interface HashWasmArgon2VerifyOptions

@JsName("argon2id")
internal external fun hashWasmArgon2id(options: HashWasmArgon2Options): Promise<JsString>

@JsName("argon2i")
internal external fun hashWasmArgon2i(options: HashWasmArgon2Options): Promise<JsString>

@JsName("argon2d")
internal external fun hashWasmArgon2d(options: HashWasmArgon2Options): Promise<JsString>

@JsName("argon2Verify")
internal external fun hashWasmArgon2Verify(options: HashWasmArgon2VerifyOptions): Promise<JsBoolean>
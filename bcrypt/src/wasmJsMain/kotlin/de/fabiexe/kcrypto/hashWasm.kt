@file:OptIn(ExperimentalWasmJsInterop::class)
@file:JsModule("hash-wasm")

package de.fabiexe.kcrypto

import js.promise.Promise
import kotlin.js.JsBoolean
import kotlin.js.JsString

internal external interface HashWasmBcryptOptions

internal external interface HashWasmBcryptVerifyOptions

@JsName("bcrypt")
internal external fun hashWasmBcrypt(options: HashWasmBcryptOptions): Promise<JsString>

@JsName("bcryptVerify")
internal external fun hashWasmBcryptVerify(options: HashWasmBcryptVerifyOptions): Promise<JsBoolean>
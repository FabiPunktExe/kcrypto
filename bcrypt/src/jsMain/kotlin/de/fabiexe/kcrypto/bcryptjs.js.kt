@file:JsModule("bcryptjs")
@file:JsNonModule

package de.fabiexe.kcrypto

@JsName("hashSync")
internal external fun hashSyncJs(password: String, rounds: Int): String

@JsName("compareSync")
internal external fun compareSyncJs(password: String, hash: String): Boolean
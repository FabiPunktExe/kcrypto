package de.fabiexe.kcrypto

internal actual suspend fun bcryptHash(password: ByteArray, rounds: Int): String =
    hashSyncJs(password.decodeToString(), rounds)

internal actual suspend fun bcryptVerify(password: ByteArray, hash: String): Boolean =
    compareSyncJs(password.decodeToString(), hash)
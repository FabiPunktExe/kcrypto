package de.fabiexe.kcrypto

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.windows.BCRYPT_USE_SYSTEM_PREFERRED_RNG
import platform.windows.BCryptGenRandom

actual object SecureRandom {
    @OptIn(ExperimentalForeignApi::class)
    actual fun nextBytes(byteArray: ByteArray) {
        byteArray.usePinned { pinnedByteArray ->
            val result = BCryptGenRandom(
                null,
                pinnedByteArray.addressOf(0).reinterpret(),
                byteArray.size.convert(),
                BCRYPT_USE_SYSTEM_PREFERRED_RNG.convert()
            )
            check(result == 0) { "BCryptGenRandom failed with error code $result" }
        }
    }
}
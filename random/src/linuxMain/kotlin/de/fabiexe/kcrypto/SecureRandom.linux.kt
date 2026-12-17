package de.fabiexe.kcrypto

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import platform.posix.errno
import platform.posix.size_t
import platform.posix.syscall

internal expect val SYS_GETRANDOM: Long

actual object SecureRandom {
    @OptIn(ExperimentalForeignApi::class)
    actual fun nextBytes(byteArray: ByteArray) {
        byteArray.usePinned { pinned ->
            val result = syscall(SYS_GETRANDOM, pinned.addressOf(0), byteArray.size.convert<size_t>(), 0)
            check(result >= 0) { "syscall(SYS_GETRANDOM) failed with errno $errno" }
        }
    }
}
package de.fabiexe.kcrypto

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Argon2Test {
    @Test
    fun test() = runTest {
        val hash = Argon2.Argon2_ID.hash("password".encodeToByteArray())
        assertTrue(Argon2.Argon2_ID.verify("password", hash))
        assertFalse(Argon2.Argon2_ID.verify("wrong", hash))
    }
}
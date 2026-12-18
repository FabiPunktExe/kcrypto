# kcrypto

A Kotlin Multiplatform library that provides hashing algorithms, symmetric encryption and a secure random number generator.


## Installation

libs.versions.toml:
```toml
[versions]
kcrypto = "1.1.0"

[dependencies]
kcrypto-core = { module = "de.fabiexe.kcrypto:core", version.ref = "kcrypto" }
kcrypto-sha2 = { module = "de.fabiexe.kcrypto:sha2", version.ref = "kcrypto" }
kcrypto-bcrypt = { module = "de.fabiexe.kcrypto:bcrypt", version.ref = "kcrypto" }
kcrypto-argon2 = { module = "de.fabiexe.kcrypto:argon2", version.ref = "kcrypto" }
kcrypto-aes = { module = "de.fabiexe.kcrypto:aes", version.ref = "kcrypto" }
kcrypto-random = { module = "de.fabiexe.kcrypto:random", version.ref = "kcrypto" }
```

### Gradle

build.gradle.kts:
```kotlin
repositories {
    maven("https://repo.diruptio.de/repository/maven-public")
}

dependencies {
    implementation(libs.kcrypto.core)
    implementation(libs.kcrypto.sha2)
    implementation(libs.kcrypto.bcrypt)
    implementation(libs.kcrypto.argon2)
    implementation(libs.kcrypto.aes)
    implementation(libs.kcrypto.random)
}
```

### Kotlin Toolchain
```yaml
repositories:
  url: https://repo.diruptio.de/repository/maven-public

dependencies:
  - $libs.kcrypto.core
  - $libs.kcrypto.sha2
  - $libs.kcrypto.bcrypt
  - $libs.kcrypto.argon2
  - $libs.kcrypto.aes
  - $libs.kcrypto.random
```


## Usage

### SHA-2

```kotlin
import de.fabiexe.kcrypto.SHA2

val digest = SHA2.SHA256.hash("hello world".encodeToByteArray())
```

Available variants: `SHA2.SHA256`, `SHA2.SHA384` and `SHA2.SHA512`.

### Bcrypt

```kotlin
import de.fabiexe.kcrypto.Bcrypt

val hash = Bcrypt.hash("correct horse battery staple".encodeToByteArray())
val ok = Bcrypt.verify("correct horse battery staple", hash) // true
val wrong = Bcrypt.verify("wrong password", hash)            // false
```

`Bcrypt.hash(data)` uses a cost factor of 12. Use the overload `Bcrypt.hash(data, rounds)` to choose a different cost factor.

### Argon2

```kotlin
import de.fabiexe.kcrypto.Argon2

val argon2 = Argon2.Argon2_ID
val hash = argon2.hash("correct horse battery staple".encodeToByteArray())
val ok = argon2.verify("correct horse battery staple", hash) // true
val wrong = argon2.verify("wrong password", hash)            // false
```

`verify` accepts the password and hash as either `ByteArray` or `String`. Invalid or malformed hashes return `false`.

### AES

```kotlin
import de.fabiexe.kcrypto.AES

val plaintext = "secret message".encodeToByteArray()

// Password-based encryption
val encrypted = AES.GCM256.encryptWithPassword(plaintext, "my password")
val decrypted = AES.GCM256.decryptWithPassword(encrypted, "my password")

// Key-based encryption
val key = AES.GCM256.generateKey()
val encryptedWithKey = AES.GCM256.encrypt(plaintext, key)
val decryptedWithKey = AES.GCM256.decrypt(encryptedWithKey, key)
```

### Secure random

```kotlin
import de.fabiexe.kcrypto.SecureRandom

val bytes = ByteArray(32)
SecureRandom.nextBytes(bytes)
```


## Platforms

| Module   | JVM | Android | JS (browser) | WasmJS (browser) | Windows (x64) | Linux (x64) | Linux (arm64) |
|----------|-----|---------|--------------|------------------|---------------|-------------|---------------|
| `core`   | ✅  | ✅      | ✅           | ✅               | ✅            | ✅          | ✅            |
| `random` | ✅  | ✅      | ✅           | ✅               | ✅            | ✅          | ✅            |
| `sha2`   | ✅  | ✅      | ✅           | ✅               | ❌            | ❌          | ❌            |
| `bcrypt` | ✅  | ✅      | ✅           | ✅               | ❌            | ❌          | ❌            |
| `argon2` | ✅  | ✅      | ❌           | ✅               | ✅            | ✅          | ✅            |
| `aes`    | ✅  | ✅      | ✅           | ✅               | ✅            | ❌          | ❌            |

Android support requires API level 24 or higher.


## License

MIT — see [LICENSE](LICENSE).
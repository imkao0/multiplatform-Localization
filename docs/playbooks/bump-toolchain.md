# Bump the toolchain

Gradle, Kotlin and AGP are one compatibility matrix. Bump them in **one commit** —
splitting produces commits that do not build, which destroys bisectability.

1. Check the reference project's pinned combination; prefer a proven matrix.
2. `./gradlew wrapper --gradle-version X --gradle-distribution-sha256-sum <sha>` then
   `./gradlew wrapper` again.
3. Update `gradle/libs.versions.toml`: kotlin, agp, coroutines, serialization, skie,
   compose, BCV — verify each pairing.
4. `./verifyEnvironment.sh`.
5. `./gradlew check` on macOS (Apple targets) **and** Linux.
6. `chore: Bump Gradle to X, Kotlin to Y and AGP to Z`.

`buildTools` uses `kotlin("jvm")` + `java-gradle-plugin`, **not** `kotlin-dsl`: Gradle's
embedded Kotlin cannot read newer KGP metadata. Do not "simplify" this.

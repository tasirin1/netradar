plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    // Gerbang audit statis Kotlin di CI (tugas :detekt); versi stabil
    // terakhir detekt 1.x, cocok dengan Gradle 8.9 + JDK 17 repo ini.
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
}

detekt {
    // Aturan bawaan detekt berlaku penuh; config/detekt/detekt.yml hanya
    // memaku ambang gagal dan pengecualian sempit untuk skrip build.
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files("config/detekt/detekt.yml"))
    source.setFrom(
        files(
            "build.gradle.kts",
            "settings.gradle.kts",
            "app/build.gradle.kts",
            "app/src/main/java",
            "app/src/test/java"
        )
    )
    // Temuan lama tercatat di baseline; temuan BARU menggagalkan CI.
    baseline = file("config/detekt/baseline.xml")
}

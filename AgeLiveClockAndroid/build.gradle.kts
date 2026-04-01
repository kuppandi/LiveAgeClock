plugins {
    // Version catalog lives in gradle/libs.versions.toml (added next).
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}


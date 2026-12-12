plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // firebase google-services.json dosyasını okuyan eklenti
    alias(libs.plugins.google.services) apply false
}

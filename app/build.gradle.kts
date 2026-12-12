plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // firebase google-services.json u okuyup uygulamaya bağlıyor
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.example.plantify"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.plantify"
        // yedek dosyasını indirilenlere yazmak için android 10 ve üstü lazım
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // ekranlar arası geçiş için
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // BoM firebase kütüphanelerinin uyumlu sürümlerini seçiyor
    // o yüzden alttakilere sürüm yazılmıyor
    implementation(platform(libs.firebase.bom))
    // kullanıcı hesapları kayıt giriş çıkış
    implementation(libs.firebase.auth)
    // veritabanı ürünler kullanıcılar siparişler
    implementation(libs.firebase.firestore)
}

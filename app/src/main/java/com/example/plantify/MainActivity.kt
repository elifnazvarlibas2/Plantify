package com.example.plantify

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.plantify.navigation.PlantifyNavHost
import com.example.plantify.ui.theme.PlantifyTheme

// uygulamanın tek activitysi burası ekranların hepsi PlantifyNavHost içinde açılıyor
// giriş ekranının kodu ui/screens/FirstScreen.kt de
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // uygulama ekranın en üstüne ve en altına kadar uzansın diye
        // telefon koyu moddaysa bile durum çubuğu simgeleri koyu kalsın diye light stil
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        // alttaki geri tuşlarının arkasına android kendi beyazımsı rengini koymasın diye kapattım
        window.isNavigationBarContrastEnforced = false
        // setContent içine ne yazarsam ekranda o görünüyor
        setContent {
            // uygulamanın renkleri ve yazı tipleri ui/theme klasöründe
            PlantifyTheme {
                // ekran değişirken arkada beyaz bir an görünmesin diye arkaya temanın rengi
                Surface(color = MaterialTheme.colorScheme.background) {
                    PlantifyNavHost()
                }
            }
        }
    }
}

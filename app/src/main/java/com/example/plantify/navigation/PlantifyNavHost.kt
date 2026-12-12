package com.example.plantify.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.plantify.data.HesapDeposu
import com.example.plantify.ui.screens.FirstScreen
import com.example.plantify.ui.screens.MainScreen
import com.example.plantify.ui.screens.RegisterScreen

// ekranlar arası geçişler burada giriş kayıt ve alt menülü ana kısım
// her composable bloğu bir ekran

// ekranların adresleri navigate ederken bu isimleri kullanıyorum
const val ROUTE_GIRIS = "giris"   // giriş ekranı
const val ROUTE_KAYIT = "kayit"   // kayıt ekranı
const val ROUTE_MAIN = "main"     // alt menülü ana kısım

@Composable
fun PlantifyNavHost() {
    // navController hangi ekrandayız ve geri tuşu nereye döner onu tutuyor
    val navController = rememberNavController()

    // daha önce giriş yapıldıysa direkt ana sayfadan başlıyor firebase oturumu hatırlıyor
    // remember sayesinde bu karar sadece uygulama açılırken bir kere veriliyor
    val baslangic = remember { if (HesapDeposu.girisYapildiMi()) ROUTE_MAIN else ROUTE_GIRIS }

    NavHost(
        navController = navController,
        startDestination = baslangic,
        // geçiş animasyonları GecisAnimasyonlari.kt de
        enterTransition = { ekranGirisAnimasyonu() },
        exitTransition = { ekranCikisAnimasyonu() },
        popEnterTransition = { geriDonusGirisAnimasyonu() },
        popExitTransition = { geriDonusCikisAnimasyonu() }
    ) {

        composable(ROUTE_GIRIS) {
            FirstScreen(
                onGirisBasarili = {
                    // giriş ekranını geçmişten siliyor ki geri tuşuna basınca tekrar girişe dönmesin
                    navController.navigate(ROUTE_MAIN) {
                        popUpTo(ROUTE_GIRIS) { inclusive = true }
                    }
                },
                onKayitOlTiklandi = {
                    navController.navigate(ROUTE_KAYIT)
                }
            )
        }

        composable(ROUTE_KAYIT) {
            RegisterScreen(
                // giriş yap yazısına basınca da kayıt bitince de girişe dönüyor
                onGiriseDon = { navController.popBackStack() }
            )
        }

        composable(ROUTE_MAIN) {
            MainScreen(
                onCikisYapildi = {
                    // çıkış yapınca bütün ekranları silip girişe dönüyor geri tuşu ana sayfaya götürmesin diye
                    navController.navigate(ROUTE_GIRIS) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}

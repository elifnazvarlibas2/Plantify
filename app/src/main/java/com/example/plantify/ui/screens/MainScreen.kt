package com.example.plantify.ui.screens

// alt menülü ana kısım bütün sekmeler bunun içinde açılıyor

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.plantify.R
import com.example.plantify.data.CartManager
import com.example.plantify.data.HesapDeposu
import com.example.plantify.data.OrderManager
import com.example.plantify.data.UrunDeposu
import com.example.plantify.navigation.ekranCikisAnimasyonu
import com.example.plantify.navigation.ekranGirisAnimasyonu
import com.example.plantify.navigation.geriDonusCikisAnimasyonu
import com.example.plantify.navigation.geriDonusGirisAnimasyonu

// alt menüdeki sekmelerin adresleri
const val SEKME_ANA_SAYFA = "ana_sayfa"
const val SEKME_SEPET = "sepet"
const val SEKME_SIPARISLER = "siparisler"
const val SEKME_HESAP = "hesap"

// ürün detayın adresi {urunId} yerine ürünün id si geliyor mesela urun_detay/orkide
const val SEKME_URUN_DETAY = "urun_detay/{urunId}"

// yönetim paneli ekranları sadece admin hesabım ekranındaki yönetim paneli butonundan açılıyor
const val SEKME_ADMIN = "admin"
const val SEKME_ADMIN_URUNLER = "admin_urunler"
// {urunId} düzenlenecek ürünün id si yeni ürün için yeni yazıyor UrunDuzenleScreen.kt
const val SEKME_URUN_DUZENLE = "urun_duzenle/{urunId}"
const val SEKME_ADMIN_KULLANICILAR = "admin_kullanicilar"
const val SEKME_ADMIN_SIPARISLER = "admin_siparisler"

// alt menüdeki bir buton adresi ikonu ve yazısı
data class AltMenuSekmesi(
    val route: String,
    @DrawableRes val ikon: Int,
    @StringRes val baslik: Int
)

private val altMenuSekmeleri = listOf(
    AltMenuSekmesi(SEKME_ANA_SAYFA, R.drawable.ic_home, R.string.menu_ana_sayfa),
    AltMenuSekmesi(SEKME_SEPET, R.drawable.ic_shopping_cart, R.string.menu_sepetim),
    AltMenuSekmesi(SEKME_SIPARISLER, R.drawable.ic_receipt_long, R.string.menu_siparislerim),
    AltMenuSekmesi(SEKME_HESAP, R.drawable.ic_person, R.string.menu_hesabim)
)

@Composable
fun MainScreen(
    // çıkış yapınca giriş ekranına dönmek için geçişi PlantifyNavHost yapıyor
    onCikisYapildi: () -> Unit
) {
    // sekmeler arası geçiş için ikinci bir navController
    val sekmeNavController = rememberNavController()

    val context = LocalContext.current
    val resources = LocalResources.current

    // uygulama giriş yapılmış açıldıysa kişinin bilgileri daha yüklenmemiş oluyor
    // LaunchedEffect(Unit) ekran ilk açılınca bir kere çalışıyor
    // hesap dondurulmuş ya da silinmişse girişe geri gönderiyor
    LaunchedEffect(Unit) {
        // ürünleri dinlemeye başla ana sayfa buradan okuyor
        UrunDeposu.dinlemeyeBasla()
        // kişinin siparişlerini dinlemeye başla siparişlerim buradan okuyor
        OrderManager.dinlemeyeBasla()

        if (HesapDeposu.aktifKullanici == null) {
            HesapDeposu.bilgileriYukle { hataMetniId ->
                if (hataMetniId != null) {
                    Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                    // hesap pasifse oturum açık kalmıştı burada kapatıyorum
                    HesapDeposu.cikisYap()
                    onCikisYapildi()
                }
            }
        }
    }

    // hangi sekme açık alt menüde doğru sekme seçili görünsün diye
    val aktifKayit by sekmeNavController.currentBackStackEntryAsState()
    val aktifSekme = aktifKayit?.destination?.route

    // sepetteki toplam ürün sayısı sepet ikonunun üstündeki küçük sayı
    val sepettekiAdet = CartManager.items.sumOf { it.adet }

    // alt menü çubuğu her sayfa değiştiğinde yeniden yüklenmesin diye sabit duruyor
    // sadece ortadaki ekran değişiyor
    Scaffold(
        bottomBar = {
            NavigationBar { // alt menüyü bağlama
                altMenuSekmeleri.forEach { sekme ->
                    NavigationBarItem(
                        selected = aktifSekme == sekme.route,
                        onClick = { sekmeyeGit(sekmeNavController, sekme.route) },
                        icon = {
                            // BadgedBox ikonun sağ üstüne sayı koyuyor sadece sepette ve sepet doluysa
                            if (sekme.route == SEKME_SEPET && sepettekiAdet > 0) {
                                BadgedBox(badge = { Badge { Text(sepettekiAdet.toString()) } }) {
                                    Icon(painterResource(sekme.ikon), contentDescription = null)
                                }
                            } else {
                                Icon(painterResource(sekme.ikon), contentDescription = null)
                            }
                        },
                        label = { Text(stringResource(sekme.baslik)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        // sekmenin ekranı bu kutunun içinde gösteriliyor
        // innerPadding ile içerik alt menünün ve saat çubuğunun altında kalmıyor
        NavHost(
            navController = sekmeNavController,
            // ekran ilk açıldığında ana sayfa geliyor
            startDestination = SEKME_ANA_SAYFA,
            modifier = Modifier.padding(innerPadding),
            // animasyon sadece ortadaki ekrana uygulanıyor alt menü dışarıda olduğu için sabit kalıyor
            enterTransition = { ekranGirisAnimasyonu() },
            exitTransition = { ekranCikisAnimasyonu() },
            popEnterTransition = { geriDonusGirisAnimasyonu() },
            popExitTransition = { geriDonusCikisAnimasyonu() }
        ) {
            composable(SEKME_ANA_SAYFA) {
                SecondScreen(
                    onUrunTiklandi = { urunId -> sekmeNavController.navigate("urun_detay/$urunId") }
                )
            }

            // ürün detay arguments adresteki {urunId} nin yazı olduğunu söylüyor
            composable(
                route = SEKME_URUN_DETAY,
                arguments = listOf(navArgument("urunId") { type = NavType.StringType })
            ) { kayit ->
                val urunId = kayit.arguments?.getString("urunId") ?: ""
                UrunDetayScreen(
                    urunId = urunId,
                    onGeriDon = { sekmeNavController.popBackStack() }
                )
            }

            composable(SEKME_SEPET) {
                CartScreen(
                    // sipariş verilince siparişlerim sekmesine geçiyor
                    onSiparisVerildi = { sekmeyeGit(sekmeNavController, SEKME_SIPARISLER) },
                    onAlisveriseDon = { sekmeyeGit(sekmeNavController, SEKME_ANA_SAYFA) }
                )
            }

            composable(SEKME_SIPARISLER) {
                OrdersScreen()
            }

            composable(SEKME_HESAP) {
                AccountScreen(
                    onCikisYapildi = onCikisYapildi,
                    onYonetimPaneliTiklandi = { sekmeNavController.navigate(SEKME_ADMIN) }
                )
            }

            // yönetim paneli sadece admin
            composable(SEKME_ADMIN) {
                AdminPanelScreen(
                    onGeriDon = { sekmeNavController.popBackStack() },
                    onUrunlerTiklandi = { sekmeNavController.navigate(SEKME_ADMIN_URUNLER) },
                    onKullanicilarTiklandi = { sekmeNavController.navigate(SEKME_ADMIN_KULLANICILAR) },
                    onSiparislerTiklandi = { sekmeNavController.navigate(SEKME_ADMIN_SIPARISLER) }
                )
            }

            composable(SEKME_ADMIN_URUNLER) {
                AdminUrunlerScreen(
                    onGeriDon = { sekmeNavController.popBackStack() },
                    // urun_duzenle/orkide ya da yeni ürün için urun_duzenle/yeni
                    onUrunDuzenle = { urunId -> sekmeNavController.navigate("urun_duzenle/$urunId") }
                )
            }

            composable(
                route = SEKME_URUN_DUZENLE,
                arguments = listOf(navArgument("urunId") { type = NavType.StringType })
            ) { kayit ->
                val urunId = kayit.arguments?.getString("urunId") ?: YENI_URUN
                UrunDuzenleScreen(
                    urunId = urunId,
                    onGeriDon = { sekmeNavController.popBackStack() }
                )
            }

            composable(SEKME_ADMIN_KULLANICILAR) {
                AdminKullanicilarScreen(onGeriDon = { sekmeNavController.popBackStack() })
            }

            composable(SEKME_ADMIN_SIPARISLER) {
                AdminSiparislerScreen(onGeriDon = { sekmeNavController.popBackStack() })
            }
        }
    }
}

// alt menüden sekmeye geçiş
// popUpTo sekmeler üst üste birikmiyor geri tuşu ana sayfaya dönüyor
// launchSingleTop aynı sekmeye tekrar basınca ikinci kere açılmıyor
// saveState restoreState sekmeye dönünce kaydırma yeri falan korunuyor
private fun sekmeyeGit(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

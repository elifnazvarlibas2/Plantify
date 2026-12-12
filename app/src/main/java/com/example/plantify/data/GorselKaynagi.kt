package com.example.plantify.data

import androidx.annotation.DrawableRes

// firestoredaki gorsel alani uc sekilde olabilir
// hazir fotograf adi mesela monstera, ozel:zaman damgasi ya da bos
const val OZEL_GORSEL_ONEKI = "ozel:"

sealed interface GorselKaynagi {
    data class Hazir(@DrawableRes val resim: Int) : GorselKaynagi
    data object Ozel : GorselKaynagi
    data object Yok : GorselKaynagi
}

// ozel onek once bakilir sonra hazir harita sonra yok
fun gorselKaynagi(gorsel: String, hazirlar: Map<String, Int> = urunFotograflari): GorselKaynagi {
    if (gorsel.startsWith(OZEL_GORSEL_ONEKI)) return GorselKaynagi.Ozel
    val resim = hazirlar[gorsel] ?: return GorselKaynagi.Yok
    return GorselKaynagi.Hazir(resim)
}

fun ozelGorselDegeri(zaman: Long = System.currentTimeMillis()): String = "$OZEL_GORSEL_ONEKI$zaman"

// zaman damgasi degisince onbellek anahtari da degisir
fun onbellekAnahtari(urunId: String, gorsel: String): String = "$urunId|$gorsel"

// uzun kenar sinirin altindaysa buyutmez oran korunur her kenar en az 1
fun hedefBoyut(genislik: Int, yukseklik: Int, uzunKenar: Int = 800): Pair<Int, Int> {
    val enBuyuk = maxOf(genislik, yukseklik)
    if (enBuyuk <= uzunKenar) return genislik to yukseklik
    val oran = uzunKenar.toDouble() / enBuyuk
    return Math.round(genislik * oran).toInt().coerceAtLeast(1) to
        Math.round(yukseklik * oran).toInt().coerceAtLeast(1)
}

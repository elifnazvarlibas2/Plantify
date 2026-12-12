package com.example.plantify

import com.example.plantify.data.GorselKaynagi
import com.example.plantify.data.gorselKaynagi
import com.example.plantify.data.hedefBoyut
import com.example.plantify.data.onbellekAnahtari
import com.example.plantify.data.ozelGorselDegeri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class GorselKaynagiTest {
    private val hazirlar = mapOf("monstera" to 42)
    @Test fun ozelOnek() = assertEquals(GorselKaynagi.Ozel, gorselKaynagi("ozel:1700000000000", hazirlar))
    @Test fun bozukTsYineOzel() = assertEquals(GorselKaynagi.Ozel, gorselKaynagi("ozel:abc", hazirlar))
    @Test fun hazirFotograf() = assertEquals(GorselKaynagi.Hazir(42), gorselKaynagi("monstera", hazirlar))
    @Test fun bosVeBilinmeyen() {
        assertEquals(GorselKaynagi.Yok, gorselKaynagi("", hazirlar))
        assertEquals(GorselKaynagi.Yok, gorselKaynagi("silinmis_resim", hazirlar))
    }
    @Test fun ozelDeger() = assertEquals("ozel:5", ozelGorselDegeri(5))
    @Test fun anahtarTsIleDegisir() = assertNotEquals(onbellekAnahtari("a", "ozel:1"), onbellekAnahtari("a", "ozel:2"))
    @Test fun yatayBuyuk() = assertEquals(800 to 600, hedefBoyut(12000, 9000))
    @Test fun dikeyBuyuk() = assertEquals(600 to 800, hedefBoyut(3000, 4000))
    @Test fun kucukBuyutulmez() = assertEquals(500 to 300, hedefBoyut(500, 300))
    @Test fun panoramaSifirOlmaz() = assertEquals(800 to 1, hedefBoyut(8000, 10))
}

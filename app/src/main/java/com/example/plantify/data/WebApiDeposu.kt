package com.example.plantify.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// ödevde en az iki web api istendiği için iki tane kullandım
// open meteo hava durumu hesabım ekranında bitkiler için bugünün havası
// frankfurter güncel dolar kuru sepet ekranında toplamın dolar karşılığı
// ikisi de ücretsiz api key istemiyor cevap json geliyor org.json ile okuyorum

// open meteodan gelen hava bilgisi
data class HavaDurumu(
    val sicaklik: Double,    // derece
    val havaKodu: Int,       // 0 açık 3 bulutlu 61 yağmur gibi bir sayı
    val ruzgarHizi: Double   // km/saat
)

object WebApiDeposu {

    // kocaelinin konumu hava durumu buranın
    private const val ENLEM = 40.7654
    private const val BOYLAM = 29.9408

    // bir kere alıp burada saklıyorum her ekrana girişte internete gitmesin diye
    // değer gelince onu gösteren ekran kendiliğinden yenileniyor
    var havaDurumu by mutableStateOf<HavaDurumu?>(null)
        private set
    var havaYukleniyor by mutableStateOf(false)
        private set

    var dolarKuru by mutableStateOf<Double?>(null)   // 1 dolar kaç lira
        private set
    var kurYukleniyor by mutableStateOf(false)
        private set

    // open meteo hava durumu

    // suspend cevap gelene kadar bekliyor ama ekranı dondurmuyor ekranda LaunchedEffect içinden çağırıyorum
    // sorun olursa null kalıyor ekran alınamadı yazıyor
    suspend fun havaDurumunuYukle() {
        if (havaDurumu != null) return
        havaYukleniyor = true
        // Dispatchers.IO içindekiler arka planda çalışıyor android internet işini ana yerde yaptırmıyor çöküyor
        val sonuc = withContext(Dispatchers.IO) {
            try {
                val adres = "https://api.open-meteo.com/v1/forecast" +
                    "?latitude=$ENLEM&longitude=$BOYLAM" +
                    "&current=temperature_2m,weather_code,wind_speed_10m&timezone=auto"
                val cevap = JSONObject(internettenOku(adres))

                // cevap böyle geliyor { "current": { "temperature_2m": 2.0, "weather_code": 0, "wind_speed_10m": 3.8 } }
                val simdi = cevap.getJSONObject("current")
                HavaDurumu(
                    sicaklik = simdi.getDouble("temperature_2m"),
                    havaKodu = simdi.getInt("weather_code"),
                    ruzgarHizi = simdi.getDouble("wind_speed_10m")
                )
            } catch (hata: Exception) {
                null // internet yok ya da site cevap vermedi
            }
        }
        havaDurumu = sonuc
        havaYukleniyor = false
    }

    // frankfurter dolar kuru

    suspend fun dolarKurunuYukle() {
        if (dolarKuru != null) return
        kurYukleniyor = true
        val sonuc = withContext(Dispatchers.IO) {
            try {
                // base=USD 1 dolar kaç lira onu veriyor
                val adres = "https://api.frankfurter.dev/v1/latest?base=USD&symbols=TRY"
                val cevap = JSONObject(internettenOku(adres))

                // cevap böyle geliyor { "base": "USD", "date": "2026-12-08", "rates": { "TRY": 42.5 } }
                cevap.getJSONObject("rates").getDouble("TRY")
            } catch (hata: Exception) {
                null
            }
        }
        dolarKuru = sonuc
        kurYukleniyor = false
    }

    // adresin cevabını yazı olarak okuyor iki api de bunu kullanıyor
    private fun internettenOku(adres: String): String {
        val baglanti = URL(adres).openConnection() as HttpURLConnection
        // 10 saniyede cevap gelmezse vazgeçiyor yoksa internet yavaşken sürekli bekliyor
        baglanti.connectTimeout = 10_000
        baglanti.readTimeout = 10_000
        try {
            return baglanti.inputStream.bufferedReader().readText()
        } finally {
            baglanti.disconnect() // hata olsa bile bağlantıyı kapatıyor
        }
    }
}

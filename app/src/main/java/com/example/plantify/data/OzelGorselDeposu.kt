package com.example.plantify.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

// adminin galeriden yüklediği ürün fotoğrafları burada
// sıkıştırılıp firestoredaki urun_gorselleri koleksiyonunda blob olarak duruyor
object OzelGorselDeposu {

    val koleksiyon = Firebase.firestore.collection("urun_gorselleri")

    // önbellek bayt olarak ölçülür uygulama belleğinin sekizde biri kadar yer tutar
    // anahtar urunId ve gorsel değeri
    private val onbellek = object : LruCache<String, ImageBitmap>(
        (Runtime.getRuntime().maxMemory() / 8).toInt()
    ) {
        override fun sizeOf(key: String, value: ImageBitmap): Int = value.width * value.height * 4
    }

    // decode işleri ana iş parçacığını tutmasın diye ayrı bir kuyrukta
    private val arkaPlan = Executors.newSingleThreadExecutor()
    private val anaIsParcacigi = Handler(Looper.getMainLooper())

    // firestore belgesi 1 mb altında olmalı biz 900 bin baytın altında kalıyoruz
    private const val SINIR_BAYT = 900_000

    // fotoğrafı küçültüp webp olarak sıkıştırıyor sığmazsa ya da hata olursa null
    // ana iş parçacığında çağrılmaz
    fun sikistir(context: Context, uri: Uri): ByteArray? {
        return try {
            val kaynak = ImageDecoder.createSource(context.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(kaynak) { decoder, info, _ ->
                val (genislik, yukseklik) = hedefBoyut(info.size.width, info.size.height)
                decoder.setTargetSize(genislik, yukseklik)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
            var sonuc: ByteArray? = null
            try {
                for (kalite in intArrayOf(80, 65, 50, 35)) {
                    val cikis = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, kalite, cikis)
                    val bayt = cikis.toByteArray()
                    if (bayt.size < SINIR_BAYT) {
                        sonuc = bayt
                        break
                    }
                }
            } finally {
                // sıkıştırma bitince bitmap belleği hemen bırakılır
                bitmap.recycle()
            }
            sonuc
        } catch (hata: Exception) {
            null
        } catch (hata: OutOfMemoryError) {
            null
        }
    }

    // önce önbelleğe bakar yoksa firestoredan indirir belge yoksa ya da hata olursa null
    fun oku(urunId: String, gorsel: String, sonuc: (ImageBitmap?) -> Unit) {
        val anahtar = onbellekAnahtari(urunId, gorsel)
        val hazir = onbellek.get(anahtar)
        if (hazir != null) {
            sonuc(hazir)
            return
        }
        koleksiyon.document(urunId).get()
            .addOnSuccessListener(arkaPlan) { belge ->
                val bayt = belge.getBlob("veri")?.toBytes()
                if (bayt == null) Log.w("OzelGorselDeposu", "gorsel belgesi yok ya da veri bos: $urunId")
                val resim = bayt?.let { coz(it) }
                if (bayt != null && resim == null) Log.w("OzelGorselDeposu", "gorsel verisi acilamadi: $urunId")
                if (resim != null) onbellegePut(anahtar, resim)
                // callback ana iş parçacığında çünkü çağıranlar compose durumunu değiştiriyor
                anaIsParcacigi.post { sonuc(resim) }
            }
            .addOnFailureListener { hata ->
                Log.w("OzelGorselDeposu", "gorsel indirilemedi: $urunId", hata)
                anaIsParcacigi.post { sonuc(null) }
            }
    }

    // baytları bitmape çevirir hata ya da bellek yetmemesi olursa null
    internal fun coz(bayt: ByteArray): ImageBitmap? {
        return try {
            BitmapFactory.decodeByteArray(bayt, 0, bayt.size)?.asImageBitmap()
        } catch (hata: OutOfMemoryError) {
            Log.w("OzelGorselDeposu", "gorsel acilirken bellek yetmedi", hata)
            null
        }
    }

    // kaydedince adminin kendi telefonu fotoğrafı yeniden indirmesin diye
    // decode arka planda yapılır
    fun onbelleGeKoy(urunId: String, gorsel: String, bayt: ByteArray) {
        arkaPlan.execute {
            val resim = coz(bayt) ?: return@execute
            onbellegePut(onbellekAnahtari(urunId, gorsel), resim)
        }
    }

    // kapasiteden büyük resim bütün önbelleği boşaltmasın diye koyulmaz
    private fun onbellegePut(anahtar: String, resim: ImageBitmap) {
        if (resim.width * resim.height * 4 <= onbellek.maxSize()) onbellek.put(anahtar, resim)
    }
}

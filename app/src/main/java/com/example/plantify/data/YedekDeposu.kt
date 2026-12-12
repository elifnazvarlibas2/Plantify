package com.example.plantify.data

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import com.example.plantify.R
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.firestore
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// veritabanı yedeği ödev tesliminde istendi
// firebasein kendi yedek aracı ücretli o yüzden admin paneldeki yedek al butonu üç koleksiyonu okuyup
// tek json dosyası olarak telefonda İndirilenler/Plantify klasörüne kaydediyor dosya böyle görünüyor
// {
//   "yedekTarihi": "2026-12-08 21:30",
//   "kullanicilar": { "<belge id>": { "adSoyad": "Elif Naz", ... }, ... },
//   "urunler":      { "orkide": { "ad": "Orkide", ... }, ... },
//   "siparisler":   { "<belge id>": { "toplam": 1200.0, ... }, ... }
// }
object YedekDeposu {

    private val veritabani = Firebase.firestore

    // başarılıysa dosya adı geliyor başarısızsa dosya adı null hata mesajı geliyor
    fun yedekAl(context: Context, sonuc: (dosyaAdi: String?, hataMetniId: Int?) -> Unit) {
        val kullanicilarOkuma = veritabani.collection("kullanicilar").get()
        val urunlerOkuma = veritabani.collection("urunler").get()
        val siparislerOkuma = veritabani.collection("siparisler").get()

        // whenAllSuccess üç okuma da bitince çalışıyor biri bile olmazsa hata
        Tasks.whenAllSuccess<QuerySnapshot>(kullanicilarOkuma, urunlerOkuma, siparislerOkuma)
            .addOnSuccessListener { sonuclar ->
                val simdi = Date()
                val yedek = JSONObject()
                yedek.put("yedekTarihi", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(simdi))
                yedek.put("kullanicilar", koleksiyonuJsonaCevir(sonuclar[0]))
                yedek.put("urunler", koleksiyonuJsonaCevir(sonuclar[1]))
                yedek.put("siparisler", koleksiyonuJsonaCevir(sonuclar[2]))

                val dosyaAdi = "plantify_yedek_" + SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US).format(simdi) + ".json"
                // toString(2) json okunaklı olsun diye girintili yazıyor
                val kaydedildi = indirilenlereKaydet(context, dosyaAdi, yedek.toString(2))
                if (kaydedildi) {
                    sonuc(dosyaAdi, null)
                } else {
                    sonuc(null, R.string.hata_yedek_kaydedilemedi)
                }
            }
            .addOnFailureListener { hata -> sonuc(null, firebaseHataMetni(hata)) }
    }

    // koleksiyondaki bütün belgeleri jsona çeviriyor
    private fun koleksiyonuJsonaCevir(koleksiyon: QuerySnapshot): JSONObject {
        val json = JSONObject()
        for (belge in koleksiyon.documents) {
            json.put(belge.id, degeriJsonaCevir(belge.data))
        }
        return json
    }

    // firestoredan gelen değeri jsona uygun yapıyor
    // siparişteki ürünler gibi iç içe şeyler olabildiği için kendini tekrar çağırıyor
    private fun degeriJsonaCevir(deger: Any?): Any? {
        if (deger is Map<*, *>) {
            val json = JSONObject()
            for ((anahtar, icDeger) in deger) {
                json.put(anahtar.toString(), degeriJsonaCevir(icDeger))
            }
            return json
        }
        if (deger is List<*>) {
            val dizi = JSONArray()
            for (icDeger in deger) {
                dizi.put(degeriJsonaCevir(icDeger))
            }
            return dizi
        }
        if (deger is Timestamp) {
            // firestore tarihi jsona direkt yazılmıyor yazıya çeviriyorum
            return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(deger.toDate())
        }
        if (deger == null) {
            return JSONObject.NULL
        }
        return deger // yazı sayı true false olduğu gibi kalıyor
    }

    // dosyayı İndirilenler/Plantify klasörüne kaydediyor
    // MediaStore ile ortak klasörlere yazılıyor android 10 dan sonra izin istemeye gerek yok
    private fun indirilenlereKaydet(context: Context, dosyaAdi: String, icerik: String): Boolean {
        val bilgiler = ContentValues()
        bilgiler.put(MediaStore.Downloads.DISPLAY_NAME, dosyaAdi)
        bilgiler.put(MediaStore.Downloads.MIME_TYPE, "application/json")
        bilgiler.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Plantify")

        val cozumleyici = context.contentResolver
        val dosyaAdresi = cozumleyici.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, bilgiler) ?: return false
        val cikis = cozumleyici.openOutputStream(dosyaAdresi) ?: return false
        // use yazma bitince hata olsa da dosyayı kapatıyor
        cikis.use { it.write(icerik.toByteArray()) }
        return true
    }
}

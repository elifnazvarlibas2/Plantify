package com.example.plantify.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.plantify.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore

// sipariş verirken stok yetmezse bu hatayı atıyorum aşağıda siparisVer de kullanılıyor
class StokYetersizHatasi : Exception()

// siparişlerle ilgili firestore işleri
object OrderManager {

    private val siparislerKoleksiyonu = Firebase.firestore.collection("siparisler")
    private val urunlerKoleksiyonu = Firebase.firestore.collection("urunler")

    // giriş yapan kişinin kendi siparişleri en yenisi üstte
    val siparislerim = mutableStateListOf<Order>()

    var yukleniyor by mutableStateOf(true)
        private set

    var hataMetniId by mutableStateOf<Int?>(null)
        private set

    private var dinleyici: ListenerRegistration? = null

    // admin için bütün siparişler
    val tumSiparisler = mutableStateListOf<Order>()
    var tumSiparislerYukleniyor by mutableStateOf(true)
        private set
    private var tumSiparislerDinleyici: ListenerRegistration? = null

    // sepetteki ürünlerle sipariş veriyor stokları düşürüp siparişi firestorea yazıyor
    // runTransaction içindekiler tek iş gibi yapılıyor ya hepsi olur ya hiçbiri
    // mesela son orkideyi aynı anda iki kişi alırsa biri geri çevriliyor stok eksiye düşmüyor
    fun siparisVer(sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = HesapDeposu.kullaniciId()
        if (uid == null || CartManager.items.isEmpty()) {
            sonuc(R.string.hata_bilinmeyen)
            return
        }

        // sepetin o anki kopyası işlem sürerken sepet değişse de bu değişmiyor
        val sepet = CartManager.items.toList()

        // yeni sipariş belgesi document() rastgele bir id veriyor
        val yeniBelge = siparislerKoleksiyonu.document()
        val siparisUrunleri = mutableListOf<OrderItem>()
        for (satir in sepet) {
            siparisUrunleri.add(OrderItem(satir.urunId, satir.ad, satir.fiyat, satir.adet))
        }
        val siparis = Order(
            id = yeniBelge.id,
            kullaniciId = uid,
            kullaniciAdSoyad = HesapDeposu.aktifKullanici?.adSoyad ?: "",
            urunler = siparisUrunleri,
            toplam = CartManager.getTotalPrice(),
            durum = DURUM_BEKLIYOR,
            tarih = Timestamp.now()
        )

        Firebase.firestore.runTransaction { islem ->
            // önce her ürünün güncel stoğunu okuyorum burada önce okuma sonra yazma yapılmalı
            val yeniStoklar = mutableMapOf<String, Long>()
            for (satir in sepet) {
                val urunBelgesi = islem.get(urunlerKoleksiyonu.document(satir.urunId))
                val stok = urunBelgesi.getLong("adet") ?: 0
                if (stok < satir.adet) {
                    // stok yetmiyor işlem duruyor hiçbir şey yazılmıyor
                    throw StokYetersizHatasi()
                }
                yeniStoklar[satir.urunId] = stok - satir.adet
            }

            // sonra stokları düşürüyorum
            for ((urunId, yeniStok) in yeniStoklar) {
                islem.update(urunlerKoleksiyonu.document(urunId), "adet", yeniStok)
            }

            // en son siparişi yazıyorum
            islem.set(yeniBelge, siparis)

            null // bir şey döndürmesi gerekiyor döndürecek bir şey yok
        }
            .addOnSuccessListener {
                CartManager.clearCart()
                sonuc(null)
            }
            .addOnFailureListener { hata ->
                if (hata is StokYetersizHatasi || hata.cause is StokYetersizHatasi) {
                    sonuc(R.string.hata_siparis_stok_yetersiz)
                } else {
                    sonuc(firebaseHataMetni(hata))
                }
            }
    }

    // onaylanmamış siparişi iptal ediyor sipariş siliniyor ürünler stoğa geri dönüyor
    fun siparisIptal(siparis: Order, sonuc: (hataMetniId: Int?) -> Unit) {
        Firebase.firestore.runTransaction { islem ->
            // aynı ürün siparişte iki satırda olabilir önce toplam adetleri buluyorum
            val geriEklenecek = mutableMapOf<String, Int>()
            for (urun in siparis.urunler) {
                geriEklenecek[urun.urunId] = (geriEklenecek[urun.urunId] ?: 0) + urun.adet
            }
            // önce okuma sonra yazma
            val guncelStoklar = mutableMapOf<String, Long>()
            for (urunId in geriEklenecek.keys) {
                val urunBelgesi = islem.get(urunlerKoleksiyonu.document(urunId))
                // ürün bu arada silindiyse stoğuna bir şey eklemiyorum
                if (urunBelgesi.exists()) {
                    guncelStoklar[urunId] = urunBelgesi.getLong("adet") ?: 0
                }
            }
            for ((urunId, stok) in guncelStoklar) {
                islem.update(urunlerKoleksiyonu.document(urunId), "adet", stok + geriEklenecek.getValue(urunId))
            }
            islem.delete(siparislerKoleksiyonu.document(siparis.id))
            null
        }
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // giriş yapan kişinin siparişlerini dinliyor admin onaylayınca burada da kendiliğinden onaylandı oluyor
    fun dinlemeyeBasla() {
        if (dinleyici != null) return
        val uid = HesapDeposu.kullaniciId() ?: return

        // whereEqualTo sadece bu kişinin siparişlerini getiriyor
        dinleyici = siparislerKoleksiyonu
            .whereEqualTo("kullaniciId", uid)
            .addSnapshotListener { sonuc, hata ->
                if (hata != null) {
                    hataMetniId = firebaseHataMetni(hata)
                    yukleniyor = false
                    return@addSnapshotListener
                }
                val yeniListe = belgelerdenSiparisler(sonuc?.documents ?: emptyList())
                siparislerim.clear()
                siparislerim.addAll(yeniListe)
                hataMetniId = null
                yukleniyor = false
            }
    }

    // admin için bütün siparişleri dinliyor
    fun tumSiparisleriDinle() {
        if (tumSiparislerDinleyici != null) return
        tumSiparislerDinleyici = siparislerKoleksiyonu.addSnapshotListener { sonuc, hata ->
            if (hata != null) {
                hataMetniId = firebaseHataMetni(hata)
                tumSiparislerYukleniyor = false
                return@addSnapshotListener
            }
            val yeniListe = belgelerdenSiparisler(sonuc?.documents ?: emptyList())
            tumSiparisler.clear()
            tumSiparisler.addAll(yeniListe)
            tumSiparislerYukleniyor = false
        }
    }

    // admin siparişi onaylıyor durum beklemededen onaylandıya geçiyor
    fun siparisOnayla(siparisId: String, sonuc: (hataMetniId: Int?) -> Unit) {
        siparislerKoleksiyonu.document(siparisId).update("durum", DURUM_ONAYLANDI)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // çıkış yaparken çağırıyorum
    fun dinlemeyiBirak() {
        dinleyici?.remove()
        dinleyici = null
        siparislerim.clear()
        yukleniyor = true
        hataMetniId = null

        tumSiparislerDinleyici?.remove()
        tumSiparislerDinleyici = null
        tumSiparisler.clear()
        tumSiparislerYukleniyor = true
    }

    // belgeleri Order a çevirip en yenisi üstte sıralıyor
    private fun belgelerdenSiparisler(belgeler: List<DocumentSnapshot>): List<Order> {
        val liste = mutableListOf<Order>()
        for (belge in belgeler) {
            // bozuk bir sipariş belgesi bütün listeyi çökertmesin diye try
            try {
                val siparis = belge.toObject(Order::class.java)
                if (siparis != null) {
                    siparis.id = belge.id
                    liste.add(siparis)
                }
            } catch (hata: Exception) {
                // bu belge okunamadı atlıyorum
            }
        }
                liste.sortByDescending { it.tarih?.seconds ?: 0 }
        return liste
    }
}

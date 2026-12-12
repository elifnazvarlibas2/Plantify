package com.example.plantify.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import java.text.Collator
import java.util.Locale

// ürünlerle ilgili firestore işleri burada ekranlar firestorea direkt gitmiyor buraya soruyor
object UrunDeposu {

    // firestoredaki urunler koleksiyonu
    private val urunlerKoleksiyonu = Firebase.firestore.collection("urunler")

    // firestoredan gelen bütün ürünler satıştan kaldırılanlar da var ekranlar kendisi ayıklıyor
    // liste değişince ekranlar kendiliğinden yenileniyor
    val urunler = mutableStateListOf<Plant>()

    // liste gelene kadar true bu sırada ekranda dönen yükleniyor simgesi çıkıyor
    var yukleniyor by mutableStateOf(true)
        private set

    // ürünler okunamadıysa hata mesajı sorun yoksa null
    var hataMetniId by mutableStateOf<Int?>(null)
        private set

    // dinlemeyi sonra bırakabilmek için saklıyorum
    private var dinleyici: ListenerRegistration? = null

    // ürünleri okuyup dinlemeye devam ediyor admin ürünü değiştirince ya da stok düşünce liste kendiliğinden güncelleniyor
    // giriş yaptıktan sonra çağırıyorum
    fun dinlemeyeBasla() {
        if (dinleyici != null) return // zaten dinliyoruz

        dinleyici = urunlerKoleksiyonu.addSnapshotListener { sonuc, hata ->
            // bu kısım ilk okumada ve her değişiklikte tekrar çalışıyor
            if (hata != null) {
                hataMetniId = firebaseHataMetni(hata)
                yukleniyor = false
                return@addSnapshotListener
            }

            val yeniListe = mutableListOf<Plant>()
            if (sonuc != null) {
                for (belge in sonuc.documents) {
                    val urun = belgedenUrun(belge)
                    if (urun != null) {
                        yeniListe.add(urun)
                    }
                }
            }

            // ada göre sıralama Collator türkçe harfleri doğru sıraya koyuyor yoksa ş ile başlayanlar en sona düşüyor
            val turkceSiralama = Collator.getInstance(Locale.forLanguageTag("tr"))
            yeniListe.sortWith { a, b -> turkceSiralama.compare(a.ad, b.ad) }

            urunler.clear()
            urunler.addAll(yeniListe)
            hataMetniId = null
            yukleniyor = false
        }
    }

    // çıkış yaparken dinlemeyi bırakıp listeyi temizliyor
    fun dinlemeyiBirak() {
        dinleyici?.remove()
        dinleyici = null
        urunler.clear()
        yukleniyor = true
        hataMetniId = null
    }

    // ürün detay ekranı için id den ürünü buluyor yoksa null
    fun urunBul(id: String): Plant? {
        return urunler.find { it.id == id }
    }

    // admin işlemleri

    // yeni ürün için kayıttan önce belge id si ayırır
    fun yeniUrunId(): String = urunlerKoleksiyonu.document().id

    // id boşsa yeni ürün firestore yeni id veriyor doluysa eski ürünün üstüne yazıyor
    // ürün ve fotoğraf tek batch içinde yazılır ürün olmayan fotoğrafa işaret etmesin
    fun urunKaydet(
        urun: Plant,
        yeniFotograf: ByteArray?,
        eskiGorsel: String,
        sonuc: (hataMetniId: Int?, kaydedilen: Plant?) -> Unit
    ) {
        val belge = if (urun.id.isEmpty()) urunlerKoleksiyonu.document() else urunlerKoleksiyonu.document(urun.id)
        val gorselBelgesi = OzelGorselDeposu.koleksiyon.document(belge.id)
        val yeniGorsel = if (yeniFotograf != null) ozelGorselDegeri() else urun.gorsel
        val kaydedilecek = urun.copy(id = belge.id, gorsel = yeniGorsel)

        val toplu = Firebase.firestore.batch()
        if (yeniFotograf != null) {
            toplu.set(gorselBelgesi, mapOf("veri" to Blob.fromBytes(yeniFotograf)))
        } else if (eskiGorsel.startsWith(OZEL_GORSEL_ONEKI) && !yeniGorsel.startsWith(OZEL_GORSEL_ONEKI)) {
            toplu.delete(gorselBelgesi)
        }
        toplu.set(belge, kaydedilecek)
        toplu.commit()
            .addOnSuccessListener {
                if (yeniFotograf != null) {
                    OzelGorselDeposu.onbelleGeKoy(belge.id, yeniGorsel, yeniFotograf)
                }
                sonuc(null, kaydedilecek)
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata), null) }
    }

    // ürünle birlikte fotoğraf belgesi de silinir belge yoksa silme zararsız
    fun urunSil(urunId: String, sonuc: (hataMetniId: Int?) -> Unit) {
        val toplu = Firebase.firestore.batch()
        toplu.delete(urunlerKoleksiyonu.document(urunId))
        toplu.delete(OzelGorselDeposu.koleksiyon.document(urunId))
        toplu.commit()
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // true satışa sunar false satıştan kaldırır
    fun satistaDegistir(urunId: String, satista: Boolean, sonuc: (hataMetniId: Int?) -> Unit) {
        urunlerKoleksiyonu.document(urunId).update("satista", satista)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // OrnekUrunler.kt deki 21 ürünü firestorea yazıyor
    // batch hepsini tek seferde gönderiyor ya hepsi yazılıyor ya hiçbiri
    fun ornekUrunleriYukle(sonuc: (hataMetniId: Int?) -> Unit) {
        val toplu = Firebase.firestore.batch()
        for (urun in ornekUrunler) {
            toplu.set(urunlerKoleksiyonu.document(urun.id), urun)
            // üstüne yazılan örnek ürünün eski özel fotoğrafı yetim kalmasın
            toplu.delete(OzelGorselDeposu.koleksiyon.document(urun.id))
        }
        toplu.commit()
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }
}

// belgeyi Plant a çeviriyor adı olmayan bozuk belgeleri atlıyor
// toObject alan adları aynı olan her şeyi dolduruyor
private fun belgedenUrun(belge: DocumentSnapshot): Plant? {
    // bozuk bir belge bütün listeyi çökertmesin diye try
    val urun = try {
        belge.toObject(Plant::class.java)
    } catch (hata: Exception) {
        null
    } ?: return null
    if (urun.ad.isEmpty()) return null
    urun.id = belge.id
    return urun
}

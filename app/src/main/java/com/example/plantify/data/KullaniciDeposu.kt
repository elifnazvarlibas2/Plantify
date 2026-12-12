package com.example.plantify.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.Firebase
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import java.text.Collator
import java.util.Locale

// adminin kullanıcı yönetimi kısmı tüm kullanıcıları görme düzenleme rol verme dondurma silme
// kişinin kendi hesabıyla ilgili şeyler giriş hesabım falan HesapDeposu nda
// uygulama başkasının firebase hesabını silemiyor ücretli plan lazım
// o yüzden silme ve dondurmayı belgeye işaret koyarak yaptım girişte HesapDeposu buna bakıp içeri almıyor
object KullaniciDeposu {

    private val kullanicilarKoleksiyonu = Firebase.firestore.collection("kullanicilar")

    // tüm kullanıcılar ada göre sıralı
    val kullanicilar = mutableStateListOf<Kullanici>()

    var yukleniyor by mutableStateOf(true)
        private set

    var hataMetniId by mutableStateOf<Int?>(null)
        private set

    private var dinleyici: ListenerRegistration? = null

    // tüm kullanıcıları okuyup dinliyor değişiklik olunca liste kendiliğinden güncelleniyor
    fun dinlemeyeBasla() {
        if (dinleyici != null) return
        dinleyici = kullanicilarKoleksiyonu.addSnapshotListener { sonuc, hata ->
            if (hata != null) {
                hataMetniId = firebaseHataMetni(hata)
                yukleniyor = false
                return@addSnapshotListener
            }
            val yeniListe = mutableListOf<Kullanici>()
            if (sonuc != null) {
                for (belge in sonuc.documents) {
                    val kullanici = belgedenKullanici(belge)
                    if (kullanici != null) {
                        yeniListe.add(kullanici)
                    }
                }
            }
            // Collator türkçe harfleri doğru sıraya koyuyor
            val turkceSiralama = Collator.getInstance(Locale.forLanguageTag("tr"))
            yeniListe.sortWith { a, b -> turkceSiralama.compare(a.adSoyad, b.adSoyad) }
            kullanicilar.clear()
            kullanicilar.addAll(yeniListe)
            hataMetniId = null
            yukleniyor = false
        }
    }

    fun dinlemeyiBirak() {
        dinleyici?.remove()
        dinleyici = null
        kullanicilar.clear()
        yukleniyor = true
        hataMetniId = null
    }

    // admin bir kullanıcının ad soyadını düzeltiyor
    fun adSoyadGuncelle(kullaniciId: String, adSoyad: String, sonuc: (hataMetniId: Int?) -> Unit) {
        kullanicilarKoleksiyonu.document(kullaniciId).update("adSoyad", adSoyad)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // admin yapar ya da normal kullanıcıya çevirir
    fun rolDegistir(kullaniciId: String, yeniRol: String, sonuc: (hataMetniId: Int?) -> Unit) {
        kullanicilarKoleksiyonu.document(kullaniciId).update("rol", yeniRol)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // true dondurur false dondurmayı kaldırır
    fun dondur(kullaniciId: String, donduruldu: Boolean, sonuc: (hataMetniId: Int?) -> Unit) {
        kullanicilarKoleksiyonu.document(kullaniciId).update("donduruldu", donduruldu)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // true siler false geri alır belge silinmiyor sadece silindi diye işaretleniyor
    fun sil(kullaniciId: String, silindi: Boolean, sonuc: (hataMetniId: Int?) -> Unit) {
        kullanicilarKoleksiyonu.document(kullaniciId).update("silindi", silindi)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }
}

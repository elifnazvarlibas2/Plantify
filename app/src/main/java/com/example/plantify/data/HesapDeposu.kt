package com.example.plantify.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.plantify.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.firestore

// kayıt giriş çıkış ve profil işleri burada ekranlar firebasee direkt gitmiyor buraya soruyor
// authentication e-posta ve şifreyi tutuyor firestore da ad soyad rol gibi bilgileri kullanicilar koleksiyonunda
// firebase internete gidip geldiği için cevap hemen gelmiyor iş bitince sonuc çağrılıyor
// sonuc null ise başarılı değilse strings.xml deki hata mesajı
object HesapDeposu {

    // useAppLanguage şifre sıfırlama gibi mailler telefonun dilinde türkçe gelsin diye
    private val auth = Firebase.auth.apply { useAppLanguage() }

    // firestoredaki kullanicilar koleksiyonu
    private val kullanicilar = Firebase.firestore.collection("kullanicilar")

    // uygulamanın ilk sürümü kullanıcıları users koleksiyonuna yazıyordu
    // eski kullanıcı ilk girişte adını buradan alıyor kurallar sadece kendi belgesini okumaya izin veriyor
    private val eskiKullanicilar = Firebase.firestore.collection("users")

    // giriş yapan kişinin bilgileri giriş yoksa null
    // değişince bunu gösteren ekranlar kendiliğinden yenileniyor mesela hesabım ekranındaki ad
    // private set sadece bu dosya değiştirebilsin ekranlar sadece okusun diye
    var aktifKullanici by mutableStateOf<Kullanici?>(null)
        private set

    // daha önce giriş yapılmış mı firebase telefonda hatırlıyor
    fun girisYapildiMi(): Boolean = auth.currentUser != null

    // giriş yapan kişinin id si giriş yoksa null
    fun kullaniciId(): String? = auth.currentUser?.uid

    // giriş yapan admin mi yönetim paneli butonu buna bakıyor
    fun adminMi(): Boolean = aktifKullanici?.rol == ROL_ADMIN

    fun kayitOl(adSoyad: String, eposta: String, sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        auth.createUserWithEmailAndPassword(eposta, sifre)
            .addOnSuccessListener { kayit ->
                val uid = kayit.user?.uid ?: ""
                val yeniKullanici = Kullanici(
                    id = uid,
                    adSoyad = adSoyad,
                    eposta = eposta,
                    kayitTarihi = Timestamp.now()
                )
                // bilgileri kullanicilar/{uid} belgesine yazıyorum belge adı kullanıcının id si
                kullanicilar.document(uid).set(yeniKullanici)
                    .addOnCompleteListener {
                        // belge yazılamasa da hesap açılmış oluyor o zaman ilk girişte bilgileriYukle oluşturuyor

                        // firebase kayıttan sonra otomatik giriş yapıyor kullanıcı girişe dönüp kendi girsin diye çıkış yaptırıyorum
                        auth.signOut()
                        sonuc(null)
                    }
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    fun girisYap(eposta: String, sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        auth.signInWithEmailAndPassword(eposta, sifre)
            // şifre doğruysa bilgileri okuyor hesap dondurulmuş ya da silinmiş mi ona da orada bakıyor
            .addOnSuccessListener { bilgileriYukle(sonuc) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // kişinin bilgilerini okuyup aktifKullanici ya koyuyor girişte ve uygulama giriş yapılmış açılınca çağrılıyor
    // hesap silinmiş dondurulmuş ya da okunamadıysa çıkış yaptırıyor
    fun bilgileriYukle(sonuc: (hataMetniId: Int?) -> Unit) {
        val firebaseKullanicisi = auth.currentUser
        if (firebaseKullanicisi == null) {
            sonuc(R.string.hata_bilinmeyen)
            return
        }
        val belgeAdresi = kullanicilar.document(firebaseKullanicisi.uid)

        belgeAdresi.get()
            .addOnSuccessListener { belge ->
                val bilgiler = belgedenKullanici(belge)

                if (bilgiler == null) {
                    // hesap var ama belge yok ya ilk sürümde kayıt olmuş ya da kayıtta yazılamamış
                    belgeOlustur(firebaseKullanicisi.uid, firebaseKullanicisi.email ?: "", sonuc)
                } else if (bilgiler.silindi) {
                    cikisYap()
                    sonuc(R.string.hata_hesap_silindi)
                } else if (bilgiler.donduruldu) {
                    cikisYap()
                    sonuc(R.string.hata_hesap_donduruldu)
                } else {
                    // e-posta hesabımdan değiştiyse firestoredaki eski kaldıysa burada güncelliyorum
                    val guncelEposta = firebaseKullanicisi.email
                    if (guncelEposta != null && guncelEposta != bilgiler.eposta) {
                        bilgiler.eposta = guncelEposta
                        belgeAdresi.update("eposta", guncelEposta)
                    }
                    aktifKullanici = bilgiler

                    if (!bilgiler.aktif) {
                        // üyeliği kendi pasifleştirmiş çıkış yaptırmıyorum giriş ekranı hesabı tekrar açmak ister misin diye soruyor
                        sonuc(R.string.hesap_pasif_soru)
                    } else {
                        sonuc(null)
                    }
                }
            }
            .addOnFailureListener { hata ->
                cikisYap()
                sonuc(firebaseHataMetni(hata))
            }
    }

    // kullanicilar da belgesi olmayan kişiye belge açıyor
    // ilk sürümde kayıt olanların adı eski users belgesinde duruyor varsa onu alıyorum yoksa ad boş kalıyor hesabımdan yazabilir
    // rol hep user başlıyor kurallar kişinin kendini admin yapmasına izin vermiyor
    private fun belgeOlustur(uid: String, eposta: String, sonuc: (hataMetniId: Int?) -> Unit) {
        eskiKullanicilar.document(uid).get()
            // eski belge okunsa da okunamasa da yeni belgeyi açıyorum addOnCompleteListener ikisinde de çalışıyor
            .addOnCompleteListener { okuma ->
                val eskiAd = if (okuma.isSuccessful) okuma.result?.getString("fullName") ?: "" else ""
                val yeniKullanici = Kullanici(
                    id = uid,
                    adSoyad = eskiAd,
                    eposta = eposta,
                    kayitTarihi = Timestamp.now()
                )
                kullanicilar.document(uid).set(yeniKullanici)
                    .addOnSuccessListener {
                        aktifKullanici = yeniKullanici
                        sonuc(null)
                    }
                    .addOnFailureListener { hata ->
                        cikisYap()
                        sonuc(firebaseHataMetni(hata))
                    }
            }
    }

    // profil işlemleri AccountScreen kullanıyor

    // ad soyadı güncelliyor
    fun adSoyadGuncelle(adSoyad: String, sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = kullaniciId() ?: return sonuc(R.string.hata_bilinmeyen)
        // update sadece verilen alanı değiştiriyor rol eposta falan aynı kalıyor
        kullanicilar.document(uid).update("adSoyad", adSoyad)
            .addOnSuccessListener {
                // copy adı değişmiş kopyası ekran bunu görünce yenileniyor
                aktifKullanici = aktifKullanici?.copy(adSoyad = adSoyad)
                sonuc(null)
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // e-posta değiştirme önce şifreyi tekrar soruyor sonra yeni adrese doğrulama maili gidiyor
    // linke tıklanınca adres değişiyor firebase çıkış yaptırıyor yeni mail ile tekrar giriş yapılıyor
    fun epostaDegistir(yeniEposta: String, sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        yenidenDogrula(sifre) { hataId ->
            if (hataId != null) {
                sonuc(hataId)
            } else {
                auth.currentUser!!.verifyBeforeUpdateEmail(yeniEposta)
                    .addOnSuccessListener { sonuc(null) }
                    .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
            }
        }
    }

    // önce eski şifreyi kontrol ediyor sonra yenisini kaydediyor
    fun sifreDegistir(eskiSifre: String, yeniSifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        yenidenDogrula(eskiSifre) { hataId ->
            if (hataId != null) {
                sonuc(hataId)
            } else {
                auth.currentUser!!.updatePassword(yeniSifre)
                    .addOnSuccessListener { sonuc(null) }
                    .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
            }
        }
    }

    // şifre sıfırlama maili gönderiyor şifremi unuttum ve hesabımdaki buton kullanıyor
    // adres kayıtlı olmasa da gönderildi diyor kimin üye olduğu anlaşılmasın diye
    fun sifreSifirlamaGonder(eposta: String, sonuc: (hataMetniId: Int?) -> Unit) {
        auth.sendPasswordResetEmail(eposta)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // üyeliği geçici kapatıyor aktif false olup çıkış yapılıyor tekrar girince hesabı açmak ister misin diye soruyor
    fun uyeligiPasiflestir(sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = kullaniciId() ?: return sonuc(R.string.hata_bilinmeyen)
        kullanicilar.document(uid).update("aktif", false)
            .addOnSuccessListener {
                cikisYap()
                sonuc(null)
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // girişte evet hesabımı aç denince pasif hesabı tekrar açıyor
    fun hesabiEtkinlestir(sonuc: (hataMetniId: Int?) -> Unit) {
        val uid = kullaniciId() ?: return sonuc(R.string.hata_bilinmeyen)
        kullanicilar.document(uid).update("aktif", true)
            .addOnSuccessListener {
                aktifKullanici = aktifKullanici?.copy(aktif = true)
                sonuc(null)
            }
            .addOnFailureListener { hata -> sonuc(firebaseHataMetni(hata)) }
    }

    // e-posta ve şifre değiştirmeden önce firebase şifreyi tekrar istiyor
    private fun yenidenDogrula(sifre: String, sonuc: (hataMetniId: Int?) -> Unit) {
        val kullanici = auth.currentUser
        val eposta = kullanici?.email
        if (kullanici == null || eposta == null) {
            sonuc(R.string.hata_bilinmeyen)
            return
        }
        val kimlik = EmailAuthProvider.getCredential(eposta, sifre)
        kullanici.reauthenticate(kimlik)
            .addOnSuccessListener { sonuc(null) }
            .addOnFailureListener { hata ->
                // burada yanlış şifre şu anki şifre yanlış demek
                if (hata is FirebaseAuthInvalidCredentialsException) {
                    sonuc(R.string.hata_mevcut_sifre_yanlis)
                } else {
                    sonuc(firebaseHataMetni(hata))
                }
            }
    }

    fun cikisYap() {
        // önce dinlemeleri bırakıyorum çıkış yapınca firestore okumaya izin vermiyor hata veriyordu
        UrunDeposu.dinlemeyiBirak()
        OrderManager.dinlemeyiBirak()
        KullaniciDeposu.dinlemeyiBirak()
        auth.signOut()
        aktifKullanici = null
        // başka biri giriş yaparsa öncekinin sepetini görmesin
        CartManager.clearCart()
    }
}

// belgeyi Kullanici ya çeviriyor belge yoksa null
// KullaniciDeposu da bunu kullanıyor
fun belgedenKullanici(belge: DocumentSnapshot): Kullanici? {
    // toObject alan adları aynı olan her şeyi dolduruyor
    val kullanici = belge.toObject(Kullanici::class.java) ?: return null
    kullanici.id = belge.id
    return kullanici
}

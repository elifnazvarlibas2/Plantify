package com.example.plantify.data

// ana sayfadaki bir ürünün bilgileri bitki saksı ya da vitamin
// ürünler firestoredaki urunler koleksiyonunda duruyor admin uygulamadan ekleyip değiştirebiliyor
// alan adları firestore kurallarındakiyle aynı olmalı mesela kurallar sipariş verene sadece adet i değiştirme izni veriyor
// alanlar neden var ve varsayılan değerli Kullanici.kt de yazdım
data class Plant(
    var id: String = "",                       // firestoredaki belge adı mesela monstera-deliciosa
    var ad: String = "",                       // kartta görünen ad
    var kategori: String = KATEGORI_EV_BITKILERI,
    var fiyat: Double = 0.0,                   // tl
    var adet: Int = 0,                         // stok kaç tane kaldı
    var aciklama: String = "",                 // ürün detayda görünen açıklama
    var satista: Boolean = true,               // admin satıştan kaldırırsa false olur kullanıcılar görmez
    var gorsel: String = ""                    // fotoğrafın adı mesela monstera UrunGorselleri.kt ye bak
) {
    fun tukendiMi(): Boolean = adet <= 0
}

// kategoriler ana sayfadaki sekmelerle aynı sırada firestorea bu yazılar kaydediliyor
const val KATEGORI_EV_BITKILERI = "Ev Bitkileri"
const val KATEGORI_SUKULENTLER = "Sukulentler"
const val KATEGORI_SAKSILAR = "Saksılar"
const val KATEGORI_VITAMINLER = "Bitki Vitaminleri"

val kategoriler = listOf(KATEGORI_EV_BITKILERI, KATEGORI_SUKULENTLER, KATEGORI_SAKSILAR, KATEGORI_VITAMINLER)

package com.example.plantify.ui.screens

import android.util.Patterns
import androidx.annotation.StringRes
import com.example.plantify.R

// giriş kayıt ve hesabım ekranının ortak kontrolleri hepsi aynı kuralları kullansın diye burada
// sorun yoksa null döndürüyor varsa strings.xml deki hata mesajını
// her şey doğruysa ekran firebasee gidiyor

// firebase de en az 6 karakter şifre istiyor
const val EN_AZ_SIFRE_UZUNLUGU = 6

@StringRes
fun epostaKontrol(eposta: String): Int? {
    if (eposta.isEmpty()) { // empty boş mu dolu mu kontrol eden kod
        return R.string.hata_eposta_bos
    }
    // Patterns.EMAIL_ADDRESS androidin hazır e-posta kontrolü adresin tamamına bakıyor
    if (!Patterns.EMAIL_ADDRESS.matcher(eposta).matches()) {
        return R.string.hata_eposta_gecersiz
    }
    return null
}

@StringRes
fun sifreKontrol(sifre: String): Int? {
    if (sifre.isEmpty()) {
        return R.string.hata_sifre_bos
    }
    if (sifre.length < EN_AZ_SIFRE_UZUNLUGU) {
        return R.string.hata_sifre_kisa
    }
    return null
}

// ad soyad tek kutuda en az iki harf olsun
@StringRes
fun adSoyadKontrol(adSoyad: String): Int? {
    if (adSoyad.isEmpty()) {
        return R.string.hata_ad_soyad_bos
    }
    if (adSoyad.length < 2) {
        return R.string.hata_ad_soyad_kisa
    }
    return null
}

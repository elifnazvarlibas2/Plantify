package com.example.plantify.data

import com.google.firebase.Timestamp

// firestoredaki kullanicilar koleksiyonunda her kullanıcının bir belgesi var bu sınıf o belge
// alan adları firestore kurallarındakiyle aynı olmalı yoksa kurallar kaydetmeye izin vermiyor
// firestore önce boş nesne oluşturup sonra alanları dolduruyor o yüzden hepsi var ve hepsinin varsayılan değeri var
data class Kullanici(
    var id: String = "",              // firebasein verdiği kullanıcı id si belge adıyla aynı
    var adSoyad: String = "",         // kayıtta ad soyad tek kutuda
    var eposta: String = "",
    var rol: String = ROL_USER,       // user ya da admin
    var aktif: Boolean = true,        // kullanıcı üyeliğini kendi pasifleştirirse false
    var donduruldu: Boolean = false,  // admin dondurursa true
    var silindi: Boolean = false,     // admin silerse true belge silinmiyor sadece işaretleniyor
    var kayitTarihi: Timestamp? = null
)

const val ROL_USER = "user"
const val ROL_ADMIN = "admin"

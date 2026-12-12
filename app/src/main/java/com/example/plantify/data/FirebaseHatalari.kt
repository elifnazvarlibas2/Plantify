package com.example.plantify.data

import com.example.plantify.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

// firebase hataları ingilizce geliyor burada türkçe mesaja çeviriyorum bütün depolar bunu kullanıyor
// sıra önemli zayıf şifre hatası yanlış şifre hatasının bir çeşidi o yüzden önce ona bakıyorum
fun firebaseHataMetni(hata: Exception): Int {
    if (hata is FirebaseAuthUserCollisionException) return R.string.hata_eposta_kullanimda
    if (hata is FirebaseAuthWeakPasswordException) return R.string.hata_sifre_zayif
    if (hata is FirebaseAuthInvalidCredentialsException) return R.string.hata_eposta_veya_sifre_yanlis
    if (hata is FirebaseAuthInvalidUserException) return R.string.hata_eposta_veya_sifre_yanlis
    if (hata is FirebaseNetworkException) return R.string.hata_internet_yok
    if (hata is FirebaseTooManyRequestsException) return R.string.hata_cok_deneme
    // firestore kuralları izin vermezse bu hata geliyor
    if (hata is FirebaseFirestoreException && hata.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        return R.string.hata_yetki_yok
    }
    if (hata is FirebaseFirestoreException && hata.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
        return R.string.hata_internet_yok
    }
    return R.string.hata_bilinmeyen
}

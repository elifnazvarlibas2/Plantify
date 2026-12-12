package com.example.plantify.data

import androidx.annotation.DrawableRes
import com.example.plantify.R

// ürün fotoğrafları uygulamanın içinde res/drawable-nodpi klasöründe duruyor
// firestorea fotoğrafın sadece adını yazıyorum mesela monstera bu liste adı resme çeviriyor
// firebase storage ücretli olduğu için böyle yaptım admin ürün eklerken fotoğrafı buradan seçiyor
// fotoğrafları wikimedia commonstan aldım kaynakları FOTOGRAF_KAYNAKLARI.md de
// yeni fotoğraf eklemek için resmi drawable-nodpi klasörüne koyup buraya bir satır eklemek yetiyor
val urunFotograflari: Map<String, Int> = linkedMapOf(
    "monstera" to R.drawable.urun_monstera,
    "pasa_kilici" to R.drawable.urun_pasa_kilici,
    "orkide" to R.drawable.urun_orkide,
    "baris_cicegi" to R.drawable.urun_baris_cicegi,
    "kaucuk" to R.drawable.urun_kaucuk,
    "sukulent_seti" to R.drawable.urun_sukulent_seti,
    "aloe_vera" to R.drawable.urun_aloe_vera,
    "kaktus" to R.drawable.urun_kaktus,
    "para_agaci" to R.drawable.urun_para_agaci,
    "yasayan_tas" to R.drawable.urun_yasayan_tas,
    "seramik_saksi" to R.drawable.urun_seramik_saksi,
    "terracotta_saksi" to R.drawable.urun_terracotta_saksi,
    "beton_saksi" to R.drawable.urun_beton_saksi,
    "ayakli_saksi" to R.drawable.urun_ayakli_saksi,
    "askili_saksi" to R.drawable.urun_askili_saksi,
    "sivi_besin" to R.drawable.urun_sivi_besin,
    "kaktus_besini" to R.drawable.urun_kaktus_besini,
    "orkide_besini" to R.drawable.urun_orkide_besini,
    "solucan_gubresi" to R.drawable.urun_solucan_gubresi,
    "yaprak_spreyi" to R.drawable.urun_yaprak_spreyi,
    "kok_vitamini" to R.drawable.urun_kok_vitamini
)

// fotoğraf seçilmemiş ürünlerde kategorinin simgesi çıkıyor
@DrawableRes
fun kategoriSimgesi(kategori: String): Int {
    return when (kategori) {
        KATEGORI_SUKULENTLER -> R.drawable.ic_grass
        KATEGORI_SAKSILAR -> R.drawable.ic_yard
        KATEGORI_VITAMINLER -> R.drawable.ic_science
        else -> R.drawable.ic_spa
    }
}

package com.example.plantify.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.plantify.data.GorselKaynagi
import com.example.plantify.data.OzelGorselDeposu
import com.example.plantify.data.gorselKaynagi
import com.example.plantify.data.kategoriSimgesi

// ürünün fotoğrafı yuvarlak köşeli kutunun içinde
// hazır fotoğraf ya da firestore da saklanan özel fotoğraf gösterilir
// fotoğraf yoksa açık yeşil kutunun ortasında kategorinin simgesi çıkıyor
// kartta sepette detayda ve adminde hep bunu kullanıyorum kutunun boyutu modifier ile veriliyor
@Composable
fun UrunGorseli(
    urunId: String,
    gorsel: String,
    kategori: String,
    modifier: Modifier = Modifier,
    // simge kutunun ne kadarını kaplasın 0.5f yarısı fotoğraf her zaman kutuyu dolduruyor
    cizimOrani: Float = 0.5f,
    // düzenleme ekranında henüz kaydedilmemiş seçim varsa gorsel ne olursa olsun o çizilir
    onizleme: ImageBitmap? = null
) {
    val kaynak = gorselKaynagi(gorsel)
    // özel fotoğraf firestore dan okunur boş id ile document çağrısı patlar o yüzden okunmaz
    val ozel by produceState<ImageBitmap?>(initialValue = null, urunId, gorsel) {
        // anahtarlar değişince gecikmiş sonuç eski bitmap i geri yazmasın
        var gecerli = true
        if (onizleme == null && kaynak is GorselKaynagi.Ozel && urunId.isNotEmpty()) {
            OzelGorselDeposu.oku(urunId, gorsel) { if (gecerli) value = it }
        } else {
            value = null
        }
        awaitDispose { gecerli = false }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        // kaynak özel değilse eski okunmuş bitmap çizilmez
        val bitmap = onizleme ?: ozel.takeIf { kaynak is GorselKaynagi.Ozel }
        when {
            bitmap != null -> Image(
                bitmap = bitmap,
                // ürünün adı hemen yanında yazdığı için fotoğrafa ayrıca açıklama vermiyorum
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            kaynak is GorselKaynagi.Hazir -> Image(
                painter = painterResource(kaynak.resim),
                contentDescription = null,
                // ContentScale.Crop fotoğraf kutuyu doldursun taşan kenarları kesilsin
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            else -> Icon(
                painter = painterResource(kategoriSimgesi(kategori)),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxSize(cizimOrani)
            )
        }
    }
}

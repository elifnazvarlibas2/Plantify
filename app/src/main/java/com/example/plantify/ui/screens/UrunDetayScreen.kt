package com.example.plantify.ui.screens

// ürün detay ana sayfada karta dokununca açılıyor
// ödevde istenen ürünlerin detaylı bilgisi görsel ad kategori fiyat stok açıklama

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.CartManager
import com.example.plantify.data.UrunDeposu
import com.example.plantify.ui.components.GeriBasligi
import com.example.plantify.ui.components.UrunGorseli
import com.example.plantify.ui.components.sepeteEkleVeBildir
import com.example.plantify.ui.components.tlYazisi

@Composable
fun UrunDetayScreen(
    urunId: String,
    onGeriDon: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // ürün listesi dinlendiği için stok değişince bu ekran da kendiliğinden yenileniyor
    val plant = UrunDeposu.urunBul(urunId)

    Column(modifier = Modifier.fillMaxSize()) {
        GeriBasligi(baslik = plant?.ad ?: stringResource(R.string.urun_detay_baslik), onGeriDon = onGeriDon)

        if (plant == null) {
            // ürün bu arada silinmiş olabilir
            Text(
                text = stringResource(R.string.urun_bulunamadi),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
            return@Column
        }

        // tablette yazılar ekran boyu uzamasın diye ortada en fazla 640dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                UrunGorseli(
                    urunId = plant.id,
                    gorsel = plant.gorsel,
                    kategori = plant.kategori,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.8f),
                    cizimOrani = 0.45f
                )

                Spacer(Modifier.height(16.dp))

                // kategori küçük etiket
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        text = plant.kategori,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = plant.ad,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(8.dp))

                // fiyat solda stok sağda
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tlYazisi(plant.fiyat),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (plant.tukendiMi()) stringResource(R.string.urun_tukendi)
                               else stringResource(R.string.stok_adedi, plant.adet),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (plant.tukendiMi()) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.urun_aciklama_baslik),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = plant.aciklama.ifEmpty { stringResource(R.string.urun_aciklama_yok) },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))

                // sepette kaç tane olduğunu da gösteriyor
                val sepettekiAdet = CartManager.adet(plant.id)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (sepettekiAdet > 0) {
                        Text(
                            text = stringResource(R.string.sepette_adet, sepettekiAdet),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = { sepeteEkleVeBildir(context, resources, plant) },
                        enabled = !plant.tukendiMi(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(stringResource(R.string.sepete_ekle), style = MaterialTheme.typography.titleMedium)
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

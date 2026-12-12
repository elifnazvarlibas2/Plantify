package com.example.plantify.ui.screens

// sepetim sekmesi
// sepetteki ürünler adet artırma azaltma çıkarma toplam tutar ve sipariş verme
// toplamın dolar karşılığı frankfurter apisinden geliyor ödevdeki ikinci web api

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.CartItem
import com.example.plantify.data.CartManager
import com.example.plantify.data.OrderManager
import com.example.plantify.data.UrunDeposu
import com.example.plantify.data.WebApiDeposu
import com.example.plantify.ui.components.EkranBasligi
import com.example.plantify.ui.components.UrunGorseli
import com.example.plantify.ui.components.tlYazisi
import java.util.Locale

@Composable
fun CartScreen(
    // sipariş verilince siparişlerim sekmesine geçmek için
    onSiparisVerildi: () -> Unit,
    // sepet boşken alışverişe başla butonu ana sayfaya götürüyor
    onAlisveriseDon: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // ekran açılınca dolar kurunu alıyor bir kere alınca saklanıyor
    LaunchedEffect(Unit) {
        WebApiDeposu.dolarKurunuYukle()
    }

    // sepete ürün eklenip çıkınca bu ekran kendiliğinden yenileniyor
    val satirlar = CartManager.items

    // sipariş yazılırken true buton kapanıyor iki kere sipariş verilmesin diye
    var siparisVeriliyor by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        EkranBasligi(stringResource(R.string.menu_sepetim))

        if (satirlar.isEmpty()) {
            // sepet boşsa ortada mesaj ve ana sayfaya dönüş butonu
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_shopping_cart),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.sepet_bos),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = onAlisveriseDon) {
                    Text(stringResource(R.string.alisverise_basla))
                }
            }
            return@Column
        }

        // tablette liste ekran boyu uzamasın diye ortada en fazla 720dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(satirlar, key = { it.urunId }) { satir ->
                    SepetSatiri(
                        satir = satir,
                        onArtir = {
                            // stok kontrolü için ürünün güncel halini buluyorum
                            val plant = UrunDeposu.urunBul(satir.urunId)
                            if (plant == null || !CartManager.addToCart(plant)) {
                                Toast.makeText(context, resources.getString(R.string.toast_stok_yetersiz), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onAzalt = { CartManager.azalt(satir.urunId) },
                        onCikar = { CartManager.removeItem(satir.urunId) }
                    )
                }
            }
        }

        // alttaki özet kutusu toplam dolar karşılığı ve sipariş butonu
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ElevatedCard(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val toplam = CartManager.getTotalPrice()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.toplam_etiketi),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = tlYazisi(toplam),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // dolar kuru geldiyse toplamın dolar karşılığı
                    val kur = WebApiDeposu.dolarKuru
                    val kurYazisi = if (kur != null) {
                        stringResource(
                            R.string.dolar_karsiligi,
                            String.format(Locale.US, "%.2f", toplam / kur),
                            String.format(Locale.forLanguageTag("tr"), "%.2f", kur)
                        )
                    } else if (WebApiDeposu.kurYukleniyor) {
                        stringResource(R.string.kur_yukleniyor)
                    } else {
                        stringResource(R.string.kur_alinamadi)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_currency_exchange),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = kurYazisi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            // sipariş firestorea yazılıyor ve stok düşüyor OrderManager yapıyor
                            // başarılı olursa sepeti de o temizliyor
                            siparisVeriliyor = true
                            OrderManager.siparisVer { hataMetniId ->
                                siparisVeriliyor = false
                                if (hataMetniId == null) {
                                    Toast.makeText(context, resources.getString(R.string.toast_siparis_alindi), Toast.LENGTH_LONG).show()
                                    onSiparisVerildi()
                                } else {
                                    Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        enabled = !siparisVeriliyor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        // sipariş yazılırken yazı yerine dönen yükleniyor simgesi
                        if (siparisVeriliyor) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = stringResource(R.string.siparisi_tamamla),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// sepetteki bir satır görsel ad birim fiyat adet butonları satır toplamı ve çöp kutusu
@Composable
private fun SepetSatiri(
    satir: CartItem,
    onArtir: () -> Unit,
    onAzalt: () -> Unit,
    onCikar: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UrunGorseli(
                    urunId = satir.urunId,
                    gorsel = satir.gorsel,
                    kategori = satir.kategori,
                    modifier = Modifier.size(64.dp),
                    cizimOrani = 0.55f
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = satir.ad,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.birim_fiyat, tlYazisi(satir.fiyat)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // ürünü sepetten tamamen çıkarma kırmızı çöp kutusu
                IconButton(onClick = onCikar) {
                    Icon(
                        painter = painterResource(R.drawable.ic_delete_outline),
                        contentDescription = stringResource(R.string.sepetten_cikar),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                // eksi adet sayısı artı
                FilledTonalIconButton(onClick = onAzalt) {
                    Icon(painterResource(R.drawable.ic_remove), contentDescription = stringResource(R.string.adet_azalt))
                }
                Text(
                    text = satir.adet.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(40.dp)
                )
                FilledTonalIconButton(onClick = onArtir) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.adet_artir))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = tlYazisi(satir.fiyat * satir.adet),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

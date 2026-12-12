package com.example.plantify.ui.screens

// adminin ürün yönetimi bütün ürünler satıştan kaldırılanlar da
// ürüne dokununca düzenleme sağ alttaki + ile yeni ürün
// anahtar ile satışa sunma satıştan kaldırma stoğu 0 olan satışa sunulamıyor

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.Plant
import com.example.plantify.data.UrunDeposu
import com.example.plantify.ui.components.GeriBasligi
import com.example.plantify.ui.components.UrunGorseli
import com.example.plantify.ui.components.UrunListesiDurumu
import com.example.plantify.ui.components.tlYazisi

@Composable
fun AdminUrunlerScreen(
    onGeriDon: () -> Unit,
    // ürüne dokununca id si + ya basınca yeni geliyor
    onUrunDuzenle: (urunId: String) -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // Box listenin üstüne sağ alta + butonunu koymak için
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            GeriBasligi(baslik = stringResource(R.string.admin_urunler), onGeriDon = onGeriDon)

            if (UrunDeposu.urunler.isEmpty()) {
                // yükleniyor hata ya da ürün yok kutusu ana sayfadakiyle aynı
                UrunListesiDurumu()
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth(),
                        // alttaki 96.dp son ürün + butonunun altında kalmasın
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(UrunDeposu.urunler, key = { it.id }) { plant ->
                            AdminUrunSatiri(
                                plant = plant,
                                onClick = { onUrunDuzenle(plant.id) },
                                onSatistaDegisti = { yeniDeger ->
                                    // stoğu 0 olan ürün satışa sunulamıyor
                                    if (yeniDeger && plant.tukendiMi()) {
                                        Toast.makeText(
                                            context,
                                            resources.getString(R.string.hata_stok_yok_satisa_sunulamaz),
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } else {
                                        // liste dinlendiği için anahtar kendiliğinden değişiyor
                                        UrunDeposu.satistaDegistir(plant.id, yeniDeger) { hataId ->
                                            if (hataId != null) {
                                                Toast.makeText(context, resources.getString(hataId), Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // yeni ürün ekleme butonu sağ altta
        ExtendedFloatingActionButton(
            onClick = { onUrunDuzenle(YENI_URUN) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
            text = { Text(stringResource(R.string.admin_yeni_urun)) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

// bir ürün satırı görsel ad kategori fiyat stok ve anahtar
@Composable
private fun AdminUrunSatiri(
    plant: Plant,
    onClick: () -> Unit,
    onSatistaDegisti: (Boolean) -> Unit
) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UrunGorseli(
                urunId = plant.id,
                gorsel = plant.gorsel,
                kategori = plant.kategori,
                modifier = Modifier.size(56.dp),
                cizimOrani = 0.55f
            )
            Spacer(Modifier.width(12.dp))

            // weight(1f) yazılar kalan yeri kaplıyor anahtar en sağda
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plant.ad,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.admin_urun_satiri, plant.kategori, tlYazisi(plant.fiyat), plant.adet),
                    style = MaterialTheme.typography.bodyMedium,
                    // stok bittiyse kırmızı yazı
                    color = if (plant.tukendiMi()) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (plant.satista) stringResource(R.string.admin_satista)
                           else stringResource(R.string.admin_satista_degil),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (plant.satista) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(checked = plant.satista, onCheckedChange = onSatistaDegisti)
        }
    }
}

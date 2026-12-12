package com.example.plantify.ui.screens

// ana sayfa ürünlerin listelendiği ekran
// üstte kategori sekmeleri altında ürün kartları

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.HesapDeposu
import com.example.plantify.data.UrunDeposu
import com.example.plantify.data.kategoriler
import com.example.plantify.ui.components.PlantKarti
import com.example.plantify.ui.components.UrunListesiDurumu
import com.example.plantify.ui.components.sepeteEkleVeBildir

@Composable
fun SecondScreen(
    // karta dokununca ürün detaya geçişi MainScreen yapıyor
    onUrunTiklandi: (urunId: String) -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // seçili sekme 0 tümü 1 ev bitkileri ...
    // rememberSaveable ekran döndürülünce ya da sekmeden dönünce seçim kaybolmasın diye
    var seciliSekme by rememberSaveable { mutableIntStateOf(0) }

    // sekme yazıları ilki tümü sonra kategoriler
    val sekmeler = listOf(stringResource(R.string.kategori_tumu)) + kategoriler

    // satıştan kaldırılan ürünleri kullanıcı görmüyor
    val satistakiler = UrunDeposu.urunler.filter { it.satista }
    // filter seçili kategoriye uyanları ayırıyor
    val gosterilecekler = if (seciliSekme == 0) {
        satistakiler
    } else {
        satistakiler.filter { it.kategori == kategoriler[seciliSekme - 1] }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // başlık ve hoş geldin yazısı
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            val ad = HesapDeposu.aktifKullanici?.adSoyad ?: ""
            Text(
                text = if (ad.isNotEmpty()) stringResource(R.string.hos_geldin, ad)
                       else stringResource(R.string.giris_alt_baslik),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // kategori sekmeleri yana kaydırılabiliyor telefonda sığmazsa
        PrimaryScrollableTabRow(
            selectedTabIndex = seciliSekme,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            sekmeler.forEachIndexed { index, baslik ->
                Tab(
                    selected = seciliSekme == index,
                    onClick = { seciliSekme = index },
                    text = { Text(baslik, style = MaterialTheme.typography.titleSmall) },
                    // seçili sekme yeşil diğerleri okunur gri
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (satistakiler.isEmpty()) {
            // yükleniyor hata ya da hiç ürün yok kutusu
            UrunListesiDurumu()
        } else if (gosterilecekler.isEmpty()) {
            Text(
                text = stringResource(R.string.kategoride_urun_yok),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(48.dp)
            )
        } else {
            // Adaptive(180.dp) kart en az 180dp telefonda 2 tablette 5 6 sütun oluyor
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 180.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // key her ürünün id si liste değişince kartlar karışmasın diye
                items(gosterilecekler, key = { it.id }) { plant ->
                    PlantKarti(
                        plant = plant,
                        onSepeteEkle = { sepeteEkleVeBildir(context, resources, plant) },
                        onClick = { onUrunTiklandi(plant.id) }
                    )
                }
            }
        }
    }
}

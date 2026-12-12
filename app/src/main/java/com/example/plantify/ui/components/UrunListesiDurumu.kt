package com.example.plantify.ui.components

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.HesapDeposu
import com.example.plantify.data.UrunDeposu

// ürün listesi boşken bu kutu çıkıyor üç durum var
// ürünler daha gelmediyse yükleniyor simgesi
// okunamadıysa hata mesajı
// hiç ürün yoksa henüz ürün eklenmemiş yazıyor admin ise örnek ürünleri yükle butonu da çıkıyor
@Composable
fun UrunListesiDurumu() {
    val context = LocalContext.current
    val resources = LocalResources.current

    // ürünler yazılırken buton basılmasın diye
    var yukleniyor by remember { mutableStateOf(false) }

    val hataMetniId = UrunDeposu.hataMetniId

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (UrunDeposu.yukleniyor) {
            CircularProgressIndicator()
        } else if (hataMetniId != null) {
            Text(
                text = stringResource(hataMetniId),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        } else {
            Text(
                text = stringResource(R.string.urun_yok),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (HesapDeposu.adminMi()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.urun_yok_admin_ipucu),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        yukleniyor = true
                        UrunDeposu.ornekUrunleriYukle { hataId ->
                            yukleniyor = false
                            // başarılıysa liste kendiliğinden doluyor
                            val mesaj = resources.getString(hataId ?: R.string.toast_ornek_urunler_yuklendi)
                            Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !yukleniyor
                ) {
                    Text(stringResource(R.string.ornek_urunleri_yukle))
                }
            }
        }
    }
}

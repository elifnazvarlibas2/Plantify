package com.example.plantify.ui.components

import android.content.Context
import android.content.res.Resources
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.CartManager
import com.example.plantify.data.Plant
import com.example.plantify.ui.theme.PlantifyTheme

// ana sayfadaki bir ürün kartı
// üstte görsel altında ad fiyat en altta sepete ekle butonu bir kere yazıp her ürün için çağırıyorum
@Composable
fun PlantKarti(
    plant: Plant,
    onSepeteEkle: () -> Unit,
    // karta dokununca ürün detay açılıyor
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // ElevatedCard gölgeli kart onClick verince kartın her yeri tıklanabiliyor
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            // aspectRatio(1.4f) görsel kutusu enine biraz uzun dikdörtgen
            UrunGorseli(
                urunId = plant.id,
                gorsel = plant.gorsel,
                kategori = plant.kategori,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.4f)
            )

            Spacer(Modifier.height(12.dp))

            // uzun adlar iki satırı geçmesin sonu ... olsun
            Text(
                text = plant.ad,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(Modifier.height(4.dp))

            // stok bittiyse fiyat yerine tükendi yazıyor
            if (plant.tukendiMi()) {
                Text(
                    text = stringResource(R.string.urun_tukendi),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(
                    text = tlYazisi(plant.fiyat),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onSepeteEkle,
                enabled = !plant.tukendiMi(), // stok yoksa basılmıyor gri görünüyor
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.sepete_ekle))
            }
        }
    }
}

// ana sayfa ve ürün detaydaki sepete ekle butonları bunu kullanıyor
// sepete eklemeyi deniyor sonucu toast ile gösteriyor
fun sepeteEkleVeBildir(context: Context, resources: Resources, plant: Plant) {
    val eklendi = CartManager.addToCart(plant)
    val mesaj = if (eklendi) {
        resources.getString(R.string.toast_sepete_eklendi, plant.ad)
    } else {
        resources.getString(R.string.toast_stok_yetersiz)
    }
    Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
}

@Preview(showBackground = true)
@Composable
fun PlantKartiPreview() {
    PlantifyTheme {
        PlantKarti(
            plant = Plant("orkide", "Orkide", fiyat = 1200.0, adet = 5, gorsel = "orkide"),
            onSepeteEkle = {},
            onClick = {}
        )
    }
}

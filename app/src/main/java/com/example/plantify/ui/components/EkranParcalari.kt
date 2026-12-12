package com.example.plantify.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

// birçok ekranda tekrar eden küçük parçalar

// sekmelerin en üstündeki büyük yeşil başlık sepetim siparişlerim hesabım
@Composable
fun EkranBasligi(baslik: String, modifier: Modifier = Modifier) {
    Text(
        text = baslik,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    )
}

// en üstteki satır solda geri butonu yanında başlık
// ürün detay ve yönetim paneli ekranlarında kullanıyorum
@Composable
fun GeriBasligi(baslik: String, onGeriDon: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp, end = 16.dp, bottom = 8.dp)
    ) {
        IconButton(onClick = onGeriDon) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.geri))
        }
        Text(
            text = baslik,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// ekranın ortasında yükleniyor simgesi ya da mesaj göstermek için
@Composable
fun OrtadaYazi(icerik: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icerik()
    }
}

// fiyatı 1.200 TL gibi yazıya çeviriyor küsurat varsa 99,50 TL
// türkçede binlik nokta ondalık virgül o yüzden tr ayarlarını kullanıyorum
fun tlYazisi(tutar: Double): String {
    val bicim = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.forLanguageTag("tr")))
    return bicim.format(tutar) + " TL"
}

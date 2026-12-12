package com.example.plantify.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.DURUM_ONAYLANDI
import com.example.plantify.data.Order
import java.text.SimpleDateFormat
import java.util.Locale

// bir siparişin kartı üstte sipariş no tarih ve durum ortada ürünler altta toplam
// iki ekranda kullanılıyor
// siparişlerimde onay bekleyen siparişin altında iptal et butonu çıkıyor
// adminin siparişler ekranında müşterinin adı ve onay bekliyorsa onayla butonu çıkıyor
@Composable
fun OrderKarti(
    order: Order,
    // null ise müşteri adı yazılmıyor
    musteriAdi: String? = null,
    // null ise iptal butonu çıkmıyor
    onIptal: (() -> Unit)? = null,
    // null ise onayla butonu çıkmıyor
    onOnayla: (() -> Unit)? = null,
    // iş sürerken butonlar basılmasın diye
    islemSuruyor: Boolean = false
) {
    val onaylandi = order.durum == DURUM_ONAYLANDI

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    // sipariş no uzun olduğu için ilk 6 harfi yeter
                    Text(
                        text = stringResource(R.string.siparis_no, order.id.take(6).uppercase()),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val tarih = tarihYazisi(order)
                    if (tarih.isNotEmpty()) {
                        Text(
                            text = tarih,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                // durum etiketi onaylandıysa koyu yeşil bekliyorsa açık yeşil zemin
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (onaylandi) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (onaylandi) MaterialTheme.colorScheme.onPrimary
                                   else MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Text(
                        text = if (onaylandi) stringResource(R.string.siparis_durum_onaylandi)
                               else stringResource(R.string.siparis_durum_bekliyor),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (musteriAdi != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.admin_siparis_musteri, musteriAdi),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(8.dp))

            // her ürün bir satır solda ad ve adet sağda tutar
            for (urun in order.urunler) {
                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text(
                        text = stringResource(R.string.siparis_urun_satiri, urun.ad, urun.adet),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = tlYazisi(urun.fiyat * urun.adet),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(8.dp))

            Row {
                Text(
                    text = stringResource(R.string.toplam_etiketi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = tlYazisi(order.toplam),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // sadece onay bekleyen siparişlerde butonlar çıkıyor
            if (!onaylandi && onOnayla != null) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOnayla,
                    enabled = !islemSuruyor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.admin_siparis_onayla))
                }
            }
            if (!onaylandi && onIptal != null) {
                Spacer(Modifier.height(12.dp))
                // iptal kırmızı çerçeveli buton yanlışlıkla basılmasın diye sade
                OutlinedButton(
                    onClick = onIptal,
                    enabled = !islemSuruyor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.siparisi_iptal_et))
                }
            }
        }
    }
}

// tarihi 8 Aralık 2026 21:30 gibi yazıya çeviriyor ilk sürümdeki siparişlerde tarih yok
private fun tarihYazisi(order: Order): String {
    val tarih = order.tarih ?: return ""
    val bicim = SimpleDateFormat("d MMMM yyyy HH:mm", Locale.forLanguageTag("tr"))
    return bicim.format(tarih.toDate())
}

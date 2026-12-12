package com.example.plantify.ui.screens

// yönetim paneli sadece admin görüyor
// hesabım ekranındaki buton sadece admine çıkıyor admin olmayan buraya gelirse yetkiniz yok yazıyor
// üstte özet şeridi altında işlem kutuları buradan ürün kullanıcı ve sipariş yönetimine gidiliyor yedek de buradan alınıyor

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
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
import com.example.plantify.data.DURUM_BEKLIYOR
import com.example.plantify.data.HesapDeposu
import com.example.plantify.data.KullaniciDeposu
import com.example.plantify.data.OrderManager
import com.example.plantify.data.UrunDeposu
import com.example.plantify.data.YedekDeposu
import com.example.plantify.ui.components.GeriBasligi
import com.example.plantify.ui.components.OrtadaYazi

@Composable
fun AdminPanelScreen(
    onGeriDon: () -> Unit,
    onUrunlerTiklandi: () -> Unit,
    onKullanicilarTiklandi: () -> Unit,
    onSiparislerTiklandi: () -> Unit
) {
    // rol tabanlı erişim admin değilse panel açılmıyor
    if (!HesapDeposu.adminMi()) {
        Column(modifier = Modifier.fillMaxSize()) {
            GeriBasligi(baslik = stringResource(R.string.yonetim_paneli), onGeriDon = onGeriDon)
            OrtadaYazi {
                Text(
                    text = stringResource(R.string.hata_admin_degil),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        return
    }

    val context = LocalContext.current
    val resources = LocalResources.current

    // ekran açılınca bütün kullanıcıları ve siparişleri dinlemeye başlıyor
    // ürünler zaten dinleniyor özet şeridindeki sayılar bu listelerden geliyor
    LaunchedEffect(Unit) {
        KullaniciDeposu.dinlemeyeBasla()
        OrderManager.tumSiparisleriDinle()
    }

    // işlem sürerken kutu ve buton kapalı
    var yedekAliniyor by remember { mutableStateOf(false) }
    var ornekYukleniyor by remember { mutableStateOf(false) }

    val urunSayisi = UrunDeposu.urunler.size
    val kullaniciSayisi = KullaniciDeposu.kullanicilar.size
    // count şartı sağlayan kaç tane var
    val bekleyenSiparisSayisi = OrderManager.tumSiparisler.count { it.durum == DURUM_BEKLIYOR }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        GeriBasligi(baslik = stringResource(R.string.yonetim_paneli), onGeriDon = onGeriDon)

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // özet şeridi
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                        .padding(vertical = 16.dp, horizontal = 8.dp)
                ) {
                    OzetSutunu(urunSayisi, stringResource(R.string.admin_ozet_urun))
                    OzetSutunu(kullaniciSayisi, stringResource(R.string.admin_ozet_kullanici))
                    OzetSutunu(bekleyenSiparisSayisi, stringResource(R.string.admin_ozet_bekleyen))
                }

                // işlem ızgarası 2 sütun sayfa zaten kaydırılabilir o yüzden lazy grid yok
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdminIslemKutusu(
                        ikon = R.drawable.ic_inventory_2,
                        baslik = stringResource(R.string.admin_kutu_urunler),
                        onClick = onUrunlerTiklandi
                    )
                    AdminIslemKutusu(
                        ikon = R.drawable.ic_group,
                        baslik = stringResource(R.string.admin_kutu_kullanicilar),
                        onClick = onKullanicilarTiklandi
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdminIslemKutusu(
                        ikon = R.drawable.ic_receipt_long,
                        baslik = stringResource(R.string.admin_kutu_siparisler),
                        rozet = bekleyenSiparisSayisi,
                        onClick = onSiparislerTiklandi
                    )
                    // veritabanı yedeği
                    AdminIslemKutusu(
                        ikon = R.drawable.ic_backup,
                        baslik = stringResource(R.string.admin_yedek_al),
                        altYazi = stringResource(R.string.admin_yedek_kisa),
                        yukleniyor = yedekAliniyor,
                        onClick = {
                            yedekAliniyor = true
                            YedekDeposu.yedekAl(context) { dosyaAdi, hataId ->
                                yedekAliniyor = false
                                val mesaj = if (dosyaAdi != null) {
                                    resources.getString(R.string.toast_yedek_alindi, dosyaAdi)
                                } else {
                                    resources.getString(hataId ?: R.string.hata_bilinmeyen)
                                }
                                Toast.makeText(context, mesaj, Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                }

                Spacer(Modifier.height(4.dp))

                // örnek ürünler
                // 21 örnek ürünü tekrar yazıyor silinenleri geri getiriyor
                // adminin eklediği ürünlere dokunmuyor
                TextButton(
                    onClick = {
                        ornekYukleniyor = true
                        UrunDeposu.ornekUrunleriYukle { hataId ->
                            ornekYukleniyor = false
                            val mesaj = resources.getString(hataId ?: R.string.toast_ornek_urunler_yuklendi)
                            Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !ornekYukleniyor
                ) {
                    Icon(painterResource(R.drawable.ic_cloud_download), contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ornek_urunleri_yukle))
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// özet şeridindeki bir sütun büyük sayı ve altında küçük etiket
@Composable
private fun RowScope.OzetSutunu(sayi: Int, etiket: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = sayi.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = etiket,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.Center
        )
    }
}

// ızgaradaki bir kutu üstte ikon altta başlık
// başlık 360dp genişlikte iki satıra inebilir kesilmiyor kutu uzuyor
// rozet 0 iken gizli 99dan sonra 99+ yazıyor
@Composable
private fun RowScope.AdminIslemKutusu(
    @DrawableRes ikon: Int,
    baslik: String,
    onClick: () -> Unit,
    altYazi: String? = null,
    rozet: Int = 0,
    yukleniyor: Boolean = false
) {
    Card(
        onClick = onClick,
        enabled = !yukleniyor,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .heightIn(min = 120.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (yukleniyor) {
                    // yedek alınırken ikonun yerinde dönen simge
                    Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                } else {
                    Icon(
                        painter = painterResource(ikon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = baslik,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (altYazi != null) {
                    Text(
                        text = altYazi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (rozet > 0) {
                Badge(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(if (rozet > 99) "99+" else rozet.toString())
                }
            }
        }
    }
}

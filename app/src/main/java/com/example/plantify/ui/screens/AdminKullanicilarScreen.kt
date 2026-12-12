package com.example.plantify.ui.screens

// adminin kullanıcı yönetimi
// bütün kullanıcıları görüyor ad soyad düzeltiyor admin yapıyor donduruyor siliyor
// kendi hesabında butonlar çıkmıyor yoksa admin kendini dondurup panele giremez hale gelebilir

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.HesapDeposu
import com.example.plantify.data.Kullanici
import com.example.plantify.data.KullaniciDeposu
import com.example.plantify.data.ROL_ADMIN
import com.example.plantify.data.ROL_USER
import com.example.plantify.ui.components.GeriBasligi
import com.example.plantify.ui.components.OrtadaYazi

@Composable
fun AdminKullanicilarScreen(onGeriDon: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current

    LaunchedEffect(Unit) { KullaniciDeposu.dinlemeyeBasla() }

    // adı düzenlenen kullanıcı null ise pencere kapalı
    var duzenlenen by remember { mutableStateOf<Kullanici?>(null) }
    // silinmek istenen kullanıcı null ise soru penceresi kapalı
    var silinecek by remember { mutableStateOf<Kullanici?>(null) }

    // her işlemin sonunda aynı şeyi yapıyor hata varsa gösteriyor yoksa tamam diyor
    fun sonucuGoster(hataId: Int?) {
        val mesaj = resources.getString(hataId ?: R.string.toast_kullanici_guncellendi)
        Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GeriBasligi(baslik = stringResource(R.string.admin_kullanicilar), onGeriDon = onGeriDon)

        when {
            KullaniciDeposu.yukleniyor -> OrtadaYazi { CircularProgressIndicator() }
            KullaniciDeposu.hataMetniId != null -> OrtadaYazi {
                Text(
                    text = stringResource(KullaniciDeposu.hataMetniId ?: R.string.hata_bilinmeyen),
                    color = MaterialTheme.colorScheme.error
                )
            }
            KullaniciDeposu.kullanicilar.isEmpty() -> OrtadaYazi {
                Text(
                    text = stringResource(R.string.admin_kullanici_yok),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            else -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(KullaniciDeposu.kullanicilar, key = { it.id }) { kullanici ->
                        KullaniciKarti(
                            kullanici = kullanici,
                            kendisiMi = kullanici.id == HesapDeposu.kullaniciId(),
                            onAdDuzenle = { duzenlenen = kullanici },
                            onRolDegistir = {
                                val yeniRol = if (kullanici.rol == ROL_ADMIN) ROL_USER else ROL_ADMIN
                                KullaniciDeposu.rolDegistir(kullanici.id, yeniRol) { sonucuGoster(it) }
                            },
                            onDondur = {
                                KullaniciDeposu.dondur(kullanici.id, !kullanici.donduruldu) { sonucuGoster(it) }
                            },
                            onSil = {
                                if (kullanici.silindi) {
                                    // silineni geri almak için soru sormuyorum
                                    KullaniciDeposu.sil(kullanici.id, false) { sonucuGoster(it) }
                                } else {
                                    silinecek = kullanici
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // ad soyad düzenleme penceresi
    duzenlenen?.let { kullanici ->
        var yeniAd by remember(kullanici.id) { mutableStateOf(kullanici.adSoyad) }
        var hata by remember(kullanici.id) { mutableStateOf<Int?>(null) }
        AlertDialog(
            onDismissRequest = { duzenlenen = null },
            title = { Text(stringResource(R.string.admin_ad_duzenle)) },
            text = {
                OutlinedTextField(
                    value = yeniAd,
                    onValueChange = { yeniAd = it; hata = null },
                    label = { Text(stringResource(R.string.ad_soyad_ipucu)) },
                    singleLine = true,
                    isError = hata != null,
                    supportingText = { hata?.let { Text(stringResource(it)) } },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    // kayıttaki kuralın aynısı FormKontrolleri.kt
                    hata = adSoyadKontrol(yeniAd)
                    if (hata == null) {
                        KullaniciDeposu.adSoyadGuncelle(kullanici.id, yeniAd.trim()) { sonucuGoster(it) }
                        duzenlenen = null
                    }
                }) { Text(stringResource(R.string.kaydet)) }
            },
            dismissButton = {
                TextButton(onClick = { duzenlenen = null }) { Text(stringResource(R.string.vazgec)) }
            }
        )
    }

    // silmeden önce soru
    silinecek?.let { kullanici ->
        AlertDialog(
            onDismissRequest = { silinecek = null },
            title = { Text(stringResource(R.string.admin_kullanici_sil)) },
            text = { Text(stringResource(R.string.admin_kullanici_sil_soru, kullanici.adSoyad)) },
            confirmButton = {
                TextButton(onClick = {
                    KullaniciDeposu.sil(kullanici.id, true) { sonucuGoster(it) }
                    silinecek = null
                }) { Text(stringResource(R.string.sil), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { silinecek = null }) { Text(stringResource(R.string.vazgec)) }
            }
        )
    }
}

// bir kullanıcının kartı üstte ad e posta altında durum etiketleri en altta butonlar
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KullaniciKarti(
    kullanici: Kullanici,
    kendisiMi: Boolean,
    onAdDuzenle: () -> Unit,
    onRolDegistir: () -> Unit,
    onDondur: () -> Unit,
    onSil: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = kullanici.adSoyad.ifBlank { stringResource(R.string.isimsiz) } +
                        if (kendisiMi) " " + stringResource(R.string.admin_sen) else "",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = kullanici.eposta,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))

            // durum etiketleri
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (kullanici.rol == ROL_ADMIN) {
                    DurumEtiketi(
                        yazi = stringResource(R.string.rol_admin),
                        zemin = MaterialTheme.colorScheme.primary,
                        yaziRengi = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    DurumEtiketi(
                        yazi = stringResource(R.string.rol_user),
                        zemin = MaterialTheme.colorScheme.secondaryContainer,
                        yaziRengi = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (kullanici.donduruldu) {
                    DurumEtiketi(
                        yazi = stringResource(R.string.admin_durum_donduruldu),
                        zemin = MaterialTheme.colorScheme.errorContainer,
                        yaziRengi = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
                if (kullanici.silindi) {
                    DurumEtiketi(
                        yazi = stringResource(R.string.admin_durum_silindi),
                        zemin = MaterialTheme.colorScheme.error,
                        yaziRengi = MaterialTheme.colorScheme.onError
                    )
                }
                if (!kullanici.aktif) {
                    DurumEtiketi(
                        yazi = stringResource(R.string.admin_durum_pasif),
                        zemin = MaterialTheme.colorScheme.surfaceVariant,
                        yaziRengi = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // admin kendi hesabını buradan değiştiremiyor kendi bilgileri hesabım ekranında
            if (!kendisiMi) {
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onAdDuzenle) {
                        Text(stringResource(R.string.admin_ad_duzenle))
                    }
                    OutlinedButton(onClick = onRolDegistir) {
                        Text(
                            if (kullanici.rol == ROL_ADMIN) stringResource(R.string.admin_kullanici_yap)
                            else stringResource(R.string.admin_admin_yap)
                        )
                    }
                    OutlinedButton(onClick = onDondur) {
                        Text(
                            if (kullanici.donduruldu) stringResource(R.string.admin_dondurmayi_kaldir)
                            else stringResource(R.string.admin_dondur)
                        )
                    }
                    // silme kırmızı çerçeveli geri alma normal
                    if (kullanici.silindi) {
                        OutlinedButton(onClick = onSil) {
                            Text(stringResource(R.string.admin_silmeyi_geri_al))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onSil,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text(stringResource(R.string.sil))
                        }
                    }
                }
            }
        }
    }
}

// küçük renkli etiket admin donduruldu gibi
@Composable
private fun DurumEtiketi(yazi: String, zemin: Color, yaziRengi: Color) {
    Surface(shape = MaterialTheme.shapes.small, color = zemin, contentColor = yaziRengi) {
        Text(
            text = yazi,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

package com.example.plantify.ui.screens

// hesabım ekranı kullanıcının ve adminin kendi bilgileri
// ödevde istenenler bilgileri görme ad soyad e-posta şifre güncelleme
// şifre sıfırlama üyeliği pasifleştirme
// üstteki hava durumu open meteo apisinden geliyor ödevdeki birinci web api

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.HesapDeposu
import com.example.plantify.data.ROL_ADMIN
import com.example.plantify.data.WebApiDeposu
import com.example.plantify.ui.components.EkranBasligi
import java.text.SimpleDateFormat
import java.util.Locale

// açık olan pencere hangisi aynı anda sadece biri açık olabiliyor
private enum class HesapPenceresi { YOK, EPOSTA, SIFRE, PASIFLESTIR }

@Composable
fun AccountScreen(
    // çıkış yapınca ya da pasifleştirince giriş ekranına dönmek için
    onCikisYapildi: () -> Unit,
    // sadece admine görünen yönetim paneli butonu
    onYonetimPaneliTiklandi: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // ekran açılınca hava durumunu alıyor bir kere alınca saklanıyor
    LaunchedEffect(Unit) {
        WebApiDeposu.havaDurumunuYukle()
    }

    // giriş yapan kişinin bilgileri yüklenmediyse dönen simge çıkıyor
    val kullanici = HesapDeposu.aktifKullanici
    if (kullanici == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // ad soyad kutusu remember(kullanici) kaydedince kutu da güncelleniyor
    var adSoyadMetni by remember(kullanici) { mutableStateOf(kullanici.adSoyad) }
    var adSoyadHatasi by remember { mutableStateOf<String?>(null) }

    // cevap beklerken butonlar kapalı
    var yukleniyor by remember { mutableStateOf(false) }

    // hangi pencere açık
    var acikPencere by remember { mutableStateOf(HesapPenceresi.YOK) }

    // ad soyad değiştiyse kaydet butonu açılıyor
    val degisiklikVar = adSoyadMetni.trim() != kullanici.adSoyad

    // toast için kısa yol her seferinde Toast.makeText yazmamak için
    fun mesajGoster(metin: String) {
        Toast.makeText(context, metin, Toast.LENGTH_LONG).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        EkranBasligi(stringResource(R.string.menu_hesabim))

        // tablette butonlar ekran boyu uzamasın diye ortada en fazla 560dp
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // bilgi kartı ad e-posta rol üyelik tarihi ve hava durumu
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = kullanici.adSoyad.ifEmpty { stringResource(R.string.isimsiz) },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = kullanici.eposta,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (kullanici.rol == ROL_ADMIN) stringResource(R.string.rol_admin)
                                   else stringResource(R.string.rol_user),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val kayitTarihi = kullanici.kayitTarihi
                        if (kayitTarihi != null) {
                            val bicim = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("tr"))
                            Text(
                                text = stringResource(R.string.uye_tarihi, bicim.format(kayitTarihi.toDate())),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                HavaDurumuKarti()

                // yönetim paneli sadece admine çıkıyor
                if (kullanici.rol == ROL_ADMIN) {
                    Spacer(Modifier.height(12.dp))
                    FilledTonalButton(
                        onClick = onYonetimPaneliTiklandi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_admin_panel_settings), contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.yonetim_paneli), style = MaterialTheme.typography.titleMedium)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ad soyad güncelleme
                Text(
                    text = stringResource(R.string.bilgileri_guncelle),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = adSoyadMetni,
                    onValueChange = { adSoyadMetni = it; adSoyadHatasi = null },
                    label = { Text(stringResource(R.string.ad_soyad_ipucu)) },
                    singleLine = true,
                    isError = adSoyadHatasi != null,
                    supportingText = { adSoyadHatasi?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val adSoyad = adSoyadMetni.trim()
                        // kayıttaki kontrolün aynısı FormKontrolleri.kt
                        val hataKodu = adSoyadKontrol(adSoyad)
                        adSoyadHatasi = if (hataKodu != null) resources.getString(hataKodu) else null
                        if (hataKodu == null) {
                            yukleniyor = true
                            HesapDeposu.adSoyadGuncelle(adSoyad) { hataMetniId ->
                                yukleniyor = false
                                mesajGoster(resources.getString(hataMetniId ?: R.string.toast_bilgiler_kaydedildi))
                            }
                        }
                    },
                    enabled = degisiklikVar && !yukleniyor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.kaydet))
                }

                Spacer(Modifier.height(24.dp))

                // hesap ayarları
                Text(
                    text = stringResource(R.string.hesap_ayarlari),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { acikPencere = HesapPenceresi.EPOSTA },
                        enabled = !yukleniyor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.eposta_degistir))
                    }
                    OutlinedButton(
                        onClick = { acikPencere = HesapPenceresi.SIFRE },
                        enabled = !yukleniyor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.sifre_degistir))
                    }
                    OutlinedButton(
                        onClick = {
                            yukleniyor = true
                            HesapDeposu.sifreSifirlamaGonder(kullanici.eposta) { hataMetniId ->
                                yukleniyor = false
                                if (hataMetniId == null) {
                                    mesajGoster(resources.getString(R.string.toast_sifre_sifirlama_hesap, kullanici.eposta))
                                } else {
                                    mesajGoster(resources.getString(hataMetniId))
                                }
                            }
                        },
                        enabled = !yukleniyor,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.sifre_sifirla))
                    }

                    Spacer(Modifier.height(8.dp))

                    // çıkış ilk tasarımdaki gibi kırmızı buton
                    Button(
                        onClick = {
                            HesapDeposu.cikisYap()
                            onCikisYapildi()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_logout), contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.cikis_yap), style = MaterialTheme.typography.titleMedium)
                    }

                    // pasifleştirme tehlikeli olduğu için kırmızı yazı ve en altta
                    TextButton(
                        onClick = { acikPencere = HesapPenceresi.PASIFLESTIR },
                        enabled = !yukleniyor,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.uyeligi_pasiflestir))
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // pencereler
    // when hangi pencere açıksa onu çiziyor kapatınca YOK oluyor
    when (acikPencere) {
        HesapPenceresi.EPOSTA -> EpostaDegistirPenceresi(
            onKapat = { acikPencere = HesapPenceresi.YOK },
            onBasarili = { yeniEposta ->
                acikPencere = HesapPenceresi.YOK
                mesajGoster(resources.getString(R.string.toast_eposta_dogrulama_gonderildi, yeniEposta))
            }
        )
        HesapPenceresi.SIFRE -> SifreDegistirPenceresi(
            onKapat = { acikPencere = HesapPenceresi.YOK },
            onBasarili = {
                acikPencere = HesapPenceresi.YOK
                mesajGoster(resources.getString(R.string.toast_sifre_degisti))
            }
        )
        HesapPenceresi.PASIFLESTIR -> AlertDialog(
            onDismissRequest = { acikPencere = HesapPenceresi.YOK },
            title = { Text(stringResource(R.string.uyeligi_pasiflestir)) },
            text = { Text(stringResource(R.string.pasiflestir_onay_metin)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        acikPencere = HesapPenceresi.YOK
                        HesapDeposu.uyeligiPasiflestir { hataMetniId ->
                            if (hataMetniId == null) {
                                mesajGoster(resources.getString(R.string.toast_uyelik_pasiflestirildi))
                                onCikisYapildi()
                            } else {
                                mesajGoster(resources.getString(hataMetniId))
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.pasiflestir))
                }
            },
            dismissButton = {
                TextButton(onClick = { acikPencere = HesapPenceresi.YOK }) {
                    Text(stringResource(R.string.vazgec))
                }
            }
        )
        HesapPenceresi.YOK -> {} // açık pencere yok
    }
}

// kocaelinin bugünkü havası bitki bakımı için sulama fikri veriyor
@Composable
private fun HavaDurumuKarti() {
    val hava = WebApiDeposu.havaDurumu
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_wb_sunny),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = stringResource(R.string.hava_baslik),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (hava != null) {
                    Text(
                        text = stringResource(
                            R.string.hava_satiri,
                            String.format(Locale.forLanguageTag("tr"), "%.1f", hava.sicaklik),
                            stringResource(havaKoduMetni(hava.havaKodu)),
                            String.format(Locale.forLanguageTag("tr"), "%.1f", hava.ruzgarHizi)
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (WebApiDeposu.havaYukleniyor) {
                    Text(
                        text = stringResource(R.string.hava_yukleniyor),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(R.string.hava_alinamadi),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// open meteonun hava kodunu yazıya çeviriyor kodların listesi open-meteo.com da var
@StringRes
private fun havaKoduMetni(kod: Int): Int {
    return when (kod) {
        0 -> R.string.hava_acik
        1, 2, 3 -> R.string.hava_parcali_bulutlu
        45, 48 -> R.string.hava_sisli
        51, 53, 55, 56, 57 -> R.string.hava_ciseliyor
        61, 63, 65, 66, 67 -> R.string.hava_yagmurlu
        71, 73, 75, 77 -> R.string.hava_karli
        80, 81, 82 -> R.string.hava_saganak
        85, 86 -> R.string.hava_kar_saganagi
        95, 96, 99 -> R.string.hava_firtina
        else -> R.string.hava_bilinmiyor
    }
}

// yeni e-posta ve şu anki şifreyi soran pencere
@Composable
private fun EpostaDegistirPenceresi(onKapat: () -> Unit, onBasarili: (yeniEposta: String) -> Unit) {
    val resources = LocalResources.current
    var yeniEposta by remember { mutableStateOf("") }
    var sifre by remember { mutableStateOf("") }
    var hata by remember { mutableStateOf<String?>(null) }
    var yukleniyor by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text(stringResource(R.string.eposta_degistir)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.eposta_degistir_aciklama),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = yeniEposta,
                    onValueChange = { yeniEposta = it; hata = null },
                    label = { Text(stringResource(R.string.yeni_eposta)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    value = sifre,
                    onValueChange = { sifre = it; hata = null },
                    label = { Text(stringResource(R.string.mevcut_sifre)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                // hata varsa kutuların altında kırmızı yazı
                hata?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val eposta = yeniEposta.trim()
                    val epostaHataKodu = epostaKontrol(eposta)
                    if (epostaHataKodu != null) {
                        hata = resources.getString(epostaHataKodu)
                    } else if (sifre.isEmpty()) {
                        hata = resources.getString(R.string.hata_sifre_bos)
                    } else {
                        yukleniyor = true
                        HesapDeposu.epostaDegistir(eposta, sifre) { hataMetniId ->
                            yukleniyor = false
                            if (hataMetniId == null) onBasarili(eposta) else hata = resources.getString(hataMetniId)
                        }
                    }
                },
                enabled = !yukleniyor
            ) {
                Text(stringResource(R.string.gonder))
            }
        },
        dismissButton = {
            TextButton(onClick = onKapat) { Text(stringResource(R.string.vazgec)) }
        }
    )
}

// şu anki ve yeni şifreyi soran pencere
@Composable
private fun SifreDegistirPenceresi(onKapat: () -> Unit, onBasarili: () -> Unit) {
    val resources = LocalResources.current
    var eskiSifre by remember { mutableStateOf("") }
    var yeniSifre by remember { mutableStateOf("") }
    var hata by remember { mutableStateOf<String?>(null) }
    var yukleniyor by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onKapat,
        title = { Text(stringResource(R.string.sifre_degistir)) },
        text = {
            Column {
                OutlinedTextField(
                    value = eskiSifre,
                    onValueChange = { eskiSifre = it; hata = null },
                    label = { Text(stringResource(R.string.mevcut_sifre)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                OutlinedTextField(
                    value = yeniSifre,
                    onValueChange = { yeniSifre = it; hata = null },
                    label = { Text(stringResource(R.string.yeni_sifre)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                hata?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // yeni şifre de en az 6 karakter FormKontrolleri.kt
                    val yeniSifreHataKodu = sifreKontrol(yeniSifre)
                    if (eskiSifre.isEmpty()) {
                        hata = resources.getString(R.string.hata_sifre_bos)
                    } else if (yeniSifreHataKodu != null) {
                        hata = resources.getString(yeniSifreHataKodu)
                    } else {
                        yukleniyor = true
                        HesapDeposu.sifreDegistir(eskiSifre, yeniSifre) { hataMetniId ->
                            yukleniyor = false
                            if (hataMetniId == null) onBasarili() else hata = resources.getString(hataMetniId)
                        }
                    }
                },
                enabled = !yukleniyor
            ) {
                Text(stringResource(R.string.kaydet))
            }
        },
        dismissButton = {
            TextButton(onClick = onKapat) { Text(stringResource(R.string.vazgec)) }
        }
    )
}

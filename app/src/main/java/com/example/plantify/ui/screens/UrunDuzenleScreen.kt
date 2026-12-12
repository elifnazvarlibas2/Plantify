package com.example.plantify.ui.screens

// adminin ürün ekleme ve düzenleme ekranı
// ödevde istenenler ad açıklama adet fiyat fotoğraf ekleme güncelleme silme satışa sunma
// yeni ürün için urunId yeni geliyor

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.KATEGORI_EV_BITKILERI
import com.example.plantify.data.OZEL_GORSEL_ONEKI
import com.example.plantify.data.OzelGorselDeposu
import com.example.plantify.data.Plant
import com.example.plantify.data.UrunDeposu
import com.example.plantify.data.kategoriler
import com.example.plantify.data.urunFotograflari
import com.example.plantify.ui.components.GeriBasligi
import com.example.plantify.ui.components.UrunGorseli
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

// yeni ürün eklenirken adreste ürün id si yerine bu yazıyor
const val YENI_URUN = "yeni"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UrunDuzenleScreen(
    urunId: String,
    // geri butonu ve kaydet sil bitince listeye dönmek için
    onGeriDon: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val yeniUrunMu = urunId == YENI_URUN
    // düzenlenen ürün yeni üründe null remember her seferinde tekrar aramasın diye
    val mevcutUrun = remember { if (yeniUrunMu) null else UrunDeposu.urunBul(urunId) }

    // formdaki alanlar düzenlemede ürünün bilgileriyle yeni üründe boş başlıyor
    // fiyat ve adet kutuya yazı olarak girildiği için String tutuyorum
    var ad by rememberSaveable { mutableStateOf(mevcutUrun?.ad ?: "") }
    var kategori by rememberSaveable { mutableStateOf(mevcutUrun?.kategori ?: KATEGORI_EV_BITKILERI) }
    var aciklama by rememberSaveable { mutableStateOf(mevcutUrun?.aciklama ?: "") }
    var fiyat by rememberSaveable { mutableStateOf(mevcutUrun?.fiyat?.let { fiyatKutuYazisi(it) } ?: "") }
    var adet by rememberSaveable { mutableStateOf(mevcutUrun?.adet?.toString() ?: "") }
    var satista by rememberSaveable { mutableStateOf(mevcutUrun?.satista ?: true) }
    var gorsel by rememberSaveable { mutableStateOf(mevcutUrun?.gorsel ?: "") }

    // hatalı alanların altındaki kırmızı yazılar sorun yoksa null
    var adHatasi by remember { mutableStateOf<String?>(null) }
    var fiyatHatasi by remember { mutableStateOf<String?>(null) }
    var adetHatasi by remember { mutableStateOf<String?>(null) }

    // yeni ürün için kayıttan önce ayrılan belge id si
    val urunBelgeId = rememberSaveable { mevcutUrun?.id ?: UrunDeposu.yeniUrunId() }

    var kaydediliyor by remember { mutableStateOf(false) }
    // galeriden seçilen yeni fotoğraf sıkıştırılmış hali ve ekranda gösterilen önizlemesi
    var yeniFotograf by remember { mutableStateOf<ByteArray?>(null) }
    var onizleme by remember { mutableStateOf<ImageBitmap?>(null) }
    // sıkıştırılmış fotoğrafın geçici dosyası ekran dönünce fotoğraf buradan geri gelir
    var dosyaYolu by rememberSaveable { mutableStateOf<String?>(null) }
    // dönüşte iş iptal olur bu yüzden düz remember
    var fotografHazirlaniyor by remember { mutableStateOf(false) }
    var silmeSorusuAcik by remember { mutableStateOf(false) }

    fun mesajGoster(metinId: Int) {
        Toast.makeText(context, resources.getString(metinId), Toast.LENGTH_SHORT).show()
    }

    // ekran döndüyse dosyadan fotoğrafı arka planda yeniden üretir
    LaunchedEffect(dosyaYolu) {
        val yol = dosyaYolu
        if (yol != null && yeniFotograf == null) {
            // geri yüklenirken kaydet ve kutular kapalı
            fotografHazirlaniyor = true
            try {
                val sonuc = withContext(Dispatchers.IO) {
                    try {
                        val dosya = File(yol)
                        val bayt = if (dosya.exists()) dosya.readBytes() else null
                        val resim = bayt?.let { OzelGorselDeposu.coz(it) }
                        if (bayt != null && resim != null) bayt to resim else null
                    } catch (hata: CancellationException) {
                        throw hata
                    } catch (hata: Exception) {
                        null
                    }
                }
                if (sonuc != null) {
                    yeniFotograf = sonuc.first
                    onizleme = sonuc.second
                } else {
                    // dosya gitmiş ozel referans boşta kalmasın
                    dosyaSil(yol)
                    dosyaYolu = null
                    gorsel = mevcutUrun?.gorsel ?: ""
                }
            } finally {
                fotografHazirlaniyor = false
            }
        }
    }

    val kapsam = rememberCoroutineScope()
    // seçici iptal edilirse uri null gelir ve hiçbir şey değişmez
    val galeriSecici = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            fotografHazirlaniyor = true
            kapsam.launch {
                try {
                    // sıkıştırma ve önizleme ana iş parçacığını tutmasın diye arka planda
                    val sonuc = withContext(Dispatchers.IO) {
                        val bayt = OzelGorselDeposu.sikistir(context, uri)
                        val resim = bayt?.let { OzelGorselDeposu.coz(it) }
                        if (bayt != null && resim != null) {
                            // dönüşten önceki eski iş yeni seçimin dosyasını ezmesin
                            ensureActive()
                            // dosya yazılamazsa bellekteki bayt ve önizleme yine kullanılır
                            val yol = try {
                                val gecici = File(context.cacheDir, "secilen_urun_fotografi.tmp")
                                gecici.writeBytes(bayt)
                                val dosya = File(context.cacheDir, "secilen_urun_fotografi.webp")
                                if (!gecici.renameTo(dosya)) {
                                    gecici.copyTo(dosya, overwrite = true)
                                    gecici.delete()
                                }
                                dosya.absolutePath
                            } catch (hata: Exception) {
                                null
                            }
                            Triple(bayt, resim, yol)
                        } else {
                            null
                        }
                    }
                    if (sonuc == null) {
                        mesajGoster(R.string.hata_fotograf_okunamadi)
                    } else {
                        yeniFotograf = sonuc.first
                        onizleme = sonuc.second
                        dosyaYolu = sonuc.third
                        gorsel = OZEL_GORSEL_ONEKI
                    }
                } finally {
                    fotografHazirlaniyor = false
                }
            }
        }
    }

    // kaydete basınca önce alanları kontrol ediyor sorun yoksa firestorea yazıyor
    fun kaydet() {
        // virgüllü yazılırsa da kabul etsin 99,90 gibi toDoubleOrNull sayıya çevrilemezse null
        val fiyatSayi = fiyat.trim().replace(',', '.').toDoubleOrNull()
        val adetSayi = adet.trim().toIntOrNull()

        adHatasi = if (ad.isBlank()) resources.getString(R.string.hata_urun_ad_bos) else null
        fiyatHatasi = if (fiyatSayi == null || fiyatSayi <= 0) resources.getString(R.string.hata_urun_fiyat) else null
        adetHatasi = if (adetSayi == null || adetSayi < 0) {
            resources.getString(R.string.hata_urun_adet)
        } else if (satista && adetSayi == 0) {
            // stoğu 0 olan ürün satışa sunulamıyor
            resources.getString(R.string.hata_stok_yok_satisa_sunulamaz)
        } else {
            null
        }

        if (adHatasi != null || fiyatHatasi != null || adetHatasi != null) return
        if (fiyatSayi == null || adetSayi == null) return // yukarıda kontrol ettim burası sadece kotlin sayı olduğunu bilsin diye

        val urun = Plant(
            id = urunBelgeId, // dönüşte de aynı kalır tekrar kaydetmek kopya açmaz
            ad = ad.trim(),
            kategori = kategori,
            fiyat = fiyatSayi,
            adet = adetSayi,
            aciklama = aciklama.trim(),
            satista = satista,
            gorsel = gorsel
        )

        kaydediliyor = true
        // önbelleği urunKaydet kendisi dolduruyor
        UrunDeposu.urunKaydet(urun, yeniFotograf, mevcutUrun?.gorsel ?: "") { hataId, _ ->
            kaydediliyor = false
            if (hataId == null) {
                dosyaSil(dosyaYolu)
                dosyaYolu = null
                mesajGoster(R.string.toast_urun_kaydedildi)
                onGeriDon()
            } else {
                mesajGoster(hataId)
            }
        }
    }

    // ürün bulunamadıysa başka admin silmiş olabilir
    if (!yeniUrunMu && mevcutUrun == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            GeriBasligi(baslik = stringResource(R.string.admin_urun_duzenle), onGeriDon = onGeriDon)
            Text(
                text = stringResource(R.string.urun_bulunamadi),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        GeriBasligi(
            baslik = if (yeniUrunMu) stringResource(R.string.admin_yeni_urun)
                     else stringResource(R.string.admin_urun_duzenle),
            onGeriDon = onGeriDon
        )

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // seçilen görselin büyük hali formun en üstünde
                UrunGorseli(
                    urunId = mevcutUrun?.id ?: "",
                    gorsel = gorsel,
                    kategori = kategori,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    cizimOrani = 0.5f,
                    onizleme = onizleme
                )

                // kategori FilterChip seçilebilen küçük etiket biri seçili oluyor
                // FlowRow sığmayanı alt satıra geçiriyor
                Text(text = stringResource(R.string.urun_formu_kategori), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (secenek in kategoriler) {
                        FilterChip(
                            selected = kategori == secenek,
                            onClick = { kategori = secenek },
                            label = { Text(secenek) }
                        )
                    }
                }

                OutlinedTextField(
                    value = ad,
                    onValueChange = { ad = it; adHatasi = null },
                    label = { Text(stringResource(R.string.urun_formu_ad)) },
                    singleLine = true,
                    isError = adHatasi != null,
                    supportingText = { adHatasi?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                // minLines açıklama kutusu birkaç satır yüksekliğinde başlıyor
                OutlinedTextField(
                    value = aciklama,
                    onValueChange = { aciklama = it },
                    label = { Text(stringResource(R.string.urun_formu_aciklama)) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // fiyat ve adet yan yana klavye sadece rakamla açılıyor
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fiyat,
                        onValueChange = { fiyat = it; fiyatHatasi = null },
                        label = { Text(stringResource(R.string.urun_formu_fiyat)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = fiyatHatasi != null,
                        supportingText = { fiyatHatasi?.let { Text(it) } },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = adet,
                        onValueChange = { adet = it; adetHatasi = null },
                        label = { Text(stringResource(R.string.urun_formu_adet)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = adetHatasi != null,
                        supportingText = { adetHatasi?.let { Text(it) } },
                        modifier = Modifier.weight(1f)
                    )
                }

                // satışta mı
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_satista),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.urun_formu_satista_aciklama),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = satista, onCheckedChange = { satista = it; adetHatasi = null })
                }

                Spacer(Modifier.height(8.dp))

                // fotoğraf
                // fotoğraflar uygulamanın içinde UrunGorselleri.kt admin aralarından seçiyor ya da galeriden kendi fotoğrafını yüklüyor
                // ilk kutu fotoğraf yok ona basınca fotoğraf kalkıyor kategorinin simgesi çıkıyor
                Text(
                    text = stringResource(R.string.urun_formu_fotograf),
                    style = MaterialTheme.typography.titleMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FotografKutusu(
                        secili = gorsel.isEmpty(),
                        enabled = !fotografHazirlaniyor,
                        onClick = { gorsel = ""; yeniFotograf = null; onizleme = null; dosyaSil(dosyaYolu); dosyaYolu = null }
                    ) {
                        Text(
                            text = stringResource(R.string.urun_formu_fotograf_yok),
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // galeriden seç kutusu önizleme varsa onu yoksa ürünün kayıtlı özel fotoğrafını gösteriyor
                    FotografKutusu(
                        secili = gorsel.startsWith(OZEL_GORSEL_ONEKI),
                        enabled = !fotografHazirlaniyor,
                        onClick = {
                            // hazır fotoğrafa yanlışlıkla basıldıysa kayıtlı özel fotoğraf tekrar seçmeden geri gelir
                            if (mevcutUrun != null && mevcutUrun.gorsel.startsWith(OZEL_GORSEL_ONEKI) &&
                                yeniFotograf == null && !gorsel.startsWith(OZEL_GORSEL_ONEKI)
                            ) {
                                gorsel = mevcutUrun.gorsel
                            } else {
                                galeriSecici.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        }
                    ) {
                        val onizlemeResmi = onizleme
                        if (onizlemeResmi != null) {
                            Image(
                                bitmap = onizlemeResmi,
                                contentDescription = stringResource(R.string.urun_formu_galeriden_sec),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else if (mevcutUrun != null && mevcutUrun.gorsel.startsWith(OZEL_GORSEL_ONEKI)) {
                            UrunGorseli(
                                urunId = mevcutUrun.id,
                                gorsel = mevcutUrun.gorsel,
                                kategori = kategori,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp)),
                                cizimOrani = 0.5f
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(R.drawable.ic_add),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = stringResource(R.string.urun_formu_galeriden_sec),
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (fotografHazirlaniyor) {
                            // spinner arkasında yarı saydam katman
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                            )
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        }
                    }
                    // urunFotograflari fotoğrafın adı ve resmin kendisi
                    for ((fotografAdi, resim) in urunFotograflari) {
                        FotografKutusu(
                            secili = gorsel == fotografAdi,
                            enabled = !fotografHazirlaniyor,
                            onClick = { gorsel = fotografAdi; yeniFotograf = null; onizleme = null; dosyaSil(dosyaYolu); dosyaYolu = null }
                        ) {
                            Image(
                                painter = painterResource(resim),
                                contentDescription = fotografAdi,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { kaydet() },
                    enabled = !kaydediliyor && !fotografHazirlaniyor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (kaydediliyor) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.kaydet), style = MaterialTheme.typography.titleMedium)
                    }
                }

                // sil butonu sadece var olan ürün düzenlenirken çıkıyor kırmızı çerçeveli
                if (!yeniUrunMu) {
                    OutlinedButton(
                        onClick = { silmeSorusuAcik = true },
                        enabled = !kaydediliyor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.admin_urunu_sil))
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // silmeden önce emin misiniz sorusu
    if (silmeSorusuAcik) {
        AlertDialog(
            onDismissRequest = { silmeSorusuAcik = false },
            title = { Text(stringResource(R.string.admin_urunu_sil)) },
            text = { Text(stringResource(R.string.admin_urun_sil_soru, ad)) },
            confirmButton = {
                TextButton(onClick = {
                    silmeSorusuAcik = false
                    kaydediliyor = true
                    UrunDeposu.urunSil(urunId) { hataId ->
                        kaydediliyor = false
                        if (hataId == null) {
                            mesajGoster(R.string.toast_urun_silindi)
                            onGeriDon()
                        } else {
                            mesajGoster(hataId)
                        }
                    }
                }) {
                    Text(stringResource(R.string.sil), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { silmeSorusuAcik = false }) {
                    Text(stringResource(R.string.vazgec))
                }
            }
        )
    }
}

// geçici fotoğraf dosyasını siler sonuç önemli değil
private fun dosyaSil(yol: String?) {
    if (yol != null) runCatching { File(yol).delete() }
}

// fiyat kutusunda 500.0 yerine 500 yazsın küsurat varsa 99.9
private fun fiyatKutuYazisi(fiyat: Double): String {
    if (fiyat % 1.0 == 0.0) return fiyat.toInt().toString()
    return fiyat.toString()
}

// fotoğraf seçicideki bir kutu seçiliyse kalın yeşil çerçeve
@Composable
private fun FotografKutusu(
    secili: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icerik: @Composable () -> Unit
) {
    val sekil = RoundedCornerShape(12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(72.dp)
            .clip(sekil)
            .border(
                width = if (secili) 3.dp else 1.dp,
                color = if (secili) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = sekil
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(4.dp)
    ) {
        icerik()
    }
}

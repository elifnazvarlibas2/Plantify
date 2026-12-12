package com.example.plantify.ui.screens

// giriş ekranı

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.plantify.R
import com.example.plantify.data.HesapDeposu
import com.example.plantify.ui.theme.PlantifyTheme

// ekran kendisi başka ekrana geçmiyor sadece giriş oldu ya da kayıt ola basıldı diyor
// geçişi PlantifyNavHost yapıyor
@Composable
fun FirstScreen(
    onGirisBasarili: () -> Unit,
    onKayitOlTiklandi: () -> Unit
) {
    // toast göstermek için context lazım
    val context = LocalContext.current
    // strings.xml deki yazıları okumak için
    val resources = LocalResources.current

    // kutulara yazılanı burada tutuyorum
    // remember mutableStateOf değer değişince ekran yenileniyor ve yazı kaybolmuyor
    var eposta by remember { mutableStateOf("") }
    var sifre by remember { mutableStateOf("") }

    // kutunun altındaki hata yazısı null ise hata yok
    var epostaHatasi by remember { mutableStateOf<String?>(null) }
    var sifreHatasi by remember { mutableStateOf<String?>(null) }

    // firebaseden cevap beklerken true buton iki kere basılmasın diye kapanıyor
    var yukleniyor by remember { mutableStateOf(false) }

    // üyeliğini pasifleştirmiş biri girince hesabını açmak ister misin penceresi çıkıyor
    var pasifHesapSorusu by remember { mutableStateOf(false) }

    // Scaffold ekranın iskeleti innerPadding ile içerik üstteki saat çubuğunun altına girmiyor
    Scaffold { innerPadding ->
        // tablette form ekran boyu uzamasın diye ortada en fazla 480dp genişlikte duruyor
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding() // klavye açılınca içerik yukarı kayıyor
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(64.dp))

                // çiçek ikonu ilk tasarımdaki gibi başlığın üstünde
                Icon(
                    painter = painterResource(R.drawable.ic_local_florist),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(72.dp)
                )

                // uygulama başlığı
                Text(
                    text = stringResource(R.string.app_name),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold
                )
                // alt başlık eskiden eğik ve siyahtı koyu temada görünmüyordu
                Text(
                    text = stringResource(R.string.giris_alt_baslik),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(48.dp))

                // e-posta kutusu
                OutlinedTextField(
                    value = eposta,
                    onValueChange = {
                        eposta = it
                        epostaHatasi = null // yazmaya başlayınca hata kalkıyor
                    },
                    label = { Text(stringResource(R.string.eposta_ipucu)) },
                    singleLine = true,
                    isError = epostaHatasi != null,
                    supportingText = { epostaHatasi?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                // şifre kutusu yazılanlar nokta olarak görünüyor
                OutlinedTextField(
                    value = sifre,
                    onValueChange = {
                        sifre = it
                        sifreHatasi = null
                    },
                    label = { Text(stringResource(R.string.sifre_ipucu)) },
                    singleLine = true,
                    isError = sifreHatasi != null,
                    supportingText = { sifreHatasi?.let { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        // onClick butona basılınca çalışan kısım
                        onClick = {
                            // burada e-posta ve şifre kontrol ediliyor kurallar FormKontrolleri.kt de
                            val epostaHataKodu = epostaKontrol(eposta.trim()) // trim baştaki ve sondaki boşlukları siliyor
                            val sifreHataKodu = sifreKontrol(sifre)

                            // hata varsa kutu kırmızı oluyor mesaj altında yazıyor
                            epostaHatasi = if (epostaHataKodu != null) resources.getString(epostaHataKodu) else null
                            sifreHatasi = if (sifreHataKodu != null) resources.getString(sifreHataKodu) else null

                            if (epostaHataKodu == null && sifreHataKodu == null) {
                                // HesapDeposu önce şifreyi firebasee soruyor sonra bilgileri firestoredan okuyor
                                // cevap gelince süslü parantezin içi çalışıyor
                                yukleniyor = true
                                HesapDeposu.girisYap(eposta.trim(), sifre) { hataMetniId ->
                                    yukleniyor = false
                                    if (hataMetniId == R.string.hesap_pasif_soru) {
                                        // şifre doğru ama üyelik pasif önce soruyor pencere aşağıda
                                        pasifHesapSorusu = true
                                    } else if (hataMetniId == null) {
                                        onGirisBasarili()
                                    } else {
                                        // şifre yanlış internet yok hesap dondurulmuş gibi durumlar mesaj HesapDeposu ndan geliyor
                                        Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        // cevap beklerken butona tekrar basılamıyor
                        enabled = !yukleniyor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        // beklerken yazı yerine dönen yükleniyor simgesi çıkıyor
                        if (yukleniyor) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Text(stringResource(R.string.giris_butonu), style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    OutlinedButton(
                        // kayıt ekranına geçiyor
                        onClick = onKayitOlTiklandi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(stringResource(R.string.kayit_butonu), style = MaterialTheme.typography.titleMedium)
                    }

                    // şifremi unuttum kutudaki e-postaya şifre sıfırlama maili gidiyor
                    TextButton(
                        onClick = {
                            val epostaHataKodu = epostaKontrol(eposta.trim())
                            if (epostaHataKodu != null) {
                                // e-posta boş ya da hatalıysa kutunun altında yazıyor
                                epostaHatasi = resources.getString(epostaHataKodu)
                            } else {
                                HesapDeposu.sifreSifirlamaGonder(eposta.trim()) { hataMetniId ->
                                    val mesaj = resources.getString(hataMetniId ?: R.string.toast_sifre_sifirlama_gonderildi)
                                    Toast.makeText(context, mesaj, Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(stringResource(R.string.sifremi_unuttum))
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // pasif hesap penceresi evet denirse hesap açılıp ana sayfaya geçiliyor
    // vazgeç denirse çıkış yapılıp girişte kalınıyor
    if (pasifHesapSorusu) {
        AlertDialog(
            onDismissRequest = {
                pasifHesapSorusu = false
                HesapDeposu.cikisYap()
            },
            title = { Text(stringResource(R.string.pasif_hesap_baslik)) },
            text = { Text(stringResource(R.string.pasif_hesap_metin)) },
            confirmButton = {
                TextButton(onClick = {
                    pasifHesapSorusu = false
                    HesapDeposu.hesabiEtkinlestir { hataMetniId ->
                        if (hataMetniId == null) {
                            onGirisBasarili()
                        } else {
                            HesapDeposu.cikisYap()
                            Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                        }
                    }
                }) {
                    Text(stringResource(R.string.pasif_hesap_ac))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pasifHesapSorusu = false
                    HesapDeposu.cikisYap()
                }) {
                    Text(stringResource(R.string.vazgec))
                }
            }
        )
    }
}

// Preview uygulamayı çalıştırmadan tasarımı android studioda gösteriyor
@Preview(showBackground = true)
@Composable
fun FirstScreenPreview() {
    PlantifyTheme {
        FirstScreen(onGirisBasarili = {}, onKayitOlTiklandi = {})
    }
}

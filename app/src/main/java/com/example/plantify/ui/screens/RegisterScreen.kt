package com.example.plantify.ui.screens

// kayıt ekranı

import android.widget.Toast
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.plantify.R
import com.example.plantify.data.HesapDeposu
import com.example.plantify.ui.theme.PlantifyTheme

// ödevde istenen kayıt alanları ad soyad e-posta şifre
// kayıt bitince girişe dönüyor kişi kendi giriş yapıyor
@Composable
fun RegisterScreen(
    onGiriseDon: () -> Unit
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    var adSoyad by remember { mutableStateOf("") }
    var eposta by remember { mutableStateOf("") }
    var sifre by remember { mutableStateOf("") }
    var sifreTekrar by remember { mutableStateOf("") }

    var adSoyadHatasi by remember { mutableStateOf<String?>(null) }
    var epostaHatasi by remember { mutableStateOf<String?>(null) }
    var sifreHatasi by remember { mutableStateOf<String?>(null) }
    var sifreTekrarHatasi by remember { mutableStateOf<String?>(null) }

    var yukleniyor by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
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
                Spacer(Modifier.height(48.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold
                )
                // eskiden eğikti düz ve okunur yaptım
                Text(
                    text = stringResource(R.string.kayit_alt_baslik),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(40.dp))

                OutlinedTextField(
                    value = adSoyad,
                    onValueChange = { adSoyad = it; adSoyadHatasi = null },
                    label = { Text(stringResource(R.string.ad_soyad_ipucu)) },
                    singleLine = true,
                    isError = adSoyadHatasi != null,
                    supportingText = { adSoyadHatasi?.let { Text(it) } },
                    // her kelimenin ilk harfi büyük başlıyor
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = eposta,
                    onValueChange = { eposta = it; epostaHatasi = null },
                    label = { Text(stringResource(R.string.eposta_ipucu)) },
                    singleLine = true,
                    isError = epostaHatasi != null,
                    supportingText = { epostaHatasi?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sifre,
                    onValueChange = { sifre = it; sifreHatasi = null },
                    label = { Text(stringResource(R.string.sifre_ipucu)) },
                    singleLine = true,
                    isError = sifreHatasi != null,
                    // hata yoksa altında şifre kuralı yazıyor
                    supportingText = { Text(sifreHatasi ?: stringResource(R.string.sifre_kurali)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sifreTekrar,
                    onValueChange = { sifreTekrar = it; sifreTekrarHatasi = null },
                    label = { Text(stringResource(R.string.sifre_tekrar_ipucu)) },
                    singleLine = true,
                    isError = sifreTekrarHatasi != null,
                    supportingText = { sifreTekrarHatasi?.let { Text(it) } },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        // kurallar FormKontrolleri.kt de
                        val adSoyadHataKodu = adSoyadKontrol(adSoyad.trim())
                        val epostaHataKodu = epostaKontrol(eposta.trim())
                        val sifreHataKodu = sifreKontrol(sifre)
                        val sifreTekrarHataKodu = if (sifre != sifreTekrar) R.string.hata_sifreler_ayni_degil else null

                        adSoyadHatasi = if (adSoyadHataKodu != null) resources.getString(adSoyadHataKodu) else null
                        epostaHatasi = if (epostaHataKodu != null) resources.getString(epostaHataKodu) else null
                        sifreHatasi = if (sifreHataKodu != null) resources.getString(sifreHataKodu) else null
                        sifreTekrarHatasi = if (sifreTekrarHataKodu != null) resources.getString(sifreTekrarHataKodu) else null

                        if (adSoyadHataKodu == null && epostaHataKodu == null && sifreHataKodu == null && sifreTekrarHataKodu == null) {
                            yukleniyor = true
                            HesapDeposu.kayitOl(adSoyad.trim(), eposta.trim(), sifre) { hataMetniId ->
                                yukleniyor = false
                                if (hataMetniId == null) {
                                    Toast.makeText(context, resources.getString(R.string.toast_kayit_basarili), Toast.LENGTH_LONG).show()
                                    onGiriseDon()
                                } else {
                                    Toast.makeText(context, resources.getString(hataMetniId), Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    enabled = !yukleniyor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (yukleniyor) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.kayit_butonu), style = MaterialTheme.typography.titleMedium)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // zaten hesabı olan girişe dönüyor
                TextButton(onClick = onGiriseDon) {
                    Text(
                        text = stringResource(R.string.zaten_hesabin_var_mi),
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    PlantifyTheme {
        RegisterScreen(onGiriseDon = {})
    }
}

package com.example.plantify.ui.screens

// adminin sipariş yönetimi bütün kullanıcıların siparişleri en yenisi üstte
// onay bekleyenlerde onayla butonu var basınca durum onaylandı oluyor
// kullanıcının siparişlerim ekranı da dinlendiği için orada da hemen değişiyor

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.KullaniciDeposu
import com.example.plantify.data.OrderManager
import com.example.plantify.ui.components.GeriBasligi
import com.example.plantify.ui.components.OrderKarti
import com.example.plantify.ui.components.OrtadaYazi

@Composable
fun AdminSiparislerScreen(onGeriDon: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current

    // müşteri adını kullanıcı listesinden buluyorum o yüzden kullanıcılar da dinleniyor
    LaunchedEffect(Unit) {
        OrderManager.tumSiparisleriDinle()
        KullaniciDeposu.dinlemeyeBasla()
    }

    // onaylanırken o siparişin butonu kapalı aynı anda iki kere basılmasın
    val islemdekiler = remember { mutableStateListOf<String>() }

    Column(modifier = Modifier.fillMaxSize()) {
        GeriBasligi(baslik = stringResource(R.string.admin_siparisler), onGeriDon = onGeriDon)

        when {
            OrderManager.tumSiparislerYukleniyor -> OrtadaYazi { CircularProgressIndicator() }
            OrderManager.tumSiparisler.isEmpty() -> OrtadaYazi {
                Text(
                    text = stringResource(R.string.admin_siparis_yok),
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
                    items(OrderManager.tumSiparisler, key = { it.id }) { order ->
                        // siparişte ad yazılıysa o yoksa kullanıcı listesinden bakıyorum
                        val musteri = order.kullaniciAdSoyad.ifBlank {
                            KullaniciDeposu.kullanicilar.find { it.id == order.kullaniciId }?.adSoyad
                                ?: stringResource(R.string.isimsiz)
                        }
                        OrderKarti(
                            order = order,
                            musteriAdi = musteri,
                            onOnayla = {
                                islemdekiler.add(order.id)
                                OrderManager.siparisOnayla(order.id) { hataId ->
                                    islemdekiler.remove(order.id)
                                    val mesaj = resources.getString(hataId ?: R.string.toast_siparis_onaylandi)
                                    Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
                                }
                            },
                            islemSuruyor = order.id in islemdekiler
                        )
                    }
                }
            }
        }
    }
}

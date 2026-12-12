package com.example.plantify.ui.screens

// siparişlerim sekmesi kişinin verdiği siparişler ve durumları
// admin onaylayınca burada kendiliğinden onaylandı oluyor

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.plantify.R
import com.example.plantify.data.Order
import com.example.plantify.data.OrderManager
import com.example.plantify.ui.components.EkranBasligi
import com.example.plantify.ui.components.OrderKarti
import com.example.plantify.ui.components.OrtadaYazi

@Composable
fun OrdersScreen() {
    val context = LocalContext.current
    val resources = LocalResources.current

    // iptal edilmesi sorulan sipariş null ise pencere kapalı
    var iptalEdilecek by remember { mutableStateOf<Order?>(null) }
    var islemSuruyor by remember { mutableStateOf(false) }

    val hataMetniId = OrderManager.hataMetniId

    Column(modifier = Modifier.fillMaxSize()) {
        EkranBasligi(stringResource(R.string.menu_siparislerim))

        if (OrderManager.yukleniyor) {
            OrtadaYazi { CircularProgressIndicator() }
        } else if (hataMetniId != null) {
            OrtadaYazi {
                Text(
                    text = stringResource(hataMetniId),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
        } else if (OrderManager.siparislerim.isEmpty()) {
            OrtadaYazi {
                Text(
                    text = stringResource(R.string.siparis_yok),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(OrderManager.siparislerim, key = { it.id }) { order ->
                        OrderKarti(
                            order = order,
                            // onay bekleyen sipariş iptal edilebiliyor
                            onIptal = { iptalEdilecek = order },
                            islemSuruyor = islemSuruyor
                        )
                    }
                }
            }
        }
    }

    // iptal etmeden önce emin misiniz sorusu
    iptalEdilecek?.let { order ->
        AlertDialog(
            onDismissRequest = { iptalEdilecek = null },
            title = { Text(stringResource(R.string.siparisi_iptal_et)) },
            text = { Text(stringResource(R.string.siparis_iptal_soru)) },
            confirmButton = {
                TextButton(onClick = {
                    iptalEdilecek = null
                    islemSuruyor = true
                    OrderManager.siparisIptal(order) { hataId ->
                        islemSuruyor = false
                        val mesaj = resources.getString(hataId ?: R.string.toast_siparis_iptal_edildi)
                        Toast.makeText(context, mesaj, Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text(stringResource(R.string.iptal_et), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { iptalEdilecek = null }) {
                    Text(stringResource(R.string.vazgec))
                }
            }
        )
    }
}

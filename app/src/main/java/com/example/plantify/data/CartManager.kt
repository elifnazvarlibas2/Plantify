package com.example.plantify.data

import androidx.compose.runtime.mutableStateListOf

// sepet telefonda tutuluyor firestorea sadece verilen sipariş gidiyor

data class CartItem(
    val urunId: String = "",    // sipariş verilince hangi ürünün stoğu düşecek bilmek için
    val ad: String = "",
    val fiyat: Double = 0.0,    // bir tanesinin fiyatı
    val gorsel: String = "",    // sepette küçük fotoğrafı göstermek için
    val kategori: String = "",
    val adet: Int = 1
)

object CartManager {
    // mutableStateListOf ürün eklenince ya da çıkınca listeyi gösteren ekranlar kendiliğinden yenileniyor
    val items = mutableStateListOf<CartItem>()

    // stok yetiyorsa sepete ekleyip true döndürüyor yetmiyorsa eklemiyor false döndürüyor
    // aynı ürün tekrar eklenince yeni satır açılmıyor adedi artıyor
    fun addToCart(plant: Plant): Boolean {
        if (adet(plant.id) >= plant.adet) {
            return false
        }
        val index = items.indexOfFirst { it.urunId == plant.id }
        if (index >= 0) {
            // copy adedi bir fazla yeni bir satır listede değiştirince ekran yenileniyor
            items[index] = items[index].copy(adet = items[index].adet + 1)
        } else {
            items.add(CartItem(plant.id, plant.ad, plant.fiyat, plant.gorsel, plant.kategori, 1))
        }
        return true
    }

    // eksi butonu adet 1 ise ürünü sepetten çıkarıyor
    fun azalt(urunId: String) {
        val index = items.indexOfFirst { it.urunId == urunId }
        if (index < 0) return
        val satir = items[index]
        if (satir.adet <= 1) {
            items.removeAt(index)
        } else {
            items[index] = satir.copy(adet = satir.adet - 1)
        }
    }

    fun removeItem(urunId: String) {
        items.removeAll { it.urunId == urunId }
    }

    // sepette bu üründen kaç tane var
    fun adet(urunId: String): Int {
        return items.find { it.urunId == urunId }?.adet ?: 0
    }

    fun getTotalPrice(): Double = items.sumOf { it.fiyat * it.adet }

    fun clearCart() {
        items.clear()
    }
}

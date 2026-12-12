package com.example.plantify.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut

// ekranlar arası geçiş animasyonları
// yeni ekran hafif büyüyerek beliriyor eski ekran soluyor
// fadeIn fadeOut belirme ve solma
// scaleIn scaleOut ekranın %98 boyuttan %100 e büyümesi ya da tersi
// tween(300) animasyonun 300 milisaniye sürmesi
// FastOutSlowInEasing hızlı başlayıp yavaş durması
// pop ile başlayanlar geri tuşuna basınca çalışıyor
// giriş kayıt ekranlarında ve alt menüdeki sekmelerde aynı animasyonu kullandım

// yeni ekran açılırken biraz bekleyip belirir ve hafif büyür
fun ekranGirisAnimasyonu(): EnterTransition =
    fadeIn(tween(240, delayMillis = 60)) +
        scaleIn(initialScale = 0.98f, animationSpec = tween(300, easing = FastOutSlowInEasing))

// kapanan ekran hızlıca solar
fun ekranCikisAnimasyonu(): ExitTransition =
    fadeOut(tween(150, easing = FastOutSlowInEasing))

// geri dönünce alttaki ekran belirir ve hafif büyür
fun geriDonusGirisAnimasyonu(): EnterTransition =
    fadeIn(tween(300)) +
        scaleIn(initialScale = 0.98f, animationSpec = tween(300, easing = FastOutSlowInEasing))

// geri dönünce kapanan ekran solar ve hafif küçülür
fun geriDonusCikisAnimasyonu(): ExitTransition =
    fadeOut(tween(300)) +
        scaleOut(targetScale = 0.98f, animationSpec = tween(300, easing = FastOutSlowInEasing))

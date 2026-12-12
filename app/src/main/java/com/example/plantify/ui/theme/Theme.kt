package com.example.plantify.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// uygulamanın teması renkler colorScheme ile veriliyor
// bütün ekranlar MaterialTheme.colorScheme.xxx diye bu renkleri okuyor
// duvar kağıdı renkleri yok yoksa plantify yeşilleri görünmüyor mor çıkıyordu

private val LightColorScheme = lightColorScheme(
    primary = Yesil,
    onPrimary = YesilUzeri,
    primaryContainer = AcikYesil,
    onPrimaryContainer = AcikYesilUzeri,
    secondary = CicekYesili,
    onSecondary = CicekYesiliUzeri,
    secondaryContainer = CicekYesiliKap,
    onSecondaryContainer = CicekYesiliKapUzeri,
    tertiary = FiyatYesili,
    onTertiary = FiyatYesiliUzeri,
    background = Zemin,
    onBackground = KoyuYazi,
    surface = Zemin,
    onSurface = KoyuYazi,
    onSurfaceVariant = GriYazi,
    // kartlar surfaceContainerLow alt menü surfaceContainer rengini kullanıyor ikisi de beyaz
    surfaceContainerLowest = Beyaz,
    surfaceContainerLow = Beyaz,
    surfaceContainer = Beyaz,
    surfaceContainerHigh = YuzeyYuksek,
    surfaceContainerHighest = YuzeyEnYuksek,
    outline = CizgiAcik,
    outlineVariant = CizgiAcikHafif,
    error = Kirmizi,
    onError = Beyaz,
    errorContainer = KirmiziKap,
    onErrorContainer = KirmiziKapUzeri
)

@Composable
fun PlantifyTheme(content: @Composable () -> Unit) {
    // telefon koyu moddaysa bile hep açık renkler kullanılıyor
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

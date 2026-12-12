package com.example.taskio_app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val Terracota = Color(0xFF9B2F00)

val VerdePetroleo = Color(0xFF006A63)

val Linho = Color(0xFFFCF9F4)

val LinhoSuave = Color(0xFFF6F3EE)

val TextoEscuro = Color(0xFF1C1C19)

private val BordaSutil = Color(0xFFE1BFB5)

val Erro = Color(0xFFBA1A1A)

val Ambar = Color(0xFFB45309)

val Red = Color(0xFFFF0000)

val White = Color(0xFFFFFFFF)

private val OrdemColors = lightColorScheme(
    primary = Terracota,
    onPrimary = Color.White,
    secondary = VerdePetroleo,
    onSecondary = Color.White,
    background = Linho,
    onBackground = TextoEscuro,
    surface = Linho,
    onSurface = TextoEscuro,
    surfaceVariant = Color(0xFFFFDBD0),
    onSurfaceVariant = Color(0xFF59413A),
    outlineVariant = BordaSutil,
    error = Erro
)

@Composable
fun OrdemTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OrdemColors,
        content = content
    )
}

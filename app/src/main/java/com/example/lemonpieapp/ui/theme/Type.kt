package com.example.lemonpieapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.lemonpieapp.R

val AlbertSans = FontFamily(
    Font(R.font.albert_sans_regular, FontWeight.Normal),
    Font(R.font.albert_sans_medium, FontWeight.Medium),
    Font(R.font.albert_sans_semibold, FontWeight.SemiBold)
)

private val Number = TextStyle(
    fontFamily = AlbertSans, fontWeight = FontWeight.Medium, fontSize = 120.sp, lineHeight = 0.95.em, letterSpacing = (-0.05).em
)
private val Heading = TextStyle(
    fontFamily = AlbertSans, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.025).em
)
private val Item = TextStyle(
    fontFamily = AlbertSans, fontWeight = FontWeight.Medium, fontSize = 21.sp, lineHeight = 26.sp, letterSpacing = (-0.01).em
)
private val Body = TextStyle(
    fontFamily = AlbertSans, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 24.sp
)

/** Toda la app usa cuatro tamaños: 120 para números, 34 para títulos, 21 para elementos y 17 para el resto. */
val Typography = Typography(
    displayLarge = Number,
    headlineLarge = Heading,
    headlineSmall = Item,
    titleLarge = Item,
    bodyLarge = Body,
    bodyMedium = Body,
    labelLarge = Body.copy(fontWeight = FontWeight.Medium)
)

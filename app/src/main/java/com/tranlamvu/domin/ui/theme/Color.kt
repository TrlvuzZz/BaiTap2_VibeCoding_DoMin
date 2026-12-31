package com.tranlamvu.domin.ui.theme

import androidx.compose.ui.graphics.Color

val PrimaryLight = Color(0xFF1565C0)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFD6E3FF)
val OnPrimaryContainerLight = Color(0xFF001B3E)
val BackgroundLight = Color(0xFFF4F6FA)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFE3E8F0)

val PrimaryDark = Color(0xFF8ECAFF)
val OnPrimaryDark = Color(0xFF003258)
val PrimaryContainerDark = Color(0xFF00497D)
val OnPrimaryContainerDark = Color(0xFFD6E3FF)
val BackgroundDark = Color(0xFF111418)
val SurfaceDark = Color(0xFF1B2027)
val SurfaceVariantDark = Color(0xFF28303B)

fun numberColor(number: Int, isDarkTheme: Boolean): Color {
    return if (isDarkTheme) {
        when (number) {
            1 -> Color(0xFF64B5F6)
            2 -> Color(0xFF81C784)
            3 -> Color(0xFFE57373)
            4 -> Color(0xFF9575CD)
            5 -> Color(0xFFFFB74D)
            6 -> Color(0xFF4DD0E1)
            7 -> Color(0xFFF06292)
            8 -> Color(0xFFB0BEC5)
            else -> Color.White
        }
    } else {
        when (number) {
            1 -> Color(0xFF1565C0)
            2 -> Color(0xFF2E7D32)
            3 -> Color(0xFFC62828)
            4 -> Color(0xFF4527A0)
            5 -> Color(0xFFBF360C)
            6 -> Color(0xFF00838F)
            7 -> Color(0xFF880E4F)
            8 -> Color(0xFF37474F)
            else -> Color.Black
        }
    }
}

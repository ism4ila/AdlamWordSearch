package com.adlam.wordsearch.ui.theme

import android.content.res.AssetManager
import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

fun getNotoSansAdlamFamily(assetManager: AssetManager): FontFamily {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        // Fallback : police système Adlam si API ≥ 28
        FontFamily.Default
    } else {
        // Utilise FontFamily + Font(assetManager, "fonts/NotoSansAdlam-Regular.ttf")
        FontFamily(
            Font("fonts/NotoSansAdlam-Regular.ttf", assetManager)
        )
    }
}

fun getAdlamTypography(assetManager: AssetManager): Typography {
    val adlamFontFamily = getNotoSansAdlamFamily(assetManager)

    val defaultTextStyle = TextStyle(
        fontFamily = adlamFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )

    return Typography(
        bodyLarge = defaultTextStyle,
        bodyMedium = defaultTextStyle.copy(fontSize = 14.sp),
        titleLarge = defaultTextStyle.copy(
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold
        ),
        headlineMedium = defaultTextStyle.copy(
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        ),
        labelSmall = defaultTextStyle.copy(
            fontSize = 11.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium
        )
    )
}
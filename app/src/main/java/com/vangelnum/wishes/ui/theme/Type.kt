package com.vangelnum.wishes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vangelnum.wishes.R

val InterTight = FontFamily(
    Font(R.font.intertightthin, FontWeight.Thin),
    Font(R.font.intertightextralight, FontWeight.ExtraLight),
    Font(R.font.intertightlight, FontWeight.Light),
    Font(R.font.intertightregular, FontWeight.Normal),
    Font(R.font.intertightmedium, FontWeight.Medium),
    Font(R.font.intertightsemibold, FontWeight.SemiBold),
    Font(R.font.intertightbold, FontWeight.Bold),
    Font(R.font.intertightextrabold, FontWeight.ExtraBold),
    Font(R.font.intertightblack, FontWeight.Black)
)

val CrayonDisplay = FontFamily(
    Font(R.font.intertightblack, FontWeight.Black),
    Font(R.font.intertightextrabold, FontWeight.ExtraBold),
    Font(R.font.intertightbold, FontWeight.Bold)
)

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CrayonDisplay,
        fontWeight = FontWeight.Black,
        fontSize = 52.sp,
        letterSpacing = (-0.5).sp,
        lineHeight = 60.sp
    ),
    displayMedium = TextStyle(
        fontFamily = CrayonDisplay,
        fontWeight = FontWeight.Black,
        fontSize = 42.sp,
        letterSpacing = (-0.25).sp,
        lineHeight = 50.sp
    ),
    displaySmall = TextStyle(
        fontFamily = CrayonDisplay,
        fontWeight = FontWeight.Black,
        fontSize = 34.sp,
        lineHeight = 42.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = CrayonDisplay,
        fontWeight = FontWeight.Black,
        fontSize = 30.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = CrayonDisplay,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CrayonDisplay,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)

package com.tourisain.xiangu.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tourisain.xiangu.R

/* ---- XiangU palette: lime-white limewash, ink, quiet stone ---- */
val LimeWhite = Color(0xFFF1F0E9)
val LimeWhiteLight = Color(0xFFFBFAF5)
val LimeWhiteDeep = Color(0xFFE3E3D7)
val Paper = Color(0xFFF7F6F0)
val Ink = Color(0xFF10110E)
val Secondary = Color(0xFF6F7168)
val Tertiary = Color(0xFF9A9C91)
val Hairline = Color(0x1A10110E)
val Sage = Color(0xFFDCE1CC)
val Oxblood = Color(0xFF79564B)

val DisplayFont = FontFamily(
    Font(R.font.cormorant_light, FontWeight.Light),
    Font(R.font.cormorant_regular, FontWeight.Normal),
    Font(R.font.cormorant_medium, FontWeight.Medium),
    Font(R.font.cormorant_italic, FontWeight.Normal, FontStyle.Italic)
)

val CjkSerif = FontFamily(
    Font(R.font.noto_serif_sc, FontWeight.Normal)
)

val SansFont = FontFamily(
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium)
)

/** Latin names get Cormorant; Chinese names get a proper Chinese serif. */
fun serifFor(text: String): FontFamily {
    val hasCjk = text.any { c ->
        val code = c.code
        code in 0x3400..0x4DBF || code in 0x4E00..0x9FFF || code in 0xF900..0xFAFF
    }
    return if (hasCjk) CjkSerif else DisplayFont
}

object T {
    val wordmark = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        letterSpacing = 0.7.sp,
        color = Ink
    )

    val hero = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 43.sp,
        lineHeight = 54.sp,
        letterSpacing = 1.8.sp,
        color = Ink
    )

    val pageTitle = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 44.sp,
        letterSpacing = 1.6.sp,
        color = Ink
    )

    val perfume = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 27.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.1.sp,
        color = Ink
    )

    val detailTitle = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 45.sp,
        lineHeight = 49.sp,
        letterSpacing = (-0.2).sp,
        color = Ink
    )

    val overline = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        letterSpacing = 2.3.sp,
        color = Secondary
    )

    val sectionCn = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        letterSpacing = 3.0.sp,
        color = Secondary
    )

    val meta = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp,
        color = Secondary
    )

    val count = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        letterSpacing = 2.0.sp,
        color = Secondary
    )

    val body = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.35.sp,
        color = Secondary
    )

    val note = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        lineHeight = 33.sp,
        letterSpacing = 0.8.sp,
        color = Ink
    )

    val quote = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontStyle = FontStyle.Italic,
        fontSize = 25.sp,
        lineHeight = 35.sp,
        letterSpacing = 0.1.sp,
        color = Ink
    )

    val input = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.4.sp,
        color = Ink
    )

    val inputLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 29.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.1.sp,
        color = Ink
    )

    val fieldLabel = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 8.5.sp,
        letterSpacing = 1.8.sp,
        color = Tertiary
    )

    val button = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 2.0.sp,
        color = Ink
    )

    val buttonLatin = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 1.8.sp,
        color = Ink
    )

    val segmented = TextStyle(
        fontFamily = CjkSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        letterSpacing = 0.8.sp
    )

    val micro = TextStyle(
        fontFamily = SansFont,
        fontWeight = FontWeight.Normal,
        fontSize = 9.sp,
        letterSpacing = 0.9.sp,
        color = Tertiary
    )
}

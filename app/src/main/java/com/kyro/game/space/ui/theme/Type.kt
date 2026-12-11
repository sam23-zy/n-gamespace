@file:OptIn(ExperimentalTextApi::class)

package com.kyro.game.space.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kyro.game.space.R

/*
 * Type system — Archivo (SIL OFL 1.1), one variable family on two widths.
 *
 *  - NoxSansFamily     normal width (100) for reading text and controls.
 *  - NoxDisplayFamily  semi-condensed (86) for titles and live numbers: telemetry,
 *                      energy, percentages. Narrow figures keep readouts compact
 *                      and give the app its instrument-panel voice.
 *
 * Requested Black / ExtraBold weights are mapped to a slightly lighter axis value so
 * legacy heavy styling across screens reads firm rather than shouty.
 */

private fun archivo(weight: FontWeight, axisWeight: Int, width: Float) = Font(
    resId = R.font.archivo,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(axisWeight),
        FontVariation.width(width)
    )
)

private const val SANS_WIDTH = 100f
private const val DISPLAY_WIDTH = 86f

val NoxSansFamily = FontFamily(
    archivo(FontWeight.Light, 300, SANS_WIDTH),
    archivo(FontWeight.Normal, 400, SANS_WIDTH),
    archivo(FontWeight.Medium, 500, SANS_WIDTH),
    archivo(FontWeight.SemiBold, 600, SANS_WIDTH),
    archivo(FontWeight.Bold, 680, SANS_WIDTH),
    archivo(FontWeight.ExtraBold, 720, SANS_WIDTH),
    archivo(FontWeight.Black, 760, SANS_WIDTH)
)

val NoxDisplayFamily = FontFamily(
    archivo(FontWeight.Normal, 420, DISPLAY_WIDTH),
    archivo(FontWeight.Medium, 520, DISPLAY_WIDTH),
    archivo(FontWeight.SemiBold, 600, DISPLAY_WIDTH),
    archivo(FontWeight.Bold, 680, DISPLAY_WIDTH),
    archivo(FontWeight.ExtraBold, 740, DISPLAY_WIDTH),
    archivo(FontWeight.Black, 780, DISPLAY_WIDTH)
)

/** Tabular figures so live numbers do not jitter while they update. */
private const val TABULAR = "tnum"

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = TABULAR
    ),
    displayMedium = TextStyle(
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = TABULAR
    ),
    displaySmall = TextStyle(
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = TABULAR
    ),
    headlineLarge = TextStyle(
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.1).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = NoxDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = TABULAR
    ),
    titleMedium = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.1.sp
    ),
    bodySmall = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = TABULAR
    ),
    labelMedium = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = TABULAR
    ),
    labelSmall = TextStyle(
        fontFamily = NoxSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = TABULAR
    )
)

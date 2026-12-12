package com.kyro.game.space.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * NOX design tokens — "Graphite" palette.
 *
 * A cool blue-graphite base keeps long sessions easy on the eyes on OLED panels.
 * Nox Red is the single brand color and is reserved for primary actions and the
 * selected state. Green / amber / sky are semantic only: healthy, caution, data.
 *
 * Token names are kept from the original palette so every screen picks up the
 * new values without code changes.
 */

// Brand — Nox Red
val KyroPrimary = Color(0xFFD93C44)        // filled primary buttons, selected nav
val KyroPrimaryLight = Color(0xFFEF5B61)   // pressed / hover tone
val KyroAccent = Color(0xFFF0656A)         // brand color used on dark surfaces (text, icons)
val KyroAccentDim = Color(0xFF3A171B)      // brand container
val KyroRedDeep = Color(0xFF8E1420)        // dark end of the red call-to-action gradient

// Background & surfaces (low → high elevation)
val KyroBackground = Color(0xFF0B0E13)
val KyroSurface = Color(0xFF12161D)
val KyroSurfaceVariant = Color(0xFF181D26)
val KyroSurfaceElevated = Color(0xFF20262F)
val KyroOutline = Color(0xFF2A313C)
val KyroOutlineVariant = Color(0xFF1F252E)

// Text & content
val KyroOnPrimary = Color(0xFFFFFFFF)
val KyroOnBackground = Color(0xFFE9EDF2)
val KyroOnSurface = Color(0xFFE4E8EE)
val KyroOnSurfaceVariant = Color(0xFF98A2AF)
val KyroTextFaint = Color(0xFF6B7584)

// Semantic indicators
val KyroGreen = Color(0xFF3CCB8E)   // healthy, connected, applied
val KyroOrange = Color(0xFFF2A93B)  // caution, warm temperature, pending
val KyroBlue = Color(0xFF5B9DF5)    // links, secondary information
val KyroCyan = Color(0xFF6BB8E8)    // data readouts and telemetry
val KyroError = Color(0xFFFF6B6B)   // errors, overheating
val KyroViolet = Color(0xFF8F7CF7)  // gaming accent: hero rims, selected navigation, glow

// Glass surfaces drawn over the animated space background
val KyroGlass = Color(0xA6151A22)       // translucent card fill
val KyroGlassRim = Color(0xFF3A4352)    // card hairline (used with alpha)

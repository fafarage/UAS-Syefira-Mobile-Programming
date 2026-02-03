package com.app.myvanity.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// --- PALET "MAGIC HOUR" (GRADASI HIDUP) ---

// Warna Dasar Gradasi
val MagicPeach = Color(0xFFFFCCBC)
val MagicPink = Color(0xFFF48FB1)
val MagicPurple = Color(0xFFCE93D8)

// 1. GRADIENT UTAMA (Background Layar)
// Diagonal dari Peach -> Pink -> Ungu (Sangat visual)
val AuroraBackgroundBrush = Brush.linearGradient(
    colors = listOf(MagicPeach, MagicPink, MagicPurple),
    start = androidx.compose.ui.geometry.Offset(0f, 0f),
    end = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
)

// 2. Element Colors
val GlassWhite = Color.White.copy(alpha = 0.95f) // Putih Kaca (Tidak 100% solid biar menyatu)
val DeepRoseAccent = Color(0xFFAD1457) // Warna Teks/Icon

// 3. Status Dots
val DotSafe = Color(0xFF69F0AE)
val DotWarning = Color(0xFFFFD740)
val DotExpired = Color(0xFFFF5252)

// --- ALIAS ---
val RosePrimary = DeepRoseAccent
val TextMain = Color(0xFF2D0C18) // Hitam kemerahan
val TextGrey = Color(0xFF6D4C59) // Abu kemerahan
val BackgroundWhite = MagicPeach // Fallback
val PureWhite = GlassWhite
val BorderGrey = Color.Transparent
val PrimaryCoral = DeepRoseAccent
val RoseSoft = MagicPink
val TextBlack = TextMain
val TextDarkGray = TextGrey
val TextWhite = Color.White
val SoftBackground = MagicPink
val AuroraBrush = AuroraBackgroundBrush
val RoseVariant = DeepRoseAccent
val StatusSafeText = Color.White
val StatusSafeBg = DotSafe
val StatusWarningText = TextMain
val StatusWarningBg = DotWarning
val StatusExpiredText = Color.White
val StatusExpiredBg = DotExpired
val AuraCoral = MagicPeach
val AuraPink = MagicPink
val AuraPurple = MagicPurple
val VibrantAuraBrush = AuroraBackgroundBrush
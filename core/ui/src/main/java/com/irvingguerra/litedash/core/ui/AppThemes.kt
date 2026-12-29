package com.irvingguerra.litedash.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Tema general de iDriveOS (fase 4): el aspecto de toda la app, aparte del Diseño de la
 * pantalla de inicio (que trae su acomodo, fondo, auto y colores) y aparte del modo claro u
 * oscuro ([ThemeMode] vive en la app). Ninguno toca lo guardado del otro: este tema pone el
 * fondo y el realce de fábrica, y encima van el color elegido y el del Diseño si los hay
 * (ver [themeColors]). Sin elegir, el limpio.
 *
 * Los temas de paga ([premium]) hoy se pueden elegir y probar en todo; la licencia que
 * los bloquea sin Pro llega en la fase de licencias, que leerá [isPremium] de aquí.
 */
enum class IDriveTheme(val stored: String, val isPremium: Boolean, val cardOpacityScale: Float) {
    CLEAN_MINIMAL("clean", false, 1f),
    GLASS_LAYERED("glass", true, 0.55f),
    DARK_CINEMATIC("cinematic", true, 0.85f),
    PREMIUM("premium", true, 0.75f),
    MODERN_HYBRID("hybrid", true, 0.65f);

    companion object {
        /** Sin elegir (o algo desconocido, de un respaldo viejo): el limpio, el de fábrica. */
        fun fromStored(value: String?) = entries.firstOrNull { it.stored == value } ?: CLEAN_MINIMAL
    }
}

/** El fondo del tema en claro u oscuro; el limpio es el de siempre, apenas azulado. */
private fun IDriveTheme.background(dark: Boolean): Color = when (this) {
    IDriveTheme.CLEAN_MINIMAL -> if (dark) Color(0xFF0E1013) else Color(0xFFE9ECF0)
    IDriveTheme.GLASS_LAYERED -> if (dark) Color(0xFF0A0F16) else Color(0xFFE3EAF2)
    IDriveTheme.DARK_CINEMATIC -> if (dark) Color(0xFF04070D) else Color(0xFFDFE6EF)
    IDriveTheme.PREMIUM -> if (dark) Color(0xFF0A1F44) else Color(0xFFD9E6F8)
    IDriveTheme.MODERN_HYBRID -> if (dark) Color(0xFF0C1B2E) else Color(0xFFE1EAF3)
}

/** Hacia qué color se tiñen las tarjetas (y cuánto), según el tema y el modo. El limpio, nada. */
private fun IDriveTheme.surfaceTint(dark: Boolean): Pair<Color, Float> = when (this) {
    IDriveTheme.CLEAN_MINIMAL -> (if (dark) Color(0xFF0E1013) else Color(0xFFE9ECF0)) to 0f
    IDriveTheme.GLASS_LAYERED -> (if (dark) Color(0xFF0B2447) else Color(0xFFDCE9F7)) to 0.35f
    IDriveTheme.DARK_CINEMATIC -> (if (dark) Color(0xFF050914) else Color(0xFFD7E0EC)) to if (dark) 0.55f else 0.40f
    IDriveTheme.PREMIUM -> (if (dark) Color(0xFF0A1F44) else Color(0xFFCBDCF2)) to 0.45f
    IDriveTheme.MODERN_HYBRID -> (if (dark) Color(0xFF0E2A47) else Color(0xFFD3E2F0)) to if (dark) 0.28f else 0.30f
}

/** El realce de fábrica del tema (azules profundos). Si el usuario eligió su color, ese va encima. */
private fun IDriveTheme.accentDefault(dark: Boolean): Color = when (this) {
    IDriveTheme.CLEAN_MINIMAL -> if (dark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    IDriveTheme.GLASS_LAYERED -> if (dark) Color(0xFF22D3EE) else Color(0xFF0891B2)
    IDriveTheme.DARK_CINEMATIC -> if (dark) Color(0xFF5B8CFF) else Color(0xFF2563EB)
    IDriveTheme.PREMIUM -> if (dark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
    IDriveTheme.MODERN_HYBRID -> if (dark) Color(0xFF38BDF8) else Color(0xFF0284C7)
}

/**
 * Los colores base vestidos con el tema de iDriveOS: fondo, tinte de las tarjetas y realce
 * de fábrica. No toca el principal ni los avisos (el ámbar y el verde siguen siendo ámbar y
 * verde diga lo que diga el tema). Va antes de [withAccent] y [withCards] en [themeColors]:
 * lo que eligió la persona —o lo que trajo su Diseño— manda y este tema no lo resetea.
 */
internal fun Colors.withIDriveTheme(theme: IDriveTheme): Colors {
    val (tint, amount) = theme.surfaceTint(dark)
    return copy(
        background = theme.background(dark),
        surface = lerp(surface, tint, amount),
        surfaceHigh = lerp(surfaceHigh, tint, amount * 0.8f),
        accent = theme.accentDefault(dark),
    )
}

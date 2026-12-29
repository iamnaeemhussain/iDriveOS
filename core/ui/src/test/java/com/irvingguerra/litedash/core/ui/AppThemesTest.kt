package com.irvingguerra.litedash.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppThemesTest {
    @Test fun ida_y_vuelta_del_valor_guardado() {
        for (theme in IDriveTheme.entries) {
            assertEquals(theme, IDriveTheme.fromStored(theme.stored))
        }
    }

    @Test fun sin_guardar_o_desconocido_queda_el_limpio() {
        assertEquals(IDriveTheme.CLEAN_MINIMAL, IDriveTheme.fromStored(null))
        assertEquals(IDriveTheme.CLEAN_MINIMAL, IDriveTheme.fromStored("otro"))
    }

    @Test fun solo_el_limpio_es_gratis() {
        assertFalse(IDriveTheme.CLEAN_MINIMAL.isPremium)
        for (theme in IDriveTheme.entries - IDriveTheme.CLEAN_MINIMAL) {
            assertTrue(theme.isPremium)
        }
    }

    @Test fun el_limpio_es_el_que_menos_transparencia_quita_a_las_tarjetas() {
        assertEquals(1f, IDriveTheme.CLEAN_MINIMAL.cardOpacityScale)
        for (theme in IDriveTheme.entries - IDriveTheme.CLEAN_MINIMAL) {
            assertTrue(theme.cardOpacityScale < 1f)
        }
    }

    @Test fun sin_color_elegido_manda_el_realce_del_tema() {
        assertEquals(
            Color(0xFF38BDF8),
            themeColors(dark = true, accent = null, cards = null, appTheme = IDriveTheme.CLEAN_MINIMAL).accent,
        )
        assertEquals(
            Color(0xFF5B8CFF),
            themeColors(dark = true, accent = null, cards = null, appTheme = IDriveTheme.DARK_CINEMATIC).accent,
        )
    }

    @Test fun el_color_elegido_manda_sobre_el_del_tema() {
        // El color de la persona (o el de su Diseño) nunca lo resetea el tema general.
        val colors = themeColors(dark = true, accent = Color(0xFFFF3B30), cards = null, appTheme = IDriveTheme.PREMIUM)
        assertEquals(Color(0xFFFF3B30), colors.primary)
        assertEquals(colors.primary, colors.accent)
    }

    @Test fun el_cinematografico_es_el_fondo_oscuro_mas_oscuro() {
        val clean = themeColors(dark = true, accent = null, cards = null, appTheme = IDriveTheme.CLEAN_MINIMAL).background
        val cinematic = themeColors(dark = true, accent = null, cards = null, appTheme = IDriveTheme.DARK_CINEMATIC).background
        assertEquals(Color(0xFF0E1013), clean)
        assertEquals(Color(0xFF04070D), cinematic)
        assertTrue(cinematic.luminance() < clean.luminance())
    }

    @Test fun el_premium_oscuro_es_azul_marino_profundo() {
        assertEquals(
            Color(0xFF0A1F44),
            themeColors(dark = true, accent = null, cards = null, appTheme = IDriveTheme.PREMIUM).background,
        )
    }

    @Test fun en_claro_el_realce_se_oscurece_para_leerse() {
        val accent = themeColors(dark = false, accent = null, cards = null, appTheme = IDriveTheme.CLEAN_MINIMAL).accent
        assertEquals(Color(0xFF0284C7), accent)
    }
}

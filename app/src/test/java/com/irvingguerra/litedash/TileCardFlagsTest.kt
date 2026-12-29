package com.irvingguerra.litedash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * La tarjeta propia de una pieza ("tcard"/"talpha") y lo demás de la pieza (reloj): se guardan y se quitan
 * sin tocar el resto de sus datos, y sin nada guardado la pieza se ve como de fábrica.
 */
class TileCardFlagsTest {
    @Test
    fun tileCardRoundTrips() {
        val noCard = WidgetFlags.put("wave=1", WidgetFlags.TCARD, null)
        assertEquals("wave=1", noCard)
        val withCard = WidgetFlags.put(noCard, WidgetFlags.TCARD, "FF112233")
        assertEquals(0xFF112233.toInt(), WidgetFlags.tileCardArgb(withCard))
        assertTrue(withCard.contains("wave=1"))
        // Quitar el color y la opacidad deja lo demás intacto (restablecer esta pieza).
        val dressed = WidgetFlags.put(withCard, WidgetFlags.TALPHA, "50")
        assertEquals(50, WidgetFlags.tileCardAlphaPercent(dressed))
        val bare = WidgetFlags.strip(dressed, WidgetFlags.TCARD, WidgetFlags.TALPHA)
        assertEquals("wave=1", bare)
        assertNull(WidgetFlags.tileCardArgb(bare))
        assertNull(WidgetFlags.tileCardAlphaPercent(bare))
    }

    @Test
    fun damagedValuesReadAsNone() {
        assertNull(WidgetFlags.tileCardArgb("tcard=xyz"))
        assertNull(WidgetFlags.tileCardArgb(""))
        assertNull(WidgetFlags.tileCardAlphaPercent("talpha=abc"))
        assertEquals(100, WidgetFlags.tileCardAlphaPercent("talpha=150"))
        assertEquals(0, WidgetFlags.tileCardAlphaPercent("talpha=-5"))
    }

    @Test
    fun clockAppearanceRoundTripsAndStrips() {
        var data = WidgetFlags.put("", WidgetFlags.CLOCK_SIZE, "125")
        data = WidgetFlags.put(data, WidgetFlags.CLOCK_BOLD, "1")
        assertEquals("125", WidgetFlags.value(data, WidgetFlags.CLOCK_SIZE))
        assertEquals("1", WidgetFlags.value(data, WidgetFlags.CLOCK_BOLD))
        // Restablecer la pieza quita tamaño y negrita sin tocar sus demás opciones (la fecha, p. ej.).
        val withDate = WidgetFlags.put(data, WidgetFlags.DATE, "1")
        assertEquals("date=1", WidgetFlags.strip(withDate, WidgetFlags.CLOCK_SIZE, WidgetFlags.CLOCK_BOLD))
    }
}

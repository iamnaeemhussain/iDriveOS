package com.irvingguerra.litedash

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Los formatos puros de las piezas de información (GPS, brújula, batería) y la lista de recientes: decimales con
 * punto siempre, DMS en grados/minutos/segundos, el punto cardinal tras el redondeo de 22.5°, el giro más corto
 * para suavizar la aguja, y las recientes sin repetir ni pasarse del tope.
 */
class InfoFormatTest {
    @Test
    fun decimalCoordinatesKeepThePointAndHemisphere() {
        assertEquals("19.432608N", formatCoordinateDecimal(19.4326083, 'N', 'S'))
        assertEquals("99.133208O", formatCoordinateDecimal(-99.133208, 'E', 'O'))
        assertEquals("0.000000N", formatCoordinateDecimal(0.0, 'N', 'S'))
    }

    @Test
    fun dmsCoordinatesSplitDegreesMinutesSeconds() {
        assertEquals("19°25'57.4\"N", formatCoordinateDms(19.4326083, 'N', 'S'))
        assertEquals("0°30'00.0\"O", formatCoordinateDms(-0.5, 'E', 'O'))
        assertEquals("90°00'00.0\"S", formatCoordinateDms(-90.0, 'N', 'S'))
    }

    @Test
    fun cardinalIndexRoundsAtTheHalfPoint() {
        assertEquals(0, cardinalIndex(0f))
        assertEquals(0, cardinalIndex(22.4f))
        assertEquals(1, cardinalIndex(22.5f))
        assertEquals(1, cardinalIndex(45f))
        assertEquals(2, cardinalIndex(90f))
        assertEquals(4, cardinalIndex(180f))
        assertEquals(0, cardinalIndex(359f))
        assertEquals(0, cardinalIndex(360f))
        assertEquals(0, cardinalIndex(-10f))
        assertEquals(7, cardinalIndex(315f))
    }

    @Test
    fun shortestAngleGoesTheShortWayAround() {
        assertEquals(20f, shortestAngle(350f, 10f))
        assertEquals(-20f, shortestAngle(10f, 350f))
        assertEquals(0f, shortestAngle(90f, 90f))
        assertEquals(180f, shortestAngle(0f, 180f))
    }

    @Test
    fun batteryPercentGuardsBadReadings() {
        assertEquals(50, batteryPercent(50, 100))
        assertEquals(50, batteryPercent(1, 2))
        assertEquals(0, batteryPercent(0, 100))
        assertEquals(100, batteryPercent(150, 100))
        assertEquals(-1, batteryPercent(-1, 100))
        assertEquals(-1, batteryPercent(50, 0))
    }

    @Test
    fun recentsNewestFirstWithoutRepeatsOrOverflow() {
        assertEquals(listOf("c", "a", "b"), mergedRecents(listOf("a", "b"), "c"))
        assertEquals(listOf("b", "a"), mergedRecents(listOf("a", "b"), "b"))
        assertEquals(listOf("a", "b"), mergedRecents(listOf("a", "b"), ""))
        val capped = mergedRecents((1..20).map { it.toString() }, "x")
        assertEquals(RECENT_MAX, capped.size)
        assertEquals("x", capped.first())
        assertTrue(capped.size == capped.toSet().size)
    }
}

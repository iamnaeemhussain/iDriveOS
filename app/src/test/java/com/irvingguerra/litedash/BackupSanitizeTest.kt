package com.irvingguerra.litedash

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lo que sale en un respaldo sin números de esta pantalla: los acomodos guardados como JSON (perfiles y Diseños
 * tuyos) llevan el `w=` de los widgets de otra app, que en otra instalación no vale nada; al salir quedan como
 * lugares pendientes con su proveedor y la pista «h=» — y lo demás no se toca.
 */
class BackupSanitizeTest {
    private val hostLayout = "hw-1\thostWidget\t0\t0\t4\t4\tw=12;p=com.example.widget/.Widget\t"

    // Se lee el acomodo ya decodificado: el JSON escrito escapa las barras («\/») y un «contains» sobre el
    // texto crudo pelearía con eso en vez de con lo que importa.
    private fun layoutIn(cleaned: String, inPages: Boolean): String {
        val first = JSONArray(cleaned).getJSONObject(0)
        return if (inPages) first.getJSONArray("pages").getJSONObject(0).getString("layout") else first.getString("layout")
    }

    @Test
    fun profilePagesLoseWidgetNumbers() {
        val text = JSONArray().put(JSONObject().put("pages", JSONArray().put(JSONObject().put("layout", hostLayout)))).toString()
        val layout = layoutIn(Backup.sanitizeStoredLayouts(text), inPages = true)
        assertFalse(layout, layout.contains("w=12"))
        assertTrue(layout, layout.contains("p=com.example.widget/.Widget;h=12"))
    }

    @Test
    fun myDesignLayoutLosesWidgetNumber() {
        val text = JSONArray().put(JSONObject().put("layout", hostLayout)).toString()
        val layout = layoutIn(Backup.sanitizeStoredLayouts(text), inPages = false)
        assertFalse(layout, layout.contains("w=12"))
        assertTrue(layout, layout.contains("p=com.example.widget/.Widget;h=12"))
    }

    @Test
    fun damagedOrForeignContentPassesThrough() {
        assertEquals("nope", Backup.sanitizeStoredLayouts("nope"))
        assertEquals("v", Backup.sanitizeForBackup(mapOf("other" to mapOf("k" to "v")))["other"]?.get("k"))
    }

    @Test
    fun onlyTheStoredLayoutKeysAreTouched() {
        val stores = mapOf(PrefKeys.FILE to mapOf(PrefKeys.LAYOUT_PROFILES to "garbage", "untouched" to "x"))
        val out = Backup.sanitizeForBackup(stores)
        assertEquals("garbage", out[PrefKeys.FILE]?.get(PrefKeys.LAYOUT_PROFILES))
        assertEquals("x", out[PrefKeys.FILE]?.get("untouched"))
    }
}

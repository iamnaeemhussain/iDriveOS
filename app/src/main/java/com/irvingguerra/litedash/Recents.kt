// Las recientes del cajón: las apps abiertas desde aquí (cajón, barra y piezas de app), sin servicio de uso de
// Android (que en una pantalla de auto casi nunca se puede pedir). Se anota al abrir ([AppRepository.onOpened], lo
// pone [LiteDashApp]): la más nueva primero, sin repetir, hasta [RECENT_MAX]. Sin permiso de nada y se guardan con
// las demás preferencias.
package com.irvingguerra.litedash

/** Lo más que se guarda de recientes (las que enseña el cajón). */
internal const val RECENT_MAX = 12

/** [current] con [key] primero y sin repetirla; hasta [RECENT_MAX]. Una clave vacía no cambia nada. */
internal fun mergedRecents(current: List<String>, key: String, max: Int = RECENT_MAX): List<String> =
    if (key.isBlank()) current else (listOf(key) + current.filter { it != key }).take(max)

/** Anota que se abrió la app de [key] ([com.irvingguerra.litedash.feature.apps.App.key]) en las recientes. */
internal fun Preferences.recordRecentApp(key: String) {
    if (key.isBlank()) return
    val merged = mergedRecents(recentApps.orEmpty(), key)
    if (merged != recentApps) recentApps = merged
}

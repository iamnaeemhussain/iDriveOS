// Perfiles con nombre: el acomodo de *todas* las páginas guardado con un nombre, para volver a él de un toque
// (distinto de un Diseño tuyo, que guarda una página con los colores de la app: un perfil solo guarda el acomodo).
// Viven en las preferencias de siempre ([Preferences.layoutProfiles], JSON como [MyDesign]); aplicar uno ajusta cada
// página a la cuadrícula de ahora ([DashboardState.applyAll]) y deja «Deshacer» a mano en el mismo panel.
package com.irvingguerra.litedash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.irvingguerra.litedash.core.ui.Button
import com.irvingguerra.litedash.core.ui.Label
import com.irvingguerra.litedash.core.ui.LocalColors
import com.irvingguerra.litedash.core.ui.TextInput
import com.irvingguerra.litedash.core.ui.Typography
import com.irvingguerra.litedash.feature.dashboard.PageSnapshot
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Un perfil con nombre: su [name] y sus páginas tal como estaban ([PageSnapshot], en la cuadrícula de entonces). */
internal data class LayoutProfile(val id: String, val name: String, val pages: List<PageSnapshot>) {
    private fun json() = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("pages", JSONArray().apply { pages.forEach { put(JSONObject().apply { putPage(it) }) } })
    }

    companion object {
        /** Los ids de los perfiles empiezan así (los de Diseños tuyos son [MyDesign.PREFIX]). */
        const val PREFIX = "profile-"

        fun encode(all: List<LayoutProfile>): String? = if (all.isEmpty()) null else JSONArray().apply { all.forEach { put(it.json()) } }.toString()

        /** Lo guardado por [encode]; uno dañado se salta (los demás se conservan). */
        fun decode(text: String?): List<LayoutProfile> {
            if (text.isNullOrEmpty()) return emptyList()
            val array = try {
                JSONArray(text)
            } catch (e: JSONException) {
                return emptyList()
            }
            return (0 until array.length()).mapNotNull { i ->
                try {
                    val o = array.getJSONObject(i)
                    val pages = o.getJSONArray("pages")
                    LayoutProfile(
                        o.getString("id"), o.getString("name"),
                        (0 until pages.length()).mapNotNull { j -> pages.getJSONObject(j).page() },
                    ).takeIf { it.pages.isNotEmpty() }
                } catch (e: JSONException) {
                    null
                }
            }
        }
    }
}

/** Los perfiles, leídos una vez por texto (como [Preferences.mine]). */
private var readProfiles: Pair<String, List<LayoutProfile>>? = null

internal val Preferences.profiles: List<LayoutProfile>
    get() {
        val text = layoutProfiles ?: return emptyList()
        readProfiles?.let { (from, all) -> if (from == text) return all }
        return LayoutProfile.decode(text).also { readProfiles = text to it }
    }

/** Guarda las [pages] de ahora como un perfil llamado [name] (un id nuevo cada vez). */
internal fun saveLayoutProfile(prefs: Preferences, name: String, pages: List<PageSnapshot>) {
    if (pages.isEmpty()) return
    val all = prefs.profiles
    var id = LayoutProfile.PREFIX + System.currentTimeMillis().toString(36)
    var n = 0
    while (all.any { it.id == id }) id = LayoutProfile.PREFIX + System.currentTimeMillis().toString(36) + "-" + (++n)
    prefs.layoutProfiles = LayoutProfile.encode(all + LayoutProfile(id, name, pages))
}

/** Borra el perfil [id]; su acomodo actual no cambia. */
internal fun deleteLayoutProfile(prefs: Preferences, id: String) {
    prefs.layoutProfiles = LayoutProfile.encode(prefs.profiles.filterNot { it.id == id })
}

/** Le pone [name] al perfil [id]. */
internal fun renameLayoutProfile(prefs: Preferences, id: String, name: String) {
    prefs.layoutProfiles = LayoutProfile.encode(prefs.profiles.map { if (it.id == id) it.copy(name = name) else it })
}

/** Marca de «guardar uno nuevo» en el panel (los demás valores son el id del perfil a renombrar). */
private const val NEW_PROFILE = ""

/** Para el campo del nombre: toma el cursor al aparecer (se tocó «guardar» o «renombrar» para escribir). */
@Composable
private fun profileFocusedAtOnce(): Modifier {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    return Modifier.focusRequester(focus)
}

/**
 * Los perfiles con nombre: guardar el acomodo actual, poner uno (con «Deshacer» enseguida), renombrarlo o borrarlo, y
 * restablecer el acomodo de fábrica (una página, la plantilla recomendada). Aplicar y restablecer capturan antes el
 * acomodo completo, así que «Deshacer» regresa todo tal cual.
 */
@Composable
fun ProfilesPanel(d: Dependencies, close: () -> Unit) {
    val c = LocalColors.current
    val prefs = d.prefs
    if (d.dashboard.grid == null) return
    val profiles = prefs.profiles
    // Lo que había antes de aplicar (o restablecer): «Deshacer» lo regresa tal cual.
    var undo by remember { mutableStateOf<List<PageSnapshot>?>(null) }
    // El nombre que se escribe: uno nuevo ([NEW_PROFILE]) o el del perfil [id]; el campo empieza vacío y enseña el
    // que quedaría ([proposed]); guardar sin escribir deja ese.
    var naming by remember { mutableStateOf<String?>(null) }
    var typed by remember { mutableStateOf("") }
    var proposed by remember { mutableStateOf("") }
    fun name(id: String, hint: String) {
        typed = ""
        proposed = hint
        naming = id
    }
    fun named() {
        val id = naming ?: return
        val name = designName(typed) ?: proposed
        if (id == NEW_PROFILE) saveLayoutProfile(prefs, name, d.dashboard.snapshotAll())
        else renameLayoutProfile(prefs, id, name)
        naming = null
    }
    fun put(pages: List<PageSnapshot>) {
        undo = d.dashboard.snapshotAll()
        d.dashboard.applyAll(pages)
    }
    val defaultName = stringResource(R.string.profiles_default_name, profiles.size + 1)
    PanelScaffold(stringResource(R.string.profiles_title), close) {
        // El nombre se escribe arriba de todo: el teclado nunca lo tapa (como en Diseños).
        if (naming != null) Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TextInput(typed, { typed = it.take(MY_DESIGN_NAME_MAX) }, proposed, Modifier.weight(1f).then(profileFocusedAtOnce()), compact = true, onDone = ::named)
            Button(stringResource(R.string.cancel), { naming = null })
            Button(stringResource(R.string.design_save), ::named, primary = true)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Label(stringResource(R.string.profiles_help), Typography.body, c.textMuted)
            if (undo != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Label(stringResource(R.string.profiles_applied), Typography.body, c.accent, modifier = Modifier.weight(1f))
                Button(stringResource(R.string.profiles_undo), {
                    d.dashboard.applyAll(undo.orEmpty())
                    undo = null
                }, primary = true)
            }
            profiles.forEach { profile ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Label(profile.name, Typography.body, c.text)
                        Label(stringResource(R.plurals.profiles_pages, profile.pages.size, profile.pages.size), Typography.small, c.textMuted)
                    }
                    Button(stringResource(R.string.profiles_apply), { put(profile.pages) }, primary = true)
                    Button(stringResource(R.string.profiles_rename), { name(profile.id, profile.name) })
                    Confirmed(
                        stringResource(R.string.confirm_delete),
                        stringResource(R.string.profiles_delete_title, profile.name),
                        stringResource(R.string.confirm_delete),
                        stringResource(R.string.profiles_delete_message),
                    ) { deleteLayoutProfile(prefs, profile.id) }
                }
            }
            if (profiles.isEmpty()) Label(stringResource(R.string.profiles_empty), Typography.body, c.textMuted)
            Button(stringResource(R.string.profiles_save_current), { name(NEW_PROFILE, defaultName) }, primary = true)
            Confirmed(
                stringResource(R.string.profiles_factory),
                stringResource(R.string.profiles_factory_title),
                stringResource(R.string.profiles_factory_confirm),
                stringResource(R.string.profiles_factory_message),
            ) { d.dashboard.factoryPage()?.let { put(listOf(it)) } }
        }
    }
}

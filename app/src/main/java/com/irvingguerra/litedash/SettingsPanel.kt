// Ajustes: secciones, menú, pestañas y la tarjeta compartida.
package com.irvingguerra.litedash

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.irvingguerra.litedash.core.ui.Card
import com.irvingguerra.litedash.core.ui.Icon
import com.irvingguerra.litedash.core.ui.Icons
import com.irvingguerra.litedash.core.ui.Label
import com.irvingguerra.litedash.core.ui.LocalColors
import com.irvingguerra.litedash.core.ui.Radius
import com.irvingguerra.litedash.core.ui.Segmented
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import com.irvingguerra.litedash.core.ui.Button
import com.irvingguerra.litedash.core.ui.Icon
import com.irvingguerra.litedash.core.ui.Typography
import com.irvingguerra.litedash.core.ui.blockTouches

/** Secciones de Ajustes en el orden del menú: cada cosa vive en un solo lugar. */
enum class SettingsSection(val title: Int) {
    THEMES(R.string.sec_themes), DESIGNS(R.string.sec_designs), WIDGETS(R.string.sec_widgets),
    APPS(R.string.sec_apps), NAVIGATION(R.string.tab_navigation), ONLINE(R.string.sec_online),
    DISPLAY(R.string.sec_display), SYSTEM_DEVICE(R.string.sec_system_device), BACKUP(R.string.sec_backup),
    ABOUT(R.string.sec_about), LICENSE(R.string.sec_license),
}

/**
 * Todas las secciones salen siempre: lo de un módulo apagado (Taller sin OBD, Llantas sin fuente) vive ahora
 * como pestaña dentro de Sistema y dispositivo y se ofrece ahí mismo al prender el módulo.
 */
private fun SettingsSection.shown(d: Dependencies, current: SettingsSection) = true

private fun SettingsSection.icon() = when (this) {
    SettingsSection.THEMES -> Icons.moon
    SettingsSection.DESIGNS -> Icons.dashboard
    SettingsSection.WIDGETS -> Icons.list
    SettingsSection.APPS -> Icons.apps
    SettingsSection.NAVIGATION -> Icons.map
    SettingsSection.ONLINE -> Icons.phone
    SettingsSection.DISPLAY -> Icons.settings
    SettingsSection.SYSTEM_DEVICE -> Icons.car
    SettingsSection.BACKUP -> Icons.folder
    SettingsSection.ABOUT -> Icons.info
    SettingsSection.LICENSE -> Icons.star
}

/**
 * Ajustes como en las pantallas de auto: menú de secciones a la izquierda y
 * tarjetas a la derecha. En pantallas angostas el menú queda solo con íconos.
 */
@Composable
fun SettingsPanel(
    d: Dependencies,
    revision: Int,
    close: () -> Unit,
    onEdit: () -> Unit,
    /** El panel Plantillas (Inicio y apariencia → Inicio → Acomodo). */
    onTemplates: () -> Unit,
    /** El panel Diseños (Inicio y apariencia → Inicio → Diseño). */
    onDesigns: () -> Unit,
    /** El panel Agregar del inicio (Inicio y apariencia → Inicio → Agregar widget). */
    onAddTile: () -> Unit,
    /** El panel Perfiles del acomodo (Inicio y apariencia → Inicio → Acomodo). */
    onProfiles: () -> Unit,
    start: SettingsSection = SettingsSection.SYSTEM_DEVICE,
    /** La pestaña de Sistema y dispositivo con la que abre («workshop»/«tires» al venir de esas piezas). */
    startDeviceTab: String = "car",
    /** Las llantas a pantalla completa (desde la tarjeta de Salud). */
    onTires: () -> Unit = {},
    /** La sección que se ve, cada vez que cambia (la usa «Volver al inicio si no tocas la pantalla»). */
    onSection: (SettingsSection) -> Unit = {},
) {
    val c = LocalColors.current
    // Si el inicio pide otra sección con Ajustes abiertos (p. ej. el aviso de la calibración), cambia a ella.
    var section by rememberSaveable(start) { mutableStateOf(start) }
    // Con la sección de llave se lee aquí mismo: así se avisa cada vez que cambia (no solo al abrir).
    LaunchedEffect(section) { onSection(section) }
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .canvas()
            // Atrapa los toques para que no lleguen al inicio de abajo.
            .blockTouches()
            .safeDrawingPadding(),
    ) {
        // Angosto (menú solo con íconos) si con el menú ancho las tarjetas quedarían apretadas (p. ej. 1080×1920 a 240 dpi).
        val narrow = maxWidth < WIDE_MENU + MIN_CONTENT
        // Con Navegación el menú creció: sus renglones se encogen lo justo para verse todos sin deslizar
        // (hasta MENU_ENTRY_MIN; en pantallas más bajas se desliza, como antes).
        val sections = SettingsSection.entries.filter { it.shown(d, section) }
        val entry = ((maxHeight - MENU_FIXED) / (sections.size + 1) - MENU_GAP).coerceIn(MENU_ENTRY_MIN, MENU_ENTRY)
        Row(Modifier.fillMaxSize()) {
            Column(
                Modifier.width(if (narrow) 88.dp else WIDE_MENU).fillMaxHeight().verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(MENU_GAP),
            ) {
                MenuEntry(Icons.back, stringResource(R.string.back_home), selected = false, narrow, entry, close)
                Spacer(Modifier.height(10.dp))
                for (s in sections) MenuEntry(s.icon(), stringResource(s.title), s == section, narrow, entry) { section = s }
            }
            // Cada sección con su propio scroll: al cambiar de sección se empieza arriba.
            key(section) {
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(start = 8.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Label(stringResource(section.title), Typography.title.copy(fontSize = 30.sp), maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                        // Navegando: la pastilla de la guía (lleva a ella).
                        LocalGuidePill.current?.invoke()
                    }
                    when (section) {
                        SettingsSection.THEMES -> ThemeBrightnessSettings(d.prefs, revision)
                        SettingsSection.DESIGNS -> DesignHomeSettings(d, onEdit, onTemplates, onDesigns, onAddTile, onProfiles)
                        SettingsSection.WIDGETS -> WidgetsSettings(d, onEdit, onTemplates, onAddTile, onProfiles)
                        SettingsSection.APPS -> AppsSettings(d)
                        SettingsSection.NAVIGATION -> NavigationSettings(d, requestMap = {
                            openMapRequest()
                            section = SettingsSection.SYSTEM_DEVICE
                        })
                        SettingsSection.ONLINE -> {
                            WeatherModuleRow(d)
                            PhoneSettings(d)
                        }
                        SettingsSection.DISPLAY -> DisplaySettings(d, revision)
                        SettingsSection.SYSTEM_DEVICE -> SystemDeviceSettings(d, revision, startDeviceTab, onTires)
                        SettingsSection.BACKUP -> BackupCard()
                        SettingsSection.ABOUT -> SystemSettings(d, openMaps = { query ->
                            openOfflineMaps(query)
                            section = SettingsSection.NAVIGATION
                        }, includeBackup = false)
                        SettingsSection.LICENSE -> LicenseSettings()
                    }
                }
            }
        }
    }
}

/**
 * Sistema y dispositivo, en pestañas: tu auto, los módulos (con permisos), el volante y —con su módulo
 * prendido— el Taller y las Llantas. [startTab] es con la que abre al venir de una pieza («workshop»/«tires»);
 * los módulos llevan a su pestaña al tocar su renglón.
 */
@Composable
private fun SystemDeviceSettings(d: Dependencies, revision: Int, startTab: String, onTires: () -> Unit) {
    val available = buildList {
        add("car" to R.string.your_car)
        add("modules" to R.string.modules)
        add("wheel" to R.string.wheel)
        // Con el OBD apagado el escáner ni se crea; sin fuente de llantas, esa pestaña no sale.
        if (d.obdModule) add("workshop" to R.string.workshop)
        if (d.hasTpmsSource) add("tires" to R.string.tires)
    }
    var tab by remember(startTab) { mutableStateOf(startTab) }
    val shown = available.firstOrNull { it.first == tab }?.first ?: available.first().first
    Segmented(available.map { (key, title) -> key to stringResource(title) }, shown, { tab = it })
    when (shown) {
        "modules" -> Modules(d, revision, open = { tab = it })
        "wheel" -> {
            SettingsCard(help = stringResource(R.string.wheel_help)) { WheelSettings(d.wheel, d.prefs) }
            SettingsCard(stringResource(R.string.wheel_assigned)) { WheelAssigned(d.prefs) }
        }
        // Con el OBD apagado el escáner ni se crea (la pestaña ni sale).
        "workshop" -> Workshop(d, onTires)
        "tires" -> TiresSettings(d)
        else -> CarSettings(d)
    }
}

/**
 * Widgets y barra: lo de la barra de apps y los atajos al acomodo. Cada widget se personaliza pieza por
 * pieza desde su engrane en el inicio.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WidgetsSettings(d: Dependencies, onEdit: () -> Unit, onTemplates: () -> Unit, onAddTile: () -> Unit, onProfiles: () -> Unit) {
    BarSettingsTab(d)
    SettingsCard(stringResource(R.string.layout), stringResource(R.string.widgets_help)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(stringResource(R.string.arrange), onEdit, primary = true)
            Button(stringResource(R.string.templates), onTemplates)
            Button(stringResource(R.string.profiles_title), onProfiles)
            Button(stringResource(R.string.add_widget), onAddTile)
        }
    }
}

/**
 * Prueba y Pro: la licencia llega con su actualización (servidor y activación en línea); hasta entonces todo
 * va incluido y esta sección solo lo anuncia. El inicio nunca se bloquea: la licencia es solo de extras.
 */
@Composable
private fun LicenseSettings() {
    val c = LocalColors.current
    SettingsCard(stringResource(R.string.sec_license), stringResource(R.string.license_coming)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.star, c.accent, 28.dp)
            Label(stringResource(R.string.license_coming_body), Typography.body, c.textMuted)
        }
    }
}

/**
 * Pestañas de una sección con muchas partes (para no hacer tanto scroll). Devuelve la
 * elegida; se recuerda por sección ([key]) mientras LiteDash siga abierto (solo en memoria).
 * [start] = con cuál abre esta vez (se ve desde el primer cuadro y queda recordada; solo cuenta al entrar).
 */
@Composable
internal fun tabs(titles: List<Int>, key: String, start: Int? = null): Int {
    var opening by remember { mutableStateOf(start) }
    LaunchedEffect(Unit) {
        opening?.let { TabMemory[key] = it }
        opening = null
    }
    val selected = opening ?: TabMemory[key] ?: 0
    // Mismo control que las opciones (estilo iOS): una pestaña a la vez. Si no caben bajan de renglón (como cualquier
    // Segmented): todas a la vista, también la elegida al abrir desde otro lado (antes se desplazaban y la última
    // quedaba cortada sin que se notara que había más).
    Segmented(titles.mapIndexed { i, t -> i to stringResource(t) }, selected, {
        opening = null
        TabMemory[key] = it
    })
    return selected
}

/** Lo que mide el menú de Ajustes con nombres y lo mínimo que necesitan las tarjetas a su lado (con márgenes). */
private val WIDE_MENU = 270.dp
private val MIN_CONTENT = 452.dp

/** Alto de un renglón del menú, lo menos que se encoge para que quepan todos, su separación y lo fijo (márgenes + el espacio tras «Volver»). */
private val MENU_ENTRY = 64.dp
private val MENU_ENTRY_MIN = 48.dp
private val MENU_GAP = 6.dp
private val MENU_FIXED = 34.dp

/** Las pestañas de Ajustes → Acerca de y ayuda ([SystemTab]). */
internal const val SYSTEM_TABS = "system"

/** Ajustes → Acerca de y ayuda abre en Acerca de (desde el aviso de versión nueva). */
internal fun openAbout() = selectTab(SYSTEM_TABS, SystemTab.ABOUT.ordinal)

/**
 * La pestaña elegida en cada sección (al cambiar de sección, o cerrar y abrir Ajustes, sigue ahí).
 * Solo en memoria: no se guarda, así que sus claves pueden cambiar sin migrar nada.
 */
private val TabMemory = mutableStateMapOf<String, Int>()

/** Cambia a otra pestaña de la sección [key] desde su contenido (p. ej. de Salud a Códigos). */
internal fun selectTab(key: String, index: Int) {
    TabMemory[key] = index
}

@Composable
private fun MenuEntry(icon: ImageVector, text: String, selected: Boolean, narrow: Boolean, height: Dp, onClick: () -> Unit) {
    val c = LocalColors.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(Radius.card))
            .background(if (selected) c.surfaceHigh else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (narrow) Arrangement.Center else Arrangement.Start,
    ) {
        Icon(icon, if (selected) c.accent else c.textMuted, 26.dp)
        if (!narrow) Label(text, Typography.subtitle, if (selected) c.text else c.textMuted, maxLines = 1, modifier = Modifier.padding(start = 16.dp))
    }
}

/** Tarjeta de Ajustes: título (opcional), controles y una ayuda abajo (opcional). */
@Composable
internal fun SettingsCard(
    title: String? = null,
    help: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalColors.current
    Card(Modifier.fillMaxWidth().widthIn(max = 860.dp)) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (title != null) Label(title, Typography.subtitle, maxLines = 1)
            content()
            if (help != null) Label(help, Typography.small, c.textMuted)
        }
    }
}


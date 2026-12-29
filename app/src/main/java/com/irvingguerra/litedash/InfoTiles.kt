// Piezas de información del sistema (GPS, brújula, batería, saludo y conexiones): lo que la pantalla sabe de sí
// misma, sin módulos del auto. Cada una se degrada sola: sin permiso, sin sensor o sin radio no se cae, solo dice
// que no está («esperando», «sin permiso», «no disponible»). Los formatos puros van arriba y los cubre
// InfoFormatTest.
package com.irvingguerra.litedash

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Looper
import android.view.Surface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationListenerCompat
import com.irvingguerra.litedash.core.ui.CardOrBare
import com.irvingguerra.litedash.core.ui.Icon
import com.irvingguerra.litedash.core.ui.Icons
import com.irvingguerra.litedash.core.ui.Label
import com.irvingguerra.litedash.core.ui.LocalColors
import com.irvingguerra.litedash.core.ui.Typography
import com.irvingguerra.litedash.core.ui.fitFont
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// ── Formatos puros (InfoFormatTest) ──────────────────────────────────────────

/** Una coordenada decimal con su hemisferio: `19.432608N` (punto decimal siempre, como se lee en mapas). */
internal fun formatCoordinateDecimal(value: Double, positive: Char, negative: Char): String =
    String.format(Locale.US, "%.6f", abs(value)) + if (value >= 0) positive else negative

/** Una coordenada en grados, minutos y segundos: `19°26'38.4"N`. */
internal fun formatCoordinateDms(value: Double, positive: Char, negative: Char): String {
    val total = abs(value)
    val degrees = total.toInt()
    val minutesFull = (total - degrees) * 60
    val minutes = minutesFull.toInt()
    val seconds = (minutesFull - minutes) * 60
    return String.format(Locale.US, "%d°%02d'%04.1f\"%s", degrees, minutes, seconds, if (value >= 0) positive else negative)
}

/** El punto cardinal (0=N … 7=NO) de unos [degrees] de rumbo. */
internal fun cardinalIndex(degrees: Float): Int {
    val normalized = ((degrees % 360f) + 360f) % 360f
    return (((normalized + 22.5f) / 45f).toInt()) % 8
}

/** La diferencia más corta de [from] a [to] en grados (-180..180): para suavizar la brújula sin dar la vuelta entera. */
internal fun shortestAngle(from: Float, to: Float): Float {
    var diff = (to - from) % 360f
    if (diff > 180f) diff -= 360f
    if (diff < -180f) diff += 360f
    return diff
}

/** Lo que una lectura de batería dice de la pieza ([BatteryInfo.percent] -1 = no se pudo leer). */
internal data class BatteryInfo(val percent: Int, val charging: Boolean, val full: Boolean, val plugged: Int, val tempC: Float?)

internal fun batteryPercent(level: Int, scale: Int): Int = if (level < 0 || scale <= 0) -1 else (level * 100 / scale).coerceIn(0, 100)

/** Lo que una lectura de conexiones dice de la pieza (null = no se pudo saber, p. ej. sin permiso de Bluetooth). */
internal data class ConnectivityInfo(val wifiSsid: String?, val wifiEnabled: Boolean, val bluetoothEnabled: Boolean?, val bluetoothPaired: Int?)

// ── GPS ──────────────────────────────────────────────────────────────────────

/**
 * Última ubicación conocida y sus cambios, con los proveedores baratos ([LocationOnce.cheapProviders]): el GPS
 * solo con permiso preciso. Sin permiso no escucha nada (y la pieza lo dice); la escucha se suelta al salir.
 */
@Composable
private fun rememberGpsLocation(active: Boolean): Location? {
    val context = LocalContext.current
    var location by remember { mutableStateOf<Location?>(null) }
    DisposableEffect(active) {
        if (!active) return@DisposableEffect onDispose {}
        val manager = context.getSystemService(LocationManager::class.java)
        if (manager == null) return@DisposableEffect onDispose {}
        val providers = runCatching { manager.cheapProviders(context) }.getOrDefault(emptyList())
        @SuppressLint("MissingPermission") // [active] solo es true con permiso dado
        location = runCatching { manager.newestLastKnown(providers) }.getOrNull() ?: location
        val listener = LocationListenerCompat { location = it }
        val registered = providers.filter { provider ->
            @SuppressLint("MissingPermission") // ídem
            // Cada 2 s y solo si se movió 1 m: unas coordenadas no necesitan más, y el GPS agradece el respiro.
            runCatching { manager.requestLocationUpdates(provider, 2_000L, 1f, listener, Looper.getMainLooper()) }.isSuccess
        }
        onDispose {
            if (registered.isNotEmpty()) runCatching { manager.removeUpdates(listener) }
        }
    }
    return location
}

/** Coordenadas de ahora: latitud y longitud (decimales o DMS según [dms]) y lo preciso que viene el dato. */
@Composable
fun GpsTile(dms: Boolean) {
    val c = LocalColors.current
    val context = LocalContext.current
    val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val location = rememberGpsLocation(fine || coarse)
    CardOrBare(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.location, c.accent, 20.dp)
                Label(stringResource(R.string.tile_gps), Typography.label, c.textMuted)
            }
            if (!fine && !coarse) {
                Label(stringResource(R.string.gps_no_permission), Typography.body, c.textMuted, modifier = Modifier.padding(top = 6.dp))
            } else if (location == null) {
                Label(stringResource(R.string.gps_waiting), Typography.body, c.textMuted, modifier = Modifier.padding(top = 6.dp))
            } else {
                val lat = if (dms) formatCoordinateDms(location.latitude, 'N', 'S') else formatCoordinateDecimal(location.latitude, 'N', 'S')
                val lon = if (dms) formatCoordinateDms(location.longitude, 'E', 'O') else formatCoordinateDecimal(location.longitude, 'E', 'O')
                Label(lat, Typography.subtitle, c.text, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
                Label(lon, Typography.subtitle, c.text, maxLines = 1)
                val detail = buildList {
                    if (location.hasAccuracy()) add(stringResource(R.string.gps_accuracy, location.accuracy.roundToInt()))
                    if (location.hasAltitude()) add(stringResource(R.string.gps_altitude, location.altitude.roundToInt()))
                }.joinToString(" · ")
                if (detail.isNotEmpty()) Label(detail, Typography.small, c.textMuted, maxLines = 1)
            }
        }
    }
}

// ── Brújula ──────────────────────────────────────────────────────────────────

/**
 * El rumbo de la pantalla en grados (0 = norte), suavizado para que la aguja no tiemble: vector de rotación si el
 * sensor existe, acelerómetro + magnetómetro si no, remapeado según cómo esté puesta la pantalla (de pie o de
 * lado, como en los estéreos). Null = esta pantalla no tiene cómo saberlo.
 */
@Composable
private fun rememberAzimuth(): Float? {
    val context = LocalContext.current
    var azimuth by remember { mutableStateOf<Float?>(null) }
    DisposableEffect(Unit) {
        val sensors = context.getSystemService(SensorManager::class.java)
        if (sensors == null) return@DisposableEffect onDispose {}
        val displayRotation = runCatching {
            context.getSystemService(android.view.WindowManager::class.java)?.defaultDisplay?.rotation
        }.getOrNull() ?: Surface.ROTATION_0
        val rotationSensor = sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = if (rotationSensor == null) sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) else null
        val magSensor = if (rotationSensor == null) sensors.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) else null
        if (rotationSensor == null && (accelSensor == null || magSensor == null)) return@DisposableEffect onDispose {}
        val matrix = FloatArray(9)
        val remapped = FloatArray(9)
        val orientation = FloatArray(3)
        var accel = FloatArray(3)
        var mag = FloatArray(3)
        var haveAccel = false
        var haveMag = false
        var smoothed: Float? = null
        fun publish(rawDegrees: Float) {
            val current = smoothed
            val next = if (current == null) rawDegrees else current + shortestAngle(current, rawDegrees) * 0.25f
            smoothed = next
            azimuth = ((next % 360f) + 360f) % 360f
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val ready = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(matrix, event.values)
                        true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        accel = event.values.clone()
                        haveAccel = true
                        haveAccel && haveMag && SensorManager.getRotationMatrix(matrix, FloatArray(9), accel, mag)
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        mag = event.values.clone()
                        haveMag = true
                        haveAccel && haveMag && SensorManager.getRotationMatrix(matrix, FloatArray(9), accel, mag)
                    }
                    else -> false
                }
                if (!ready) return
                // La pantalla puede estar de lado (estéreo acostado): sin esto el norte salía corrido 90°.
                val (axisX, axisY) = when (displayRotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(matrix, axisX, axisY, remapped)
                SensorManager.getOrientation(remapped, orientation)
                publish((Math.toDegrees(orientation[0].toDouble()) + 360.0).toFloat() % 360f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        // Delay normal (no «game»): una pieza del inicio no necesita 50 lecturas/segundo ni gasta batería en vano.
        val registered = listOfNotNull(rotationSensor, accelSensor, magSensor).filter { sensor ->
            runCatching { sensors.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL) }.getOrDefault(false)
        }
        onDispose {
            if (registered.isNotEmpty()) sensors.unregisterListener(listener)
        }
    }
    return azimuth
}

/** La brújula: el anillo gira con el rumbo (el norte se busca solo), la aguja queda arriba y el número al centro. */
@Composable
fun CompassTile() {
    val c = LocalColors.current
    val heading = rememberAzimuth()
    CardOrBare(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
            if (heading == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.compass, c.textMuted, 36.dp)
                    Label(stringResource(R.string.compass_unavailable), Typography.small, c.textMuted)
                }
            } else {
                val dial = minOf(maxWidth, maxHeight)
                val points = stringArrayResource(R.array.compass_points)
                val measurer = rememberTextMeasurer()
                Canvas(Modifier.size(dial)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = minOf(cx, cy)
                    drawCircle(c.line, radius, Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
                    for (degrees in 0 until 360 step 15) {
                        val angle = Math.toRadians((degrees - heading).toDouble())
                        val long = degrees % 90 == 0
                        val inner = radius * if (long) 0.8f else 0.9f
                        val sinA = sin(angle).toFloat()
                        val cosA = cos(angle).toFloat()
                        drawLine(
                            if (long) c.text else c.textMuted,
                            Offset(cx + inner * sinA, cy - inner * cosA),
                            Offset(cx + radius * sinA, cy - radius * cosA),
                            strokeWidth = if (long) 2.dp.toPx() else 1.dp.toPx(),
                        )
                    }
                    // Los puntos cardinales viajan con el anillo: el que queda arriba es hacia donde vas.
                    val letterSize = (size.minDimension / this.density / 11f).coerceIn(9f, 13f)
                    val letterStyle = TextStyle(color = c.text, fontSize = letterSize.sp, fontWeight = FontWeight.SemiBold)
                    points.forEachIndexed { index, text ->
                        val angle = Math.toRadians((index * 45f - heading).toDouble())
                        val layout = measurer.measure(text, letterStyle)
                        val at = radius * 0.66f
                        drawText(
                            layout,
                            topLeft = Offset(cx + at * sin(angle).toFloat() - layout.size.width / 2f, cy - at * cos(angle).toFloat() - layout.size.height / 2f),
                        )
                    }
                    // La aguja: arriba, hacia el rumbo que marca el anillo.
                    val needle = Path().apply {
                        moveTo(cx, cy - radius * 0.52f)
                        lineTo(cx - radius * 0.13f, cy)
                        lineTo(cx + radius * 0.13f, cy)
                        close()
                    }
                    drawPath(needle, c.accent)
                    val tail = Path().apply {
                        moveTo(cx, cy + radius * 0.34f)
                        lineTo(cx - radius * 0.09f, cy)
                        lineTo(cx + radius * 0.09f, cy)
                        close()
                    }
                    drawPath(tail, c.textMuted)
                    drawCircle(c.text, radius * 0.07f, Offset(cx, cy))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Label("${heading.roundToInt()}°", Typography.subtitle, c.text)
                    if (points.size == 8) Label(points[cardinalIndex(heading)], Typography.small, c.textMuted)
                }
            }
        }
    }
}

// ── Batería de la pantalla ───────────────────────────────────────────────────

/** La batería de siempre: la lectura pegajosa de Android y cada cambio suyo, hasta salir de la pieza. */
@Composable
private fun rememberBattery(): BatteryInfo? {
    val context = LocalContext.current
    var info by remember { mutableStateOf<BatteryInfo?>(null) }
    DisposableEffect(Unit) {
        fun read(intent: Intent?): BatteryInfo? {
            if (intent == null) return null
            val percent = batteryPercent(
                intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
                intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1),
            )
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
            return BatteryInfo(
                percent = percent,
                charging = status == BatteryManager.BATTERY_STATUS_CHARGING,
                full = status == BatteryManager.BATTERY_STATUS_FULL,
                plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
                tempC = if (tempTenths == 0) null else tempTenths / 10f,
            )
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                read(intent)?.let { info = it }
            }
        }
        // Pegajosa: al registrarla llega la última lectura sola.
        val sticky = runCatching {
            ContextCompat.registerReceiver(context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_EXPORTED)
        }.getOrNull()
        read(sticky)?.let { info = it }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return info
}

/** Batería de la pantalla: porcentaje grande, su barra y cómo carga (con qué, si carga, y a qué temperatura). */
@Composable
fun DeviceTile() {
    val c = LocalColors.current
    val battery = rememberBattery()
    CardOrBare(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.battery, if (battery != null && battery.percent in 0..15 && !battery.charging && !battery.full) c.danger else c.accent, 20.dp)
                Label(stringResource(R.string.tile_device), Typography.label, c.textMuted)
            }
            if (battery == null || battery.percent < 0) {
                Label(stringResource(R.string.device_unavailable), Typography.body, c.textMuted, modifier = Modifier.padding(top = 6.dp))
            } else {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 2.dp)) {
                    Label("${battery.percent}%", Typography.title.copy(fontSize = 26.sp), c.text, maxLines = 1)
                    val source = when {
                        battery.full -> stringResource(R.string.device_full)
                        battery.charging && battery.plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> stringResource(R.string.device_charging_wireless)
                        battery.charging && battery.plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> stringResource(R.string.device_charging_usb)
                        battery.charging && battery.plugged != 0 -> stringResource(R.string.device_charging_ac)
                        battery.charging -> stringResource(R.string.device_charging)
                        battery.plugged != 0 -> stringResource(R.string.device_plugged)
                        else -> stringResource(R.string.device_discharging)
                    }
                    Label(source, Typography.small, c.textMuted, modifier = Modifier.padding(bottom = 4.dp))
                }
                Box(
                    Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)).background(c.surfaceHigh),
                ) {
                    val fraction = (battery.percent / 100f).coerceIn(0f, 1f)
                    if (fraction > 0f) {
                        Box(
                            Modifier.fillMaxSize(fraction).background(
                                if (battery.percent <= 15 && !battery.charging && !battery.full) c.danger else c.accent,
                            ),
                        )
                    }
                }
                battery.tempC?.let { temp ->
                    Label(String.format(Locale.getDefault(), "%.1f°C", temp), Typography.small, c.textMuted, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

// ── Conexiones ───────────────────────────────────────────────────────────────

/** Wi-Fi y Bluetooth de ahora, leídos donde no estorban (cada 5 s, fuera del hilo principal). */
@SuppressLint("MissingPermission") // sin permiso el SSID sale tapado y el Bluetooth lee null: runCatching degrada
private fun readConnectivity(context: Context): ConnectivityInfo {
    val app = context.applicationContext
    val manager = app.getSystemService(ConnectivityManager::class.java)
    val onWifi = runCatching {
        manager?.activeNetwork?.let { network -> manager.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true } == true
    }.getOrDefault(false)
    val wifi = app.getSystemService(WifiManager::class.java)
    val wifiEnabled = runCatching { wifi?.isWifiEnabled == true }.getOrDefault(false)
    // El nombre de la red sin permiso de ubicación sale tapado: se enseña «Wi-Fi» a secas.
    @Suppress("DEPRECATION") // connectionInfo es lo que hay sin la API nueva de callbacks
    val ssid = if (onWifi) {
        runCatching { wifi?.connectionInfo?.ssid?.trim('"')?.takeIf { it.isNotBlank() && it != "<unknown ssid>" } }.getOrNull()
    } else {
        null
    }
    val adapter = app.getSystemService(BluetoothManager::class.java)?.adapter
    // Sin Bluetooth en esta pantalla, los dos son null y la pieza lo dice; sin permiso (API 31+) también.
    val bluetoothEnabled = adapter?.let { runCatching { it.isEnabled }.getOrNull() }
    val paired = if (bluetoothEnabled == true) adapter?.let { runCatching { it.bondedDevices?.size }.getOrNull() } else null
    return ConnectivityInfo(ssid, wifiEnabled, bluetoothEnabled, paired)
}

@Composable
private fun rememberConnectivity(): ConnectivityInfo? {
    val context = LocalContext.current
    var info by remember { mutableStateOf<ConnectivityInfo?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            info = withContext(Dispatchers.IO) { readConnectivity(context) }
            delay(CONNECTIVITY_REFRESH_MS)
        }
    }
    return info
}

private const val CONNECTIVITY_REFRESH_MS = 5_000L

/** Conexiones de la pantalla: el Wi-Fi (su red o apagado) y el Bluetooth (encendido y cuántos hay vinculados). */
@Composable
fun ConnectivityTile(showWifi: Boolean, showBluetooth: Boolean) {
    val c = LocalColors.current
    val info = rememberConnectivity()
    CardOrBare(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.wifi, c.accent, 20.dp)
                Label(stringResource(R.string.tile_connectivity), Typography.label, c.textMuted)
            }
            if (info == null) {
                Label(stringResource(R.string.connectivity_waiting), Typography.body, c.textMuted, modifier = Modifier.padding(top = 6.dp))
            } else {
                if (showWifi) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                        Icon(Icons.wifi, if (info.wifiSsid != null) c.accent else c.textMuted, 22.dp)
                        Column {
                            Label("Wi-Fi", Typography.body, c.text, maxLines = 1)
                            Label(
                                info.wifiSsid ?: stringResource(if (info.wifiEnabled) R.string.connectivity_wifi_unconnected else R.string.connectivity_off),
                                Typography.small, c.textMuted, maxLines = 1,
                            )
                        }
                    }
                }
                if (showBluetooth) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                        Icon(Icons.bluetooth, if (info.bluetoothEnabled == true) c.accent else c.textMuted, 22.dp)
                        Column {
                            Label(stringResource(R.string.connectivity_bluetooth), Typography.body, c.text, maxLines = 1)
                            val detail = when (info.bluetoothEnabled) {
                                null -> stringResource(R.string.connectivity_unavailable)
                                false -> stringResource(R.string.connectivity_off)
                                true -> info.bluetoothPaired?.let { n ->
                                    stringResource(R.plurals.connectivity_bt_paired, n, n)
                                } ?: stringResource(R.string.connectivity_on)
                            }
                            Label(detail, Typography.small, c.textMuted, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

// ── Saludo ───────────────────────────────────────────────────────────────────

/** Un saludo grande: el texto propio de la pieza ([custom]) o el de la hora con tu nombre, si lo diste. */
@Composable
fun GreetingTile(custom: String?, driverName: String?) {
    val c = LocalColors.current
    val text = custom?.takeIf { it.isNotBlank() } ?: greeting(driverName) ?: stringResource(R.string.tile_greeting_default)
    CardOrBare(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.CenterStart) {
            val size = fitFont(text, maxWidth, maxHeight, 0.55f, min = 16f, max = 48f)
            Label(text, Typography.body.copy(fontSize = size.sp, fontWeight = FontWeight.SemiBold), c.text, maxLines = 2)
        }
    }
}

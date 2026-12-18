package com.deenora.app.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.deenora.app.AppContainer
import com.deenora.app.R
import com.deenora.app.data.AsrMadhab
import com.deenora.app.data.CalcMethod
import com.deenora.app.data.City
import com.deenora.app.data.HighLatRule
import com.deenora.app.data.Keys
import com.deenora.app.data.SavedLocation
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.currentLocale
import com.deenora.app.ui.highLatName
import com.deenora.app.ui.madhabName
import com.deenora.app.ui.methodName
import com.deenora.app.ui.theme.LocalIsUrdu
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.pow

// ------------------------------------------------------------------ Applying settings

/** Persists a location and adopts the local calculation convention of the nearest known city. */
fun AppContainer.applyLocation(loc: SavedLocation, suggestFrom: City?) {
    scope.launch {
        settings.setLocation(loc)
        if (suggestFrom != null) {
            settings.edit {
                it[Keys.METHOD] = suggestFrom.calcMethod().name
                it[Keys.MADHAB] = suggestFrom.asrMadhab().name
            }
        }
        scheduler.reschedule()
    }
}

fun AppContainer.applyCalc(method: CalcMethod? = null, madhab: AsrMadhab? = null, highLat: HighLatRule? = null) {
    scope.launch {
        settings.edit {
            if (method != null) it[Keys.METHOD] = method.name
            if (madhab != null) it[Keys.MADHAB] = madhab.name
            if (highLat != null) it[Keys.HIGH_LAT] = highLat.name
        }
        scheduler.reschedule()
    }
}

fun nearestCity(cities: List<City>, lat: Double, lng: Double): City? = cities.minByOrNull {
    val dLat = it.lat - lat
    val dLng = (it.lng - lng) * cos(Math.toRadians(lat))
    dLat.pow(2) + dLng.pow(2)
}

// ------------------------------------------------------------------ GPS

class GpsLocator(val request: () -> Unit, val loading: Boolean, val failed: Boolean)

/** Asks for approximate location only when the user taps "Use my location" (contextual permission). */
@Composable
fun rememberGpsLocator(onResolved: (SavedLocation, City?) -> Unit): GpsLocator {
    val container = LocalContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val fallback = stringResource(R.string.my_location)

    fun resolve() {
        loading = true
        failed = false
        scope.launch {
            val loc = container.location.resolveSavedLocation(currentLocale(context), fallback)
            loading = false
            if (loc == null) {
                failed = true
            } else {
                val near = nearestCity(container.cities.all(), loc.lat, loc.lng)
                onResolved(loc, near)
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) resolve() else failed = true
    }
    return GpsLocator(
        request = {
            if (container.location.hasPermission()) resolve()
            else launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        },
        loading = loading,
        failed = failed,
    )
}

// ------------------------------------------------------------------ City picker

@Composable
fun CityPickerDialog(onDismiss: () -> Unit, onPick: (City) -> Unit) {
    val container = LocalContainer.current
    val urdu = LocalIsUrdu.current
    val cities by produceState(initialValue = emptyList<City>()) { value = container.cities.all() }
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(cities, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) cities
        else cities.filter { it.name.lowercase().contains(q) || it.country.lowercase().contains(q) || it.ur.contains(q) }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.86f),
        ) {
            Column {
                Row(Modifier.padding(start = 22.dp, end = 8.dp, top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.choose_city), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, stringResource(R.string.cd_close)) }
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    placeholder = { Text(stringResource(R.string.search_city)) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                )
                LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                    items(filtered, key = { it.name + it.country }) { city ->
                        SettingRow(
                            title = city.displayName(urdu),
                            subtitle = city.country,
                            icon = Icons.Rounded.LocationOn,
                            onClick = { onPick(city) },
                            trailing = {},
                        )
                    }
                }
            }
        }
    }
}

/** Two big choices: GPS or manual city. Used in onboarding, Prayer Times and Profile. */
@Composable
fun LocationChooser(prefs: UserPrefs, modifier: Modifier = Modifier, onDone: (() -> Unit)? = null) {
    val container = LocalContainer.current
    val urdu = LocalIsUrdu.current
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val gps = rememberGpsLocator { loc, near ->
        container.applyLocation(loc, near)
        onDone?.invoke()
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DCard(onClick = gps.request, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Medallion(Glyph.COMPASS, size = 46.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.use_my_location), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(if (gps.failed) R.string.location_failed else R.string.use_my_location_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (gps.failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (gps.loading) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                else Icon(Icons.Rounded.MyLocation, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        DCard(onClick = { showPicker = true }, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Medallion(Glyph.MOSQUE, size = 46.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.choose_city), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.choose_city_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        val loc = prefs.location
        if (loc != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
                Icon(Icons.Rounded.LocationOn, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.current_location_is, loc.name),
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
    if (showPicker) {
        CityPickerDialog(onDismiss = { showPicker = false }, onPick = { city ->
            showPicker = false
            container.applyLocation(city.toSaved(urdu), city)
            onDone?.invoke()
        })
    }
}

// ------------------------------------------------------------------ Prayer calculation settings

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerCalcSettings(prefs: UserPrefs, modifier: Modifier = Modifier, showHighLat: Boolean = true) {
    val container = LocalContainer.current
    Column(modifier) {
        Text(stringResource(R.string.asr_method), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AsrMadhab.entries.forEach { m ->
                Pill(madhabName(m), selected = prefs.madhab == m, onClick = { container.applyCalc(madhab = m) })
            }
        }
        Text(
            stringResource(R.string.asr_explain), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
        )
        Text(stringResource(R.string.calc_method), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 4.dp))
        DCard(contentPadding = PaddingValues(vertical = 4.dp), modifier = Modifier.fillMaxWidth()) {
            CalcMethod.entries.forEachIndexed { i, m ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = prefs.method == m, onClick = { container.applyCalc(method = m) })
                    Text(
                        methodName(m), style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                    )
                }
                if (i < CalcMethod.entries.size - 1) HorizontalDivider(color = com.deenora.app.ui.theme.Deenora.extras.cardStroke, modifier = Modifier.padding(start = 56.dp))
            }
        }
        if (showHighLat) {
            Spacer(Modifier.height(18.dp))
            Text(stringResource(R.string.high_latitude), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HighLatRule.entries.forEach { h ->
                    Pill(highLatName(h), selected = prefs.highLat == h, onClick = { container.applyCalc(highLat = h) })
                }
            }
            Text(
                stringResource(R.string.high_latitude_explain), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.prayer_disclaimer), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

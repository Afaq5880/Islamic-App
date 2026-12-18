package com.deenora.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone

/** Approximate location only — enough for prayer times and Qibla, and kinder to privacy. */
class LocationHelper(private val context: Context) {

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun currentLocation(): Location? {
        if (!hasPermission()) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        return runCatching {
            withTimeoutOrNull(15_000) {
                val cts = CancellationTokenSource()
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token).await()
            } ?: client.lastLocation.await()
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    suspend fun placeName(lat: Double, lng: Double, locale: Locale): String? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        runCatching {
            val list = Geocoder(context, locale).getFromLocation(lat, lng, 1)
            val a = list?.firstOrNull() ?: return@runCatching null
            listOfNotNull(a.locality ?: a.subAdminArea, a.countryName).joinToString(", ").ifBlank { null }
        }.getOrNull()
    }

    suspend fun resolveSavedLocation(locale: Locale, fallbackName: String): SavedLocation? {
        val loc = currentLocation() ?: return null
        val name = placeName(loc.latitude, loc.longitude, locale) ?: fallbackName
        return SavedLocation(name, loc.latitude, loc.longitude, TimeZone.getDefault().id, fromGps = true)
    }
}

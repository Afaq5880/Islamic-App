package com.deenora.app

import android.app.Application
import android.content.Context
import com.deenora.app.data.CityRepository
import com.deenora.app.data.DuaRepository
import com.deenora.app.data.LearnRepository
import com.deenora.app.data.LocationHelper
import com.deenora.app.data.PrayerEngine
import com.deenora.app.data.QuranRepository
import com.deenora.app.data.SettingsRepository
import com.deenora.app.notify.Notifications
import com.deenora.app.notify.PrayerAlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DeenoraApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notifications.createChannels(this)
        container.scope.launch {
            container.quran.preload()
            container.scheduler.reschedule()
        }
    }
}

/** Simple manual dependency container — no DI framework needed for an app this size. */
class AppContainer(context: Context) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val settings = SettingsRepository(context)
    val quran = QuranRepository(context)
    val duas = DuaRepository(context, quran)
    val learn = LearnRepository(context)
    val cities = CityRepository(context)
    val prayer = PrayerEngine()
    val location = LocationHelper(context)
    val scheduler = PrayerAlarmScheduler(context, settings, prayer)
}

fun Context.container(): AppContainer = (applicationContext as DeenoraApp).container

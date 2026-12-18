package com.deenora.app.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.deenora.app.AppContainer
import com.deenora.app.R
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.components.Glyph
import com.deenora.app.ui.components.Octagram
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.isShortScreen
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.duas.DuaCategoryScreen
import com.deenora.app.ui.duas.DuasScreen
import com.deenora.app.ui.home.HomeScreen
import com.deenora.app.ui.learn.LearnScreen
import com.deenora.app.ui.learn.LessonScreen
import com.deenora.app.ui.onboarding.OnboardingScreen
import com.deenora.app.ui.profile.AboutScreen
import com.deenora.app.ui.profile.ProfileScreen
import com.deenora.app.ui.profile.SavedScreen
import com.deenora.app.ui.quran.QuranScreen
import com.deenora.app.ui.quran.ReaderScreen
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.tools.CalendarScreen
import com.deenora.app.ui.tools.PrayerTimesScreen
import com.deenora.app.ui.tools.QiblaScreen
import com.deenora.app.ui.tools.RamadanScreen
import com.deenora.app.ui.tools.TasbeehScreen
import com.deenora.app.ui.tools.ToolsScreen

object Routes {
    const val HOME = "home"
    const val QURAN = "quran"
    const val TOOLS = "tools"
    const val LEARN = "learn"
    const val PROFILE = "profile"
    const val READER = "reader/{surah}?ayah={ayah}"
    const val PRAYER = "prayer"
    const val QIBLA = "qibla"
    const val TASBEEH = "tasbeeh"
    const val DUAS = "duas"
    const val DUA_CATEGORY = "duas/{cat}"
    const val CALENDAR = "calendar"
    const val RAMADAN = "ramadan"
    const val LESSON = "lesson/{id}"
    const val ABOUT = "about"
    const val SAVED = "saved"

    fun reader(surah: Int, ayah: Int = 1) = "reader/$surah?ayah=$ayah"
    fun duaCategory(id: String) = "duas/$id"
    fun lesson(id: String) = "lesson/$id"
}

private enum class TopDest(val route: String, val label: Int, val glyph: Glyph?, val icon: ImageVector?) {
    HOME(Routes.HOME, R.string.nav_home, Glyph.HOME, null),
    QURAN(Routes.QURAN, R.string.nav_quran, Glyph.QURAN, null),
    TOOLS(Routes.TOOLS, R.string.nav_tools, Glyph.MOSQUE, null),
    LEARN(Routes.LEARN, R.string.nav_learn, Glyph.BOOK, null),
    PROFILE(Routes.PROFILE, R.string.nav_profile, null, Icons.Rounded.PersonOutline),
}

/** Which tab a (possibly nested) route belongs to — keeps the rail highlight correct. */
private fun sectionOf(route: String?): TopDest? = when {
    route == null -> null
    route == Routes.HOME -> TopDest.HOME
    route == Routes.QURAN || route.startsWith("reader") -> TopDest.QURAN
    route == Routes.TOOLS || route in setOf(Routes.PRAYER, Routes.QIBLA, Routes.TASBEEH, Routes.CALENDAR, Routes.RAMADAN) ||
        route.startsWith("duas") -> TopDest.TOOLS
    route == Routes.LEARN || route.startsWith("lesson") -> TopDest.LEARN
    route == Routes.PROFILE || route == Routes.ABOUT || route == Routes.SAVED -> TopDest.PROFILE
    else -> null
}

@Composable
fun DeenoraRoot(container: AppContainer, prefs: UserPrefs) {
    CompositionLocalProvider(LocalContainer provides container) {
        if (!prefs.onboarded) {
            OnboardingScreen(prefs)
        } else {
            MainShell(prefs)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MainShell(prefs: UserPrefs) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val section = sectionOf(route)
    val useRail = widthClass() != WidthClass.COMPACT || isShortScreen()
    val isTopLevel = TopDest.entries.any { it.route == route }

    val onTab: (TopDest) -> Unit = { dest ->
        nav.navigate(dest.route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (useRail) {
        Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            DeenoraRail(section, onTab)
            VerticalDivider(color = Deenora.extras.cardStroke)
            Box(Modifier.weight(1f)) { DeenoraNavHost(nav, prefs) }
        }
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = { if (isTopLevel) DeenoraBottomBar(section, onTab) },
        ) { pad ->
            Box(Modifier.padding(pad).consumeWindowInsets(pad)) { DeenoraNavHost(nav, prefs) }
        }
    }
}

@Composable
private fun TabIcon(dest: TopDest) {
    if (dest.glyph != null) {
        Icon(dest.glyph.icon, contentDescription = null, modifier = Modifier.size(24.dp))
    } else if (dest.icon != null) {
        Icon(dest.icon, contentDescription = null, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun DeenoraBottomBar(selected: TopDest?, onTab: (TopDest) -> Unit) {
    NavigationBar(
        containerColor = if (Deenora.extras.isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
    ) {
        TopDest.entries.forEach { dest ->
            NavigationBarItem(
                selected = selected == dest,
                onClick = { onTab(dest) },
                icon = { TabIcon(dest) },
                label = { Text(stringResource(dest.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = Deenora.extras.goldSoft,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun DeenoraRail(selected: TopDest?, onTab: (TopDest) -> Unit) {
    NavigationRail(
        containerColor = if (Deenora.extras.isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
        header = {
            Spacer(Modifier.height(8.dp))
            Octagram(Modifier.size(30.dp), Deenora.extras.gold, filled = false, strokeWidth = 2.dp)
            Spacer(Modifier.height(12.dp))
        },
    ) {
        TopDest.entries.forEach { dest ->
            NavigationRailItem(
                selected = selected == dest,
                onClick = { onTab(dest) },
                icon = { TabIcon(dest) },
                label = { Text(stringResource(dest.label), maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = Deenora.extras.goldSoft,
                ),
            )
        }
    }
}

@Composable
private fun DeenoraNavHost(nav: NavHostController, prefs: UserPrefs) {
    val back: () -> Unit = { nav.popBackStack() }
    NavHost(
        navController = nav,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 24 } },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(240)) },
        popExitTransition = { fadeOut(tween(160)) },
    ) {
        composable(Routes.HOME) { HomeScreen(prefs, onNavigate = { nav.navigate(it) }) }
        composable(Routes.QURAN) { QuranScreen(prefs, onOpenReader = { s, a -> nav.navigate(Routes.reader(s, a)) }) }
        composable(Routes.TOOLS) { ToolsScreen(prefs, onNavigate = { nav.navigate(it) }) }
        composable(Routes.LEARN) { LearnScreen(prefs, onOpen = { nav.navigate(Routes.lesson(it)) }) }
        composable(Routes.PROFILE) { ProfileScreen(prefs, onNavigate = { nav.navigate(it) }) }
        composable(
            Routes.READER,
            arguments = listOf(
                navArgument("surah") { type = NavType.IntType },
                navArgument("ayah") { type = NavType.IntType; defaultValue = 1 },
            ),
        ) { e ->
            val s = e.arguments?.getInt("surah") ?: 1
            val a = e.arguments?.getInt("ayah") ?: 1
            ReaderScreen(prefs, surah = s, startAyah = a, onBack = back, onNavigateSurah = { ns ->
                nav.navigate(Routes.reader(ns, 1)) { popUpTo(Routes.READER) { inclusive = true } }
            })
        }
        composable(Routes.PRAYER) { PrayerTimesScreen(prefs, onBack = back) }
        composable(Routes.QIBLA) { QiblaScreen(prefs, onBack = back) }
        composable(Routes.TASBEEH) { TasbeehScreen(prefs, onBack = back) }
        composable(Routes.DUAS) { DuasScreen(onBack = back, onOpen = { nav.navigate(Routes.duaCategory(it)) }) }
        composable(Routes.DUA_CATEGORY, arguments = listOf(navArgument("cat") { type = NavType.StringType })) { e ->
            DuaCategoryScreen(prefs, categoryId = e.arguments?.getString("cat") ?: "daily", onBack = back)
        }
        composable(Routes.CALENDAR) { CalendarScreen(prefs, onBack = back) }
        composable(Routes.RAMADAN) { RamadanScreen(prefs, onBack = back, onNavigate = { nav.navigate(it) }) }
        composable(Routes.LESSON, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
            LessonScreen(prefs, lessonId = e.arguments?.getString("id") ?: "", onBack = back)
        }
        composable(Routes.ABOUT) { AboutScreen(onBack = back) }
        composable(Routes.SAVED) { SavedScreen(prefs, onBack = back, onNavigate = { nav.navigate(it) }) }
    }
}

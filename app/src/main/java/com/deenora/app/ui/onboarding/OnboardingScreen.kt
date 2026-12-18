package com.deenora.app.ui.onboarding

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.deenora.app.R
import com.deenora.app.data.Keys
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.ArchOutline
import com.deenora.app.ui.components.LocationChooser
import com.deenora.app.ui.components.Octagram
import com.deenora.app.ui.components.OrnamentDivider
import com.deenora.app.ui.components.PrayerCalcSettings
import com.deenora.app.ui.components.WidthClass
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.widthClass
import com.deenora.app.ui.theme.ArabicText
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import com.deenora.app.ui.theme.Palette
import kotlinx.coroutines.launch

private const val STEPS = 4

@Composable
fun OnboardingScreen(prefs: UserPrefs) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val wide = widthClass() == WidthClass.EXPANDED

    if (wide) {
        Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            BrandPanel(Modifier.weight(1f).fillMaxHeight())
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                StepContent(step, prefs, onStep = { step = it }, showBrand = false)
            }
        }
    } else if (step == 0) {
        WelcomeHero(onStart = { step = 1 })
    } else {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
            StepContent(step, prefs, onStep = { step = it }, showBrand = true)
        }
    }
}

@Composable
private fun BrandPanel(modifier: Modifier) {
    val bismillah by rememberBismillah()
    Box(
        modifier
            .background(Deenora.extras.heroBrush)
            .islamicPattern(Palette.Gold400, cell = 64.dp, alpha = 0.16f),
        contentAlignment = Alignment.Center,
    ) {
        ArchOutline(Modifier.fillMaxWidth(0.62f).fillMaxHeight(0.78f), Palette.Gold300.copy(alpha = 0.6f))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Octagram(Modifier.size(84.dp), Palette.Gold400, strokeWidth = 3.dp)
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displayMedium, color = Palette.Ivory)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.tagline), style = MaterialTheme.typography.titleMedium,
                color = Palette.Emerald200, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            Text(bismillah, style = ArabicText.quran(28f, 1.8f), color = Palette.Gold300, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun rememberBismillah(): State<String> {
    val container = LocalContainer.current
    // Loaded from the verified Quran text rather than typed by hand.
    return produceState(initialValue = "") { value = container.quran.bismillah() }
}

@Composable
private fun WelcomeHero(onStart: () -> Unit) {
    val bismillah by rememberBismillah()
    Box(
        Modifier
            .fillMaxSize()
            .background(Deenora.extras.heroBrush)
            .islamicPattern(Palette.Gold400, cell = 58.dp, alpha = 0.15f),
    ) {
        ArchOutline(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.78f)
                .fillMaxHeight(0.7f),
            Palette.Gold300.copy(alpha = 0.55f),
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Text(bismillah, style = ArabicText.quran(26f, 1.8f), color = Palette.Gold300, textAlign = TextAlign.Center)
            Spacer(Modifier.height(36.dp))
            Octagram(Modifier.size(76.dp), Palette.Gold400, strokeWidth = 3.dp)
            Spacer(Modifier.height(22.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.displayMedium, color = Palette.Ivory)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.tagline), style = MaterialTheme.typography.titleMedium,
                color = Palette.Emerald200, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1.2f))
            Text(
                stringResource(R.string.welcome_body), style = MaterialTheme.typography.bodyMedium,
                color = Palette.Ivory.copy(alpha = 0.8f), textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 420.dp),
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Gold400, contentColor = Palette.Emerald950),
                modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).height(56.dp),
                shape = RoundedCornerShape(50),
            ) { Text(stringResource(R.string.get_started), style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StepContent(step: Int, prefs: UserPrefs, onStep: (Int) -> Unit, showBrand: Boolean) {
    val container = LocalContainer.current
    val visibleStep = if (step == 0) 1 else step
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .widthIn(max = 560.dp)
            .padding(horizontal = 24.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showBrand) {
                Octagram(Modifier.size(26.dp), Deenora.extras.gold, strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.weight(1f))
            StepDots(visibleStep)
        }
        Spacer(Modifier.height(24.dp))
        AnimatedContent(
            targetState = visibleStep,
            transitionSpec = { (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 8 }) togetherWith fadeOut(tween(160)) },
            label = "onboarding",
            modifier = Modifier.weight(1f),
        ) { s ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                when (s) {
                    1 -> LanguageStep()
                    2 -> LocationStep(prefs)
                    else -> CalcStep(prefs)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (visibleStep > 1) {
                TextButton(onClick = { onStep(visibleStep - 1) }) { Text(stringResource(R.string.back)) }
            }
            Spacer(Modifier.weight(1f))
            if (visibleStep == 2 && prefs.location == null) {
                TextButton(onClick = { onStep(3) }) { Text(stringResource(R.string.skip_for_now)) }
                Spacer(Modifier.width(8.dp))
            }
            Button(
                onClick = {
                    if (visibleStep < STEPS - 1) onStep(visibleStep + 1)
                    else container.scope.launch {
                        container.settings.set(Keys.ONBOARDED, true)
                        container.scheduler.reschedule()
                    }
                },
                enabled = visibleStep != 2 || prefs.location != null,
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(52.dp),
            ) {
                Text(
                    stringResource(if (visibleStep < STEPS - 1) R.string.next else R.string.finish),
                    style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun StepDots(step: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (i in 1 until STEPS) {
            Box(
                Modifier
                    .size(width = if (i == step) 22.dp else 8.dp, height = 8.dp)
                    .clip(CircleShape)
                    .background(if (i <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
            )
        }
    }
}

@Composable
private fun StepHeader(title: String, body: String) {
    Text(title, style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(8.dp))
    Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(20.dp))
    OrnamentDivider(Modifier.fillMaxWidth())
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun LanguageStep() {
    val urdu = LocalIsUrdu.current
    StepHeader(stringResource(R.string.choose_language), stringResource(R.string.choose_language_body))
    LanguageOption(title = "English", subtitle = "Interface in English", selected = !urdu) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
    }
    Spacer(Modifier.height(12.dp))
    LanguageOption(title = "اردو", subtitle = "اردو میں انٹرفیس", selected = urdu) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ur"))
    }
    Spacer(Modifier.height(16.dp))
    Text(stringResource(R.string.arabic_always), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun LanguageOption(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Deenora.extras.cardStroke),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
            else Box(Modifier.size(24.dp).clip(CircleShape).background(Color.Transparent))
        }
    }
}

@Composable
private fun LocationStep(prefs: UserPrefs) {
    StepHeader(stringResource(R.string.set_location), stringResource(R.string.set_location_body))
    LocationChooser(prefs, Modifier.fillMaxWidth())
    Spacer(Modifier.height(16.dp))
    Text(stringResource(R.string.location_privacy), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun CalcStep(prefs: UserPrefs) {
    StepHeader(stringResource(R.string.calc_title), stringResource(R.string.calc_body))
    PrayerCalcSettings(prefs, showHighLat = false)
    Spacer(Modifier.height(24.dp))
}

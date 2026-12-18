package com.deenora.app.ui.learn

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deenora.app.R
import com.deenora.app.data.Keys
import com.deenora.app.data.Lesson
import com.deenora.app.data.UserPrefs
import com.deenora.app.ui.LocalContainer
import com.deenora.app.ui.components.Centered
import com.deenora.app.ui.components.DCard
import com.deenora.app.ui.components.DeenoraTopBar
import com.deenora.app.ui.components.Glyph
import com.deenora.app.ui.components.Medallion
import com.deenora.app.ui.components.OrnamentDivider
import com.deenora.app.ui.components.SectionTitle
import com.deenora.app.ui.components.Tag
import com.deenora.app.ui.components.islamicPattern
import com.deenora.app.ui.components.pagePadding
import com.deenora.app.ui.theme.Deenora
import com.deenora.app.ui.theme.LocalIsUrdu
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(prefs: UserPrefs, onOpen: (String) -> Unit) {
    val container = LocalContainer.current
    val urdu = LocalIsUrdu.current
    val lessons by produceState<List<Lesson>>(emptyList()) { value = container.learn.lessons() }
    val done = lessons.count { it.id in prefs.completedLessons }
    val pad = pagePadding()

    Column(Modifier.fillMaxSize()) {
        DeenoraTopBar(title = stringResource(R.string.nav_learn), subtitle = stringResource(R.string.learn_subtitle))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            contentPadding = PaddingValues(start = pad, end = pad, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { ProgressHero(done, lessons.size) }
            items(lessons, key = { it.id }) { l ->
                val complete = l.id in prefs.completedLessons
                DCard(onClick = { onOpen(l.id) }, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Medallion(Glyph.fromName(l.glyph), size = 50.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (urdu) l.titleUr else l.titleEn, style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (urdu) l.subUr else l.subEn, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (complete) Icon(Icons.Rounded.CheckCircle, stringResource(R.string.completed), tint = Deenora.extras.success)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.minutes_n, l.minutes), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.quiz_n, l.quiz.size), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    stringResource(R.string.scholar_note), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp).navigationBarsPadding(),
                )
            }
        }
    }
}

@Composable
private fun ProgressHero(done: Int, total: Int) {
    val extras = Deenora.extras
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(extras.heroBrush)
            .islamicPattern(extras.pattern, cell = 46.dp, alpha = 0.12f),
    ) {
        Row(Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.your_progress), style = MaterialTheme.typography.labelMedium, color = extras.pattern)
                Text(stringResource(R.string.lessons_done, done, total), style = MaterialTheme.typography.headlineSmall, color = extras.heroContent)
                Text(stringResource(R.string.learn_hero_body), style = MaterialTheme.typography.bodySmall, color = extras.heroMuted)
            }
            val fraction = if (total == 0) 0f else done.toFloat() / total
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = 7.dp.toPx()
                    drawArc(extras.heroContent.copy(alpha = 0.15f), 0f, 360f, false, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), style = Stroke(w))
                    drawArc(extras.pattern, -90f, 360f * fraction, false, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), style = Stroke(w, cap = StrokeCap.Round))
                }
                Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.titleSmall, color = extras.heroContent)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(prefs: UserPrefs, lessonId: String, onBack: () -> Unit) {
    val container = LocalContainer.current
    val urdu = LocalIsUrdu.current
    val scope = rememberCoroutineScope()
    val lesson by produceState<Lesson?>(null, lessonId) { value = container.learn.lesson(lessonId) }
    val pad = pagePadding()

    Column(Modifier.fillMaxSize()) {
        val l = lesson
        DeenoraTopBar(title = l?.let { if (urdu) it.titleUr else it.titleEn } ?: "", onBack = onBack)
        if (l == null) return@Column
        Centered(maxWidth = 760.dp) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = pad)) {
                Text(if (urdu) l.subUr else l.subEn, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                OrnamentDivider(Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                l.sections.forEach { s ->
                    SectionTitle(if (urdu) s.hUr else s.hEn)
                    Text(if (urdu) s.bUr else s.bEn, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.references), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    l.refs.forEach { Tag(it) }
                }
                Spacer(Modifier.height(24.dp))
                Quiz(l, urdu, alreadyDone = l.id in prefs.completedLessons, onPassed = {
                    scope.launch {
                        container.settings.edit {
                            val cur = it[Keys.LESSONS] ?: emptySet()
                            it[Keys.LESSONS] = cur + l.id
                        }
                    }
                })
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.scholar_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }
}

@Composable
private fun Quiz(lesson: Lesson, urdu: Boolean, alreadyDone: Boolean, onPassed: () -> Unit) {
    var index by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var score by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var picked by rememberSaveable(lesson.id) { mutableIntStateOf(-1) }
    var finished by rememberSaveable(lesson.id) { mutableStateOf(false) }
    val total = lesson.quiz.size

    DCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Medallion(Glyph.STAR, size = 40.dp)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.quick_quiz), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (alreadyDone) Tag(stringResource(R.string.completed), color = Deenora.extras.success)
        }
        Spacer(Modifier.height(14.dp))
        AnimatedContent(
            targetState = if (finished) -1 else index,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
            label = "quiz",
        ) { i ->
            if (i == -1) {
                val passed = score * 3 >= total * 2
                Column {
                    Text(stringResource(R.string.quiz_score, score, total), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        stringResource(if (passed) R.string.quiz_passed else R.string.quiz_try_again),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { index = 0; score = 0; picked = -1; finished = false }, shape = RoundedCornerShape(50)) {
                        Text(stringResource(R.string.retake))
                    }
                }
            } else {
                val q = lesson.quiz[i]
                val options = if (urdu) q.oUr else q.oEn
                Column {
                    Text(stringResource(R.string.question_n_of, i + 1, total), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(4.dp))
                    Text(if (urdu) q.qUr else q.qEn, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    options.forEachIndexed { oi, opt ->
                        val isCorrect = oi == q.a
                        val revealed = picked >= 0
                        val bg by animateColorAsState(
                            when {
                                revealed && isCorrect -> Deenora.extras.success.copy(alpha = 0.18f)
                                revealed && oi == picked -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                else -> MaterialTheme.colorScheme.surfaceContainer
                            },
                            label = "opt",
                        )
                        Surface(
                            onClick = {
                                if (picked < 0) {
                                    picked = oi
                                    if (isCorrect) score += 1
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            color = bg,
                            border = BorderStroke(1.dp, if (revealed && isCorrect) Deenora.extras.success else Deenora.extras.cardStroke),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                if (revealed && isCorrect) Icon(Icons.Rounded.CheckCircle, null, tint = Deenora.extras.success)
                            }
                        }
                    }
                    if (picked >= 0) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (i + 1 < total) {
                                    index = i + 1; picked = -1
                                } else {
                                    finished = true
                                    if (score * 3 >= total * 2) onPassed()
                                }
                            },
                            shape = RoundedCornerShape(50),
                        ) { Text(stringResource(if (i + 1 < total) R.string.next else R.string.finish)) }
                    }
                }
            }
        }
    }
}

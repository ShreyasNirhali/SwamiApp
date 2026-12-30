package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import com.example.data.Texts
import com.example.ui.Screen
import com.example.ui.components.HeroText
import com.example.ui.components.TemplePage
import com.example.ui.components.deepmala
import com.example.ui.components.lamp
import com.example.utils.Days
import com.example.utils.Parayan
import com.example.utils.ParayanManager

/** All chapters in 1, 3 or 7 days. Every chapter read lights a lamp of the deepmala. */
@Composable
fun ParayanPlanScreen(navController: NavController) {
    val context = LocalContext.current
    val manager = remember { ParayanManager.getInstance(context) }
    val parayan by manager.parayan.collectAsState()
    val completed by manager.completed.collectAsState()
    val today = rememberToday()
    val read = parayan?.read.orEmpty()
    var stopping by rememberSaveable { mutableStateOf(false) }

    val flicker by rememberInfiniteTransition(label = "lamps").animateFloat(
        0.94f, 1.06f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "flicker"
    )

    TemplePage(
        title = "पारायण दीपमाळ",
        onBack = { navController.navigateUp() },
        hero = {
            Canvas(
                Modifier.fillMaxWidth().height(300.dp).padding(horizontal = 24.dp)
                    .semantics { contentDescription = "दीपमाळेवर २१ पैकी ${read.size.toMarathiNumber()} दिवे लागले आहेत" }
            ) { deepmala(read, flicker) }
            Spacer(Modifier.height(12.dp))
            val current = parayan
            when {
                current == null -> {
                    HeroText("२१ अध्याय, २१ दिवे", large = true)
                    HeroText("एक अध्याय वाचला की एक दिवा लागतो")
                }
                current.finished -> {
                    HeroText("पारायण पूर्ण झाले!", large = true)
                    HeroText("सर्व २१ दिवे लागले. श्री स्वामी समर्थ!")
                }
                else -> {
                    val due = current.dueOn(today).size
                    HeroText("दिवस ${current.dayNumber(today).toMarathiNumber()} / ${current.days.toMarathiNumber()}", large = true)
                    HeroText(if (due == 0) "आजचे वाचन पूर्ण झाले" else "आज ${due.toMarathiNumber()} अध्याय बाकी")
                }
            }
        }
    ) {
        val side = Modifier.padding(horizontal = 16.dp)
        val current = parayan
        if (current == null || current.finished) {
            if (current != null) item {
                OutlinedButton(
                    onClick = { navController.navigate(Screen.ParayanPaddhati.route) },
                    modifier = side.fillMaxWidth().heightIn(min = 56.dp)
                ) { Text("पारायणानंतर काय करावे?", textAlign = TextAlign.Center) }
            }
            item { SectionTitle(if (current == null) "किती दिवसांत पारायण करायचे?" else "नवे पारायण सुरू करा", side) }
            items(ParayanManager.LENGTHS.size) { i ->
                val days = ParayanManager.LENGTHS[i]
                LengthCard(days, side) { manager.start(days) }
            }
            if (completed > 0) item {
                Text(
                    "आतापर्यंत पूर्ण पारायणे: ${completed.toMarathiNumber()}",
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    modifier = side.fillMaxWidth()
                )
            }
        } else {
            val next = current.dueOn(today).firstOrNull() ?: (0 until Texts.CHAPTER_COUNT).first { it !in current.read }
            item {
                Button(
                    onClick = { navController.navigate("charitra_reading/$next") },
                    modifier = side.fillMaxWidth().heightIn(min = 56.dp)
                ) { Text("${Texts.chapterTitle(next)} वाचा", style = MaterialTheme.typography.titleMedium) }
            }
            for (day in 1..current.days) {
                item { DayTitle(current, day, today, side) }
                items(current.perDay) { i ->
                    val chapter = current.chaptersOf(day).first + i
                    ChapterRow(
                        chapter, chapter in current.read, side,
                        onRead = { manager.setRead(chapter, it) },
                        onOpen = { navController.navigate("charitra_reading/$chapter") }
                    )
                }
            }
            item {
                TextButton(onClick = { stopping = true }, modifier = side.fillMaxWidth()) { Text("हे पारायण थांबवा") }
            }
        }
    }

    if (stopping) AlertDialog(
        onDismissRequest = { stopping = false },
        title = { Text("पारायण थांबवायचे?") },
        text = { Text("लावलेले दिवे पुसले जातील. नंतर नवे पारायण सुरू करता येईल.") },
        confirmButton = {
            TextButton(onClick = {
                manager.stop()
                stopping = false
            }) { Text("थांबवा") }
        },
        dismissButton = { TextButton(onClick = { stopping = false }) { Text("रद्द करा") } }
    )
}

/** Today's day number, read again when the page comes back to the front. */
@Composable
fun rememberToday(): Long {
    var today by remember { mutableLongStateOf(Days.of()) }
    LifecycleResumeEffect(Unit) {
        today = Days.of()
        onPauseOrDispose { }
    }
    return today
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) = Text(
    text,
    style = MaterialTheme.typography.titleMedium,
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.primary,
    modifier = modifier.padding(top = 8.dp).semantics { heading() }
)

@Composable
private fun LengthCard(days: Int, modifier: Modifier, onClick: () -> Unit) {
    val perDay = Texts.CHAPTER_COUNT / days
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (days == 1) "एका दिवसात" else "${days.toMarathiNumber()} दिवसांत",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (days == 1) "आज सर्व २१ अध्याय" else "रोज ${perDay.toMarathiNumber()} अध्याय",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("सुरू करा", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun DayTitle(parayan: Parayan, day: Int, today: Long, modifier: Modifier) {
    val done = parayan.chaptersOf(day).all { it in parayan.read }
    val now = parayan.dayNumber(today)
    val note = when {
        done -> "पूर्ण"
        day == now -> "आज"
        day < now -> "राहिले आहे"
        else -> Days.dayAndMonth(parayan.start + day - 1)
    }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        SectionTitle("दिवस ${day.toMarathiNumber()}", Modifier.weight(1f))
        Text(note, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun ChapterRow(chapter: Int, read: Boolean, modifier: Modifier, onRead: (Boolean) -> Unit, onOpen: () -> Unit) {
    val title = Texts.chapterTitle(chapter)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
            // Tapping the lamp marks a chapter that was read from the printed book.
            Canvas(
                Modifier
                    .width(64.dp)
                    .heightIn(min = 64.dp)
                    .fillMaxHeight()
                    .toggleable(read, role = Role.Checkbox, onValueChange = onRead)
                    .semantics { contentDescription = "$title वाचला" }
            ) { lamp(Offset(size.width / 2, size.height * 0.68f), 26.dp.toPx(), read) }
            Column(
                Modifier.weight(1f).fillMaxHeight().clickable(onClick = onOpen).padding(vertical = 10.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(
                    Texts.chapter(LocalContext.current, chapter)?.description.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 12.dp)
            )
        }
    }
}

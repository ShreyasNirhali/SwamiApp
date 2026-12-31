package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.data.DailyThought
import com.example.data.DailyThoughts
import com.example.data.Udbatti
import com.example.ui.theme.PothiEdge
import com.example.ui.theme.PothiFont
import com.example.ui.theme.PothiInk
import com.example.ui.theme.PothiPaper
import com.example.ui.theme.PothiRed
import com.example.utils.ReadAloud
import kotlinx.coroutines.delay

private val UdbattiSaver = listSaver<Udbatti, Long>(
    save = { listOf(it.shift, it.stoppedAt ?: -1) }, restore = { (shift, stopped) -> Udbatti(shift, stopped.takeIf { it >= 0 }) }
)

/**
 * A suvichar on a loose page of a handwritten pothi, with its red margins. After five minutes the page is
 * turned, but not while a finger rests on it, or while the suvichar is read aloud or paused. The slider
 * shows how far the voice has come, and moves it. The page that shows this leaf also needs [WhileListening].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThoughtLeaf(readAloud: ReadAloud, onOpen: (DailyThought) -> Unit, onShare: (DailyThought) -> Unit) {
    val context = LocalContext.current
    var udbatti by rememberSaveable(stateSaver = UdbattiSaver) { mutableStateOf(Udbatti()) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                now = System.currentTimeMillis()
                delay(1000)
            }
        }
    }
    fun change(next: (Long) -> Udbatti) {
        now = System.currentTimeMillis()
        udbatti = next(now)
    }
    val slot = udbatti.slot(now)
    val thought = remember(slot) { DailyThoughts.at(context, slot) }

    val passages = listOf(thought.lines.joinToString(" । "))
    val listening by readAloud.state.collectAsState()
    val playing = listening.isPlaying
    val held = listening.current != null
    LaunchedEffect(held) { change(if (held) udbatti::stop else udbatti::light) }
    // Turning the page while listening reads the new one.
    LaunchedEffect(thought) {
        if (held && !readAloud.has(passages)) if (playing) readAloud.start(passages) else readAloud.close()
    }
    var progress by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    LaunchedEffect(listening, thought) {
        while (true) {
            if (!dragging) progress = if (readAloud.has(passages)) readAloud.progress() else 0f
            if (!playing) break
            delay(100)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(Brush.horizontalGradient(listOf(PothiEdge, PothiPaper, PothiPaper, PothiEdge)))
            .drawBehind {
                listOf(14.dp, 18.dp).forEach {
                    val x = it.toPx()
                    drawLine(PothiRed, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    drawLine(PothiRed, Offset(size.width - x, 0f), Offset(size.width - x, size.height), 1.dp.toPx())
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    if (udbatti.stoppedAt == null) {
                        change(udbatti::stop)
                        tryAwaitRelease()
                        change(udbatti::light)
                    }
                })
            }
            .padding(horizontal = 24.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("॥ सुविचार ॥", color = PothiRed, fontFamily = PothiFont, fontSize = 18.sp, lineHeight = 26.sp)
        Spacer(Modifier.height(4.dp))
        Crossfade(thought, animationSpec = tween(600), label = "suvichar") { shown ->
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    shown.lines.joinToString("\n"),
                    color = PothiInk,
                    fontFamily = PothiFont,
                    fontSize = 21.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center
                )
                Text(shown.source, color = PothiInk.copy(alpha = 0.8f), fontSize = 14.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            LeafButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "मागील सुविचार") { change { udbatti.turn(it, -1) } }
            LeafButton(
                if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                if (playing) "थांबवा" else "सुविचार ऐका"
            ) {
                when {
                    playing -> readAloud.pause()
                    readAloud.has(passages) -> readAloud.resume()
                    else -> readAloud.start(passages)
                }
            }
            Slider(
                value = progress,
                onValueChange = {
                    dragging = true
                    progress = it
                },
                onValueChangeFinished = {
                    dragging = false
                    // Moving the slider before listening also starts it.
                    if (!readAloud.has(passages)) readAloud.start(passages)
                    readAloud.seek(progress)
                    progress = readAloud.progress()
                },
                colors = SliderDefaults.colors(
                    thumbColor = PothiRed,
                    activeTrackColor = PothiRed,
                    inactiveTrackColor = PothiRed.copy(alpha = 0.25f)
                ),
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp).semantics { contentDescription = "सुविचार कुठपर्यंत ऐकला" }
            )
            LeafButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, "पुढील सुविचार") { change { udbatti.turn(it, 1) } }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
            val colors = ButtonDefaults.textButtonColors(contentColor = PothiRed)
            TextButton(onClick = { onOpen(thought) }, colors = colors) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(20.dp))
                Text("  पोथीत वाचा", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { onShare(thought) }, colors = colors) {
                Icon(Icons.Default.Share, null, Modifier.size(20.dp))
                Text("  पाठवा", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LeafButton(icon: ImageVector, label: String, onClick: () -> Unit) = IconButton(onClick = onClick) {
    Icon(icon, contentDescription = label, tint = PothiRed, modifier = Modifier.size(28.dp))
}

package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Festivals
import com.example.reminders.ReminderStore
import com.example.ui.screens.shortName
import com.example.reminders.Reminders
import com.example.ui.Screen
import com.example.ui.theme.LampGold
import com.example.ui.theme.SanctumDark
import com.example.ui.theme.SanctumLight
import com.example.ui.theme.SoftGold
import com.example.utils.Days
import com.example.utils.JapaDay
import com.example.utils.JapaHistory
import com.example.utils.JapaManager
import com.example.utils.ParayanManager
import com.example.utils.clockTime
import com.example.utils.toMarathiDigits

private class Niche(
    val screen: Screen, val label: String, val value: String, val spoken: String, val draw: DrawScope.() -> Unit
)

/** Four niches in a temple wall. Each shows how today's devotion stands and opens its page. */
@Composable
fun SevaNiches(today: Long, onOpen: (Screen) -> Unit) {
    val context = LocalContext.current
    val parayan by remember { ParayanManager.getInstance(context) }.parayan.collectAsState()
    val history by remember { JapaHistory.getInstance(context) }.days.collectAsState()
    val goal = remember { JapaManager.getInstance(context) }.settings.collectAsState().value.targetMalas
    val reminders by remember { ReminderStore.getInstance(context) }.settings.collectAsState()
    val festival = remember(today) { Festivals.from(context, today).firstOrNull() }

    val read = parayan?.read.orEmpty()
    val malas = (history[today] ?: JapaDay()).malas
    val times = listOfNotNull(
        reminders.morningTime.takeIf { reminders.morning }, reminders.eveningTime.takeIf { reminders.evening }
    )
    val nextBell = times.minByOrNull { Reminders.next(it, System.currentTimeMillis()) }
    val daysLeft = festival?.let { (it.day - today).toInt() }

    val niches = listOf(
        Niche(
            Screen.ParayanPlan, "पारायण",
            if (parayan == null) "सुरू करा" else "${read.size} / २१",
            if (parayan == null) "पारायण सुरू करा" else "पारायण, २१ पैकी ${read.size} अध्याय वाचले"
        ) { deepmala(read) },
        Niche(Screen.JapaHistory, "जप", "$malas / $goal माळ", "जप नोंद, आज $goal पैकी $malas माळा") {
            toranString(size.height * 0.16f, size.height * 0.1f, 3, SoftGold)
            marigold(Offset(size.width / 2, size.height * 0.56f), size.height * 0.4f, malas.toFloat() / goal)
        },
        Niche(
            Screen.Festivals, "पंचांग",
            when (daysLeft) {
                null -> "दिनदर्शिका"
                0 -> festival.shortName() ?: "आज"
                1 -> "उद्या"
                else -> "$daysLeft दिवस"
            },
            "उत्सव आणि पंचांग" + when {
                festival == null -> ""
                daysLeft == 0 -> ", आज ${festival.name}"
                else -> ", ${festival.name}, $daysLeft दिवस बाकी"
            }
        ) { moon(center, size.height * 0.34f, festival?.moon ?: 15) },
        Niche(
            Screen.Reminders, "आठवण", nextBell?.let { clockTime(it) } ?: "वेळ ठरवा",
            if (nextBell == null) "रोजची आठवण, वेळ ठरवा" else "रोजची आठवण, ${clockTime(nextBell)}"
        ) { bell(Offset(size.width / 2, 0f), size.height, on = nextBell != null) }
    )

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Two rows where four niches side by side would be too narrow for their words.
        val perRow = if (maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f) < 330.dp) 2 else 4
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            niches.chunked(perRow).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
                    row.forEach { NicheTile(it, Modifier.weight(1f).fillMaxHeight()) { onOpen(it.screen) } }
                }
            }
        }
    }
}

@Composable
private fun NicheTile(niche: Niche, modifier: Modifier, onClick: () -> Unit) {
    val spoken = niche.spoken.toMarathiDigits()
    Column(
        modifier = modifier
            .clip(NicheShape)
            .background(Brush.verticalGradient(listOf(SanctumLight, SanctumDark)))
            .border(2.dp, MaterialTheme.colorScheme.secondary, NicheShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = spoken }
            .padding(top = 22.dp, bottom = 10.dp, start = 4.dp, end = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 6.dp)) { niche.draw(this) }
        Spacer(Modifier.height(6.dp))
        Text(niche.label, color = LampGold, fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            niche.value.toMarathiDigits(), color = LampGold, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center
        )
    }
}

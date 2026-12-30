package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.Screen
import com.example.ui.components.HeroText
import com.example.ui.components.TemplePage
import com.example.ui.components.marigold
import com.example.ui.components.toranString
import com.example.ui.components.toranY
import com.example.ui.theme.LampGold
import com.example.ui.theme.SoftGold
import com.example.utils.Days
import com.example.utils.JapaDay
import com.example.utils.JapaHistory
import com.example.utils.JapaManager

internal val WEEKDAYS = listOf("रवि", "सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि")

/** A month of japa as a toran: one flower for each day, which opens as the malas reach the goal. */
@Composable
fun JapaHistoryScreen(navController: NavController) {
    val context = LocalContext.current
    val japa = remember { JapaManager.getInstance(context) }
    val history = remember { JapaHistory.getInstance(context) }
    val days by history.days.collectAsState()
    val goal = japa.settings.collectAsState().value.targetMalas
    val today = rememberToday()

    var month by rememberSaveable { mutableLongStateOf(Days.firstOfMonth(today)) }
    var chosen by rememberSaveable { mutableLongStateOf(today) }
    val firstMonth = Days.firstOfMonth(days.keys.minOrNull() ?: today)

    fun showMonth(day: Long) {
        month = Days.firstOfMonth(day)
        chosen = if (month == Days.firstOfMonth(today)) today else month
    }

    TemplePage(
        title = "जप तोरण",
        onBack = { navController.navigateUp() },
        hero = {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                MonthButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "मागील महिना", month > firstMonth) {
                    showMonth(month - 1)
                }
                Text(
                    Days.monthAndYear(month), color = Color.White, fontSize = 20.sp, lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                )
                MonthButton(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight, "पुढील महिना", month < Days.firstOfMonth(today)
                ) { showMonth(month + Days.daysInMonth(month)) }
            }
            Toran(month, today, chosen, days) { chosen = it }
            Spacer(Modifier.height(8.dp))
            val day = days[chosen] ?: JapaDay()
            HeroText(if (chosen == today) "आज" else Days.dayAndMonth(chosen))
            HeroText("${day.malas.toMarathiNumber()} माळा, ${day.beads.toMarathiNumber()} जप", large = true)
        }
    ) {
        val side = Modifier.padding(horizontal = 16.dp)
        item {
            Row(side.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val shown = (month until month + Days.daysInMonth(month)).sumOf { days[it]?.malas ?: 0 }
                Total("सलग दिवस", remember(days, today) { history.streak() }, Modifier.weight(1f))
                Total("या महिन्यात माळा", shown, Modifier.weight(1f))
                Total("एकूण माळा", days.values.sumOf { it.malas }, Modifier.weight(1f))
            }
        }
        item { NumberChoice("रोजचा संकल्प (माळा)", goal, TARGET_MALAS, side.fillMaxWidth(), japa::setTargetMalas) }
        item {
            Button(
                onClick = { navController.navigate(Screen.Japamala.route) { launchSingleTop = true } },
                modifier = side.fillMaxWidth().heightIn(min = 56.dp)
            ) { Text("जप सुरू करा", style = MaterialTheme.typography.titleMedium) }
        }
        item {
            Text(
                "प्रत्येक दिवसाचे एक फूल. जप सुरू केला की कळी उमलते आणि संकल्प पूर्ण झाला की फूल पूर्ण फुलते. " +
                    "सर्व मंत्रांच्या माळा यात एकत्र मोजल्या जातात.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = side
            )
        }
    }
}

/** How far the flower of a day has opened. A bead opens the bud a little, before the first mala is done. */
fun bloom(day: JapaDay?): Float = when {
    day == null || day.beads == 0 -> 0f
    else -> (day.malas.toFloat() / day.goal).coerceIn(0.1f, 1f)
}

@Composable
private fun Toran(month: Long, today: Long, chosen: Long, days: Map<Long, JapaDay>, onChoose: (Long) -> Unit) {
    val offset = Days.weekday(month)
    val length = Days.daysInMonth(month)
    Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        Row {
            WEEKDAYS.forEach {
                Text(
                    it, color = LampGold, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center,
                    maxLines = 1, modifier = Modifier.weight(1f).clearAndSetSemantics { }
                )
            }
        }
        for (week in 0 until (offset + length + 6) / 7) {
            Row(Modifier.fillMaxWidth().drawBehind { toranString(6.dp.toPx(), 7.dp.toPx(), 7, SoftGold) }) {
                repeat(7) { column ->
                    val day = month + week * 7 + column - offset
                    if (day < month || day >= month + length) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        DayFlower(day, column, day == today, day == chosen, day > today, days[day], Modifier.weight(1f)) {
                            onChoose(day)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayFlower(
    day: Long, column: Int, isToday: Boolean, isChosen: Boolean, isFuture: Boolean, japa: JapaDay?,
    modifier: Modifier, onChoose: () -> Unit
) {
    val spoken = Days.dayAndMonth(day) + ", ${(japa?.malas ?: 0).toMarathiNumber()} माळा"
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !isFuture, onClick = onChoose)
            .clearAndSetSemantics {
                contentDescription = spoken
                selected = isChosen
                if (!isFuture) onClick { onChoose(); true }
            }
            .padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.fillMaxWidth().height(50.dp)) {
            val sag = toranY((column + 0.5f) / 7, 6.dp.toPx(), 7.dp.toPx())
            val middle = Offset(size.width / 2, sag + 15.dp.toPx())
            val radius = 15.dp.toPx()
            if (isToday) drawCircle(LampGold, radius + 3.dp.toPx(), middle, style = Stroke(1.5.dp.toPx()))
            if (!isFuture) marigold(middle, radius, bloom(japa))
        }
        Text(
            Days.dayOfMonth(day).toMarathiNumber(),
            color = if (isFuture) LampGold.copy(alpha = 0.55f) else Color.White,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 26.dp).then(
                if (isChosen) Modifier.clip(CircleShape).drawBehind { drawRect(Color.White.copy(alpha = 0.22f)) } else Modifier
            )
        )
    }
}

@Composable
internal fun MonthButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(icon, contentDescription = label, tint = LampGold.copy(alpha = if (enabled) 1f else 0.3f), modifier = Modifier.size(32.dp))
    }
}

@Composable
private fun Total(label: String, value: Int, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = modifier.fillMaxHeight()) {
        Column(
            Modifier.padding(vertical = 10.dp, horizontal = 4.dp).semantics(mergeDescendants = true) { },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value.toMarathiNumber(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

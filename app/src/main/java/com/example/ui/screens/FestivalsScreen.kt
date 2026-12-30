package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.Dinvishesh
import com.example.data.Festival
import com.example.data.FestivalKind
import com.example.data.Festivals
import com.example.data.Panchang
import com.example.ui.Screen
import com.example.ui.components.TemplePage
import com.example.ui.components.moon
import com.example.ui.theme.LampFlame
import com.example.ui.theme.LampGold
import com.example.ui.theme.NightSky
import com.example.ui.theme.PothiFont
import com.example.ui.theme.SanctumDark
import com.example.ui.theme.SanctumLight
import com.example.utils.Days
import com.example.utils.SettingsManager
import com.example.utils.marathiTime

private enum class Filter(val words: String, val kinds: Set<FestivalKind>) {
    ALL("सर्व", FestivalKind.entries.toSet()),
    FESTIVALS("सण आणि उत्सव", setOf(FestivalKind.SWAMI, FestivalKind.SAN)),
    EKADASHI("एकादशी", setOf(FestivalKind.EKADASHI)),
    SANKASHTI("संकष्टी", setOf(FestivalKind.SANKASHTI)),
    MOONS("पौर्णिमा, अमावास्या", setOf(FestivalKind.MOON))
}

/** The one word for a day in the month and in the niche of the home screen; null when only the name will do. */
internal fun Festival.shortName(): String? = when (kind) {
    FestivalKind.SWAMI -> "उत्सव"
    FestivalKind.SAN -> "सण"
    FestivalKind.EKADASHI -> "एकादशी"
    FestivalKind.SANKASHTI -> "संकष्टी"
    FestivalKind.MOON -> if (moon == 15) "पौर्णिमा" else "अमावास्या"
}

/** A month in which every day shows its moon, the chosen day in full, and the festivals to come. */
@Composable
fun FestivalsScreen(navController: NavController) {
    val context = LocalContext.current
    val today = rememberToday()
    val panchang = remember { Panchang.get(context) }
    val byDay = remember { Festivals.all(context).groupBy { it.day } }
    val settings = remember { SettingsManager.getInstance(context) }
    val town by settings.town.collectAsState()

    val firstShown = today.coerceIn(panchang.range)
    var month by rememberSaveable { mutableLongStateOf(Days.firstOfMonth(firstShown)) }
    var chosen by rememberSaveable { mutableLongStateOf(firstShown) }
    var filter by rememberSaveable { mutableStateOf(Filter.ALL) }
    val coming = remember(today, month, filter) {
        Festivals.from(context, maxOf(today, month)).filter { it.kind in filter.kinds }
    }

    fun showMonth(day: Long) {
        month = Days.firstOfMonth(day)
        chosen = if (month == Days.firstOfMonth(today)) today else month
    }

    TemplePage(
        title = "उत्सव आणि पंचांग",
        onBack = { navController.navigateUp() },
        sky = listOf(NightSky, SanctumDark),
        hero = {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                MonthButton(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft, "मागील महिना", month - 1 in panchang.range
                ) { showMonth(month - 1) }
                Text(
                    Days.monthAndYear(month), color = Color.White, fontSize = 20.sp, lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                )
                val next = month + Days.daysInMonth(month)
                MonthButton(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight, "पुढील महिना", next in panchang.range
                ) { showMonth(next) }
            }
            MoonMonth(month, today, chosen, panchang, byDay) { chosen = it }
        }
    ) {
        val side = Modifier.padding(horizontal = 16.dp)
        item { DayCard(chosen, today, panchang, byDay[chosen].orEmpty(), town, settings::setTown, side) }
        item {
            OutlinedButton(
                onClick = { navController.navigate(Screen.Reminders.route) { launchSingleTop = true } },
                modifier = side.fillMaxWidth().heightIn(min = 56.dp)
            ) { Text("आठवण हवी?") }
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Filter.entries) {
                    FilterChip(
                        selected = it == filter, onClick = { filter = it }, modifier = Modifier.heightIn(min = 48.dp),
                        label = { Text(it.words, style = MaterialTheme.typography.bodySmall) }
                    )
                }
            }
        }
        if (coming.isEmpty()) item {
            Text(
                "पुढील तारखा ॲपच्या नव्या आवृत्तीत येतील.", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground, modifier = side
            )
        }
        coming.groupBy { Days.firstOfMonth(it.day) }.forEach { (month, festivals) ->
            item { SectionTitle(Days.monthAndYear(month), side) }
            items(festivals.size) { FestivalRow(festivals[it], panchang, town, side) }
        }
        item {
            Text(
                "तिथी पुण्याच्या सूर्योदयाची आहे. एकादशीच्या तारखा स्मार्त पंचांगानुसार आहेत. भागवत एकादशी कधी कधी दुसऱ्या " +
                    "दिवशी असते. गावानुसार तिथीत आणि सणात फरक पडू शकतो, म्हणून उपवास किंवा उत्सवापूर्वी स्थानिक पंचांग पाहावे.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = side.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun MoonMonth(
    month: Long, today: Long, chosen: Long, panchang: Panchang, byDay: Map<Long, List<Festival>>, onChoose: (Long) -> Unit
) {
    val offset = Days.weekday(month)
    val length = Days.daysInMonth(month)
    Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp)) {
        Row {
            WEEKDAYS.forEach {
                Text(
                    it, color = LampGold, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center,
                    maxLines = 1, modifier = Modifier.weight(1f).clearAndSetSemantics { }
                )
            }
        }
        for (week in 0 until (offset + length + 6) / 7) {
            Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                repeat(7) { column ->
                    val day = month + week * 7 + column - offset
                    if (day < month || day >= month + length) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        DayMoon(day, day == today, day == chosen, panchang, byDay[day].orEmpty(), Modifier.weight(1f)) {
                            onChoose(day)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayMoon(
    day: Long, isToday: Boolean, isChosen: Boolean, panchang: Panchang, events: List<Festival>, modifier: Modifier,
    onChoose: () -> Unit
) {
    val spoken = (listOfNotNull(if (isToday) "आज" else null, Days.dayAndMonth(day), panchang.tithi(day)) + events.map { it.name })
        .distinct().joinToString(", ")
    val shape = RoundedCornerShape(12.dp)
    // With large letters the word would be cut, so a flame marks the day and its card says the rest.
    val wordsFit = LocalDensity.current.fontScale <= 1.15f
    Column(
        modifier = modifier
            .clip(shape)
            .then(if (isChosen) Modifier.border(2.dp, LampGold, shape) else Modifier)
            .clickable(onClick = onChoose)
            .clearAndSetSemantics {
                contentDescription = spoken
                selected = isChosen
                onClick { onChoose(); true }
            }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(Modifier.size(26.dp)) { panchang.moon(day)?.let { moon(center, 11.dp.toPx(), it) } }
        Text(
            Days.dayOfMonth(day).toMarathiNumber(),
            color = if (isToday) LampFlame else Color.White, fontSize = 15.sp, lineHeight = 20.sp,
            fontWeight = if (isToday || isChosen) FontWeight.Bold else FontWeight.Normal
        )
        Box(Modifier.heightIn(min = 14.dp), contentAlignment = Alignment.Center) {
            val event = events.firstOrNull()
            if (event != null && wordsFit) {
                Text(event.shortName().orEmpty(), color = LampGold, fontSize = 10.5.sp, lineHeight = 14.sp, maxLines = 1, softWrap = false)
            } else if (event != null) {
                Canvas(Modifier.size(6.dp)) { drawCircle(LampFlame) }
            }
        }
    }
}

/** Everything about the chosen day. */
@Composable
private fun DayCard(
    day: Long, today: Long, panchang: Panchang, events: List<Festival>, town: String, onTown: (String) -> Unit, modifier: Modifier
) {
    val context = LocalContext.current
    val tithi = panchang.tithi(day)
    val names = events.map { it.name }
    Surface(
        shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.semantics(mergeDescendants = true) { }) {
                Text(
                    (if (day == today) "आज, " else "") + Days.dayAndMonth(day),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                names.ifEmpty { listOfNotNull(tithi) }.forEach {
                    Text(it, fontFamily = PothiFont, fontSize = 25.sp, lineHeight = 34.sp, color = MaterialTheme.colorScheme.primary)
                }
                if (tithi != null && names.isNotEmpty() && tithi !in names) {
                    Text("सूर्योदयाची तिथी: $tithi", style = MaterialTheme.typography.bodySmall)
                }
            }
            events.forEach { event ->
                event.span()?.let { TimeCard(event.moon, if (event.moon == 15) "पौर्णिमा" else "अमावास्या", it) }
                event.moonriseIn(panchang, town)?.let {
                    TimeCard(event.moon, "चंद्रोदय, $town", marathiTime(it), large = true)
                    Choice("गाव किंवा शहर", town, panchang.towns, Modifier.fillMaxWidth(), { name -> name }, onTown)
                }
            }
            Dinvishesh.of(context, day)?.let {
                Column(Modifier.semantics(mergeDescendants = true) { }) {
                    Text(
                        "दिनविशेष", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/** A time beside its moon, on the night sky in both themes. */
@Composable
private fun TimeCard(tithi: Int, label: String, time: String, large: Boolean = false) {
    Surface(shape = RoundedCornerShape(14.dp), color = NightSky, border = BorderStroke(1.dp, SanctumLight)) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp).semantics(mergeDescendants = true) { },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(Modifier.size(44.dp)) { moon(center, 17.dp.toPx(), tithi) }
            Column(Modifier.padding(start = 12.dp)) {
                Text(label, color = LampGold, fontSize = 16.sp, lineHeight = 22.sp)
                Text(
                    time, color = Color.White, fontSize = if (large) 22.sp else 17.sp, lineHeight = if (large) 30.sp else 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FestivalRow(festival: Festival, panchang: Panchang, town: String, modifier: Modifier) {
    val swami = festival.kind == FestivalKind.SWAMI
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (swami) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
        border = if (swami) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { }
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(12.dp), color = NightSky, modifier = Modifier.size(52.dp)) {
                Canvas(Modifier.fillMaxSize()) { moon(center, 15.dp.toPx(), festival.moon) }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                val quiet = MaterialTheme.colorScheme.onSurfaceVariant
                Text(festival.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                val span = festival.span()
                if (span == null) Text(Days.dayAndMonth(festival.day), style = MaterialTheme.typography.bodySmall)
                val detail = span ?: festival.moonriseIn(panchang, town)?.let { "चंद्रोदय ($town): ${marathiTime(it)}" } ?: festival.tithi
                Text(detail, style = MaterialTheme.typography.bodySmall, color = quiet)
            }
        }
    }
}

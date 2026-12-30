package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.data.Festival
import com.example.data.Festivals
import com.example.ui.Screen
import com.example.ui.components.HeroText
import com.example.ui.components.TemplePage
import com.example.ui.components.moon
import com.example.ui.theme.NightSky
import com.example.ui.theme.SanctumDark
import com.example.utils.Days

/** The festivals and ekadashis to come, each with the moon of its tithi. */
@Composable
fun FestivalsScreen(navController: NavController) {
    val context = LocalContext.current
    val today = rememberToday()
    val coming = remember(today) { Festivals.from(context, today) }
    val next = coming.firstOrNull()

    TemplePage(
        title = "उत्सव आणि एकादशी",
        onBack = { navController.navigateUp() },
        sky = listOf(NightSky, SanctumDark),
        hero = {
            Canvas(Modifier.fillMaxWidth().height(200.dp)) { moon(center, 72.dp.toPx(), next?.moon ?: 15) }
            if (next == null) {
                HeroText("पुढील तारखा ॲपच्या नव्या आवृत्तीत येतील")
            } else {
                HeroText(daysLeft(next.day - today))
                HeroText(next.name, large = true)
                HeroText(Days.dayAndMonth(next.day))
                HeroText(next.tithi)
            }
        }
    ) {
        val side = Modifier.padding(horizontal = 16.dp)
        item {
            OutlinedButton(
                onClick = { navController.navigate(Screen.Reminders.route) { launchSingleTop = true } },
                modifier = side.fillMaxWidth().heightIn(min = 56.dp)
            ) { Text("आदल्या दिवशी आठवण हवी?") }
        }
        coming.groupBy { Days.firstOfMonth(it.day) }.forEach { (month, festivals) ->
            item { SectionTitle(Days.monthAndYear(month), side) }
            items(festivals.size) { FestivalRow(festivals[it], side) }
        }
        item {
            Text(
                "एकादशीच्या तारखा स्मार्त पंचांगानुसार आहेत. भागवत एकादशी कधी कधी दुसऱ्या दिवशी असते. " +
                    "गावानुसार तिथीत फरक पडू शकतो, म्हणून उपवास किंवा उत्सवापूर्वी स्थानिक पंचांग पाहावे.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = side.padding(top = 8.dp)
            )
        }
    }
}

private fun daysLeft(days: Long): String = when (days) {
    0L -> "आज"
    1L -> "उद्या"
    else -> "${days.toInt().toMarathiNumber()} दिवसांनी"
}

@Composable
private fun FestivalRow(festival: Festival, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (festival.isEkadashi) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        border = if (festival.isEkadashi) null else BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { }
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(12.dp), color = NightSky, modifier = Modifier.size(52.dp)) {
                Canvas(Modifier.fillMaxSize()) { moon(center, 15.dp.toPx(), festival.moon) }
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(festival.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(Days.dayAndMonth(festival.day), style = MaterialTheme.typography.bodySmall)
                Text(festival.tithi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

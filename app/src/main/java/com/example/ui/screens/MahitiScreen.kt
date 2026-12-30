package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.data.Texts
import com.example.data.Topic
import com.example.ui.components.FontSettingsBottomSheet
import com.example.ui.components.ListenBar
import com.example.ui.components.TemplePage
import com.example.ui.components.lamp
import com.example.ui.components.spokenPassage
import com.example.ui.theme.LampGold
import com.example.ui.theme.NightSky
import com.example.ui.theme.PothiFont
import com.example.ui.theme.SanctumDark
import com.example.ui.theme.SanctumLight
import com.example.utils.ReadAloud
import com.example.utils.SettingsManager

/** The road of Swami in lamps, and under it what is known and told about Swami. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwaminVishayiMahitiScreen(navController: NavController) {
    val context = LocalContext.current
    val settings = remember { SettingsManager.getInstance(context) }
    val fontSize by settings.fontSize.collectAsState()
    val isBold by settings.isBold.collectAsState()
    var showFontSettings by remember { mutableStateOf(false) }

    val topics = remember { Texts.mahiti(context) }
    val readAloud = viewModel<ReadAloud>()
    val spoken = readAloud.state.collectAsState().value.current
    // Each title is followed by the paragraphs of its topic.
    val passages = remember { topics.flatMap { listOf(it.title) + it.paragraphs } }

    TemplePage(
        title = "स्वामींविषयी माहिती",
        onBack = { navController.navigateUp() },
        sky = listOf(NightSky, SanctumDark, SanctumLight),
        action = {
            IconButton(onClick = { showFontSettings = true }) {
                Icon(Icons.Default.FormatSize, contentDescription = "अक्षर मांडणी", tint = LampGold)
            }
        },
        bottomBar = { ListenBar(readAloud, passages) },
        hero = { Road() }
    ) {
        // In one item, so that a topic that is still below the screen opens when its turn comes to be read.
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                var first = 0
                topics.forEachIndexed { i, topic ->
                    val here = first..first + topic.paragraphs.size
                    first = here.last + 1
                    TopicCard(i + 1, topic, fontSize, isBold, spoken?.takeIf { it in here }?.let { it - here.first })
                }
            }
        }
    }

    FontSettingsBottomSheet(
        showSheet = showFontSettings,
        onDismiss = { showFontSettings = false },
        fontSize = fontSize,
        onFontSizeChange = { settings.setFontSize(it) },
        isBold = isBold,
        onIsBoldChange = { settings.setIsBold(it) }
    )
}

/** The places of the road and how high each lies in the drawing, from 0 to 1. */
private val STOPS = listOf("कर्दळीवन" to 0.75f, "मंगळवेढे" to 0.6f, "सोलापूर" to 0.25f, "अक्कलकोट" to 0f)

@Composable
private fun Road() {
    val rise = 54.dp
    val lampBox = 44.dp
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clearAndSetSemantics { contentDescription = "स्वामींचा प्रवास: " + STOPS.joinToString(", ") { it.first } }
            .drawBehind {
                val step = size.width / STOPS.size
                val stops = STOPS.mapIndexed { i, (_, height) ->
                    Offset(step * (i + 0.5f), rise.toPx() * height + lampBox.toPx())
                }
                val road = Path().apply {
                    moveTo(stops[0].x, stops[0].y)
                    stops.zipWithNext { a, b ->
                        val middle = (a.x + b.x) / 2
                        cubicTo(middle, a.y, middle, b.y, b.x, b.y)
                    }
                }
                drawPath(
                    road, LampGold.copy(alpha = 0.8f),
                    style = Stroke(
                        2.dp.toPx(), cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 7.dp.toPx()))
                    )
                )
                stops.forEach { lamp(it, 22.dp.toPx(), lit = true) }
            }
    ) {
        STOPS.forEach { (name, height) ->
            Text(
                name, color = Color.White, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).padding(top = rise * height + lampBox + 6.dp)
            )
        }
    }
}

@Composable
private fun TopicCard(
    number: Int, topic: Topic, fontSize: Float, isBold: Boolean,
    /** The passage being read aloud: 0 for the title, then the paragraphs. */
    spokenIndex: Int?
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val isSpoken = spokenIndex != null
    LaunchedEffect(isSpoken) { if (isSpoken) expanded = true }

    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(46.dp).background(SanctumLight, CircleShape).border(1.5.dp, LampGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text(number.toMarathiNumber(), color = LampGold, fontFamily = PothiFont, fontSize = 22.sp) }
                Column(Modifier.weight(1f).padding(horizontal = 14.dp).spokenPassage(spokenIndex == 0)) {
                    Text(
                        topic.title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold,
                        fontSize = (fontSize + 2).sp, lineHeight = ((fontSize + 2) * 1.45f).sp
                    )
                    Text(topic.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "बंद करा" else "उघडा", tint = MaterialTheme.colorScheme.primary
                )
            }
            if (expanded) Column(
                Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                topic.paragraphs.forEachIndexed { i, paragraph ->
                    Text(
                        paragraph, fontSize = fontSize.sp, lineHeight = (fontSize * 1.6f).sp,
                        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth().spokenPassage(spokenIndex == i + 1)
                    )
                }
            }
        }
    }
}

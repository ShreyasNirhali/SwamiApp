package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MobileOff
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import com.example.data.Mantra
import com.example.data.Texts
import com.example.ui.Screen
import com.example.ui.components.CustomMantraDialog
import com.example.ui.components.MantraPicker
import com.example.ui.components.ReadingDialog
import com.example.ui.theme.headerBrush
import com.example.utils.JapaFeedback
import com.example.utils.JapaManager
import com.example.utils.JapaState
import com.example.utils.SettingsManager
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.delay

private val BEADS_PER_MALA = listOf(11, 21, 27, 51, 54, 108)
val TARGET_MALAS = listOf(1, 2, 3, 5, 7, 11, 16, 21, 51, 108)
private val AUTO_SECONDS = listOf(1, 2, 3, 5, 10, 15, 30)

private const val HELP = """• वरच्या चौकटीला स्पर्श करून मंत्र निवडा. यादीच्या शेवटी स्वतःचा मंत्रही लिहिता येतो.

• प्रत्येक जपानंतर माळेच्या वर्तुळाला स्पर्श करा. एक मणी पुढे सरकतो.

• माळ संख्या म्हणजे आपला संकल्प. तितक्या माळा झाल्या की ॲप सांगते.

• चुकून स्पर्श झाल्यास "मागील" दाबा.

• "ऑटो" निवडल्यास ठरलेल्या वेळाने मणी आपोआप मोजला जातो.

• प्रत्येक मंत्राची मोजणी वेगळी जतन होते. पूर्ण माळा आणि आजचा जप रोज नव्याने सुरू होतात. अपूर्ण माळ तशीच राहते."""

fun Int.toMarathiNumber(): String {
    val englishDigits = "0123456789"
    val marathiDigits = "०१२३४५६७८९"
    return this.toString().map { char ->
        val index = englishDigits.indexOf(char)
        if (index != -1) marathiDigits[index] else char
    }.joinToString("")
}

private enum class JapaDialog { PICKER, CUSTOM, FULL_TEXT, RESET, HELP }

@Composable
fun JapamalaScreen(navController: NavController) {
    val context = LocalContext.current
    val darkMode by remember { SettingsManager.getInstance(context) }.darkMode.collectAsState()
    val japaManager = remember { JapaManager.getInstance(context) }
    val japa by japaManager.state.collectAsState()
    val settings by japaManager.settings.collectAsState()

    val feedback = remember { JapaFeedback(context) }
    DisposableEffect(feedback) { onDispose { feedback.release() } }

    val mantras = remember { Texts.mantras(context) }
    val mantra = if (settings.mantraId == JapaManager.CUSTOM_MANTRA) {
        Mantra(JapaManager.CUSTOM_MANTRA, "माझा मंत्र", settings.customMantra)
    } else {
        mantras.firstOrNull { it.id == settings.mantraId } ?: mantras.first()
    }

    var dialog by rememberSaveable { mutableStateOf<JapaDialog?>(null) }
    var autoSeconds by remember { mutableStateOf<Int?>(null) }

    fun count() {
        val malaCompleted = japaManager.addBead()
        feedback.play(malaCompleted, japaManager.settings.value)
        if (malaCompleted && japaManager.state.value.malas % japaManager.settings.value.targetMalas == 0) {
            autoSeconds = null
        }
    }

    fun open(next: JapaDialog) {
        autoSeconds = null
        dialog = next
    }

    LifecycleResumeEffect(japaManager) {
        japaManager.refresh()
        onPauseOrDispose { autoSeconds = null }
    }
    LaunchedEffect(autoSeconds) {
        val seconds = autoSeconds ?: return@LaunchedEffect
        while (true) {
            delay(seconds * 1000L)
            count()
        }
    }
    val view = LocalView.current
    DisposableEffect(autoSeconds != null) {
        view.keepScreenOn = autoSeconds != null
        onDispose { view.keepScreenOn = false }
    }

    Scaffold(
        topBar = { JapaTopBar(darkMode, onHistory = { navController.navigate(Screen.JapaHistory.route) { launchSingleTop = true } }) {
                navController.navigateUp()
            } },
        bottomBar = {
            JapaBottomBar(
                autoSeconds = autoSeconds,
                onAuto = { autoSeconds = it },
                vibration = settings.vibration,
                onVibration = japaManager::setVibration,
                sound = settings.sound,
                onSound = japaManager::setSound,
                onHelp = { open(JapaDialog.HELP) }
            )
        }
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(padding)) {
            // The mala takes the free height. Where there is too little, as on a phone held sideways
            // or with very large text, it keeps a fixed size and the page scrolls.
            val fits = maxHeight >= 560.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MantraCard(
                    mantra,
                    onChange = { open(JapaDialog.PICKER) },
                    onReadAll = { open(JapaDialog.FULL_TEXT) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NumberChoice("माळ संख्या", settings.targetMalas, TARGET_MALAS, Modifier.weight(1f), japaManager::setTargetMalas)
                    NumberChoice("माळेतील मणी", settings.beadsPerMala, BEADS_PER_MALA, Modifier.weight(1f), japaManager::setBeadsPerMala)
                }
                Box(
                    modifier = if (fits) Modifier.weight(1f).fillMaxWidth() else Modifier.size(280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Mala(japa, settings.beadsPerMala, settings.targetMalas, onTap = ::count)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CountCard("पूर्ण माळा", japa.malas, Modifier.weight(1f))
                    CountCard("चालू जप", japa.beads, Modifier.weight(1f))
                    CountCard("आजचा जप", japa.total, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlineAction("मागील (-१)", Icons.Default.Remove, japa.total > 0, Modifier.weight(1f), japaManager::removeBead)
                    OutlineAction("रीसेट", Icons.Default.Refresh, japa.total > 0, Modifier.weight(1f)) { open(JapaDialog.RESET) }
                }
            }
        }
    }

    val close = { dialog = null }
    when (dialog) {
        JapaDialog.PICKER -> MantraPicker(
            mantras = mantras,
            customMantra = settings.customMantra,
            selectedId = mantra.id,
            darkMode = darkMode,
            onSelect = { id ->
                if (id == JapaManager.CUSTOM_MANTRA) {
                    dialog = JapaDialog.CUSTOM
                } else {
                    japaManager.selectMantra(id)
                    close()
                }
            },
            onDismiss = close
        )
        JapaDialog.CUSTOM -> CustomMantraDialog(
            initial = settings.customMantra,
            onSave = {
                japaManager.setCustomMantra(it)
                close()
            },
            onDismiss = close
        )
        JapaDialog.FULL_TEXT -> ReadingDialog(mantra.title, mantra.text, close)
        JapaDialog.HELP -> ReadingDialog("जपमाळ कशी वापरावी?", HELP, close)
        JapaDialog.RESET -> ResetDialog(
            onMala = {
                japaManager.resetMala()
                close()
            },
            onDay = {
                japaManager.resetDay()
                close()
            },
            onDismiss = close
        )
        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JapaTopBar(darkMode: Boolean, onHistory: () -> Unit, onBack: () -> Unit) {
    TopAppBar(
        modifier = Modifier.background(headerBrush(darkMode)),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        ),
        title = { Text("डिजिटल जपमाळ", fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "मागे जा")
            }
        },
        actions = {
            TextButton(onClick = onHistory, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) {
                Icon(Icons.Default.LocalFlorist, contentDescription = null)
                Text(" जप नोंद", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun MantraCard(mantra: Mantra, onChange: () -> Unit, onReadAll: () -> Unit) {
    // A longer mantra runs on, so that more of it is seen in the two lines.
    val lines = mantra.text.lines().filter { it.isNotBlank() }
    val preview = lines.joinToString(if (lines.size > 2) " " else "\n")
    var isCut by remember(mantra) { mutableStateOf(false) }
    Surface(
        onClick = onChange,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "॥ ${mantra.title} ॥",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = preview,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { isCut = it.hasVisualOverflow }
            )
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "मंत्र बदला",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(Icons.Default.ArrowDropDown, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                if (isCut) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onReadAll) {
                        Text("पूर्ण मंत्र वाचा", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun NumberChoice(label: String, value: Int, choices: List<Int>, modifier: Modifier, onChoose: (Int) -> Unit) =
    Choice(label, value, choices, modifier, { it.toMarathiNumber() }, onChoose)

/** A field that opens a menu of [choices]. */
@Composable
fun <T> Choice(
    label: String, value: T, choices: List<T>, modifier: Modifier, words: (T) -> String, onChoose: (T) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Surface(
            onClick = { open = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.heightIn(min = 48.dp).padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Text(
                    words(value),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(Icons.Default.ArrowDropDown, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            choices.forEach { choice ->
                DropdownMenuItem(
                    text = {
                        Text(
                            words(choice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (choice == value) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        open = false
                        onChoose(choice)
                    }
                )
            }
        }
    }
}

/** The mala: counted beads are filled, clockwise from the guru bead at the top. A tap counts one. */
@Composable
private fun Mala(japa: JapaState, beadsPerMala: Int, targetMalas: Int, onTap: () -> Unit) {
    val counted = MaterialTheme.colorScheme.primary
    val waiting = MaterialTheme.colorScheme.outlineVariant
    val thread = MaterialTheme.colorScheme.outline
    val guru = MaterialTheme.colorScheme.tertiary
    val targetReached = japa.beads == 0 && japa.malas > 0 && japa.malas % targetMalas == 0

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .clickable(onClickLabel = "एक जप मोजा", role = Role.Button, onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val guruRadius = 11.dp.toPx()
            val ring = size.minDimension / 2 - guruRadius * 2
            // Leaves room for the guru bead, which is larger than the others.
            val gap = guruRadius * 1.6f / ring
            val step = (2 * PI.toFloat() - 2 * gap) / (beadsPerMala - 1)
            val beadRadius = min(step * ring * 0.44f, 9.dp.toPx())
            fun at(angle: Float) = center + Offset(sin(angle) * ring, -cos(angle) * ring)

            drawCircle(thread, ring, style = Stroke(1.5.dp.toPx()))
            for (i in 0 until beadsPerMala) {
                drawCircle(if (i < japa.beads) counted else waiting, beadRadius, at(gap + i * step))
            }
            if (japa.beads > 0) {
                val latest = at(gap + (japa.beads - 1) * step)
                drawCircle(counted, beadRadius + 3.dp.toPx(), latest)
                drawCircle(Color.White.copy(alpha = 0.7f), beadRadius * 0.4f, latest)
            }

            val top = at(0f)
            val tassel = Path().apply {
                moveTo(top.x, top.y)
                lineTo(top.x - 7.dp.toPx(), top.y - guruRadius * 2)
                lineTo(top.x + 7.dp.toPx(), top.y - guruRadius * 2)
                close()
            }
            drawPath(tassel, guru)
            drawCircle(guru, guruRadius, top)
            drawCircle(
                Color.White.copy(alpha = 0.7f),
                guruRadius * 0.3f,
                top - Offset(guruRadius * 0.35f, guruRadius * 0.35f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = japa.beads.toMarathiNumber(),
                fontSize = 72.sp,
                lineHeight = 84.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "/ ${beadsPerMala.toMarathiNumber()}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (targetReached) "संकल्प पूर्ण झाला!" else "स्पर्श करा",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (targetReached) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CountCard(label: String, value: Int, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxHeight()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp).semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                value.toMarathiNumber(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun OutlineAction(label: String, icon: ImageVector, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
private fun JapaBottomBar(
    autoSeconds: Int?,
    onAuto: (Int?) -> Unit,
    vibration: Boolean,
    onVibration: (Boolean) -> Unit,
    sound: Boolean,
    onSound: (Boolean) -> Unit,
    onHelp: () -> Unit
) {
    var choosingSpeed by remember { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding()) {
            Box(Modifier.weight(1f)) {
                BarItem(
                    label = autoSeconds?.let { "${it.toMarathiNumber()} सेकंद" } ?: "ऑटो",
                    icon = if (autoSeconds != null) Icons.Default.PauseCircle else Icons.Default.PlayCircleOutline,
                    active = autoSeconds != null,
                    modifier = Modifier.clickable(
                        onClickLabel = if (autoSeconds != null) "आपोआप मोजणी थांबवा" else "आपोआप मोजणी सुरू करा",
                        role = Role.Button
                    ) { if (autoSeconds != null) onAuto(null) else choosingSpeed = true }
                )
                DropdownMenu(expanded = choosingSpeed, onDismissRequest = { choosingSpeed = false }) {
                    Text(
                        "एका जपासाठी वेळ",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                    AUTO_SECONDS.forEach { seconds ->
                        DropdownMenuItem(
                            text = { Text("${seconds.toMarathiNumber()} सेकंद", style = MaterialTheme.typography.labelLarge) },
                            onClick = {
                                choosingSpeed = false
                                onAuto(seconds)
                            }
                        )
                    }
                }
            }
            BarItem(
                label = "कंपन",
                icon = if (vibration) Icons.Default.Vibration else Icons.Default.MobileOff,
                active = vibration,
                modifier = Modifier.weight(1f).toggleable(vibration, role = Role.Switch, onValueChange = onVibration)
            )
            BarItem(
                label = "ध्वनी",
                icon = if (sound) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                active = sound,
                modifier = Modifier.weight(1f).toggleable(sound, role = Role.Switch, onValueChange = onSound)
            )
            BarItem(
                label = "माहिती",
                icon = Icons.AutoMirrored.Filled.HelpOutline,
                active = false,
                modifier = Modifier.weight(1f).clickable(role = Role.Button, onClick = onHelp)
            )
        }
    }
}

@Composable
private fun BarItem(label: String, icon: ImageVector, active: Boolean, modifier: Modifier) {
    val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun ResetDialog(onMala: () -> Unit, onDay: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("काय रीसेट करायचे?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onMala, modifier = Modifier.fillMaxWidth()) {
                    Text("फक्त चालू माळ", textAlign = TextAlign.Center)
                }
                OutlinedButton(onClick = onDay, modifier = Modifier.fillMaxWidth()) {
                    Text("या मंत्राचा आजचा सर्व जप", textAlign = TextAlign.Center)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("रद्द करा") } }
    )
}

package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import com.example.reminders.ReminderSettings
import com.example.reminders.ReminderStore
import com.example.reminders.Reminders
import com.example.ui.components.HeroText
import com.example.ui.components.TemplePage
import com.example.ui.components.bell
import com.example.ui.theme.DawnSky
import com.example.ui.theme.NightSky
import com.example.utils.SettingsManager
import com.example.utils.marathiTime
import com.example.widget.SevaWidget

/** Two temple bells, one for the morning and one for the evening, and the other notifications. */
@Composable
fun RemindersScreen(navController: NavController) {
    val context = LocalContext.current
    val store = remember { ReminderStore.getInstance(context) }
    val settings by store.settings.collectAsState()

    var allowed by remember { mutableStateOf(true) }
    var onTime by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        allowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        onTime = Reminders.onTime(context)
        onPauseOrDispose { }
    }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }

    fun save(next: ReminderSettings) {
        store.save(next)
        Reminders.schedule(context)
        if (!allowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // The phone draws this dialog, so it has to be told which theme the app is in.
    val darkMode by remember { SettingsManager.getInstance(context) }.darkMode.collectAsState()
    val dialogTheme =
        if (darkMode) android.R.style.Theme_DeviceDefault_Dialog_Alert
        else android.R.style.Theme_DeviceDefault_Light_Dialog_Alert

    fun chooseTime(current: Int, onChosen: (Int) -> Unit) = TimePickerDialog(
        context, dialogTheme, { _, hour, minute -> onChosen(hour * 60 + minute) }, current / 60, current % 60, false
    ).show()

    val morningSwing = rememberSwing(settings.morning)
    val eveningSwing = rememberSwing(settings.evening)

    TemplePage(
        title = "नित्य सेवेची घंटा",
        onBack = { navController.navigateUp() },
        sky = listOf(NightSky, DawnSky),
        hero = {
            Canvas(
                Modifier.fillMaxWidth().height(190.dp).padding(horizontal = 24.dp)
                    .semantics { contentDescription = "सकाळ आणि संध्याकाळच्या दोन घंटा" }
            ) {
                val beam = 12.dp.toPx()
                drawRect(
                    Brush.verticalGradient(listOf(androidx.compose.ui.graphics.Color(0xFF8A5A3A), androidx.compose.ui.graphics.Color(0xFF4A2A1A)), 0f, beam),
                    size = Size(size.width, beam)
                )
                bell(Offset(size.width * 0.27f, beam), size.height * 0.9f, settings.morning, morningSwing)
                bell(Offset(size.width * 0.73f, beam), size.height * 0.9f, settings.evening, eveningSwing)
            }
            Spacer(Modifier.height(8.dp))
            HeroText("जप आणि वाचनाची रोज आठवण")
        }
    ) {
        val side = Modifier.padding(horizontal = 16.dp)
        if (!allowed) item {
            Notice("फोनमध्ये या ॲपच्या सूचना बंद आहेत, त्यामुळे आठवण येणार नाही.", "सूचना सुरू करा", side) {
                context.startActivity(notificationSettings(context.packageName))
            }
        }
        if (!onTime) item {
            Notice(
                "‘अलार्म आणि रिमाइंडर’ ही परवानगी नसल्यामुळे आठवण आणि सकाळी ७ ची सूचना उशिरा येऊ शकते.", "वेळेवर येऊ द्या", side
            ) { Reminders.askToRingOnTime(context) }
        }
        item {
            BellRow(
                "सकाळची घंटा", settings.morning, settings.morningTime, side,
                onSwitch = { save(settings.copy(morning = it)) },
                onTime = { chooseTime(settings.morningTime) { save(settings.copy(morningTime = it, morning = true)) } }
            )
        }
        item {
            BellRow(
                "संध्याकाळची घंटा", settings.evening, settings.eveningTime, side,
                onSwitch = { save(settings.copy(evening = it)) },
                onTime = { chooseTime(settings.eveningTime) { save(settings.copy(eveningTime = it, evening = true)) } }
            )
        }
        item { SectionTitle("इतर सूचना", side) }
        item {
            BellRow(
                "आजचा दिवस", settings.today, Reminders.TODAY, side,
                text = "सण, तिथी, चंद्रोदय आणि दिनविशेष",
                onSwitch = { save(settings.copy(today = it)) }
            )
        }
        item {
            SwitchRow("स्वामी उत्सव", "प्रकट दिन, पुण्यतिथी, गुरुपौर्णिमा आणि दत्त जयंतीच्या आदल्या दिवशी", settings.festivals, side) {
                save(settings.copy(festivals = it))
            }
        }
        item {
            SwitchRow("एकादशी", "प्रत्येक एकादशीच्या आदल्या दिवशी", settings.ekadashis, side) { save(settings.copy(ekadashis = it)) }
        }
        if (SevaWidget.canBePlaced(context)) {
            item { SectionTitle("फोनच्या होम स्क्रीनवर", side) }
            item {
                OutlinedButton(
                    onClick = { SevaWidget.askToPlace(context) }, modifier = side.fillMaxWidth().heightIn(min = 56.dp)
                ) { Text("स्वामींचा फोटो आणि सुविचार ठेवा") }
            }
        }
    }
}

@Composable
private fun Notice(text: String, button: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text, style = MaterialTheme.typography.bodySmall)
            TextButton(
                onClick = onClick,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
            ) { Text(button, fontWeight = FontWeight.Bold) }
        }
    }
}

/**
 * Asks once, when the app opens, to let the 7 AM notification come on the minute. It waits until notifications
 * are allowed, because the phone asks about those first.
 */
@Composable
fun RingOnTimeQuestion() {
    val context = LocalContext.current
    val store = remember { ReminderStore.getInstance(context) }
    var ask by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        ask = !store.askedForExact && store.settings.value.today && !Reminders.onTime(context) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        onPauseOrDispose { }
    }
    if (!ask) return
    fun answered() {
        store.askedForExact = true
        ask = false
    }
    AlertDialog(
        onDismissRequest = ::answered,
        title = { Text("सूचना बरोबर ७ वाजता") },
        text = {
            Text("रोज सकाळी बरोबर ७ वाजता आजचा दिवस सांगण्यासाठी पुढच्या पानावर ‘अलार्म आणि रिमाइंडर’ ची परवानगी द्या. नाहीतर सूचना उशिरा येऊ शकते.")
        },
        confirmButton = {
            TextButton(onClick = { answered(); Reminders.askToRingOnTime(context) }) { Text("परवानगी द्या") }
        },
        dismissButton = { TextButton(onClick = ::answered) { Text("नको") } }
    )
}

/** The bell swings out and comes to rest when it is switched on. */
@Composable
private fun rememberSwing(on: Boolean): Float {
    val swing = remember { Animatable(0f) }
    var before by remember { mutableStateOf(on) }
    LaunchedEffect(on) {
        if (on && !before) {
            swing.snapTo(16f)
            swing.animateTo(0f, spring(dampingRatio = 0.12f, stiffness = Spring.StiffnessLow))
        }
        before = on
    }
    return swing.value
}

private fun notificationSettings(packageName: String): Intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
} else {
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
}

@Composable
private fun BellRow(
    title: String, on: Boolean, time: Int, modifier: Modifier, text: String? = null,
    onSwitch: (Boolean) -> Unit, onTime: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = if (on) BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(on, role = Role.Switch, onValueChange = onSwitch),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (text != null) Text(
                        text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = on, onCheckedChange = null)
            }
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    marathiTime(time), style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f)
                )
                if (onTime != null) TextButton(onClick = onTime) { Text("वेळ बदला") }
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, text: String, on: Boolean, modifier: Modifier, onSwitch: (Boolean) -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.toggleable(on, role = Role.Switch, onValueChange = onSwitch).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = on, onCheckedChange = null)
        }
    }
}

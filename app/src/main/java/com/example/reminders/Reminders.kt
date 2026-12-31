package com.example.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.Festival
import com.example.data.Dinvishesh
import com.example.data.FestivalKind
import com.example.data.Festivals
import com.example.data.Panchang
import com.example.data.Texts
import com.example.ui.Screen
import com.example.utils.Days
import com.example.utils.JapaDay
import com.example.utils.JapaHistory
import com.example.utils.JapaManager
import com.example.utils.Parayan
import com.example.utils.ParayanManager
import com.example.utils.SettingsManager
import com.example.utils.marathiTime
import com.example.utils.toMarathiDigits
import com.example.widget.SevaWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Times are minutes after midnight. */
data class ReminderSettings(
    val morning: Boolean = false,
    val morningTime: Int = 6 * 60,
    val evening: Boolean = false,
    val eveningTime: Int = 19 * 60,
    val festivals: Boolean = true,
    val ekadashis: Boolean = false,
    /** What is today, always at [Reminders.TODAY]: the festival or tithi and the dinvishesh. */
    val today: Boolean = true
)

class ReminderStore(private val prefs: SharedPreferences) {
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<ReminderSettings> = _settings.asStateFlow()

    fun save(next: ReminderSettings) {
        prefs.edit()
            .putBoolean("morning", next.morning).putInt("morning_time", next.morningTime)
            .putBoolean("evening", next.evening).putInt("evening_time", next.eveningTime)
            .putBoolean("festivals", next.festivals).putBoolean("ekadashis", next.ekadashis)
            .putBoolean("today", next.today)
            .apply()
        _settings.value = next
    }

    /** Whether the reader was asked once to let the reminders ring on the minute. */
    var askedForExact: Boolean
        get() = prefs.getBoolean("asked_exact", false)
        set(value) = prefs.edit().putBoolean("asked_exact", value).apply()

    private fun load() = ReminderSettings().let {
        ReminderSettings(
            prefs.getBoolean("morning", it.morning), prefs.getInt("morning_time", it.morningTime),
            prefs.getBoolean("evening", it.evening), prefs.getInt("evening_time", it.eveningTime),
            prefs.getBoolean("festivals", it.festivals), prefs.getBoolean("ekadashis", it.ekadashis),
            prefs.getBoolean("today", it.today)
        )
    }

    companion object {
        @Volatile
        private var INSTANCE: ReminderStore? = null

        fun getInstance(context: Context): ReminderStore = INSTANCE ?: synchronized(this) {
            INSTANCE ?: ReminderStore(
                context.applicationContext.getSharedPreferences("reminders", Context.MODE_PRIVATE)
            ).also { INSTANCE = it }
        }
    }
}

/**
 * Sets the alarms behind the reminders. Each one rings once and is set again when it has rung, when the
 * phone restarts and when the app opens. They ring on the minute where the phone allows it ([onTime]).
 * Elsewhere Android may ring them up to an hour late to save battery. The permission that needs no question
 * (USE_EXACT_ALARM) is kept by Google Play for alarm and calendar apps.
 */
object Reminders {
    enum class Kind { MORNING, EVENING, FESTIVAL, NEW_DAY, TODAY }

    /** Seven in the morning. */
    const val TODAY = 7 * 60
    private const val FESTIVAL_EVE = 18 * 60

    /** Whether the phone lets the alarms ring on the minute. */
    fun onTime(context: Context): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()

    /** Opens the page of the phone's settings where the reader can allow that. */
    fun askToRingOnTime(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val app = Uri.fromParts("package", context.packageName, null)
        try {
            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, app))
        } catch (_: ActivityNotFoundException) {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app))
        }
    }

    fun schedule(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val settings = ReminderStore.getInstance(context).settings.value
        val now = System.currentTimeMillis()
        val onTime = onTime(context)
        Kind.entries.forEach { kind ->
            val alarm = PendingIntent.getBroadcast(
                context, kind.ordinal,
                Intent(context, ReminderReceiver::class.java).setAction(kind.name),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val time = when (kind) {
                Kind.MORNING -> if (settings.morning) next(settings.morningTime, now) else null
                Kind.EVENING -> if (settings.evening) next(settings.eveningTime, now) else null
                Kind.FESTIVAL -> nextFestival(context, settings, now)?.let { eveOf(it) }
                Kind.NEW_DAY -> if (SevaWidget.isPlaced(context)) Days.moment(Days.of() + 1, 1) else null
                Kind.TODAY -> if (settings.today) next(TODAY, now) else null
            }
            when {
                time == null -> alarms.cancel(alarm)
                // The widget only has to be right when somebody looks at it, so this one wakes nothing.
                kind == Kind.NEW_DAY -> alarms.set(AlarmManager.RTC, time, alarm)
                onTime -> alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, alarm)
                else -> alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, alarm)
            }
        }
    }

    /** The next time the clock shows [minutes] after midnight. */
    fun next(minutes: Int, now: Long): Long {
        val today = Days.of(java.util.Date(now))
        return Days.moment(today, minutes).takeIf { it > now } ?: Days.moment(today + 1, minutes)
    }

    fun eveOf(festival: Festival): Long = Days.moment(festival.day - 1, FESTIVAL_EVE)

    fun nextFestival(context: Context, settings: ReminderSettings, now: Long): Festival? =
        Festivals.all(context).firstOrNull { settings.announces(it) && eveOf(it) > now }

    /** Which festivals are told on the evening before. The others are in the notification of the day itself. */
    private fun ReminderSettings.announces(festival: Festival) = when (festival.kind) {
        FestivalKind.SWAMI -> festivals
        FestivalKind.EKADASHI -> ekadashis
        else -> false
    }

    /** The title and the text of the notification that says what is today. */
    fun today(context: Context, day: Long, town: String): Pair<String, String> {
        val events = Festivals.on(context, day)
        val panchang = Panchang.get(context)
        val tithi = panchang.tithi(day)
        // The name of a full or new moon says no more than the tithi when there is a festival too.
        val names = events.filter { it.kind != FestivalKind.MOON }.ifEmpty { events }.map { it.name }
        val title = names.ifEmpty { listOfNotNull(tithi) }.joinToString(", ")
        val lines = mutableListOf(
            listOfNotNull(Days.dayAndMonth(day), tithi.takeIf { it != title }).joinToString(" · ")
        )
        events.forEach { event ->
            // First, because a closed notification shows only the first line.
            event.moonriseIn(panchang, town)?.let { lines.add(0, "${event.name}, चंद्रोदय ($town): ${marathiTime(it)}") }
            event.span()?.let { lines += "${if (event.moon == 15) "पौर्णिमा" else "अमावास्या"}: $it" }
        }
        Dinvishesh.of(context, day)?.let { lines += "दिनविशेष: $it" }
        return (if (title.isEmpty()) "आजचा दिवस" else "आज $title") to lines.joinToString("\n")
    }

    /** What a morning or evening reminder says: what is left of today's reading and japa. */
    fun message(parayan: Parayan?, japa: JapaDay?, goal: Int, today: Long): String {
        val lines = mutableListOf<String>()
        if (parayan != null && !parayan.finished) {
            val due = parayan.dueOn(today)
            lines += if (due.isEmpty()) {
                "पारायण: आजचे वाचन पूर्ण झाले."
            } else {
                "पारायण: आज ${Texts.chapterTitle(due.first())} पासून ${due.size} अध्याय वाचायचे आहेत."
            }
        }
        val malas = japa?.malas ?: 0
        lines += if (malas >= goal) {
            "जप: आजचा संकल्प पूर्ण झाला. $malas माळा झाल्या."
        } else {
            "जप: आज $goal पैकी $malas माळा झाल्या."
        }
        return lines.joinToString("\n").toMarathiDigits()
    }

    fun show(context: Context, kind: Kind) {
        val today = Days.of()
        val parayan = ParayanManager.getInstance(context).parayan.value
        when (kind) {
            Kind.MORNING, Kind.EVENING -> {
                val text = message(
                    parayan,
                    JapaHistory.getInstance(context).days.value[today],
                    JapaManager.getInstance(context).settings.value.targetMalas,
                    today
                )
                val reading = parayan != null && parayan.dueOn(today).isNotEmpty()
                notify(
                    context, kind, "seva_reminders", "जप आणि वाचनाची आठवण",
                    if (kind == Kind.MORNING) "सकाळच्या सेवेची वेळ झाली" else "संध्याकाळच्या सेवेची वेळ झाली",
                    text, if (reading) Screen.ParayanPlan else Screen.Japamala
                )
            }
            Kind.FESTIVAL -> {
                // The alarm may ring late, but the day itself is soon enough for the news.
                val settings = ReminderStore.getInstance(context).settings.value
                val festival = Festivals.from(context, today).firstOrNull { settings.announces(it) } ?: return
                val day = when (festival.day) {
                    today -> "आज"
                    today + 1 -> "उद्या"
                    else -> return
                }
                notify(
                    context, kind, "festival_reminders", "उत्सव आणि एकादशी",
                    "$day ${festival.name}", festival.tithi, Screen.Festivals
                )
            }
            Kind.TODAY -> {
                val (title, text) = today(context, today, SettingsManager.getInstance(context).town.value)
                notify(context, kind, "today", "आजचा दिवस", title, text, Screen.Festivals)
            }
            Kind.NEW_DAY -> Unit
        }
    }

    private fun notify(
        context: Context, kind: Kind, channel: String, channelName: String, title: String, text: String, opens: Screen
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channel, channelName, NotificationManager.IMPORTANCE_HIGH)
            )
        }
        val open = PendingIntent.getActivity(
            context, 100 + kind.ordinal, MainActivity.intent(context, opens), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        manager.notify(
            2000 + kind.ordinal,
            NotificationCompat.Builder(context, channel)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(0xFFA04000.toInt())
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        )
    }
}

/** Runs when an alarm rings. Android also calls it after a restart or when the clock was changed. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Reminders.Kind.entries.firstOrNull { it.name == intent.action }?.let { Reminders.show(context, it) }
        SevaWidget.update(context)
        Reminders.schedule(context)
    }
}

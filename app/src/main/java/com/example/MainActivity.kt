package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.work.WorkManager
import com.example.reminders.Reminders
import com.example.ui.AppNavigation
import com.example.ui.Screen
import com.example.ui.screens.RingOnTimeQuestion
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.SettingsManager
import com.example.widget.SevaWidget

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Not when the screen is only rotated, so that the question does not come back each time.
        if (savedInstanceState == null) askForNotifications()
        Reminders.schedule(this)
        // Up to version 1.0.3 this work showed a verse at 8. What is today, at 7, took its place.
        WorkManager.getInstance(this).cancelUniqueWork("DailyQuoteWork")

        val settingsManager = SettingsManager.getInstance(this)
        setContent {
            val darkMode by settingsManager.darkMode.collectAsState()
            // Keep the system bar icons visible when the app's theme differs from the phone's.
            DisposableEffect(darkMode) {
                val barStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkMode }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                onDispose { }
            }
            MyApplicationTheme(darkTheme = darkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(openRoute = intent.getStringExtra(EXTRA_OPEN))
                    RingOnTimeQuestion()
                }
            }
        }
    }

    /** The widget shows today's malas, which may just have changed. */
    override fun onStop() {
        super.onStop()
        SevaWidget.update(this)
    }

    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    companion object {
        private const val EXTRA_OPEN = "open"

        /** Opens the app at [screen], for notifications and the widget. */
        fun intent(context: Context, screen: Screen): Intent = Intent(context, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            .putExtra(EXTRA_OPEN, screen.route)
    }
}

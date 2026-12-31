package com.example

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.navigation.compose.rememberNavController
import com.example.reminders.ReminderSettings
import com.example.reminders.ReminderStore
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.RingOnTimeQuestion
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowAlarmManager

/** The question for the exact alarm and the page of the bells. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xhdpi")
class RemindersScreenTest {
  @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

  @Test
  fun `asks once to ring at seven on the minute`() {
    ShadowAlarmManager.setCanScheduleExactAlarms(false)
    ReminderStore.getInstance(rule.activity).save(ReminderSettings())
    var opened by mutableStateOf(true)
    rule.setContent { MyApplicationTheme { if (opened) RingOnTimeQuestion() } }
    rule.onNodeWithText("परवानगी द्या").performClick()
    assertEquals(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, shadowOf(rule.activity).nextStartedActivity.action)
    rule.onNodeWithText("परवानगी द्या").assertDoesNotExist()
    opened = false
    rule.waitForIdle()
    opened = true
    rule.waitForIdle()
    rule.onNodeWithText("परवानगी द्या").assertDoesNotExist()
  }

  @Test
  fun `the bells page offers to ring on time and keeps seven fixed`() {
    ShadowAlarmManager.setCanScheduleExactAlarms(false)
    rule.setContent { MyApplicationTheme { RemindersScreen(rememberNavController()) } }
    rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("वेळेवर येऊ द्या"))
    rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("आजचा दिवस"))
    // Only the two bells have a time to choose.
    rule.onAllNodesWithText("वेळ बदला").assertCountEquals(2)
  }
}

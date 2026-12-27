package com.vibe.halo.mobile

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vibe.halo.mobile.notifications.NotificationBootReceiver
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationBootUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun defaultsOffAndSavesBothSwitchPositions() {
        val context = rule.activity.applicationContext
        val originalLanguage = UiLanguage.mode
        val originalEnabled = NotificationBootReceiver.isEnabled(context)
        try {
            rule.runOnIdle {
                NotificationBootReceiver.setEnabled(context, false)
                UiLanguage.mode = "zh-CN"
                rule.activity.setContent { HaloTheme { NotificationBootCard() } }
            }
            rule.onNodeWithText("开机自启动").assertIsOff().performClick()
            rule.runOnIdle { assertTrue(NotificationBootReceiver.isEnabled(context)) }

            rule.runOnIdle {
                UiLanguage.mode = "en-US"
                rule.activity.setContent { HaloTheme { NotificationBootCard() } }
            }
            rule.onNodeWithText("Start on boot").assertIsOn().performClick()
            rule.runOnIdle { assertFalse(NotificationBootReceiver.isEnabled(context)) }
            rule.onNodeWithText("Start on boot").assertIsOff()
        } finally {
            rule.runOnIdle {
                UiLanguage.mode = originalLanguage
                NotificationBootReceiver.setEnabled(context, originalEnabled)
            }
        }
    }
}

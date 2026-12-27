package com.vibe.halo.mobile

import android.content.res.Configuration
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vibe.halo.mobile.data.*
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CompanionHomeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()
    private val prefs get() = rule.activity.getSharedPreferences("onboarding", 0)
    private var original: Boolean? = null
    private var language = "system"
    private val repository get() = (rule.activity.application as VibeHaloApplication).repository

    @Before fun prepare() {
        language = UiLanguage.mode
        original = prefs.all["complete"] as? Boolean
        prefs.edit().putBoolean("complete", true).apply()
    }

    @After fun restore() {
        UiLanguage.mode = language
        prefs.edit().apply { original?.let { putBoolean("complete", it) } ?: remove("complete") }.apply()
    }

    private fun pc(id: String, name: String, online: Boolean = false) =
        Computer(id, "https://relay.example.com", JSONObject()
            .put("pc", JSONObject().put("deviceId", "test-$id").put("name", name))
            .put("scopes", JSONArray(listOf("events.read", "questions.answer", "approvals.decide"))),
            "active", online, "lan")

    private fun capture(name: String) {
        rule.onRoot().captureToImage().asAndroidBitmap().let { bitmap ->
            java.io.File(rule.activity.filesDir, "$name.png").outputStream().use {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
            bitmap.recycle()
        }
    }

    @Test fun activeOnlyAcrossRevocationAndNewBinding() {
        UiLanguage.mode = "zh-CN"
        val workstation = pc("studio", "工作室电脑", true)
        val laptop = pc("laptop", "ThinkPad X1")
        val removed = pc("old", "旧电脑").copy(state = "revoked")
        var computers by mutableStateOf(listOf(workstation, laptop, removed))
        val request = RemoteEvent("a", "studio", JSONObject()
            .put("summary", JSONObject().put("kind", "question").put("agentId", "Codex")
                .put("state", "pending").put("createdAt", "2026-12-27T09:30:00Z"))
            .put("description", "选择构建平台").put("toolInputText", "这次需要打包哪些平台？"), 0)
        val done = RemoteEvent("b", "studio", JSONObject()
            .put("summary", JSONObject().put("kind", "completion").put("agentId", "Codex")
                .put("state", "resolved").put("createdAt", "2026-12-27T08:13:00Z"))
            .put("description", "更新主菜单").put("toolInputText", "已调整按钮间距，小屏布局检查通过。"), 0)
        rule.activity.setContent {
            HaloTheme {
                CompanionContent(repository, CompanionState(computers = computers, deviceName = "Pixel 8",
                    loaded = true, events = if (workstation in computers) listOf(request, done) else emptyList()), null) {}
            }
        }
        rule.onNodeWithContentDescription("刷新").assertIsDisplayed()
        capture("halo-pending")
        rule.onNodeWithContentDescription("历史记录").performClick()
        rule.onNodeWithText("更新主菜单").assertIsDisplayed()
        capture("halo-history")
        rule.onNodeWithContentDescription("设备").performClick()
        rule.onNodeWithText("旧电脑").assertDoesNotExist()
        rule.onNodeWithText("离线").assertIsDisplayed()
        rule.onNodeWithText("撤销连接").assertDoesNotExist()
        capture("halo-devices")
        rule.onNodeWithText(workstation.name).performClick()
        capture("halo-expanded")
        rule.onNodeWithText("撤销连接").performClick()
        rule.onNodeWithText("撤销连接？").assertIsDisplayed()
        rule.onNodeWithText("取消").performClick()
        rule.runOnIdle { computers = listOf(workstation.copy(state = "revoked"), laptop) }
        rule.onNodeWithText(workstation.name).assertDoesNotExist()
        rule.onNodeWithText("撤销连接").assertDoesNotExist()
        rule.onNodeWithText(laptop.name).assertIsDisplayed()
        rule.runOnIdle { computers = listOf(removed) }
        rule.onNodeWithText("暂无已配对电脑").assertIsDisplayed()
        rule.runOnIdle { computers = listOf(removed, workstation.copy(key = "new")) }
        rule.onAllNodesWithText(workstation.name).assertCountEquals(1)
        rule.onNodeWithContentDescription("设置").performClick()
        rule.onNodeWithText("开机自启动").performScrollTo().assertIsDisplayed()
        capture("halo-settings")
        rule.onNodeWithContentDescription("返回").performClick()
        rule.onNodeWithContentDescription("连接电脑").performClick()
        rule.onNodeWithText("一次性配对码").assertIsDisplayed()
    }

    @Test fun bellTogglesOnlyItsComputerAndRevokeRequiresConfirmation() {
        UiLanguage.mode = "zh-CN"
        val pc = pc("bell", "Test PC")
        val notifications = rule.activity.getSharedPreferences("notification-preferences", 0)
        val key = "${pc.pcId}:muted"
        var revoked = false
        try {
            rule.activity.setContent {
                HaloTheme {
                    ComputerCard(pc, false, onMute = { notifications.edit().putBoolean(key, it).apply() },
                        onRevoke = { revoked = true })
                }
            }
            rule.onNodeWithContentDescription("静音").performClick()
            rule.onNodeWithContentDescription("恢复提醒").performClick()
            rule.onNodeWithContentDescription("静音").assertIsDisplayed()
            rule.onNodeWithText("撤销连接").assertDoesNotExist()
            rule.onNodeWithText(pc.name).performClick()
            rule.onNodeWithText("撤销连接").performClick()
            rule.runOnIdle { org.junit.Assert.assertFalse(revoked) }
            rule.onNodeWithText("撤销").performClick()
            rule.runOnIdle { org.junit.Assert.assertTrue(revoked) }
        } finally {
            notifications.edit().remove(key).apply()
        }
    }

    @Test fun largeEnglishDarkLayoutKeepsControlsVisible() {
        UiLanguage.mode = "en-US"
        val pc = pc("desktop", "Design workstation upstairs", true)
        rule.activity.setContent {
            val config = Configuration(LocalConfiguration.current).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
            }
            CompositionLocalProvider(LocalConfiguration provides config, LocalDensity provides Density(LocalDensity.current.density, 1.5f)) {
                HaloTheme { CompanionContent(repository, CompanionState(computers = listOf(pc), loaded = true), null) {} }
            }
        }
        rule.onNodeWithContentDescription("Devices").performClick()
        rule.onNodeWithContentDescription("Mute").assertIsDisplayed()
        rule.onNodeWithContentDescription("Connect a computer").assertIsDisplayed()
        capture("halo-dark")
        rule.onNodeWithText(pc.name).performClick()
        rule.onNodeWithText("Revoke connection").performScrollTo().assertIsDisplayed()
    }
}

package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class MakeChatLaunchAndNavTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForTag(tag: String, timeoutMs: Long = 10_000L) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()) {
            if (System.currentTimeMillis() > deadline) {
                throw AssertionError("Timed out waiting for tag '$tag'. Tree:\n${composeRule.onRoot().printToString()}")
            }
            ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS)
            composeRule.waitForIdle()
            Thread.sleep(50)
        }
    }

    @Test
    fun `launch activity, verify phone login and local workspace, navigate tabs, and send message`() {
        // Advance past the 850ms splash screen for the Welcome CTA
        ShadowLooper.idleMainLooper(1_000, TimeUnit.MILLISECONDS)
        waitForTag("welcome_phone_button")

        composeRule.onNodeWithTag("welcome_phone_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Verify Phone Login shows Bangladesh +880 by default and return to Welcome
        composeRule.onAllNodesWithText("+880", substring = true).onFirst().assertIsDisplayed()
        composeRule.onNodeWithTag("phone_login_back").performClick()
        composeRule.waitForIdle()

        // Enter Local Workspace -> complete Profile Setup
        composeRule.onNodeWithTag("enter_local_workspace_button").performScrollTo().performClick()
        waitForTag("profile_setup_finish_button")

        composeRule.onNodeWithTag("profile_setup_name_input").performScrollTo().performTextInput("Tariq Hasan")
        composeRule.onNodeWithTag("profile_setup_finish_button").performScrollTo().performClick()

        // Wait for Home screen & seeded Room chats
        waitForTag("nav_tab_chats")
        waitForTag("chat_row_chat_elena")

        // Navigate across all 5 tabs
        composeRule.onNodeWithTag("nav_tab_updates").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_communities").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_calls").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_chats").performClick()
        composeRule.waitForIdle()

        // Open Elena Vance chat and send a message stored locally in Room
        composeRule.onNodeWithTag("chat_row_chat_elena").performClick()
        waitForTag("chat_message_input")

        composeRule.onNodeWithTag("chat_message_input").performTextInput("Release check message")
        composeRule.onNodeWithTag("send_message_button").performClick()
        val msgDeadline = System.currentTimeMillis() + 5_000L
        while (System.currentTimeMillis() < msgDeadline) {
            ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS)
            composeRule.waitForIdle()
            val found = runCatching {
                composeRule.onNodeWithText("Release check message").assertIsDisplayed()
                true
            }.getOrDefault(false)
            if (found) break
            Thread.sleep(50)
        }
        composeRule.onNodeWithText("Release check message").assertIsDisplayed()
    }
}

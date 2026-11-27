package com.example

import android.content.Context
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.CalculatorScreen
import com.example.ui.CalculatorViewModel
import com.example.ui.theme.KalkulatorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name matches Aleksandrov kalkulator`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Aleksandrov kalkulator", appName)
    }

    @Test
    fun `basic calculation updates display and records history`() {
        val viewModel = CalculatorViewModel()
        composeTestRule.setContent {
            KalkulatorTheme(darkTheme = false) {
                CalculatorScreen(viewModel = viewModel)
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("key_7").performClick()
        composeTestRule.onNodeWithTag("key_plus").performClick()
        composeTestRule.onNodeWithTag("key_5").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("display_expression").assertTextEquals("7+5")
        composeTestRule.onNodeWithTag("display_preview").assertTextEquals("= 12")

        composeTestRule.onNodeWithTag("key_equals").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("display_expression").assertTextEquals("12")
        assertEquals(1, viewModel.uiState.value.history.size)
        assertEquals("7+5", viewModel.uiState.value.history.first().expression)
    }
}

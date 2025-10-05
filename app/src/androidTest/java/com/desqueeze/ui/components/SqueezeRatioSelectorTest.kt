package com.desqueeze.ui.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.desqueeze.domain.model.SqueezeRatio
import com.desqueeze.ui.theme.DesqueezeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SqueezeRatioSelectorTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun squeezeRatioSelector_displaysAllPresetRatios() {
        composeTestRule.setContent {
            DesqueezeTheme {
                SqueezeRatioSelector(
                    selectedRatio = SqueezeRatio.RATIO_1_33,
                    onRatioSelected = {},
                    customRatio = 1.5f,
                    onCustomRatioChanged = {}
                )
            }
        }

        // Check that all preset ratios are displayed
        composeTestRule.onNodeWithText("1.33x").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.5x").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.8x").assertIsDisplayed()
        composeTestRule.onNodeWithText("2.0x").assertIsDisplayed()
        composeTestRule.onNodeWithText("Custom").assertIsDisplayed()
    }

    @Test
    fun squeezeRatioSelector_showsDescriptions() {
        composeTestRule.setContent {
            DesqueezeTheme {
                SqueezeRatioSelector(
                    selectedRatio = SqueezeRatio.RATIO_1_33,
                    onRatioSelected = {},
                    customRatio = 1.5f,
                    onCustomRatioChanged = {}
                )
            }
        }

        // Check that descriptions are displayed
        composeTestRule.onNodeWithText("4:3 → 16:9").assertExists()
        composeTestRule.onNodeWithText("3:2 → 2.35:1").assertExists()
        composeTestRule.onNodeWithText("16:9 → 2.8:1").assertExists()
        composeTestRule.onNodeWithText("1:1 → 2:1").assertExists()
    }

    @Test
    fun squeezeRatioSelector_selectingCustomShowsSlider() {
        var selectedRatio = SqueezeRatio.RATIO_1_33

        composeTestRule.setContent {
            DesqueezeTheme {
                SqueezeRatioSelector(
                    selectedRatio = selectedRatio,
                    onRatioSelected = { selectedRatio = it },
                    customRatio = 1.5f,
                    onCustomRatioChanged = {}
                )
            }
        }

        // Initially, slider should not be visible
        composeTestRule.onNodeWithText("Custom Ratio").assertDoesNotExist()

        // Click on Custom
        composeTestRule.onNodeWithText("Custom").performClick()

        // Now update the UI with Custom selected
        composeTestRule.setContent {
            DesqueezeTheme {
                SqueezeRatioSelector(
                    selectedRatio = SqueezeRatio.CUSTOM,
                    onRatioSelected = {},
                    customRatio = 1.5f,
                    onCustomRatioChanged = {}
                )
            }
        }

        // Slider should now be visible
        composeTestRule.onNodeWithText("Custom Ratio").assertIsDisplayed()
        composeTestRule.onNodeWithText("1.50x").assertIsDisplayed()
    }

    @Test
    fun squeezeRatioSelector_clickingRatioCallsCallback() {
        var callbackCalled = false
        var selectedRatio: SqueezeRatio? = null

        composeTestRule.setContent {
            DesqueezeTheme {
                SqueezeRatioSelector(
                    selectedRatio = SqueezeRatio.RATIO_1_33,
                    onRatioSelected = {
                        callbackCalled = true
                        selectedRatio = it
                    },
                    customRatio = 1.5f,
                    onCustomRatioChanged = {}
                )
            }
        }

        composeTestRule.onNodeWithText("1.5x").performClick()

        assert(callbackCalled)
        assert(selectedRatio == SqueezeRatio.RATIO_1_5)
    }

    @Test
    fun squeezeRatioSelector_customSliderShowsCorrectRange() {
        composeTestRule.setContent {
            DesqueezeTheme {
                SqueezeRatioSelector(
                    selectedRatio = SqueezeRatio.CUSTOM,
                    onRatioSelected = {},
                    customRatio = 2.0f,
                    onCustomRatioChanged = {}
                )
            }
        }

        // Check that the slider shows the correct range
        composeTestRule.onNodeWithText("1.0x").assertIsDisplayed()
        composeTestRule.onNodeWithText("3.0x").assertIsDisplayed()
        composeTestRule.onNodeWithText("2.00x").assertIsDisplayed() // Current value
    }
}
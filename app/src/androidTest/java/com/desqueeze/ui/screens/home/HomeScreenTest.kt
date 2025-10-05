package com.desqueeze.ui.screens.home

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.desqueeze.domain.model.Media
import com.desqueeze.domain.model.MediaType
import com.desqueeze.ui.theme.DesqueezeTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date
import android.net.Uri

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_displaysTitle() {
        composeTestRule.setContent {
            DesqueezeTheme {
                HomeScreen(
                    onNavigateToProcessing = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Desqueeze")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_showsSettingsButton() {
        composeTestRule.setContent {
            DesqueezeTheme {
                HomeScreen(
                    onNavigateToProcessing = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Settings")
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun homeScreen_showsAddMediaFab() {
        composeTestRule.setContent {
            DesqueezeTheme {
                HomeScreen(
                    onNavigateToProcessing = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Select Media")
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun homeScreen_clickingSettingsNavigates() {
        var settingsClicked = false

        composeTestRule.setContent {
            DesqueezeTheme {
                HomeScreen(
                    onNavigateToProcessing = {},
                    onNavigateToSettings = { settingsClicked = true }
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Settings")
            .performClick()

        assert(settingsClicked)
    }

    @Test
    fun homeScreen_showsEmptyStateWhenNoMedia() {
        composeTestRule.setContent {
            DesqueezeTheme {
                HomeScreen(
                    onNavigateToProcessing = {},
                    onNavigateToSettings = {}
                )
            }
        }

        // The empty state should be shown by default
        composeTestRule
            .onNodeWithText("No media files found", substring = true)
            .assertExists()
    }
}
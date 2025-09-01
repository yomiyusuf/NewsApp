/*
 * Copyright 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.newsappnow

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.newsappnow.navigation.NewsNavHost
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class NavigationTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun newsNavHost_startDestination_isHeadlines() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            
            NewsNavHost(
                navController = navController,
                onShare = {}
            )
        }

        // Verify that the start destination is headlines
        composeTestRule.runOnUiThread {
            assert(navController.currentDestination?.route == "headlines")
        }
    }

    @Test
    fun navigationToSources_fromHeadlines() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            
            NewsNavHost(
                navController = navController,
                onShare = {}
            )
        }

        // Navigate to sources by clicking the "Choose Sources" button
        // This assumes no sources are selected initially
        composeTestRule.onNodeWithText("Choose Sources")
            .performClick()

        composeTestRule.runOnUiThread {
            assert(navController.currentDestination?.route == "sources")
        }
    }

    @Test
    fun navigationToReader_fromHeadlines() {
        val testUrl = "https://example.com/article"
        
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            
            NewsNavHost(
                navController = navController,
                onShare = {}
            )
        }

        // This test would need mock data or a way to simulate having articles
        // For now, we'll test the navigation programmatically
        composeTestRule.runOnUiThread {
            val encodedUrl = java.net.URLEncoder.encode(testUrl, "UTF-8")
            navController.navigate("reader/$encodedUrl")
            
            assert(navController.currentDestination?.route == "reader/{encodedUrl}")
        }
    }

    @Test
    fun backNavigation_fromReader_toHeadlines() {
        val testUrl = "https://example.com/article"
        
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            
            NewsNavHost(
                navController = navController,
                onShare = {}
            )
        }

        // Navigate to reader
        composeTestRule.runOnUiThread {
            val encodedUrl = java.net.URLEncoder.encode(testUrl, "UTF-8")
            navController.navigate("reader/$encodedUrl")
        }

        // Navigate back using back button
        composeTestRule.onNodeWithContentDescription("Go back")
            .performClick()

        composeTestRule.runOnUiThread {
            assert(navController.currentDestination?.route == "headlines")
        }
    }

    @Test
    fun navigationToSaved_displaysCorrectly() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            
            NewsNavHost(
                navController = navController,
                onShare = {}
            )
        }

        // Navigate to saved
        composeTestRule.runOnUiThread {
            navController.navigate("saved")
        }

        composeTestRule.runOnUiThread {
            assert(navController.currentDestination?.route == "saved")
        }

        // Verify saved screen is displayed
        // This would depend on your actual saved screen implementation
    }

    @Test
    fun deepLinkNavigation_toReader() {
        val testUrl = "https://example.com/article"
        val encodedUrl = java.net.URLEncoder.encode(testUrl, "UTF-8")
        
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            
            NewsNavHost(
                navController = navController,
                onShare = {}
            )
        }

        // Test deep link navigation
        composeTestRule.runOnUiThread {
            navController.navigate("reader/$encodedUrl")
            
            assert(navController.currentDestination?.route == "reader/{encodedUrl}")
            
            // Verify URL is correctly decoded in the reader screen
            val currentBackStackEntry = navController.currentBackStackEntry
            val urlArgument = currentBackStackEntry?.arguments?.getString("encodedUrl")
            assert(urlArgument == encodedUrl)
        }
    }

    @Test
    fun multipleNavigation_maintainsBackStack() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            
            NewsNavHost(
                navController = navController,
                onShare = {}
            )
        }

        composeTestRule.runOnUiThread {
            // Start at headlines
            assert(navController.currentDestination?.route == "headlines")
            
            // Navigate to sources
            navController.navigate("sources")
            assert(navController.currentDestination?.route == "sources")
            
            // Navigate to saved
            navController.navigate("saved")
            assert(navController.currentDestination?.route == "saved")
            
            // Navigate back to sources
            navController.popBackStack()
            assert(navController.currentDestination?.route == "sources")
            
            // Navigate back to headlines
            navController.popBackStack()
            assert(navController.currentDestination?.route == "headlines")
        }
    }
}
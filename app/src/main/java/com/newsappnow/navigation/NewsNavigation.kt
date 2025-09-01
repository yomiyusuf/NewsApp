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

package com.newsappnow.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.newsappnow.feature.headlines.HeadlinesScreen
import com.newsappnow.feature.headlines.ReaderScreen
import com.newsappnow.feature.saved.SavedScreen
import com.newsappnow.feature.sources.SourcesScreen
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@Composable
fun NewsNavHost(
    navController: NavHostController,
    onShare: (String) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = "headlines"
    ) {
        composable("headlines") {
            HeadlinesScreen(
                onArticleClick = { url ->
                    val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
                    navController.navigate("reader/$encodedUrl")
                },
                onNavigateToSources = {
                    navController.navigate("sources")
                }
            )
        }
        
        composable("sources") {
            SourcesScreen()
        }
        
        composable("saved") {
            SavedScreen(
                onArticleClick = { url ->
                    val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.toString())
                    navController.navigate("reader/$encodedUrl")
                }
            )
        }
        
        composable("reader/{encodedUrl}") { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("encodedUrl") ?: ""
            val url = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())
            
            ReaderScreen(
                url = url,
                onBackClick = { navController.popBackStack() },
                onShare = onShare
            )
        }
    }
}
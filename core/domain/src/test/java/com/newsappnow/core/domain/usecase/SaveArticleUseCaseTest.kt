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

package com.newsappnow.core.domain.usecase

import com.newsappnow.core.model.common.test.MainDispatcherRule
import com.newsappnow.core.model.common.test.TestData
import com.newsappnow.core.data.repository.SavedRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class SaveArticleUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val savedRepository = mockk<SavedRepository>()
    private val useCase = SaveArticleUseCase(savedRepository)

    @Test
    fun `should call repository saveArticle`() = runTest {
        val article = TestData.createArticle()
        coEvery { savedRepository.saveArticle(article) } returns Unit

        useCase(article)

        coVerify { savedRepository.saveArticle(article) }
    }

    @Test
    fun `should handle repository exceptions`() = runTest {
        val article = TestData.createArticle()
        val exception = Exception("Database error")
        coEvery { savedRepository.saveArticle(article) } throws exception

        try {
            useCase(article)
        } catch (e: Exception) {
            // Expected to propagate exception
        }

        coVerify { savedRepository.saveArticle(article) }
    }

    @Test
    fun `should save article with all properties`() = runTest {
        val article = TestData.createArticle(
            url = "https://example.com/special",
            title = "Special Article",
            author = "Special Author",
            isSaved = false
        )
        
        coEvery { savedRepository.saveArticle(article) } returns Unit

        useCase(article)

        coVerify { savedRepository.saveArticle(article) }
    }
}
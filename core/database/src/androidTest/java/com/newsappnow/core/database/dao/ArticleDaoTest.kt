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

package com.newsappnow.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.newsappnow.core.database.NewsDatabase
import com.newsappnow.core.database.entity.ArticleEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {

    private lateinit var database: NewsDatabase
    private lateinit var articleDao: ArticleDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            NewsDatabase::class.java
        ).allowMainThreadQueries().build()
        
        articleDao = database.articleDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun insertArticle_and_getById() = runTest {
        val article = createTestArticle("https://example.com/1", "Test Article 1")
        
        articleDao.insertOrReplace(article)
        
        articleDao.getAllSaved().test {
            val articles = awaitItem()
            assertEquals(1, articles.size)
            assertEquals(article.url, articles[0].url)
            assertEquals(article.title, articles[0].title)
        }
    }

    @Test
    fun insertMultipleArticles() = runTest {
        val articles = listOf(
            createTestArticle("https://example.com/1", "Article 1"),
            createTestArticle("https://example.com/2", "Article 2"),
            createTestArticle("https://example.com/3", "Article 3")
        )
        
        // Insert each article individually since DAO doesn't have batch insert
        articles.forEach { articleDao.insertOrReplace(it) }
        
        articleDao.getAllSaved().test {
            val savedArticles = awaitItem()
            assertEquals(3, savedArticles.size)
        }
    }

    @Test
    fun checkArticleExists() = runTest {
        val article = createTestArticle("https://example.com/1", "Test Article")
        
        articleDao.insertOrReplace(article)
        
        articleDao.exists("https://example.com/1").test {
            val exists = awaitItem()
            assertTrue(exists)
        }
        
        articleDao.exists("https://nonexistent.com").test {
            val exists = awaitItem()
            assertFalse(exists)
        }
    }

    @Test
    fun getSavedArticles_onlySavedOnes() = runTest {
        // Insert articles into saved_articles table
        val savedArticle1 = createTestArticle("https://example.com/1", "Article 1")
        val savedArticle2 = createTestArticle("https://example.com/3", "Article 3")
        
        articleDao.insertOrReplace(savedArticle1)
        articleDao.insertOrReplace(savedArticle2)
        
        articleDao.getAllSaved().test {
            val savedArticles = awaitItem()
            assertEquals(2, savedArticles.size)
            // All articles in saved_articles table are considered saved by definition
        }
    }

    @Test
    fun updateArticle() = runTest {
        val article = createTestArticle("https://example.com/1", "Original Title")
        articleDao.insertOrReplace(article)
        
        val updatedArticle = article.copy(title = "Updated Title")
        articleDao.insertOrReplace(updatedArticle)
        
        articleDao.getAllSaved().test {
            val articles = awaitItem()
            assertEquals(1, articles.size)
            assertEquals("Updated Title", articles[0].title)
        }
    }

    @Test
    fun deleteArticle() = runTest {
        val article = createTestArticle("https://example.com/1", "Test Article")
        articleDao.insertOrReplace(article)
        
        articleDao.deleteByUrl(article.url)
        
        articleDao.getAllSaved().test {
            val articles = awaitItem()
            assertTrue(articles.isEmpty())
        }
    }

    @Test
    fun insertArticle_duplicateUrl_shouldReplace() = runTest {
        val article1 = createTestArticle("https://example.com/1", "Title 1")
        val article2 = createTestArticle("https://example.com/1", "Title 2")
        
        articleDao.insertOrReplace(article1)
        articleDao.insertOrReplace(article2)
        
        articleDao.getAllSaved().test {
            val articles = awaitItem()
            assertEquals(1, articles.size)
            assertEquals("Title 2", articles[0].title)
        }
    }

    @Test
    fun deleteAllArticles() = runTest {
        val articles = listOf(
            createTestArticle("https://example.com/1", "Article 1"),
            createTestArticle("https://example.com/2", "Article 2")
        )
        
        articles.forEach { articleDao.insertOrReplace(it) }
        
        articleDao.deleteAll()
        
        articleDao.getAllSaved().test {
            val savedArticles = awaitItem()
            assertTrue(savedArticles.isEmpty())
        }
    }

    @Test
    fun getSavedArticles_emptyWhenNoneExist() = runTest {
        articleDao.getAllSaved().test {
            val savedArticles = awaitItem()
            assertTrue(savedArticles.isEmpty())
        }
    }

    private fun createTestArticle(
        url: String,
        title: String,
        sourceName: String = "Test Source"
    ) = ArticleEntity(
        url = url,
        title = title,
        description = "Test description",
        author = "Test Author",
        sourceName = sourceName,
        thumbnailUrl = "https://example.com/image.jpg",
        publishedAt = Instant.now().epochSecond
    )
}
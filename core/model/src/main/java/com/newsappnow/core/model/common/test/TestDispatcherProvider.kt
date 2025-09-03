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

package com.newsappnow.core.model.common.test

import com.newsappnow.core.model.common.DefaultDispatcher
import com.newsappnow.core.model.common.IoDispatcher
import com.newsappnow.core.model.common.MainDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/**
 * Test dispatcher provider that uses TestDispatchers for consistent testing
 */
class TestDispatcherProvider(
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) {
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = testDispatcher
    
    @MainDispatcher
    fun provideMainDispatcher(): CoroutineDispatcher = testDispatcher
    
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = testDispatcher
}
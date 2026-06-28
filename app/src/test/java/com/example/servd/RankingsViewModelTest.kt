package com.example.servd

import com.example.servd.data.RankEntry
import com.example.servd.data.ServdRepository
import com.example.servd.ui.rankings.RankingsUiState
import com.example.servd.ui.rankings.RankingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RankingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private fun entry(username: String) = RankEntry(username = username, full_name = username.uppercase())

    /** Fake repo: a refresh fills the in-memory cache flow, exactly like Room would. */
    private class FakeServdRepository(
        private val data: List<RankEntry>,
        private val failRefresh: Boolean = false
    ) : ServdRepository {
        private val cache = MutableStateFlow<List<RankEntry>>(emptyList())
        override fun observeLeaderboard(): Flow<List<RankEntry>> = cache
        override suspend fun refreshLeaderboard(scope: String, limit: Int) {
            if (failRefresh) throw RuntimeException("network down")
            cache.value = data
        }
        override suspend fun getStaff(username: String): RankEntry = data.first { it.username == username }
    }

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `refresh populates cache and emits Success`() = runTest(dispatcher) {
        val data = listOf(entry("marc"), entry("sofia"))
        val vm = RankingsViewModel(FakeServdRepository(data))

        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state is RankingsUiState.Success)
        assertEquals(data, (state as RankingsUiState.Success).entries)
    }

    @Test
    fun `refresh failure with empty cache emits Error`() = runTest(dispatcher) {
        val vm = RankingsViewModel(FakeServdRepository(emptyList(), failRefresh = true))

        advanceUntilIdle()

        assertTrue(vm.uiState.value is RankingsUiState.Error)
    }
}

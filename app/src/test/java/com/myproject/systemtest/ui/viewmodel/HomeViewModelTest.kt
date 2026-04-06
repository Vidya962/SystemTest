package com.myproject.systemtest.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.myproject.systemtest.data.model.User
import com.myproject.systemtest.domain.repository.UserRepository
import com.myproject.systemtest.ui.state.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: UserRepository
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        repository = mock()
        viewModel = HomeViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fetchUsers_emitsSuccess_whenRepositoryReturnsData() = runTest {
        whenever(repository.getUsers(forceRefresh = true)).thenReturn(
            Result.success(
                listOf(
                    User(1, "Leanne Graham", "Bret", "leanne@example.com", "1-770-736-8031", false)
                )
            )
        )

        viewModel.fetchUsers(forceRefresh = true)
        dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Success)
    }

    @Test
    fun search_emitsError_whenNoDataMatches() = runTest {
        whenever(repository.getUsers(forceRefresh = true)).thenReturn(
            Result.success(
                listOf(
                    User(1, "Leanne Graham", "Bret", "leanne@example.com", "1-770-736-8031", false)
                )
            )
        )

        viewModel.fetchUsers(forceRefresh = true)
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.search("xyz_not_found")

        val state = viewModel.uiState.value
        assertTrue(state is UiState.Error)
    }
}

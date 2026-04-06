package com.myproject.systemtest.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myproject.systemtest.data.model.User
import com.myproject.systemtest.domain.repository.UserRepository
import com.myproject.systemtest.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableLiveData<UiState<List<User>>>()
    val uiState: LiveData<UiState<List<User>>> = _uiState

    private var allUsers: List<User> = emptyList()
    private var currentPage = 1
    private val pageSize = 4

    fun fetchUsers(forceRefresh: Boolean = false) {
        if (allUsers.isNotEmpty() && !forceRefresh) {
            emitCurrentPage()
            return
        }

        _uiState.value = UiState.Loading

        viewModelScope.launch {
            val result = repository.getUsers(forceRefresh = forceRefresh)
            if (result.isSuccess) {
                allUsers = result.getOrDefault(emptyList())
                currentPage = 1
                emitCurrentPage()
            } else {
                _uiState.value = UiState.Error(mapError(result.exceptionOrNull()))
            }
        }
    }

    fun search(query: String) {
        currentPage = 1
        val filtered = filterUsers(query)

        if (filtered.isEmpty()) {
            _uiState.value = UiState.Error("No users found")
            return
        }

        _uiState.value = UiState.Success(filtered.take(pageSize))
    }

    fun loadNextPage(query: String = "") {
        val source = filterUsers(query)
        val nextPage = currentPage + 1
        val nextItems = source.take(nextPage * pageSize)
        if (nextItems.size > source.take(currentPage * pageSize).size) {
            currentPage = nextPage
            _uiState.value = UiState.Success(nextItems)
        }
    }

    fun toggleFavorite(userId: Int) {
        val target = allUsers.firstOrNull { it.id == userId } ?: return
        val newState = !target.isFavorite

        viewModelScope.launch {
            repository.toggleFavorite(userId, newState)
            allUsers = allUsers.map {
                if (it.id == userId) it.copy(isFavorite = newState) else it
            }
            emitCurrentPage()
        }
    }

    fun markAsViewed(userId: Int) {
        viewModelScope.launch {
            repository.markAsViewed(userId)
        }
    }

    private fun emitCurrentPage() {
        if (allUsers.isEmpty()) {
            _uiState.value = UiState.Error("No users found")
        } else {
            _uiState.value = UiState.Success(allUsers.take(currentPage * pageSize))
        }
    }

    private fun filterUsers(query: String): List<User> {
        return if (query.isBlank()) {
            allUsers
        } else {
            allUsers.filter {
                it.name.contains(query, true) ||
                    it.email.contains(query, true)
            }
        }
    }

    private fun mapError(throwable: Throwable?): String {
        return when (throwable) {
            is SocketTimeoutException -> "Request timed out. Please retry."
            is IOException -> "No internet connection. Please check and retry."
            else -> "Something went wrong. Please try again."
        }
    }
}

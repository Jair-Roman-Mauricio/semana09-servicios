package com.roman.semana09_servicios.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roman.semana09_servicios.data.model.User
import com.roman.semana09_servicios.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UserUiState {
    object loading : UserUiState()
    data class Success(val users: List<User>) : UserUiState()
    data class Error(val message: String) : UserUiState()
}

class UserViewModel : ViewModel() {

    private val repository = UserRepository()
    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.loading)
    val uiState: StateFlow<UserUiState> = _uiState

    // Estado para el texto de búsqueda
    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText

    // Lista original de usuarios
    private var allUsers: List<User> = emptyList()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UserUiState.loading

            try {
                allUsers = repository.getUsers()
                filterUsers()
            } catch (e: Exception) {
                _uiState.value = UserUiState.Error(
                    e.message ?: "Error desconocido al cargar usuarios"
                )
            }
        }
    }

    // Función para actualizar el texto de búsqueda
    fun onSearchTextChange(text: String) {
        _searchText.value = text
        filterUsers()
    }

    // Función para filtrar usuarios según el texto de búsqueda
    private fun filterUsers() {
        val query = _searchText.value.trim().lowercase()

        if (query.isEmpty()) {
            _uiState.value = UserUiState.Success(allUsers)
            return
        }

        val filteredUsers = allUsers.filter { user ->
            user.name.lowercase().contains(query) ||
                    user.username.lowercase().contains(query) ||
                    user.email.lowercase().contains(query) ||
                    user.company.name.lowercase().contains(query)
        }

        _uiState.value = UserUiState.Success(filteredUsers)
    }
}
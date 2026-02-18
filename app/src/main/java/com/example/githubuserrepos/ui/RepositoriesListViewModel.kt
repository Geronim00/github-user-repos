package com.example.githubuserrepos.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.githubuserrepos.data.model.Repo
import com.example.githubuserrepos.data.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepositoriesListViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _state = MutableStateFlow<RepositoriesState>(RepositoriesState.Loading)
    val state: StateFlow<RepositoriesState> = _state.asStateFlow()

    sealed class RepositoriesState {
        object Loading : RepositoriesState()
        data class Loaded(val repos: List<Repo>) : RepositoriesState()
        object Empty : RepositoriesState()
        data class Error(val message: String) : RepositoriesState()
    }

    init {
        loadRepositories()
    }

    fun loadRepositories() {
        viewModelScope.launch {
            _state.value = RepositoriesState.Loading
            try {
                val repos = repository.getRepositories()
                _state.value = if (repos.isEmpty()) {
                    RepositoriesState.Empty
                } else {
                    RepositoriesState.Loaded(repos)
                }
            } catch (e: Exception) {
                _state.value = RepositoriesState.Error(
                    e.message ?: "Unknown error occurred"
                )
            }
        }
    }
}
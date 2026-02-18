package com.example.githubuserrepos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.githubuserrepos.data.model.RepoDetails
import com.example.githubuserrepos.data.repository.AppRepository
import com.example.githubuserrepos.utils.NetworkUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepositoryInfoViewModel @Inject constructor(
    private val repository: AppRepository,
    savedStateHandle: SavedStateHandle,
    private val application: Application
) : AndroidViewModel(application) {

    private val _state = MutableStateFlow<RepositoryState?>(null)
    val state: StateFlow<RepositoryState?> = _state.asStateFlow()

    sealed class RepositoryState {
        object Loading : RepositoryState()
        data class Error(val message: String) : RepositoryState()
        data class Loaded(
            val githubRepo: RepoDetails,
            val readmeState: ReadmeState
        ) : RepositoryState()

        data class Success(
            val githubRepo: RepoDetails,
            val readmeContent: String?
        ) : RepositoryState()
    }

    sealed class ReadmeState {
        object Loading : ReadmeState()
        object Empty : ReadmeState()
        data class Error(val message: String) : ReadmeState()
        data class Loaded(val markdown: String) : ReadmeState()
    }

    fun loadRepository(repoId: String) {
        viewModelScope.launch {
            _state.value = RepositoryState.Loading

            // Check internet connection
            if (!NetworkUtils.isNetworkAvailable(application)) {
                _state.value = RepositoryState.Error(
                    "No internet connection. Please check your network."
                )
                return@launch
            }

            try {
                // Load repository details
                val repo = repository.getRepository(repoId)

                // Set initial state with loading README
                _state.value = RepositoryState.Loaded(
                    githubRepo = repo,
                    readmeState = ReadmeState.Loading
                )

                // Load README
                try {
                    val (owner, name) = repoId.split("/")
                    val readme = repository.getRepositoryReadme(owner, name)

                    if (readme != null) {
                        android.util.Log.d(
                            "RepositoryInfoVM",
                            "README loaded, length: ${readme.length}"
                        )
                        _state.value = RepositoryState.Success(repo, readme)
                    } else {
                        android.util.Log.d("RepositoryInfoVM", "README not found")
                        _state.value = RepositoryState.Success(repo, "# No README found")
                    }
                } catch (e: Exception) {
                    _state.value = RepositoryState.Loaded(
                        githubRepo = repo,
                        readmeState = ReadmeState.Error(
                            e.message ?: "Failed to load README"
                        )
                    )
                }
            } catch (e: Exception) {
                _state.value = RepositoryState.Error(
                    e.message ?: "Failed to load repository"
                )
            }
        }
    }
}
package com.example.githubuserrepos.data.repository

import com.example.githubuserrepos.data.model.Repo
import com.example.githubuserrepos.data.model.RepoDetails
import com.example.githubuserrepos.data.storage.KeyValueStorage
import com.example.githubuserrepos.network.GitHubApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    private val apiService: GitHubApiService,
    private val keyValueStorage: KeyValueStorage
) {
    val isUserLoggedIn: Boolean
        get() = !keyValueStorage.authToken.isNullOrEmpty()

    suspend fun getRepositories(): List<Repo> {
        val token = keyValueStorage.authToken ?: throw IllegalStateException("Not authorized")
        return apiService.getUserRepositories("token $token")
    }

    suspend fun getRepository(repoId: String): RepoDetails {
        // repoId contains the owner and the repo name separated by a slash
        val token = keyValueStorage.authToken ?: throw IllegalStateException("Not authorized")
        val (owner, repoName) = repoId.split("/")
        return apiService.getRepository("token $token", owner, repoName)
    }

    suspend fun getRepositoryReadme(ownerName: String, repositoryName: String): String? {
        val token = keyValueStorage.authToken ?: throw IllegalStateException("Not authorized")
        return try {
            val response = apiService.getRepositoryReadme(
                token = "token $token",
                owner = ownerName,
                repoName = repositoryName
            )

            if (response.isNotBlank()) {
                response
            } else {
                android.util.Log.e("AppRepository", "Failed to load README: empty response")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("AppRepository", "Error getting repository readme", e)
            null
        }
    }

    suspend fun signIn(token: String): Boolean {
        try {
            apiService.getUserRepositories("token $token")
            keyValueStorage.authToken = token
            return true
        } catch (e: Exception) {
            throw Exception("Invalid token")
        }
    }

    fun signOut() {
        keyValueStorage.clearAuthToken()
    }
}
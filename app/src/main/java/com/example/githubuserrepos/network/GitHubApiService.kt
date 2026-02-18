package com.example.githubuserrepos.network

import com.example.githubuserrepos.data.model.Repo
import com.example.githubuserrepos.data.model.RepoDetails
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubApiService {
    // Get user repositories
    @GET("user/repos")
    suspend fun getUserRepositories(
        @Header("Authorization") token: String,
        @Query("per_page") perPage: Int = 10
    ): List<Repo>

    // Get repository details
    @GET("repos/{owner}/{repo}")
    suspend fun getRepository(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repoName: String
    ): RepoDetails

    @GET("repos/{owner}/{repo}/readme")
    @Headers("Accept: application/vnd.github.v3.raw")
    suspend fun getRepositoryReadme(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repoName: String
    ): String
}
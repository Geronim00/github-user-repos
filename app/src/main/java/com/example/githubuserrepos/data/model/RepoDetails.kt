package com.example.githubuserrepos.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RepoDetails(
    val id: Long,
    val name: String,
    @SerialName("full_name") val fullName: String,
    val description: String?,
    @SerialName("html_url") val htmlUrl: String,
    @SerialName("stargazers_count") val stargazersCount: Int,
    @SerialName("forks_count") val forksCount: Int,
    @SerialName("watchers_count") val watchersCount: Int,
    val license: License?,
    val owner: Owner,
    @SerialName("default_branch") val defaultBranch: String
) {
    @Serializable
    data class License(
        val name: String?
    )

    @Serializable
    data class Owner(
        val login: String,
        @SerialName("avatar_url") val avatarUrl: String?
    )
}
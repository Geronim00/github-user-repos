package com.example.githubuserrepos.ui.repositories

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.githubuserrepos.data.model.Repo
import com.example.githubuserrepos.databinding.ItemRepositoryBinding

class RepositoriesAdapter(
    private val onItemClick: (String) -> Unit
) : ListAdapter<Repo, RepositoriesAdapter.RepoViewHolder>(RepoDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RepoViewHolder {
        val binding = ItemRepositoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RepoViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: RepoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class RepoViewHolder(
        private val binding: ItemRepositoryBinding,
        private val onItemClick: (String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(repo: Repo) {
            binding.apply {
                tvRepoName.text = repo.name

                if (!repo.language.isNullOrBlank()) {
                    binding.tvLanguage.visibility = View.VISIBLE
                    binding.tvLanguage.text = repo.language
                } else {
                    binding.tvLanguage.visibility = View.GONE
                    // If language is null, set the width to 100%
                    (binding.tvRepoName.layoutParams as? ConstraintLayout.LayoutParams)?.apply {
                        matchConstraintPercentWidth = 1f
                    }
                }

                // Show description if it is not empty
                if (!repo.description.isNullOrEmpty()) {
                    tvDescription.text = repo.description
                    tvDescription.visibility = View.VISIBLE
                } else {
                    tvDescription.visibility = View.GONE
                }

                // Format numbers
                tvStars.text = formatNumber(repo.stargazersCount)
                tvForks.text = formatNumber(repo.forksCount)

                // Click listener
                root.setOnClickListener {
                    onItemClick(repo.fullName)
                }
            }
        }

        private fun formatNumber(count: Int): String {
            return when {
                count >= 1000 -> String.format("%.1fk", count / 1000.0)
                else -> count.toString()
            }
        }
    }

    class RepoDiffCallback : DiffUtil.ItemCallback<Repo>() {
        override fun areItemsTheSame(oldItem: Repo, newItem: Repo): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Repo, newItem: Repo): Boolean {
            return oldItem == newItem
        }
    }
}
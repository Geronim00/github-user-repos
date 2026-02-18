package com.example.githubuserrepos.ui.details

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.githubuserrepos.data.model.RepoDetails
import com.example.githubuserrepos.databinding.FragmentDetailInfoBinding
import com.example.githubuserrepos.ui.RepositoryInfoViewModel
import com.example.githubuserrepos.ui.RepositoryInfoViewModel.RepositoryState
import dagger.hilt.android.AndroidEntryPoint
import io.noties.markwon.Markwon
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import androidx.core.net.toUri

@AndroidEntryPoint
class DetailInfoFragment : Fragment() {

    private var _binding: FragmentDetailInfoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RepositoryInfoViewModel by viewModels()

    private lateinit var markwon: Markwon

    private var repoUrl: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get repo ID from arguments
        val repoId = arguments?.getString("repoId") ?: return

        // Initialize Markwon for rendering README
        markwon = Markwon.create(requireContext())

        setupClickListeners()
        observeState()

        // Load repository data
        viewModel.loadRepository(repoId)
    }

    private fun setupClickListeners() {
        binding.btnOpenInBrowser.setOnClickListener {
            openRepositoryInBrowser()
        }
    }

    private fun openRepositoryInBrowser() {
        repoUrl?.let { url ->
            try {
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Cannot open browser", Toast.LENGTH_SHORT).show()
            }
        } ?: run {
            Toast.makeText(requireContext(), "Repository URL not available", Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    state?.let { handleState(it) }
                }
            }
        }
    }

    private fun handleState(state: RepositoryState) {
        when (state) {
            is RepositoryState.Loading -> {
                showOverallLoading()
            }

            is RepositoryState.Error -> {
                showError(state.message)
            }

            is RepositoryState.Loaded -> {
                showRepositoryInfo(state.githubRepo)
                handleReadmeState(state.readmeState)
            }

            is RepositoryState.Success -> {
                repoUrl = state.githubRepo.htmlUrl
                showRepositoryInfo(state.githubRepo)
                if (state.readmeContent != null) {
                    showReadmeContent(state.readmeContent)
                } else {
                    showReadmeEmpty()
                }
            }
        }
    }

    private fun showOverallLoading() {
        binding.apply {
            progressOverall.visibility = View.VISIBLE
            // Hide all content views
            tvRepoName.visibility = View.GONE
            tvDescription.visibility = View.GONE
            cardStats.visibility = View.GONE
            tvLicense.visibility = View.GONE
            btnOpenInBrowser.visibility = View.GONE
            tvReadmeTitle.visibility = View.GONE
        }
    }

    private fun showError(message: String) {
        binding.apply {
            progressOverall.visibility = View.GONE

            // Hide all content views
            tvRepoName.visibility = View.GONE
            tvDescription.visibility = View.GONE
            cardStats.visibility = View.GONE
            tvLicense.visibility = View.GONE
            btnOpenInBrowser.visibility = View.GONE
            tvReadmeTitle.visibility = View.GONE

            // Show error message
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }
    }

    private fun showRepositoryInfo(repo: RepoDetails) {
        val formatter = NumberFormat.getInstance(Locale.US)

        binding.apply {
            progressOverall.visibility = View.GONE

            tvRepoName.visibility = View.VISIBLE
            tvRepoName.text = repo.fullName

            tvDescription.visibility =
                if (!repo.description.isNullOrEmpty()) View.VISIBLE else View.GONE
            tvDescription.text = repo.description ?: ""

            cardStats.visibility = View.VISIBLE
            tvStarsValue.text = formatter.format(repo.stargazersCount)
            tvForksValue.text = formatter.format(repo.forksCount)
            tvWatchersValue.text = formatter.format(repo.watchersCount)

            tvLicense.visibility = if (repo.license?.name != null) View.VISIBLE else View.GONE
            tvLicense.text = "License: ${repo.license?.name ?: ""}"

            btnOpenInBrowser.visibility = View.VISIBLE
            tvReadmeTitle.visibility = View.VISIBLE
        }
    }

    private fun handleReadmeState(readmeState: RepositoryInfoViewModel.ReadmeState) {
        when (readmeState) {
            is RepositoryInfoViewModel.ReadmeState.Loading -> {
                showReadmeLoading()
            }

            is RepositoryInfoViewModel.ReadmeState.Empty -> {
                showReadmeEmpty()
            }

            is RepositoryInfoViewModel.ReadmeState.Error -> {
                showReadmeError(readmeState.message)
            }

            is RepositoryInfoViewModel.ReadmeState.Loaded -> {
                showReadmeContent(readmeState.markdown)
            }
        }
    }

    private fun showReadmeLoading() {
        binding.apply {
            progressReadme.visibility = View.VISIBLE
            tvReadmeError.visibility = View.GONE
            tvReadmeEmpty.visibility = View.GONE
            tvReadme.visibility = View.GONE
        }
    }

    private fun showReadmeEmpty() {
        binding.apply {
            progressReadme.visibility = View.GONE
            tvReadmeError.visibility = View.GONE
            tvReadmeEmpty.visibility = View.VISIBLE
            tvReadme.visibility = View.GONE
        }
    }

    private fun showReadmeError(message: String) {
        binding.apply {
            progressReadme.visibility = View.GONE
            tvReadmeError.visibility = View.VISIBLE
            tvReadmeError.text = message
            tvReadmeEmpty.visibility = View.GONE
            tvReadme.visibility = View.GONE
        }
    }

    private fun showReadmeContent(markdown: String) {
        binding.apply {
            progressReadme.visibility = View.GONE
            tvReadmeError.visibility = View.GONE
            tvReadmeEmpty.visibility = View.GONE
            tvReadme.visibility = View.VISIBLE

            // Render markdown
            markwon.setMarkdown(tvReadme, markdown)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.example.githubuserrepos.ui.repositories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.githubuserrepos.data.model.Repo
import com.example.githubuserrepos.databinding.FragmentRepositoriesListBinding
import com.example.githubuserrepos.ui.RepositoriesListViewModel
import com.example.githubuserrepos.ui.RepositoriesListViewModel.RepositoriesState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RepositoriesListFragment : Fragment() {

    private var _binding: FragmentRepositoriesListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RepositoriesListViewModel by viewModels()

    private lateinit var adapter: RepositoriesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRepositoriesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeState()
    }

    private fun setupRecyclerView() {
        adapter = RepositoriesAdapter { repoId ->
            if (repoId.isEmpty()) {
                // Показать ошибку
                android.widget.Toast.makeText(
                    requireContext(),
                    "Repository ID is empty",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            } else {
                val action = RepositoriesListFragmentDirections
                    .actionRepositoriesListFragmentToDetailInfoFragment(repoId)
                findNavController().navigate(action)
            }
        }

        binding.rvRepositories.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@RepositoriesListFragment.adapter
            addItemDecoration(
                DividerItemDecoration(requireContext(), LinearLayoutManager.VERTICAL)
            )
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    handleState(state)
                }
            }
        }
    }

    private fun handleState(state: RepositoriesState) {
        when (state) {
            is RepositoriesState.Loading -> {
                showLoading()
            }
            is RepositoriesState.Loaded -> {
                showContent(state.repos)
            }
            is RepositoriesState.Empty -> {
                showEmpty()
            }
            is RepositoriesState.Error -> {
                showError(state.message)
            }
        }
    }

    private fun showLoading() {
        binding.apply {
            progressBar.visibility = View.VISIBLE
            rvRepositories.visibility = View.GONE
            tvEmpty.visibility = View.GONE
            tvError.visibility = View.GONE
        }
    }

    private fun showContent(repos: List<Repo>) {
        binding.apply {
            progressBar.visibility = View.GONE
            rvRepositories.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
            tvError.visibility = View.GONE
        }
        adapter.submitList(repos)
    }

    private fun showEmpty() {
        binding.apply {
            progressBar.visibility = View.GONE
            rvRepositories.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            tvError.visibility = View.GONE
        }
    }

    private fun showError(message: String) {
        binding.apply {
            progressBar.visibility = View.GONE
            rvRepositories.visibility = View.GONE
            tvEmpty.visibility = View.GONE
            tvError.visibility = View.VISIBLE
            tvError.text = message
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
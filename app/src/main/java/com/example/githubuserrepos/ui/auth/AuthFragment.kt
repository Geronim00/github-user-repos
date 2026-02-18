package com.example.githubuserrepos.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.githubuserrepos.databinding.FragmentAuthBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AuthFragment : Fragment() {
    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignIn.setOnClickListener {
            val token = binding.etToken.text.toString()
            viewModel.onSignButtonPressed(token)
        }

        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is AuthState.Idle -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.GONE
                    }

                    is AuthState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.tvError.visibility = View.GONE
                    }

                    is AuthState.InvalidInput -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvError.visibility = View.VISIBLE
                        binding.tvError.text = state.reason
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.action.collect { action ->
                when (action) {
                    is AuthAction.RouteToMain -> {
                        // Navigate to repositories list
                        findNavController().navigate(
                            AuthFragmentDirections.actionAuthFragmentToRepositoriesListFragment()
                        )
                        viewModel.clearAction()
                    }

                    is AuthAction.ShowError -> {
                        // Show error message
                        Toast.makeText(requireContext(), action.message, Toast.LENGTH_SHORT).show()
                        viewModel.clearAction()
                    }

                    null -> { /* Do nothing */ }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
package com.myproject.systemtest.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.myproject.systemtest.databinding.ActivityForgotPasswordBinding
import com.myproject.systemtest.ui.state.AuthUiState
import com.myproject.systemtest.ui.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnReset.setOnClickListener {
            authViewModel.forgotPassword(binding.etEmail.text.toString())
        }

        observeState()
    }

    private fun observeState() {
        authViewModel.uiState.observe(this) { state ->
            when (state) {
                AuthUiState.Idle -> setLoading(false)
                AuthUiState.Loading -> setLoading(true)
                is AuthUiState.Error -> {
                    setLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }

                is AuthUiState.Success -> {
                    setLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                    finish()
                }

                is AuthUiState.LoggedIn -> setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnReset.isEnabled = !loading
    }
}

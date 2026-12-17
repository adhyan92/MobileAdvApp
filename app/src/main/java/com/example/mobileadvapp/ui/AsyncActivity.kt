package com.example.mobileadvapp.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.mobileadvapp.databinding.ActivityAsyncBinding
import kotlinx.coroutines.launch

class AsyncActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAsyncBinding
    private val asyncViewModel: AsyncViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAsyncBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartProcess.setOnClickListener {
            asyncViewModel.startDataFetch()
        }
        binding.btnError.setOnClickListener {
            asyncViewModel.startDataFetch(failAt = 100)
        }
        binding.btnCancel.setOnClickListener {
            asyncViewModel.cancelDataFetch()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                asyncViewModel.uiState.collect { state ->
                    binding.progressBar.progress = state.progress
                    binding.progressBar.visibility =
                        if (state.isCancelled) android.view.View.GONE else android.view.View.VISIBLE

                    binding.tvProfile.text = "Profil Pengguna: ${state.userName ?: "-"}"
                    binding.tvStatus.text = when {
                        state.isCancelled -> "Unduhan dibatalkan oleh user"
                        state.error != null -> "Progres Unduhan: ${state.progress}%\nError: ${state.error}"
                        else -> "Progres Unduhan: ${state.progress}%"
                    }
                }
            }
        }
    }
}
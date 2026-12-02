package com.example.mobileadvapp.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.mobileadvapp.data.local.SettingPreferences
import com.example.mobileadvapp.data.local.dataStore
import com.example.mobileadvapp.databinding.ActivityImageBinding

class ImageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageBinding
    private lateinit var viewModel: SettingViewModel

    private val getImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            // Mempertahankan izin akses URI gambar secara permanen
            contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            // Simpan URI sebagai String ke DataStore
            viewModel.saveProfileImageUri(it.toString())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pref = SettingPreferences.getInstance(applicationContext.dataStore)
        viewModel = ViewModelProvider(this, ViewModelFactory(pref))[SettingViewModel::class.java]

        binding.btnSelectImage.setOnClickListener {
            getImageLauncher.launch(arrayOf("image/*"))
        }

        // Tampilkan foto yang tersimpan di DataStore
        viewModel.getProfileImageUri().observe(this) { uriString ->
            if (uriString.isNotEmpty()) {
                binding.imageView.setImageURI(Uri.parse(uriString))
            }
        }
    }
}
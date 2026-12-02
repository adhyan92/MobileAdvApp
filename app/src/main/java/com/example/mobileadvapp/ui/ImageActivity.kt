package com.example.mobileadvapp.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.mobileadvapp.data.local.SettingPreferences
import com.example.mobileadvapp.data.local.dataStore
import com.example.mobileadvapp.databinding.ActivityImageBinding

class ImageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageBinding
    private lateinit var viewModel: SettingViewModel
    private var currentImageUri: String = ""
    private var isInitialLoaded = false

    private val getImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                // Mempertahankan izin akses URI gambar secara permanen
                contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            currentImageUri = it.toString()
            binding.imageView.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pref = SettingPreferences.getInstance(applicationContext.dataStore)
        viewModel = ViewModelProvider(this, ViewModelFactory(pref))[SettingViewModel::class.java]

        // Tombol pilih foto profil dengan icon kamera
        binding.btnSelectImage.setOnClickListener {
            getImageLauncher.launch(arrayOf("image/*"))
        }

        // Memastikan input username selalu otomatis menggunakan huruf kecil
        binding.edtUsername.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val input = s?.toString() ?: ""
                val lower = input.lowercase()
                if (input != lower) {
                    val selectionStart = binding.edtUsername.selectionStart
                    binding.edtUsername.setText(lower)
                    binding.edtUsername.setSelection(selectionStart.coerceAtMost(lower.length))
                }
            }
        })

        // Ambil data profil (nama lengkap dari login, username otomatis, dll.)
        viewModel.getUserProfile().observe(this) { profile ->
            if (!isInitialLoaded) {
                isInitialLoaded = true

                val nameFromLogin = profile.name
                if (nameFromLogin.isNotEmpty()) {
                    binding.edtNamaLengkap.setText(nameFromLogin)
                }

                // Generasi username otomatis huruf kecil jika belum tersimpan
                val autoUsername = if (profile.username.isNotEmpty()) {
                    profile.username.lowercase()
                } else if (nameFromLogin.isNotEmpty()) {
                    generateUsername(nameFromLogin)
                } else {
                    ""
                }
                binding.edtUsername.setText(autoUsername)

                if (profile.bio.isNotEmpty()) {
                    binding.edtBio.setText(profile.bio)
                }
                if (profile.email.isNotEmpty()) {
                    binding.edtEmail.setText(profile.email)
                }

                if (profile.imageUri.isNotEmpty()) {
                    currentImageUri = profile.imageUri
                    try {
                        binding.imageView.setImageURI(Uri.parse(profile.imageUri))
                    } catch (_: Exception) {
                    }
                }
            }
        }

        // Simpan Profil dan langsung kembali ke Home Screen
        binding.btnSaveProfile.setOnClickListener {
            val name = binding.edtNamaLengkap.text.toString().trim()
            val username = binding.edtUsername.text.toString().trim().lowercase()
            val bio = binding.edtBio.text.toString().trim()
            val email = binding.edtEmail.text.toString().trim()

            viewModel.saveUserProfile(name, username, bio, email, currentImageUri)

            Toast.makeText(this, "Profil berhasil disimpan", Toast.LENGTH_SHORT).show()

            // Langsung kembali ke Home Screen (finish activity)
            finish()
        }
    }

    private fun generateUsername(fullName: String): String {
        return fullName.trim()
            .lowercase()
            .replace("[^a-z0-9]".toRegex(), "")
    }
}
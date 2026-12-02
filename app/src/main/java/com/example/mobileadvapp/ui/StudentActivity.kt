package com.example.mobileadvapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileadvapp.data.local.AppDatabase
import com.example.mobileadvapp.databinding.ActivityStudentBinding
import kotlinx.coroutines.launch

class StudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentBinding
    private lateinit var studentAdapter: StudentAdapter
    private lateinit var studentViewModel: StudentViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi ViewModel lewat Factory agar tidak crash saat activity dibuka
        val dao = AppDatabase.getDatabase(this).studentDao()
        val factory = StudentViewModelFactory(dao)
        studentViewModel = ViewModelProvider(this, factory)[StudentViewModel::class.java]

        setupRecyclerView()
        setupActionListeners()
        observeStudentList()
    }

    private fun setupRecyclerView() {
        studentAdapter = StudentAdapter { student ->
            Toast.makeText(
                this,
                "Mahasiswa: ${student.name} (${student.nim})",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.rvStudents.apply {
            layoutManager = LinearLayoutManager(this@StudentActivity)
            adapter = studentAdapter
        }
    }

    private fun setupActionListeners() {
        // Simpan data mahasiswa baru
        binding.btnSave.setOnClickListener {
            val name = binding.edtName.text?.toString()?.trim() ?: ""
            val nim = binding.edtNim.text?.toString()?.trim() ?: ""
            val program = binding.edtProgram.text?.toString()?.trim() ?: ""

            if (name.isNotEmpty() && nim.isNotEmpty() && program.isNotEmpty()) {
                studentViewModel.insertStudent(name, nim, program)
                Toast.makeText(this, "Data Mahasiswa Berhasil Disimpan", Toast.LENGTH_SHORT).show()
                binding.edtName.text?.clear()
                binding.edtNim.text?.clear()
                binding.edtProgram.text?.clear()
            } else {
                Toast.makeText(this, "Lengkapi semua data mahasiswa", Toast.LENGTH_SHORT).show()
            }
        }

        // Hapus semua data mahasiswa
        binding.btnClearAll.setOnClickListener {
            studentViewModel.deleteAllStudents()
            Toast.makeText(this, "Semua Data Mahasiswa Dihapus", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeStudentList() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                studentViewModel.allStudents.collect { studentList ->
                    studentAdapter.submitList(studentList)
                }
            }
        }
    }
}
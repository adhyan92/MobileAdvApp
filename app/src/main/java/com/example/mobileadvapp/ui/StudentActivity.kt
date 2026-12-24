package com.example.mobileadvapp.ui

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileadvapp.data.local.AppDatabase
import com.example.mobileadvapp.data.local.Student
import com.example.mobileadvapp.databinding.ActivityStudentBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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

    private fun showOptionDialog(student: Student) {
        val options = arrayOf("Edit Data", "Hapus Data")
        MaterialAlertDialogBuilder(this)
            .setTitle("Opsi Mahasiswa: ${student.name}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditDialog(student)
                    1 -> confirmDelete(student)
                }
            }
            .show()
    }

    private fun showEditDialog(student: Student) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }

        val etName = EditText(this).apply {
            hint = "Nama Mahasiswa"
            setText(student.name)
        }
        val etNim = EditText(this).apply {
            hint = "NIM"
            setText(student.nim)
        }
        val etProgram = EditText(this).apply {
            hint = "Program Studi"
            setText(student.studyProgram)
        }

        layout.addView(etName)
        layout.addView(etNim)
        layout.addView(etProgram)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Data")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val name = etName.text.toString().trim()
                val nim = etNim.text.toString().trim()
                val program = etProgram.text.toString().trim()

                if (name.isNotEmpty() && nim.isNotEmpty() && program.isNotEmpty()) {
                    val updatedStudent = student.copy(
                        name = name,
                        nim = nim,
                        studyProgram = program
                    )
                    studentViewModel.updateStudent(updatedStudent)
                    Toast.makeText(this, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Lengkapi semua data mahasiswa", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDelete(student: Student) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Data")
            .setMessage("Apakah Anda yakin ingin menghapus data ${student.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                studentViewModel.deleteStudent(student)
                Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupRecyclerView() {
        studentAdapter = StudentAdapter { student ->
            showOptionDialog(student)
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
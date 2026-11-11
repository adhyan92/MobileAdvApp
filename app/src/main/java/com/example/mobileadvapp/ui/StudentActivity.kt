package com.example.mobileadvapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileadvapp.databinding.ActivityStudentBinding
import kotlinx.coroutines.launch

class StudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentBinding
    private lateinit var studentAdapter: StudentAdapter
    private val studentViewModel: StudentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeStudentList()
    }

    private fun setupRecyclerView() {
        studentAdapter = StudentAdapter { student ->
            Toast.makeText(this, "Diklik: ${student.name}",
                Toast.LENGTH_SHORT).show()
        }
        binding.rvStudents.apply {
            layoutManager = LinearLayoutManager(this@StudentActivity)
            adapter = studentAdapter
        }
    }

    private fun observeStudentList() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                studentViewModel.allStudents.collect { studentList ->
                    // Mengirimkan list data baru ke ListAdapter secara efisien
                    studentAdapter.submitList(studentList)
                }
            }
        }
    }
}
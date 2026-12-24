package com.example.mobileadvapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileadvapp.data.local.AppDatabase
import com.example.mobileadvapp.databinding.ActivityCourseBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import com.example.mobileadvapp.data.local.Course

class CourseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCourseBinding
    private lateinit var courseViewModel: CourseViewModel
    private lateinit var adapter: CourseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi ViewModel lewat Factory
        val dao = AppDatabase.getDatabase(this).courseDao()
        val factory = CourseViewModelFactory(dao)
        courseViewModel = ViewModelProvider(this, factory)[CourseViewModel::class.java]

        adapter = CourseAdapter(
            // Tugas 3: buka dialog edit saat item diklik
            onItemClick = { course ->
                showEditCourseDialog(course)
            },
            onDeleteClick = { course ->
                courseViewModel.deleteCourse(course)
                Toast.makeText(this, "Mata Kuliah Dihapus", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvCourses.layoutManager = LinearLayoutManager(this)
        binding.rvCourses.adapter = adapter

        // Tugas 2: Swipe-to-Delete
        setupSwipeToDelete()

        // Tombol Hapus Semua Data Mata Kuliah
        binding.btnClearAll.setOnClickListener {
            courseViewModel.deleteAllCourses()
            Toast.makeText(this, "Semua Data Mata Kuliah Dihapus", Toast.LENGTH_SHORT).show()
        }

        // Amati StateFlow allCourses
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                courseViewModel.allCourses.collect { courses ->
                    adapter.submitList(courses)
                }
            }
        }

        // Simpan data baru
        binding.btnSave.setOnClickListener {
            val code = binding.edtCode.text.toString().trim()
            val name = binding.edtName.text.toString().trim()
            val credits = binding.edtCredits.text.toString().toIntOrNull()
            val lecturer = binding.edtLecturer.text.toString().trim()

            if (code.isNotEmpty() && name.isNotEmpty() && credits != null && lecturer.isNotEmpty()) {
                courseViewModel.insertCourse(code, name, credits, lecturer)
                Toast.makeText(this, "Data Mata Kuliah Berhasil Disimpan", Toast.LENGTH_SHORT).show()
                binding.edtCode.text.clear()
                binding.edtName.text.clear()
                binding.edtCredits.text.clear()
                binding.edtLecturer.text.clear()
            } else {
                Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSwipeToDelete() {
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return

                val course = adapter.currentList[position]

                MaterialAlertDialogBuilder(this@CourseActivity)
                    .setTitle("Hapus Mata Kuliah")
                    .setMessage("Apakah Anda yakin ingin menghapus ${course.courseName} secara permanen?")
                    .setPositiveButton("Hapus") { _, _ ->
                        courseViewModel.deleteCourse(course)
                        Toast.makeText(
                            this@CourseActivity,
                            "Mata kuliah berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .setNegativeButton("Batal") { _, _ ->
                        // Kembalikan item ke posisi semula
                        adapter.notifyItemChanged(position)
                    }
                    .setOnCancelListener {
                        // Jika dialog ditutup dengan tap di luar / tombol back
                        adapter.notifyItemChanged(position)
                    }
                    .show()
            }
        }



        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvCourses)
    }

    private fun showEditCourseDialog(course: Course) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }

        val etCode = EditText(this).apply {
            hint = "Kode Mata Kuliah"
            setText(course.courseCode)
        }
        val etName = EditText(this).apply {
            hint = "Nama Mata Kuliah"
            setText(course.courseName)
        }
        val etCredits = EditText(this).apply {
            hint = "SKS"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(course.credits.toString())
        }
        val etLecturer = EditText(this).apply {
            hint = "Dosen Pengampu"
            setText(course.lecturerName)
        }

        layout.addView(etCode)
        layout.addView(etName)
        layout.addView(etCredits)
        layout.addView(etLecturer)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Mata Kuliah")
            .setView(layout)
            .setPositiveButton("Simpan Perubahan") { _, _ ->
                val code = etCode.text.toString().trim()
                val name = etName.text.toString().trim()
                val credits = etCredits.text.toString().toIntOrNull()
                val lecturer = etLecturer.text.toString().trim()

                if (code.isNotEmpty() && name.isNotEmpty() && credits != null && lecturer.isNotEmpty()) {
                    val updatedCourse = course.copy(
                        courseCode = code,
                        courseName = name,
                        credits = credits,
                        lecturerName = lecturer
                    )
                    courseViewModel.updateCourse(updatedCourse)
                    Toast.makeText(this, "Data mata kuliah berhasil diperbarui", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Lengkapi semua data dengan benar", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
package com.example.mobileadvapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.*
import com.example.mobileadvapp.databinding.ActivityWorkerBinding
import com.example.mobileadvapp.worker.PeriodicCleanupWorker
import com.example.mobileadvapp.worker.SyncDataWorker
import java.util.concurrent.TimeUnit

class WorkerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkerBinding
    private val workManager by lazy { WorkManager.getInstance(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartWorker.setOnClickListener { startSyncWorker() }
        binding.btnStartPeriodic.setOnClickListener { startPeriodicWorker() }

        binding.btnStartPeriodic.setOnLongClickListener {
            PeriodicCleanupWorker.scheduleDemo(applicationContext, ExistingWorkPolicy.KEEP)
            Toast.makeText(this, "Demo 1 menit dimulai", Toast.LENGTH_SHORT).show()
            true
        }

        observeSyncWorker()
        observePeriodicWorker()
    }

    private fun startSyncWorker() {
        // Tugas 3: constraints
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED) // Wi-Fi / tanpa kuota
            .setRequiresBatteryNotLow(true)
            .build()

        // Tugas 2: kirim input data
        val request = OneTimeWorkRequestBuilder<SyncDataWorker>()
            .setConstraints(constraints)
            .setInputData(workDataOf(SyncDataWorker.KEY_USER_NAME to "Mahasiswa"))
            .build()

        binding.tvOutput.text = "Hasil Output: -"
        workManager.enqueueUniqueWork(SYNC_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    // Tugas 2: baca output data
    private fun observeSyncWorker() {
        workManager.getWorkInfosForUniqueWorkLiveData(SYNC_NAME).observe(this) { list ->
            val info = list.firstOrNull() ?: return@observe
            binding.tvWorkerStatus.text = "Status Task: ${info.state.name}"

            if (info.state == WorkInfo.State.SUCCEEDED) {
                val nama = info.outputData.getString(SyncDataWorker.KEY_USER_NAME)
                val jumlah = info.outputData.getInt(SyncDataWorker.KEY_FILE_COUNT, 0)
                binding.tvOutput.text =
                    "Hasil Output: Berhasil menyinkronkan $jumlah berkas!\nPengunggah: $nama"
                Toast.makeText(this, "Sinkronisasi Berhasil!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Tugas 1: periodic, tidak dobel
    private fun startPeriodicWorker() {
        val request = PeriodicWorkRequestBuilder<PeriodicCleanupWorker>(
            15, TimeUnit.MINUTES
        ).build()

        workManager.enqueueUniquePeriodicWork(
            PERIODIC_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun observePeriodicWorker() {
        workManager.getWorkInfosForUniqueWorkLiveData(PERIODIC_NAME).observe(this) { list ->
            val state = list.firstOrNull()?.state?.name ?: "-"
            binding.tvPeriodicStatus.text = "Status Periodic Cleanup: $state"
        }
    }

    companion object {
        private const val SYNC_NAME = "sync_data"
        private const val PERIODIC_NAME = "periodic_cleanup"
    }
}
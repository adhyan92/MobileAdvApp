package com.example.mobileadvapp.worker

import android.content.Context
import android.util.Log
import androidx.work.*
import kotlinx.coroutines.delay
import java.io.File
import java.util.concurrent.TimeUnit

class PeriodicCleanupWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            Log.d("CleanupWorker", "Pembersihan cache dimulai...")

            File(applicationContext.cacheDir, "temp_${System.currentTimeMillis()}.tmp")
                .writeText("data sementara")
            delay(2000)

            val jumlah = applicationContext.cacheDir
                .listFiles { file -> file.name.startsWith("temp_") }
                .orEmpty()
                .count { it.delete() }
            Log.d("CleanupWorker", "Selesai, $jumlah file dihapus.")

            // Mode demo: jadwalkan lagi 1 menit kemudian
            if (inputData.getBoolean(KEY_DEMO, false)) {
                scheduleDemo(applicationContext, ExistingWorkPolicy.APPEND_OR_REPLACE)
            }
            Result.success()
        } catch (e: Exception) {
            Log.e("CleanupWorker", "Pembersihan gagal: ${e.message}")
            Result.retry()
        }
    }

    companion object {
        private const val KEY_DEMO = "is_demo"

        fun scheduleDemo(context: Context, policy: ExistingWorkPolicy) {
            val request = OneTimeWorkRequestBuilder<PeriodicCleanupWorker>()
                .setInitialDelay(1, TimeUnit.MINUTES) // ubah ke 2 jika mau 2 menit
                .setInputData(workDataOf(KEY_DEMO to true))
                .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork("demo_cleanup", policy, request)
        }
    }
}
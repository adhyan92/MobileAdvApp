package com.example.mobileadvapp.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class SyncDataWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val userName = inputData.getString(KEY_USER_NAME) ?: "Anonim"
        Log.d("SyncWorker", "Sinkronisasi milik $userName dimulai...")

        return try {
            delay(5000)
            val jumlahBerkas = 15

            Result.success(
                workDataOf(
                    KEY_USER_NAME to userName,
                    KEY_FILE_COUNT to jumlahBerkas
                )
            )
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sinkronisasi gagal: ${e.message}")
            Result.retry()
        }
    }

    companion object {
        const val KEY_USER_NAME = "KEY_USER_NAME"
        const val KEY_FILE_COUNT = "KEY_FILE_COUNT"
    }
}
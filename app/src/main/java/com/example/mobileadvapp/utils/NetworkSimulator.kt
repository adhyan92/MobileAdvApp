package com.example.mobileadvapp.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object NetworkSimulator {
    fun fetchRealtimeData(failAt: Int? = null): Flow<Int> = flow {
        for (i in 1..5) {
            delay(1000) // Simulasi latency jaringan selama 1 detik
            val progress = i * 20
            if (progress == failAt) {
                throw IllegalStateException("Koneksi terputus saat unduhan mencapai $progress%")
            }
            emit(progress) // Memancarkan persentase progres (20%, 40%, dst)
        }
    }.flowOn(Dispatchers.IO)

    fun fetchUserProfile(): Flow<String> = flow {
        delay(2000) // Simulasi latency jaringan selama 2 detik
        emit("Adhyan (Mahasiswa AMIKOM)") // Memancarkan nama pengguna (data dummy)
    }.flowOn(Dispatchers.IO)
}
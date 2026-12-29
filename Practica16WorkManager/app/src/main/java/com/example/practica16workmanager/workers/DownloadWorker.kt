package com.example.practica16workmanager.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class DownloadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        return try {

            // Simulación de descarga en 10 etapas
            for (step in 1..10) {

                // Simular procesamiento
                delay(1000)

                // Actualizar progreso
                val progress = step * 10

                setProgress(
                    workDataOf(
                        "PROGRESS" to progress
                    )
                )
            }

            // Finalización exitosa
            Result.success(
                workDataOf(
                    "MESSAGE" to "Sincronización completada correctamente"
                )
            )

        } catch (exception: Exception) {

            Result.failure(
                workDataOf(
                    "ERROR" to (
                            exception.message ?: "Error desconocido"
                            )
                )
            )
        }
    }
}

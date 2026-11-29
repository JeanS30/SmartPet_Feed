package com.example.smartpetfeed.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartpetfeed.data.local.AppDatabase
import com.example.smartpetfeed.data.mock.FakeFeederDevice
import com.example.smartpetfeed.data.repository.PetRepository
import java.util.Calendar

class FeedingWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getDatabase(applicationContext)
        val mockDevice = FakeFeederDevice()
        val repository = PetRepository(db.horarioDao(), db.historialDao(), mockDevice)

        val horariosActivos = db.horarioDao().getHorariosActivos()
        val ahora = Calendar.getInstance()
        val horaActual = ahora.get(Calendar.HOUR_OF_DAY)
        val minutoActual = ahora.get(Calendar.MINUTE)
        val timestampActual = System.currentTimeMillis()

        for (horario in horariosActivos) {
            if (horario.hora == horaActual && horario.minuto == minutoActual) {

                // EVITAR EJECUCIÓN DUPLICADA: Si se ejecutó hace menos de 5 minutos, se salta
                val diferenciaMinutos = (timestampActual - horario.ultimaEjecucion) / (1000 * 60)
                if (diferenciaMinutos < 5) continue

                val resultado = repository.dispensarComida(horario.gramos, "PROGRAMADA")

                if (resultado is com.example.smartpetfeed.domain.ResultadoDispensar.Exitoso) {
                    db.horarioDao().updateHorario(horario.copy(ultimaEjecucion = timestampActual))
                }
            }
        }
        return Result.success()
    }
}
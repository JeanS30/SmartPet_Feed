package com.example.smartpetfeed.data.repository

import com.example.smartpetfeed.data.local.HistorialDao
import com.example.smartpetfeed.data.local.HistorialEntity
import com.example.smartpetfeed.data.local.HorarioDao
import com.example.smartpetfeed.data.local.HorarioEntity
import com.example.smartpetfeed.domain.FeederDevice
import com.example.smartpetfeed.domain.ResultadoDispensar
import kotlinx.coroutines.flow.Flow

class PetRepository(
    private val horarioDao: HorarioDao,
    private val historialDao: HistorialDao,
    private val feederDevice: FeederDevice
) {
    val todosLosHorarios: Flow<List<HorarioEntity>> = horarioDao.getAllHorarios()

    suspend fun guardarHorario(horario: HorarioEntity) {
        val existente = horarioDao.getHorarioPorHora(horario.hora, horario.minuto)
        if (existente != null && existente.id != horario.id) {
            throw Exception("Ya existe un horario a esta misma hora")
        }
        horarioDao.insertHorario(horario)
    }

    suspend fun actualizarHorario(horario: HorarioEntity) {
        horarioDao.updateHorario(horario)
    }

    suspend fun eliminarHorario(horario: HorarioEntity) {
        horarioDao.deleteHorario(horario)
    }

    val todoElHistorial: Flow<List<HistorialEntity>> = historialDao.getAllHistorial()

    suspend fun dispensarComida(gramos: Int, origen: String): ResultadoDispensar {
        val resultado = feederDevice.dispensar(gramos)
        val estadoStr = if (resultado is ResultadoDispensar.Exitoso) "EXITOSO" else "ERROR: ${(resultado as ResultadoDispensar.Error).mensaje}"

        historialDao.insertHistorial(
            HistorialEntity(gramos = gramos, origen = origen, estado = estadoStr)
        )
        return resultado
    }

    suspend fun obtenerEstadoDispositivo() = feederDevice.consultarEstado()

    suspend fun reiniciarDeposito() {
        // Verificamos si el dispositivo es nuestro mock para poder reiniciarlo
        if (feederDevice is com.example.smartpetfeed.data.mock.FakeFeederDevice) {
            feederDevice.reiniciarDeposito()
        }
    }

    // NUEVA FUNCIÓN AGREGADA AQUÍ
    suspend fun borrarTodoElHistorial() {
        historialDao.borrarTodoElHistorial()
    }
}
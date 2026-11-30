package com.example.smartpetfeed.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartpetfeed.data.local.HorarioEntity
import com.example.smartpetfeed.data.repository.PetRepository
import com.example.smartpetfeed.domain.EstadoDispositivo
import com.example.smartpetfeed.domain.ResultadoDispensar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class PetViewModel(private val repository: PetRepository) : ViewModel() {

    private val _estadoDispositivo = MutableStateFlow<EstadoDispositivo?>(null)
    val estadoDispositivo = _estadoDispositivo.asStateFlow()

    private val _uiMessage = MutableSharedFlow<String>()
    val uiMessage = _uiMessage.asSharedFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    val horarios = repository.todosLosHorarios.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val historial = repository.todoElHistorial.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    init {
        actualizarEstadoDispositivo()

        // RELOJ INTERNO: Revisa la hora cada 15 segundos para ejecución automática
        viewModelScope.launch {
            while (true) {
                delay(15000) // Espera 15 segundos
                val ahora = Calendar.getInstance()
                val horaActual = ahora.get(Calendar.HOUR_OF_DAY)
                val minutoActual = ahora.get(Calendar.MINUTE)

                // Revisa si hay un horario activo que coincida con la hora actual
                horarios.value.forEach { horario ->
                    if (horario.activo && horario.hora == horaActual && horario.minuto == minutoActual) {
                        // Verifica que no se haya ejecutado en los últimos 5 minutos para evitar duplicados
                        val diferenciaMinutos = (System.currentTimeMillis() - horario.ultimaEjecucion) / (1000 * 60)
                        if (diferenciaMinutos > 5) {
                            // ¡Es hora! Ejecutamos la dispensación
                            dispensarProgramado(horario.gramos)

                            // Marcamos la última ejecución en la base de datos para evitar duplicados
                            viewModelScope.launch {
                                repository.actualizarHorario(horario.copy(ultimaEjecucion = System.currentTimeMillis()))
                            }
                        }
                    }
                }
            }
        }
    }

    private fun dispensarProgramado(gramos: Int) {
        viewModelScope.launch {
            when (val resultado = repository.dispensarComida(gramos, "PROGRAMADA")) {
                is ResultadoDispensar.Exitoso -> {
                    _uiMessage.emit("¡Horario automático! Se sirvieron ${gramos}g.")
                    actualizarEstadoDispositivo()
                }
                is ResultadoDispensar.Error -> {
                    _uiMessage.emit("Fallo comida automática: ${resultado.mensaje}")
                }
            }
        }
    }

    fun actualizarEstadoDispositivo() {
        viewModelScope.launch {
            _estadoDispositivo.value = repository.obtenerEstadoDispositivo()
        }
    }

    fun dispensarManual(gramos: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            when (val resultado = repository.dispensarComida(gramos, "MANUAL")) {
                is ResultadoDispensar.Exitoso -> {
                    _uiMessage.emit("¡Éxito! Se dispensaron ${resultado.gramos}g.")
                    actualizarEstadoDispositivo()
                }
                is ResultadoDispensar.Error -> {
                    val mensaje = when(resultado.mensaje) {
                        "VACIO" -> "Error: El depósito está vacío."
                        "INSUFICIENTE" -> "Error: No hay suficiente comida."
                        "TIMEOUT_DEVICE" -> "Error: El dispositivo no responde."
                        else -> "Error desconocido."
                    }
                    _uiMessage.emit(mensaje)
                    actualizarEstadoDispositivo()
                }
            }
            _isLoading.value = false
        }
    }

    fun guardarHorario(hora: Int, minuto: Int, gramos: Int) {
        viewModelScope.launch {
            try {
                repository.guardarHorario(HorarioEntity(hora = hora, minuto = minuto, gramos = gramos))
                _uiMessage.emit("Horario guardado correctamente.")
            } catch (e: Exception) {
                _uiMessage.emit(e.message ?: "Error al guardar horario")
            }
        }
    }

    fun toggleHorario(horario: HorarioEntity) {
        viewModelScope.launch {
            repository.actualizarHorario(horario.copy(activo = !horario.activo))
        }
    }

    // NUEVO MÉTODO: Reiniciar comida
    fun reiniciarComida() {
        viewModelScope.launch {
            repository.reiniciarDeposito()
            _uiMessage.emit("Depósito rellenado al 100%")
            actualizarEstadoDispositivo()
        }
    }

    // NUEVO MÉTODO: Simular hora de comida
    fun simularHoraComida() {
        viewModelScope.launch {
            _isLoading.value = true
            when (val resultado = repository.dispensarComida(30, "PROGRAMADA")) {
                is ResultadoDispensar.Exitoso -> {
                    _uiMessage.emit("Simulación automática: ${resultado.gramos}g dispensados.")
                    actualizarEstadoDispositivo()
                }
                is ResultadoDispensar.Error -> {
                    _uiMessage.emit("Error simulación: ${resultado.mensaje}")
                    actualizarEstadoDispositivo()
                }
            }
            _isLoading.value = false
        }
    }

    // NUEVO: Borrar horario
    fun eliminarHorario(horario: HorarioEntity) {
        viewModelScope.launch {
            repository.eliminarHorario(horario)
            _uiMessage.emit("Horario eliminado.")
        }
    }

    // NUEVO: Borrar historial
    fun borrarHistorial() {
        viewModelScope.launch {
            repository.borrarTodoElHistorial()
            _uiMessage.emit("Historial borrado correctamente.")
        }
    }
}
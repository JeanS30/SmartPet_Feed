package com.example.smartpetfeed.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartpetfeed.data.local.HorarioEntity
import com.example.smartpetfeed.data.repository.PetRepository
import com.example.smartpetfeed.domain.EstadoDispositivo
import com.example.smartpetfeed.domain.ResultadoDispensar
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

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
}
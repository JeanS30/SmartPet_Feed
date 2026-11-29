package com.example.smartpetfeed.domain

interface FeederDevice {
    suspend fun dispensar(gramos: Int): ResultadoDispensar
    suspend fun consultarEstado(): EstadoDispositivo
}

sealed class ResultadoDispensar {
    data class Exitoso(val gramos: Int, val nuevoNivel: Int) : ResultadoDispensar()
    data class Error(val mensaje: String) : ResultadoDispensar()
}

data class EstadoDispositivo(
    val nivelPorcentaje: Int,
    val estaLleno: Boolean,
    val mensaje: String
)
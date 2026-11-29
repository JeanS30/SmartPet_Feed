package com.example.smartpetfeed.data.mock

import com.example.smartpetfeed.domain.EstadoDispositivo
import com.example.smartpetfeed.domain.FeederDevice
import com.example.smartpetfeed.domain.ResultadoDispensar
import kotlinx.coroutines.delay
import kotlin.random.Random

class FakeFeederDevice : FeederDevice {
    private var nivelDeposito: Int = 100
    private val capacidadTotalGramos = 1000

    override suspend fun dispensar(gramos: Int): ResultadoDispensar {
        delay(1500) // Simula latencia

        val porcentajeRequerido = (gramos.toFloat() / capacidadTotalGramos) * 100
        if (nivelDeposito <= 0) {
            return ResultadoDispensar.Error("VACIO")
        }
        if (nivelDeposito < porcentajeRequerido) {
            return ResultadoDispensar.Error("INSUFICIENTE")
        }

        // 5% de probabilidad de fallo para probar manejo de errores
        if (Random.nextInt(100) < 5) {
            return ResultadoDispensar.Error("TIMEOUT_DEVICE")
        }

        nivelDeposito -= porcentajeRequerido.toInt()
        if (nivelDeposito < 0) nivelDeposito = 0

        return ResultadoDispensar.Exitoso(gramos, nivelDeposito)
    }

    override suspend fun consultarEstado(): EstadoDispositivo {
        delay(500)
        return EstadoDispositivo(
            nivelPorcentaje = nivelDeposito,
            estaLleno = nivelDeposito > 10,
            mensaje = if (nivelDeposito > 10) "OK" else "VACIO"
        )
    }
}
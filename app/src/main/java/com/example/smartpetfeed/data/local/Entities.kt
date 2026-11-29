package com.example.smartpetfeed.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "horarios")
data class HorarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hora: Int,
    val minuto: Int,
    val gramos: Int,
    val activo: Boolean = true,
    val ultimaEjecucion: Long = 0L
)

@Entity(tableName = "historial")
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fechaHora: Long = System.currentTimeMillis(),
    val gramos: Int,
    val origen: String,
    val estado: String
)
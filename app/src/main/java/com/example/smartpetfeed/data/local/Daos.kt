package com.example.smartpetfeed.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HorarioDao {
    @Query("SELECT * FROM horarios ORDER BY hora ASC, minuto ASC")
    fun getAllHorarios(): Flow<List<HorarioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHorario(horario: HorarioEntity)

    @Update
    suspend fun updateHorario(horario: HorarioEntity)

    @Delete
    suspend fun deleteHorario(horario: HorarioEntity) // Ya lo teníamos, lo usaremos ahora

    @Query("SELECT * FROM horarios WHERE hora = :hora AND minuto = :minuto")
    suspend fun getHorarioPorHora(hora: Int, minuto: Int): HorarioEntity?

    @Query("SELECT * FROM horarios WHERE activo = 1")
    suspend fun getHorariosActivos(): List<HorarioEntity>
}

@Dao
interface HistorialDao {
    @Query("SELECT * FROM historial ORDER BY fechaHora DESC")
    fun getAllHistorial(): Flow<List<HistorialEntity>>

    @Insert
    suspend fun insertHistorial(historial: HistorialEntity)

    // NUEVO: Función para borrar todo el historial
    @Query("DELETE FROM historial")
    suspend fun borrarTodoElHistorial()
}
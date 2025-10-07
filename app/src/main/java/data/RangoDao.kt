package com.example.firebase_temp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface RangoDao {
    @Query("SELECT * FROM rango_temperatura LIMIT 1")
    suspend fun obtenerRango(): TemperaturaRango?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarRango(rango: TemperaturaRango)
}

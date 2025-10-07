package com.example.firebase_temp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rango_temperatura")
data class TemperaturaRango(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tempMin: Double,
    val tempMax: Double
)
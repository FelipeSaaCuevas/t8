package com.example.firebase_temp.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [TemperaturaRango::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rangoDao(): RangoDao
}

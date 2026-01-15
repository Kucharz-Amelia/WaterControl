package com.example.watercontrol.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WaterDao {

    @Insert
    suspend fun insert(entry: WaterEntry)

    @Delete
    suspend fun delete(entry: WaterEntry)

    @Query("SELECT SUM(amount) FROM water_entries WHERE date = :date")
    suspend fun getTotalForDate(date: LocalDate): Int?

    @Query("SELECT * FROM water_entries WHERE date = :date ORDER BY timestamp ASC")
    suspend fun getEntriesForDate(date: LocalDate): List<WaterEntry>

    @Query("SELECT * FROM water_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<WaterEntry>>
}
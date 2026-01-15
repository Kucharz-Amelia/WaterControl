// WaterEntry.kt
package com.example.watercontrol.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(tableName = "water_entries")
data class WaterEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val amount: Int,

    val timestamp: LocalDateTime,

    val date: LocalDate = timestamp.toLocalDate()
)
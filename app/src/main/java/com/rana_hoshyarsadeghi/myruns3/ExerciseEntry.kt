package com.rana_hoshyarsadeghi.myruns3

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ExerciseEntry")
data class ExerciseEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inputType: Int,
    val activityType: Int,
    val dateTime: Long,
    val duration: Double,
    val distance: Double,
    val avgPace: Double,
    val avgSpeed: Double,
    val calorie: Double,
    val climb: Double,
    val heartRate: Double,
    val comment: String
)

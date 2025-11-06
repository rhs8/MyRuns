package com.rana_hoshyarsadeghi.myruns3

import androidx.room.*

@Dao
interface ExerciseDao {

    @Insert
    suspend fun insert(entry: ExerciseEntry): Long

    @Update
    suspend fun update(entry: ExerciseEntry)

    @Delete
    suspend fun delete(entry: ExerciseEntry)

    @Query("SELECT * FROM ExerciseEntry ORDER BY id DESC")
    suspend fun getAllEntries(): List<ExerciseEntry>

    @Query("SELECT * FROM ExerciseEntry WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: Long): ExerciseEntry?
}




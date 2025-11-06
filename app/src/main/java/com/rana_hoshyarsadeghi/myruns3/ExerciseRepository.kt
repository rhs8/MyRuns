package com.rana_hoshyarsadeghi.myruns3

class ExerciseRepository(private val db: AppDatabase) {

    private val dao = db.exerciseDao()

    suspend fun insert(entry: ExerciseEntry) = dao.insert(entry)
    suspend fun delete(entry: ExerciseEntry) = dao.delete(entry)
    suspend fun getAll(): List<ExerciseEntry> = dao.getAllEntries()
    suspend fun getById(id: Long): ExerciseEntry? = dao.getEntryById(id)
}

package com.example.studentrecords.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface StudentDao {
    @Insert
    suspend fun insert(student: Student)
    @Query(
        "SELECT * FROM students " +
                "WHERE name LIKE '%' || :search || '%' OR course LIKE '%' || :search || '%' "
                +
                "ORDER BY name"
    )
    fun search(search: String): Flow<List<Student>>
    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getById(id: Int): Student?
    @Update
    suspend fun update(student: Student)
    @Delete
    suspend fun delete(student: Student)
}
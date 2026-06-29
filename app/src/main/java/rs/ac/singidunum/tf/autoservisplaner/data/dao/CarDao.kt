package rs.ac.singidunum.tf.autoservisplaner.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import rs.ac.singidunum.tf.autoservisplaner.data.entity.Car

@Dao
interface CarDao {
p
    @Query("SELECT * FROM cars ORDER BY nickname ASC")
    fun observeAll(): Flow<List<Car>>

    @Query("SELECT * FROM cars WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Car?

    @Insert
    suspend fun insert(car: Car): Long

    @Update
    suspend fun update(car: Car)

    @Delete
    suspend fun delete(car: Car)
}

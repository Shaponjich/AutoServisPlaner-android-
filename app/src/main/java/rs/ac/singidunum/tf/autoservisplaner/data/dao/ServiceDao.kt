package rs.ac.singidunum.tf.autoservisplaner.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow
import rs.ac.singidunum.tf.autoservisplaner.data.entity.ServiceRecord

@Dao
interface ServiceDao {

    @Query("SELECT * FROM service_records WHERE carId = :carId ORDER BY kmAtService DESC")
    fun observeForCar(carId: Long): Flow<List<ServiceRecord>>

    @Insert
    suspend fun insert(record: ServiceRecord): Long

    @Query("SELECT * FROM service_records WHERE carId = :carId")
    suspend fun getForCar(carId: Long): List<ServiceRecord>

    @Query("SELECT * FROM service_records")
    fun observeAll(): Flow<List<ServiceRecord>>

    @Delete
    suspend fun delete(record: ServiceRecord)

}

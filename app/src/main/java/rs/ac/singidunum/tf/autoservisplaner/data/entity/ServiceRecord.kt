package rs.ac.singidunum.tf.autoservisplaner.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "service_records")
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val carId: Long,
    val serviceType: String,
    val kmAtService: Int,
    val date: Long = System.currentTimeMillis()
)

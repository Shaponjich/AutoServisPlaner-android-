package rs.ac.singidunum.tf.autoservisplaner.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cars")
data class Car @JvmOverloads constructor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    val make: String,
    val model: String,
    val year: Int?,
    val plate: String?,
    val currentKm: Int,
    val updatedAt: Long = 0L
)


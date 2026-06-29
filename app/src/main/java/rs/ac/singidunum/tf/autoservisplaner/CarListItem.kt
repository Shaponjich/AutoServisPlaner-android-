package rs.ac.singidunum.tf.autoservisplaner

import rs.ac.singidunum.tf.autoservisplaner.data.entity.Car

data class CarListItem(
    val car: Car,
    val status: VehicleStatus
)

enum class VehicleStatus {
    OK,
    SOON,
    OVERDUE
}

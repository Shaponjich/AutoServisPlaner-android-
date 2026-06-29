package rs.ac.singidunum.tf.autoservisplaner.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import rs.ac.singidunum.tf.autoservisplaner.CarListItem
import rs.ac.singidunum.tf.autoservisplaner.R
import rs.ac.singidunum.tf.autoservisplaner.VehicleStatus


class CarAdapter(
    private val onClick: (rs.ac.singidunum.tf.autoservisplaner.data.entity.Car) -> Unit,
    private val onLongClick: (rs.ac.singidunum.tf.autoservisplaner.data.entity.Car) -> Unit,
) : ListAdapter<CarListItem, CarAdapter.CarVH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarVH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car, parent, false)
        return CarVH(view, onClick, onLongClick)
    }

    override fun onBindViewHolder(holder: CarVH, position: Int) {
        holder.bind(getItem(position))
    }

    class CarVH(
        itemView: View,
        private val onClick: (rs.ac.singidunum.tf.autoservisplaner.data.entity.Car) -> Unit,
        private val onLongClick: (rs.ac.singidunum.tf.autoservisplaner.data.entity.Car) -> Unit,
        private val vStatusDot: View = itemView.findViewById(R.id.vStatusDot)
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvNickname: TextView = itemView.findViewById(R.id.tvNickname)
        private val tvDetails: TextView = itemView.findViewById(R.id.tvDetails)
        private val tvKm: TextView = itemView.findViewById(R.id.tvKm)

        private var current: CarListItem? = null

        init {
            itemView.setOnClickListener { current?.let { onClick(it.car) } }
            itemView.setOnLongClickListener { current?.let { onLongClick(it.car) }; true }
        }

        fun bind(item: CarListItem) {
            current = item
            val car = item.car

            tvNickname.text = car.nickname
            val yearText = car.year?.toString() ?: "—"
            val plateText = car.plate ?: "bez tablica"
            tvDetails.text = "${car.make} ${car.model} • $yearText • $plateText"
            tvKm.text = "${car.currentKm} km"

            when (item.status) {
                VehicleStatus.OK -> vStatusDot.setBackgroundResource(R.drawable.status_dot_green)
                VehicleStatus.SOON -> vStatusDot.setBackgroundResource(R.drawable.status_dot_yellow)
                VehicleStatus.OVERDUE -> vStatusDot.setBackgroundResource(R.drawable.status_dot_red)
            }

        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CarListItem>() {
            override fun areItemsTheSame(oldItem: CarListItem, newItem: CarListItem): Boolean =
                oldItem.car.id == newItem.car.id

            override fun areContentsTheSame(oldItem: CarListItem, newItem: CarListItem): Boolean =
                oldItem == newItem
        }
    }
}

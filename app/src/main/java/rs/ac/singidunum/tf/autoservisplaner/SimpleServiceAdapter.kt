package rs.ac.singidunum.tf.autoservisplaner

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import rs.ac.singidunum.tf.autoservisplaner.data.entity.ServiceRecord

class SimpleServiceAdapter(private val onLongClick: (ServiceRecord) -> Unit
) : RecyclerView.Adapter<SimpleServiceAdapter.VH>() {


    private var items: List<ServiceRecord> = emptyList()

    fun submit(list: List<ServiceRecord>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
        holder.itemView.setOnLongClickListener {
            onLongClick(items[position])
            true
        }

    }

    override fun getItemCount(): Int = items.size

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val t1: TextView = itemView.findViewById(android.R.id.text1)
        private val t2: TextView = itemView.findViewById(android.R.id.text2)

        fun bind(s: ServiceRecord) {
            t1.text = "${s.serviceType} @ ${s.kmAtService} km"
            t2.text = "Datum: ${java.text.SimpleDateFormat("dd.MM.yyyy").format(java.util.Date(s.date))}"
        }
    }
}

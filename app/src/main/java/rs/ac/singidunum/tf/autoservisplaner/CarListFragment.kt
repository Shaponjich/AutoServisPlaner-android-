package rs.ac.singidunum.tf.autoservisplaner

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import rs.ac.singidunum.tf.autoservisplaner.data.db.AppDatabase
import rs.ac.singidunum.tf.autoservisplaner.data.entity.ServiceRecord
import rs.ac.singidunum.tf.autoservisplaner.ui.adapter.CarAdapter
import kotlinx.coroutines.flow.combine
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class CarListFragment : Fragment() {

    private lateinit var adapter: CarAdapter

    private var allItems: List<CarListItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_car_list, container, false)

        val root = view.findViewById<View>(R.id.rootCarList)

        val initialLeft = root.paddingLeft
        val initialTop = root.paddingTop
        val initialRight = root.paddingRight
        val initialBottom = root.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                initialLeft + bars.left,
                initialTop + bars.top,
                initialRight + bars.right,
                initialBottom + bars.bottom
            )
            insets
        }


        val rv = view.findViewById<RecyclerView>(R.id.rvCars)
        rv.layoutManager = LinearLayoutManager(requireContext())

        adapter = CarAdapter(
            onClick = { car ->
                val intent = Intent(requireContext(), CarDetailsActivity::class.java)
                intent.putExtra(CarDetailsActivity.EXTRA_CAR_ID, car.id)
                startActivity(intent)
            },
            onLongClick = { car ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Obriši vozilo?")
                    .setMessage("Da li želiš da obrišeš: ${car.nickname}?")
                    .setPositiveButton("Obriši") { _, _ ->
                        viewLifecycleOwner.lifecycleScope.launch {
                            val db = AppDatabase.getInstance(requireContext())
                            db.carDao().delete(car)
                        }
                    }
                    .setNegativeButton("Otkaži", null)
                    .show()
            }
        )
        rv.adapter = adapter

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString()?.trim()?.lowercase().orEmpty()

                val filtered: List<CarListItem> = if (q.isBlank()) {
                    allItems
                } else {
                    allItems.filter { item ->
                        val car = item.car
                        car.nickname.lowercase().contains(q) ||
                                car.make.lowercase().contains(q) ||
                                car.model.lowercase().contains(q) ||
                                (car.plate?.lowercase()?.contains(q) == true)
                    }
                }

                adapter.submitList(filtered)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        val fab = view.findViewById<FloatingActionButton>(R.id.fabAddCar)
        fab.setOnClickListener {
            startActivity(Intent(requireContext(), AddEditCarActivity::class.java))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val db = AppDatabase.getInstance(requireContext())
            val carDao = db.carDao()
            val serviceDao = db.serviceDao()

            carDao.observeAll()
                .combine(serviceDao.observeAll()) { cars, services ->
                    val byCarId = services.groupBy { it.carId }

                    val items: List<CarListItem> = cars.map { car ->
                        val carServices = byCarId[car.id].orEmpty()
                        val status = vehicleStatusForCar(car.currentKm, carServices)
                        CarListItem(car = car, status = status)
                    }
                    items
                }
                .collectLatest { items ->
                    allItems = items
                    val q = etSearch.text?.toString()?.trim()?.lowercase().orEmpty()
                    val filtered = if (q.isBlank()) {
                        allItems
                    } else {
                        allItems.filter { item ->
                            val car = item.car
                            car.nickname.lowercase().contains(q) ||
                                    car.make.lowercase().contains(q) ||
                                    car.model.lowercase().contains(q) ||
                                    (car.plate?.lowercase()?.contains(q) == true)
                        }
                    }
                    adapter.submitList(filtered)
                }
        }
        return view
    }

    private fun vehicleStatusForCar(currentKm: Int, services: List<ServiceRecord>): VehicleStatus {
        val soonThreshold = 100

        val smallInterval = 10_000
        val bigInterval = 60_000
        val oilInterval = 10_000

        fun remaining(type: String, interval: Int): Int {
            val lastKm = services.filter { it.serviceType == type }.maxOfOrNull { it.kmAtService }
            val nextDue = if (lastKm == null) currentKm + interval else lastKm + interval
            val rem = nextDue - currentKm
            return if (rem < 0) 0 else rem
        }

        val remSmall = remaining("MALI", smallInterval)
        val remBig = remaining("VELIKI", bigInterval)
        val remOil = remaining("ULJE", oilInterval)

        if (remSmall == 0 || remBig == 0 || remOil == 0) return VehicleStatus.OVERDUE
        if (remSmall <= soonThreshold || remBig <= soonThreshold || remOil <= soonThreshold) return VehicleStatus.SOON

        return VehicleStatus.OK
    }

}

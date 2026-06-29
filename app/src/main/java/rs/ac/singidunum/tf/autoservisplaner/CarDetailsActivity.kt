package rs.ac.singidunum.tf.autoservisplaner

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import rs.ac.singidunum.tf.autoservisplaner.data.db.AppDatabase
import rs.ac.singidunum.tf.autoservisplaner.data.entity.ServiceRecord
import android.widget.EditText
import android.text.InputType
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.TypedValue




class CarDetailsActivity : AppCompatActivity() {

    private val db by lazy { AppDatabase.getInstance(this) }

    private var lastServices: List<ServiceRecord> = emptyList()

    private lateinit var tvKm: TextView
    private lateinit var tvSmall: TextView
    private lateinit var tvBig: TextView
    private lateinit var tvOil: TextView

    private lateinit var tvKmUpdated: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_details)

        val root = findViewById<android.view.View>(R.id.rootCarDetails)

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

        val carId = intent.getLongExtra(EXTRA_CAR_ID, -1L)
        if (carId == -1L) {
            finish()
            return
        }

        val tvTitle = findViewById<TextView>(R.id.tvCarTitle)
        tvKm = findViewById(R.id.tvCarKm)
        tvKmUpdated = findViewById(R.id.tvCarKmUpdated)
        tvSmall = findViewById(R.id.tvReportSmall)
        tvBig = findViewById(R.id.tvReportBig)
        tvOil = findViewById(R.id.tvReportOil)


        val rv = findViewById<RecyclerView>(R.id.rvServices)
        rv.layoutManager = LinearLayoutManager(this)

        val adapter = SimpleServiceAdapter { record ->
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Obriši servis?")
                .setMessage("Da li želiš da obrišeš ovaj servis: ${record.serviceType} @ ${record.kmAtService} km?")
                .setPositiveButton("Obriši") { _, _ ->
                    lifecycleScope.launch {
                        db.serviceDao().delete(record)
                    }
                }
                .setNegativeButton("Otkaži", null)
                .show()
        }
        rv.adapter = adapter

        findViewById<Button>(R.id.btnAddService).setOnClickListener {
            val intent = Intent(this, AddServiceActivity::class.java)
            intent.putExtra(AddServiceActivity.EXTRA_CAR_ID, carId)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnUpdateKm).setOnClickListener {
            showUpdateKmDialog(carId)
        }

        lifecycleScope.launch {
            val car = db.carDao().getById(carId) ?: return@launch
            tvTitle.text = "${car.nickname} (${car.make} ${car.model})"
            tvKm.text = "Kilometraža: ${car.currentKm} km"
        }

        lifecycleScope.launch {
            db.serviceDao().observeForCar(carId).collectLatest { services ->
                lastServices = services
                adapter.submit(services)

                val car = db.carDao().getById(carId) ?: return@collectLatest
                renderKm(car.currentKm, car.updatedAt)

                updateReport(car.currentKm, services, tvSmall, tvBig, tvOil)
            }
        }
    }

    private fun updateReport(
        currentKm: Int,
        services: List<ServiceRecord>,
        tvSmall: TextView,
        tvBig: TextView,
        tvOil: TextView
    ) {
        val soonThreshold = 100

        val smallInterval = 10_000
        val bigInterval = 60_000
        val oilInterval = 10_000

        fun remaining(type: String, interval: Int): Int {
            val lastKm = services
                .filter { it.serviceType == type }
                .maxOfOrNull { it.kmAtService }

            return if (lastKm == null) {
                val rem = interval - currentKm
                if (rem < 0) 0 else rem
            } else {
                val rem = (lastKm + interval) - currentKm
                if (rem < 0) 0 else rem
            }
        }


        val remSmall = remaining("MALI", smallInterval)
        val remBig = remaining("VELIKI", bigInterval)
        val remOil = remaining("ULJE", oilInterval)

        tvSmall.text = "Mali servis za: ${remSmall} km"
        tvBig.text = "Veliki servis za: ${remBig} km"
        tvOil.text = "Zamena ulja za: ${remOil} km"

        val p = (8 * resources.displayMetrics.density).toInt()
        val defaultTextColor = resolveThemeColor(com.google.android.material.R.attr.colorOnSurface)

        listOf(tvSmall, tvBig, tvOil).forEach { tv ->
            tv.setPadding(p, p, p, p)
            tv.setTextColor(defaultTextColor)
            tv.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }


        fun highlightRed(tv: TextView) {
            tv.setBackgroundColor(ContextCompat.getColor(this, R.color.danger_red))
            tv.setTextColor(ContextCompat.getColor(this, R.color.danger_red_text))
        }

        fun highlightYellow(tv: TextView) {
            tv.setBackgroundColor(ContextCompat.getColor(this, R.color.warn_yellow))
            tv.setTextColor(ContextCompat.getColor(this, R.color.warn_yellow_text))
        }

        fun applyStatus(tv: TextView, rem: Int) {
            when {
                rem == 0 -> {
                    tv.setBackgroundResource(R.drawable.report_danger)
                    tv.setTextColor(ContextCompat.getColor(this, R.color.report_danger_text))
                    tv.compoundDrawablesRelative.forEach { d ->
                        d?.setTint(ContextCompat.getColor(this, R.color.report_danger_text))
                    }
                }
                rem <= soonThreshold -> {
                    tv.setBackgroundResource(R.drawable.report_warn)
                    tv.setTextColor(ContextCompat.getColor(this, R.color.report_warn_text))
                    tv.compoundDrawablesRelative.forEach { d ->
                        d?.setTint(ContextCompat.getColor(this, R.color.report_warn_text))
                    }
                }
                else -> {
                    tv.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    tv.setTextColor(resolveThemeColor(com.google.android.material.R.attr.colorOnSurface))
                    tv.compoundDrawablesRelative.forEach { d ->
                        d?.setTint(resolveThemeColor(com.google.android.material.R.attr.colorOnSurface))
                    }
                }
            }
        }
        applyStatus(tvSmall, remSmall)
        applyStatus(tvBig, remBig)
        applyStatus(tvOil, remOil)
    }


    private fun showUpdateKmDialog(carId: Long) {
        val input = EditText(this)
        input.inputType = InputType.TYPE_CLASS_NUMBER
        input.hint = "Unesi novu kilometražu"

        AlertDialog.Builder(this)
            .setTitle("Ažuriraj kilometražu")
            .setView(input)
            .setPositiveButton("Sačuvaj") { _, _ ->
                val newKm = input.text.toString().trim().toIntOrNull() ?: return@setPositiveButton

                lifecycleScope.launch {
                    val carDao = db.carDao()
                    val car = carDao.getById(carId) ?: return@launch

                    if (newKm < car.currentKm) return@launch

                    val now = System.currentTimeMillis()
                    carDao.update(car.copy(currentKm = newKm, updatedAt = now))

                    val updatedCar = carDao.getById(carId) ?: return@launch
                    renderKm(updatedCar.currentKm, updatedCar.updatedAt)
                    updateReport(updatedCar.currentKm, lastServices, tvSmall, tvBig, tvOil)
                }
            }
            .setNegativeButton("Otkaži", null)
            .show()
    }
    private fun formatDateTime(ms: Long): String {
        if (ms == 0L) return "—"
        val sdf = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale("sr", "RS"))
        return sdf.format(java.util.Date(ms))
    }

    private fun resolveThemeColor(attr: Int): Int {
        val outValue = TypedValue()
        theme.resolveAttribute(attr, outValue, true)
        return outValue.data
    }

    private fun renderKm(currentKm: Int, updatedAt: Long) {
        tvKm.text = "Kilometraža: $currentKm km"
        tvKmUpdated.text = "Ažurirano: ${formatDateTime(updatedAt)}"
    }


    companion object {
        const val EXTRA_CAR_ID = "extra_car_id"
    }
}

package rs.ac.singidunum.tf.autoservisplaner

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import rs.ac.singidunum.tf.autoservisplaner.data.db.AppDatabase
import rs.ac.singidunum.tf.autoservisplaner.data.entity.ServiceRecord
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class AddServiceActivity : AppCompatActivity() {
    private val db by lazy { AppDatabase.getInstance(this) }

    private var selectedType: String = "MALI"

    private val serviceTypes = listOf("MALI", "VELIKI", "ULJE")

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_service)

        val root = findViewById<android.view.View>(R.id.rootAddService)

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

        val sp = findViewById<Spinner>(R.id.spServiceType)
        val etKm = findViewById<EditText>(R.id.etKmAtService)
        val btnSave = findViewById<Button>(R.id.btnSaveService)

        sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, serviceTypes)

        sp.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                selectedType = serviceTypes[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedType = serviceTypes[0]
            }
        }

        btnSave.setOnClickListener {
            val km = etKm.text.toString().trim().toIntOrNull()

            if (km == null) {
                Toast.makeText(this, "Unesi kilometražu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val carId = intent.getLongExtra(EXTRA_CAR_ID, -1L)
                if (carId == -1L) return@launch

                val car = db.carDao().getById(carId) ?: return@launch

                val km = etKm.text.toString().trim().toIntOrNull()
                if (km == null) {
                    Toast.makeText(this@AddServiceActivity, "Unesi ispravnu kilometražu.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                if (km > car.currentKm) {
                    Toast.makeText(
                        this@AddServiceActivity,
                        "Kilometraža servisa ne može biti veća od trenutne kilometraže auta (${car.currentKm} km).",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                db.serviceDao().insert(
                    ServiceRecord(
                        carId = car.id,
                        kmAtService = km,
                        serviceType = selectedType,
                    )
                )

                finish()
            }

        }
    }

    companion object {
        const val EXTRA_CAR_ID = "extra_car_id"
    }
}

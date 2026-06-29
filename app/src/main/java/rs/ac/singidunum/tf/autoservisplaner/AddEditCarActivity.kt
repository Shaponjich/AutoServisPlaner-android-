package rs.ac.singidunum.tf.autoservisplaner

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import rs.ac.singidunum.tf.autoservisplaner.data.db.AppDatabase
import rs.ac.singidunum.tf.autoservisplaner.data.entity.Car
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View

class AddEditCarActivity : AppCompatActivity() {

    private val dao by lazy { AppDatabase.getInstance(this).carDao() }

    private lateinit var etNickname: EditText
    private lateinit var etMake: EditText
    private lateinit var etModel: EditText
    private lateinit var etYear: EditText
    private lateinit var etPlate: EditText
    private lateinit var etKm: EditText
    private lateinit var btnSave: Button

    private var editingCarId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_car)

        val root = findViewById<View>(R.id.rootAddCar)

        val initialPadding = intArrayOf(
            root.paddingLeft,
            root.paddingTop,
            root.paddingRight,
            root.paddingBottom
        )

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                initialPadding[0] + bars.left,
                initialPadding[1] + bars.top,
                initialPadding[2] + bars.right,
                initialPadding[3] + bars.bottom
            )
            insets
        }

        etNickname = findViewById(R.id.etNickname)
        etMake = findViewById(R.id.etMake)
        etModel = findViewById(R.id.etModel)
        etYear = findViewById(R.id.etYear)
        etPlate = findViewById(R.id.etPlate)
        etKm = findViewById(R.id.etKm)
        btnSave = findViewById(R.id.btnSave)

        editingCarId = intent.getLongExtra(EXTRA_CAR_ID, -1L).takeIf { it != -1L }

        editingCarId?.let { id ->
            lifecycleScope.launch {
                val car = dao.getById(id)
                if (car != null) {
                    etNickname.setText(car.nickname)
                    etMake.setText(car.make)
                    etModel.setText(car.model)
                    etYear.setText(car.year?.toString() ?: "")
                    etPlate.setText(car.plate ?: "")
                    etKm.setText(car.currentKm.toString())
                }
            }
        }

        btnSave.setOnClickListener {
            val nickname = etNickname.text.toString().trim()
            val make = etMake.text.toString().trim()
            val model = etModel.text.toString().trim()
            val year = etYear.text.toString().trim().toIntOrNull()
            val plate = etPlate.text.toString().trim().ifBlank { null }
            val km = etKm.text.toString().trim().toIntOrNull()

            if (nickname.isBlank() || make.isBlank() || model.isBlank() || km == null) {
                Toast.makeText(this, "Popuni: naziv, marka, model i kilometražu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                if (editingCarId == null) {
                    dao.insert(
                        Car(
                            nickname = nickname,
                            make = make,
                            model = model,
                            year = year,
                            plate = plate,
                            currentKm = km,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    Toast.makeText(this@AddEditCarActivity, "Sačuvano", Toast.LENGTH_SHORT).show()
                } else {
                    dao.update(
                        Car(
                            id = editingCarId!!,
                            nickname = nickname,
                            make = make,
                            model = model,
                            year = year,
                            plate = plate,
                            currentKm = km
                        )
                    )
                    Toast.makeText(this@AddEditCarActivity, "Izmenjeno", Toast.LENGTH_SHORT).show()
                }
                finish()
            }
        }
    }

    companion object {
        const val EXTRA_CAR_ID = "extra_car_id"
    }
}

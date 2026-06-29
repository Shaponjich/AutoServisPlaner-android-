package rs.ac.singidunum.tf.autoservisplaner.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import rs.ac.singidunum.tf.autoservisplaner.data.dao.CarDao
import rs.ac.singidunum.tf.autoservisplaner.data.dao.ServiceDao
import rs.ac.singidunum.tf.autoservisplaner.data.entity.Car
import rs.ac.singidunum.tf.autoservisplaner.data.entity.ServiceRecord
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(entities = [Car::class, ServiceRecord::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun carDao(): CarDao
    abstract fun serviceDao(): ServiceDao

    companion object {
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cars ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autoservis_db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

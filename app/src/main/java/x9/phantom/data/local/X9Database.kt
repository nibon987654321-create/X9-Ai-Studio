package x9.phantom.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CalculationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class X9Database : RoomDatabase() {
    abstract fun calculationDao(): CalculationDao

    companion object {
        @Volatile
        private var instance: X9Database? = null

        fun getInstance(context: Context): X9Database {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    X9Database::class.java,
                    "x9_calculator.db"
                ).build().also { instance = it }
            }
        }
    }
}

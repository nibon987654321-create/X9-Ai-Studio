package x9.phantom.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculations")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val resultRaw: String,
    val resultFormatted: String,
    val timestamp: Long = System.currentTimeMillis()
)

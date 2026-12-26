package x9.phantom.data.repository

import kotlinx.coroutines.flow.Flow
import x9.phantom.data.local.CalculationDao
import x9.phantom.data.local.CalculationEntity

class HistoryRepository(private val dao: CalculationDao) {
    val calculations: Flow<List<CalculationEntity>> = dao.getAllCalculations()

    suspend fun saveCalculation(expression: String, resultRaw: String, resultFormatted: String) {
        dao.insertCalculation(
            CalculationEntity(
                expression = expression,
                resultRaw = resultRaw,
                resultFormatted = resultFormatted,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteEntry(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}

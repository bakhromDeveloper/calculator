package uz.bakhrom.calculator.data

import kotlinx.coroutines.flow.Flow

/** Tarix yozuvlari ustidagi amallar. */
class HistoryRepository(private val dao: HistoryDao) {

    val history: Flow<List<HistoryEntry>> = dao.observeAll()

    suspend fun add(expression: String, result: String) {
        dao.insert(HistoryEntry(expression = expression, result = result))
        dao.trim()
    }

    suspend fun remove(entry: HistoryEntry) = dao.delete(entry)

    suspend fun clear() = dao.clear()
}

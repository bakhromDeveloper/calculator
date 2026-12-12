package uz.bakhrom.calculator.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Tarixda saqlanadigan yozuvlarning maksimal soni. */
const val HISTORY_LIMIT = 100

@Dao
interface HistoryDao {
    /** Eng yangisi birinchi bo'lib, oxirgi 100 ta yozuv. */
    @Query("SELECT * FROM history ORDER BY createdAt DESC, id DESC LIMIT 100")
    fun observeAll(): Flow<List<HistoryEntry>>

    @Insert
    suspend fun insert(entry: HistoryEntry): Long

    @Delete
    suspend fun delete(entry: HistoryEntry)

    @Query("DELETE FROM history")
    suspend fun clear()

    /** Limitdan oshib ketgan eski yozuvlarni o'chiradi. */
    @Query(
        "DELETE FROM history WHERE id NOT IN " +
            "(SELECT id FROM history ORDER BY createdAt DESC, id DESC LIMIT 100)"
    )
    suspend fun trim()
}

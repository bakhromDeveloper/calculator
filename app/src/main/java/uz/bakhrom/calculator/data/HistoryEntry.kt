package uz.bakhrom.calculator.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Bazada saqlanadigan bitta hisob-kitob yozuvi. */
@Entity(tableName = "history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Kiritilgan ifoda, masalan "12+8×2". */
    val expression: String,
    /** Hisoblangan natija, masalan "28". */
    val result: String,
    /** Yozuv yaratilgan vaqt (epoch millisekund). */
    val createdAt: Long = System.currentTimeMillis(),
)

package uz.bakhrom.calculator.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [HistoryEntry::class], version = 1, exportSchema = false)
abstract class CalculatorDatabase : RoomDatabase() {

    abstract fun historyDao(): HistoryDao

    companion object {
        private const val NAME = "calculator.db"

        @Volatile
        private var instance: CalculatorDatabase? = null

        fun get(context: Context): CalculatorDatabase =
            instance ?: synchronized(this) {
                instance ?: Room
                    .databaseBuilder(
                        context.applicationContext,
                        CalculatorDatabase::class.java,
                        NAME,
                    )
                    .build()
                    .also { instance = it }
            }
    }
}

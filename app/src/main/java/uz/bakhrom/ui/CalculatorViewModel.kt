package uz.bakhrom.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.bakhrom.data.CalculatorDatabase
import uz.bakhrom.data.HistoryEntry
import uz.bakhrom.data.HistoryRepository

/** Tarixni Room bazasidan o'qiydi va unga yangi yozuvlarni qo'shadi. */
class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HistoryRepository(CalculatorDatabase.get(application).historyDao())

    val history: StateFlow<List<HistoryEntry>> = repository.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList(),
        )

    fun save(expression: String, result: String) {
        viewModelScope.launch { repository.add(expression, result) }
    }

    fun remove(entry: HistoryEntry) {
        viewModelScope.launch { repository.remove(entry) }
    }

    fun clear() {
        viewModelScope.launch { repository.clear() }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

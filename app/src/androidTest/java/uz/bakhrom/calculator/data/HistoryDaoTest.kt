package uz.bakhrom.calculator.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryDaoTest {

    private lateinit var database: CalculatorDatabase
    private lateinit var repository: HistoryRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, CalculatorDatabase::class.java).build()
        repository = HistoryRepository(database.historyDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun saqlanganYozuvlarEngYangisidanBoshlabQaytadi() = runBlocking {
        repository.add("12+8", "20")
        repository.add("4×6", "24")

        val entries = repository.history.first()

        assertEquals(listOf("4×6", "12+8"), entries.map { it.expression })
        assertEquals(listOf("24", "20"), entries.map { it.result })
    }

    @Test
    fun yozuvniOchirishMumkin() = runBlocking {
        repository.add("1+1", "2")
        repository.add("2+2", "4")

        repository.remove(repository.history.first().first())

        assertEquals(listOf("1+1"), repository.history.first().map { it.expression })
    }

    @Test
    fun tozalashBarchaYozuvlarniOchiradi() = runBlocking {
        repository.add("1+1", "2")
        repository.add("2+2", "4")

        repository.clear()

        assertTrue(repository.history.first().isEmpty())
    }

    @Test
    fun limitdanOshganEskiYozuvlarSaqlanmaydi() = runBlocking {
        repeat(HISTORY_LIMIT + 5) { index -> repository.add("$index+0", "$index") }

        val entries = repository.history.first()

        assertEquals(HISTORY_LIMIT, entries.size)
        assertEquals("${HISTORY_LIMIT + 4}+0", entries.first().expression)
        assertEquals("5+0", entries.last().expression)
    }
}

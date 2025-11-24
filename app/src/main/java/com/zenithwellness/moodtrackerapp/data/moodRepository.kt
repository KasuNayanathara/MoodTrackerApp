package com.zenithwellness.moodtrackerapp.data



import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class MoodRepository(private val moodDao: MoodDao) {
    val allEntries: Flow<List<MoodEntry>> = moodDao.getAllEntries()

    suspend fun insertEntry(entry: MoodEntry) {
        moodDao.insertEntry(entry)
    }

    suspend fun updateEntry(entry: MoodEntry) {
        moodDao.updateEntry(entry)
    }

    suspend fun deleteEntry(entry: MoodEntry) {
        moodDao.deleteEntry(entry)
    }

    fun getLastWeekEntries(): Flow<List<MoodEntry>> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val startDate = SimpleDateFormat("dd MMM yyyy, hh:mm a").format(calendar.time)
        return moodDao.getEntriesFromLastWeek(startDate)
    }
}
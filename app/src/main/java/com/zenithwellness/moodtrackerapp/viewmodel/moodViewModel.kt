package com.zenithwellness.moodtrackerapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zenithwellness.moodtrackerapp.data.MoodEntry
import com.zenithwellness.moodtrackerapp.data.MoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MoodViewModel(private val repository: MoodRepository) : ViewModel() {

    val moodEntries = repository.allEntries

    private val _selectedMoodEntry = MutableStateFlow<MoodEntry?>(null)
    val selectedMoodEntry: StateFlow<MoodEntry?> = _selectedMoodEntry.asStateFlow()

    val availableMoods = listOf(
        "Happy 😊" to 0xFFF8BBD0,
        "Calm 🙂" to 0xFFB3E5FC,
        "Neutral 😐" to 0xFFC8E6C9,
        "Sad 😟" to 0xFFA5D6A7,
        "Anxious 😬" to 0xFFFFE0B2
    )

    fun addMoodEntry(mood: String) {
        viewModelScope.launch {
            repository.insertEntry(MoodEntry(mood = mood))
        }
    }

    fun deleteMoodEntry(entry: MoodEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }

    fun updateMoodEntry(entry: MoodEntry) {
        viewModelScope.launch {
            repository.updateEntry(entry)
        }
    }

    fun selectMoodEntry(entry: MoodEntry) {
        _selectedMoodEntry.value = entry
    }

    fun clearSelectedMoodEntry() {
        _selectedMoodEntry.value = null
    }
}
package com.zenithwellness.moodtrackerapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zenithwellness.moodtrackerapp.data.MoodEntry
import com.zenithwellness.moodtrackerapp.ui.components.MoodSelector
import com.zenithwellness.moodtrackerapp.viewmodel.MoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodDetailScreen(
    entry: MoodEntry,
    onNavigateBack: () -> Unit,
    viewModel: MoodViewModel
) {
    var currentEntry by remember { mutableStateOf(entry) }
    var noteText by remember { mutableStateOf(entry.note) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mood Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    val updatedEntry = currentEntry.copy(note = noteText)
                    viewModel.updateMoodEntry(updatedEntry)
                    onNavigateBack()
                },
                text = { Text("Save Changes") },
                icon = { Icon(Icons.Filled.Save, "Save Changes") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Current selection display
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Current Mood:",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = currentEntry.mood,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = currentEntry.timestamp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Mood selector for changing mood
            Text(
                text = "Change Mood:",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            MoodSelector(
                availableMoods = viewModel.availableMoods,
                onMoodSelected = { newMood ->
                    currentEntry = currentEntry.copy(mood = newMood)
                },
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Note section
            Text(
                text = "Add a note:",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                placeholder = { Text("How are you feeling? Any thoughts you'd like to share?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                singleLine = false,
                maxLines = 4
            )
        }
    }
}

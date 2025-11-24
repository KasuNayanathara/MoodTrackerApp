package com.zenithwellness.moodtrackerapp.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zenithwellness.moodtrackerapp.data.MoodEntry
import com.zenithwellness.moodtrackerapp.ui.components.EmptyState
import com.zenithwellness.moodtrackerapp.ui.components.MoodHistory
import com.zenithwellness.moodtrackerapp.ui.components.MoodSelector
import com.zenithwellness.moodtrackerapp.viewmodel.MoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MoodViewModel = viewModel(),
    onNavigateToDetail: (MoodEntry) -> Unit,
    onNavigateToReport: () -> Unit
) {
    val moodEntries by viewModel.moodEntries.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Daily Mood Tracker") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToReport,
                icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                text = { Text("Weekly Report") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Mood Selector Section
            MoodSelector(
                availableMoods = viewModel.availableMoods,
                onMoodSelected = { mood -> viewModel.addMoodEntry(mood) },
                modifier = Modifier.padding(10.dp)
            )

            // Mood History Section
            if (moodEntries.isEmpty()) {
                EmptyState(modifier = Modifier.weight(1f))
            } else {
                MoodHistory(
                    moodEntries = moodEntries,
                    onEntryClick = onNavigateToDetail,
                    onDeleteEntry = { entry -> viewModel.deleteMoodEntry(entry) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
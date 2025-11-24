package com.zenithwellness.moodtrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zenithwellness.moodtrackerapp.data.MoodDatabase
import com.zenithwellness.moodtrackerapp.data.MoodRepository
import com.zenithwellness.moodtrackerapp.ui.MoodDetailScreen
import com.zenithwellness.moodtrackerapp.ui.WeeklyReportScreen
import com.zenithwellness.moodtrackerapp.ui.theme.MainScreen
import com.zenithwellness.moodtrackerapp.viewmodel.MoodViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = MoodDatabase.getDatabase(applicationContext)
        val repository = MoodRepository(database.moodDao())

        setContent {
            MoodTrackerApp(repository)
        }
    }
}

@Composable
fun MoodTrackerApp(repository: MoodRepository) {
    val navController = rememberNavController()

    val viewModel: MoodViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MoodViewModel(repository) as T
            }
        }
    )

    NavHost(
        navController = navController,
        startDestination = "main"
    ) {
        composable("main") {
            MainScreen(
                viewModel = viewModel,
                onNavigateToDetail = { entry ->
                    viewModel.selectMoodEntry(entry)
                    navController.navigate("detail")
                },
                onNavigateToReport = {
                    navController.navigate("report")
                }
            )
        }

        composable("detail") {
            val selectedEntry = viewModel.selectedMoodEntry.collectAsState()
            selectedEntry.value?.let { entry ->
                MoodDetailScreen(
                    entry = entry,
                    onNavigateBack = {
                        viewModel.clearSelectedMoodEntry()
                        navController.popBackStack()
                    },
                    viewModel = viewModel
                )
            }
        }

        composable("report") {
            WeeklyReportScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}
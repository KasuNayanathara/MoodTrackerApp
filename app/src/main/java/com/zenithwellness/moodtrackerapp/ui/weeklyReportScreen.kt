package com.zenithwellness.moodtrackerapp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.* 
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zenithwellness.moodtrackerapp.viewmodel.MoodViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyReportScreen(
    onNavigateBack: () -> Unit,
    viewModel: MoodViewModel
) {
    val moodEntries by viewModel.moodEntries.collectAsState(initial = emptyList())

    val weeklyData = moodEntries
        .groupBy { it.mood }
        .mapValues { (_, entries) -> entries.size }

    val moodColorMap = viewModel.availableMoods.toMap()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Weekly Mood Report") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (weeklyData.isNotEmpty()) {
                // Simple Bar Chart
                Text(
                    text = "Mood Frequency",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                SimpleBarChart(
                    data = weeklyData,
                    moodColors = moodColorMap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Mood List
                Text(
                    text = "Breakdown",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                weeklyData.entries.sortedByDescending { it.value }.forEach { (mood, count) ->
                    MoodStatRow(mood = mood, count = count)
                }

            } else {
                EmptyReportState()
            }
        }
    }
}

@Composable
fun SimpleBarChart(data: Map<String, Int>, moodColors: Map<String, Long>, modifier: Modifier = Modifier) {
    val maxValue = data.values.maxOrNull() ?: 1
    val barWidth = 40.dp
    val spacing = 16.dp

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val totalBars = data.size
            val totalWidth = (barWidth * totalBars + spacing * (totalBars - 1)).toPx()
            val startX = (canvasWidth - totalWidth) / 2

            data.entries.forEachIndexed { index, (mood, value) ->
                val barHeight = (value.toFloat() / maxValue) * canvasHeight * 0.8f
                val barX = startX + index * (barWidth + spacing).toPx()
                val barY = canvasHeight - barHeight

                // Draw bar
                drawRect(
                    color = Color(moodColors[mood] ?: 0xFF000000),
                    topLeft = Offset(barX, barY),
                    size = androidx.compose.ui.geometry.Size(barWidth.toPx(), barHeight)
                )

                // Draw value label
                drawIntoCanvas {
                    it.nativeCanvas.drawText(
                        value.toString(),
                        barX + barWidth.toPx() / 2,
                        barY - 20f,
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.BLACK
                            textSize = 24f
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MoodStatRow(mood: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = mood,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "$count entries",
            style = MaterialTheme.typography.bodyMedium
        )
    }

    Divider(modifier = Modifier.fillMaxWidth())
}

@Composable
fun EmptyReportState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No Weekly Data",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Continue logging your moods to see weekly insights and patterns!",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

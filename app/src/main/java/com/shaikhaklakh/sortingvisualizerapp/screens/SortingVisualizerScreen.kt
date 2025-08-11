package com.shaikhaklakh.sortingvisualizerapp.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shaikhaklakh.sortingvisualizerapp.screens.SortingViewModel
import com.shaikhaklakh.sortingvisualizerapp.data.model.ElementState
import com.shaikhaklakh.sortingvisualizerapp.data.model.SortingAlgorithm
import com.shaikhaklakh.sortingvisualizerapp.data.model.SortingElement

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortingVisualizerScreen(
    viewModel: SortingViewModel = viewModel()
) {
    val elements by viewModel.elements
    val isPlaying by viewModel.isPlaying
    val isSorted by viewModel.isSorted
    val currentAlgorithm by viewModel.currentAlgorithm
    val speed by viewModel.speed
    val arraySize by viewModel.arraySize

    // Handle sorting execution
    LaunchedEffect(isPlaying, currentAlgorithm) {
        if (isPlaying) {
            when (currentAlgorithm) {
                SortingAlgorithm.BUBBLE_SORT -> viewModel.bubbleSort()
                SortingAlgorithm.SELECTION_SORT -> viewModel.selectionSort()
                SortingAlgorithm.INSERTION_SORT -> viewModel.insertionSort()
                SortingAlgorithm.QUICK_SORT -> viewModel.quickSort()
                SortingAlgorithm.MERGE_SORT -> viewModel.mergeSort()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        Text(
            text = "Sorting Algorithm Visualizer",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Visualization Area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                SortingVisualization(elements = elements)
            }
        }

        // Controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Algorithm Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Algorithm: ",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(80.dp)
                    )

                    var expanded by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = currentAlgorithm.displayName,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            enabled = !isPlaying
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            SortingAlgorithm.entries.forEach { algorithm ->
                                DropdownMenuItem(
                                    text = { Text(algorithm.displayName) },
                                    onClick = {
                                        viewModel.updateAlgorithm(algorithm)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Array Size Control
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Size: $arraySize",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(80.dp)
                    )
                    Slider(
                        value = arraySize.toFloat(),
                        onValueChange = { viewModel.updateArraySize(it.toInt()) },
                        valueRange = 10f..100f,
                        steps = 17,
                        enabled = !isPlaying,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Speed Control
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Speed:",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(80.dp)
                    )
                    Slider(
                        value = (300 - speed).toFloat(),
                        onValueChange = { viewModel.updateSpeed((300 - it).toLong()) },
                        valueRange = 50f..250f,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Control Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isPlaying) {
                                viewModel.stopSorting()
                            } else {
                                viewModel.startSorting()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isSorted
                    ) {
                        Text(if (isPlaying) "Stop" else "Start")
                    }

                    OutlinedButton(
                        onClick = { viewModel.resetArray() },
                        modifier = Modifier.weight(1f),
                        enabled = !isPlaying
                    ) {
                        Text("Reset")
                    }
                }
            }
        }

        // Legend
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem("Normal", Color(0xFF64B5F6))
                LegendItem("Comparing", Color(0xFFFFB74D))
                LegendItem("Swapping", Color(0xFFE57373))
                LegendItem("Sorted", Color(0xFF81C784))
                LegendItem("Pivot", Color(0xFFBA68C8))
            }
        }
    }
}

@Composable
fun SortingVisualization(
    elements: List<SortingElement>
) {
    // Pre-calculate all animated values outside of Canvas
    val animatedElements = elements.map { element ->
        val maxValue = elements.maxOfOrNull { it.value } ?: 1
        val targetHeight = element.value.toFloat() / maxValue

        val animatedHeight by animateFloatAsState(
            targetValue = targetHeight,
            animationSpec = tween(durationMillis = 300),
            label = "height_${element.value}"
        )

        val color = when (element.state) {
            ElementState.NORMAL -> Color(0xFF64B5F6)
            ElementState.COMPARING -> Color(0xFFFFB74D)
            ElementState.SWAPPING -> Color(0xFFE57373)
            ElementState.SORTED -> Color(0xFF81C784)
            ElementState.PIVOT -> Color(0xFFBA68C8)
        }

        val animatedColor by animateColorAsState(
            targetValue = color,
            animationSpec = tween(durationMillis = 200),
            label = "color_${element.value}"
        )

        AnimatedElement(animatedHeight, animatedColor)
    }

    Canvas(
        modifier = Modifier.fillMaxSize()
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val barWidth = canvasWidth / elements.size

        animatedElements.forEachIndexed { index, animatedElement ->
            val barHeight = animatedElement.height * canvasHeight * 0.9f

            drawRect(
                color = animatedElement.color,
                topLeft = Offset(
                    x = index * barWidth + barWidth * 0.1f,
                    y = canvasHeight - barHeight
                ),
                size = Size(
                    width = barWidth * 0.8f,
                    height = barHeight
                )
            )
        }
    }
}

// Data class to hold animated values
private data class AnimatedElement(
    val height: Float,
    val color: Color
)

@Composable
fun LegendItem(
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Text(
            text = label,
            fontSize = 10.sp
        )
    }
}
package com.beitir.gd.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beitir.gd.ui.viewmodel.RconViewModel

@Composable
fun WorldScreen(viewModel: RconViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("World Management", style = MaterialTheme.typography.headlineMedium)
        }
        
        item {
            WorldCategory("Time & Weather") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorldButton("Day", Modifier.weight(1f)) { viewModel.sendCommand("time set day") }
                    WorldButton("Night", Modifier.weight(1f)) { viewModel.sendCommand("time set night") }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WorldButton("Clear", Modifier.weight(1f)) { viewModel.sendCommand("weather clear") }
                    WorldButton("Rain", Modifier.weight(1f)) { viewModel.sendCommand("weather rain") }
                }
            }
        }
        
        item {
            WorldCategory("Difficulty") {
                var difficulty by remember { mutableStateOf(1f) }
                val difficulties = listOf("Peaceful", "Easy", "Normal", "Hard")
                Slider(
                    value = difficulty,
                    onValueChange = { difficulty = it },
                    valueRange = 0f..3f,
                    steps = 2
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    difficulties.forEachIndexed { index, name ->
                        Text(name, fontSize = 10.sp, fontWeight = if (difficulty.toInt() == index) FontWeight.Bold else FontWeight.Normal)
                    }
                }
                Button(
                    onClick = { viewModel.sendCommand("difficulty ${difficulties[difficulty.toInt()].lowercase()}") },
                    modifier = Modifier.align(Alignment.End).padding(top = 8.dp)
                ) { Text("Set Difficulty") }
            }
        }

        item {
            WorldCategory("Game Rules") {
                GameRuleToggle("keepInventory", viewModel)
                GameRuleToggle("mobGriefing", viewModel)
                GameRuleToggle("doDaylightCycle", viewModel)
                GameRuleToggle("doFireTick", viewModel)
            }
        }
    }
}

@Composable
fun WorldCategory(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun WorldButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(8.dp)) {
        Text(text)
    }
}

@Composable
fun GameRuleToggle(rule: String, viewModel: RconViewModel) {
    var checked by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(rule)
        Switch(
            checked = checked,
            onCheckedChange = { 
                checked = it
                viewModel.sendCommand("gamerule $rule $it")
            }
        )
    }
}

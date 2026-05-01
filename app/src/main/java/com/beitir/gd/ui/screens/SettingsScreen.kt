package com.beitir.gd.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.beitir.gd.R
import com.beitir.gd.data.model.ThemeMode
import com.beitir.gd.ui.viewmodel.RconViewModel

@Composable
fun SettingsScreen(viewModel: RconViewModel) {
    val settings by viewModel.settings.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.title_theme), style = MaterialTheme.typography.titleLarge)
        ThemeMode.values().forEach { mode ->
            val labelRes = when(mode) {
                ThemeMode.LIGHT -> R.string.theme_light
                ThemeMode.DARK -> R.string.theme_dark
                ThemeMode.OLED -> R.string.theme_oled
                ThemeMode.AUTO -> R.string.theme_auto
            }
            Row(
                Modifier.fillMaxWidth().height(56.dp)
                    .selectable(
                        selected = (settings.themeMode == mode),
                        onClick = { viewModel.updateSettings(settings.copy(themeMode = mode)) }
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = (settings.themeMode == mode), onClick = null)
                Text(text = stringResource(labelRes), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(stringResource(R.string.title_language), style = MaterialTheme.typography.titleLarge)
        val languages = listOf("en" to "English", "ru" to "Русский")
        languages.forEach { (code, name) ->
            Row(
                Modifier.fillMaxWidth().height(56.dp)
                    .selectable(
                        selected = (settings.language == code),
                        onClick = { viewModel.updateSettings(settings.copy(language = code)) }
                    )
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = (settings.language == code), onClick = null)
                Text(text = name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp))
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "© Beitir",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

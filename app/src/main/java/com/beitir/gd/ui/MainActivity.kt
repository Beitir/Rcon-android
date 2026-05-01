package com.beitir.gd.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.beitir.gd.R
import com.beitir.gd.data.model.ConnectionState
import com.beitir.gd.data.model.ThemeMode
import com.beitir.gd.ui.screens.*
import com.beitir.gd.ui.viewmodel.RconViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: RconViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by viewModel.settings.collectAsState()
            
            val locale = Locale(settings.language)
            val configuration = resources.configuration
            configuration.setLocale(locale)
            resources.updateConfiguration(configuration, resources.displayMetrics)

            val isDark = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK, ThemeMode.OLED -> true
                ThemeMode.AUTO -> isSystemInDarkTheme()
            }
            
            val colorScheme = if (isDark) {
                if (settings.themeMode == ThemeMode.OLED) {
                    darkColorScheme(
                        primary = Color(0xFF81C784),
                        secondary = Color(0xFF4DB6AC),
                        background = Color.Black,
                        surface = Color.Black,
                        onBackground = Color.White,
                        onSurface = Color.White
                    )
                } else {
                    darkColorScheme(
                        primary = Color(0xFF81C784),
                        secondary = Color(0xFF4DB6AC),
                        background = Color(0xFF121212),
                        surface = Color(0xFF1E1E1E),
                        onBackground = Color(0xFFE0E0E0),
                        onSurface = Color(0xFFE0E0E0)
                    )
                }
            } else {
                lightColorScheme(
                    primary = Color(0xFF2E7D32),
                    secondary = Color(0xFF00695C),
                    background = Color(0xFFF5F5F5),
                    surface = Color.White,
                    onBackground = Color(0xFF212121),
                    onSurface = Color(0xFF212121),
                    surfaceVariant = Color(0xFFE0E0E0),
                    onSurfaceVariant = Color(0xFF424242)
                )
            }

            MaterialTheme(colorScheme = colorScheme) {
                MainContent(viewModel)
            }
        }
    }
}

@Composable
fun MainContent(viewModel: RconViewModel) {
    val connectionState by viewModel.connectionState.collectAsState()
    
    AnimatedContent(targetState = connectionState is ConnectionState.Connected, label = "main") { isConnected ->
        if (isConnected) {
            MainScaffold(viewModel)
        } else {
            AuthScreen(viewModel) {}
        }
    }
}

@Composable
fun MainScaffold(viewModel: RconViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Terminal, null) },
                    label = { Text(stringResource(R.string.tab_console)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Folder, null) },
                    label = { Text(stringResource(R.string.tab_files)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Public, null) },
                    label = { Text(stringResource(R.string.tab_world)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text(stringResource(R.string.tab_settings)) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { viewModel.disconnect() },
                    icon = { Icon(Icons.Default.Logout, null) },
                    label = { Text("Exit") }
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> ConsoleScreen(viewModel)
                1 -> FtpScreen(viewModel)
                2 -> WorldScreen(viewModel)
                3 -> SettingsScreen(viewModel)
            }
        }
    }
}

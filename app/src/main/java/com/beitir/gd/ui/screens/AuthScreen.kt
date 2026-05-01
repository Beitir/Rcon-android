package com.beitir.gd.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beitir.gd.R
import com.beitir.gd.data.model.ConnectionState
import com.beitir.gd.data.model.ServerConfig
import com.beitir.gd.ui.viewmodel.RconViewModel
import java.util.UUID

@Composable
fun AuthScreen(viewModel: RconViewModel, onConnected: () -> Unit) {
    var showSplash by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1500)
        showSplash = false
    }

    if (showSplash) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Text("RCON PRO", color = Color.White, fontSize = 40.sp, letterSpacing = 8.sp)
        }
    } else {
        AuthContent(viewModel, onConnected)
    }
}

@Composable
fun AuthContent(viewModel: RconViewModel, onConnected: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var ftpUser by remember { mutableStateOf("") }
    var ftpPass by remember { mutableStateOf("") }

    val savedServers by viewModel.savedServers.collectAsState()
    val state by viewModel.connectionState.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.btn_connect),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 32.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.label_server_name)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = host,
            onValueChange = { host = it },
            label = { Text(stringResource(R.string.label_host)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = port,
            onValueChange = { port = it },
            label = { Text(stringResource(R.string.label_port)) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.label_password)) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )
        
        Spacer(Modifier.height(16.dp))
        Text("FTP Settings (Optional)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        OutlinedTextField(
            value = ftpUser,
            onValueChange = { ftpUser = it },
            label = { Text("FTP Username") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = ftpPass,
            onValueChange = { ftpPass = it },
            label = { Text("FTP Password") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation()
        )

        Button(
            onClick = {
                viewModel.connect(ServerConfig(UUID.randomUUID().toString(), name, host, port.toIntOrNull() ?: 25575, password, host, 21, ftpUser, ftpPass))
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
                .height(56.dp),
            enabled = state !is ConnectionState.Connecting && host.isNotBlank() && password.isNotBlank()
        ) {
            if (state is ConnectionState.Connecting) CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary) 
            else Text(stringResource(R.string.btn_connect))
        }

        if (savedServers.isNotEmpty()) {
            Text(
                stringResource(R.string.title_saved_connections),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )
            savedServers.forEach { server ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    onClick = { viewModel.connect(server) }
                ) {
                    Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(server.name, style = MaterialTheme.typography.bodyLarge)
                            Text(server.host, style = MaterialTheme.typography.bodySmall)
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.Red)
                                .clickable { viewModel.deleteServer(server.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "© Beitir",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}

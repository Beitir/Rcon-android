package com.beitir.gd.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.beitir.gd.ui.viewmodel.RconViewModel
import org.apache.commons.net.ftp.FTPFile
import kotlinx.coroutines.launch

@Composable
fun FtpScreen(viewModel: RconViewModel) {
    val files by viewModel.ftpFiles.collectAsState()
    val scope = rememberCoroutineScope()
    var currentPath by remember { mutableStateOf("/") }
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(false) }
    
    var editingFile by remember { mutableStateOf<Pair<String, String>?>(null) }

    LaunchedEffect(currentPath) {
        isLoading = true
        viewModel.refreshFtpFiles(currentPath)
        isLoading = false
    }

    if (editingFile != null) {
        FileEditor(
            path = editingFile!!.first,
            content = editingFile!!.second,
            onSave = { path, content ->
                scope.launch {
                    viewModel.saveFtpFile(path, content).onSuccess {
                        Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
                        editingFile = null
                    }.onFailure {
                        Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { editingFile = null }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Path: $currentPath", style = MaterialTheme.typography.bodyMedium, maxLines = 1, modifier = Modifier.weight(1f))
            Row {
                if (currentPath != "/") {
                    IconButton(onClick = {
                        val parent = currentPath.substringBeforeLast("/").ifEmpty { "/" }
                        currentPath = parent
                    }) { Icon(Icons.Default.ArrowBack, null) }
                }
                IconButton(onClick = { 
                    scope.launch { 
                        isLoading = true
                        viewModel.refreshFtpFiles(currentPath)
                        isLoading = false
                    } 
                }) {
                    Icon(Icons.Default.Refresh, null)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (files.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Empty or No Connection")
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(files) { file ->
                    FtpFileItem(
                        file = file,
                        onClick = {
                            if (file.isDirectory) {
                                currentPath = if (currentPath.endsWith("/")) "$currentPath${file.name}" else "$currentPath/${file.name}"
                            } else {
                                val fullPath = if (currentPath.endsWith("/")) "$currentPath${file.name}" else "$currentPath/${file.name}"
                                scope.launch {
                                    isLoading = true
                                    viewModel.readFtpFile(fullPath).onSuccess {
                                        editingFile = fullPath to it
                                    }.onFailure {
                                        Toast.makeText(context, "Cannot read file", Toast.LENGTH_SHORT).show()
                                    }
                                    isLoading = false
                                }
                            }
                        },
                        onDelete = {
                            val fullPath = if (currentPath.endsWith("/")) "$currentPath${file.name}" else "$currentPath/${file.name}"
                            scope.launch {
                                viewModel.deleteFtpFile(fullPath).onSuccess {
                                    viewModel.refreshFtpFiles(currentPath)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FtpFileItem(file: FTPFile, onClick: () -> Unit, onDelete: () -> Unit) {
    ListItem(
        headlineContent = { Text(file.name) },
        supportingContent = { Text("${file.size} bytes") },
        leadingContent = {
            Icon(
                if (file.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                null,
                tint = if (file.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
        },
        trailingContent = {
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }
        },
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
fun FileEditor(path: String, content: String, onSave: (String, String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(content) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editing: ${path.substringAfterLast("/")}") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().height(400.dp),
                textStyle = MaterialTheme.typography.bodySmall
            )
        },
        confirmButton = {
            Button(onClick = { onSave(path, text) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

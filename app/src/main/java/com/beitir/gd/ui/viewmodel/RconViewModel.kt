package com.beitir.gd.ui.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.beitir.gd.data.model.AppSettings
import com.beitir.gd.data.model.ConnectionState
import com.beitir.gd.data.model.ServerConfig
import com.beitir.gd.data.model.ThemeMode
import com.beitir.gd.data.repository.FtpRepository
import com.beitir.gd.data.repository.RconRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.apache.commons.net.ftp.FTPFile
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class RconViewModel(application: Application) : AndroidViewModel(application) {

    private val rconRepo = RconRepository(application)
    private val ftpRepo = FtpRepository()

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _consoleLogs = MutableStateFlow<List<AnnotatedString>>(emptyList())
    val consoleLogs: StateFlow<List<AnnotatedString>> = _consoleLogs

    private val _ftpFiles = MutableStateFlow<List<FTPFile>>(emptyList())
    val ftpFiles: StateFlow<List<FTPFile>> = _ftpFiles

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings

    private val _savedServers = MutableStateFlow<List<ServerConfig>>(emptyList())
    val savedServers: StateFlow<List<ServerConfig>> = _savedServers

    private var currentConfig: ServerConfig? = null
    private val dateFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    init {
        loadSavedServers()
    }

    private fun loadSavedServers() {
        viewModelScope.launch {
            _savedServers.value = rconRepo.getAllSavedServers()
        }
    }

    fun connect(config: ServerConfig) {
        currentConfig = config
        viewModelScope.launch {
            _connectionState.value = ConnectionState.Connecting
            val rconResult = rconRepo.connectToServer(config)
            if (rconResult.isSuccess) {
                _connectionState.value = ConnectionState.Connected(config.name)
                rconRepo.saveServerConfig(config)
                loadSavedServers()
                addLog("§aConnected to ${config.name}")
                ftpRepo.connect(config)
                refreshFtpFiles()
            } else {
                _connectionState.value = ConnectionState.Error(rconResult.exceptionOrNull()?.message ?: "Unknown error")
            }
        }
    }

    fun disconnect() {
        rconRepo.disconnectFromServer()
        ftpRepo.disconnect()
        _connectionState.value = ConnectionState.Disconnected
        currentConfig = null
    }

    fun sendCommand(cmd: String) {
        if (cmd.isBlank()) return
        addLog("§6> $cmd")
        viewModelScope.launch {
            rconRepo.sendCommand(cmd).onSuccess { response ->
                if (response.isNotBlank()) addLog(response)
            }.onFailure {
                addLog("§cConnection lost")
                disconnect()
            }
        }
    }

    private fun addLog(message: String) {
        val timestamp = LocalDateTime.now().format(dateFormatter)
        val annotated = parseMinecraftColors("[$timestamp] $message")
        val current = _consoleLogs.value.toMutableList()
        current.add(annotated)
        if (current.size > 1000) current.removeAt(0)
        _consoleLogs.value = current
    }

    fun clearLogs() {
        _consoleLogs.value = emptyList()
    }

    suspend fun refreshFtpFiles(path: String = "/") {
        ftpRepo.listFiles(path).onSuccess {
            _ftpFiles.value = it
        }
    }

    suspend fun readFtpFile(path: String): Result<String> {
        return ftpRepo.readFile(path)
    }

    suspend fun saveFtpFile(path: String, content: String): Result<Unit> {
        return ftpRepo.saveFile(path, content)
    }

    suspend fun deleteFtpFile(path: String): Result<Unit> {
        return ftpRepo.deleteFile(path)
    }

    fun updateSettings(newSettings: AppSettings) {
        _settings.value = newSettings
    }

    fun deleteServer(id: String) {
        rconRepo.deleteServerConfig(id)
        loadSavedServers()
    }

    private fun parseMinecraftColors(text: String): AnnotatedString {
        return buildAnnotatedString {
            var i = 0
            var currentColor = Color.White
            var isBold = false
            while (i < text.length) {
                if (text[i] == '§' && i + 1 < text.length) {
                    val code = text[i + 1].lowercaseChar()
                    currentColor = when (code) {
                        '0' -> Color.Black
                        '1' -> Color(0xFF0000AA)
                        '2' -> Color(0xFF00AA00)
                        '3' -> Color(0xFF00AAAA)
                        '4' -> Color(0xFFAA0000)
                        '5' -> Color(0xFFAA00AA)
                        '6' -> Color(0xFFFFAA00)
                        '7' -> Color(0xFFAAAAAA)
                        '8' -> Color(0xFF555555)
                        '9' -> Color(0xFF5555FF)
                        'a' -> Color(0xFF55FF55)
                        'b' -> Color(0xFF55FFFF)
                        'c' -> Color(0xFFFF5555)
                        'd' -> Color(0xFFFF55FF)
                        'e' -> Color(0xFFFFFF55)
                        'f' -> Color.White
                        'r' -> Color.White.also { isBold = false }
                        'l' -> currentColor.also { isBold = true }
                        else -> currentColor
                    }
                    i += 2
                } else {
                    pushStyle(SpanStyle(color = currentColor, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal))
                    append(text[i])
                    pop()
                    i++
                }
            }
        }
    }

    fun checkAndReconnect() {
        val config = currentConfig
        if (config != null && _connectionState.value is ConnectionState.Disconnected) {
            connect(config)
        }
    }
}

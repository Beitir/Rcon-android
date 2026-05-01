package com.beitir.gd.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ServerConfig(
    val id: String = "",
    val name: String = "",
    val host: String = "localhost",
    val port: Int = 25575,
    val password: String = "",
    val ftpHost: String = "",
    val ftpPort: Int = 21,
    val ftpUser: String = "",
    val ftpPass: String = "",
    val isSaved: Boolean = false
)

sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    data class Connected(val serverName: String) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

@Serializable
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val language: String = "ru",
    val primaryColor: Int = 0xFF4CAF50.toInt()
)

enum class ThemeMode {
    LIGHT, DARK, OLED, AUTO
}

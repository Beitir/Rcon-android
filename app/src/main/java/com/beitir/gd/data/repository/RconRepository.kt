package com.beitir.gd.data.repository

import android.content.Context
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.beitir.gd.data.model.ServerConfig
import com.beitir.gd.data.rcon.RconException
import com.beitir.gd.data.rcon.RconProtocol
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

class RconRepository(private val context: Context) {
    
    private val jsonSerializer = Json { ignoreUnknownKeys = true }
    private var rconProtocol: RconProtocol? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    private companion object {
        const val TAG = "RconRepository"
        const val PREFS_NAME = "rcon_encrypted_prefs"
        const val KEY_SERVERS = "saved_servers"
        const val KEY_LAST_SERVER = "last_server"
    }

    suspend fun connectToServer(config: ServerConfig): Result<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            disconnectFromServer()
            rconProtocol = RconProtocol(config.host, config.port, config.password)
            rconProtocol!!.connect()
            Result.success("Connected")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendCommand(command: String): Result<String> = withContext(Dispatchers.IO) {
        return@withContext try {
            if (rconProtocol == null || !rconProtocol!!.isConnected()) {
                return@withContext Result.failure(RconException("No connection"))
            }
            Result.success(rconProtocol!!.sendCommand(command))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun disconnectFromServer() {
        try {
            rconProtocol?.disconnect()
            rconProtocol = null
        } catch (e: Exception) {}
    }

    fun isConnected(): Boolean {
        return rconProtocol?.isConnected() == true
    }

    fun saveServerConfig(config: ServerConfig) {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            
            val prefs = EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            
            val servers = getAllSavedServers().toMutableList()
            servers.removeAll { it.id == config.id }
            servers.add(config.copy(isSaved = true))
            
            val jsonString = jsonSerializer.encodeToString(servers)
            prefs.edit().apply {
                putString(KEY_SERVERS, jsonString)
                putString(KEY_LAST_SERVER, config.id)
                apply()
            }
        } catch (e: Exception) {}
    }

    fun getAllSavedServers(): List<ServerConfig> {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            
            val prefs = EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            
            val jsonString = prefs.getString(KEY_SERVERS, "[]") ?: "[]"
            jsonSerializer.decodeFromString<List<ServerConfig>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun deleteServerConfig(serverId: String) {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            
            val prefs = EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            
            val servers = getAllSavedServers().toMutableList()
            servers.removeAll { it.id == serverId }
            
            val jsonString = jsonSerializer.encodeToString(servers)
            prefs.edit().apply {
                putString(KEY_SERVERS, jsonString)
                apply()
            }
        } catch (e: Exception) {}
    }

    fun cleanup() {
        disconnectFromServer()
        scope.cancel()
    }
}

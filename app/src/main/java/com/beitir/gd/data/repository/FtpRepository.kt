package com.beitir.gd.data.repository

import com.beitir.gd.data.model.ServerConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.net.ftp.FTP
import org.apache.commons.net.ftp.FTPClient
import org.apache.commons.net.ftp.FTPFile
import java.io.ByteArrayOutputStream
import java.io.ByteArrayInputStream

class FtpRepository {
    private val ftpClient = FTPClient()

    suspend fun connect(config: ServerConfig): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (config.ftpHost.isBlank()) return@withContext Result.failure(Exception("FTP host is blank"))
            ftpClient.connect(config.ftpHost, config.ftpPort)
            if (ftpClient.login(config.ftpUser, config.ftpPass)) {
                ftpClient.enterLocalPassiveMode()
                ftpClient.setFileType(FTP.BINARY_FILE_TYPE)
                Result.success(Unit)
            } else {
                Result.failure(Exception("FTP Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listFiles(path: String): Result<List<FTPFile>> = withContext(Dispatchers.IO) {
        try {
            Result.success(ftpClient.listFiles(path).toList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun readFile(path: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val outputStream = ByteArrayOutputStream()
            if (ftpClient.retrieveFile(path, outputStream)) {
                Result.success(outputStream.toString())
            } else {
                Result.failure(Exception("Failed to retrieve file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveFile(path: String, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val inputStream = ByteArrayInputStream(content.toByteArray())
            if (ftpClient.storeFile(path, inputStream)) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to save file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFile(path: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (ftpClient.deleteFile(path)) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun disconnect() {
        try {
            if (ftpClient.isConnected) {
                ftpClient.logout()
                ftpClient.disconnect()
            }
        } catch (e: Exception) {}
    }
}

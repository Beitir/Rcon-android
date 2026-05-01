package com.beitir.gd.data.rcon

import java.io.*
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder

class RconProtocol(
    private val host: String,
    private val port: Int,
    private val password: String
) {
    private var socket: Socket? = null
    private var input: DataInputStream? = null
    private var output: DataOutputStream? = null
    private var isAuthenticated = false
    private var requestId = 0

    @Throws(IOException::class, RconException::class)
    fun connect() {
        try {
            socket = Socket(host, port)
            socket!!.soTimeout = 30000
            input = DataInputStream(socket!!.getInputStream())
            output = DataOutputStream(socket!!.getOutputStream())
            authenticate()
            isAuthenticated = true
        } catch (e: Exception) {
            disconnect()
            throw RconException("Connection error: ${e.message}", e)
        }
    }

    @Throws(IOException::class, RconException::class)
    private fun authenticate() {
        val packetData = password.toByteArray(Charsets.UTF_8)
        val requestId = ++this.requestId
        val packet = buildPacket(requestId, 3, packetData)
        output!!.write(packet)
        output!!.flush()
        val response = readPacket()
        if (response.id == -1) throw RconException("Invalid password")
    }

    @Throws(IOException::class, RconException::class)
    fun sendCommand(command: String): String {
        if (!isAuthenticated) throw RconException("Not connected")
        try {
            val commandBytes = command.toByteArray(Charsets.UTF_8)
            val requestId = ++this.requestId
            val packet = buildPacket(requestId, 2, commandBytes)
            output!!.write(packet)
            output!!.flush()
            return readPacket().body
        } catch (e: Exception) {
            isAuthenticated = false
            disconnect()
            throw RconException("Command error: ${e.message}", e)
        }
    }

    private fun buildPacket(id: Int, type: Int, body: ByteArray): ByteArray {
        val size = 4 + 4 + body.size + 2
        val buffer = ByteBuffer.allocate(4 + size)
        buffer.order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(size)
        buffer.putInt(id)
        buffer.putInt(type)
        buffer.put(body)
        buffer.put(0)
        buffer.put(0)
        return buffer.array()
    }

    @Throws(IOException::class)
    private fun readPacket(): RconPacket {
        val sizeBytes = ByteArray(4)
        input!!.readFully(sizeBytes)
        val size = ByteBuffer.wrap(sizeBytes).order(ByteOrder.LITTLE_ENDIAN).int
        if (size < 0 || size > 4096 * 10) throw IOException("Invalid packet size")
        val packetBytes = ByteArray(size)
        input!!.readFully(packetBytes)
        val packetBuffer = ByteBuffer.wrap(packetBytes).order(ByteOrder.LITTLE_ENDIAN)
        val id = packetBuffer.int
        val type = packetBuffer.int
        val bodySize = size - 8 - 2
        val body = ByteArray(bodySize)
        packetBuffer.get(body)
        return RconPacket(id, type, String(body, Charsets.UTF_8))
    }

    fun disconnect() {
        try {
            input?.close()
            output?.close()
            socket?.close()
        } catch (e: Exception) {}
        isAuthenticated = false
    }

    fun isConnected(): Boolean = isAuthenticated && socket?.isConnected == true

    data class RconPacket(val id: Int, val type: Int, val body: String)
}

class RconException(message: String, cause: Throwable? = null) : Exception(message, cause)

package com.kyro.game.space.gs.shell.daemon

import com.kyro.game.space.gs.shell.Backend
import com.kyro.game.space.gs.shell.Shell
import com.kyro.game.space.gs.shell.ShellResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Talks to the [NoxDaemon] over a localhost TCP socket. One live connection, commands serialized,
 * same contract as the other [Shell] backends. It reports itself as the LibADB backend.
 */
class DaemonShell private constructor(
    private val socket: Socket,
    private val reader: BufferedReader,
    private val writer: BufferedWriter,
) : Shell {
    override val backend = Backend.ADB
    override val isRoot = false
    @Volatile private var dead = false
    override val alive: Boolean get() = !dead && socket.isConnected && !socket.isClosed
    private val mutex = Mutex()

    override suspend fun exec(cmd: String, timeoutMs: Long): ShellResult = mutex.withLock {
        withContext(Dispatchers.IO) {
            if (dead) return@withContext ShellResult(-1, "daemon not connected")
            try {
                // Give the socket read a little longer than the command's own timeout.
                socket.soTimeout = (timeoutMs + 5_000).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                writer.write("${DaemonProtocol.EXEC} $timeoutMs ${DaemonProtocol.enc(cmd)}\n")
                writer.flush()
                parse(reader.readLine())
            } catch (t: Throwable) {
                dead = true
                ShellResult(-1, t.message ?: "daemon error")
            }
        }
    }

    private fun parse(line: String?): ShellResult {
        if (line == null) { dead = true; return ShellResult(-1, "daemon closed") }
        val parts = line.split(" ", limit = 3)
        return when (parts.getOrNull(0)) {
            DaemonProtocol.OK -> {
                val code = parts.getOrNull(1)?.toIntOrNull() ?: -1
                val out = runCatching { DaemonProtocol.dec(parts.getOrNull(2) ?: "") }.getOrDefault("")
                ShellResult(code, out)
            }
            else -> ShellResult(-1, runCatching { DaemonProtocol.dec(parts.getOrNull(1) ?: "") }.getOrDefault("daemon error"))
        }
    }

    /** Drops the connection but LEAVES the daemon running, so it is there next time. */
    override fun close() {
        dead = true
        runCatching { socket.close() }
    }

    /** Stops the daemon process itself (used when the user disconnects LibADB). */
    suspend fun stopDaemon() = withContext(Dispatchers.IO) {
        dead = true
        runCatching { writer.write("${DaemonProtocol.STOP}\n"); writer.flush(); reader.readLine() }
        runCatching { socket.close() }
        Unit
    }

    companion object {
        /**
         * Connects to a daemon already listening on [port] and authenticates with [token].
         * Returns a live shell, or null if nothing answered or the token was rejected.
         */
        suspend fun connect(port: Int, token: String): DaemonShell? = withContext(Dispatchers.IO) {
            if (port !in 1..65535) return@withContext null
            val s = Socket()
            try {
                s.connect(InetSocketAddress("127.0.0.1", port), 1_500)
                s.soTimeout = 3_000
                val r = BufferedReader(InputStreamReader(s.getInputStream(), Charsets.UTF_8))
                val w = s.getOutputStream().bufferedWriter(Charsets.UTF_8)
                w.write("$token\n"); w.flush()
                if (r.readLine() != DaemonProtocol.OK) { s.close(); return@withContext null }
                DaemonShell(s, r, w)
            } catch (_: Throwable) {
                runCatching { s.close() }
                null
            }
        }
    }
}

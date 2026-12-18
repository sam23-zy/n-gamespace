package com.kyro.game.space.gs.shell.daemon

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.TimeUnit

/**
 * The LibADB daemon: a small server started once through wireless debugging (via `app_process`,
 * so it runs as the shell user, uid 2000) that keeps answering the app over a localhost TCP port.
 *
 * Because it is an ordinary process the user started, it keeps running after wireless debugging is
 * turned off — until the phone reboots — so LibADB keeps working without the app re-pairing each time.
 * It only runs commands for a client that presents the shared token, and it holds nothing on disk.
 *
 * No Android framework APIs here: this class is loaded and run by `app_process`, and the same code
 * runs under a plain JVM in the unit test.
 */
object NoxDaemon {
    private const val DEFAULT_TIMEOUT_MS = 60_000L

    @JvmStatic
    fun main(args: Array<String>) {
        val token = args.getOrNull(0)
        val port = args.getOrNull(1)?.toIntOrNull()
        if (token.isNullOrEmpty() || port == null) {
            System.err.println("usage: NoxDaemon <token> <port>")
            return
        }
        try {
            serve(token, port)
        } catch (t: Throwable) {
            // A second daemon (port already bound) or any fatal error: just exit; the app falls back.
            System.err.println("nox daemon: ${t.message}")
        }
    }

    /** Binds the port and serves clients one at a time until a STOP request or a fatal error. */
    fun serve(token: String, port: Int, onBound: (() -> Unit)? = null) {
        val server = ServerSocket()
        server.reuseAddress = true
        server.bind(InetSocketAddress(InetAddress.getByName("127.0.0.1"), port))
        onBound?.invoke()
        try {
            while (true) {
                val client = try {
                    server.accept()
                } catch (_: Throwable) {
                    break
                }
                val stop = runCatching { handle(client, token) }.getOrDefault(false)
                runCatching { client.close() }
                if (stop) break
            }
        } finally {
            runCatching { server.close() }
        }
    }

    /** Handles one client connection; returns true if the client asked the daemon to stop. */
    private fun handle(client: Socket, token: String): Boolean {
        client.keepAlive = true
        val reader = BufferedReader(InputStreamReader(client.getInputStream(), Charsets.UTF_8))
        val writer = client.getOutputStream().bufferedWriter(Charsets.UTF_8)
        fun send(line: String) { writer.write(line); writer.write("\n"); writer.flush() }

        val hello = reader.readLine()
        if (hello != token) {
            runCatching { send(DaemonProtocol.ERR + " " + DaemonProtocol.enc("unauthorized")) }
            return false
        }
        send(DaemonProtocol.OK)

        while (true) {
            val line = reader.readLine() ?: return false // peer gone
            val parts = line.split(" ", limit = 3)
            when (parts.getOrNull(0)) {
                DaemonProtocol.PING -> send("${DaemonProtocol.OK} 0 ${DaemonProtocol.enc("pong")}")
                DaemonProtocol.STOP -> { send("${DaemonProtocol.OK} 0 ${DaemonProtocol.enc("stopping")}"); return true }
                DaemonProtocol.EXEC -> {
                    val timeout = parts.getOrNull(1)?.toLongOrNull() ?: DEFAULT_TIMEOUT_MS
                    val cmd = runCatching { DaemonProtocol.dec(parts.getOrNull(2) ?: "") }.getOrNull()
                    if (cmd == null) {
                        send("${DaemonProtocol.ERR} ${DaemonProtocol.enc("bad request")}")
                    } else {
                        val r = runOnce(cmd, timeout)
                        send("${DaemonProtocol.OK} ${r.first} ${DaemonProtocol.enc(r.second)}")
                    }
                }
                else -> send("${DaemonProtocol.ERR} ${DaemonProtocol.enc("bad verb")}")
            }
        }
    }

    /** Runs one command with `sh -c`, merging stderr into stdout; returns (exitCode, output). */
    fun runOnce(cmd: String, timeoutMs: Long): Pair<Int, String> {
        return try {
            val p = ProcessBuilder("sh", "-c", cmd).redirectErrorStream(true).start()
            p.outputStream.close()
            val out = StringBuilder()
            val reader = Thread {
                runCatching {
                    p.inputStream.bufferedReader().forEachLine { out.append(it).append('\n') }
                }
            }.apply { isDaemon = true; start() }
            val done = p.waitFor(timeoutMs, TimeUnit.MILLISECONDS)
            if (!done) {
                p.destroyForcibly()
                reader.join(500)
                return -2 to (out.toString().trimEnd() + "\ntimeout")
            }
            reader.join(1000)
            p.exitValue() to out.toString().trimEnd()
        } catch (t: Throwable) {
            -1 to (t.message ?: "exec failed")
        }
    }
}

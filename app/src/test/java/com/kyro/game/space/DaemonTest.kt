package com.kyro.game.space

import com.kyro.game.space.gs.shell.daemon.DaemonProtocol
import com.kyro.game.space.gs.shell.daemon.DaemonShell
import com.kyro.game.space.gs.shell.daemon.NoxDaemon
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Runs the real daemon server and client over a localhost socket. This exercises the whole
 * protocol and the server's command execution the same way it works on a device (minus app_process).
 */
class DaemonTest {
    private fun freePort(): Int = ServerSocket(0).use { it.localPort }

    private fun startDaemon(token: String, port: Int): Thread {
        val bound = CountDownLatch(1)
        val t = Thread { NoxDaemon.serve(token, port, onBound = { bound.countDown() }) }
        t.isDaemon = true; t.start()
        assertTrue("daemon bound", bound.await(5, TimeUnit.SECONDS))
        return t
    }

    @Test fun protocolRoundTrips() {
        val s = "echo 'hi there' && ls -la | grep x"
        assertEquals(s, DaemonProtocol.dec(DaemonProtocol.enc(s)))
        val launch = DaemonProtocol.launchCommand("/data/app/x/base.apk", "tok", 44444)
        assertTrue(launch.contains("CLASSPATH='/data/app/x/base.apk'"))
        assertTrue(launch.contains(DaemonProtocol.DAEMON_CLASS))
        assertTrue(launch.contains("--nice-name=${DaemonProtocol.NICE_NAME}"))
        assertTrue(launch.contains("44444"))
    }

    @Test fun runsCommandsOverTheSocket() = runBlocking {
        val token = "secret-token-123"
        val port = freePort()
        val server = startDaemon(token, port)
        try {
            val shell = DaemonShell.connect(port, token)
            assertTrue("connected", shell != null)
            val r = shell!!.exec("echo hello-nox", 10_000)
            assertEquals(0, r.code)
            assertEquals("hello-nox", r.out)

            val code = shell.exec("exit 7", 10_000)
            assertEquals(7, code.code)

            // A second command on the same connection still works (connection stays open).
            assertEquals("again", shell.exec("echo again", 10_000).out)
            shell.close()
        } finally {
            server.interrupt()
        }
    }

    @Test fun wrongTokenIsRejected() = runBlocking {
        val port = freePort()
        val server = startDaemon("right-token", port)
        try {
            assertNull(DaemonShell.connect(port, "wrong-token"))
            // The right token still works afterwards.
            val ok = DaemonShell.connect(port, "right-token")
            assertTrue(ok != null)
            ok!!.close()
        } finally {
            server.interrupt()
        }
    }

    @Test fun stopEndsTheDaemon() = runBlocking {
        val port = freePort()
        val server = startDaemon("t", port)
        val shell = DaemonShell.connect(port, "t")!!
        shell.stopDaemon()
        server.join(3000)
        assertTrue("server thread ended", !server.isAlive)
        // Nothing listens anymore.
        assertNull(DaemonShell.connect(port, "t"))
    }
}

package com.kyro.game.space.gs.feature

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.kyro.game.space.gs.shell.ShellManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.abs

/** Tools shown on Home: ping test and screen resolution changer. State lives here so it survives the screen. */
private val toolScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

// ============================================================ ping test

/** [dot] is the server's Private DNS (DNS-over-TLS) hostname, used by Tuning › Fast Private DNS. */
data class PingServer(val name: String, val ip: String, val dot: String)

data class PingResult(
    val server: PingServer,
    val samples: List<Int> = emptyList(),
    val lost: Int = 0,
) {
    val sent get() = samples.size + lost
    val avg: Int? get() = samples.takeIf { it.isNotEmpty() }?.average()?.toInt()
    val best: Int? get() = samples.minOrNull()
    val jitter: Int? get() = if (samples.size < 2) null else samples.zipWithNext { a, b -> abs(a - b) }.average().toInt()
    val lossPct: Int get() = if (sent == 0) 0 else lost * 100 / sent
}

data class PingState(
    val running: Boolean = false,
    val round: Int = 0,
    val rounds: Int = PingTest.ROUNDS,
    val results: List<PingResult> = emptyList(),
    val network: String = "",
    val done: Boolean = false,
) {
    /** Fastest server that answered (lowest average, jitter as tie-break). */
    val fastest: PingResult? get() = results.filter { it.avg != null }.minByOrNull { it.avg!! + (it.jitter ?: 0) / 2 }
}

/**
 * Measures latency to public DNS servers with a TCP connect to port 53, which works without any
 * permission or core (ICMP ping is often blocked for apps).
 */
object PingTest {
    const val ROUNDS = 5
    val SERVERS = listOf(
        PingServer("Cloudflare", "1.1.1.1", "one.one.one.one"),
        PingServer("Google", "8.8.8.8", "dns.google"),
        PingServer("Quad9", "9.9.9.9", "dns.quad9.net"),
        PingServer("AdGuard", "94.140.14.14", "dns.adguard-dns.com"),
        PingServer("Control D", "76.76.2.0", "p0.freedns.controld.com"),
    )

    private val _state = MutableStateFlow(PingState(results = SERVERS.map { PingResult(it) }))
    val state: StateFlow<PingState> = _state
    private var job: Job? = null

    fun start(ctx: Context) {
        if (job?.isActive == true) return
        val net = networkName(ctx.applicationContext)
        _state.value = PingState(running = true, results = SERVERS.map { PingResult(it) }, network = net)
        job = toolScope.launch {
            for (r in 1..ROUNDS) {
                val round = SERVERS.map { s -> async { s to measure(s.ip) } }.awaitAll()
                _state.value = _state.value.copy(
                    round = r,
                    results = _state.value.results.map { res ->
                        val ms = round.first { it.first == res.server }.second
                        if (ms != null) res.copy(samples = res.samples + ms) else res.copy(lost = res.lost + 1)
                    },
                )
                if (r < ROUNDS) delay(250)
            }
            _state.value = _state.value.copy(running = false, done = true)
        }
    }

    private fun measure(ip: String): Int? = try {
        val t = System.nanoTime()
        Socket().use { it.connect(InetSocketAddress(ip, 53), 2000) }
        ((System.nanoTime() - t) / 1_000_000L).toInt().coerceAtLeast(1)
    } catch (_: Throwable) {
        null
    }

    fun networkName(ctx: Context): String = try {
        val cm = ctx.getSystemService(ConnectivityManager::class.java)
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Online"
        }
    } catch (_: Throwable) {
        ""
    }
}

// ============================================================ resolution changer

data class Res(val w: Int, val h: Int, val dpi: Int) {
    override fun toString() = "${w}×$h"
}

data class ResState(
    val loading: Boolean = false,
    val native: Res? = null,
    val current: Res? = null,
    /** Resolution being tested, waiting for KEEP; null when nothing is pending. */
    val pending: Res? = null,
    val countdown: Int = 0,
    val busy: Boolean = false,
    val message: String? = null,
) {
    val changed: Boolean get() = native != null && current != null && current != native
    /** Current size as a percent of native width. */
    val percent: Int? get() = if (native == null || current == null) null else Math.round(current.w * 100f / native.w)
}

/**
 * Changes the whole screen resolution (wm size + density). Every change is a test: it reverts by
 * itself after 10 s unless KEEP is pressed. A detached shell watchdog does the revert, so the old
 * resolution comes back even if the app is closed or crashes during the test.
 */
object ResolutionTool {
    const val CONFIRM_SECONDS = 10
    val PERCENTS = listOf(100, 90, 85, 80, 75, 67)
    private const val MARK = "/data/local/tmp/nox_res_ok"

    private val _state = MutableStateFlow(ResState())
    val state: StateFlow<ResState> = _state
    private var countdownJob: Job? = null
    private var revertCmd: String = ""

    fun refresh() {
        if (_state.value.pending != null) return
        _state.value = _state.value.copy(loading = true)
        toolScope.launch {
            val sh = ShellManager.shell()
            if (sh == null) {
                _state.value = _state.value.copy(loading = false)
                return@launch
            }
            val size = sh.exec("wm size").out
            val dens = sh.exec("wm density").out
            fun pick(text: String, key: String, re: Regex) = text.lines().firstOrNull { it.contains(key) }?.let { re.find(it) }
            val sizeRe = Regex("""(\d+)x(\d+)""")
            val dRe = Regex("""(\d+)""")
            val ps = pick(size, "Physical", sizeRe) ?: sizeRe.find(size)
            val os = pick(size, "Override", sizeRe)
            val pd = pick(dens, "Physical", dRe) ?: dRe.find(dens)
            val od = pick(dens, "Override", dRe)
            if (ps == null || pd == null) {
                _state.value = _state.value.copy(loading = false, message = "Could not read the screen size")
                return@launch
            }
            // Same order as wm reports it (the display's natural orientation)
            fun res(m: MatchResult, d: Int) = Res(m.groupValues[1].toInt(), m.groupValues[2].toInt(), d)
            val physD = pd.groupValues[1].toInt()
            val native = res(ps, physD)
            val cur = res(os ?: ps, od?.groupValues?.get(1)?.toInt() ?: physD)
            _state.value = _state.value.copy(loading = false, native = native, current = cur)
        }
    }

    fun target(percent: Int): Res? {
        val n = _state.value.native ?: return null
        if (percent >= 100) return n
        val s = percent / 100f
        return Res((n.w * s).toInt() and 1.inv(), (n.h * s).toInt() and 1.inv(), (n.dpi * s).toInt())
    }

    private fun cmdFor(r: Res, native: Res): String =
        if (r == native) "wm size reset; wm density reset" else "wm size ${r.w}x${r.h}; wm density ${r.dpi}"

    /** Applies [percent] as a 10-second test. */
    fun test(percent: Int) {
        val st = _state.value
        val native = st.native ?: return
        val cur = st.current ?: native
        val t = target(percent) ?: return
        if (st.pending != null || t == cur) return
        _state.value = st.copy(busy = true, message = null)
        toolScope.launch {
            val sh = ShellManager.shell()
            if (sh == null) {
                _state.value = _state.value.copy(busy = false, message = "No core permission")
                return@launch
            }
            revertCmd = cmdFor(cur, native)
            // Watchdog first, then the change: if anything goes wrong, the old size still comes back.
            sh.exec(
                "rm -f $MARK; nohup sh -c 'sleep ${CONFIRM_SECONDS + 1}; [ -f $MARK ] || { $revertCmd; }' >/dev/null 2>&1 &",
            )
            val r = sh.exec(cmdFor(t, native))
            if (!r.ok) {
                sh.exec("touch $MARK; $revertCmd")
                _state.value = _state.value.copy(busy = false, message = "Failed: ${r.out.take(60)}")
                return@launch
            }
            _state.value = _state.value.copy(busy = false, pending = t, countdown = CONFIRM_SECONDS)
            countdownJob = toolScope.launch {
                for (s in CONFIRM_SECONDS downTo 1) {
                    _state.value = _state.value.copy(countdown = s)
                    delay(1000)
                }
                revert()
            }
        }
    }

    /** Keeps the tested resolution. */
    fun keep() {
        val p = _state.value.pending ?: return
        countdownJob?.cancel()
        _state.value = _state.value.copy(pending = null, current = p, message = "Resolution saved")
        toolScope.launch { ShellManager.shell()?.exec("touch $MARK") }
    }

    /** Goes back to the resolution used before the test. */
    fun revert() {
        if (_state.value.pending == null) return
        countdownJob?.cancel()
        _state.value = _state.value.copy(pending = null, message = "Restored the previous resolution")
        toolScope.launch { ShellManager.shell()?.exec("touch $MARK; $revertCmd") }
    }

    /** Back to the phone's own resolution and density. */
    fun resetNative() {
        if (_state.value.pending != null) return
        _state.value = _state.value.copy(busy = true, message = null)
        toolScope.launch {
            val sh = ShellManager.shell()
            if (sh == null) {
                _state.value = _state.value.copy(busy = false, message = "No core permission")
                return@launch
            }
            sh.exec("touch $MARK; wm size reset; wm density reset")
            _state.value = _state.value.copy(busy = false, current = _state.value.native, message = "Native resolution restored")
        }
    }
}

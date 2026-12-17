package com.yourvpn.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import de.blinkt.openvpn.core.ConfigParser
import de.blinkt.openvpn.core.ConnectionStatus
import de.blinkt.openvpn.core.IOpenVPNServiceInternal
import de.blinkt.openvpn.core.OpenVPNService
import de.blinkt.openvpn.core.ProfileManager
import de.blinkt.openvpn.core.VPNLaunchHelper
import de.blinkt.openvpn.core.VpnStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.BufferedReader
import java.io.StringReader

enum class Phase { OFF, CONNECTING, ON, ERROR }

data class VpnUi(
    val phase: Phase = Phase.OFF,
    val server: Server? = null,
    val msg: String = "",
    val since: Long = 0,
    val rx: Long = 0, val tx: Long = 0,
    val rxRate: Long = 0, val txRate: Long = 0,
    val ip: String = "", val ipWhere: String = "",
    val attempt: Int = 0,
)

// Dono engine (OpenVPN aur WireGuard) ek hi halat mein dikhte hain. UI sirf `ui` dekhta hai.
object Engine : VpnStatus.StateListener, VpnStatus.ByteCountListener {

    val ui = MutableStateFlow(VpnUi())
    private lateinit var app: Context
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var active: Kind? = null
    private var watch: Job? = null
    private var stats: Job? = null
    private var lastRx = 0L; private var lastTx = 0L; private var lastAt = 0L

    private val backend by lazy { GoBackend(app) }
    private val wg = object : Tunnel {
        override fun getName() = "yourvpn"
        override fun onStateChange(newState: Tunnel.State) {
            if (active == Kind.WIREGUARD && newState == Tunnel.State.DOWN && ui.value.phase == Phase.ON) {
                ui.update { it.copy(phase = Phase.OFF, msg = "Déconnecté", since = 0) }
                active = null
            }
        }
    }

    fun init(ctx: Context) {
        if (::app.isInitialized) return
        app = ctx.applicationContext
        VpnStatus.addStateListener(this)
        VpnStatus.addByteCountListener(this)
        scope.launch { checkIp() }
    }

    // ---------- OpenVPN ki khabrein ----------
    override fun updateState(state: String?, logmessage: String?, localizedResId: Int, level: ConnectionStatus?, intent: Intent?) {
        if (active == Kind.WIREGUARD) return
        val cur = ui.value
        when (level) {
            ConnectionStatus.LEVEL_CONNECTED -> {
                if (cur.phase != Phase.ON) {
                    active = Kind.OPENVPN
                    val srv = cur.server ?: lastServer()
                    ui.update { it.copy(phase = Phase.ON, server = srv, msg = "Connecté", since = System.currentTimeMillis()) }
                    watch?.cancel()
                    startStats(); scope.launch { delay(1500); checkIp() }
                }
            }
            ConnectionStatus.LEVEL_AUTH_FAILED -> {
                ui.update { it.copy(phase = Phase.ERROR, msg = "Le serveur a refusé la connexion. Essaie un autre serveur.") }
                stopOpenVpn(); active = null
            }
            ConnectionStatus.LEVEL_NOTCONNECTED -> {
                if (cur.phase == Phase.ON || (cur.phase == Phase.CONNECTING && active == Kind.OPENVPN && state == "NOPROCESS")) {
                    if (cur.phase == Phase.ON) {
                        ui.update { it.copy(phase = Phase.OFF, msg = "Déconnecté", since = 0, rxRate = 0, txRate = 0) }
                        active = null; stats?.cancel(); scope.launch { delay(1200); checkIp() }
                    }
                }
            }
            ConnectionStatus.LEVEL_NONETWORK -> if (cur.phase != Phase.OFF) ui.update { it.copy(msg = "En attente d’internet") }
            ConnectionStatus.LEVEL_VPNPAUSED -> ui.update { it.copy(msg = "En pause") }
            null, ConnectionStatus.UNKNOWN_LEVEL -> {}
            else -> if (cur.phase == Phase.CONNECTING) ui.update { it.copy(msg = niceState(state)) }
        }
    }

    override fun setConnectedVPN(uuid: String?) {}

    override fun updateByteCount(`in`: Long, out: Long, diffIn: Long, diffOut: Long) {
        if (active != Kind.OPENVPN) return
        rate(`in`, out)
    }

    private fun rate(rx: Long, tx: Long) {
        val now = System.currentTimeMillis()
        val dt = (now - lastAt).coerceAtLeast(1)
        val rr = if (lastAt == 0L || rx < lastRx) 0 else (rx - lastRx) * 1000 / dt
        val tr = if (lastAt == 0L || tx < lastTx) 0 else (tx - lastTx) * 1000 / dt
        lastRx = rx; lastTx = tx; lastAt = now
        ui.update { it.copy(rx = rx, tx = tx, rxRate = rr, txRate = tr) }
    }

    private fun niceState(s: String?): String = when (s) {
        "CONNECTING", "VPN_GENERATE_CONFIG" -> "Connexion au serveur"
        "WAIT" -> "En attente du serveur"
        "AUTH" -> "Authentification"
        "GET_CONFIG" -> "Récupération des paramètres"
        "ASSIGN_IP", "ADD_ROUTES" -> "Préparation du tunnel"
        "RECONNECTING" -> "Reconnexion"
        "RESOLVE" -> "Recherche du serveur"
        "TCP_CONNECT" -> "Ouverture d’une ligne sécurisée"
        "USER_VPN_PERMISSION" -> "En attente d’autorisation"
        else -> "Connexion"
    }

    private fun lastServer(): Server? = Prefs.lastServer?.let { id -> Repo.find(id) }

    // ---------- Connect ----------
    // Smart connect: jawab na mile to usi mulk ka agla server khud aazmaya jata hai (3 tak)
    fun connect(first: Server, backups: List<Server> = emptyList()) {
        watch?.cancel()
        val chain = listOf(first) + if (Prefs.smart) backups.take(2) else emptyList()
        watch = scope.launch {
            for ((i, s) in chain.withIndex()) {
                if (!isActive) return@launch
                if (i > 0 || active != null) { stopAll(); delay(1200) }
                ui.update { it.copy(phase = Phase.CONNECTING, server = s, msg = if (i == 0) "Connexion" else "Essai de ${s.name}", attempt = i, rx = 0, tx = 0, rxRate = 0, txRate = 0) }
                Prefs.lastServer = s.id
                lastAt = 0
                try {
                    when (s.kind) {
                        Kind.OPENVPN -> startOpenVpn(s)
                        Kind.WIREGUARD -> { startWireGuard(s); return@launch }
                    }
                } catch (e: Exception) {
                    if (i == chain.lastIndex) {
                        ui.update { it.copy(phase = Phase.ERROR, msg = humanError(e)) }
                        return@launch
                    }
                    continue
                }
                // OpenVPN: 25 second mein jur gaya to theek, warna agla
                val t0 = System.currentTimeMillis()
                while (isActive && System.currentTimeMillis() - t0 < 25_000) {
                    delay(500)
                    if (ui.value.phase == Phase.ON) return@launch
                    if (ui.value.phase == Phase.ERROR || ui.value.phase == Phase.OFF) break
                }
            }
            if (ui.value.phase != Phase.ON) {
                stopAll()
                ui.update { it.copy(phase = Phase.ERROR, msg = "Ce serveur ne répond pas. Choisis-en un autre, ou essaie WARP.") }
            }
        }
    }

    private fun startOpenVpn(s: Server) {
        val conf = if (s.source == Source.VPNBOOK) Sources.vpnBookConfig(s.host) else s.config ?: error("Aucune configuration")
        val cp = ConfigParser()
        cp.parseConfig(StringReader(conf))
        val vp = cp.convertProfile()
        vp.mName = "VANTIX VPN · ${s.name}"
        if (s.user != null) { vp.mUsername = s.user; vp.mPassword = s.pass ?: "" }
        active = Kind.OPENVPN
        ProfileManager.setTemporaryProfile(app, vp)
        VPNLaunchHelper.startOpenVpn(vp, app, "VANTIX VPN", true)
    }

    private fun startWireGuard(s: Server) {
        val text = if (s.source == Source.WARP) Sources.warpConfig() else s.config ?: error("Aucune configuration")
        val cfg = Config.parse(BufferedReader(StringReader(text)))
        active = Kind.WIREGUARD
        backend.setState(wg, Tunnel.State.UP, cfg)
        ui.update { it.copy(phase = Phase.ON, server = s, msg = "Connecté", since = System.currentTimeMillis()) }
        startStats()
        scope.launch { delay(1500); checkIp() }
    }

    private fun startStats() {
        stats?.cancel()
        stats = scope.launch {
            while (isActive && ui.value.phase == Phase.ON) {
                if (active == Kind.WIREGUARD) try {
                    val st = backend.getStatistics(wg)
                    rate(st.totalRx(), st.totalTx())
                } catch (_: Exception) {}
                delay(1000)
            }
        }
    }

    fun disconnect() {
        watch?.cancel()
        scope.launch {
            stopAll()
            ui.update { it.copy(phase = Phase.OFF, msg = "Déconnecté", since = 0, rxRate = 0, txRate = 0) }
            delay(1200); checkIp()
        }
    }

    private fun stopAll() {
        try { if (active == Kind.WIREGUARD || backend.runningTunnelNames.isNotEmpty()) backend.setState(wg, Tunnel.State.DOWN, null) } catch (_: Exception) {}
        stopOpenVpn()
        stats?.cancel()
        active = null
    }

    private fun stopOpenVpn() {
        val i = Intent(app, OpenVPNService::class.java).setAction(OpenVPNService.START_SERVICE)
        try {
            app.bindService(i, object : ServiceConnection {
                override fun onServiceConnected(n: ComponentName?, b: IBinder?) {
                    try { IOpenVPNServiceInternal.Stub.asInterface(b).stopVPN(false) } catch (_: Exception) {}
                    try { app.unbindService(this) } catch (_: Exception) {}
                }
                override fun onServiceDisconnected(n: ComponentName?) {}
            }, Context.BIND_AUTO_CREATE)
        } catch (_: Exception) {}
    }

    private fun humanError(e: Exception): String {
        val m = e.message.orEmpty()
        return when {
            m.contains("HTTP") || e is java.io.IOException -> "Impossible de joindre la liste des serveurs. Vérifie ta connexion internet et réessaie."
            e is com.wireguard.android.backend.BackendException -> "Android a arrêté le tunnel. Autorise la permission VPN et réessaie."
            else -> "Démarrage impossible : ${m.take(120)}"
        }
    }

    // Abhi bahar se kaunsa IP dikhta hai (VPN on ho to VPN ka)
    suspend fun checkIp() {
        try {
            val j = JSONObject(Sources.http("https://ipwho.is/", timeout = 10000))
            if (j.optBoolean("success", true)) {
                val where = listOf(j.optString("city"), j.optString("country")).filter { it.isNotBlank() }.joinToString(", ")
                ui.update { it.copy(ip = j.optString("ip"), ipWhere = where) }
            }
        } catch (_: Exception) {}
    }
}

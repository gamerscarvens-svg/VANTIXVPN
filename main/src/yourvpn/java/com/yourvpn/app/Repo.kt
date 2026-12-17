package com.yourvpn.app

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListState(
    val servers: List<Server> = emptyList(),
    val loading: Boolean = false,
    val errors: Map<Source, String> = emptyMap(),
    val counts: Map<Source, Int> = emptyMap(),
)

// Saare sources ek saath laata hai. Ek source gire to baqi phir bhi dikhte hain.
object Repo {
    val state = MutableStateFlow(ListState())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var app: Context

    fun init(c: Context) { app = c.applicationContext; if (state.value.servers.isEmpty()) refresh(false) }

    fun find(id: String): Server? = state.value.servers.firstOrNull { it.id == id }

    fun refresh(force: Boolean = true) {
        if (state.value.loading) return
        state.update { it.copy(loading = true) }
        scope.launch {
            val gate = async { runCatching { Sources.vpnGate(app, force) } }
            val book = async { runCatching { Sources.vpnBook() } }
            val mine = runCatching { Sources.mine(app) }
            val errs = HashMap<Source, String>()
            val all = ArrayList<Server>()
            all += Sources.WARP_SERVER
            gate.await().onSuccess { all += it }.onFailure { errs[Source.VPNGATE] = "La liste VPN Gate n’a pas chargé" }
            book.await().onSuccess { all += it }.onFailure { errs[Source.VPNBOOK] = "VPNBook ne répond pas" }
            mine.onSuccess { all += it }
            val uniq = all.distinctBy { it.id }
            state.value = ListState(
                servers = uniq, loading = false, errors = errs,
                counts = uniq.groupingBy { it.source }.eachCount(),
            )
        }
    }

    fun reloadMine() {
        val others = state.value.servers.filter { it.source != Source.MINE }
        val all = others + Sources.mine(app)
        state.update { it.copy(servers = all, counts = all.groupingBy { s -> s.source }.eachCount()) }
    }

    // Sab se acha server: pehle VPN Gate ka top score, warna WARP
    fun best(cc: String? = null): Server {
        val list = state.value.servers
        val pool = list.filter { it.source == Source.VPNGATE && (cc == null || it.cc == cc) }
        return pool.maxByOrNull { it.score } ?: list.firstOrNull { it.source == Source.VPNBOOK && (cc == null || it.cc == cc) } ?: Sources.WARP_SERVER
    }

    // Smart connect ke liye usi mulk ke agle server
    fun backupsFor(s: Server): List<Server> = when (s.source) {
        Source.VPNGATE -> state.value.servers.filter { it.source == Source.VPNGATE && it.cc == s.cc && it.id != s.id }.sortedByDescending { it.score }
        Source.VPNBOOK -> state.value.servers.filter { it.source == Source.VPNBOOK && it.cc == s.cc && it.id != s.id }
        else -> emptyList()
    }
}

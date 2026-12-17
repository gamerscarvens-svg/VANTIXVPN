package com.yourvpn.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourvpn.app.ListState
import com.yourvpn.app.Phase
import com.yourvpn.app.Server
import com.yourvpn.app.Source
import com.yourvpn.app.VpnUi
import com.yourvpn.app.bytesText
import com.yourvpn.app.flagOf
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    st: VpnUi, list: ListState, picked: Server?,
    onPower: () -> Unit, onServers: () -> Unit, onSettings: () -> Unit,
    onQuick: (Server) -> Unit, open: (String) -> Unit,
) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        // ---- sar ----
        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Logo(38.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("VANTIX VPN", color = C.ink, fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("Naviguez en toute liberté !", color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Slab(top = C.s2, bottom = C.s1, radius = 15.dp, depth = 4.dp, onClick = onSettings) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Ico(I.GEAR, C.ink2, 20.dp) }
            }
        }

        // ---- halat ki patti ----
        val (word, col) = when (st.phase) {
            Phase.ON -> "Protégé" to C.green2
            Phase.CONNECTING -> "Connexion" to C.blue2
            Phase.ERROR -> "Non connecté" to C.red2
            Phase.OFF -> "Non protégé" to C.gold2
        }
        Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
            Row(
                Modifier.clip(RoundedCornerShape(30.dp)).background(col.copy(alpha = .12f)).border(1.dp, col.copy(alpha = .4f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(col))
                Spacer(Modifier.width(8.dp))
                Ico(if (st.phase == Phase.ON) I.SHIELD else I.LOCK, col, 15.dp)
                Spacer(Modifier.width(6.dp))
                Text(word, color = col, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }

        // ---- power ----
        Box(Modifier.fillMaxWidth().padding(top = 4.dp), contentAlignment = Alignment.Center) {
            PowerButton(st.phase, onPower)
        }

        // ---- waqt aur paighaam ----
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(st.phase) { while (st.phase == Phase.ON) { now = System.currentTimeMillis(); delay(1000) } }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedContent(st.phase, label = "t") { ph ->
                when (ph) {
                    Phase.ON -> Text(clock((now - st.since).coerceAtLeast(0)), color = C.ink, fontSize = 38.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Phase.CONNECTING -> Text(st.msg.ifEmpty { "Connexion" } + "…", color = C.blue1, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Phase.ERROR -> Text("Touche pour réessayer", color = C.red1, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Phase.OFF -> Text("Touche pour te connecter", color = C.ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
                }
            }
            val sub = when (st.phase) {
                Phase.ERROR -> st.msg
                Phase.ON -> if (st.ip.isNotEmpty()) "Ton IP ${st.ip}" + if (st.ipWhere.isNotEmpty()) "  ·  ${st.ipWhere}" else "" else "Ton trafic passe par le tunnel"
                else -> if (st.ip.isNotEmpty()) "Ton IP réelle ${st.ip}" + if (st.ipWhere.isNotEmpty()) "  ·  ${st.ipWhere}" else "" else "Un toucher, sans inscription, sans limite"
            }
            Text(sub, color = if (st.phase == Phase.ERROR) C.red1 else C.mute, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, start = 10.dp, end = 10.dp))
        }

        Spacer(Modifier.height(18.dp))

        // ---- raftar ----
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Modifier.weight(1f), I.DOWN, "Descendant", rateText(st.rxRate), bytesText(st.rx), C.green2)
            StatCard(Modifier.weight(1f), I.UP, "Montant", rateText(st.txRate), bytesText(st.tx), C.blue2)
        }

        Spacer(Modifier.height(12.dp))

        // ---- chuna hua server ----
        val s = st.server.takeIf { st.phase != Phase.OFF } ?: picked
        Slab(Modifier.fillMaxWidth(), onClick = onServers) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                if (s == null) {
                    Box(Modifier.size(46.dp).clip(CircleShape).background(C.gold2.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Ico(I.BOLT, C.gold2, 22.dp) }
                } else ServerFlag(s, 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (s == null) "Serveur le plus rapide" else s.country, color = C.ink, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (s != null) { Pill(s.source.short, srcColor(s.source)); Spacer(Modifier.width(6.dp)) }
                        Text(if (s == null) "On choisit le meilleur pour toi" else s.name, color = C.mute, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text("Changer", color = C.gold2, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Ico(I.CHEV, C.gold2, 16.dp)
            }
        }

        Spacer(Modifier.height(14.dp))

        // ---- jaldi chunav ----
        Text("Connexion rapide", color = C.ink2, fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        val quick = remember(list.servers) { quickList(list) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            quick.take(4).forEach { q ->
                Slab(Modifier.weight(1f), radius = 16.dp, depth = 5.dp, onClick = { onQuick(q) }) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        ServerFlag(q, 34.dp)
                        Spacer(Modifier.height(5.dp))
                        Text(if (q.source == Source.WARP) "WARP" else q.cc, color = C.ink, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // ---- kitne server ----
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CountTile(Modifier.weight(1f), "${list.servers.size}", "Serveurs gratuits", C.gold2)
            CountTile(Modifier.weight(1f), "${list.servers.map { it.cc }.filter { it.isNotEmpty() }.distinct().size}", "Pays", C.blue2)
            CountTile(Modifier.weight(1f), "${list.servers.map { it.source }.distinct().size}", "Sources gratuites", C.green2)
        }

        Spacer(Modifier.height(18.dp))
        VantixCard(open)
        MadeBy(open)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun StatCard(m: Modifier, ic: I, label: String, rate: String, total: String, col: Color) {
    Slab(m, radius = 18.dp) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(col.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Ico(ic, col, 18.dp) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, color = C.mute, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                Text(rate, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(total, color = C.dim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CountTile(m: Modifier, n: String, label: String, col: Color) {
    Slab(m, radius = 16.dp, depth = 5.dp) {
        Column(Modifier.fillMaxWidth().padding(vertical = 11.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(n, color = col, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(label, color = C.mute, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ServerFlag(s: Server, size: androidx.compose.ui.unit.Dp) {
    if (s.source == Source.WARP) {
        Box(Modifier.size(size).clip(CircleShape).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(C.gold1, C.gold3))), contentAlignment = Alignment.Center) {
            Ico(I.BOLT, Color(0xFF2A1A00), size * .5f)
        }
    } else if (s.source == Source.MINE) {
        Box(Modifier.size(size).clip(CircleShape).background(C.green2.copy(alpha = .16f)).border(2.dp, C.green2.copy(alpha = .5f), CircleShape), contentAlignment = Alignment.Center) {
            Ico(I.FILE, C.green2, size * .46f)
        }
    } else FlagBadge(flagOf(s.cc), size, srcColor(s.source).copy(alpha = .45f))
}

// WARP + sab se ache teen mulk
private fun quickList(l: ListState): List<Server> {
    val out = ArrayList<Server>()
    l.servers.firstOrNull { it.source == Source.WARP }?.let { out += it }
    val gate = l.servers.filter { it.source == Source.VPNGATE }
    for (cc in listOf("JP", "US", "KR", "GB", "DE", "CA", "SG")) {
        gate.filter { it.cc == cc }.maxByOrNull { it.score }?.let { out += it }
            ?: l.servers.firstOrNull { it.source == Source.VPNBOOK && it.cc == cc }?.let { out += it }
        if (out.size >= 4) break
    }
    return out
}

fun clock(ms: Long): String {
    val s = ms / 1000
    return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
}

fun rateText(bps: Long): String = when {
    bps >= 1 shl 20 -> String.format("%.1f MB/s", bps / 1048576.0)
    bps >= 1024 -> String.format("%.0f KB/s", bps / 1024.0)
    else -> "$bps B/s"
}

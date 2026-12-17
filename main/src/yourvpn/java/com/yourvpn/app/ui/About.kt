package com.yourvpn.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yourvpn.app.Prefs

// Source code AlphaPost ke blog par share hota hai (Naveed, 28 Nov)
const val REPO = "https://alphapost.io/blog"

@Composable
fun AboutScreen(version: String, onBack: () -> Unit, open: (String) -> Unit, openVpnSettings: () -> Unit) {
    var smart by remember { mutableStateOf(Prefs.smart) }
    var auto by remember { mutableStateOf(Prefs.autoConnect) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Slab(radius = 15.dp, depth = 4.dp, onClick = onBack) { Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Ico(I.BACK, C.ink2, 20.dp) } }
            Spacer(Modifier.width(12.dp))
            Text("Réglages", color = C.ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }

        Head("Connexion")
        Toggle("Connexion intelligente", "Si un serveur ne répond pas, essaie le suivant dans le même pays", smart) { smart = it; Prefs.smart = it }
        Spacer(Modifier.height(10.dp))
        Toggle("Se connecter à l’ouverture", "Utilise ton dernier serveur", auto) { auto = it; Prefs.autoConnect = it }
        Spacer(Modifier.height(10.dp))
        Row1(I.LOCK, C.green2, "Toujours actif et kill switch", "Ouvre les réglages VPN d’Android, choisis VANTIX VPN, active « Toujours actif » et « Bloquer les connexions sans VPN »", openVpnSettings)

        Head("Sources gratuites incluses")
        Source1("VPN Gate", "Serveurs bénévoles dans de nombreux pays, gérés par l’Université de Tsukuba, au Japon. OpenVPN.", C.blue2) { open("https://www.vpngate.net/en/") }
        Spacer(Modifier.height(10.dp))
        Source1("VPNBook", "Serveurs OpenVPN gratuits aux USA, Canada, Royaume-Uni, Allemagne et France. La connexion est remplie pour toi.", C.cyan) { open("https://www.vpnbook.com/") }
        Spacer(Modifier.height(10.dp))
        Source1("Cloudflare WARP", "Tunnel WireGuard rapide sur le réseau Cloudflare, au plus près de toi, sans limite de données.", C.gold2) { open("https://one.one.one.one/") }
        Spacer(Modifier.height(10.dp))
        Source1("Mes configs", "Ajoute un fichier .ovpn ou WireGuard d’un fournisseur gratuit comme ProtonVPN Free, ou de ton propre serveur.", C.green2) { open("https://protonvpn.com/free-vpn") }

        Head("Bon à savoir")
        Note("Ce sont des serveurs publics gratuits gérés par d’autres personnes. Utilise-les pour ouvrir les sites bloqués et être plus en sécurité sur les Wi-Fi publics. Pour la banque, reste sur des sites en HTTPS.")
        Spacer(Modifier.height(8.dp))
        Note("VANTIX VPN n’a ni compte ni serveur propre, et ne conserve aucun journal. Le serveur que tu choisis peut voir ton trafic, comme avec n’importe quel VPN.")

        Head("Code source ouvert")
        Row1(I.CODE, C.gold2, "Code source", "Libre sous licence GPL. Basé sur OpenVPN for Android et WireGuard.", { open(REPO) })

        Spacer(Modifier.height(18.dp))
        VantixCard(open)
        MadeBy(open)
        Text("Based on YOUR VPN by SHAHG, OpenVPN for Android (GPL v2)", color = C.dim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text("Version $version", color = C.dim, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun Head(t: String) = Text(t, color = C.ink2, fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp))

@Composable
private fun Toggle(title: String, sub: String, on: Boolean, set: (Boolean) -> Unit) {
    Slab(Modifier.fillMaxWidth(), radius = 18.dp, depth = 5.dp, onClick = { set(!on) }) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(sub, color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(10.dp))
            // 3D switch
            Box(Modifier.width(52.dp).height(30.dp).clip(RoundedCornerShape(15.dp)).background(if (on) C.green2 else C.s3), contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart) {
                Box(Modifier.padding(3.dp).size(24.dp).clip(CircleShape).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.White, Color(0xFFD9E0EE)))))
            }
        }
    }
}

@Composable
private fun Row1(ic: I, col: Color, title: String, sub: String, click: () -> Unit) {
    Slab(Modifier.fillMaxWidth(), radius = 18.dp, depth = 5.dp, onClick = click) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(col.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Ico(ic, col, 19.dp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(sub, color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Ico(I.CHEV, C.dim, 16.dp)
        }
    }
}

@Composable
private fun Source1(name: String, sub: String, col: Color, click: () -> Unit) {
    Slab(Modifier.fillMaxWidth(), radius = 18.dp, depth = 5.dp, border = col.copy(alpha = .3f), onClick = click) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(col))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = C.ink, fontSize = 15.sp, fontWeight = FontWeight.Black)
                Text(sub, color = C.mute, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Ico(I.CHEV, C.dim, 16.dp)
        }
    }
}

@Composable
private fun Note(t: String) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(C.s1).padding(13.dp)) {
        Text(t, color = C.ink2, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp)
    }
}

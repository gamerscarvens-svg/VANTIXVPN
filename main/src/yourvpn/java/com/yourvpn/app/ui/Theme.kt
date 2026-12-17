package com.yourvpn.app.ui

import androidx.compose.ui.graphics.Color

// VANTIX VPN : bleu électrique dominant, doré en accent.
// gold = accent doré, blue = couleur principale (bleu électrique), green = connecté, red = erreur.
object C {
    val bg = Color(0xFF020A24)
    val bg2 = Color(0xFF04163F)
    val s1 = Color(0xFF0A1E47)
    val s2 = Color(0xFF0E2A63)
    val s3 = Color(0xFF173A82)
    val edge = Color(0xFF01040F)
    val line = Color(0xFF1E4FA3)
    val ink = Color(0xFFF4F8FF)
    val ink2 = Color(0xFFCFE2FF)
    val mute = Color(0xFF93AEDD)
    val dim = Color(0xFF5F7DB3)

    val gold1 = Color(0xFFFFD45C)
    val gold2 = Color(0xFFFFB21E)
    val gold3 = Color(0xFFE08A00)
    val goldEdge = Color(0xFF8A5200)

    val green1 = Color(0xFF4DF0B4)
    val green2 = Color(0xFF16C98A)
    val green3 = Color(0xFF0A9566)
    val greenEdge = Color(0xFF04563A)

    val blue1 = Color(0xFF6FE3FF)
    val blue2 = Color(0xFF0091FF)
    val blue3 = Color(0xFF0047D6)
    val blueEdge = Color(0xFF002A7A)

    val red1 = Color(0xFFFF8A94)
    val red2 = Color(0xFFFF4D5E)
    val red3 = Color(0xFFD62A3D)
    val redEdge = Color(0xFF7A1220)

    val yt = Color(0xFFFF2D2D)
    val ytEdge = Color(0xFF8E0E0E)
    val cyan = Color(0xFF2DE2E6)
}

// Chaque source a sa couleur
fun srcColor(s: com.yourvpn.app.Source): Color = when (s) {
    com.yourvpn.app.Source.VPNGATE -> C.blue2
    com.yourvpn.app.Source.VPNBOOK -> C.cyan
    com.yourvpn.app.Source.WARP -> C.gold2
    com.yourvpn.app.Source.MINE -> C.green2
}

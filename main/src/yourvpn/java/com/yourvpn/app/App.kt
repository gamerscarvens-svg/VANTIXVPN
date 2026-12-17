package com.yourvpn.app

import de.blinkt.openvpn.core.ICSOpenVPNApplication

// VANTIX VPN ki Application. OpenVPN engine ka apna setup (notification channel, status)
// ICSOpenVPNApplication khud karta hai, is liye hum sirf apna saman tayar karte hain.
class App : ICSOpenVPNApplication() {
    override fun onCreate() {
        super.onCreate()
        Prefs.init(this)
    }
}

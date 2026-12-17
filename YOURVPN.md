# YOUR VPN

A free, open source VPN app for Android. No account, no sign up, no data limit, and no server of its own.
YOUR VPN collects free public VPN servers from several sources and connects to them with one tap.

Made by [SHAHG](https://www.youtube.com/@shahgideas).

## Free sources inside

| Source | Engine | What you get |
|---|---|---|
| [VPN Gate](https://www.vpngate.net/en/) | OpenVPN | Volunteer servers in many countries, run by the University of Tsukuba, Japan. The list refreshes every 45 minutes. |
| [VPNBook](https://www.vpnbook.com/) | OpenVPN | Free servers in the US, Canada, UK, Germany and France. The app reads the current password from their page and fills the login for you. |
| [Cloudflare WARP](https://one.one.one.one/) | WireGuard | Cloudflare's free tunnel on the nearest location. Each phone registers its own WireGuard key once. |
| My configs | OpenVPN or WireGuard | Add any `.ovpn` or WireGuard `.conf` file, or paste the text. This works with ProtonVPN Free, your own server, or any other provider that gives you a config. |

## Features

- One tap 3D power button, with the fastest server picked for you
- Smart connect: if a server does not answer in 25 seconds, the next one in the same country is tried (up to 3)
- Server list with search, source tabs, favorites, ping, speed and signal bars
- Live download and upload speed, data used, connection timer, and the public IP you show the world
- Quick connect row (WARP plus the best countries)
- Import a config from a file or paste it
- Always on and kill switch through Android's own VPN settings
- Connect when the app opens (optional)

## How it is built

This project is a fork of [OpenVPN for Android (ics-openvpn)](https://github.com/schwabe/ics-openvpn) by Arne Schwabe.
The OpenVPN engine is untouched. YOUR VPN is a separate product flavor named `yourvpn`:

```
main/src/yourvpn/
  AndroidManifest.xml          our launcher activity, removes the parts of ics-openvpn we do not use
  java/com/yourvpn/app/
    App.kt                     Application (extends ICSOpenVPNApplication)
    Model.kt                   Server, Source, settings
    Sources.kt                 VPN Gate, VPNBook, Cloudflare WARP, your own configs
    Repo.kt                    loads every source at the same time, one failing source never hides the others
    Engine.kt                  one state for both engines (OpenVPN through ics-openvpn, WireGuard through wireguard-android)
    MainActivity.kt
    ui/                        Jetpack Compose screens, 3D parts and icons (no icon library)
  res/                         icon, theme, SHAHG picture
```

Changes made to ics-openvpn itself (all small):

- `main/src/main/cpp/CMakeLists.txt`: OpenVPN 3 and its SWIG step are skipped when `NO_OVPN3` is set. Only OpenVPN 2 is built.
- `main/build.gradle.kts`: the `yourvpn` flavor, Jetpack Compose, the WireGuard tunnel library, and the SWIG task only for the `ui` flavor.

## Build

Needs the Android SDK, NDK 29 and CMake 3.22.

```
git clone --recurse-submodules <this repo>
cd ics-openvpn
./gradlew :main:assembleYourvpnOvpn2Debug
```

The APK is in `main/build/outputs/apk/yourvpnOvpn2/debug/`.

For a release build, add your own signing key to `~/.gradle/gradle.properties` (`keystoreO2File`, `keystoreO2Password`, `keystoreO2Alias`, `keystoreO2AliasPassword`) and run `assembleYourvpnOvpn2Release`.

## Good to know

These are free public servers run by other people. They are good for opening blocked sites and for public WiFi.
The server you pick can see your traffic like any VPN can, so keep banking on HTTPS.
VPN Gate asks that its servers are used for fair purposes. YOUR VPN keeps no logs and has no backend.

## License

GPL v2, the same as ics-openvpn (see `doc/LICENSE.txt`). The WireGuard library is Apache 2.0.

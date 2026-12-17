<p align="center">
  <img src="assets/vantix-logo.png" alt="VANTIX VPN" width="220">
</p>

<h1 align="center">VANTIX VPN</h1>
<p align="center"><strong>Naviguez en toute liberté !</strong></p>
<p align="center">Sécurité maximale · Connexion ultra rapide · Vie privée protégée · Accès sans limite</p>

**VANTIX VPN** est une application VPN gratuite et open source pour Android.
Sans compte, sans inscription, sans publicité, sans abonnement et sans serveur
propre : elle se connecte en un toucher à des serveurs publics gratuits.

📥 **Télécharger l'APK :** [page Releases](https://github.com/gamerscarvens-svg/VANTIXVPN/releases) — fichier `VANTIX-VPN.apk`
(Android 7.0+, processeur arm64). Autorise « Installer des applications
inconnues » pour ton navigateur ou ton gestionnaire de fichiers, puis installe.
Android peut afficher un avertissement Play Protect : c'est normal pour un APK
installé hors Play Store, le code source est ouvert et vérifiable ici.

## Sources gratuites incluses

| Source | Moteur | Ce que tu obtiens |
|---|---|---|
| [VPN Gate](https://www.vpngate.net/en/) | OpenVPN | Serveurs bénévoles dans de nombreux pays, gérés par l'Université de Tsukuba (Japon). Liste actualisée toutes les 45 minutes. |
| [VPNBook](https://www.vpnbook.com/) | OpenVPN | Serveurs gratuits aux USA, Canada, Royaume-Uni, Allemagne et France. La connexion est remplie automatiquement. |
| [Cloudflare WARP](https://one.one.one.one/) | WireGuard | Tunnel gratuit de Cloudflare, au plus près de toi, sans limite de données. |
| Mes configs | OpenVPN ou WireGuard | Ajoute ton fichier `.ovpn` ou `.conf` (ProtonVPN Free, ton propre serveur, etc.), ou colle le texte. |

## Fonctionnalités

- Gros bouton d'alimentation 3D, un toucher pour se connecter (meilleur serveur choisi pour toi)
- Connexion intelligente : si un serveur ne répond pas en 25 secondes, le suivant du même pays est essayé (jusqu'à 3)
- Liste des serveurs avec recherche, onglets par source, favoris, ping, vitesse et barres de signal
- Vitesse descendante/montante en direct, données utilisées, minuteur de connexion et IP publique affichée
- Connexion rapide (WARP + meilleurs pays)
- Import de config par fichier ou collage de texte
- Toujours actif et kill switch via les réglages VPN d'Android
- Connexion automatique à l'ouverture (optionnel)
- Interface en français, bleu électrique et doré

## ⚠️ Bon à savoir

Ce sont des **serveurs publics gratuits gérés par d'autres personnes**. Ils sont
utiles pour ouvrir des sites bloqués et être plus en sécurité sur les Wi-Fi
publics. **Le serveur que tu choisis peut voir ton trafic, comme avec
n'importe quel VPN** : pour la banque et les comptes sensibles, reste sur des
sites en HTTPS. VANTIX VPN n'a ni compte ni serveur propre et ne conserve
aucun journal.

## Compiler depuis les sources

Prérequis : JDK 17+, Android SDK (plateforme 37), NDK 29.0.14206865,
CMake 3.22.1.

```bash
git clone --recurse-submodules <ce-dépôt>
cd VANTIXVPN
./gradlew :main:assembleYourvpnOvpn2Debug
```

L'APK est généré dans `main/build/outputs/apk/yourvpnOvpn2/debug/`.
Le code de l'application VANTIX VPN est dans `main/src/yourvpn/`
(flavor `yourvpn`, `applicationId` `com.vantix.vpn`).

## Licence et crédits

VANTIX VPN est un fork de [OpenVPN for Android (ics-openvpn)](https://github.com/schwabe/ics-openvpn)
d'Arne Schwabe, basé sur YOUR VPN by SHAHG. Licence **GPL v2** (voir
`doc/LICENSE.txt`) ; la bibliothèque WireGuard est sous licence Apache 2.0.
Si tu publies ta propre version, tu dois aussi partager ton code source.

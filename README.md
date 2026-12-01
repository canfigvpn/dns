# FLOKI DNS

Gaming DNS and network diagnostics Android app.

## MVP included
- Gaming-inspired RTL dashboard with Morphing Arrow action and liquid-fill feedback.
- DNS categories: IPv4, IPv6 and DNS-over-HTTPS.
- DNS provider endpoint latency probes (Cloudflare, Google, Quad9).
- Searchable game profile list for popular mobile games.
- Android WebView wrapper and bridge scaffold for installed-app discovery.
- GitHub Actions APK build workflow.

## Important limits
DNS latency is not game-server ping. DNS generally cannot lower the latency of an already-connected game session. Real ping stability improvements require actual route diagnostics and potentially UDP relay/route-optimization infrastructure. This MVP does not pretend to provide a game VPN tunnel or claim ping reductions.

## Structure
- `web/index.html`: standalone frontend.
- `android/`: Android app shell.
- `.github/workflows/android.yml`: APK build.

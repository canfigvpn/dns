# FLOKI DNS
Local-first Android DNS diagnostics UI and VPN confirmation test.
## Features
- Offline-first interface and local custom DNS storage
- IPv4 / IPv6 / DoH categories, add/remove personal resolvers
- Android UDP DNS query RTT tests for IPv4/IPv6 resolver IPs; browser DoH endpoint tests
- Live HTTPS probe response time, jitter range, probe count, and approximate probe-failure ratio
- Native VPN permission consent and test tunnel without traffic routes
## Limitations
No actual game VPN, packet forwarding, relay, route optimization, ICMP ping, or true game-server packet-loss measurement. Test VPN adds no routes and is not an optimization tunnel. Live metrics are HTTPS probe results, not game ping. IPv6 tests require IPv6 network access. UI and saved resolver data are offline/local; tests require internet.
## Build
GitHub Actions builds debug APK on main push or manual workflow dispatch.
# Nyao Scalper Android — first build scaffold

This Android app scaffold builds a debug APK using GitHub Actions. It fetches live BTC/USDT spot price and 5-minute candles from Binance public market-data endpoints, then displays a simple EMA20/EMA50 trend bias.

## Important limitations
- This is **not yet a faithful port of Nyao Scalper v54.0**. The original EA is an MT5 `.mq5` program and its complete strategy/risk/position-management logic still needs to be ported and validated.
- Current demo market is BTC/USDT, not XAUUSD/forex.
- No broker login, order placement, or automated trading is implemented.
- No VPS is needed to run this prototype, but Android may suspend background activity; continuous monitoring and notifications will require a foreground service in a later milestone.
- This prototype is educational; test with paper/demo data before relying on signals.

## Build APK
Push these files into the repository root, preserving the `android/` and `.github/` folders. Open **Actions → Build Nyao Scalper Android APK → Run workflow**, then download the `nyao-scalper-debug-apk` artifact from the completed run. The workflow is also triggered when files under `android/` change.

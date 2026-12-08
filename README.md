# Trading Journal (Android)

A dark-themed Android app for logging and reviewing trades on **Deriv Synthetic Indices** (Volatility 75, Volatility 75 (1s), Jump 100 and more). It computes profit the way MetaTrader 5 does, using lot size and contract size, and shows win rate, profit factor and other stats.

**Stack:** Java · Android Studio · SQLite (`SQLiteOpenHelper`) · Material Components

## Features

- **Five activities:** Dashboard · Add Trade · Trade History · Statistics · Settings & Premium
- **Trade entry** with a custom asset-type spinner, BUY/SELL toggle, lot size, entry/exit price and notes, plus a **live profit preview** as you type
- **MT5 contract-size profit maths:**
  `BUY = (exit − entry) × lots × contractSize`, `SELL = (entry − exit) × lots × contractSize`
- **SQLite storage** of every trade, with delete from history (long-press)
- **Statistics:** total trades, win rate, net P/L, average win/loss, profit factor, best/worst trade, and a per-asset breakdown
- **Freemium architecture:** the free plan stores up to 30 trades. Premium unlocks unlimited history and the per-asset breakdown. A gate dialog appears when the free limit is reached
- **Dark UI** with green/red profit colouring

## Open and run

1. Install [Android Studio](https://developer.android.com/studio) (Hedgehog or newer).
2. **File → Open** and select this folder, then let Gradle sync. The Gradle wrapper script and jar are not included, so Android Studio downloads Gradle 8.2 from `gradle/wrapper/gradle-wrapper.properties`.
3. Run on an emulator or a device (Android 7.0 / API 24+).
4. Unit tests (profit maths and stats): `./gradlew test`, or right-click `app/src/test` → Run.

## Before you rely on the numbers

Contract size, minimum lot and lot step differ **per symbol** on Deriv MT5. `AssetType.java` ships with a contract size of `1.0` for every symbol as a default. Open each symbol's *Specification* in your MT5 terminal and edit the value in that enum so profits match your broker statement.

## Freemium note

The Premium switch in Settings is a **demo toggle** stored in SharedPreferences. It shows how the gate works. A real release would verify purchases with Google Play Billing.

## Project structure

```
app/src/main/java/com/sethmaisiri/tradingjournal/
  AssetType.java         asset list and contract sizes
  Trade.java             data model
  TradeCalculator.java   MT5 profit formula
  TradeStats.java        aggregate statistics
  TradeDbHelper.java     SQLite helper (CRUD)
  Prefs.java             freemium state
  MainActivity / AddTradeActivity / HistoryActivity / StatsActivity / SettingsActivity
app/src/main/res/        layouts, colours, theme
app/src/test/            JUnit tests
```

## Roadmap

CSV export, equity-curve chart, screenshots per trade, tags (SMC setups such as BOS, CHoCH, FVG), and real Play Billing.

## Author

Seth Maisiri · [github.com/sethmaisiri](https://github.com/sethmaisiri)

*For record-keeping only. Not financial advice.*

## License

MIT. See [LICENSE](LICENSE).

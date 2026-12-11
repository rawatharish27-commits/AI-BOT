# AI-BOT
trading bot on smc based strategy

## Android app

This repository contains a native Kotlin/Jetpack Compose dashboard prototype under `app/`.
It follows the supplied SMC sweep-and-FVG reclaim strategy outline and includes a simulated,
risk-gated paper order lane. Market snapshots, network counters, and backtest figures shown
in the UI are illustrative placeholders; there is no market data feed, broker integration,
live order routing, or configured Gemini service.

Open the repository in Android Studio and sync the Gradle project to build and run the app.
The `:core:test` task contains JVM-only tests for signal qualification, risk sizing, and paper-routing guards.

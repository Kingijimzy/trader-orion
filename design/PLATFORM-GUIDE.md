# Orion Trading Intelligence — UI prototype guide

## Screens in the interactive prototype
- Orion Chat: reference-inspired black chat home with animated orb, compact greeting, quick prompts and composer.
- Trading Desk: paper performance, equity curve, risk snapshot, decision journal and outcomes.
- Strategy Studio: rule preview, version status, chart-example learning loop and backtest tabs.
- Options Lab: chain context, Greeks, volatility, payoff and risk explanation.
- Orion Wallet: device-held self-custody concept, address tracking, asset list and safety boundary.
- Research & Signals: timestamp/source-aware market brief and signal log.
- Settings & Risk: limits, veto controls, connections and appearance.

Navigation: hamburger menu in header or floating Navigate button on narrow screens. All pages are in one HTML file with animated view transitions and compact custom inline SVG icons. CSS animations include a floating reflective orb, animated chart strokes, staggered card entrance, bar fill, drawer transition and hover feedback. Reduced-motion preference is respected.

## Prototype caveat
This is a visual/interaction prototype only. Prices, balances, strategy outcomes, market events and performance are fabricated samples. The app is not connected to Bybit or a blockchain. Buttons demonstrate navigation and interface states only; no orders, signatures, wallet generation, data export or connections are made.

## Wallet safety design direction
A real generated wallet must have key generation, backup and signing isolated from chat/backend; use audited device-side components and secure storage. Never ask for or transmit a seed phrase. Show network, recipient, contract, token, amount, fees and simulation before each signature. No unattended signing in initial releases.

## Local preview
Open `index.html` in a browser. Source design and project plan are kept in this directory.

## Suggested follow-up
Implement screens in native Kotlin, connect a Python service for public market data and paper-trading analytics, add tests for risk policies, then perform security/threat review before connecting accounts or handling keys.

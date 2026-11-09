# Orion Trading Intelligence — Product/UI Plan

## Product direction
A conversational trading intelligence platform for Bybit markets (including exchange-traded crypto options) and an Orion-generated self-custody on-chain wallet. The wallet watches public addresses and may eventually prepare/execute transactions only through secure, explicit signing approvals. Start in analysis and paper-trading mode; no live trade or wallet execution in the prototype.

## UX map
- Overview dashboard: portfolio snapshot, market regime, watchlist, recent signal, wallet status and journal activity.
- Markets: spot/derivatives/options instruments, charting, order book, volatility and data freshness.
- Strategies: plain-language rules translated into reviewable conditions; versions, backtests, paper results and approval status.
- Options Lab: chain, expiry, strike, call/put, Greeks, implied volatility, payoff diagrams and max-loss display.
- Portfolio: Bybit read-only positions plus on-chain public-address assets, clearly separated by source and freshness.
- On-chain Wallet: create/import boundaries, public address, network selector, balances, transaction history, receive address, transaction preview and signing flow.
- Activity & Journal: immutable event timeline for analyses, proposals, user approvals, fills, wallet transactions and outcomes.
- Settings & Risk: paper/live mode, max risk, daily loss cap, leverage/position limits, data permissions, API key status and kill switch.
- Orion Chat: context-aware assistant with chart uploads, market questions and explainable proposals; chat cannot expose secrets or silently execute.

## Security boundary for generated wallet
Wallet key generation and signing must be isolated from chat/backend. Generate keys using an audited platform wallet library and secure OS-backed storage where possible; do not display, upload, log, or send seed/private key to Orion, GitHub, telemetry, or server. Provide a recovery process with explicit user education. Transaction signing must show chain, destination, asset, amount, fees, calldata/contract and simulation warnings, then require device-side confirmation. Never enable unattended signing in MVP. Consider independent security review before real funds.

## Phased scope
1. UX and product requirements (this document and clickable static prototype).
2. Read-only market data and simulated portfolio.
3. Strategy editor, backtester and paper execution.
4. Bybit read-only account adapter and exchange options analysis.
5. On-chain public-address tracking.
6. Secure wallet generation UX, offline/device-isolated signing design, testnet only.
7. Live trading or on-chain execution only after separate threat model, audits, policy controls and explicit approvals.

## Patterns
Hexagonal architecture, modular monolith, adapter interfaces with explicit capabilities, strategy pattern returning proposals (not orders), risk policy pipeline with veto authority, event journal, order/transaction state machines, CQRS separation for queries and commands.

## Prototype caveat
The dashboard is a static UI mock. Prices, portfolio values, signal text and wallet address are fabricated sample content; no actual market feed, wallet, key generation, trade or transaction exists.

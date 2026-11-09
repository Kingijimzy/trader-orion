# Orion platform roadmap

## Phase 1 — UI foundation (this commit)
Compose Android app shell; chat-first home; phone/tablet navigation; supporting desk, strategies, options, wallet, research and risk/settings screens; sample-only content; basic UI navigation tests; CI build workflow.

## Phase 2 — verified build and UI polish
Run CI/device builds; correct compiler/test issues; check TalkBack labels, contrast, tablet breakpoints, keyboard/IME, rotation, and reduced-motion behaviour. Collect user review.

## Phase 3 — public market data
Python service/API contracts; public market data only; timestamp/freshness handling, retries and offline states. No account permissions or trading.

## Phase 4 — strategy research + paper execution
Versioned user-approved rules, deterministic backtesting with fees/slippage, paper-order state machine, journal and reproducible metrics.

## Phase 5 — read-only account and address views
Bybit read-only connection; on-chain public-address tracking; do not request withdrawal permission or store wallet secrets in backend.

## Phase 6 — separately reviewed execution design
Only after threat model, independent review, hard risk limits, emergency stop and explicit approvals. Wallet signing stays device-side; never unattended in initial releases.

## Acceptance notes
No live trade or transaction, key generation, credential storage or real market data in Phase 1. The current visual metrics are dummy data and must be replaced by explicit unavailable/empty states when integrations are absent.

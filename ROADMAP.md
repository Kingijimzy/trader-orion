# Orion implementation backlog

## Foundation branch (current work)
- [x] Audit existing prototype, Compose app and corrected compile commit.
- [x] Create phone/tablet Compose structure, explicit API DTO/repository boundary without fake live data.
- [x] Define versioned FastAPI health, fixture candles, strategy proposal and risk-veto endpoints.
- [x] Define ports, database schema and event journal.
- [x] Add Python tests and Android repository contract tests.
- [x] Add CI jobs for Python and Android APK/test.
- [ ] Verify branch CI and APK artifact before merge.

## Next gates
1. **Client/backend contract integration:** Retrofit/Ktor choice, bounded timeouts, cancellation, DTO/error mapping; test against FastAPI OpenAPI. UI shows empty/unavailable/loading/error states, never placeholder-as-live.
2. **Market-data quality:** public-only Bybit adapter; source timestamps, freshness policy, sequence gaps, rate limits, retry/backoff and fixture parity tests. No API key required for public market data.
3. **SMC strategy spec:** multi-timeframe structure, swing/liquidity definitions, sweeps, BOS/CHOCH, displacement, OB/FVG, entry/invalidation/targets; write deterministic golden tests before using that label. Current algorithm is only a simple demo.
4. **Paper execution:** deterministic order/position state machine, idempotency, fee/slippage modelling, event replay, no live execution adapter.
5. **Persistence:** choose Android Room for local chat cache and server PostgreSQL/Alembic for shared durable event/journal data; migrations, backup/retention, access control and encryption threat model.
6. **Conversation/agents:** orchestration and specialist interfaces (market structure, options risk, research, portfolio); structured tool outputs, source citations, abstain/uncertainty behavior; risk service can veto independently.
7. **Image learning and research:** uploads user-controlled, private retention, vision parsing with human confirmation; external sources treated as untrusted data, provenance recorded.
8. **Portfolio and wallets:** read-only Bybit account using least privilege and public-address tracking only. Key generation/signing held back for independent security review.

Acceptance for next release: CI green for both jobs, screenshot review on one phone and one tablet emulator, API schema compatibility test, all example values either removed or labelled fixture, no credential scope beyond read-only.

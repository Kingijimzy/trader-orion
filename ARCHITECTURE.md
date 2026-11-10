# Orion foundation architecture

## Audited current state (before this branch)
- `design/` contains a static chat-first web prototype; figures/interactions are not connected to data/services.
- `android/` contains a working Jetpack Compose shell and seven sample-first pages. Build fix `29f25a01805251b3966cc63153604dbe487badb3` removes an inaccessible explicit Compose `weight` import. Prior GitHub Actions run built a debug APK and passed tests on that fix branch.
- Existing Android screen figures were fabricated; this branch must not treat them as quotes or real account metrics.
- No production exchange adapter, LLM/chat backend, key storage, wallet, paper ledger, database lifecycle or SMC engine was present.

## Module boundaries
- **Android client:** Compose UI, navigation, local presentation state, typed repository/API DTOs, user approval affordances. No strategy authority, secrets, exchange signing or orders.
- **Python API (`backend/src/orion/api.py`):** versioned FastAPI transport only. Domain schemas and services independent of HTTP.
- **Ports/adapters:** `MarketDataPort`, `StrategyPort`, `RiskPolicyPort`, `EventJournalPort`; deterministic fixture adapter now, public Bybit read-only adapter later.
- **Strategy:** versioned, deterministic, explainable proposal. SMC tags are a vocabulary only; the current fixture strategy compares consecutive closes and is explicitly NOT an SMC implementation.
- **Risk policy:** independent hard-stop veto. Initial API only evaluates paper eligibility and hard-codes `live_execution_allowed=false`. Strategy returns proposals, never orders.
- **Persistence:** SQLite schema foundation for conversations, memories, strategy versions, market observations and append-only domain-event ledger. SQLiteJournal provides atomic local append/read. Production requires migrations, durability, retention, encryption/backup design and isolation before credentials or user data.
- **Research/vision/portfolio/paper engine:** future modules must connect through ports, use provenance/freshness, and write auditable events. Not implemented as capable agents here.

## API contract
OpenAPI is checked in under `contracts/openapi.yaml`; API routes are `/api/v1/health`, `/api/v1/markets/{symbol}/candles`, `/api/v1/strategies/smc/proposals`, `/api/v1/risk/evaluate`. Market route currently returns `source=fixture` and `is_live=false`. Android has DTO/repository boundary with an explicit unavailable implementation; it does not fake live data or yet make HTTP requests.

## Security and stage gates
Read-only public market data first. No keys, seed phrases, signing, withdrawals, live orders or unattended execution in this foundation. Future account links must be least-privilege, with no withdrawal permission. Future wallet signing should remain device-local and be reviewed independently. Risk veto must not be overridable by the LLM.

## Structure added on feature branch
- `backend/`: typed domain, fixture market adapter, strategy/risk services, FastAPI API, SQLite event/data model and pytest suite.
- `contracts/`: API schema.
- `android/.../data/`: client DTOs/repository boundary.
- `.github/workflows/ci.yml`: independent Python test job and Android build/test/APK artifact job.

## Not yet delivered
No live Bybit feed, conversational model/agent system, visual-learning pipeline, news research, portfolio sync, working paper-order simulator, Android HTTP client/UI state integration, Room database, account auth, or production deployment. These remain explicit backlog items.

from __future__ import annotations

from datetime import datetime, timedelta, timezone

from .domain import MarketCandle, RiskDecision, StrategyProposal, StructureTag
from .ports import MarketDataPort, RiskPolicyPort, StrategyPort


class DeterministicFixtureMarketData(MarketDataPort):
    """Static, conspicuously non-live fixtures for development and tests."""

    def candles(self, symbol: str = "BTCUSDT", interval: str = "4h", limit: int = 20) -> tuple[MarketCandle, ...]:
        base = datetime(2026, 1, 1, tzinfo=timezone.utc)
        candles = []
        for i in range(max(0, min(limit, 100))):
            close = 100.0 + i * 0.8
            candle = MarketCandle(
                venue="fixture", symbol=symbol, interval=interval,
                timestamp=base + timedelta(hours=4 * i), open=close - 0.3,
                high=close + 0.5, low=close - 0.6, close=close,
                volume=1000.0 + i * 10, source="fixture",
            )
            candles.append(candle)
        return tuple(candles)


class BasicSourcingStructureStrategy(StrategyPort):
    """A transparent rule placeholder, not a profitable or production strategy."""

    def evaluate(self, candles: tuple[MarketCandle, ...]) -> StrategyProposal:
        if not candles:
            raise ValueError("at least one candle is required")
        latest = candles[-1]
        direction = "long" if len(candles) > 1 and latest.close > candles[-2].close else "neutral"
        tags = (StructureTag.BOS,) if direction == "long" else ()
        return StrategyProposal(
            strategy_id="smc-structure-demo",
            strategy_version="0.1.0",
            venue=latest.venue,
            symbol=latest.symbol,
            timeframe=latest.interval,
            direction=direction,
            structure_tags=tags,
            rationale="Fixture-only demonstration: last close compared with previous close. This is not validated SMC analysis or a trade recommendation.",
            execution="none",
        )


class HardStopRiskPolicy(RiskPolicyPort):
    """Risk can veto every proposal. This module cannot create or submit orders."""

    def evaluate(self, proposal: StrategyProposal, *, data_is_fresh: bool) -> RiskDecision:
        reasons: list[str] = []
        if not data_is_fresh:
            reasons.append("market data is stale or freshness is unknown")
        if proposal.execution != "none":
            reasons.append("proposal requests unsupported execution")
        if proposal.direction == "neutral":
            reasons.append("no directional setup")
        return RiskDecision(allowed_for_paper=not reasons, veto_reasons=tuple(reasons), live_execution_allowed=False)

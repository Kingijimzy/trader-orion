from __future__ import annotations

from typing import Protocol

from .domain import MarketCandle, RiskDecision, StrategyProposal


class MarketDataPort(Protocol):
    def candles(self, symbol: str, interval: str, limit: int) -> tuple[MarketCandle, ...]: ...


class StrategyPort(Protocol):
    def evaluate(self, candles: tuple[MarketCandle, ...]) -> StrategyProposal: ...


class RiskPolicyPort(Protocol):
    def evaluate(self, proposal: StrategyProposal, *, data_is_fresh: bool) -> RiskDecision: ...


class EventJournalPort(Protocol):
    def append(self, event_type: str, payload: dict[str, object]) -> None: ...

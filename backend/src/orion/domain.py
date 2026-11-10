from __future__ import annotations

from datetime import datetime, timezone
from enum import StrEnum
from typing import Literal
from uuid import UUID, uuid4

from pydantic import BaseModel, ConfigDict, Field


class StrictModel(BaseModel):
    model_config = ConfigDict(extra="forbid", frozen=True)


class MarketCandle(StrictModel):
    venue: str = Field(min_length=1, max_length=40)
    symbol: str = Field(min_length=1, max_length=40)
    interval: str = Field(min_length=1, max_length=12)
    timestamp: datetime
    open: float = Field(gt=0)
    high: float = Field(gt=0)
    low: float = Field(gt=0)
    close: float = Field(gt=0)
    volume: float = Field(ge=0)
    source: Literal["fixture", "public_api"]

    def valid_ohlc(self) -> bool:
        return self.low <= min(self.open, self.close) <= max(self.open, self.close) <= self.high


class StructureTag(StrEnum):
    BOS = "BOS"
    CHOCH = "CHOCH"
    SWEEP = "LIQUIDITY_SWEEP"
    DISPLACEMENT = "DISPLACEMENT"
    ORDER_BLOCK = "ORDER_BLOCK"
    FAIR_VALUE_GAP = "FAIR_VALUE_GAP"


class StrategyProposal(StrictModel):
    proposal_id: UUID = Field(default_factory=uuid4)
    strategy_id: str = Field(min_length=1, max_length=80)
    strategy_version: str = Field(min_length=1, max_length=32)
    venue: str
    symbol: str
    timeframe: str
    direction: Literal["long", "short", "neutral"]
    structure_tags: tuple[StructureTag, ...] = ()
    rationale: str = Field(min_length=1, max_length=2000)
    entry_zone: tuple[float, float] | None = None
    invalidation: float | None = None
    target_zones: tuple[tuple[float, float], ...] = ()
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    execution: Literal["none"] = "none"


class RiskDecision(StrictModel):
    allowed_for_paper: bool
    veto_reasons: tuple[str, ...] = ()
    live_execution_allowed: Literal[False] = False


class HealthResponse(StrictModel):
    status: Literal["ok"]
    service: str
    api_version: str


class MarketResponse(StrictModel):
    data: tuple[MarketCandle, ...]
    source: Literal["fixture"]
    is_live: Literal[False] = False

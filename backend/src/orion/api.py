from __future__ import annotations

from fastapi import FastAPI, HTTPException, Query

from .domain import HealthResponse, MarketResponse, RiskDecision, StrategyProposal
from .services import BasicSourcingStructureStrategy, DeterministicFixtureMarketData, HardStopRiskPolicy

app = FastAPI(title="Orion Intelligence API", version="0.1.0", docs_url="/api/v1/docs")
market_data = DeterministicFixtureMarketData()
strategy = BasicSourcingStructureStrategy()
risk = HardStopRiskPolicy()


@app.get("/api/v1/health", response_model=HealthResponse)
def health() -> HealthResponse:
    return HealthResponse(status="ok", service="orion-intelligence", api_version="v1")


@app.get("/api/v1/markets/{symbol}/candles", response_model=MarketResponse)
def candles(symbol: str, interval: str = Query(default="4h", max_length=12), limit: int = Query(default=20, ge=1, le=100)) -> MarketResponse:
    rows = market_data.candles(symbol.upper(), interval, limit)
    if not rows:
        raise HTTPException(status_code=404, detail="No fixture data")
    return MarketResponse(data=rows, source="fixture", is_live=False)


@app.post("/api/v1/strategies/smc/proposals", response_model=StrategyProposal)
def proposal(symbol: str = Query(default="BTCUSDT", max_length=40), interval: str = Query(default="4h", max_length=12)) -> StrategyProposal:
    rows = market_data.candles(symbol.upper(), interval, 20)
    return strategy.evaluate(rows)


@app.post("/api/v1/risk/evaluate", response_model=RiskDecision)
def evaluate_risk(item: StrategyProposal, data_is_fresh: bool = Query(default=False)) -> RiskDecision:
    return risk.evaluate(item, data_is_fresh=data_is_fresh)

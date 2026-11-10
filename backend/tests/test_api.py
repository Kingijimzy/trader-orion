from fastapi.testclient import TestClient

from orion.api import app
from orion.domain import StrategyProposal
from orion.services import BasicSourcingStructureStrategy, DeterministicFixtureMarketData, HardStopRiskPolicy

client = TestClient(app)


def test_health_is_versioned() -> None:
    response = client.get("/api/v1/health")
    assert response.status_code == 200
    assert response.json() == {"status": "ok", "service": "orion-intelligence", "api_version": "v1"}


def test_market_route_is_explicit_fixture_not_live() -> None:
    response = client.get("/api/v1/markets/BTCUSDT/candles?limit=3")
    assert response.status_code == 200
    assert response.json()["source"] == "fixture"
    assert response.json()["is_live"] is False
    assert len(response.json()["data"]) == 3


def test_fixture_is_deterministic_and_ohlc_valid() -> None:
    data = DeterministicFixtureMarketData()
    a = data.candles("BTCUSDT", "4h", 4)
    b = data.candles("BTCUSDT", "4h", 4)
    assert a == b
    assert all(c.valid_ohlc() for c in a)


def test_proposal_never_requests_execution_and_stale_data_vetoes() -> None:
    proposal = BasicSourcingStructureStrategy().evaluate(DeterministicFixtureMarketData().candles(limit=5))
    assert proposal.execution == "none"
    result = HardStopRiskPolicy().evaluate(proposal, data_is_fresh=False)
    assert not result.allowed_for_paper
    assert result.live_execution_allowed is False
    assert result.veto_reasons


def test_neutral_signal_vetoed_even_if_fresh() -> None:
    proposal = StrategyProposal(strategy_id="test", strategy_version="1", venue="fixture", symbol="X", timeframe="1m", direction="neutral", rationale="No setup")
    result = HardStopRiskPolicy().evaluate(proposal, data_is_fresh=True)
    assert not result.allowed_for_paper
    assert "no directional setup" in result.veto_reasons


def test_proposal_serializes_for_android_contract() -> None:
    response = client.post("/api/v1/strategies/smc/proposals?symbol=BTCUSDT&interval=4h")
    assert response.status_code == 200
    data = response.json()
    assert data["symbol"] == "BTCUSDT"
    assert data["execution"] == "none"
    assert isinstance(data["proposal_id"], str)
    assert isinstance(data["structure_tags"], list)


def test_risk_endpoint_never_allows_live_execution() -> None:
    proposal = client.post("/api/v1/strategies/smc/proposals").json()
    response = client.post("/api/v1/risk/evaluate?data_is_fresh=false", json=proposal)
    assert response.status_code == 200
    data = response.json()
    assert not data["allowed_for_paper"]
    assert data["live_execution_allowed"] is False
    assert data["veto_reasons"]

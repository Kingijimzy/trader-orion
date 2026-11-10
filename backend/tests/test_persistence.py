import pytest
from orion.persistence import SQLiteJournal


def test_journal_appends_and_reads_structured_events() -> None:
    journal = SQLiteJournal()
    first = journal.append("signal.proposed", {"symbol": "BTCUSDT", "live": False}, "c-1")
    assert journal.append("risk.vetoed", {"reason": "stale"}, "c-1")
    rows = journal.events()
    assert len(rows) == 2
    assert rows[0]["event_type"] == "risk.vetoed"
    assert rows[1]["id"] == first
    assert rows[1]["payload"] == {"live": False, "symbol": "BTCUSDT"}
    assert rows[1]["correlation_id"] == "c-1"


def test_journal_rejects_non_json_nan() -> None:
    journal = SQLiteJournal()
    with pytest.raises(ValueError):
        journal.append("bad", {"value": float("nan")})


def test_event_queries_have_bounded_limit() -> None:
    journal = SQLiteJournal()
    with pytest.raises(ValueError):
        journal.events(1001)

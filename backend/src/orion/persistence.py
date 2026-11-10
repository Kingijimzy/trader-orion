from __future__ import annotations

import json
import sqlite3
from datetime import datetime, timezone
from pathlib import Path
from threading import Lock
from uuid import uuid4

SCHEMA = """
PRAGMA foreign_keys = ON;
CREATE TABLE IF NOT EXISTS schema_migrations (
  version INTEGER PRIMARY KEY, applied_at TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS conversations (
  id TEXT PRIMARY KEY, title TEXT NOT NULL, created_at TEXT NOT NULL, updated_at TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS memories (
  id TEXT PRIMARY KEY, conversation_id TEXT, kind TEXT NOT NULL, content TEXT NOT NULL,
  source TEXT NOT NULL, created_at TEXT NOT NULL,
  FOREIGN KEY(conversation_id) REFERENCES conversations(id)
);
CREATE TABLE IF NOT EXISTS strategy_versions (
  strategy_id TEXT NOT NULL, version TEXT NOT NULL, definition_json TEXT NOT NULL,
  created_at TEXT NOT NULL, approved INTEGER NOT NULL DEFAULT 0,
  PRIMARY KEY(strategy_id, version)
);
CREATE TABLE IF NOT EXISTS event_ledger (
  id TEXT PRIMARY KEY, event_type TEXT NOT NULL, occurred_at TEXT NOT NULL,
  correlation_id TEXT, payload_json TEXT NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_events_time ON event_ledger(occurred_at);
CREATE INDEX IF NOT EXISTS idx_events_type ON event_ledger(event_type);
CREATE TABLE IF NOT EXISTS market_observations (
  id TEXT PRIMARY KEY, venue TEXT NOT NULL, symbol TEXT NOT NULL, timeframe TEXT NOT NULL,
  observed_at TEXT NOT NULL, source TEXT NOT NULL, payload_json TEXT NOT NULL
);
"""


class SQLiteJournal:
    """Local foundation only. Production deployments require encrypted storage and migration operations."""
    def __init__(self, path: str | Path = ":memory:") -> None:
        self._db = sqlite3.connect(str(path), check_same_thread=False)
        self._db.row_factory = sqlite3.Row
        self._lock = Lock()
        self._db.executescript(SCHEMA)
        self._db.execute("INSERT OR IGNORE INTO schema_migrations(version, applied_at) VALUES (?, ?)", (1, datetime.now(timezone.utc).isoformat()))
        self._db.commit()

    def append(self, event_type: str, payload: dict[str, object], correlation_id: str | None = None) -> str:
        if not event_type or len(event_type) > 120:
            raise ValueError("event_type must be 1..120 characters")
        event_id = str(uuid4())
        encoded = json.dumps(payload, sort_keys=True, separators=(",", ":"), allow_nan=False)
        with self._lock, self._db:
            self._db.execute(
                "INSERT INTO event_ledger(id,event_type,occurred_at,correlation_id,payload_json) VALUES (?,?,?,?,?)",
                (event_id, event_type, datetime.now(timezone.utc).isoformat(), correlation_id, encoded),
            )
        return event_id

    def events(self, limit: int = 100) -> list[dict[str, object]]:
        if not 1 <= limit <= 1000:
            raise ValueError("limit must be 1..1000")
        rows = self._db.execute("SELECT * FROM event_ledger ORDER BY occurred_at DESC,id DESC LIMIT ?", (limit,)).fetchall()
        return [{"id": r["id"], "event_type": r["event_type"], "occurred_at": r["occurred_at"], "correlation_id": r["correlation_id"], "payload": json.loads(r["payload_json"])} for r in rows]

    def close(self) -> None:
        self._db.close()

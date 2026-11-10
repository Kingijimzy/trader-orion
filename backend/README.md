# Orion Intelligence backend — foundation slice

## Local run

```sh
python -m venv .venv
. .venv/bin/activate
python -m pip install -e '.[test]'
uvicorn orion.api:app --reload --host 0.0.0.0 --port 8765
```

On the Android emulator, `10.0.2.2:8765` reaches the host loopback service; that development URL is set in the debug app. Physical Android devices need the host's reachable LAN address and matching local firewall/network configuration. The debug manifest allows cleartext only because this is an emulator development backend; production must use TLS and a deployment URL.

Open `/api/v1/docs`. Routes return only deterministic fixtures. `source=fixture` and `is_live=false` are explicit; do not interpret them as live market prices. The simple strategy is a transparent comparison fixture, not validated SMC or investment guidance.

## Tests

```sh
python -m pytest -q
```

The risk endpoint is independent of strategy generation and cannot authorize live execution. There are deliberately no order, wallet-signing, withdrawal or account-key endpoints. Android shows a connection state and does not fill in fake prices when the API is unavailable.

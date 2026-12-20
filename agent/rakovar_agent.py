#!/usr/bin/env python3
"""
RAKOVAR Agent — Authorized Remote Telemetry & Diagnostics Agent for owned Windows/Linux hosts.
Security guarantees:
- Explicit pairing token (HMAC-SHA256 authenticated requests).
- Binds to localhost (127.0.0.1) by default; LAN exposure requires explicit --host flag.
- Read-only telemetry & allowlisted diagnostic commands only (no covert persistence, no hidden camera).
- Full audit log of every request.
"""
import argparse
import hashlib
import hmac
import json
import os
import platform
import secrets
import shutil
import time
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from typing import Any, Dict, List


ALLOWED_DIAGNOSTICS = {"uptime", "hostname", "disk", "platform"}


class RakovarAgentCore:
    def __init__(self, pairing_token: str, root_dir: Path | None = None):
        self.pairing_token = pairing_token
        self.root_dir = (root_dir or Path.home()).resolve()
        self.audit_log: List[Dict[str, Any]] = []

    def verify_signature(self, timestamp: str, body: bytes, signature_hex: str) -> bool:
        try:
            ts = int(timestamp)
        except (TypeError, ValueError):
            return False
        if abs(int(time.time()) - ts) > 300:
            return False
        mac = hmac.new(
            self.pairing_token.encode("utf-8"),
            timestamp.encode("utf-8") + b"." + body,
            hashlib.sha256,
        ).hexdigest()
        return hmac.compare_digest(mac, signature_hex or "")

    def get_telemetry(self) -> Dict[str, Any]:
        usage = shutil.disk_usage(self.root_dir)
        load_avg = os.getloadavg() if hasattr(os, "getloadavg") else (0.0, 0.0, 0.0)
        return {
            "hostname": platform.node(),
            "os": f"{platform.system()} {platform.release()}",
            "arch": platform.machine(),
            "cpu_count": os.cpu_count() or 1,
            "load_avg": list(load_avg),
            "disk_total_gb": round(usage.total / (1024 ** 3), 2),
            "disk_free_gb": round(usage.free / (1024 ** 3), 2),
            "timestamp": int(time.time()),
        }

    def list_safe_directory(self, rel_path: str = "") -> List[Dict[str, Any]]:
        target = (self.root_dir / rel_path).resolve()
        if not target.is_relative_to(self.root_dir):
            raise PermissionError("Path traversal blocked")
        if not target.is_dir():
            raise FileNotFoundError("Directory not found")
        items = []
        for entry in sorted(target.iterdir(), key=lambda p: p.name)[:200]:
            items.append({
                "name": entry.name,
                "is_dir": entry.is_dir(),
                "size": entry.stat().st_size if entry.is_file() else 0,
            })
        return items

    def record_audit(self, action: str, client: str, allowed: bool):
        self.audit_log.append({
            "ts": int(time.time()),
            "action": action,
            "client": client,
            "allowed": allowed,
        })
        if len(self.audit_log) > 500:
            self.audit_log = self.audit_log[-500:]


def create_server(host: str, port: int, core: RakovarAgentCore) -> HTTPServer:
    class Handler(BaseHTTPRequestHandler):
        def _send_json(self, code: int, payload: Dict[str, Any]):
            raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
            self.send_response(code)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(raw)))
            self.end_headers()
            self.wfile.write(raw)

        def do_GET(self):
            ts = self.headers.get("X-Rakovar-Timestamp", "")
            sig = self.headers.get("X-Rakovar-Signature", "")
            if not core.verify_signature(ts, b"", sig):
                core.record_audit(self.path, self.client_address[0], False)
                self._send_json(401, {"error": "Unauthorized: invalid pairing signature"})
                return
            core.record_audit(self.path, self.client_address[0], True)
            if self.path == "/api/v1/telemetry":
                self._send_json(200, core.get_telemetry())
            elif self.path == "/api/v1/files":
                self._send_json(200, {"entries": core.list_safe_directory("")})
            elif self.path == "/api/v1/audit":
                self._send_json(200, {"events": core.audit_log[-50:]})
            else:
                self._send_json(404, {"error": "Unknown endpoint"})

        def log_message(self, format: str, *args):
            return  # quiet structured audit log

    return HTTPServer((host, port), Handler)


def main():
    parser = argparse.ArgumentParser(description="RAKOVAR Agent (Authorized Remote Telemetry)")
    parser.add_argument("--host", default="127.0.0.1", help="Bind address (default: 127.0.0.1)")
    parser.add_argument("--port", type=int, default=8976, help="Port (default: 8976)")
    parser.add_argument("--token", default="", help="Pairing token (generated automatically if empty)")
    args = parser.parse_args()

    token = args.token or secrets.token_hex(24)
    print(f"RAKOVAR Agent listening on http://{args.host}:{args.port}")
    print(f"Pairing token (keep private, do not commit): {token}")
    core = RakovarAgentCore(pairing_token=token)
    server = create_server(args.host, args.port, core)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        server.shutdown()


if __name__ == "__main__":
    main()

import hashlib
import hmac
import json
import tempfile
import threading
import time
import unittest
import urllib.error
import urllib.request
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from rakovar_agent import RakovarAgentCore, create_server


class TestRakovarAgent(unittest.TestCase):
    def setUp(self):
        self.tmpdir = tempfile.TemporaryDirectory()
        (Path(self.tmpdir.name) / "sample.txt").write_text("hello", encoding="utf-8")
        self.token = "test-pairing-secret-token"
        self.core = RakovarAgentCore(self.token, root_dir=Path(self.tmpdir.name))
        self.server = create_server("127.0.0.1", 0, self.core)
        self.port = self.server.server_address[1]
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()

    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.tmpdir.cleanup()

    def _signed_headers(self, body: bytes = b""):
        ts = str(int(time.time()))
        sig = hmac.new(self.token.encode(), ts.encode() + b"." + body, hashlib.sha256).hexdigest()
        return {"X-Rakovar-Timestamp": ts, "X-Rakovar-Signature": sig}

    def test_unauthenticated_request_rejected(self):
        with self.assertRaises(urllib.error.HTTPError) as ctx:
            urllib.request.urlopen(f"http://127.0.0.1:{self.port}/api/v1/telemetry")
        self.assertEqual(ctx.exception.code, 401)

    def test_authenticated_telemetry_and_files(self):
        req = urllib.request.Request(
            f"http://127.0.0.1:{self.port}/api/v1/telemetry",
            headers=self._signed_headers(),
        )
        with urllib.request.urlopen(req) as resp:
            self.assertEqual(resp.status, 200)
            data = json.loads(resp.read().decode())
            self.assertIn("hostname", data)
            self.assertGreaterEqual(data["cpu_count"], 1)

        req2 = urllib.request.Request(
            f"http://127.0.0.1:{self.port}/api/v1/files",
            headers=self._signed_headers(),
        )
        with urllib.request.urlopen(req2) as resp:
            entries = json.loads(resp.read().decode())["entries"]
            self.assertEqual([e["name"] for e in entries], ["sample.txt"])

    def test_path_traversal_blocked(self):
        with self.assertRaises(PermissionError):
            self.core.list_safe_directory("../../etc")


if __name__ == "__main__":
    unittest.main()

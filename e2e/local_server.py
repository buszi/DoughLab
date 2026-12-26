"""Runs the sync server on this computer, with a certificate that only the app built for sync_test.py trusts."""

import json
import os
import secrets
import socket
import socketserver
import ssl
import subprocess
import tempfile
import threading
import time
import urllib.error
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PROGRAM = ROOT / "server/build/install/kitchenlab-server/bin/kitchenlab-server"
PRIVATE_KEY = ROOT / "e2e/build/sync_test_key.pem"
# Gradle takes it from here into the app.
CERTIFICATE = ROOT / "androidApp/build/syncTest/res/raw/sync_test_certificate.pem"


def make_certificate():
    """Keeps the one from last time while it is valid, so that the app needn't be built again."""
    if PRIVATE_KEY.exists() and CERTIFICATE.exists():
        if subprocess.run(["openssl", "x509", "-in", CERTIFICATE, "-noout", "-checkend", "86400"], capture_output=True).returncode == 0:
            return
    for file in (PRIVATE_KEY, CERTIFICATE):
        file.parent.mkdir(parents=True, exist_ok=True)
    subprocess.run(["openssl", "req", "-x509", "-newkey", "rsa:2048", "-nodes", "-days", "30", "-subj", "/CN=localhost",
                    "-addext", "subjectAltName=DNS:localhost", "-keyout", PRIVATE_KEY, "-out", CERTIFICATE], check=True, capture_output=True)


class LocalServer:
    """The real server with an empty folder, and in front of it a proxy for HTTPS, as the user's reverse proxy is."""

    def __init__(self):
        self.key = secrets.token_hex(32)
        self.folder = tempfile.TemporaryDirectory(prefix="kitchenlab-sync-")
        self.backups = Path(self.folder.name) / "backups"
        self.backups.mkdir()
        self.http_port = free_port()
        self.process = None
        context = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
        context.load_cert_chain(CERTIFICATE, PRIVATE_KEY)
        self.proxy = Proxy(context, self.http_port)
        self.https_port = self.proxy.server_address[1]
        threading.Thread(target=self.proxy.serve_forever, daemon=True).start()

    def start(self):
        environment = {**os.environ, "KITCHENLAB_KEYS": f"test:{self.key}", "KITCHENLAB_DATA": self.folder.name, "KITCHENLAB_PORT": str(self.http_port),
                       "KITCHENLAB_BACKUP_KEY": secrets.token_hex(32), "KITCHENLAB_BACKUPS": str(self.backups)}
        self.process = subprocess.Popen([PROGRAM], env=environment, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        deadline = time.monotonic() + 20
        while True:
            try:
                return self._call("status")
            except (urllib.error.URLError, ConnectionError):
                if time.monotonic() > deadline:
                    raise RuntimeError("The server doesn't start") from None
                time.sleep(0.2)

    def stop(self):
        self.process.terminate()
        self.process.wait(timeout=20)

    def close(self):
        self.stop()
        self.proxy.shutdown()
        self.proxy.server_close()
        self.folder.cleanup()

    def documents(self) -> dict[tuple[str, str], dict]:
        """By kind and id, without the deleted ones."""
        return {(item["kind"], item["id"]): item for item in self._call("changes?since=0")["documents"] if item["content"] is not None}

    def photo_ids(self) -> set[str]:
        return set(self._call("photos")["ids"])

    def trash(self) -> list[dict]:
        return self._call("trash")["items"]

    def change(self, document: dict, **fields):
        """Changes a document as another device would."""
        change = {name: document.get(name) for name in ("kind", "id", "parentId", "formatVersion")}
        change |= {"content": document["content"] | fields, "baseRevision": document["revision"]}
        self._call("changes", {"deviceId": "other-device", "changes": [change]})

    def _call(self, path: str, body: dict | None = None):
        request = urllib.request.Request(
            f"http://127.0.0.1:{self.http_port}/v1/{path}",
            data=None if body is None else json.dumps(body).encode(),
            headers={"Authorization": f"Bearer {self.key}", "Content-Type": "application/json"},
        )
        with urllib.request.urlopen(request, timeout=20) as response:
            return json.load(response)


class Proxy(socketserver.ThreadingTCPServer):
    daemon_threads = True

    def __init__(self, context: ssl.SSLContext, target_port: int):
        super().__init__(("127.0.0.1", 0), ProxyHandler)
        self.context = context
        self.target_port = target_port


class ProxyHandler(socketserver.BaseRequestHandler):
    def handle(self):
        """Closes the connection if there is no server, which the app sees as one that can't be reached."""
        try:
            with self.server.context.wrap_socket(self.request, server_side=True) as client, \
                    socket.create_connection(("127.0.0.1", self.server.target_port)) as target:
                answers = threading.Thread(target=pump, args=(target, client), daemon=True)
                answers.start()
                pump(client, target)
                answers.join()
        except OSError:
            pass


def pump(source: socket.socket, target: socket.socket):
    try:
        while data := source.recv(65536):
            target.sendall(data)
        target.shutdown(socket.SHUT_WR)
    except OSError:
        # The other direction must end too.
        for side in (source, target):
            try:
                side.shutdown(socket.SHUT_RDWR)
            except OSError:
                pass


def free_port() -> int:
    with socket.socket() as probe:
        probe.bind(("127.0.0.1", 0))
        return probe.getsockname()[1]

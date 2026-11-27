#!/usr/bin/env python3
"""Run the local AI API, Laravel HTTP server, queue worker and scheduler together."""
from __future__ import annotations

import os
import shutil
import subprocess
import sys
import threading
import time
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
BACKEND = ROOT / "backend"
AI = ROOT / "ai"


def read_env(path: Path) -> dict[str, str]:
    values: dict[str, str] = {}
    if not path.is_file():
        return values
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        value = value.strip()
        if len(value) >= 2 and value[0] == value[-1] and value[0] in "\"'":
            value = value[1:-1]
        values[key.strip()] = value
    return values


def pump(name: str, stream) -> None:
    for line in iter(stream.readline, ""):
        print(f"[{name}] {line}", end="", flush=True)
    stream.close()


def stop_all(processes: list[tuple[str, subprocess.Popen]]) -> None:
    for _, process in processes:
        if process.poll() is None:
            process.terminate()
    deadline = time.monotonic() + 5
    for _, process in processes:
        if process.poll() is None:
            try:
                process.wait(timeout=max(0.1, deadline - time.monotonic()))
            except subprocess.TimeoutExpired:
                process.kill()
                process.wait()


def main() -> int:
    backend_env_path = BACKEND / ".env"
    if not backend_env_path.is_file():
        print("Chưa có backend/.env. Hãy chạy: python scripts/setup-dev.py", file=sys.stderr)
        return 1

    backend_env = read_env(backend_env_path)
    service_key = backend_env.get("AI_SERVICE_KEY", "")
    if not service_key:
        print("Thiếu AI_SERVICE_KEY trong backend/.env.", file=sys.stderr)
        return 1

    php = shutil.which("php")
    if not php:
        print("Không tìm thấy PHP trong PATH.", file=sys.stderr)
        return 1
    if not (BACKEND / "vendor" / "autoload.php").is_file():
        print("Chưa cài dependency Laravel. Chạy composer install trong thư mục backend/.", file=sys.stderr)
        return 1

    ai_python = AI / ".venv" / ("Scripts/python.exe" if os.name == "nt" else "bin/python")
    if not ai_python.is_file():
        print("Chưa cài môi trường AI. Tạo ai/.venv và cài ai/requirements.txt trước.", file=sys.stderr)
        return 1

    ai_env = os.environ.copy()
    ai_env["AI_SERVICE_KEY"] = service_key
    # The interviewer in ai/ uses Claude when a key is configured, else its rules engine.
    for name in ("ANTHROPIC_API_KEY", "ANTHROPIC_URL", "INTERVIEW_TURN_MODEL"):
        if backend_env.get(name):
            ai_env[name] = backend_env[name]
    definitions = [
        ("AI", [str(ai_python), "-m", "uvicorn", "service.main:app", "--host", "127.0.0.1", "--port", "8001"], AI, ai_env),
        ("API", [php, "-d", "upload_max_filesize=5M", "-d", "post_max_size=6M", "-d", "memory_limit=256M", "artisan", "serve", "--host=127.0.0.1", "--port=8000"], BACKEND, None),
        ("WORKER", [php, "artisan", "queue:work", "--tries=3", "--sleep=3"], BACKEND, None),
        # Daily jobs such as closing posts past their deadline (app:close-expired-jobs).
        ("SCHEDULER", [php, "artisan", "schedule:work"], BACKEND, None),
    ]
    processes: list[tuple[str, subprocess.Popen]] = []
    try:
        for name, command, cwd, env in definitions:
            process = subprocess.Popen(
                command,
                cwd=cwd,
                env=env,
                stdout=subprocess.PIPE,
                stderr=subprocess.STDOUT,
                text=True,
                encoding="utf-8",
                errors="replace",
                bufsize=1,
            )
            processes.append((name, process))
            threading.Thread(target=pump, args=(name, process.stdout), daemon=True).start()
            print(f"Đã khởi động {name}.", flush=True)

        print("Đang chạy: API http://127.0.0.1:8000, AI http://127.0.0.1:8001. Nhấn Ctrl+C để dừng tất cả.", flush=True)
        while True:
            for name, process in processes:
                code = process.poll()
                if code is not None:
                    print(f"{name} đã dừng (mã {code}); đang dừng các dịch vụ còn lại.", file=sys.stderr)
                    return code or 1
            time.sleep(0.5)
    except KeyboardInterrupt:
        print("Đang dừng các dịch vụ...", flush=True)
        return 0
    finally:
        stop_all(processes)


if __name__ == "__main__":
    raise SystemExit(main())

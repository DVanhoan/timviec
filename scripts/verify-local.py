"""Start real services on a disposable SQLite DB. Set PHP_BIN and AI_PYTHON if needed."""
import base64
import os
from pathlib import Path
import secrets
import socket
import subprocess
import sys
import tempfile
import time
from urllib.request import urlopen

root = Path(__file__).resolve().parents[1]
php = os.environ.get('PHP_BIN', 'php')
python = os.environ.get('AI_PYTHON', sys.executable)

def free_port():
    with socket.socket() as sock:
        sock.bind(('127.0.0.1', 0))
        return sock.getsockname()[1]

def wait_for(url, processes):
    for _ in range(100):
        if any(p.poll() is not None for p in processes):
            raise RuntimeError('A service exited before readiness')
        try:
            with urlopen(url, timeout=1) as response:
                if response.status == 200:
                    return
        except Exception:
            time.sleep(0.3)
    raise RuntimeError('Service did not become ready: '+url)

with tempfile.TemporaryDirectory(prefix='jobspot-integration-') as directory:
    temp = Path(directory)
    database = temp/'database.sqlite'
    database.touch()
    ai_port, api_port = free_port(), free_port()
    env = os.environ.copy()
    env.update({'APP_ENV': 'testing', 'APP_DEBUG': 'false',
                'APP_KEY': 'base64:'+base64.b64encode(secrets.token_bytes(32)).decode(),
                'DB_CONNECTION': 'sqlite', 'DB_DATABASE': str(database), 'QUEUE_CONNECTION': 'database',
                'CACHE_STORE': 'array', 'MAIL_MAILER': 'log', 'AI_SERVICE_KEY': secrets.token_hex(32),
                'AI_URL': f'http://127.0.0.1:{ai_port}', 'BACKEND_URL': f'http://127.0.0.1:{api_port}/api'})
    subprocess.run([php, 'artisan', 'migrate', '--force'], cwd=root/'backend', env=env, check=True)
    processes, logs = [], []
    try:
        commands = [
            ([python, '-m', 'uvicorn', 'service.main:app', '--host', '127.0.0.1', '--port', str(ai_port)], root/'ai'),
            ([php, '-S', f'127.0.0.1:{api_port}', '-t', 'public', 'public/index.php'], root/'backend'),
            ([php, 'artisan', 'queue:work', '--sleep=1', '--tries=1'], root/'backend')]
        for i, (command, cwd) in enumerate(commands):
            log = open(temp/f'service-{i}.log', 'w+')
            logs.append(log)
            processes.append(subprocess.Popen(command, cwd=cwd, env=env, stdout=log, stderr=subprocess.STDOUT))
        wait_for(f'http://127.0.0.1:{ai_port}/health', processes)
        wait_for(f'http://127.0.0.1:{api_port}/up', processes)
        subprocess.run([sys.executable, str(root/'scripts/smoke.py')], env=env, check=True)
    except Exception:
        for i, log in enumerate(logs):
            log.flush(); log.seek(0)
            print(f'Service {i}:\n'+log.read()[-6000:])
        raise
    finally:
        for process in processes:
            process.terminate()
        for process in processes:
            try:
                process.wait(timeout=5)
            except subprocess.TimeoutExpired:
                process.kill(); process.wait()
        for log in logs:
            log.close()

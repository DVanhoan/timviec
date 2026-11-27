"""Create a reproducible source handoff without installed dependencies or private data."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import os
root = Path(__file__).resolve().parents[1]
output = root.parent / 'recruitment-ai-source.zip'
skip_dirs = {'vendor', '.gradle', 'build', '.venv', '__pycache__', '.pytest_cache', '.git', '.idea'}
with ZipFile(output, 'w', ZIP_DEFLATED) as archive:
    for directory, dirs, files in os.walk(root):
        dirs[:] = sorted(d for d in dirs if d not in skip_dirs)
        for name in sorted(files):
            path = Path(directory) / name
            rel = path.relative_to(root).as_posix()
            if name in {'.env', 'local.properties', '.phpunit.result.cache'} or name.endswith(('.sqlite', '.sqlite-shm', '.sqlite-wal', '.pyc')):
                continue
            if (rel.startswith('backend/storage/') or rel.startswith('backend/bootstrap/cache/')) and name != '.gitignore':
                continue
            archive.write(path, 'recruitment/' + rel)
print(output)

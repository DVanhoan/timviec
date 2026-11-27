#!/usr/bin/env python3
import base64,secrets
from pathlib import Path
root=Path(__file__).resolve().parents[1]
env_path=root/'.env'
if not env_path.exists():
 env_path.write_text('APP_KEY=base64:'+base64.b64encode(secrets.token_bytes(32)).decode()+'\nAI_SERVICE_KEY='+secrets.token_hex(32)+'\nGOOGLE_CLIENT_ID=\n')
 env_path.chmod(0o600)
 print('Đã tạo .env.')
else:
 print('.env đã tồn tại; giữ nguyên cấu hình.')

values={}
for line in env_path.read_text().splitlines():
 if '=' in line and not line.lstrip().startswith('#'):
  key,value=line.split('=',1)
  values[key]=value

backend_env=root/'backend'/'.env'
if not backend_env.exists():
 template=(root/'backend'/'.env.example').read_text()
 template=template.replace('APP_KEY=', 'APP_KEY='+values.get('APP_KEY',''))
 template=template.replace('AI_SERVICE_KEY=', 'AI_SERVICE_KEY='+values.get('AI_SERVICE_KEY',''))
 backend_env.write_text(template)
 backend_env.chmod(0o600)
 print('Đã tạo backend/.env với khóa dùng chung cho Laravel và AI.')
else:
 print('backend/.env đã tồn tại; giữ nguyên cấu hình.')
print('Cấu hình MySQL trong backend/.env, cài dependency cho ai/ và backend/, chạy migration rồi dùng python scripts/run-dev.py để khởi động toàn bộ dịch vụ.')

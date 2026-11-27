FROM python:3.12-slim
WORKDIR /srv
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY . .
RUN useradd -m worker && chown -R worker:worker /srv
USER worker
CMD ["uvicorn","service.main:app","--host","0.0.0.0","--port","8001"]

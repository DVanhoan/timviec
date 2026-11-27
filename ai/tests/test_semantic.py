import os

os.environ["AI_SERVICE_KEY"] = "test-key"
import numpy as np
from fastapi.testclient import TestClient

from service import semantic
from service.core import rank
from service.main import app

client = TestClient(app)
H = {"X-Service-Key": "test-key"}


class FakeModel:
    """Embeds by topic words so tests do not need the real model."""

    TOPICS = ["android", "kotlin", "marketing", "seo"]

    def encode(self, texts, normalize_embeddings=True, batch_size=32):
        out = []
        for t in texts:
            v = np.array([1.0] + [3.0 * t.lower().count(w) for w in self.TOPICS])
            out.append(v / np.linalg.norm(v))
        return np.array(out)


def use_fake(monkeypatch):
    monkeypatch.setattr(semantic, "_model", lambda: FakeModel())
    semantic._cache.clear()


def test_without_the_model_semantic_is_left_out(monkeypatch):
    monkeypatch.setattr(semantic, "_model", lambda: None)
    assert semantic.similarity("Lập trình Android", "Android Developer") is None
    r = client.post("/v1/match", headers=H, json={
        "candidate": {"skills": ["Kotlin"], "text": "Lập trình Android"},
        "job": {"skills": ["Kotlin"], "text": "Android Developer"},
    }).json()
    assert "semantic" not in r["components"] and r["engine"] == "lexical"


def test_calibration_maps_the_e5_band_onto_0_1():
    assert semantic.calibrate(semantic.LOW - 0.05) == 0.0
    assert semantic.calibrate(semantic.HIGH + 0.05) == 1.0
    mid = (semantic.LOW + semantic.HIGH) / 2
    assert abs(semantic.calibrate(mid) - 0.5) < 1e-9


def test_semantic_component_ranks_related_text_higher(monkeypatch):
    use_fake(monkeypatch)
    cv = "Lập trình viên Android, viết ứng dụng bằng Kotlin"
    jobs = [
        {"skills": ["Java"], "text": "Tuyển lập trình viên Android Kotlin"},
        {"skills": ["Java"], "text": "Chuyên viên Marketing, SEO"},
    ]
    r = client.post("/v1/match-batch", headers=H, json={"candidate": {"skills": ["Java"], "text": cv}, "jobs": jobs}).json()
    assert r[0]["engine"] == "hybrid-semantic"
    assert r[0]["components"]["semantic"]["value"] > r[1]["components"]["semantic"]["value"]
    assert r[0]["score"] > r[1]["score"]  # same skills: meaning decides
    # Candidates against one job use the same component.
    c = client.post("/v1/match-candidates", headers=H, json={
        "job": jobs[0], "candidates": [{"skills": ["Java"], "text": cv}, {"skills": ["Java"], "text": "SEO và Marketing"}],
    }).json()
    assert c[0]["score"] > c[1]["score"]


def test_missing_text_on_one_side_skips_semantic(monkeypatch):
    use_fake(monkeypatch)
    assert semantic.similarities("", ["Android"]) == [None]
    assert semantic.similarities("Android", ["", "Android"])[0] is None
    assert rank({"skills": ["Kotlin"]}, {"skills": ["Kotlin"]}, None)["engine"] == "lexical"


def test_embeddings_are_cached(monkeypatch):
    use_fake(monkeypatch)
    calls = []
    real = FakeModel.encode

    def counting(self, texts, **k):
        calls.append(len(texts))
        return real(self, texts, **k)

    monkeypatch.setattr(FakeModel, "encode", counting)
    semantic.similarities("Android", ["Kotlin job", "SEO job"])
    semantic.similarities("Android", ["Kotlin job", "SEO job"])
    assert calls == [1, 2]  # second call hits the cache entirely

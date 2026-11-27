"""Semantic similarity between a CV and a job post (docs/ba/08-recruitment.md, mục 3).

Uses a multilingual sentence-embedding model (default intfloat/multilingual-e5-small,
which handles Vietnamese) so "lập trình ứng dụng di động" sits close to "Android
Developer" even when no skill name matches. Optional: when sentence-transformers is
not installed or EMBEDDINGS=off, similarity() returns None and the matcher simply
leaves the semantic component out.
"""
import hashlib
import os
from collections import OrderedDict
from functools import lru_cache

MODEL = os.getenv("EMBED_MODEL", "intfloat/multilingual-e5-small")
# e5 cosines are compressed into a narrow band. Measured on the demo data (10 CVs x 116
# posts): same-field pairs p10/p50/p90 = 0.841/0.879/0.907, other-field pairs
# 0.814/0.834/0.852. Map 0.83 (typical unrelated) .. 0.90 (strong match) onto 0..1.
LOW, HIGH = float(os.getenv("EMBED_LOW", "0.83")), float(os.getenv("EMBED_HIGH", "0.90"))
MAX_CHARS = 2000
_cache: "OrderedDict[str, list[float]]" = OrderedDict()
_CACHE_SIZE = 5000


@lru_cache(maxsize=1)
def _model():
    if os.getenv("EMBEDDINGS", "on").lower() == "off":
        return None
    try:
        from sentence_transformers import SentenceTransformer
    except ImportError:
        return None
    return SentenceTransformer(MODEL, device="cpu")


def available() -> bool:
    return _model() is not None


def _encode(texts: list[str], kind: str) -> list[list[float]]:
    """kind is "query" (CV) or "passage" (job post), the prefixes e5 models expect."""
    keys = [hashlib.sha1(f"{kind}:{t}".encode("utf-8")).hexdigest() for t in texts]
    missing = [(k, t) for k, t in zip(keys, texts) if k not in _cache]
    if missing:
        vectors = _model().encode(
            [f"{kind}: {t[:MAX_CHARS]}" for _, t in missing], normalize_embeddings=True, batch_size=32
        )
        for (k, _), v in zip(missing, vectors):
            _cache[k] = v.tolist()
            if len(_cache) > _CACHE_SIZE:
                _cache.popitem(last=False)
    for k in keys:
        _cache.move_to_end(k)
    return [_cache[k] for k in keys]


def calibrate(cosine: float) -> float:
    return max(0.0, min(1.0, (cosine - LOW) / (HIGH - LOW)))


def similarities(cv_text: str, job_texts: list[str]) -> list[float | None]:
    """Calibrated 0..1 similarity of one CV to many posts; None where a text is missing."""
    if not available() or not cv_text.strip():
        return [None] * len(job_texts)
    present = [i for i, t in enumerate(job_texts) if t and t.strip()]
    out: list[float | None] = [None] * len(job_texts)
    if not present:
        return out
    (q,) = _encode([cv_text], "query")
    passages = _encode([job_texts[i] for i in present], "passage")
    for i, p in zip(present, passages):
        out[i] = calibrate(sum(a * b for a, b in zip(q, p)))
    return out


def similarity(cv_text: str, job_text: str) -> float | None:
    return similarities(cv_text, [job_text])[0]

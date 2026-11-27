import os

os.environ["AI_SERVICE_KEY"] = "test-key"
os.environ.setdefault("EMBEDDINGS", "off")  # deterministic and fast; test_semantic.py covers embeddings
os.environ.pop("ANTHROPIC_API_KEY", None)
from fastapi.testclient import TestClient

from service import interview
from service.main import app

client = TestClient(app)
H = {"X-Service-Key": "test-key"}
JOB = {
    "title": "Android Developer",
    "description": "Phát triển ứng dụng Android.",
    "skills": ["Kotlin", "Docker", "Git"],
    "experience_years": 1,
}
CV = {"skills": ["Kotlin", "Git"], "experience_years": 1}
LONG_WITH_EXAMPLE = (
    "Trong dự án quản lý kho ở công ty cũ, tôi phụ trách màn hình nhập hàng bằng Kotlin, "
    "tôi tách phần xử lý ra ViewModel và viết test, kết quả là số lỗi giảm 30% sau hai tuần triển khai."
)


def plan_body(**kw):
    return {"role": "Android Developer", "level": "Junior", "language": "vi", "count": 5, **kw}


def turn_body(answer, group="technical", main_index=0, follow_ups=0, n=3):
    questions = [{"group": g, "text": f"Câu {i}"} for i, g in enumerate(["culture", "technical", "behavior"][:n])]
    return {
        "role": "Android Developer",
        "level": "Junior",
        "language": "vi",
        "questions": questions,
        "history": [{"kind": "main", "group": group, "question": "Câu hỏi", "answer": answer}],
        "main_index": main_index,
        "follow_ups": follow_ups,
    }


def test_plan_requires_service_key():
    assert client.post("/v1/interview/plan", json=plan_body()).status_code == 401


def test_plan_targets_job_skills_and_cv_gaps():
    r = client.post("/v1/interview/plan", headers=H, json=plan_body(job=JOB, candidate=CV)).json()
    assert r["engine"] == "rules"
    assert r["skills"] == {"matched": ["Git", "Kotlin"], "missing": ["Docker"]}
    qs = r["questions"]
    assert len(qs) == 5
    assert [q["group"] for q in qs] == ["culture", "technical", "technical", "behavior", "behavior"]
    # The missing skill is probed first, then a skill the CV does show.
    assert "Docker" in qs[1]["text"] and "chưa thể hiện" in qs[1]["text"]
    assert qs[2]["focus"] in ("Git", "Kotlin")


def test_plan_without_job_uses_generic_role_questions():
    r = client.post("/v1/interview/plan", headers=H, json=plan_body(count=3)).json()
    assert len(r["questions"]) == 3
    assert r["skills"] == {"matched": [], "missing": []}
    assert all("Android Developer" in q["text"] or q["group"] == "behavior" for q in r["questions"])


def test_short_answer_gets_a_follow_up():
    r = client.post("/v1/interview/turn", headers=H, json=turn_body("Tôi biết Kotlin khá tốt.")).json()
    assert r["action"] == "follow_up"
    assert r["say"].endswith(r["question"])


def test_answer_without_example_gets_example_follow_up():
    vague = "Tôi nghĩ chất lượng rất quan trọng nên tôi luôn cố gắng làm cẩn thận và kiểm tra kỹ mọi thứ trước khi giao cho người khác xem lại."
    r = client.post("/v1/interview/turn", headers=H, json=turn_body(vague)).json()
    assert r["action"] == "follow_up"
    assert "ví dụ" in r["question"]


def test_complete_answer_moves_to_next_main_question():
    r = client.post("/v1/interview/turn", headers=H, json=turn_body(LONG_WITH_EXAMPLE, main_index=1)).json()
    assert r["action"] == "next"
    assert r["question"] == "Câu 2" and r["group"] == "behavior"


def test_follow_up_budget_is_enforced():
    r = client.post("/v1/interview/turn", headers=H, json=turn_body("Ngắn.", follow_ups=1)).json()
    assert r["action"] == "next"


def test_last_main_question_ends_the_interview():
    r = client.post("/v1/interview/turn", headers=H, json=turn_body(LONG_WITH_EXAMPLE, group="behavior", main_index=2)).json()
    assert r["action"] == "end" and r["question"] is None


def test_llm_failure_falls_back_to_rules(monkeypatch):
    monkeypatch.setenv("ANTHROPIC_API_KEY", "x")

    def boom(*a, **k):
        raise RuntimeError("network down")

    monkeypatch.setattr(interview, "_llm", boom)
    r = client.post("/v1/interview/turn", headers=H, json=turn_body("Tôi biết Kotlin.")).json()
    assert r["engine"] == "rules" and r["action"] == "follow_up"
    p = client.post("/v1/interview/plan", headers=H, json=plan_body(job=JOB, candidate=CV)).json()
    assert p["engine"] == "rules" and len(p["questions"]) == 5


def test_llm_cannot_exceed_follow_up_budget(monkeypatch):
    monkeypatch.setenv("ANTHROPIC_API_KEY", "x")
    monkeypatch.setattr(
        interview,
        "_llm",
        lambda *a, **k: {"action": "follow_up", "ack": "Ừm.", "follow_up": "Thêm nữa?", "reason": "muốn hỏi thêm"},
    )
    r = client.post("/v1/interview/turn", headers=H, json=turn_body("Ngắn.", follow_ups=1)).json()
    assert r["engine"] == "llm" and r["action"] == "next"
    ok = client.post("/v1/interview/turn", headers=H, json=turn_body("Ngắn.", follow_ups=0)).json()
    assert ok["action"] == "follow_up" and ok["say"] == "Ừm. Thêm nữa?"


def test_llm_plan_with_wrong_count_falls_back(monkeypatch):
    monkeypatch.setenv("ANTHROPIC_API_KEY", "x")
    monkeypatch.setattr(interview, "_llm", lambda *a, **k: {"questions": [{"group": "culture", "text": "Hi"}]})
    r = client.post("/v1/interview/plan", headers=H, json=plan_body()).json()
    assert r["engine"] == "rules" and len(r["questions"]) == 5


def test_main_index_out_of_range_is_rejected():
    assert client.post("/v1/interview/turn", headers=H, json=turn_body("x", main_index=5)).status_code == 422


def test_soft_skills_are_not_used_as_technical_topics():
    job = {**JOB, "skills": ["Docker", "Làm việc nhóm", "Giải quyết vấn đề", "Kotlin"]}
    r = client.post("/v1/interview/plan", headers=H, json=plan_body(job=job, candidate=CV)).json()
    assert r["skills"]["missing"][0] == "Docker"
    techs = [q for q in r["questions"] if q["group"] == "technical"]
    assert all(q["focus"] in (None, "Docker", "Kotlin") for q in techs)

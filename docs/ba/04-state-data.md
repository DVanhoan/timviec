# 04 — Trạng thái và dữ liệu

## 1. Trạng thái buổi phỏng vấn (`InterviewSession`)
```
setup ──bắt đầu──▶ in_progress ──thoát/tạm dừng──▶ paused ──tiếp tục──▶ in_progress
                       │                              │
                       │ hết số câu / hết giờ         │ quá 24h (BR-17)
                       ▼                              ▼
                   evaluating ◀────── đủ dữ liệu ─── expired ──không đủ dữ liệu──▶ closed
                    │      │
          chấm xong ▼      ▼ chấm lỗi
              evaluated   evaluation_failed ──thử lại──▶ evaluating
 
 in_progress / paused ──hủy──▶ cancelled        evaluating ──<2 câu hợp lệ──▶ insufficient_data
```
| Trạng thái | Ý nghĩa | Ứng viên làm được |
|---|---|---|
| `setup` | Đã chọn tham số, chưa bắt đầu | Sửa tham số, bắt đầu, hủy |
| `in_progress` | Đang phỏng vấn | Trả lời, nghe lại, thoát |
| `paused` | Tạm dừng (giữ 24h) | Tiếp tục, kết thúc, hủy |
| `evaluating` | Đang chấm | Chờ |
| `evaluated` | Có báo cáo | Xem, xóa |
| `evaluation_failed` | Chấm lỗi | Thử lại, xóa |
| `insufficient_data` | Dưới 2 câu hợp lệ (BR-08) | Xem thông báo, xóa |
| `expired` | Tạm dừng quá hạn | Hệ thống tự chuyển sang `evaluating` hoặc `closed` |
| `cancelled` / `closed` | Kết thúc không có báo cáo | Xem trong lịch sử, xóa |

Chuyển trạng thái chỉ thực hiện ở **backend**; app không tự ghi trạng thái.

## 2. Trạng thái lượt hỏi đáp (`InterviewTurn`)
`asked` (AI đã hỏi) → `transcribing` (đang chép lời) → `reviewing` (chờ ứng viên xem chữ) → `answered` (đã gửi) · hoặc `skipped` (im lặng, BR-03) · `failed` (chép lời lỗi → chuyển sang gõ chữ).

## 3. Từ điển dữ liệu
### InterviewSession
| Trường | Kiểu | Ghi chú |
|---|---|---|
| id | số | Khóa chính |
| user_id | số | Chủ sở hữu (BR-01) |
| job_post_id | số, null | Tin tuyển dụng nếu chọn từ danh sách |
| position_title | chuỗi 2–80 | Luôn có (lấy từ tin hoặc nhập tay) |
| level | enum | `intern`, `junior`, `middle`, `senior` |
| language | enum | `vi`, `en` (BR-14) |
| question_count | số 3–8 | Số câu chính |
| resume_id | số, null | CV đã `ready` nếu chọn (BR-10) |
| status | enum | Mục 1 |
| started_at / ended_at | thời điểm | |
| paused_at | thời điểm, null | Tính hạn 24h |
| total_seconds | số | Tổng thời lượng thực tế |
| consent_id | số | Bản ghi đồng ý áp dụng (BR-06) |

### InterviewTurn
| Trường | Kiểu | Ghi chú |
|---|---|---|
| id, session_id | số | |
| seq | số | Thứ tự trong buổi |
| role | enum | `interviewer` (AI) hoặc `candidate` |
| kind | enum | `main`, `follow_up`, `intro`, `closing` |
| question_index | số | Câu chính mà lượt này thuộc về |
| text | chuỗi | Câu hỏi hoặc chữ trả lời (đã sửa) |
| raw_transcript | chuỗi, null | Chữ nhận dạng gốc, để đối chiếu lỗi |
| input_mode | enum, null | `voice` hoặc `typed` |
| duration_seconds | số, null | Thời lượng nói |
| status | enum | Mục 2 |

### Evaluation
| Trường | Kiểu | Ghi chú |
|---|---|---|
| id, session_id | số | Một buổi có một kết quả (BR-11) |
| overall_score | số 0–100 | Trung bình có trọng số (xem `05`) |
| summary | chuỗi | Tóm tắt 2–4 câu |
| strengths | danh sách chuỗi | 2–5 ý |
| improvements | danh sách chuỗi | 2–5 ý, mỗi ý có hành động cụ thể |
| model_info | chuỗi | Tên mô hình và phiên bản prompt (để truy vết) |
| created_at | thời điểm | |

### EvaluationCriterion (mỗi tiêu chí một dòng)
| Trường | Kiểu | Ghi chú |
|---|---|---|
| evaluation_id, code | | `relevance`, `expertise`, `structure`, `clarity`, `evidence` |
| score | số 0–10 | |
| reason | chuỗi | Bắt buộc, trích dẫn từ câu trả lời |

### QuestionFeedback (mỗi câu chính một dòng)
| Trường | Kiểu | Ghi chú |
|---|---|---|
| evaluation_id, question_index | | |
| score | số 0–10 | |
| feedback | chuỗi | Nhận xét |
| better_answer_outline | chuỗi | Dàn ý trả lời tốt hơn (không viết thay toàn bộ) |

### Consent
| Trường | Kiểu | Ghi chú |
|---|---|---|
| id, user_id | số | |
| version | chuỗi | Phiên bản nội dung đồng ý |
| accepted_at | thời điểm | |
| revoked_at | thời điểm, null | |

### Dữ liệu dùng lại (không đổi)
`User` (có vai trò), `JobPost` (title, description, skills, experience_years, level), `Resume` (trạng thái pending/processing/ready/failed, kỹ năng trích xuất).

## 4. Định dạng kết quả chấm (hợp đồng giữa backend và dịch vụ AI)
```json
{
  "overall_score": 72,
  "summary": "Bạn trả lời rõ ràng nhưng thiếu ví dụ cụ thể về dự án thực tế.",
  "criteria": [
    {"code": "relevance", "score": 8, "reason": "Câu 1 trả lời đúng trọng tâm về REST API."},
    {"code": "expertise", "score": 6, "reason": "Chưa giải thích được sự khác nhau giữa PUT và PATCH."},
    {"code": "structure", "score": 7, "reason": "..."},
    {"code": "clarity", "score": 8, "reason": "..."},
    {"code": "evidence", "score": 5, "reason": "Không nêu số liệu hay kết quả cụ thể."}
  ],
  "strengths": ["Trả lời mạch lạc", "Dùng đúng thuật ngữ"],
  "improvements": ["Thêm ví dụ theo cấu trúc STAR", "Nêu kết quả đo được"],
  "questions": [
    {"index": 1, "score": 7, "feedback": "...", "better_answer_outline": "..."}
  ]
}
```
Backend **kiểm tra lại** định dạng này (điểm trong khoảng, đủ 5 tiêu chí, có lý do) trước khi lưu; sai định dạng thì tính là chấm lỗi và cho thử lại.

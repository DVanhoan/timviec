# 03 — Quy tắc nghiệp vụ

Mỗi quy tắc là một ràng buộc phải được **kiểm bởi backend** và có test. Giá trị số là mặc định **[Cần xác nhận]**, đặt trong cấu hình để chỉnh không cần sửa code.

| Mã | Quy tắc | Liên quan |
|---|---|---|
| BR-01 | Mỗi buổi phỏng vấn thuộc đúng một người dùng. Chỉ chủ sở hữu được xem, sửa, xóa; truy cập buổi của người khác trả về lỗi không tìm thấy. | US-21, 22, 23 |
| BR-02 | Số **câu chính** 3–8 (mặc định 5). AI được hỏi nối tiếp **tối đa 1 lần mỗi câu chính**. Tổng lượt AI hỏi trong một buổi ≤ 2 × số câu chính. | US-06, 13 |
| BR-03 | Mỗi câu trả lời tối đa **120 giây**; hết giờ thì tự dừng. Im lặng 15 giây: AI nhắc 1 lần. Im lặng 30 giây: tính bỏ qua câu đó. | US-11, 17 |
| BR-04 | Tổng thời lượng một buổi tối đa **30 phút**. Vượt mức: kết thúc tự động và chấm phần đã trả lời. | US-16 |
| BR-05 | Câu trả lời đã gửi **không được trả lời lại**. Được sửa chữ chép lời **trước khi gửi**. Nghe lại câu hỏi không giới hạn. Câu trả lời hợp lệ có tối thiểu 5 từ. | US-12, 14 |
| BR-06 | Phải có **đồng ý (consent)** trước khi ghi âm hoặc gửi nội dung tới dịch vụ AI. Lưu thời điểm và phiên bản nội dung đồng ý. Có thể thu hồi; thu hồi thì không bắt đầu buổi mới. | US-08 |
| BR-07 | **Không lưu âm thanh.** Âm thanh chỉ tồn tại trong bộ nhớ tạm để chuyển thành chữ; chỉ lưu bản chép lời (chữ). | US-08, 11 |
| BR-08 | Chỉ chấm điểm khi có **ít nhất 2 câu trả lời hợp lệ**. Ngược lại buổi có trạng thái "không đủ dữ liệu" và không có điểm. | US-18 |
| BR-09 | Vị trí là tin tuyển dụng có thật **hoặc** chức danh nhập tay (2–80 ký tự, không chứa liên kết). Chức danh nhập tay không có mô tả, AI hỏi theo kiến thức chung của chức danh đó. | US-05 |
| BR-10 | Khi gắn CV, AI **chỉ dùng thông tin có trong CV và tin tuyển dụng**; không được bịa kinh nghiệm hoặc kỹ năng của ứng viên. CV phải ở trạng thái `ready`. | US-07 |
| BR-11 | Kết quả chấm **không đổi** sau khi tạo. Chỉ cho chấm lại khi chấm thất bại; không cho chấm lại để "đổi điểm". | US-20, 22 |
| BR-12 | Nội dung không liên quan hoặc lăng mạ: AI nhắc nhở **1 lần**; lặp lại thì kết thúc buổi và chấm phần đã làm. | US-13 |
| BR-13 | Mỗi người tối đa **5 buổi mỗi ngày** (kiểm soát chi phí AI). Vượt mức: báo rõ lúc nào dùng lại được. | US-05 |
| BR-14 | Ngôn ngữ buổi phỏng vấn **cố định từ lúc tạo**, quyết định ngôn ngữ câu hỏi, nhận dạng giọng nói và báo cáo. | US-06 |
| BR-15 | Xóa buổi là xóa **vĩnh viễn** toàn bộ chữ và kết quả; phải xác nhận. Xóa tài khoản xóa mọi buổi. | US-23 |
| BR-16 | Mỗi người chỉ có **một buổi đang diễn ra** (đang làm hoặc tạm dừng) tại một thời điểm. | US-05, 15 |
| BR-17 | Buổi tạm dừng được giữ **24 giờ**. Quá hạn: tự chấm phần đã làm nếu đủ BR-08, không thì đóng với trạng thái hết hạn. | US-15 |
| BR-18 | Mọi báo cáo phải hiển thị nhãn **"điểm do AI gợi ý, mang tính tham khảo"**. Điểm không được dùng để quyết định tuyển dụng. | US-18 |
| BR-19 | Mật khẩu tối thiểu 8 ký tự; đặt lại mật khẩu thu hồi các phiên đang đăng nhập. | US-01, 03 |
| BR-20 | Mọi API sau đăng nhập cần token hợp lệ; giới hạn tần suất gọi để chống lạm dụng. | NFR-04 |

## Mã lỗi nghiệp vụ (đề xuất)
| Tình huống | Mã HTTP |
|---|---|
| Dữ liệu sai định dạng hoặc ngoài khoảng cho phép | 422 |
| Chưa đăng nhập hoặc phiên hết hạn | 401 |
| Truy cập buổi của người khác | 404 (không tiết lộ tồn tại) |
| Chưa đồng ý consent, đã có buổi đang diễn ra, hết hạn mức ngày | 409 / 429 kèm mã lỗi nghiệp vụ |
| Dịch vụ AI không phản hồi | 503, cho thử lại |

## Ghi chú hiện thực — người phỏng vấn theo lượt (2026-11-20)
- **BR-02**: sau mỗi câu trả lời, service `ai/` (`POST /v1/interview/turn`) quyết định `follow_up` / `next` / `end`. Giới hạn 1 câu nối tiếp mỗi câu chính được kiểm trong code (`MAX_FOLLOW_UPS`), không tin vào model. Câu chính luôn lấy từ kế hoạch đã lưu (`interview_sessions.plan`), model không được thay.
- **BR-09 / BR-10**: buổi gắn tin tuyển dụng (`job_post_id`) gửi cho AI mô tả, yêu cầu, kỹ năng của tin và kỹ năng, số năm kinh nghiệm từ CV `ready` (CV đang chọn, nếu không có thì CV mới nhất). Kỹ năng khớp và còn thiếu do bộ đối sánh CV/JD sẵn có tính, câu hỏi kỹ thuật ưu tiên kỹ năng còn thiếu.
- **Hai engine**: có `ANTHROPIC_API_KEY` thì dùng Claude (`INTERVIEW_TURN_MODEL`, mặc định Haiku); không có khóa hoặc gọi lỗi thì dùng engine luật (ngân hàng câu hỏi, khoảng trống kỹ năng, nhận diện câu trả lời quá ngắn / thiếu ví dụ / thiếu kết quả). Nếu cả service `ai/` không phản hồi, backend chuyển sang câu chính kế tiếp để buổi không bị kẹt.


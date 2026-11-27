# 06 — Màn hình và luồng

## 1. Luồng chính
```
Đăng nhập/Đăng ký ──▶ Trang chủ ──▶ Thiết lập ──▶ Đồng ý + kiểm tra mic ──▶ Phòng phỏng vấn
                          │                                                    │
                          │                                  tạm dừng ◀────────┤
                          ▼                                                    ▼
                       Lịch sử ◀──────── Kết quả ◀──────── Đang chấm ◀── kết thúc
                          │                 │
                          └──▶ Chi tiết buổi/báo cáo ◀── Chi tiết từng câu
```

## 2. Danh sách màn hình
| Mã | Màn | Mục đích | Story | Tái dùng |
|---|---|---|---|---|
| S-01 | Welcome, Đăng nhập, Đăng ký, Quên mật khẩu | Tài khoản | US-01–04 | **Đã có** |
| S-02 | Trang chủ | Bắt đầu buổi mới, tiếp tục buổi đang dở, lối vào Lịch sử | US-15, 21 | Làm lại (layout Home hiện có) |
| S-03 | Thiết lập buổi | Chọn vị trí, cấp độ, ngôn ngữ, số câu, CV | US-05–07 | Mới (dùng Field, Tag, Action) |
| S-04 | Đồng ý và kiểm tra mic | Consent, xin quyền, thử mic | US-08–09 | Mới |
| S-05 | Phòng phỏng vấn | AI hỏi, ứng viên nói, xem chữ, gửi | US-10–17 | Mới |
| S-06 | Xác nhận thoát | Tạm dừng, kết thúc, hủy | US-15 | Mới (dùng Sheet) |
| S-07 | Đang chấm | Chờ báo cáo, thử lại khi lỗi | US-18, 20 | Mới |
| S-08 | Kết quả | Điểm tổng, điểm tiêu chí, mạnh/yếu | US-18 | Mới |
| S-09 | Chi tiết từng câu | Câu hỏi, câu trả lời, nhận xét | US-19 | Mới |
| S-10 | Lịch sử | Danh sách buổi, xu hướng điểm, xóa | US-21–24 | Mới (dùng Panel, Section) |
| S-11 | Cài đặt | Dark mode, thu hồi đồng ý, đăng xuất | US-04, 08.3 | **Đã có**, rút gọn |

Tổng cộng khoảng **11 màn** (so với 41 màn hiện tại). Các màn thuộc phần tạm dừng chỉ bị ẩn khỏi điều hướng.

## 3. Điều hướng
Thanh dưới có 3 mục: **Trang chủ**, **Lịch sử**, **Cài đặt**. Phòng phỏng vấn (S-05) và Đang chấm (S-07) là màn toàn trang, không có thanh dưới để tránh thoát nhầm.

## 4. Trạng thái bắt buộc của từng màn
| Màn | Trống | Đang tải | Lỗi |
|---|---|---|---|
| S-02 | Chưa có buổi nào: lời mời bắt đầu buổi đầu tiên | Khung chờ | Báo lỗi + thử lại |
| S-03 | Không có vị trí phù hợp: gợi ý nhập tay (US-05.2) | Đang tải danh sách vị trí | Báo lỗi + cho nhập tay |
| S-05 | — | "AI đang suy nghĩ" (US-10.2) | Mất mạng, nhận dạng lỗi → gõ chữ (US-17) |
| S-07 | — | Tiến trình chấm | Chấm lỗi → Thử lại (US-20) |
| S-08 | Không đủ dữ liệu (US-18.3) | — | Không tải được → Thử lại |
| S-10 | Chưa có buổi: lời mời luyện | Khung chờ | Báo lỗi + thử lại |

## 5. Quy tắc giao diện của phòng phỏng vấn (S-05)
- Phần trên: người phỏng vấn AI (hình đại diện đơn giản), chỉ báo "AI đang hỏi/đang nghe/đang suy nghĩ", số câu (ví dụ 2/5), đồng hồ buổi.
- Giữa: câu hỏi hiện bằng chữ, nút **Nghe lại**.
- Dưới: nút mic lớn; trong lúc ghi hiện đồng hồ đếm và thanh mức âm; sau khi ghi hiện **chữ chép lời có thể sửa** và nút Gửi.
- Luôn có lối **gõ chữ** thay mic (US-17.2) và nút thoát (S-06).
- Màu theo design system; chữ nút lấy đúng màu nội dung của nút (đã gặp lỗi chữ nút navy trên nền navy ở bản cũ).

## 6. Thiết kế còn thiếu
File Figma hiện có (`job-ux`) **chưa có** các màn S-03 đến S-10. Cần thiết kế 8 màn này trên Figma, dùng đúng token màu và component hiện có, trước hoặc song song với lát cắt tương ứng. Các màn S-01 và S-11 đã có thiết kế.

## 7. Tham chiếu luồng X-Interview (bản web) và cách chuyển sang mobile
Luồng tham chiếu gồm 5 bước. Bảng dưới ghi cách mỗi bước thành màn mobile.

| Bước web | Nội dung web | Màn mobile | Mã |
|---|---|---|---|
| Kiểm tra thiết bị | Xem trước camera, bật/tắt camera (không bắt buộc), thử mic có thanh sóng, mẹo thành công, nút Vào phỏng vấn | Một màn cuộn dọc: xem trước camera (tùy chọn), khối thử mic, 4 mẹo dạng thẻ, nút dưới cùng | S-04 |
| Chuẩn bị phòng | Hộp thoại 3 bước: phòng, kịch bản, người phỏng vấn tham gia; thanh phần trăm | Bảng giữa màn hình với 3 bước và thanh tiến trình | S-04b |
| Phòng phỏng vấn | Nền tối; avatar AI cạnh khung camera có nhãn REC; thẻ câu hỏi lớn; đồng hồ buổi và đồng hồ câu; thanh Nộp câu trả lời; bên trái Gợi ý trả lời (khung START/END); bên phải Lộ trình theo nhóm | Nền tối. Trên: avatar AI và khung camera nhỏ. Giữa: thẻ câu hỏi. Dưới: thanh điều khiển. **Gợi ý trả lời** và **Lộ trình** là hai ngăn kéo từ dưới lên (không đủ chỗ hai cột) | S-05 |
| Kết quả | Vòng điểm tổng, 4 tiêu chí trên biểu đồ radar, khớp CV/JD, chia sẻ | Màn cuộn: vòng điểm, radar, danh sách tiêu chí, khớp CV/JD, chia sẻ | S-08 |
| Chi tiết từng câu | Danh sách câu bên trái; bên phải điểm câu, video, bản ghi, điểm mạnh, cần cải thiện, tóm tắt AI, gợi ý trả lời, Thử lại câu này/Thử lại toàn bộ | Danh sách câu; chọn một câu mở màn chi tiết riêng với đủ các khối trên | S-09 |

### Điểm lệch so với bản BA — ĐÃ CHỐT theo đề xuất (chủ dự án xác nhận)
| # | Tham chiếu làm | BA hiện tại | Đề xuất |
|---|---|---|---|
| D1 | 12 câu, chia nhóm: Văn hóa phù hợp, Kỹ năng kỹ thuật, Hành vi | 5 câu (BR-02) | Giữ số câu cấu hình được, mặc định 5; thêm nhóm câu làm Lộ trình |
| D2 | Điểm mỗi câu 0–100 | Điểm mỗi câu 0–10, tổng 0–100 | Giữ 0–10 mỗi câu |
| D3 | 4 tiêu chí: Nội dung, Tự tin, Rõ ràng, Liên quan | 5 tiêu chí có trọng số | Giữ 5 tiêu chí |
| D4 | **Gợi ý trả lời** hiện ngay trong lúc phỏng vấn (khung START/END) | Chưa có | Thêm, tắt mặc định ở chế độ thi thật; bật ở chế độ luyện |
| D5 | **Thử lại câu này**, **Thử lại toàn bộ** | Không cho trả lời lại (BR-05) | Chỉ cho thử lại ở chế độ luyện, tạo bản ghi mới, không ghi đè điểm cũ (BR-11) |
| D6 | Camera và video bản ghi | Không lưu âm thanh, không có camera (BR-07) | Camera chỉ xem trước, không ghi hình; bỏ video khỏi chi tiết câu |
| D7 | Khớp CV/JD | Ngoài phạm vi bản đầu | Hoãn sang sau bản đầu; backend đã có đối sánh CV với tin để dùng lại |
| D8 | Chia sẻ kết quả | Chưa có | Hoãn |

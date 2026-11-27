# 01 — Tầm nhìn và phạm vi

## 1. Bài toán
Thị trường tuyển dụng có hai phía cùng gặp khó:
- **Người tìm việc** (sinh viên, người mới đi làm) không biết việc nào hợp với mình, nộp hồ sơ đại trà, không biết hồ sơ còn thiếu gì và ít cơ hội luyện phỏng vấn.
- **Nhà tuyển dụng** nhận nhiều hồ sơ không phù hợp, mất thời gian lọc thủ công, khó tìm được ứng viên tốt khi họ chưa nộp đơn.

## 2. Mục tiêu sản phẩm
> **CareerUp** là nền tảng tuyển dụng có AI: giúp **ứng viên tìm được việc phù hợp** và giúp **nhà tuyển dụng tìm được đúng người**, bằng cách hiểu CV và tin tuyển dụng để đối sánh, xếp hạng và giải thích.

| Mã | Mục tiêu | Cách đo |
|---|---|---|
| G1 | Ứng viên tìm được việc phù hợp nhanh | Từ lúc tải CV đến lúc có danh sách gợi ý có điểm và lý do ≤ 1 phút; tìm kiếm không dấu cho kết quả như có dấu |
| G2 | Điểm khớp CV – tin đáng tin | Ứng viên có đủ kỹ năng chuyên môn của tin đạt ≥ 70 điểm; kỹ năng mềm không làm sai lệch thứ hạng (xem `08`, mục 3) |
| G3 | Nhà tuyển dụng lọc hồ sơ nhanh | Danh sách ứng viên xếp theo điểm AI kèm kỹ năng khớp/thiếu; đổi trạng thái đơn trong ≤ 2 thao tác |
| G4 | Hai bên kết nối được với nhau | Ứng viên nhận thông báo mỗi khi đơn đổi trạng thái; hai bên nhắn tin trong hệ thống |
| G5 | Ứng viên tự nâng chất lượng | Phỏng vấn thử với AI theo đúng tin tuyển dụng và CV, có báo cáo điểm (module phỏng vấn, `02`–`07`) |

## 3. Người dùng và kênh
| Vai trò | Kênh | Việc chính |
|---|---|---|
| **Ứng viên** | Ứng dụng Android | Tạo hồ sơ, tải CV, tìm và lưu việc, xem gợi ý và điểm khớp, ứng tuyển, theo dõi đơn, nhắn tin, luyện phỏng vấn với AI |
| **Nhà tuyển dụng** | Web | Hồ sơ công ty, đăng/sửa/đóng tin, xem ứng viên xếp theo điểm AI, đổi trạng thái đơn, xem CV, nhắn tin |
| **Quản trị viên** | Web | Thống kê, khoá/mở tài khoản, đóng tin vi phạm, kiểm duyệt cộng đồng |
| **Hệ thống AI** | Service `ai/` | Trích kỹ năng từ CV, đối sánh CV – tin, gợi ý việc, phỏng vấn thử và chấm điểm |

## 4. Phạm vi
### Lõi tuyển dụng (ưu tiên cao nhất)
1. Tài khoản: đăng ký (ứng viên trên app, nhà tuyển dụng trên web), đăng nhập, quên mật khẩu, khoá tài khoản.
2. Hồ sơ ứng viên và CV: tải CV (PDF, DOCX, TXT), AI trích kỹ năng và số năm kinh nghiệm, ứng viên sửa lại kết quả, chọn CV dùng để ứng tuyển.
3. Tìm việc: từ khoá, địa điểm (gõ không dấu vẫn tìm được), ngành, cấp bậc, hình thức, mức lương, ngày đăng; lưu việc.
4. Gợi ý việc làm: chấm toàn bộ tin đang mở theo CV, trả về điểm, kỹ năng khớp, kỹ năng thiếu.
5. Ứng tuyển: một đơn cho mỗi tin, kèm CV và thư giới thiệu; điểm AI được chụp lại tại thời điểm nộp.
6. Nhà tuyển dụng: đăng tin, danh sách ứng viên xếp theo điểm AI, lọc theo trạng thái, xem CV, đổi trạng thái theo luồng (`08`, mục 2).
7. Kết nối: thông báo hai chiều, nhắn tin ứng viên – nhà tuyển dụng (gửi kèm CV).
8. **Tìm ứng viên chủ động**: nhà tuyển dụng xem ứng viên cho phép được tìm thấy, xếp theo điểm khớp AI với từng tin, gửi lời mời ứng tuyển.
9. **Lịch phỏng vấn**: đặt/đổi lịch (thời gian, hình thức, địa điểm), ứng viên xác nhận trên app.
10. **Hạn nộp hồ sơ**, tin quá hạn tự đóng.
11. **Mong muốn công việc**: ưu tiên trong gợi ý và báo việc mới phù hợp.
12. **Đính kèm kết quả phỏng vấn thử** vào đơn ứng tuyển.
13. **Đối sánh ngữ nghĩa**: embedding đa ngôn ngữ hiểu CV và mô tả công việc (không chỉ trùng tên kỹ năng).
14. **Báo ứng viên mới phù hợp** cho nhà tuyển dụng.
15. Quản trị: thống kê, khoá tài khoản, đóng tin, kiểm duyệt.

### Tính năng hỗ trợ
- **Phỏng vấn thử với AI** (module riêng, tài liệu `02`–`07`): AI hỏi theo từng lượt, bám theo tin tuyển dụng và CV, chấm điểm theo rubric.
- Cộng đồng: bài viết, bình luận, theo dõi công ty.

### Kế hoạch tiếp theo (chưa làm)
| Mã | Tính năng |
|---|---|
| — | (đã làm hết N1–N7) |

### Không làm
Thanh toán/gói tin trả phí, phỏng vấn video thời gian thực, ứng dụng iOS, nhiều người dùng cho một công ty.

## 5. Ranh giới về AI
- Điểm AI là **gợi ý để xếp hạng và giải thích**, không phải quyết định tuyển dụng. Mọi màn hình có điểm đều ghi rõ điều này.
- AI không dùng tên, tuổi, giới tính, ảnh, liên hệ để chấm điểm.
- Ứng viên luôn được xem và sửa kết quả AI trích từ CV trước khi dùng.

## 6. Kiến trúc tóm tắt
```
App Android (ứng viên) ─┐
                        ├─▶ Laravel (API + web nhà tuyển dụng/quản trị, MySQL)
Web (NTD, quản trị) ────┘            │
                                     ▼
                            ai/ (FastAPI): trích kỹ năng CV, đối sánh CV – tin,
                            gợi ý việc, phỏng vấn theo lượt
```

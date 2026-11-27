# Tài liệu BA — CareerUp (nền tảng tuyển dụng có AI)

Trạng thái: **Đang dùng** · Nhánh: `develop`

**Lõi của CareerUp là tuyển dụng**: ứng viên tìm được việc phù hợp, nhà tuyển dụng tìm được đúng người, nhờ AI hiểu CV và tin tuyển dụng. **Phỏng vấn thử với AI** là module hỗ trợ ứng viên, tài liệu riêng ở `02`–`07`.

## Mục lục
| File | Nội dung |
|---|---|
| [01-vision-scope.md](01-vision-scope.md) | **Toàn sản phẩm**: bài toán, mục tiêu, người dùng, phạm vi, kế hoạch tiếp theo |
| [08-recruitment.md](08-recruitment.md) | **Lõi tuyển dụng**: user story, luồng trạng thái đơn, cách tính điểm khớp CV – tin, quy tắc RB-xx |
| [02-user-stories.md](02-user-stories.md) | *Module phỏng vấn:* User story kèm tiêu chí chấp nhận (Given/When/Then) |
| [03-business-rules.md](03-business-rules.md) | *Module phỏng vấn:* Quy tắc nghiệp vụ đánh số BR-xx (giới hạn, thời gian, quyền riêng tư…) |
| [04-state-data.md](04-state-data.md) | *Module phỏng vấn:* Sơ đồ trạng thái, từ điển dữ liệu, định dạng kết quả chấm |
| [05-scoring-rubric.md](05-scoring-rubric.md) | *Module phỏng vấn:* Tiêu chí chấm điểm, thang điểm, cách kiểm định chất lượng AI |
| [06-screens-flow.md](06-screens-flow.md) | *Module phỏng vấn:* Danh sách màn hình, luồng, trạng thái trống/lỗi, phần tái dùng từ app hiện có |
| [07-nfr-risks-plan.md](07-nfr-risks-plan.md) | *Module phỏng vấn:* Yêu cầu phi chức năng, rủi ro, kế hoạch giai đoạn, Definition of Done, câu hỏi mở |

## Quy ước
- **RS-xx / RB-xx**: story và quy tắc lõi tuyển dụng (`08`) · **US-xx**: user story phỏng vấn · **AC**: tiêu chí chấp nhận · **BR-xx**: quy tắc nghiệp vụ · **S-xx**: màn hình · **NFR-xx**: yêu cầu phi chức năng.
- Mọi thay đổi nghiệp vụ phải sửa tài liệu này **trước** khi sửa code; mỗi lát cắt code phải ghi rõ nó hoàn thành US/AC nào.
- Mục có nhãn **[Cần xác nhận]** là giả định mặc định, chưa được chủ dự án chốt.

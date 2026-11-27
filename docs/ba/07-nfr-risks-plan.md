# 07 — Yêu cầu phi chức năng, rủi ro, kế hoạch

## 1. Yêu cầu phi chức năng (đề xuất, **[Cần xác nhận]**)
| Mã | Yêu cầu | Chỉ tiêu |
|---|---|---|
| NFR-01 | Độ trễ AI hỏi câu kế tiếp | ≥ 90% lượt trong 6 giây (từ lúc gửi tới lúc hiện câu hỏi) |
| NFR-02 | Chép lời | Trả chữ trong 5 giây cho câu trả lời 60 giây ở ≥ 90% lượt |
| NFR-03 | Chấm điểm | Báo cáo xong trong 60 giây sau khi kết thúc buổi 5 câu, ≥ 90% buổi |
| NFR-04 | Bảo mật | Token cho mọi API riêng tư; HTTPS khi triển khai thật; giới hạn tần suất; không ghi nội dung câu trả lời vào log |
| NFR-05 | Quyền riêng tư | Thực hiện BR-06, BR-07, BR-15; chỉ gửi nội dung cần thiết tới dịch vụ AI |
| NFR-06 | Tương thích | Android 8.0 trở lên (đúng `minSdk = 26`) |
| NFR-07 | Khả năng tiếp cận | Luôn có lối thay thế bằng chữ cho mic (US-17.2); cỡ chữ đọc được; tương phản đủ ở cả sáng và tối |
| NFR-08 | Độ tin cậy | Mất mạng giữa chừng không làm mất câu trả lời đã nhập (US-17.1) |
| NFR-09 | Chi phí | Có hạn mức 5 buổi/ngày/người (BR-13) và ghi nhận chi phí AI mỗi buổi để theo dõi |
| NFR-10 | Truy vết | Lưu tên mô hình và phiên bản prompt cho mỗi kết quả chấm |

## 2. Rủi ro
| # | Rủi ro | Mức | Cách giảm |
|---|---|---|---|
| R1 | Nhận dạng giọng nói tiếng Việt sai, làm hỏng câu trả lời | Cao | Thử sớm ở giai đoạn 0; cho sửa chữ trước khi gửi (US-12); có lối gõ chữ |
| R2 | Điểm AI thiếu nhất quán hoặc thiếu căn cứ | Cao | Rubric rõ, kiểm định theo `05` mục 5, bắt buộc lý do, kiểm tra định dạng ở backend |
| R3 | Chi phí và độ trễ khi gọi AI nhiều lượt | Trung bình | Giới hạn số câu, lượt nối tiếp và hạn mức ngày; theo dõi chi phí |
| R4 | Quyền riêng tư (ghi âm, gửi dịch vụ ngoài) | Cao | Consent rõ, không lưu âm thanh, xóa vĩnh viễn |
| R5 | Mic khó thử trên emulator | Trung bình | Dùng điện thoại thật (cáp USB); có chế độ gõ chữ để kiểm thử logic |
| R6 | Phạm vi phình ra lại (thêm tính năng ngoài MVP) | Trung bình | Mọi thay đổi phải sửa tài liệu BA trước; hàng chờ "ngoài phạm vi" ở `02` |
| R7 | Thiếu thiết kế Figma cho các màn mới | Trung bình | Thiết kế S-03 đến S-10 trong giai đoạn 0–1 |
| R8 | Phụ thuộc khóa API và ngân sách | Cao | Chốt dịch vụ và ngân sách ở giai đoạn 0 (câu hỏi mở Q3) |

## 3. Kế hoạch theo giai đoạn
| GĐ | Nội dung | Kết quả cần có | Story |
|---|---|---|---|
| 0 | BA được duyệt; thiết kế Figma 8 màn mới; **thử nghiệm rủi ro**: vòng nói → chữ → câu hỏi → đọc to trên điện thoại thật; chấm thử trên bộ mẫu | Tài liệu duyệt; bản thử chạy được; số liệu độ trễ và độ chính xác | — |
| 1 | **Phòng phỏng vấn bằng chữ**: backend buổi/lượt, AI sinh câu hỏi, màn S-02, S-03, S-05 (gõ chữ), S-06 | Hoàn thành một buổi bằng chữ từ thiết lập đến kết thúc | US-05, 06, 10, 13, 15, 16 |
| 2 | **Thêm giọng nói**: consent, mic, nhận dạng, đọc to, xử lý lỗi | Buổi bằng giọng nói chạy trên điện thoại thật | US-08, 09, 11, 12, 14, 17 |
| 3 | **Báo cáo điểm và lịch sử**: chấm theo rubric, màn S-07 đến S-10, xu hướng | Báo cáo đầy đủ; lịch sử; kiểm định AI đạt ngưỡng | US-18–24 |
| 4 | **Chất lượng**: test, đối chiếu Figma, ảnh chụp bằng chứng trên điện thoại thật, bảo mật, dọn phần tạm dừng | Gói nghiệm thu + báo cáo kiểm thử Before/After | NFR-01–10 |

Mỗi giai đoạn chia thành các **lát cắt dọc**: tiêu chí chấp nhận → backend + test → màn hình → chạy với backend thật → ảnh chụp. Một lúc chỉ làm một lát cắt.

## 4. Definition of Done (một lát cắt xong khi…)
1. Mọi AC của story trong lát cắt đều có test (backend feature test; app: ViewModel test cho logic) **và đều đạt**.
2. Các quy tắc BR liên quan được backend kiểm và có test trường hợp vi phạm.
3. Có đủ trạng thái trống, đang tải, lỗi (mục 4 của `06`).
4. Chạy thật trên máy (emulator hoặc điện thoại) với backend thật, **không dùng dữ liệu giả**; có ảnh chụp đính kèm.
5. Giao diện đúng design system và Figma (nếu có); đọc được ở cả chế độ sáng và tối.
6. Không còn lỗi mức chặn; tài liệu BA được cập nhật nếu nghiệp vụ đổi.
7. Đã review và merge vào `develop` qua nhánh riêng.

## 5. Câu hỏi mở — đã chốt
| # | Câu hỏi | Quyết định | Ghi chú |
|---|---|---|---|
| Q1 | Hạn nộp / mốc bảo vệ | Chưa có ngày; làm theo thứ tự giai đoạn, mỗi giai đoạn tự đứng được | Có ngày thì gán lại |
| Q2 | Ngôn ngữ | Tiếng Việt mặc định, có English (A1) | Phase 0 đo cả hai |
| Q3 | Dịch vụ AI, ngân sách | Phase 0: nhận dạng giọng nói và đọc to dùng sẵn của Android (miễn phí, không cần khóa). Sinh câu hỏi và chấm điểm dùng mô hình đám mây qua backend, khóa lấy từ biến môi trường `.env` | **Còn thiếu khóa API và hạn mức chi** để làm từ Phase 1 |
| Q4 | Phía nhà tuyển dụng | Không (A3) | |
| Q5 | Ngành | IT trước (A2) | |
| Q6 | Số câu, thời lượng | 5 câu, 120 giây/câu, tối đa 30 phút | |
| Q7 | Thu hồi đồng ý | Có (US-08.3) | |
| Q8 | Chức danh | Nhập tự do (BR-09) | |

## 6. Phase 0 — việc cụ thể
1. Spike giọng nói trên máy: xin quyền mic, nhận dạng vi-VN và en-US, đọc to; đo độ trễ và tỉ lệ nhận đúng.
2. Chấm thử trên 10 buổi mẫu (cần khóa API, làm khi có Q3).
3. Thiết kế Figma 8 màn mới.
Kết quả ghi vào `docs/ba/evidence/phase0.md`.

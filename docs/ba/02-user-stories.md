# 02 — User story và tiêu chí chấp nhận

Vai trò mặc định trong mọi story: **Ứng viên**. Tiêu chí dùng dạng Given/When/Then. Mỗi AC có mã (ví dụ US-10.1) để test và lát cắt code trỏ đúng tới nó.

## E1 — Tài khoản
**US-01 Đăng ký.** Là người dùng mới, tôi muốn tạo tài khoản bằng tên, email và mật khẩu.
- US-01.1 Given email chưa tồn tại và mật khẩu hợp lệ, When đăng ký, Then tạo tài khoản và vào Trang chủ.
- US-01.2 Given email đã tồn tại, When đăng ký, Then báo "email đã được sử dụng" và không tạo thêm.
- US-01.3 Given mật khẩu quá yếu hoặc email sai định dạng, When đăng ký, Then báo lỗi cụ thể ngay tại ô nhập.

**US-02 Đăng nhập.**
- US-02.1 Given thông tin đúng, When đăng nhập, Then vào Trang chủ và giữ phiên theo lựa chọn "Remember me".
- US-02.2 Given thông tin sai, When đăng nhập, Then báo "email hoặc mật khẩu không đúng" (không tiết lộ cái nào sai).
- US-02.3 Given phiên hết hạn (401), When gọi bất kỳ API, Then quay về Đăng nhập kèm thông báo.

**US-03 Quên và đặt lại mật khẩu.**
- US-03.1 Given email có tài khoản, When yêu cầu, Then gửi mã đặt lại và hiện màn "kiểm tra email".
- US-03.2 Given mã hợp lệ, When nhập mật khẩu mới, Then đổi được và đăng nhập lại được; mã cũ không dùng lại.

**US-04 Đăng xuất.** Given đã đăng nhập, When đăng xuất, Then xóa phiên trên máy và về Đăng nhập.

## E2 — Thiết lập buổi phỏng vấn
**US-05 Chọn vị trí.** Tôi muốn chọn vị trí mình luyện.
- US-05.1 Given có tin tuyển dụng, When mở bước chọn vị trí, Then thấy danh sách có tìm kiếm theo tên.
- US-05.2 Given tôi không thấy vị trí mình cần, When nhập chức danh tự do (ví dụ "Backend Developer"), Then dùng được chức danh đó (BR-09).
- US-05.3 Given chưa chọn vị trí, When bấm Bắt đầu, Then nút bị khóa và báo cần chọn vị trí.

**US-06 Chọn cấp độ, ngôn ngữ, số câu.**
- US-06.1 Cấp độ: Intern/Fresher, Junior, Middle, Senior (mặc định Fresher). Ngôn ngữ: Tiếng Việt, English (mặc định Tiếng Việt). Số câu chính: 3–8 (mặc định 5).
- US-06.2 Given tôi đổi giá trị ngoài khoảng cho phép, Then hệ thống từ chối và giữ giá trị hợp lệ gần nhất.

**US-07 Gắn CV (tùy chọn).**
- US-07.1 Given tôi có CV đã phân tích xong (`ready`), When chọn "Dùng CV của tôi", Then AI hỏi sát kỹ năng và kinh nghiệm trong CV (BR-10).
- US-07.2 Given tôi không chọn CV, Then buổi vẫn tạo được và AI hỏi theo vị trí.
- US-07.3 Given CV đang xử lý hoặc lỗi, Then CV đó không chọn được và hiện lý do.

**US-08 Đồng ý ghi âm và xử lý AI.**
- US-08.1 Given lần đầu bắt đầu, Then hiện nội dung nêu rõ: ghi âm để chuyển thành chữ, gửi nội dung tới dịch vụ AI, không lưu âm thanh (BR-06, BR-07); phải bấm đồng ý mới tiếp tục.
- US-08.2 Given tôi từ chối, Then không bắt đầu buổi nào và không gửi dữ liệu đi.
- US-08.3 Given đã đồng ý, Then lưu thời điểm đồng ý và không hỏi lại ở các buổi sau (có thể thu hồi trong Cài đặt).

**US-09 Kiểm tra micro.**
- US-09.1 Given lần đầu dùng mic, When hệ thống xin quyền, Then tôi cấp được; nếu từ chối thì hiện hướng dẫn mở cài đặt và cho chọn chế độ **gõ chữ**.
- US-09.2 Given đã cấp quyền, When thử nói, Then thấy thanh mức âm thay đổi và có thể nghe lại một đoạn thử.

## E3 — Phòng phỏng vấn
**US-10 AI mở đầu và hỏi câu 1.**
- US-10.1 Given buổi đã bắt đầu, Then AI chào ngắn, giới thiệu vai trò và hỏi câu đầu; câu hỏi hiện bằng chữ và được đọc to.
- US-10.2 Given AI trả lời chậm quá 8 giây, Then hiện trạng thái "AI đang suy nghĩ"; quá 30 giây thì báo lỗi và cho thử lại (US-17).

**US-11 Trả lời bằng giọng nói.**
- US-11.1 Given đến lượt tôi, When giữ hoặc bấm nút mic và nói, Then thấy chỉ báo đang ghi và đồng hồ đếm lên đến giới hạn (BR-03).
- US-11.2 Given tôi dừng ghi, Then âm thanh được chuyển thành chữ và hiện cho tôi xem.
- US-11.3 Given hết thời gian tối đa của câu, Then tự dừng ghi và chuyển sang bước xem chữ.

**US-12 Xem và sửa chữ trước khi gửi.**
- US-12.1 Given chữ chép lời hiện ra, When tôi sửa lỗi nhận dạng rồi bấm Gửi, Then AI nhận nội dung đã sửa.
- US-12.2 Given chữ rỗng hoặc dưới ngưỡng tối thiểu, When bấm Gửi, Then báo "câu trả lời quá ngắn" và cho nói lại **trước khi gửi** (BR-05).
- US-12.3 Given tôi đã gửi, Then không thể trả lời lại câu đó (BR-05).

**US-13 AI hỏi nối tiếp.**
- US-13.1 Given câu trả lời mơ hồ hoặc thiếu ví dụ, Then AI có thể hỏi **một** câu nối tiếp (BR-02).
- US-13.2 Given câu trả lời đã đủ rõ, Then AI chuyển sang câu chính kế tiếp.
- US-13.3 Given đã hỏi hết số câu chính đã chọn, Then AI cảm ơn và kết thúc buổi.

**US-14 Nghe lại câu hỏi.** Given đang ở một câu, When bấm "Nghe lại", Then câu hỏi được đọc lại; không giới hạn số lần và không tính điểm.

**US-15 Tạm dừng và thoát giữa chừng.**
- US-15.1 Given đang phỏng vấn, When bấm thoát, Then hỏi xác nhận: "Tạm dừng" hoặc "Kết thúc và chấm phần đã làm" hoặc "Hủy buổi".
- US-15.2 Given chọn tạm dừng, Then buổi giữ lại và tiếp tục được trong thời hạn (BR-17).
- US-15.3 Given app bị đóng đột ngột, When mở lại, Then thấy buổi đang dở kèm lựa chọn tiếp tục hoặc kết thúc.

**US-16 Kết thúc tự động.** Given tổng thời lượng đạt giới hạn (BR-04), Then AI nói lời kết và buổi chuyển sang chấm điểm với phần đã trả lời.

**US-17 Xử lý lỗi trong buổi.**
- US-17.1 Given mất mạng khi gửi câu trả lời, Then giữ nguyên chữ tôi đã nhập, báo lỗi và cho thử lại; không mất câu trả lời.
- US-17.2 Given nhận dạng giọng nói thất bại, Then cho tôi **gõ câu trả lời** thay thế.
- US-17.3 Given tôi im lặng, Then AI nhắc một lần sau 15 giây; sau 30 giây tính là bỏ qua câu đó và sang câu kế (BR-03).

## E4 — Đánh giá
**US-18 Nhận báo cáo điểm.**
- US-18.1 Given buổi kết thúc và đủ dữ liệu (BR-08), Then hiện trạng thái "đang chấm" và tự chuyển sang báo cáo khi xong.
- US-18.2 Given báo cáo xong, Then thấy: điểm tổng (0–100), điểm từng tiêu chí (0–10) kèm lý do, điểm mạnh, điểm cần cải thiện, và nhãn "điểm do AI gợi ý, mang tính tham khảo".
- US-18.3 Given không đủ dữ liệu (BR-08), Then báo "chưa đủ câu trả lời để chấm" và không hiển thị điểm.

**US-19 Xem chi tiết từng câu.** Given trong báo cáo, When mở một câu, Then thấy câu hỏi, câu trả lời của tôi (chữ), điểm câu, nhận xét và gợi ý cách trả lời tốt hơn.

**US-20 Chấm lại khi lỗi.** Given chấm điểm thất bại, When bấm "Thử lại", Then hệ thống chấm lại; dữ liệu buổi không mất (BR-11).

## E5 — Lịch sử và tiến bộ
**US-21 Danh sách buổi.** Given có buổi đã làm, Then thấy danh sách mới nhất trước: vị trí, ngày, điểm tổng, trạng thái; có trạng thái trống khi chưa có buổi.
**US-22 Xem lại báo cáo.** Given chọn một buổi đã chấm, Then mở lại đúng báo cáo, không đổi điểm (BR-11).
**US-23 Xóa buổi.** Given tôi chọn xóa, Then xác nhận rồi xóa vĩnh viễn chữ và kết quả (BR-15).
**US-24 Xu hướng điểm.** Given ≥ 2 buổi đã chấm cùng vị trí, Then thấy biểu đồ điểm tổng theo thời gian và tiêu chí tiến bộ nhiều nhất.

## Ngoài phạm vi bản đầu (ghi nhận để tránh nhầm)
Nhà tuyển dụng tạo phỏng vấn và xem ứng viên; ghi hình video; hội thoại thời gian thực; luyện nhóm; xuất PDF báo cáo; nhắc lịch luyện tập.

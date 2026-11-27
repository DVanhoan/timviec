# 08 — Lõi tuyển dụng: user story, quy tắc, đối sánh CV – tin

Tài liệu `02`–`07` mô tả module phỏng vấn thử. File này mô tả **lõi tuyển dụng**: ứng viên tìm việc và nhà tuyển dụng tìm người. Mã story `RS-xx`, quy tắc `RB-xx`.

## 1. User story chính
### Ứng viên (app)
**RS-01 Tải và kiểm tra CV.** Là ứng viên, tôi muốn tải CV để AI hiểu kỹ năng của tôi.
- RS-01.1 Given file PDF/DOCX/TXT ≤ 5 MB, When tải lên, Then CV ở trạng thái "Đang phân tích" rồi "Sẵn sàng" kèm danh sách kỹ năng và số năm kinh nghiệm.
- RS-01.2 Given kết quả AI có kỹ năng sai, When sửa và lưu, Then mọi điểm khớp sau đó dùng kết quả đã sửa.
- RS-01.3 AI không được coi tên công ty hay chức danh ở dòng tiêu đề kinh nghiệm là kỹ năng (RB-06).

**RS-02 Tìm việc.**
- RS-02.1 Given gõ "da nang" hoặc "Đà Nẵng", When tìm theo địa điểm, Then kết quả như nhau (RB-01).
- RS-02.2 Lọc được theo ngành, cấp bậc, hình thức, nơi làm việc, mức lương, số ngày đăng; chỉ hiện tin đang mở.

**RS-03 Gợi ý việc làm.**
- RS-03.1 Given CV đã chọn ở trạng thái sẵn sàng, When mở Gợi ý, Then **mọi tin đang mở** được chấm và sắp theo điểm giảm dần (RB-04), mỗi tin có kỹ năng khớp và kỹ năng thiếu.
- RS-03.2 Kỹ năng hiển thị đúng cách tin tuyển dụng viết (tiếng Việt), không hiện tên chuẩn hoá nội bộ (RB-05).

**RS-04 Ứng tuyển và theo dõi.**
- RS-04.1 Mỗi ứng viên chỉ nộp một đơn cho một tin; nộp lần hai báo "Bạn đã ứng tuyển công việc này".
- RS-04.2 Điểm khớp được chụp lại lúc nộp, không đổi khi CV đổi sau đó.
- RS-04.3 Mỗi lần đơn đổi trạng thái, ứng viên nhận thông báo.

**RS-07 Mong muốn công việc và báo việc mới.**
- RS-07.1 Ứng viên khai vị trí mong muốn, nơi làm, hình thức, nơi làm việc, mức lương tối thiểu (triệu/tháng) và bật/tắt "Báo khi có việc mới phù hợp".
- RS-07.2 Gợi ý việc làm ưu tiên tin hợp mong muốn: thứ hạng = điểm khớp CV + tối đa 10 điểm thưởng theo mong muốn (RB-14); điểm khớp hiển thị không đổi, kèm lý do "Hợp mong muốn".
- RS-07.3 Khi một tin mới được đăng (hoặc mở lại), ứng viên bật báo việc và hợp mong muốn nhận thông báo "Việc mới phù hợp" nếu điểm khớp CV ≥ 60 (RB-15).

**RS-08 Đính kèm kết quả phỏng vấn thử.**
- RS-08.1 Khi ứng tuyển, ứng viên có thể chọn đính kèm một buổi phỏng vấn thử **đã chấm điểm** của chính mình (ưu tiên buổi luyện cho đúng tin này).
- RS-08.2 Nhà tuyển dụng thấy điểm tổng, nhận xét và điểm từng tiêu chí của buổi đó trong chi tiết đơn, ghi rõ "do AI chấm, tham khảo" (RB-16).

**RS-05 Được nhà tuyển dụng tìm thấy.**
- RS-05.1 Ứng viên bật/tắt "Cho phép nhà tuyển dụng tìm thấy tôi" trong Cài đặt; mặc định tắt (RB-09).
- RS-05.2 Khi được mời ứng tuyển, ứng viên nhận thông báo và tin nhắn; chạm vào thông báo mở đúng tin tuyển dụng.

**RS-06 Trả lời lời mời phỏng vấn.**
- RS-06.1 Given đơn ở trạng thái "Mời phỏng vấn", When mở chi tiết đơn, Then thấy thời gian, hình thức (trực tuyến/trực tiếp), địa điểm hoặc đường dẫn, ghi chú.
- RS-06.2 Ứng viên chọn "Tham gia" hoặc "Không tham gia" trước giờ phỏng vấn; nhà tuyển dụng nhận thông báo (RB-12).

### Nhà tuyển dụng (web)
**RS-10 Đăng tin.** Tin có tiêu đề, mô tả, yêu cầu, kỹ năng, địa điểm, hình thức, nơi làm, lương, số năm kinh nghiệm, cấp bậc, ngành.

**RS-10b Hạn nộp hồ sơ.** Tin có thể có hạn nộp (không sớm hơn hôm nay). Danh sách tin của nhà tuyển dụng hiện hạn nộp; tin quá hạn tự đóng (RB-13).

**RS-11 Lọc ứng viên.**
- RS-11.1 Danh sách ứng viên của một tin mặc định sắp theo điểm AI giảm dần, có kỹ năng khớp/thiếu cho từng người.
- RS-11.2 Lọc theo trạng thái; xem CV và hồ sơ; nhắn tin cho ứng viên.

**RS-12 Xử lý đơn.** Đổi trạng thái theo luồng ở mục 2; đổi sai luồng bị từ chối.

**RS-13 Chủ động tìm ứng viên.**
- RS-13.1 Từ một tin đang mở, nhà tuyển dụng xem danh sách ứng viên **đã bật cho phép tìm thấy** và có CV sẵn sàng, xếp theo điểm khớp AI với tin đó, kèm kỹ năng khớp/thiếu và kinh nghiệm.
- RS-13.2 Không hiện email, số điện thoại của ứng viên chưa ứng tuyển (RB-10); ứng viên đã ứng tuyển tin này được đánh dấu và dẫn sang đơn.
- RS-13.3 Nhà tuyển dụng gửi **lời mời ứng tuyển** kèm lời nhắn; mỗi ứng viên chỉ được mời một lần cho mỗi tin (RB-11).

**RS-15 Báo ứng viên mới phù hợp.** Khi một ứng viên bắt đầu cho phép được tìm thấy (bật công tắc, hoặc CV vừa phân tích xong khi đã bật), mỗi nhà tuyển dụng có tin đang mở khớp từ 70 điểm nhận **một** thông báo cho tin khớp nhất; chạm vào mở danh sách tìm ứng viên của tin đó (RB-17).

**RS-14 Lên lịch phỏng vấn.**
- RS-14.1 Với đơn đang xem xét hoặc trong danh sách ngắn, nhà tuyển dụng nhập thời gian (phải ở tương lai), hình thức, địa điểm/đường dẫn, ghi chú; đơn chuyển sang "Mời phỏng vấn" và ứng viên nhận thông báo.
- RS-14.2 Đổi lịch khi đơn đang "Mời phỏng vấn": phản hồi của ứng viên trở về "chờ xác nhận" và ứng viên được báo lại.
- RS-14.3 Danh sách ứng viên và chi tiết đơn hiện lịch và phản hồi (chờ / tham gia / không tham gia).

## 2. Luồng trạng thái đơn ứng tuyển
```
Đã nộp ──▶ Đang xem xét ──▶ Vào danh sách ngắn ──▶ Đã tuyển
                 │                  │                 ▲
                 └──── đặt lịch ────┴──▶ Mời phỏng vấn ┘

Mọi trạng thái chưa kết thúc đều có thể chuyển sang Từ chối.
```
- Đã nộp có thể chuyển thẳng sang Vào danh sách ngắn; danh sách ngắn có thể tuyển ngay không cần phỏng vấn.
- Chỉ vào được "Mời phỏng vấn" bằng cách **đặt lịch** (cần thời gian, hình thức, địa điểm), không bằng nút đổi trạng thái thường.

## 3. Đối sánh CV – tin (cách tính điểm khớp)
Điểm 0–100 là tổng có trọng số của các thành phần **có dữ liệu** (thành phần thiếu dữ liệu bị bỏ, trọng số chia lại):

| Thành phần | Cách tính | Trọng số |
|---|---|---|
| Kỹ năng chuyên môn | Số kỹ năng chuyên môn của tin mà CV có / tổng kỹ năng chuyên môn của tin | 0,55 |
| Kỹ năng mềm | Như trên với kỹ năng mềm | 0,10 |
| Kinh nghiệm | min(1, số năm của ứng viên / số năm tin yêu cầu) | 0,15 |
| Độ gần từ vựng | Độ tương đồng ký tự giữa hai tập kỹ năng (bắt được cách viết khác nhau) | 0,20 |
| Ngữ nghĩa | Cosine giữa embedding của nội dung CV và của tin (tiêu đề + mô tả + yêu cầu), model đa ngôn ngữ `intfloat/multilingual-e5-small`; hiệu chỉnh dải 0,83–0,90 về 0–1 (đo trên dữ liệu demo: cặp cùng nghề trung vị 0,879, khác nghề 0,834) | 0,25 |

Thành phần ngữ nghĩa giúp bắt những trường hợp không trùng tên kỹ năng nhưng cùng nghề, ví dụ CV viết "lập trình ứng dụng di động" với tin "Android Developer". Nếu service AI chưa cài model (hoặc `EMBEDDINGS=off`) thì thành phần này bị bỏ và trọng số chia lại như các thành phần thiếu dữ liệu khác.

Kỹ năng chuyên môn là công cụ, công nghệ (Docker, Kotlin, SQL…); kỹ năng mềm là làm việc nhóm, giao tiếp, lãnh đạo… Hai nhóm được tách để một tin liệt kê nhiều kỹ năng mềm không kéo điểm của ứng viên giỏi chuyên môn xuống.

## 4. Quy tắc nghiệp vụ
| Mã | Quy tắc |
|---|---|
| RB-01 | Tìm kiếm không phân biệt hoa thường và dấu, kể cả `đ/Đ` = `d`. |
| RB-02 | Chỉ tin đang mở mới hiện trong tìm kiếm, gợi ý và nhận đơn. |
| RB-03 | Một ứng viên một đơn cho một tin; đơn phải dùng CV ở trạng thái sẵn sàng. |
| RB-04 | Gợi ý chấm toàn bộ tin đang mở (theo lô), không giới hạn ở N tin mới nhất. |
| RB-05 | Kỹ năng trả về cho người dùng giữ nguyên cách viết của tin tuyển dụng. |
| RB-06 | Khi trích kỹ năng, bỏ các kỹ năng chỉ xuất hiện ở dòng tiêu đề kinh nghiệm (chức danh — công ty, năm). |
| RB-07 | Điểm AI không dùng tên, tuổi, giới tính, ảnh, liên hệ. |
| RB-08 | Tài khoản bị khoá không đăng nhập được; phiên đang mở bị thu hồi. |
| RB-09 | Chỉ ứng viên **bật cho phép tìm thấy**, đang hoạt động và có CV sẵn sàng mới xuất hiện trong tìm ứng viên. Tắt đi thì biến mất ngay. |
| RB-10 | Ở tìm ứng viên, nhà tuyển dụng chỉ thấy tên, nơi ở, tóm tắt, kỹ năng, kinh nghiệm, học vấn; email/điện thoại chỉ hiện khi ứng viên đã nộp đơn vào tin của họ. |
| RB-11 | Một lời mời cho mỗi (tin, ứng viên); không mời ứng viên đã ứng tuyển tin đó; chỉ mời cho tin đang mở của chính công ty mình. |
| RB-12 | Lịch phỏng vấn phải ở tương lai; ứng viên chỉ trả lời được khi đơn đang "Mời phỏng vấn" và trước giờ phỏng vấn. |
| RB-13 | Tin có hạn nộp đã qua (theo ngày giờ Việt Nam) coi như **đã đóng** ở mọi nơi (tìm kiếm, gợi ý, ứng tuyển, tìm ứng viên), kể cả khi tác vụ tự đóng chưa chạy. Tác vụ hằng ngày đặt tin quá hạn về đã đóng và báo nhà tuyển dụng. |
| RB-14 | Thưởng theo mong muốn: vị trí khớp tiêu đề +4, nơi làm khớp +2, hình thức +1, nơi làm việc +1, lương tối đa của tin ≥ lương mong muốn +2 (tối đa 10). |
| RB-15 | Báo việc mới: chỉ ứng viên đang hoạt động, bật báo việc, có CV sẵn sàng; mỗi (ứng viên, tin) báo một lần; không báo cho tin đã đóng. |
| RB-16 | Chỉ đính kèm được buổi phỏng vấn thử của chính ứng viên, ở trạng thái đã chấm điểm. |
| RB-17 | Báo ứng viên mới cho nhà tuyển dụng: chỉ ứng viên đang hoạt động, cho phép tìm thấy, có CV sẵn sàng; ngưỡng 70 điểm; mỗi (ứng viên, tin) một lần; mỗi nhà tuyển dụng tối đa một thông báo cho mỗi lần ứng viên được xét (tin khớp nhất). Không báo về ứng viên đã ứng tuyển tin đó. |

## 5. Dữ liệu demo
`php artisan app:demo` tạo tài khoản demo; `php artisan app:import-legacy` nhập dữ liệu bài cũ. Bộ demo phải có: tin với mô tả riêng theo chức danh và thông tin không mâu thuẫn (cấp bậc, kinh nghiệm, học vấn, hình thức, lương VND), nhiều ứng viên có CV đã phân tích, đơn ở đủ các trạng thái.

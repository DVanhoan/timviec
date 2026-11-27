<div align="center">

<img src="docs/screenshots/logo.png" width="96" alt="CareerUp">

# CareerUp

**Nền tảng tuyển dụng có AI: phân tích CV, chấm điểm độ phù hợp và luyện phỏng vấn**

Android (Kotlin · Jetpack Compose) · Laravel 12 · FastAPI · MySQL

</div>

---

## Mục lục

1. [Giới thiệu](#1-giới-thiệu)
2. [Người dùng và chức năng](#2-người-dùng-và-chức-năng)
3. [Giao diện ứng dụng Android (ứng viên)](#3-giao-diện-ứng-dụng-android-ứng-viên)
4. [Giao diện web nhà tuyển dụng](#4-giao-diện-web-nhà-tuyển-dụng)
5. [Giao diện web quản trị](#5-giao-diện-web-quản-trị)
6. [Kiến trúc hệ thống](#6-kiến-trúc-hệ-thống)
7. [Phần AI](#7-phần-ai)
8. [Cơ sở dữ liệu và luồng nghiệp vụ](#8-cơ-sở-dữ-liệu-và-luồng-nghiệp-vụ)
9. [Cài đặt và chạy](#9-cài-đặt-và-chạy)
10. [Hợp đồng API](#10-hợp-đồng-api-ứng-viên)
11. [Kiểm thử](#11-kiểm-thử)
12. [Giới hạn hiện tại](#12-giới-hạn-hiện-tại)

> Tài liệu phân tích nghiệp vụ chi tiết (user story, quy tắc, rubric chấm điểm…) nằm ở [`docs/ba/`](docs/ba/README.md).

---

## 1. Giới thiệu

### Bài toán

- **Người tìm việc** (sinh viên, người mới đi làm) không biết việc nào hợp với mình, nộp hồ sơ đại trà, không biết hồ sơ còn thiếu kỹ năng gì và ít cơ hội luyện phỏng vấn.
- **Nhà tuyển dụng** nhận nhiều hồ sơ không phù hợp, mất thời gian lọc thủ công và khó tìm được ứng viên tốt khi họ chưa nộp đơn.

### Giải pháp

CareerUp dùng AI để **hiểu CV và tin tuyển dụng**, từ đó:

- gợi ý việc làm cho ứng viên kèm **điểm phù hợp, kỹ năng khớp và kỹ năng còn thiếu**;
- xếp hạng ứng viên cho nhà tuyển dụng theo điểm AI và cho phép **chủ động tìm ứng viên** chưa nộp đơn;
- cho ứng viên **luyện phỏng vấn thử với AI** theo đúng tin tuyển dụng và CV của mình, có chấm điểm và nhận xét.

Điểm AI chỉ là gợi ý để xếp hạng và giải thích, không phải quyết định tuyển dụng; AI không dùng tên, tuổi, giới tính, ảnh hay thông tin liên hệ để chấm điểm.

### Thành phần

| Thư mục | Công nghệ | Dành cho |
| --- | --- | --- |
| [`app/`](app) | Kotlin, Jetpack Compose, Koin, Retrofit | **Ứng viên** (Android) |
| [`backend/`](backend) | Laravel 12: REST API (Sanctum) + web portal Blade | Web cho **nhà tuyển dụng** và **quản trị viên**; API cho app |
| [`ai/`](ai) | FastAPI, CRF (SkillSpan), O\*NET, multilingual-e5 | Dịch vụ AI nội bộ, chỉ Laravel gọi bằng service key |

---

## 2. Người dùng và chức năng

| Vai trò | Kênh | Chức năng chính |
| --- | --- | --- |
| **Ứng viên** | App Android | Đăng ký/đăng nhập (email hoặc Google), hồ sơ cá nhân, tải CV (PDF/DOCX/TXT) để AI trích kỹ năng, tìm việc có bộ lọc (gõ không dấu vẫn tìm được), lưu việc, xem gợi ý và điểm khớp, ứng tuyển, theo dõi trạng thái đơn, xác nhận lịch phỏng vấn, nhắn tin với nhà tuyển dụng, cộng đồng, theo dõi công ty, **phỏng vấn thử với AI**, chế độ tối |
| **Nhà tuyển dụng** | Web | Hồ sơ và ảnh công ty, đăng/sửa/đóng/mở lại tin (có hạn nộp), danh sách ứng viên xếp theo điểm AI kèm kỹ năng khớp/thiếu, xem và tải CV, đổi trạng thái đơn, gửi lời mời phỏng vấn, **tìm ứng viên chủ động** và mời ứng tuyển, nhắn tin, đăng bài cộng đồng, thông báo |
| **Quản trị viên** | Web | Thống kê toàn hệ thống, tìm/lọc/khoá tài khoản (khoá thu hồi luôn token app và phiên web), đóng/mở tin, kiểm duyệt bài viết và bình luận |
| **Dịch vụ AI** | Service `ai/` | Trích kỹ năng từ CV, đối sánh CV – tin, gợi ý việc, điều phối và chấm phỏng vấn thử |

Mỗi kênh chỉ nhận đúng vai trò của mình: tài khoản nhà tuyển dụng/admin đăng nhập app sẽ bị từ chối (403), ứng viên dùng app chứ không dùng web.

---

## 3. Giao diện ứng dụng Android (ứng viên)

### Bắt đầu và trang chủ

| Chào mừng | Đăng nhập | Trang chủ | Trang chủ (chế độ tối) |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/app/welcome.jpg" width="200"> | <img src="docs/screenshots/app/login.jpg" width="200"> | <img src="docs/screenshots/app/home.jpg" width="200"> | <img src="docs/screenshots/app/home-dark.jpg" width="200"> |

Trang chủ có thẻ **Luyện phỏng vấn cùng AI**, ô tìm kiếm, lối tắt theo hình thức làm việc và danh sách việc mới. Thanh điều hướng dưới dạng "giọt nước" trượt theo tab đang chọn.

### Tìm việc, xem tin và ứng tuyển

| Tìm kiếm | Bộ lọc | Chi tiết tin | Việc đã lưu |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/app/search.jpg" width="200"> | <img src="docs/screenshots/app/filter.jpg" width="200"> | <img src="docs/screenshots/app/job-detail.jpg" width="200"> | <img src="docs/screenshots/app/saved.jpg" width="200"> |

Ở chi tiết tin, ứng viên bấm **Phân tích độ phù hợp với AI** để xem điểm và kỹ năng còn thiếu trước khi ứng tuyển. Đơn ứng tuyển hiển thị trạng thái và lịch phỏng vấn để ứng viên xác nhận:

| Đơn ứng tuyển và lịch phỏng vấn | Thông báo |
| :---: | :---: |
| <img src="docs/screenshots/app/application-invite.jpg" width="200"> | <img src="docs/screenshots/app/notifications.jpg" width="200"> |

### Phỏng vấn thử với AI

| Thiết lập buổi phỏng vấn | Phòng phỏng vấn | Lịch sử phỏng vấn |
| :---: | :---: | :---: |
| <img src="docs/screenshots/app/interview-setup.jpg" width="200"> | <img src="docs/screenshots/app/interview-room.jpg" width="200"> | <img src="docs/screenshots/app/interview-history.jpg" width="200"> |

Ứng viên chọn vị trí, cấp độ, ngôn ngữ, số câu và chế độ (luyện tập có gợi ý / thi thật). AI hỏi từng lượt theo ba nhóm (văn hoá, chuyên môn, hành vi), có thể hỏi nối tiếp khi câu trả lời còn sơ sài, rồi chấm điểm theo rubric. Kết quả có thể đính kèm vào đơn ứng tuyển.

### Kết nối và hồ sơ

| Cộng đồng | Tin nhắn | Hồ sơ |
| :---: | :---: | :---: |
| <img src="docs/screenshots/app/community.jpg" width="200"> | <img src="docs/screenshots/app/messages.jpg" width="200"> | <img src="docs/screenshots/app/profile.jpg" width="200"> |

---

## 4. Giao diện web nhà tuyển dụng

Đăng nhập tại `http://localhost:8000/login`.

<img src="docs/screenshots/web/login.jpg" alt="Đăng nhập web">

**Tổng quan**: số tin đang mở, đơn mới chưa xem, tổng số đơn, tin nhắn chưa đọc và các đơn gần đây kèm điểm AI.

<img src="docs/screenshots/web/emp-dashboard.jpg" alt="Tổng quan nhà tuyển dụng">

**Tin tuyển dụng**: danh sách tin, số ứng viên, trạng thái, hạn nộp; từ đây vào tìm ứng viên, sửa hoặc đóng tin.

<img src="docs/screenshots/web/emp-jobs.jpg" alt="Danh sách tin tuyển dụng">

**Đăng tin mới**: kỹ năng yêu cầu được AI dùng để chấm điểm phù hợp với CV ứng viên.

<img src="docs/screenshots/web/emp-job-form.jpg" alt="Form đăng tin">

**Ứng viên của một tin**: xếp theo điểm AI, hiển thị kỹ năng khớp (xanh) và còn thiếu (vàng), lọc theo trạng thái.

<img src="docs/screenshots/web/emp-applicants.jpg" alt="Danh sách ứng viên theo điểm AI">

**Chi tiết đơn**: đánh giá AI, thư giới thiệu, hồ sơ, tải CV, cập nhật trạng thái và gửi lời mời phỏng vấn (thời gian, hình thức, địa điểm/đường dẫn họp).

<img src="docs/screenshots/web/emp-application.jpg" alt="Chi tiết đơn ứng tuyển">

**Tìm ứng viên chủ động**: những ứng viên cho phép được tìm thấy, xếp theo điểm khớp với tin; nhà tuyển dụng xem và mời ứng tuyển.

<img src="docs/screenshots/web/emp-candidates.jpg" alt="Tìm ứng viên chủ động">

**Tin nhắn** với ứng viên (có gửi kèm CV), **cộng đồng** và **hồ sơ công ty**:

<img src="docs/screenshots/web/emp-chat.jpg" alt="Tin nhắn">

| Cộng đồng | Công ty |
| :---: | :---: |
| <img src="docs/screenshots/web/emp-posts.jpg"> | <img src="docs/screenshots/web/emp-company.jpg"> |

---

## 5. Giao diện web quản trị

**Tổng quan hệ thống**: số ứng viên, nhà tuyển dụng, tin đang mở, tài khoản bị khoá, đơn theo trạng thái và tài khoản mới.

<img src="docs/screenshots/web/admin-dashboard.jpg" alt="Tổng quan quản trị">

| Quản lý tài khoản | Quản lý tin tuyển dụng | Kiểm duyệt cộng đồng |
| :---: | :---: | :---: |
| <img src="docs/screenshots/web/admin-users.jpg"> | <img src="docs/screenshots/web/admin-jobs.jpg"> | <img src="docs/screenshots/web/admin-posts.jpg"> |

---

## 6. Kiến trúc hệ thống

```mermaid
flowchart LR
    A["📱 App Android<br/>(ứng viên)"] -- "REST /api<br/>Bearer token (Sanctum)" --> B
    W["🖥️ Trình duyệt<br/>(nhà tuyển dụng, admin)"] -- "Web Blade<br/>session + CSRF" --> B
    B["Laravel 12<br/>API + Web portal"] --> D[("MySQL")]
    B -- "đẩy job" --> Q["Queue worker<br/>(database queue)"]
    Q -- "service key" --> AI["FastAPI AI<br/>trích kỹ năng · đối sánh · phỏng vấn"]
    B -- "service key" --> AI
    AI -. "tuỳ chọn" .-> C["Claude API<br/>(người phỏng vấn LLM)"]
```

- **App Android** chỉ gọi `/api/*`. Kiến trúc MVVM: `ui/<màn hình>` (Compose + ViewModel), `data` (Retrofit, repository), DI bằng Koin. Toàn bộ màu, kích thước, chuỗi lấy từ resource (có giao diện sáng/tối).
- **Laravel** giữ toàn bộ nghiệp vụ dùng chung ở `backend/app/Services` (`ApplicationService`, `ConversationService`, `PostService`, `PasswordResetService`, `ResumeAccess`…), quyền sở hữu tin/đơn ở `backend/app/Policies`.
- **CV** được lưu riêng, xếp hàng trong queue; worker gọi dịch vụ AI để phân tích. Service key không bao giờ nằm trong app Android.

```
backend/app/Http/Controllers/
  Api/            # API cho app ứng viên
  Web/            # đăng nhập, thông báo, file ảnh
  Web/Employer/   # tổng quan, công ty, tin, ứng viên, tìm ứng viên, chat, cộng đồng
  Web/Admin/      # tổng quan, tài khoản, tin, kiểm duyệt
backend/resources/views/  # Blade; CSS viết tay ở public/css/app.css, không cần Node
ai/service/       # core.py (trích kỹ năng, chấm điểm), semantic.py (embedding), interview.py
app/app/src/main/java/vku/recruitment/ui/  # auth, home, search, job, applications, interview, community, messages, profile…
```

---

## 7. Phần AI

### 7.1. Trích kỹ năng từ CV

- Mô hình **CRF** huấn luyện trên bộ **SkillSpan** (Zhang et al., 2022) để nhận diện đoạn kỹ năng/kiến thức trong văn bản.
- Từ điển công nghệ **O\*NET 31.0** (31.821 dòng) và bảng biến thể tiếng Việt/tiếng Anh của dự án để chuẩn hoá tên kỹ năng.
- Trích thêm số năm kinh nghiệm. Ứng viên luôn được xem và sửa kết quả trước khi dùng.
- Đánh giá exact span F1 trên tập test: skill 0,2412, knowledge 0,4695 (chi tiết và nguồn dữ liệu: [`ai/DATA.md`](ai/DATA.md)).

### 7.2. Đối sánh CV – tin tuyển dụng

Điểm 0–100 là tổng có trọng số của các thành phần **có dữ liệu**; thành phần thiếu dữ liệu bị bỏ và trọng số được chuẩn hoá lại.

| Thành phần | Cách tính | Trọng số |
| --- | --- | --- |
| Kỹ năng chuyên môn | Số kỹ năng chuyên môn của tin mà CV có / tổng số của tin | 0,55 |
| Kỹ năng mềm | Như trên với kỹ năng mềm | 0,10 |
| Kinh nghiệm | min(1, số năm của ứng viên / số năm tin yêu cầu) | 0,15 |
| Độ gần từ vựng | Tương đồng ký tự giữa hai tập kỹ năng (bắt cách viết khác nhau) | 0,20 |
| Ngữ nghĩa | Cosine giữa embedding CV và tin, model đa ngôn ngữ `intfloat/multilingual-e5-small` | 0,25 |

Tách kỹ năng mềm khỏi kỹ năng chuyên môn để một tin liệt kê nhiều kỹ năng mềm không kéo điểm của ứng viên giỏi chuyên môn xuống. Thành phần ngữ nghĩa bắt được các trường hợp cùng nghề nhưng khác cách viết, ví dụ "lập trình ứng dụng di động" và "Android Developer". Điểm được chụp lại tại thời điểm nộp đơn. Chi tiết: [`docs/ba/08-recruitment.md`](docs/ba/08-recruitment.md).

### 7.3. Phỏng vấn thử

Hai bộ máy dùng chung một hợp đồng:

- **LLM**: Claude qua Messages API khi có `ANTHROPIC_API_KEY`.
- **Quy tắc**: ngân hàng câu hỏi + khoảng trống kỹ năng giữa CV và tin + heuristic đánh giá câu trả lời; dùng khi không có key hoặc LLM lỗi, nên buổi phỏng vấn không bao giờ bị kẹt.

Laravel quản lý phiên, giới hạn lượt và lưu trữ; dịch vụ AI quyết định câu hỏi tiếp theo và chấm điểm theo rubric ([`docs/ba/05-scoring-rubric.md`](docs/ba/05-scoring-rubric.md)).

---

## 8. Cơ sở dữ liệu và luồng nghiệp vụ

| Nhóm | Bảng |
| --- | --- |
| Tài khoản | `users`, `personal_access_tokens`, `password_reset_tokens`, `profile_entries` |
| Tuyển dụng | `companies`, `company_photos`, `job_posts`, `resumes`, `applications`, `saved_jobs`, `job_invitations`, `job_alerts`, `talent_alerts` |
| Kết nối | `conversations`, `messages`, `user_notifications`, `company_follows` |
| Cộng đồng | `posts`, `post_likes`, `post_comments` |
| Phỏng vấn thử | `interview_sessions`, `interview_turns` |
| Hệ thống | `jobs`, `failed_jobs` (queue) |

**Trạng thái CV:** `pending → processing → ready / failed`

**Trạng thái đơn ứng tuyển:**

```mermaid
stateDiagram-v2
    [*] --> submitted: Ứng viên nộp đơn
    submitted --> reviewing: Đang xem xét
    submitted --> shortlisted
    submitted --> rejected
    reviewing --> shortlisted: Vào danh sách ngắn
    reviewing --> interview
    reviewing --> rejected
    shortlisted --> interview: Mời phỏng vấn
    shortlisted --> hired
    shortlisted --> rejected
    interview --> hired: Đã tuyển
    interview --> rejected: Từ chối
    hired --> [*]
    rejected --> [*]
```

Khi mời phỏng vấn, nhà tuyển dụng gửi kèm lịch (thời gian, hình thức, địa điểm) để ứng viên xác nhận trên app. Mỗi lần đơn đổi trạng thái, ứng viên nhận thông báo trên app. Tin quá hạn nộp tự đóng.

---

## 9. Cài đặt và chạy

Yêu cầu PHP 8.3, Composer, MySQL 8+, Python 3.11+; Android Studio với JDK 17 và SDK 35 để chạy app.

Tạo database MySQL tên `recruitment` (ví dụ `CREATE DATABASE recruitment CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`) và cấu hình kết nối trong `backend/.env`, sau đó:

```powershell
python scripts/setup-dev.py
cd ai
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
cd ..\backend
composer install
php artisan migrate
cd ..
python scripts/run-dev.py
```

`python scripts/run-dev.py` khởi động AI, Laravel (API + web) và queue worker cùng lúc; nhấn Ctrl+C để dừng cả ba. Web: `http://localhost:8000/login`; health: `/up`. Email mặc định ghi vào `backend/storage/logs/mail.log` (gồm mã đặt lại mật khẩu).

**Dữ liệu demo:** mở terminal khác, chạy `cd backend` rồi `php artisan app:demo` (chỉ chạy ở `local` hoặc `testing`). Tài khoản demo, mật khẩu `Demo12345!`:

- App Android: `candidate@jobspot.test`
- Web nhà tuyển dụng: `employer@jobspot.test`, `design@jobspot.test`, `backend@jobspot.test`
- Web admin: `admin@jobspot.test`

Tải `scripts/sample-cv.txt` lên trong app để phân tích thật; demo không tạo kết quả phân tích CV giả. Nhà tuyển dụng mới tự đăng ký tại `/register`. Tạo admin thật bằng `cd backend && php artisan app:create-admin admin@example.com Admin` và nhập mật khẩu khi được hỏi. Khi chạy sau HTTPS, đặt `SESSION_SECURE_COOKIE=true`. Muốn dùng người phỏng vấn LLM, thêm `ANTHROPIC_API_KEY` vào `backend/.env`.

**App Android:** mở `app/` trong Android Studio và chạy trên emulator. API mặc định `http://10.0.2.2:8000/api/` (đổi bằng Gradle property `apiBaseUrl`, ví dụ máy thật dùng `adb reverse tcp:8000 tcp:8000` và `-PapiBaseUrl=http://127.0.0.1:8000/api/`); Google Sign-In cần `googleWebClientId`.

---

## 10. Hợp đồng API (ứng viên)

Nguồn: `backend/routes/api.php`; web portal: `backend/routes/web.php`. Base `/api`. Public: `POST /register` (luôn tạo ứng viên), `/login`, `/forgot-password`, `/reset-password`, `/auth/google`. Các endpoint còn lại cần Bearer token của ứng viên.

| Nhóm | Endpoint chính |
| --- | --- |
| Hồ sơ | `GET/PUT /profile`, `POST/PUT/DELETE /profile/entries`, `POST /profile/avatar` |
| CV | `POST /resumes` trả 202; `GET /resumes/{id}`; `POST /resumes/{id}/select`; `PUT /resumes/{id}/analysis` |
| AI | `GET /recommendations`, `GET /jobs/{id}/match` |
| Việc làm | `GET /jobs`, `GET /jobs/{id}`, `POST /jobs/{id}/apply`, `POST/DELETE /jobs/{id}/save` |
| Đơn | `GET /applications`, `GET /applications/{id}` |
| Chat | `GET/POST /conversations`, `GET/POST /conversations/{id}/messages` |

Mã lỗi: ứng tuyển trùng 409; AI mất kết nối 503; lỗi form 422; sai quyền hoặc không phải ứng viên 403; phiên không hợp lệ 401.

---

## 11. Kiểm thử

```sh
cd backend
composer install
vendor/bin/phpunit
cd ../ai
python3 -m venv .venv
.venv/bin/pip install -r requirements.txt
.venv/bin/python -m pytest tests -q
cd ..
AI_PYTHON="$PWD/ai/.venv/bin/python" python3 scripts/verify-local.py
```

| Loại | Nội dung |
| --- | --- |
| PHPUnit (64 test) | API ứng viên (`tests/Feature/*.php`: luồng tuyển dụng, tìm việc, phỏng vấn, tìm ứng viên, hạn nộp, khôi phục tài khoản…) và web portal (`tests/Feature/Web`: nhà tuyển dụng, admin, đăng nhập) |
| pytest | Dịch vụ AI: trích kỹ năng, đối sánh ngữ nghĩa, phỏng vấn |
| Snapshot (Paparazzi) | Giao diện các màn hình app ở chế độ sáng và tối (`app/app/src/test/snapshots`) |
| `scripts/verify-local.py` | Kiểm thử đầu cuối với database tạm, HTTP server, worker và AI thật: đăng ký → đăng tin → CV → gợi ý → ứng tuyển → xem ứng viên/tải CV → chat → duyệt đơn → thông báo → like |

`verify-local.py` cần PHP + SQLite, backend vendor và dependency AI; không chạy migration trên database của bạn. Đặt `PHP_BIN` nếu cần chọn PHP. `scripts/smoke.py` nhận `BACKEND_URL` cho môi trường đang chạy và **tạo dữ liệu demo** ở đó.

---

## 12. Giới hạn hiện tại

- Gợi ý việc làm hiện xét tối đa 50 tin gần nhất.
- CV tối đa 5 MB; PDF phải có lớp chữ, chưa hỗ trợ OCR.
- Chat dùng polling (5 giây), chưa có WebSocket, push notification hay gọi thoại/video.
- Đăng nhập Google cần client ID; gửi email thật cần cấu hình SMTP.
- Mô hình trích kỹ năng huấn luyện trên dữ liệu tiếng Anh; CV tiếng Việt khác miền dữ liệu nên cần rà soát kết quả.
- Không làm: thanh toán/gói tin trả phí, phỏng vấn video thời gian thực, ứng dụng iOS, nhiều người dùng cho một công ty.

---

## 📌 Git Convention

### 1️⃣ Tổng quan
Quy ước này được áp dụng để quản lý source code trong quá trình phát triển ứng dụng.  
Mục tiêu: **giữ lịch sử commit rõ ràng, dễ theo dõi, tránh conflict phức tạp** và **dễ dàng quản lý phiên bản phát hành**.

---

### 2️⃣ Cấu trúc nhánh

#### **`main`**
- Là nhánh chứa phiên bản đang được phát hành trên store.
- Ví dụ:  
  - Nếu app đang ở phiên bản `2.0`, nhánh main cũng mang code `2.0`.
- Chỉ merge code đã kiểm thử xong và sẵn sàng release.

#### **`develop`**
- Là nhánh gom code khi:
  - Bắt đầu phát triển ứng dụng (phiên bản đầu tiên).
  - Chuẩn bị phát hành một bản update hoặc fix bug.
- Ví dụ:
  - Nếu có update tính năng → tạo `update/3.0` từ `develop`.
  - Nếu chỉ fix bug → tạo `fixbug/2.0.1` từ `develop`.

#### **`feature/*`**
- Dùng để phát triển một chức năng hoặc màn hình cụ thể.
- Tạo nhánh từ `develop`.
- Quy tắc đặt tên: `feature/<tên-chức-năng>`
- Ví dụ:
  - `feature/login-screen`
  - `feature/add-payment-method`

#### **`update/*`**
- Dùng cho các bản nâng cấp version.
- Tạo nhánh từ `develop`.
- Quy tắc đặt tên: `update/<version>`
- Ví dụ:
  - `update/3.0`
  - `update/3.1`
- Các nhánh `update/*` liên quan sau khi hoàn thành sẽ **rebase** vào nhánh `update/<version>`.

#### **`fixbug/*`**
- Dùng cho các bản sửa lỗi.
- Tạo nhánh từ `develop`.
- Quy tắc đặt tên: `fixbug/<version>`
- Ví dụ:
  - `fixbug/2.0.1`
  - `fixbug/3.0.2`
- Các nhánh fix bug `fixbug/*` nhỏ sau khi hoàn thành sẽ **rebase** vào nhánh `fixbug/<version>`.

---

### 3️⃣ Quy tắc versioning

Dùng [Semantic Versioning](https://semver.org/):  

`MAJOR.MINOR.PATCH`

- **MAJOR** → tăng khi **MINOR** đến giới hạn (thường là `.9`).  
  - Ví dụ: từ `2.9` → `3.0`.
- **MINOR** → tăng khi có thêm tính năng mới, màn hình mới.  
  - Ví dụ: `2.0` → `2.1`.
- **PATCH** → tăng khi fix bug, hotfix.  
  - Ví dụ: `2.0` → `2.0.1`.

---

### 4️⃣ Quy tắc commit message

#### 1. Cấu trúc commit message
```
[author]<type>: <description>
[body(optional)]
[footer(optional)]
``` 

- trong đó:
    - `[author]`: tác giả, người commit
    - `<type>`: từ khóa phân loại commit
    - `<description>`: mô tả ngắn gọn, rõ ràng về thay đổi trong commit đấy
    - `<body>`: mô tả chi tiết thay đổi trong commit
    - `<footer>`: thông tin mở rộng

#### 2. Các loại `type` phổ biến

| Type        | Ý Nghĩa                                                | Ví Dụ                                              |
|-------------|--------------------------------------------------------|----------------------------------------------------|
| **feat**    | Làm tính năng                                     | `[TuanAnh]feat: add shopping cart checkout`        |
| **update**  | Thêm tính năng, ui mới                            | `[TuanAnh]update: new ui search`                   |
| **fix**     | Sửa lỗi                                           | `[TuanAnh]fix: handle null response error`         |
| **docs**    | Chỉ thay đổi tài liệu (README, comment code, v.v.)   | `[TuanAnh]docs: update git convetion`              |
| **res**     | những thay đổi không làm thay đổi ý nghĩa của code như thêm ảnh,lottie,..     | `[TuanAnh]res: add loading lottie`                 |
| **refactor** | Tái cấu trúc code (không thêm tính năng, không sửa lỗi) | `[TuanAnh]refactor: simplify login logic`          |
| **test**    | Thêm hoặc sửa test case                              | `[TuanAnh]test: add tests for user model`          |
| **chore**   | Các thay đổi linh tinh  | `[TuanAnh]chore: localize vn`                      |
| **perf**    | Cải thiện hiệu suất      | `[TuanAnh]perf: optimize search query performance` |
| **lib**     | Cập nhật version cho thư viện | `[TuanAnh]lib: update retrofit`                    |

---

### 5️⃣ Quy tắc rebase / merge

| Tình huống | Hành động |
|-----------|-----------|
| `feature/*` → `develop` (khi chưa có update/fixbug) | **Rebase** |
| `fixbug/*` → `develop` | **Rebase** |
| Khi `update/*` và `fixbug/*` đều hoàn thành | **Rebase nhánh fixbug vào nhánh update** để gộp bản sửa lỗi vào bản update |
| `update/*` → `develop` | **Merge** (squash hoặc merge commit tùy team) |
| `develop` → `main` (khi release) | **Merge** để giữ một commit thể hiện release version |

---

### 6️⃣ Quy trình ví dụ

#### 1. App hiện đang ở `main (2.9)`.
#### 2. Cần phát hành bản update `3.0`:  
   ```bash
   git checkout develop
   git checkout -b update/3.0
   ```
#### 3. Tạo nhánh update cho từng chức năng mới:
   ```bash
   git checkout -b update/new-dashboard
   ```
#### 4. Khi hoàn thành update → rebase vào `update/3.0`:
   ```bash
   git checkout feature/new-dashboard
   git rebase update/3.0
   git checkout update/3.0
   git merge feature/new-dashboard
   ```
#### 5. Khi tất cả update hoàn tất → merge `update/3.0` vào `develop`.
#### 6. Khi test xong → merge `develop` vào `main`.

---

> 💡 **Lưu ý:** 
>- Luôn `pull --rebase` trước khi bắt đầu làm việc để tránh commit merge không cần thiết.
>- Chỉ merge trực tiếp vào `main` khi release chính thức.
>- Sử dụng squash commit khi merge các feature nhỏ để lịch sử gọn gàng.

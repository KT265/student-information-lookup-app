# Ứng dụng Tra cứu & Quản lý Sinh viên (UDDD)

## 1. Tổng quan dự án
Monorepo cho ứng dụng Android **Tra cứu Sinh viên** (Java + XML Views, Material 3 tối giản) kèm backend **Node.js/Express** và cơ sở dữ liệu **MySQL**.

- **Tham chiếu UI Stitch:** `University Student Lookup App` — Project ID: `12992579789689858392`
- **Phong cách thiết kế:** Minimalist Material 3 phẳng (không gradient, không biểu đồ):
  - Surface White `#FFFFFF` · Background `#F6F7F9` · Primary Navy `#1E40AF`
  - Text Primary `#1F2937` · Text Secondary `#6B7280` · Border `#E5E7EB`
  - Trạng thái học phí / tra soát: `Chưa đóng` (vàng nhạt), `Đã đóng` (xanh lá nhạt), `Quá hạn` (đỏ nhạt).
- **Cấu trúc thư mục:**
  - `app/` — Ứng dụng Android (Java 11, ViewBinding, Retrofit2, Gson, OkHttp, RecyclerView, SwipeRefreshLayout)
  - `backend/` — API server Node.js + Express + `mysql2`
  - `database/student_lookup_db.sql` — Script khởi tạo 8 bảng MySQL & dữ liệu mẫu tiếng Việt

---

## 2. Hướng dẫn cài đặt & chạy local

### Bước 1: Khởi tạo Database (MySQL)
1. Mở MySQL Workbench / phpMyAdmin / CLI.
2. Import file `database/student_lookup_db.sql`.
3. Kiểm tra DB `student_lookup_db` đã có đủ 8 bảng: `admins`, `classes`, `subjects`, `students`, `grades`, `tuition_fees`, `exam_schedules`, `feedback_requests`.
4. Tài khoản Admin mẫu: `admin` / `admin123` (lưu dưới dạng `SHA2('admin123', 256)`).

### Bước 2: Chạy Backend API
```bash
cd backend
cp .env.example .env
# Mở backend/.env và điền mật khẩu MySQL local của bạn (KHÔNG commit file .env)
npm install
npm start
```
Kiểm tra kết nối MySQL bằng trình duyệt hoặc curl:
```
GET http://localhost:3000/api/health
```

### Bước 3: Chạy ứng dụng Android
1. Mở thư mục gốc `UDDD/` bằng **Android Studio**.
2. Đợi Gradle Sync hoàn tất.
3. Chạy app trên Android Emulator (địa chỉ backend mặc định trong `ApiClient.java` là `http://10.0.2.2:3000/api/`).
   - Nếu chạy trên thiết bị thật cùng mạng Wi-Fi, đổi `BASE_URL` sang IP LAN máy chạy backend (chỉ sửa cục bộ khi test, không commit đè IP cá nhân).

---

## 3. Phân chia file & màn hình (Chống xung đột Git)

| Thành viên | Nhánh Git | Android UI & Layout | Retrofit API | Backend Routes |
| --- | --- | --- | --- | --- |
| **Thành viên 1** | `feat/client` | `app/src/main/java/.../ui/client/*`<br>`app/src/main/res/layout/*client*` | `network/ClientApi.java` | `backend/routes/client.routes.js` |
| **Thành viên 2** | `feat/admin-academic` | `app/src/main/java/.../ui/admin_academic/*`<br>`app/src/main/res/layout/activity_admin_login.xml`<br>`activity_admin_main.xml`<br>`fragment_admin_students.xml`<br>`activity_admin_student_form.xml`<br>`fragment_admin_grades.xml` | `network/AdminAcademicApi.java` | `backend/routes/admin_academic.routes.js` |
| **Thành viên 3** | `feat/admin-finance` | `app/src/main/java/.../ui/admin_finance/*`<br>`app/src/main/res/layout/fragment_admin_tuition.xml`<br>`activity_admin_create_tuition.xml`<br>`fragment_admin_feedback.xml`<br>`fragment_admin_exams.xml` | `network/AdminFinanceApi.java` | `backend/routes/admin_finance.routes.js` |

### Lưu ý file dùng chung
Các file sau là nền tảng dùng chung — **không tự ý sửa nếu chưa báo cả nhóm**:
- `app/src/main/java/.../model/*`
- `app/src/main/java/.../network/ApiClient.java`
- `app/src/main/res/values/colors.xml`, `themes.xml`, `strings.xml`
- `app/src/main/res/menu/*`, `AndroidManifest.xml`, `gradle/libs.versions.toml`, `app/build.gradle.kts`
- `backend/server.js`, `backend/config/db.js`, `backend/utils/response.js`
- `database/student_lookup_db.sql`

---

## 4. Quy tắc làm việc Git
1. **KHÔNG** push trực tiếp lên nhánh `main`.
2. Mỗi thành viên tạo và chỉ code trên nhánh cá nhân (`feat/client`, `feat/admin-academic`, `feat/admin-finance`).
3. Chỉ chỉnh sửa các file/thư mục thuộc phạm vi sở hữu trong bảng trên.
4. Trước khi mở Pull Request vào `main`, hãy pull `origin/main` về nhánh của mình và build/test lại (`./gradlew assembleDebug` và `npm start`).
5. Không bao giờ commit `backend/.env`, `local.properties`, `backend/node_modules/`, hoặc thư mục build.
# student-information-lookup-app

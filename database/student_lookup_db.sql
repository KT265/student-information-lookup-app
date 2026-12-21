-- ============================================================================
-- Student Lookup & Management System Database Script
-- Database: student_lookup_db (MySQL 8.0+, utf8mb4_unicode_ci)
-- Reference UI: Stitch Project "University Student Lookup App" (12992579789689858392)
-- ============================================================================

DROP DATABASE IF EXISTS student_lookup_db;
CREATE DATABASE student_lookup_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_lookup_db;

-- ----------------------------------------------------------------------------
-- 1. admins
-- ----------------------------------------------------------------------------
CREATE TABLE admins (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. classes
-- ----------------------------------------------------------------------------
CREATE TABLE classes (
    class_code VARCHAR(20) PRIMARY KEY,
    major VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. subjects
-- ----------------------------------------------------------------------------
CREATE TABLE subjects (
    subject_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_name VARCHAR(100) NOT NULL UNIQUE,
    credits INT NOT NULL CHECK (credits > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. students
-- ----------------------------------------------------------------------------
CREATE TABLE students (
    student_code VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    dob DATE NOT NULL,
    gender ENUM('Nam','Nữ','Khác') NOT NULL,
    class_code VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    CONSTRAINT fk_students_class
        FOREIGN KEY (class_code) REFERENCES classes(class_code)
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. grades
-- ----------------------------------------------------------------------------
CREATE TABLE grades (
    grade_id INT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL,
    subject_id INT NOT NULL,
    score DECIMAL(4,2) NOT NULL CHECK (score >= 0 AND score <= 10),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_subject (student_code, subject_id),
    CONSTRAINT fk_grades_student
        FOREIGN KEY (student_code) REFERENCES students(student_code)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_grades_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. tuition_fees
-- ----------------------------------------------------------------------------
CREATE TABLE tuition_fees (
    fee_id INT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL,
    title VARCHAR(150) NOT NULL,
    amount DECIMAL(12,0) NOT NULL CHECK (amount >= 0),
    due_date DATE NOT NULL,
    status ENUM('CHUA_DONG','DA_DONG','QUA_HAN') NOT NULL DEFAULT 'CHUA_DONG',
    paid_at DATETIME NULL,
    reconcile_note VARCHAR(255) NULL,
    reconciled_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tuition_student
        FOREIGN KEY (student_code) REFERENCES students(student_code)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tuition_admin
        FOREIGN KEY (reconciled_by) REFERENCES admins(admin_id)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. exam_schedules
-- ----------------------------------------------------------------------------
CREATE TABLE exam_schedules (
    exam_id INT AUTO_INCREMENT PRIMARY KEY,
    subject_id INT NOT NULL,
    class_code VARCHAR(20) NOT NULL,
    exam_date DATE NOT NULL,
    exam_time TIME NOT NULL,
    room VARCHAR(50) NOT NULL,
    CONSTRAINT fk_exams_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)
        ON UPDATE CASCADE,
    CONSTRAINT fk_exams_class
        FOREIGN KEY (class_code) REFERENCES classes(class_code)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. feedback_requests
-- ----------------------------------------------------------------------------
CREATE TABLE feedback_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL,
    request_type ENUM('HOC_PHI','DIEM_THI') NOT NULL,
    content TEXT NOT NULL,
    status ENUM('CHO_XU_LY','DA_XU_LY') NOT NULL DEFAULT 'CHO_XU_LY',
    admin_reply TEXT NULL,
    handled_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_student
        FOREIGN KEY (student_code) REFERENCES students(student_code)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_feedback_admin
        FOREIGN KEY (handled_by) REFERENCES admins(admin_id)
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- MOCK DATA
-- ============================================================================

-- Sample admin: admin / admin123 (SHA2-256)
INSERT INTO admins (username, password_hash, full_name) VALUES
    ('admin', SHA2('admin123', 256), 'Quản trị viên Hệ thống');

-- Sample classes
INSERT INTO classes (class_code, major) VALUES
    ('CNTT01', 'Công nghệ thông tin'),
    ('CNTT02', 'Kỹ thuật phần mềm'),
    ('KT02', 'Kế toán doanh nghiệp');

-- 6 sample subjects
INSERT INTO subjects (subject_name, credits) VALUES
    ('Lập trình di động', 3),
    ('Cơ sở dữ liệu', 3),
    ('Cấu trúc dữ liệu và giải thuật', 4),
    ('Mạng máy tính', 3),
    ('Kỹ thuật phần mềm', 3),
    ('Nguyên lý kế toán', 3);

-- 5 sample students (SV001..SV005)
INSERT INTO students (student_code, full_name, dob, gender, class_code, email, phone) VALUES
    ('SV001', 'Nguyễn Văn An', '2004-03-15', 'Nam', 'CNTT01', 'an.nguyen@sv.edu.vn', '0901234501'),
    ('SV002', 'Trần Thị Bình', '2004-07-22', 'Nữ', 'CNTT01', 'binh.tran@sv.edu.vn', '0901234502'),
    ('SV003', 'Lê Hoàng Minh', '2003-11-08', 'Nam', 'CNTT02', 'minh.le@sv.edu.vn', '0901234503'),
    ('SV004', 'Phạm Ngọc Lan', '2004-01-30', 'Nữ', 'CNTT02', 'lan.pham@sv.edu.vn', '0901234504'),
    ('SV005', 'Đỗ Quang Huy', '2003-09-12', 'Khác', 'KT02', 'huy.do@sv.edu.vn', '0901234505');

-- Sample grades
INSERT INTO grades (student_code, subject_id, score) VALUES
    ('SV001', 1, 8.50),
    ('SV001', 2, 7.75),
    ('SV001', 3, 9.00),
    ('SV002', 1, 8.00),
    ('SV002', 2, 8.25),
    ('SV002', 4, 7.50),
    ('SV003', 1, 6.75),
    ('SV003', 3, 7.25),
    ('SV003', 5, 8.50),
    ('SV004', 2, 9.25),
    ('SV004', 4, 8.75),
    ('SV004', 5, 9.00),
    ('SV005', 2, 7.00),
    ('SV005', 6, 8.50);

-- Sample tuition fees (CHUA_DONG, DA_DONG, QUA_HAN)
INSERT INTO tuition_fees (student_code, title, amount, due_date, status, paid_at, reconcile_note, reconciled_by) VALUES
    ('SV001', 'Học phí Học kỳ 1 (2026-2027)', 7500000, '2026-10-30', 'DA_DONG', '2026-10-20 09:15:00', 'Đã đối soát chuyển khoản Vietcombank', 1),
    ('SV001', 'Học phí Học kỳ 2 (2026-2027)', 7800000, '2027-02-28', 'CHUA_DONG', NULL, NULL, NULL),
    ('SV002', 'Học phí Học kỳ 1 (2026-2027)', 7500000, '2026-10-30', 'DA_DONG', '2026-10-25 14:30:00', 'Đã thu tiền mặt tại phòng tài chính', 1),
    ('SV003', 'Học phí Học kỳ 1 (2026-2027)', 8200000, '2026-10-30', 'QUA_HAN', NULL, NULL, NULL),
    ('SV004', 'Học phí Học kỳ 1 (2026-2027)', 8200000, '2026-10-30', 'CHUA_DONG', NULL, NULL, NULL),
    ('SV005', 'Học phí Học kỳ 1 (2026-2027)', 6500000, '2026-10-30', 'DA_DONG', '2026-10-18 10:05:00', 'Đã đối soát biên lai BIDV', 1),
    ('SV005', 'Bảo hiểm y tế sinh viên 2027', 680000, '2026-12-15', 'QUA_HAN', NULL, NULL, NULL);

-- Sample exam schedules
INSERT INTO exam_schedules (subject_id, class_code, exam_date, exam_time, room) VALUES
    (1, 'CNTT01', '2027-01-10', '07:30:00', 'A201'),
    (2, 'CNTT01', '2027-01-12', '09:30:00', 'A204'),
    (3, 'CNTT01', '2027-01-15', '13:30:00', 'B102'),
    (1, 'CNTT02', '2027-01-11', '07:30:00', 'A301'),
    (5, 'CNTT02', '2027-01-14', '15:00:00', 'B205'),
    (6, 'KT02', '2027-01-13', '09:30:00', 'C101'),
    (2, 'KT02', '2027-01-16', '07:30:00', 'C104');

-- Sample feedback requests
INSERT INTO feedback_requests (student_code, request_type, content, status, admin_reply, handled_by) VALUES
    ('SV003', 'HOC_PHI', 'Em đã chuyển khoản học phí HK1 ngày 29/10 nhưng trạng thái vẫn báo Quá hạn. Nhờ thầy cô kiểm tra giúp em.', 'CHO_XU_LY', NULL, NULL),
    ('SV001', 'DIEM_THI', 'Em xin phúc khảo điểm môn Cơ sở dữ liệu do bài làm phần SQL em tự đối chiếu đạt trên 8 điểm.', 'DA_XU_LY', 'Phòng Đào tạo đã tiếp nhận và cập nhật lại bảng điểm chính thức sau khi chấm lại.', 1),
    ('SV004', 'HOC_PHI', 'Em muốn xác nhận lại mức học phí HK1 của lớp CNTT02 có bao gồm lệ phí thực hành hay chưa.', 'CHO_XU_LY', NULL, NULL),
    ('SV002', 'DIEM_THI', 'Điểm môn Mạng máy tính trên hệ thống chưa hiển thị điểm chuyên cần.', 'DA_XU_LY', 'Giảng viên đã bổ sung điểm chuyên cần và đồng bộ lại lúc 16:00 ngày 18/12.', 1);

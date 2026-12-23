const express = require("express");
const router = express.Router();
const pool = require("../config/db");
const { ok, fail } = require("../utils/response");

/**
 * ============================================================================
 * Member 1 (feat/client) — Mounted at /api/client
 * Planned endpoints:
 *   GET  /api/client/students?q=keyword           — Danh sách / tìm kiếm sinh viên
 *   GET  /api/client/students/:studentCode        — Chi tiết sinh viên
 *   GET  /api/client/grades?student_code=SV001    — Tra cứu điểm theo MSSV
 *   GET  /api/client/tuition?student_code=&status=— Tra cứu học phí & lọc trạng thái
 *   GET  /api/client/exams?class_code=CNTT01      — Tra cứu lịch thi theo lớp
 *   GET  /api/client/feedback?student_code=SV001  — Lịch sử phản hồi của sinh viên
 *   POST /api/client/feedback                     — Gửi yêu cầu phản hồi / tra soát
 * ============================================================================
 */
// Kiểm tra trạng thái API
router.get("/_status", (req, res) => {
  return ok(
    res,
    { owner: "Member 1 (feat/client)" },
    "Client routes skeleton ready",
  );
});

// Hiển thị danh sách và tìm kiếm sinh viên
router.get("/students", async (req, res, next) => {
  try {
    const keyword = req.query.q || "";

    const sql = `
            SELECT s.student_code,
                   s.full_name,
                   s.class_code,
                   c.major
            FROM students s
            JOIN classes c
                ON s.class_code = c.class_code
            WHERE s.student_code LIKE ?
               OR s.full_name LIKE ?
            ORDER BY s.student_code
        `;

    const [rows] = await pool.execute(sql, [
      "%" + keyword + "%",
      "%" + keyword + "%",
    ]);

    return ok(res, rows);
  } catch (err) {
    next(err);
  }
});

// Xem thông tin chi tiết sinh viên
router.get("/students/:studentCode", async (req, res, next) => {
  try {
    const studentCode = req.params.studentCode;

    const sql = `
            SELECT s.student_code,
                   s.full_name,
                   DATE_FORMAT(s.dob, '%Y-%m-%d') AS dob,
                   s.gender,
                   s.class_code,
                   c.major,
                   s.email,
                   s.phone
            FROM students s
            JOIN classes c
                ON s.class_code = c.class_code
            WHERE s.student_code = ?
        `;

    const [rows] = await pool.execute(sql, [studentCode]);

    if (rows.length === 0) {
      return fail(res, "Không tìm thấy sinh viên", 404);
    }

    return ok(res, rows[0]);
  } catch (err) {
    next(err);
  }
});

// Tra cứu điểm thi theo mã sinh viên
router.get("/grades", async (req, res) => {
  try {
    const studentCode = req.query.student_code || "";

    // Kiểm tra mã sinh viên
    if (studentCode.trim() === "") {
      return fail(res, "Vui lòng nhập mã sinh viên", 400);
    }

    // Kiểm tra sinh viên có tồn tại không
    const [students] = await pool.execute(
      "SELECT student_code FROM students WHERE student_code = ?",
      [studentCode],
    );

    if (students.length === 0) {
      return fail(res, "Không tìm thấy sinh viên", 404);
    }

    // Lấy bảng điểm
    const sql = `
            SELECT g.grade_id,
                   g.student_code,
                   s.full_name AS student_name,
                   g.subject_id,
                   m.subject_name,
                   m.credits,
                   g.score,
                   g.updated_at
            FROM grades g
            JOIN students s ON g.student_code = s.student_code
            JOIN subjects m ON g.subject_id = m.subject_id
            WHERE g.student_code = ?
            ORDER BY m.subject_name
        `;

    const [rows] = await pool.execute(sql, [studentCode]);

    return ok(res, rows);
  } catch (error) {
    console.error(error);
    return fail(res, "Lỗi lấy bảng điểm", 500);
  }
});

// Tra cứu học phí theo mã sinh viên
router.get("/tuition", async (req, res) => {
  try {
    const studentCode = String(req.query.student_code || "").trim();
    const status = String(req.query.status || "ALL").toUpperCase();

    // Kiểm tra mã sinh viên
    if (studentCode === "") {
      return fail(res, "Vui lòng nhập mã sinh viên", 400);
    }

    // Kiểm tra sinh viên có tồn tại không
    const [students] = await pool.execute(
      "SELECT student_code FROM students WHERE student_code = ?",
      [studentCode],
    );

    if (students.length === 0) {
      return fail(res, "Không tìm thấy sinh viên", 404);
    }

    // Lấy danh sách học phí
    const sql = `
            SELECT t.fee_id,
                   t.student_code,
                   s.full_name AS student_name,
                   t.title,
                   t.amount,
                   DATE_FORMAT(t.due_date, '%Y-%m-%d') AS due_date,
                   CASE
                       WHEN t.status = 'DA_DONG' THEN 'DA_DONG'
                       WHEN t.status = 'QUA_HAN'
                            OR t.due_date < CURDATE() THEN 'QUA_HAN'
                       ELSE 'CHUA_DONG'
                   END AS status,
                   t.paid_at,
                   t.reconcile_note,
                   t.reconciled_by,
                   t.created_at
            FROM tuition_fees t
            JOIN students s ON t.student_code = s.student_code
            WHERE t.student_code = ?
            ORDER BY t.due_date DESC
        `;

    const [rows] = await pool.execute(sql, [studentCode]);

    // Lọc theo trạng thái nếu có
    let result = rows;

    if (status !== "ALL") {
      result = rows.filter((tuition) => tuition.status === status);
    }

    return ok(res, result);
  } catch (error) {
    console.error(error);
    return fail(res, "Lỗi lấy danh sách học phí", 500);
  }
});

// Tra cứu lịch thi theo lớp
router.get("/exams", async (req, res) => {
  try {
    const classCode = String(req.query.class_code || "").trim();

    if (classCode === "") {
      return fail(res, "Vui lòng nhập mã lớp", 400);
    }

    const sql = `
            SELECT e.exam_id,
                   e.subject_id,
                   m.subject_name,
                   e.class_code,
                   DATE_FORMAT(e.exam_date, '%Y-%m-%d') AS exam_date,
                   TIME_FORMAT(e.exam_time, '%H:%i') AS exam_time,
                   e.room
            FROM exam_schedules e
            JOIN subjects m ON e.subject_id = m.subject_id
            WHERE e.class_code = ?
            ORDER BY e.exam_date, e.exam_time
        `;

    const [rows] = await pool.execute(sql, [classCode]);

    return ok(res, rows);
  } catch (error) {
    console.error(error);
    return fail(res, "Lỗi lấy lịch thi", 500);
  }
});

router.get("/feedback", async (req, res) => {
  try {
    const studentCode = String(req.query.student_code || "").trim();

    if (studentCode === "") {
      return fail(res, "Vui lòng nhập mã sinh viên", 400);
    }

    const [students] = await pool.execute(
      "SELECT student_code FROM students WHERE student_code = ?",
      [studentCode],
    );

    if (students.length === 0) {
      return fail(res, "Không tìm thấy sinh viên", 404);
    }

    const sql = `
            SELECT f.request_id,
                   f.student_code,
                   s.full_name AS student_name,
                   f.request_type,
                   f.content,
                   f.status,
                   f.admin_reply,
                   f.handled_by,
                   DATE_FORMAT(f.created_at, '%Y-%m-%d %H:%i:%s') AS created_at,
                   DATE_FORMAT(f.updated_at, '%Y-%m-%d %H:%i:%s') AS updated_at
            FROM feedback_requests f
            JOIN students s ON f.student_code = s.student_code
            WHERE f.student_code = ?
            ORDER BY f.created_at DESC, f.request_id DESC
        `;

    const [rows] = await pool.execute(sql, [studentCode]);

    return ok(res, rows);
  } catch (error) {
    console.error(error);
    return fail(res, "Lỗi lấy lịch sử phản hồi", 500);
  }
});

router.post("/feedback", async (req, res) => {
  try {
    const body = req.body || {};

    const studentCode = String(body.student_code || "").trim();
    const requestType = String(body.request_type || "").trim();
    const content = String(body.content || "").trim();

    // Kiểm tra dữ liệu
    if (studentCode === "" || content === "") {
      return fail(res, "Vui lòng nhập đầy đủ thông tin", 400);
    }

    if (content.length > 2000) {
      return fail(res, "Nội dung tối đa 2000 ký tự", 400);
    }

    if (requestType !== "HOC_PHI" && requestType !== "DIEM_THI") {
      return fail(res, "Loại yêu cầu không hợp lệ", 400);
    }

    // Kiểm tra sinh viên
    const [students] = await pool.execute(
      "SELECT student_code FROM students WHERE student_code = ?",
      [studentCode],
    );

    if (students.length === 0) {
      return fail(res, "Không tìm thấy sinh viên", 404);
    }

    // Thêm yêu cầu mới
    const sql = `
            INSERT INTO feedback_requests
                (student_code, request_type, content, status)
            VALUES (?, ?, ?, 'CHO_XU_LY')
        `;

    const [result] = await pool.execute(sql, [
      studentCode,
      requestType,
      content,
    ]);

    // Lấy yêu cầu vừa tạo
    const [rows] = await pool.execute(
      `SELECT f.*, s.full_name AS student_name
             FROM feedback_requests f
             JOIN students s ON f.student_code = s.student_code
             WHERE f.request_id = ?`,
      [result.insertId],
    );

    return ok(res, rows[0], "Gửi yêu cầu thành công", 201);
  } catch (error) {
    console.error(error);
    return fail(res, "Lỗi gửi phản hồi", 500);
  }
});

module.exports = router;

const crypto = require('crypto');
const express = require('express');
const router = express.Router();
const pool = require('../config/db');
const { ok, fail } = require('../utils/response');

/**
 * ============================================================================
 * Member 2 (feat/admin-academic) — Mounted at /api/admin
 * Endpoints:
 *   GET    /api/admin/academic/_status             — Health status
 *   POST   /api/admin/login                        — Đăng nhập Admin (SHA2-256)
 *   GET    /api/admin/classes                      — Danh sách lớp (dropdown)
 *   GET    /api/admin/subjects                     — Danh sách môn học (dropdown)
 *   GET    /api/admin/students?q=keyword           — Danh sách sinh viên
 *   POST   /api/admin/students                     — Thêm sinh viên
 *   PUT    /api/admin/students/:studentCode        — Cập nhật sinh viên
 *   DELETE /api/admin/students/:studentCode        — Xóa sinh viên
 *   GET    /api/admin/grades?student_code=SV001    — Danh sách điểm
 *   POST   /api/admin/grades                       — Nhập điểm mới
 *   PUT    /api/admin/grades/:gradeId              — Sửa điểm
 *   DELETE /api/admin/grades/:gradeId              — Xóa điểm
 * ============================================================================
 */

const VALID_GENDERS = new Set(['Nam', 'Nữ', 'Khác']);

function parseStrictNumber(val) {
  if (typeof val === 'number') {
    return Number.isFinite(val) ? val : null;
  }
  if (typeof val === 'string') {
    const trimmed = val.trim();
    if (trimmed === '') {
      return null;
    }
    const num = Number(trimmed);
    return Number.isFinite(num) ? num : null;
  }
  return null;
}

function parsePositiveIntParam(rawVal) {
  if (typeof rawVal !== 'string') {
    return null;
  }
  const trimmed = rawVal.trim();
  if (!/^\d+$/.test(trimmed)) {
    return null;
  }
  const num = Number(trimmed);
  if (!Number.isSafeInteger(num) || num <= 0) {
    return null;
  }
  return num;
}

function parseValidDate(val) {
  if (val === undefined || val === null) {
    return { valid: true, value: null };
  }
  if (typeof val !== 'string') {
    return { valid: false, value: null };
  }
  const trimmed = val.trim();
  if (trimmed === '') {
    return { valid: true, value: null };
  }
  if (!/^\d{4}-\d{2}-\d{2}$/.test(trimmed)) {
    return { valid: false, value: null };
  }
  const [yearStr, monthStr, dayStr] = trimmed.split('-');
  const year = Number(yearStr);
  const month = Number(monthStr);
  const day = Number(dayStr);
  const date = new Date(Date.UTC(year, month - 1, day));
  if (
    date.getUTCFullYear() !== year ||
    date.getUTCMonth() !== month - 1 ||
    date.getUTCDate() !== day
  ) {
    return { valid: false, value: null };
  }
  return { valid: true, value: trimmed };
}

function normalizeOptionalString(val) {
  if (val === undefined || val === null) {
    return { valid: true, value: null };
  }
  if (typeof val !== 'string') {
    return { valid: false, value: null };
  }
  const trimmed = val.trim();
  return { valid: true, value: trimmed === '' ? null : trimmed };
}

function normalizeGender(val) {
  if (val === undefined || val === null) {
    return { valid: true, value: 'Nam' };
  }
  if (typeof val !== 'string') {
    return { valid: false, value: null };
  }
  const trimmed = val.trim();
  if (trimmed === '') {
    return { valid: true, value: 'Nam' };
  }
  if (!VALID_GENDERS.has(trimmed)) {
    return { valid: false, value: null };
  }
  return { valid: true, value: trimmed };
}

async function fetchStudentByCode(studentCode) {
  const [rows] = await pool.query(
    `SELECT s.student_code,
            s.full_name,
            DATE_FORMAT(s.dob, '%Y-%m-%d') AS dob,
            s.gender,
            s.class_code,
            c.major,
            s.email,
            s.phone
     FROM students s
     JOIN classes c ON s.class_code = c.class_code
     WHERE s.student_code = ?
     LIMIT 1`,
    [studentCode]
  );
  return rows[0] || null;
}

async function fetchGradeById(gradeId) {
  const [rows] = await pool.query(
    `SELECT g.grade_id,
            g.student_code,
            s.full_name AS student_name,
            g.subject_id,
            sub.subject_name,
            sub.credits,
            g.score,
            DATE_FORMAT(g.updated_at, '%Y-%m-%d %H:%i:%s') AS updated_at
     FROM grades g
     JOIN students s ON g.student_code = s.student_code
     JOIN subjects sub ON g.subject_id = sub.subject_id
     WHERE g.grade_id = ?
     LIMIT 1`,
    [gradeId]
  );
  if (!rows[0]) {
    return null;
  }
  return {
    ...rows[0],
    score: Number(rows[0].score),
  };
}

router.get('/academic/_status', (req, res) => {
  return ok(res, { owner: 'Member 2 (feat/admin-academic)' }, 'Admin academic routes skeleton ready');
});

// 1. POST /api/admin/login
router.post('/login', async (req, res) => {
  try {
    const { username, password } = req.body || {};
    if (typeof username !== 'string' || typeof password !== 'string') {
      return fail(res, 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu', 400);
    }

    const trimmedUsername = username.trim();
    if (!trimmedUsername || password.length === 0) {
      return fail(res, 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu', 400);
    }

    const [rows] = await pool.query(
      'SELECT admin_id, username, password_hash, full_name FROM admins WHERE username = ? LIMIT 1',
      [trimmedUsername]
    );

    if (rows.length === 0) {
      return fail(res, 'Sai tên đăng nhập hoặc mật khẩu', 401);
    }

    const admin = rows[0];
    const sha256 = crypto.createHash('sha256').update(password).digest('hex');
    const isMatch =
      sha256.toLowerCase() === String(admin.password_hash).toLowerCase() ||
      password === admin.password_hash;

    if (!isMatch) {
      return fail(res, 'Sai tên đăng nhập hoặc mật khẩu', 401);
    }

    return ok(
      res,
      {
        admin_id: admin.admin_id,
        username: admin.username,
        full_name: admin.full_name,
      },
      'Đăng nhập thành công'
    );
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 2. GET /api/admin/classes
router.get('/classes', async (req, res) => {
  try {
    const [rows] = await pool.query(
      'SELECT class_code, major FROM classes ORDER BY class_code ASC'
    );
    return ok(res, rows, 'Lấy danh sách lớp thành công');
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 3. GET /api/admin/subjects
router.get('/subjects', async (req, res) => {
  try {
    const [rows] = await pool.query(
      'SELECT subject_id, subject_name, credits FROM subjects ORDER BY subject_id ASC'
    );
    return ok(res, rows, 'Lấy danh sách môn học thành công');
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 4. GET /api/admin/students
router.get('/students', async (req, res) => {
  try {
    const keyword = typeof req.query.q === 'string' ? req.query.q.trim() : '';

    let sql = `
      SELECT s.student_code,
             s.full_name,
             DATE_FORMAT(s.dob, '%Y-%m-%d') AS dob,
             s.gender,
             s.class_code,
             c.major,
             s.email,
             s.phone
      FROM students s
      JOIN classes c ON s.class_code = c.class_code
    `;
    const params = [];

    if (keyword !== '') {
      sql += ' WHERE s.student_code LIKE ? OR s.full_name LIKE ?';
      const pattern = `%${keyword}%`;
      params.push(pattern, pattern);
    }

    sql += ' ORDER BY s.student_code ASC';

    const [rows] = await pool.query(sql, params);
    return ok(res, rows, 'Lấy danh sách sinh viên thành công');
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 5. POST /api/admin/students
router.post('/students', async (req, res) => {
  try {
    const { student_code, full_name, dob, gender, class_code, email, phone } = req.body || {};

    if (
      typeof student_code !== 'string' ||
      typeof full_name !== 'string' ||
      typeof class_code !== 'string'
    ) {
      return fail(res, 'Vui lòng nhập đầy đủ mã sinh viên, họ tên và mã lớp', 400);
    }

    const trimmedCode = student_code.trim();
    const trimmedName = full_name.trim();
    const trimmedClass = class_code.trim();

    if (!trimmedCode || !trimmedName || !trimmedClass) {
      return fail(res, 'Vui lòng nhập đầy đủ mã sinh viên, họ tên và mã lớp', 400);
    }

    const dobResult = parseValidDate(dob);
    if (!dobResult.valid) {
      return fail(res, 'Ngày sinh không hợp lệ (YYYY-MM-DD)', 400);
    }

    const genderResult = normalizeGender(gender);
    if (!genderResult.valid) {
      return fail(res, 'Giới tính không hợp lệ', 400);
    }

    const emailResult = normalizeOptionalString(email);
    const phoneResult = normalizeOptionalString(phone);
    if (!emailResult.valid || !phoneResult.valid) {
      return fail(res, 'Dữ liệu sinh viên không hợp lệ hoặc vượt quá độ dài cho phép', 400);
    }

    const [existingRows] = await pool.query(
      'SELECT student_code FROM students WHERE student_code = ? LIMIT 1',
      [trimmedCode]
    );
    if (existingRows.length > 0) {
      return fail(res, 'Mã sinh viên đã tồn tại', 409);
    }

    const [classRows] = await pool.query(
      'SELECT class_code FROM classes WHERE class_code = ? LIMIT 1',
      [trimmedClass]
    );
    if (classRows.length === 0) {
      return fail(res, 'Mã lớp không hợp lệ', 400);
    }

    try {
      await pool.query(
        `INSERT INTO students (student_code, full_name, dob, gender, class_code, email, phone)
         VALUES (?, ?, ?, ?, ?, ?, ?)`,
        [
          trimmedCode,
          trimmedName,
          dobResult.value,
          genderResult.value,
          trimmedClass,
          emailResult.value,
          phoneResult.value,
        ]
      );
    } catch (dbErr) {
      if (dbErr.code === 'ER_DUP_ENTRY') {
        return fail(res, 'Mã sinh viên đã tồn tại', 409);
      }
      if (dbErr.code === 'ER_BAD_NULL_ERROR' || dbErr.code === 'ER_DATA_TOO_LONG') {
        return fail(res, 'Dữ liệu sinh viên không hợp lệ hoặc vượt quá độ dài cho phép', 400);
      }
      throw dbErr;
    }

    const createdStudent = await fetchStudentByCode(trimmedCode);
    return ok(res, createdStudent, 'Thêm sinh viên thành công', 201);
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 6. PUT /api/admin/students/:studentCode
router.put('/students/:studentCode', async (req, res) => {
  try {
    const studentCode =
      typeof req.params.studentCode === 'string' ? req.params.studentCode.trim() : '';

    if (!studentCode) {
      return fail(res, 'Không tìm thấy sinh viên', 404);
    }

    const [existingRows] = await pool.query(
      'SELECT student_code FROM students WHERE student_code = ? LIMIT 1',
      [studentCode]
    );
    if (existingRows.length === 0) {
      return fail(res, 'Không tìm thấy sinh viên', 404);
    }

    const { full_name, dob, gender, class_code, email, phone } = req.body || {};
    if (typeof full_name !== 'string' || typeof class_code !== 'string') {
      return fail(res, 'Vui lòng nhập đầy đủ họ tên và mã lớp', 400);
    }

    const trimmedName = full_name.trim();
    const trimmedClass = class_code.trim();
    if (!trimmedName || !trimmedClass) {
      return fail(res, 'Vui lòng nhập đầy đủ họ tên và mã lớp', 400);
    }

    const dobResult = parseValidDate(dob);
    if (!dobResult.valid) {
      return fail(res, 'Ngày sinh không hợp lệ (YYYY-MM-DD)', 400);
    }

    const genderResult = normalizeGender(gender);
    if (!genderResult.valid) {
      return fail(res, 'Giới tính không hợp lệ', 400);
    }

    const emailResult = normalizeOptionalString(email);
    const phoneResult = normalizeOptionalString(phone);
    if (!emailResult.valid || !phoneResult.valid) {
      return fail(res, 'Dữ liệu sinh viên không hợp lệ hoặc vượt quá độ dài cho phép', 400);
    }

    const [classRows] = await pool.query(
      'SELECT class_code FROM classes WHERE class_code = ? LIMIT 1',
      [trimmedClass]
    );
    if (classRows.length === 0) {
      return fail(res, 'Mã lớp không hợp lệ', 400);
    }

    try {
      await pool.query(
        `UPDATE students
         SET full_name = ?, dob = ?, gender = ?, class_code = ?, email = ?, phone = ?
         WHERE student_code = ?`,
        [
          trimmedName,
          dobResult.value,
          genderResult.value,
          trimmedClass,
          emailResult.value,
          phoneResult.value,
          studentCode,
        ]
      );
    } catch (dbErr) {
      if (dbErr.code === 'ER_BAD_NULL_ERROR' || dbErr.code === 'ER_DATA_TOO_LONG') {
        return fail(res, 'Dữ liệu sinh viên không hợp lệ hoặc vượt quá độ dài cho phép', 400);
      }
      throw dbErr;
    }

    const updatedStudent = await fetchStudentByCode(studentCode);
    return ok(res, updatedStudent, 'Cập nhật sinh viên thành công', 200);
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 7. DELETE /api/admin/students/:studentCode
router.delete('/students/:studentCode', async (req, res) => {
  try {
    const studentCode =
      typeof req.params.studentCode === 'string' ? req.params.studentCode.trim() : '';

    if (!studentCode) {
      return fail(res, 'Không tìm thấy sinh viên', 404);
    }

    const [result] = await pool.query(
      'DELETE FROM students WHERE student_code = ?',
      [studentCode]
    );
    if (result.affectedRows === 0) {
      return fail(res, 'Không tìm thấy sinh viên', 404);
    }

    return ok(res, { student_code: studentCode }, 'Xóa sinh viên thành công', 200);
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 8. GET /api/admin/grades
router.get('/grades', async (req, res) => {
  try {
    const studentCode =
      typeof req.query.student_code === 'string' ? req.query.student_code.trim() : '';

    if (!studentCode) {
      return fail(res, 'Thiếu mã sinh viên (student_code)', 400);
    }

    const [rows] = await pool.query(
      `SELECT g.grade_id,
              g.student_code,
              s.full_name AS student_name,
              g.subject_id,
              sub.subject_name,
              sub.credits,
              g.score,
              DATE_FORMAT(g.updated_at, '%Y-%m-%d %H:%i:%s') AS updated_at
       FROM grades g
       JOIN students s ON g.student_code = s.student_code
       JOIN subjects sub ON g.subject_id = sub.subject_id
       WHERE g.student_code = ?
       ORDER BY sub.subject_name ASC`,
      [studentCode]
    );

    const grades = rows.map((row) => ({
      ...row,
      score: Number(row.score),
    }));

    return ok(res, grades, 'Lấy danh sách điểm thành công');
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 9. POST /api/admin/grades
router.post('/grades', async (req, res) => {
  try {
    const { student_code, subject_id, score } = req.body || {};

    if (typeof student_code !== 'string' || student_code.trim() === '') {
      return fail(res, 'Thiếu mã sinh viên', 400);
    }
    const trimmedStudentCode = student_code.trim();

    const parsedSubjectId = parseStrictNumber(subject_id);
    if (parsedSubjectId === null || !Number.isInteger(parsedSubjectId) || parsedSubjectId <= 0) {
      return fail(res, 'Môn học không hợp lệ', 400);
    }

    const parsedScore = parseStrictNumber(score);
    if (parsedScore === null || parsedScore < 0 || parsedScore > 10) {
      return fail(res, 'Điểm số phải là số từ 0 đến 10', 400);
    }

    const [studentRows] = await pool.query(
      'SELECT student_code FROM students WHERE student_code = ? LIMIT 1',
      [trimmedStudentCode]
    );
    if (studentRows.length === 0) {
      return fail(res, 'Không tìm thấy sinh viên', 404);
    }

    const [subjectRows] = await pool.query(
      'SELECT subject_id FROM subjects WHERE subject_id = ? LIMIT 1',
      [parsedSubjectId]
    );
    if (subjectRows.length === 0) {
      return fail(res, 'Môn học không hợp lệ', 400);
    }

    let insertResult;
    try {
      [insertResult] = await pool.query(
        'INSERT INTO grades (student_code, subject_id, score) VALUES (?, ?, ?)',
        [trimmedStudentCode, parsedSubjectId, parsedScore]
      );
    } catch (dbErr) {
      if (dbErr.code === 'ER_DUP_ENTRY') {
        return fail(res, 'Sinh viên đã có điểm môn này', 409);
      }
      throw dbErr;
    }

    const createdGrade = await fetchGradeById(insertResult.insertId);
    return ok(res, createdGrade, 'Thêm điểm thành công', 201);
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 10. PUT /api/admin/grades/:gradeId
router.put('/grades/:gradeId', async (req, res) => {
  try {
    const gradeId = parsePositiveIntParam(req.params.gradeId);
    if (gradeId === null) {
      return fail(res, 'Mã điểm không hợp lệ', 400);
    }

    const [existingRows] = await pool.query(
      'SELECT grade_id, student_code, subject_id FROM grades WHERE grade_id = ? LIMIT 1',
      [gradeId]
    );
    if (existingRows.length === 0) {
      return fail(res, 'Không tìm thấy bản ghi điểm', 404);
    }

    const { score, subject_id } = req.body || {};

    const parsedScore = parseStrictNumber(score);
    if (parsedScore === null || parsedScore < 0 || parsedScore > 10) {
      return fail(res, 'Điểm số phải là số từ 0 đến 10', 400);
    }

    let parsedSubjectId = null;
    if (subject_id !== undefined && subject_id !== null) {
      parsedSubjectId = parseStrictNumber(subject_id);
      if (
        parsedSubjectId === null ||
        !Number.isInteger(parsedSubjectId) ||
        parsedSubjectId <= 0
      ) {
        return fail(res, 'Môn học không hợp lệ', 400);
      }

      const [subjectRows] = await pool.query(
        'SELECT subject_id FROM subjects WHERE subject_id = ? LIMIT 1',
        [parsedSubjectId]
      );
      if (subjectRows.length === 0) {
        return fail(res, 'Môn học không hợp lệ', 400);
      }
    }

    try {
      if (parsedSubjectId !== null) {
        await pool.query(
          'UPDATE grades SET score = ?, subject_id = ? WHERE grade_id = ?',
          [parsedScore, parsedSubjectId, gradeId]
        );
      } else {
        await pool.query(
          'UPDATE grades SET score = ? WHERE grade_id = ?',
          [parsedScore, gradeId]
        );
      }
    } catch (dbErr) {
      if (dbErr.code === 'ER_DUP_ENTRY') {
        return fail(res, 'Sinh viên đã có điểm môn này', 409);
      }
      throw dbErr;
    }

    const updatedGrade = await fetchGradeById(gradeId);
    return ok(res, updatedGrade, 'Cập nhật điểm thành công', 200);
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

// 11. DELETE /api/admin/grades/:gradeId
router.delete('/grades/:gradeId', async (req, res) => {
  try {
    const gradeId = parsePositiveIntParam(req.params.gradeId);
    if (gradeId === null) {
      return fail(res, 'Mã điểm không hợp lệ', 400);
    }

    const [result] = await pool.query(
      'DELETE FROM grades WHERE grade_id = ?',
      [gradeId]
    );
    if (result.affectedRows === 0) {
      return fail(res, 'Không tìm thấy bản ghi điểm', 404);
    }

    return ok(res, { grade_id: gradeId }, 'Xóa điểm thành công', 200);
  } catch (err) {
    console.error(err);
    return fail(res, 'Lỗi hệ thống: ' + err.message, 500);
  }
});

module.exports = router;

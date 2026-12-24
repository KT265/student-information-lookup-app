const express = require('express');
const router = express.Router();
const pool = require('../config/db');
const { ok, fail } = require('../utils/response');

// Member 3 (feat/admin-finance) — Mounted at /api/admin

// Express 4 không tự bắt lỗi của hàm async
const handle = (fn) => async (req, res, next) => {
  try {
    await fn(req, res);
  } catch (err) {
    if (err.code === 'ER_NO_REFERENCED_ROW_2') {
      return fail(res, 'Sinh viên, lớp, môn học hoặc admin không tồn tại', 400);
    }
    next(err);
  }
};

const isDate = (s) =>
  /^\d{4}-\d{2}-\d{2}$/.test(s || '') &&
  !Number.isNaN(Date.parse(s)) &&
  new Date(s).toISOString().startsWith(s);
const isTime = (s) => /^([01]\d|2[0-3]):[0-5]\d(:[0-5]\d)?$/.test(s || '');
const isAmount = (n) => Number.isInteger(n) && n >= 0 && n <= 999999999999;
const text = (s) => (typeof s === 'string' ? s.trim() : '');

router.get('/finance/_status', (req, res) =>
  ok(res, { owner: 'Member 3 (feat/admin-finance)' }, 'Admin finance routes ready'));

/* ===================== HỌC PHÍ ===================== */

// Trạng thái thực tế: chưa đóng mà quá hạn nộp thì là QUA_HAN
const FEE_STATUS = `CASE WHEN t.status = 'DA_DONG' THEN 'DA_DONG'
  WHEN t.due_date < CURDATE() THEN 'QUA_HAN' ELSE 'CHUA_DONG' END`;

const FEE_SELECT = `
  SELECT t.fee_id, t.student_code, s.full_name AS student_name, t.title,
         CAST(t.amount AS UNSIGNED) AS amount,
         DATE_FORMAT(t.due_date, '%Y-%m-%d') AS due_date,
         ${FEE_STATUS} AS status,
         DATE_FORMAT(t.paid_at, '%Y-%m-%d %H:%i:%s') AS paid_at,
         t.reconcile_note, t.reconciled_by,
         DATE_FORMAT(t.created_at, '%Y-%m-%d %H:%i:%s') AS created_at
  FROM tuition_fees t
  JOIN students s ON s.student_code = t.student_code`;

async function findFee(id) {
  const [rows] = await pool.query(`${FEE_SELECT} WHERE t.fee_id = ?`, [id]);
  return rows[0];
}

router.get('/tuition', handle(async (req, res) => {
  const where = [];
  const params = [];
  if (req.query.student_code) {
    where.push('t.student_code = ?');
    params.push(req.query.student_code);
  }
  if (req.query.status) {
    where.push(`${FEE_STATUS} = ?`);
    params.push(req.query.status);
  }
  const clause = where.length ? ` WHERE ${where.join(' AND ')}` : '';
  const [rows] = await pool.query(`${FEE_SELECT}${clause} ORDER BY t.due_date DESC, t.fee_id DESC`, params);
  return ok(res, rows);
}));

router.post('/tuition', handle(async (req, res) => {
  const { student_code, title, amount, due_date } = req.body;
  if (!text(student_code) || !text(title) || !isAmount(amount) || !isDate(due_date)) {
    return fail(res, 'Cần MSSV, tiêu đề, số tiền (số nguyên không âm) và hạn nộp (yyyy-mm-dd)');
  }
  const [result] = await pool.query(
    'INSERT INTO tuition_fees (student_code, title, amount, due_date) VALUES (?, ?, ?, ?)',
    [text(student_code), text(title), amount, due_date]);
  return ok(res, await findFee(result.insertId), 'Đã tạo khoản học phí', 201);
}));

router.put('/tuition/:feeId', handle(async (req, res) => {
  const { title, amount, due_date } = req.body;
  if (!text(title) || !isAmount(amount) || !isDate(due_date)) {
    return fail(res, 'Cần tiêu đề, số tiền (số nguyên không âm) và hạn nộp (yyyy-mm-dd)');
  }
  await pool.query('UPDATE tuition_fees SET title = ?, amount = ?, due_date = ? WHERE fee_id = ?',
    [text(title), amount, due_date, req.params.feeId]);
  const fee = await findFee(req.params.feeId);
  return fee ? ok(res, fee, 'Đã cập nhật') : fail(res, 'Không tìm thấy khoản học phí', 404);
}));

router.delete('/tuition/:feeId', handle(async (req, res) => {
  const [result] = await pool.query('DELETE FROM tuition_fees WHERE fee_id = ?', [req.params.feeId]);
  return result.affectedRows ? ok(res, null, 'Đã xóa') : fail(res, 'Không tìm thấy khoản học phí', 404);
}));

router.patch('/tuition/:feeId/reconcile', handle(async (req, res) => {
  const { status, reconcile_note, admin_id } = req.body;
  if (!['DA_DONG', 'CHUA_DONG'].includes(status) || !admin_id) {
    return fail(res, 'Cần status (DA_DONG hoặc CHUA_DONG) và admin_id');
  }
  await pool.query(
    `UPDATE tuition_fees
     SET status = ?, paid_at = IF(? = 'DA_DONG', COALESCE(paid_at, NOW()), NULL),
         reconcile_note = ?, reconciled_by = ?
     WHERE fee_id = ?`,
    [status, status, text(reconcile_note) || null, admin_id, req.params.feeId]);
  const fee = await findFee(req.params.feeId);
  return fee ? ok(res, fee, 'Đã đối soát') : fail(res, 'Không tìm thấy khoản học phí', 404);
}));

/* ===================== PHẢN HỒI / TRA SOÁT ===================== */

const FEEDBACK_SELECT = `
  SELECT f.request_id, f.student_code, s.full_name AS student_name, f.request_type,
         f.content, f.status, f.admin_reply, f.handled_by,
         DATE_FORMAT(f.created_at, '%Y-%m-%d %H:%i:%s') AS created_at,
         DATE_FORMAT(f.updated_at, '%Y-%m-%d %H:%i:%s') AS updated_at
  FROM feedback_requests f
  JOIN students s ON s.student_code = f.student_code`;

router.get('/feedback', handle(async (req, res) => {
  const { status } = req.query;
  const clause = status ? ' WHERE f.status = ?' : '';
  const [rows] = await pool.query(
    `${FEEDBACK_SELECT}${clause} ORDER BY f.created_at DESC, f.request_id DESC`,
    status ? [status] : []);
  return ok(res, rows);
}));

router.patch('/feedback/:requestId', handle(async (req, res) => {
  const { admin_reply, admin_id } = req.body;
  if (!text(admin_reply) || !admin_id) {
    return fail(res, 'Cần nội dung trả lời và admin_id');
  }
  await pool.query(
    "UPDATE feedback_requests SET admin_reply = ?, handled_by = ?, status = 'DA_XU_LY' WHERE request_id = ?",
    [text(admin_reply), admin_id, req.params.requestId]);
  const [rows] = await pool.query(`${FEEDBACK_SELECT} WHERE f.request_id = ?`, [req.params.requestId]);
  return rows[0] ? ok(res, rows[0], 'Đã phản hồi') : fail(res, 'Không tìm thấy yêu cầu', 404);
}));

/* ===================== LỊCH THI ===================== */

const EXAM_SELECT = `
  SELECT e.exam_id, e.subject_id, sj.subject_name, e.class_code,
         DATE_FORMAT(e.exam_date, '%Y-%m-%d') AS exam_date,
         TIME_FORMAT(e.exam_time, '%H:%i') AS exam_time, e.room
  FROM exam_schedules e
  JOIN subjects sj ON sj.subject_id = e.subject_id`;

async function findExam(id) {
  const [rows] = await pool.query(`${EXAM_SELECT} WHERE e.exam_id = ?`, [id]);
  return rows[0];
}

// Trả về mảng giá trị hợp lệ, hoặc null nếu thiếu / sai định dạng
function examValues({ subject_id, class_code, exam_date, exam_time, room }) {
  if (!Number.isInteger(subject_id) || !text(class_code) || !isDate(exam_date) ||
      !isTime(exam_time) || !text(room)) {
    return null;
  }
  return [subject_id, text(class_code), exam_date, exam_time, text(room)];
}
const EXAM_ERROR = 'Cần môn học, lớp, ngày thi (yyyy-mm-dd), giờ thi (HH:mm) và phòng';

router.get('/exams', handle(async (req, res) => {
  const { class_code } = req.query;
  const clause = class_code ? ' WHERE e.class_code = ?' : '';
  const [rows] = await pool.query(`${EXAM_SELECT}${clause} ORDER BY e.exam_date, e.exam_time`,
    class_code ? [class_code] : []);
  return ok(res, rows);
}));

router.post('/exams', handle(async (req, res) => {
  const values = examValues(req.body);
  if (!values) return fail(res, EXAM_ERROR);
  const [result] = await pool.query(
    'INSERT INTO exam_schedules (subject_id, class_code, exam_date, exam_time, room) VALUES (?, ?, ?, ?, ?)',
    values);
  return ok(res, await findExam(result.insertId), 'Đã thêm lịch thi', 201);
}));

router.put('/exams/:examId', handle(async (req, res) => {
  const values = examValues(req.body);
  if (!values) return fail(res, EXAM_ERROR);
  await pool.query(
    'UPDATE exam_schedules SET subject_id = ?, class_code = ?, exam_date = ?, exam_time = ?, room = ? WHERE exam_id = ?',
    [...values, req.params.examId]);
  const exam = await findExam(req.params.examId);
  return exam ? ok(res, exam, 'Đã cập nhật') : fail(res, 'Không tìm thấy lịch thi', 404);
}));

router.delete('/exams/:examId', handle(async (req, res) => {
  const [result] = await pool.query('DELETE FROM exam_schedules WHERE exam_id = ?', [req.params.examId]);
  return result.affectedRows ? ok(res, null, 'Đã xóa') : fail(res, 'Không tìm thấy lịch thi', 404);
}));

module.exports = router;
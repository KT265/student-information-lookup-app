const express = require('express');
const router = express.Router();
const pool = require('../config/db');
const { ok, fail } = require('../utils/response');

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

router.get('/_status', (req, res) => {
  return ok(res, { owner: 'Member 1 (feat/client)' }, 'Client routes skeleton ready');
});

module.exports = router;

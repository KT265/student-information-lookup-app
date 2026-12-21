const express = require('express');
const router = express.Router();
const pool = require('../config/db');
const { ok, fail } = require('../utils/response');

/**
 * ============================================================================
 * Member 2 (feat/admin-academic) — Mounted at /api/admin
 * Planned endpoints:
 *   POST   /api/admin/login                       — Đăng nhập Admin (SHA2-256)
 *   GET    /api/admin/students?q=keyword          — Danh sách sinh viên
 *   POST   /api/admin/students                    — Thêm sinh viên
 *   PUT    /api/admin/students/:studentCode       — Cập nhật sinh viên
 *   DELETE /api/admin/students/:studentCode       — Xóa sinh viên
 *   GET    /api/admin/grades?student_code=SV001   — Danh sách điểm
 *   POST   /api/admin/grades                      — Nhập điểm mới
 *   PUT    /api/admin/grades/:gradeId             — Sửa điểm
 *   DELETE /api/admin/grades/:gradeId             — Xóa điểm
 *   GET    /api/admin/classes                     — Danh sách lớp (dropdown)
 *   GET    /api/admin/subjects                    — Danh sách môn học (dropdown)
 * ============================================================================
 */

router.get('/academic/_status', (req, res) => {
  return ok(res, { owner: 'Member 2 (feat/admin-academic)' }, 'Admin academic routes skeleton ready');
});

module.exports = router;

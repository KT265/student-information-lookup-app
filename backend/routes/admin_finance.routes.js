const express = require('express');
const router = express.Router();
const pool = require('../config/db');
const { ok, fail } = require('../utils/response');

/**
 * ============================================================================
 * Member 3 (feat/admin-finance) — Mounted at /api/admin
 * Planned endpoints:
 *   GET    /api/admin/tuition?student_code=&status= — Danh sách khoản học phí
 *   POST   /api/admin/tuition                       — Tạo khoản học phí
 *   PUT    /api/admin/tuition/:feeId                — Sửa khoản học phí
 *   DELETE /api/admin/tuition/:feeId                — Xóa khoản học phí
 *   PATCH  /api/admin/tuition/:feeId/reconcile      — Đối soát / cập nhật trạng thái đóng tiền
 *   GET    /api/admin/feedback?status=              — Danh sách yêu cầu phản hồi / tra soát
 *   PATCH  /api/admin/feedback/:requestId           — Phản hồi & đánh dấu DA_XU_LY
 *   GET    /api/admin/exams?class_code=             — Danh sách lịch thi
 *   POST   /api/admin/exams                         — Thêm lịch thi
 *   PUT    /api/admin/exams/:examId                 — Sửa lịch thi
 *   DELETE /api/admin/exams/:examId                 — Xóa lịch thi
 * ============================================================================
 */

router.get('/finance/_status', (req, res) => {
  return ok(res, { owner: 'Member 3 (feat/admin-finance)' }, 'Admin finance routes skeleton ready');
});

module.exports = router;

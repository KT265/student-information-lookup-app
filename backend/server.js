require("dotenv").config();
const express = require("express");
const cors = require("cors");
const pool = require("./config/db");
const { ok, fail } = require("./utils/response");

const clientRoutes = require("./routes/client.routes");
const adminAcademicRoutes = require("./routes/admin_academic.routes");
const adminFinanceRoutes = require("./routes/admin_finance.routes");

const app = express();
const PORT = Number(process.env.PORT) || 3000;

app.use(cors());
app.use(express.json());

// Health check: verify MySQL connectivity
app.get("/api/health", async (req, res) => {
  try {
    await pool.query("SELECT 1");
    return ok(res, { database: "connected" }, "API & MySQL connection healthy");
  } catch (err) {
    return fail(res, `Database connection failed: ${err.message}`, 500);
  }
});

// Mount 3 separated route files (zero merge conflicts across team members)
app.use("/api/client", clientRoutes);
app.use("/api/admin", adminAcademicRoutes);
app.use("/api/admin", adminFinanceRoutes);

// 404 handler
app.use((req, res) => {
  return fail(res, `Route not found: ${req.method} ${req.originalUrl}`, 404);
});

// Global error handler
app.use((err, req, res, next) => {
  console.error(err);
  return fail(res, err.message || "Internal Server Error", 500);
});

app.listen(PORT, '0.0.0.0', () => {
  console.log(`Server running at http://0.0.0.0:${PORT}`);
});

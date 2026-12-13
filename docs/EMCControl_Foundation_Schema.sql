-- ==========================================================
-- EMC Control Foundation Schema (SQLite)
-- Version: 1.0
-- Date: 2026-05-18
-- Based on: EMC Control Blueprint v0.1
-- ==========================================================

PRAGMA foreign_keys = ON;

-- 1. Core: app_meta (เก็บข้อมูลเวอร์ชันและ Metadata ของแอป)
CREATE TABLE IF NOT EXISTS app_meta (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL,
    updated_at INTEGER NOT NULL
);

-- 2. Project: projects (จัดการโครงการ)
CREATE TABLE IF NOT EXISTS projects (
    project_id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    description TEXT,
    status TEXT CHECK(status IN ('PLANNING', 'ACTIVE', 'PAUSED', 'BLOCKED', 'TESTING', 'COMPLETED', 'ARCHIVED')) DEFAULT 'PLANNING',
    owner_id TEXT,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

-- 3. Work: tasks (จัดการงาน)
CREATE TABLE IF NOT EXISTS tasks (
    task_id TEXT PRIMARY KEY,
    project_id TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    assignee_id TEXT,
    status TEXT CHECK(status IN ('TODO', 'IN_PROGRESS', 'BLOCKED', 'REVIEW', 'COMPLETED')) DEFAULT 'TODO',
    priority INTEGER DEFAULT 0,
    due_date INTEGER,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE CASCADE
);

-- 4. Files: files (ระบบจัดการไฟล์)
CREATE TABLE IF NOT EXISTS files (
    file_id TEXT PRIMARY KEY,
    file_name TEXT NOT NULL,
    file_path TEXT NOT NULL, -- Local path
    file_size INTEGER NOT NULL,
    file_hash TEXT NOT NULL, -- SHA-256
    mime_type TEXT,
    project_id TEXT,
    task_id TEXT,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    FOREIGN KEY (project_id) REFERENCES projects(project_id) ON DELETE SET NULL,
    FOREIGN KEY (task_id) REFERENCES tasks(task_id) ON DELETE SET NULL
);

-- 5. Security: users (ผู้ใช้งาน)
CREATE TABLE IF NOT EXISTS users (
    user_id TEXT PRIMARY KEY,
    username TEXT UNIQUE NOT NULL,
    role TEXT CHECK(role IN ('OWNER', 'ADMIN', 'OPERATOR', 'REVIEWER', 'VIEWER')) DEFAULT 'VIEWER',
    created_at INTEGER NOT NULL
);

-- 6. Evidence: evidence (หลักฐานประกอบ)
CREATE TABLE IF NOT EXISTS evidence (
    evidence_id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT,
    file_id TEXT,
    task_id TEXT,
    created_by TEXT,
    created_at INTEGER NOT NULL,
    FOREIGN KEY (file_id) REFERENCES files(file_id),
    FOREIGN KEY (task_id) REFERENCES tasks(task_id),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

-- 7. Audit: audit_logs (บันทึกประวัติ - Append Only)
CREATE TABLE IF NOT EXISTS audit_logs (
    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
    event_id TEXT UNIQUE NOT NULL,
    action TEXT NOT NULL,
    target_type TEXT NOT NULL,
    target_id TEXT NOT NULL,
    before_state TEXT, -- JSON
    after_state TEXT,  -- JSON
    reason TEXT,
    user_id TEXT,
    evidence_id TEXT,
    timestamp INTEGER NOT NULL,
    result TEXT CHECK(result IN ('SUCCESS', 'FAILED')),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (evidence_id) REFERENCES evidence(evidence_id)
);

-- 8. Testing: test_results (ผลการทดสอบ)
CREATE TABLE IF NOT EXISTS test_results (
    test_id TEXT PRIMARY KEY,
    test_name TEXT NOT NULL,
    target_type TEXT NOT NULL,
    target_id TEXT NOT NULL,
    status TEXT CHECK(status IN ('PASS', 'FAIL', 'WARNING', 'NOT_TESTED', 'BLOCKED')) NOT NULL,
    details TEXT,
    executed_at INTEGER NOT NULL
);

-- 9. Incident: incidents (จัดการปัญหา)
CREATE TABLE IF NOT EXISTS incidents (
    incident_id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT,
    severity TEXT CHECK(severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')) NOT NULL,
    status TEXT CHECK(status IN ('OPEN', 'INVESTIGATING', 'RESOLVED', 'CLOSED')) DEFAULT 'OPEN',
    related_test_id TEXT,
    created_at INTEGER NOT NULL,
    resolved_at INTEGER,
    FOREIGN KEY (related_test_id) REFERENCES test_results(test_id)
);

-- ==========================================================
-- Triggers: เพื่อบังคับใช้ Audit Log แบบ Append-Only
-- ==========================================================
CREATE TRIGGER IF NOT EXISTS prevent_audit_update
BEFORE UPDATE ON audit_logs
BEGIN
    SELECT RAISE(ABORT, 'Audit logs are immutable. No UPDATE allowed.');
END;

CREATE TRIGGER IF NOT EXISTS prevent_audit_delete
BEFORE DELETE ON audit_logs
BEGIN
    SELECT RAISE(ABORT, 'Audit logs are immutable. No DELETE allowed.');
END;

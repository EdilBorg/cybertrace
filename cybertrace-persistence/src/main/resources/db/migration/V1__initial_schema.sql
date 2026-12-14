-- CyberTrace Initial Schema
-- Version: 1.0

-- Projects table
CREATE TABLE IF NOT EXISTS projects (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

-- Assets table
CREATE TABLE IF NOT EXISTS assets (
    id TEXT PRIMARY KEY,
    project_id TEXT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    type TEXT NOT NULL CHECK (type IN ('DOMAIN','URL','IP')),
    value TEXT NOT NULL,
    display_name TEXT,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

-- Authorizations table
CREATE TABLE IF NOT EXISTS authorizations (
    id TEXT PRIMARY KEY,
    asset_id TEXT NOT NULL REFERENCES assets(id) ON DELETE CASCADE,
    authorized_by TEXT NOT NULL,
    auth_type TEXT NOT NULL CHECK (auth_type IN ('WRITTEN','VERBAL','TICKET_REFERENCE','CONTRACT')),
    reference TEXT,
    evidence_path TEXT,
    scope_json TEXT NOT NULL,
    confirmed_at INTEGER NOT NULL,
    expires_at INTEGER,
    active_scan_allowed INTEGER NOT NULL DEFAULT 0,
    active_scan_confirmed_at INTEGER,
    active_scan_confirmed_by TEXT,
    UNIQUE(asset_id)
);

-- Scans table
CREATE TABLE IF NOT EXISTS scans (
    id TEXT PRIMARY KEY,
    asset_id TEXT NOT NULL REFERENCES assets(id) ON DELETE CASCADE,
    status TEXT NOT NULL CHECK (status IN ('PENDING','RUNNING','COMPLETED','PARTIAL','FAILED','QUOTA_EXCEEDED','CANCELLED','UNAUTHORIZED','OUT_OF_SCOPE')),
    started_at INTEGER NOT NULL,
    completed_at INTEGER,
    providers_requested TEXT NOT NULL,
    trigger TEXT NOT NULL CHECK (trigger IN ('MANUAL','SCHEDULED','API'))
);

-- Scan Results table
CREATE TABLE IF NOT EXISTS scan_results (
    id TEXT PRIMARY KEY,
    scan_id TEXT NOT NULL REFERENCES scans(id) ON DELETE CASCADE,
    provider TEXT NOT NULL,
    provider_scan_id TEXT,
    status TEXT NOT NULL CHECK (status IN ('PENDING','RUNNING','COMPLETED','FAILED','QUOTA_EXCEEDED','CANCELLED')),
    started_at INTEGER NOT NULL,
    completed_at INTEGER,
    findings_json TEXT,
    error TEXT,
    duration_ms INTEGER
);

-- Findings table
CREATE TABLE IF NOT EXISTS findings (
    id TEXT PRIMARY KEY,
    scan_result_id TEXT NOT NULL REFERENCES scan_results(id) ON DELETE CASCADE,
    provider_finding_id TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    severity TEXT NOT NULL CHECK (severity IN ('CRITICAL','HIGH','MEDIUM','LOW','INFO')),
    confidence TEXT NOT NULL CHECK (confidence IN ('HIGH','MEDIUM','LOW','FALSE_POSITIVE')),
    category TEXT,
    cwe_id TEXT,
    cvss_vector TEXT,
    status TEXT NOT NULL CHECK (status IN ('NEW','INVESTIGATING','CONFIRMED','FALSE_POSITIVE','FIXED','REGRESSED')),
    first_seen INTEGER NOT NULL,
    last_seen INTEGER NOT NULL,
    correlated_finding_id TEXT REFERENCES findings(id)
);

-- Evidence table
CREATE TABLE IF NOT EXISTS evidence (
    id TEXT PRIMARY KEY,
    finding_id TEXT NOT NULL REFERENCES findings(id) ON DELETE CASCADE,
    type TEXT NOT NULL CHECK (type IN ('REQUEST','RESPONSE','HEADER','BODY','SCREENSHOT','CERT','DNS')),
    content TEXT NOT NULL,
    description TEXT
);

-- History Entries table
CREATE TABLE IF NOT EXISTS history_entries (
    id TEXT PRIMARY KEY,
    scan_id TEXT NOT NULL REFERENCES scans(id) ON DELETE CASCADE,
    provider TEXT NOT NULL,
    method TEXT NOT NULL,
    endpoint TEXT NOT NULL,
    status_code INTEGER,
    duration_ms INTEGER NOT NULL,
    request_sanitized TEXT,
    response_sanitized TEXT,
    error TEXT,
    created_at INTEGER NOT NULL
);

-- Provider Configs table
CREATE TABLE IF NOT EXISTS provider_configs (
    provider_id TEXT PRIMARY KEY,
    enabled INTEGER NOT NULL DEFAULT 1,
    api_key_encrypted TEXT,
    default_scanners TEXT,
    quota_limit INTEGER,
    quota_window_seconds INTEGER,
    updated_at INTEGER NOT NULL
);

-- App Settings table
CREATE TABLE IF NOT EXISTS app_settings (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL,
    updated_at INTEGER NOT NULL
);

-- Reports table
CREATE TABLE IF NOT EXISTS reports (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    format TEXT NOT NULL CHECK (format IN ('PDF','HTML','JSON','SARIF','MARKDOWN')),
    scope_json TEXT NOT NULL,
    options_json TEXT,
    file_path TEXT,
    file_size INTEGER,
    generated_at INTEGER NOT NULL,
    generated_by TEXT
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_assets_project ON assets(project_id);
CREATE INDEX IF NOT EXISTS idx_scans_asset ON scans(asset_id);
CREATE INDEX IF NOT EXISTS idx_scan_results_scan ON scan_results(scan_id);
CREATE INDEX IF NOT EXISTS idx_findings_scan_result ON findings(scan_result_id);
CREATE INDEX IF NOT EXISTS idx_findings_severity ON findings(severity);
CREATE INDEX IF NOT EXISTS idx_findings_status ON findings(status);
CREATE INDEX IF NOT EXISTS idx_findings_correlated ON findings(correlated_finding_id);
CREATE INDEX IF NOT EXISTS idx_history_scan ON history_entries(scan_id);
CREATE INDEX IF NOT EXISTS idx_history_provider ON history_entries(provider);
CREATE INDEX IF NOT EXISTS idx_history_created ON history_entries(created_at);
CREATE INDEX IF NOT EXISTS idx_scan_results_provider ON scan_results(provider);
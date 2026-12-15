-- Add scan attestation fields
-- Version: 3.0

ALTER TABLE scans ADD COLUMN authorization_attested INTEGER NOT NULL DEFAULT 0;
ALTER TABLE scans ADD COLUMN authorization_attested_at INTEGER;
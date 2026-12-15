-- Add scan scope and profile columns
-- Version: 2.0

ALTER TABLE scans ADD COLUMN scope_json TEXT NOT NULL DEFAULT '{"allowedPaths":["/"],"excludedPaths":[],"maxDepth":3,"followRedirects":true,"maxRedirects":10}';
ALTER TABLE scans ADD COLUMN profile TEXT NOT NULL DEFAULT 'STANDARD' CHECK (profile IN ('QUICK','STANDARD','DEEP'));

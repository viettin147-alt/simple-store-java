-- Step 2 baseline migration.
-- Business tables are intentionally deferred to later implementation steps.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

COMMENT ON SCHEMA public IS 'Simple Store Java application schema managed by Flyway.';

-- SFIS common baseline (shared by all members).
-- Flyway owns the schema; never edit a migration that has been merged.
CREATE TABLE IF NOT EXISTS sfis_metadata (
    meta_key   VARCHAR(100) NOT NULL,
    meta_value VARCHAR(255) NOT NULL,
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (meta_key)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

INSERT INTO sfis_metadata (meta_key, meta_value)
VALUES ('schema_baseline', '1');

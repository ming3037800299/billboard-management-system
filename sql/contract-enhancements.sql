-- ============================================================
-- 合同增强迁移脚本（可重复执行）
--   1. contract.verify_code：公开验真码
--   2. contract_template.version：同名模板版本号
--   适用：已部署的旧数据库；全新数据库执行 sql/init.sql 即包含。
--   执行：mysql -u root -p --default-character-set=utf8mb4 < sql/contract-enhancements.sql
-- ============================================================

USE jqgg_glm53;

-- 合同验真码列
SET @verify_col := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'contract' AND COLUMN_NAME = 'verify_code'
);
SET @ddl := IF(@verify_col = 0,
    'ALTER TABLE contract ADD COLUMN verify_code VARCHAR(32) NULL COMMENT ''合同验真码（公开验真页使用）'' AFTER contract_no',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 历史合同补验真码
UPDATE contract
SET verify_code = UPPER(SUBSTRING(REPLACE(UUID(), '-', ''), 1, 12))
WHERE verify_code IS NULL OR verify_code = '';

-- 验真码唯一索引
SET @verify_idx := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'contract' AND INDEX_NAME = 'uk_contract_verify'
);
SET @ddl_idx := IF(@verify_idx = 0,
    'ALTER TABLE contract ADD UNIQUE KEY uk_contract_verify (verify_code)',
    'SELECT 1');
PREPARE stmt_idx FROM @ddl_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;

-- 模板版本号列
SET @version_col := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'contract_template' AND COLUMN_NAME = 'version'
);
SET @ddl_version := IF(@version_col = 0,
    'ALTER TABLE contract_template ADD COLUMN version INT NOT NULL DEFAULT 1 COMMENT ''同名模板版本号（新上传递增）'' AFTER name',
    'SELECT 1');
PREPARE stmt_version FROM @ddl_version;
EXECUTE stmt_version;
DEALLOCATE PREPARE stmt_version;

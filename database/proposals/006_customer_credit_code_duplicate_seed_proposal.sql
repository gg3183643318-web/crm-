-- Optional CRM demo seed proposal: add one unified social credit code sample.
-- DO NOT EXECUTE WITHOUT PROJECT MANAGER / USER APPROVAL.
--
-- This file is intentionally placed under database/proposals, not database/init,
-- so Docker MySQL will not run it automatically when creating a new volume.
--
-- Purpose:
-- The duplicate-check API supports crm_customer.unified_social_credit_code,
-- and the column already has a unique constraint. Current formal seed has zero
-- non-null credit-code values, so backend/QA cannot demonstrate a positive
-- credit-code duplicate hit. This proposal adds one demo value to customer 3.
--
-- Proposed demo customer:
--   customer id: 3
--   customer name: 中心城水厂
--   proposed unified_social_credit_code: 91440300MA5DEMO003
--
-- Review required before execution:
-- 1. Confirm customer 3 should be used for credit-code duplicate smoke/demo.
-- 2. Confirm 91440300MA5DEMO003 is acceptable as a clearly fake demo code.
-- 3. Confirm this code will not conflict with real business/import data.
-- 4. Confirm the rollback should restore the original value to NULL.

USE crm;

START TRANSACTION;

-- Pre-checks expected before execution:
-- SELECT id, customer_name, unified_social_credit_code
-- FROM crm_customer
-- WHERE id = 3;
--
-- SELECT COUNT(*) AS proposed_code_exists
-- FROM crm_customer
-- WHERE unified_social_credit_code = '91440300MA5DEMO003';

UPDATE crm_customer
SET
  unified_social_credit_code = '91440300MA5DEMO003',
  updated_by = 3,
  updated_time = NOW()
WHERE id = 3
  AND unified_social_credit_code IS NULL
  AND NOT EXISTS (
    SELECT 1
    FROM (
      SELECT id
      FROM crm_customer
      WHERE unified_social_credit_code = '91440300MA5DEMO003'
    ) existing_credit_code
  );

-- Review query after execution:
-- SELECT
--   id,
--   customer_name AS customerName,
--   customer_short_name AS customerShortName,
--   parent_customer_id AS parentCustomerId,
--   unified_social_credit_code AS unifiedSocialCreditCode,
--   status
-- FROM crm_customer
-- WHERE unified_social_credit_code = '91440300MA5DEMO003';
--
-- Suggested positive duplicate-check API smoke after execution:
-- POST /api/customers/duplicate-check
-- {
--   "unifiedSocialCreditCode": "91440300MA5DEMO003"
-- }
--
-- Expected response shape:
-- - hasStrongDuplicate = true
-- - matches contains customerId = 3
-- - matchType = CREDIT_CODE
-- - duplicateLevel = STRONG

COMMIT;

-- Rollback SQL if this optional demo seed is later rejected:
-- UPDATE crm_customer
-- SET
--   unified_social_credit_code = NULL,
--   updated_by = 3,
--   updated_time = NOW()
-- WHERE id = 3
--   AND unified_social_credit_code = '91440300MA5DEMO003';

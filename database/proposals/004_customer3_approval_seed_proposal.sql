-- Optional CRM demo seed proposal: add one approval sample for customer 3.
-- DO NOT EXECUTE WITHOUT PROJECT MANAGER / USER APPROVAL.
--
-- This file is intentionally placed under database/proposals, not database/init,
-- so Docker MySQL will not run it automatically when creating a new volume.
--
-- Purpose:
-- Customer 3 is often the default selected customer in frontend smoke flows.
-- The formal MySQL seed currently has approval rows for customers 5, 6, and 8,
-- but no approval row for customer 3. If product/PM wants the default customer 3
-- approval tab to show demo data, this proposal adds one customer-level approval.
--
-- Scope:
-- - Uses existing table crm_approval_request only.
-- - Uses existing sys_user seed rows:
--   applicant_user_id = 3 -> 侯志刚
--   approver_user_id  = 2 -> 销售主管
-- - Does not add users, customers, or schema changes.
--
-- Review required before execution:
-- 1. Confirm customer 3 should show one approval sample in frontend smoke/demo.
-- 2. Confirm approval id 504 is acceptable for this optional seed.
-- 3. Confirm the sample status should be 待审批 rather than 已通过.

USE crm;

START TRANSACTION;

INSERT INTO crm_approval_request (
  id,
  approval_type,
  target_type,
  target_id,
  applicant_user_id,
  approver_user_id,
  status,
  apply_reason,
  approve_comment,
  before_owner_user_id,
  after_owner_user_id,
  before_status,
  after_status,
  created_time,
  approved_time
) VALUES (
  504,
  '客户跟进计划审批',
  '客户',
  3,
  3,
  2,
  '待审批',
  '中心城水厂改造项目需要补充现场设备参数和预算范围，申请主管确认下一阶段跟进计划。',
  NULL,
  3,
  3,
  '正常',
  '正常',
  '2026-06-22 15:30:00',
  NULL
)
ON DUPLICATE KEY UPDATE
  approval_type = VALUES(approval_type),
  target_type = VALUES(target_type),
  target_id = VALUES(target_id),
  applicant_user_id = VALUES(applicant_user_id),
  approver_user_id = VALUES(approver_user_id),
  status = VALUES(status),
  apply_reason = VALUES(apply_reason),
  approve_comment = VALUES(approve_comment),
  before_owner_user_id = VALUES(before_owner_user_id),
  after_owner_user_id = VALUES(after_owner_user_id),
  before_status = VALUES(before_status),
  after_status = VALUES(after_status),
  created_time = VALUES(created_time),
  approved_time = VALUES(approved_time);

-- Suggested review query after execution:
-- SELECT
--   ar.id,
--   ar.approval_type AS approvalType,
--   ar.target_type AS targetType,
--   ar.target_id AS targetId,
--   ar.apply_reason AS reason,
--   ar.status,
--   DATE_FORMAT(ar.created_time, '%Y-%m-%d %H:%i') AS applyTime,
--   applicant.display_name AS applicantName,
--   approver.display_name AS approverName,
--   ar.approve_comment AS remark
-- FROM crm_approval_request ar
-- LEFT JOIN sys_user applicant ON applicant.id = ar.applicant_user_id
-- LEFT JOIN sys_user approver ON approver.id = ar.approver_user_id
-- WHERE ar.target_type = '客户'
--   AND ar.target_id = 3
-- ORDER BY ar.created_time DESC, ar.id DESC;

COMMIT;

-- Rollback SQL if this optional demo seed is later rejected:
-- DELETE FROM crm_approval_request
-- WHERE id = 504
--   AND target_type = '客户'
--   AND target_id = 3;

USE crm;

SHOW VARIABLES WHERE Variable_name IN (
  'character_set_client',
  'character_set_connection',
  'character_set_results',
  'character_set_database',
  'character_set_server',
  'collation_connection',
  'collation_database',
  'collation_server'
);

SELECT
  HEX('客户') AS literal_customer_hex,
  HEX(_utf8mb4'客户') AS utf8mb4_literal_customer_hex;

SELECT
  c.id,
  c.customer_name,
  HEX(c.customer_name) AS customer_name_hex,
  c.customer_short_name,
  c.customer_type,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')) AS customer_group_wechat,
  HEX(JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat'))) AS customer_group_wechat_hex
FROM crm_customer c
WHERE c.id IN (1, 2, 3, 7)
ORDER BY c.id;

SELECT
  ar.target_type,
  HEX(ar.target_type) AS stored_target_type_hex,
  COUNT(*) AS rows_count
FROM crm_approval_request ar
GROUP BY ar.target_type, HEX(ar.target_type)
ORDER BY stored_target_type_hex;

SELECT
  COUNT(*) AS approval_target_type_customer_count
FROM crm_approval_request
WHERE target_type = '客户';

SELECT
  ar.id,
  ar.approval_type,
  ar.target_type,
  ar.target_id,
  ar.status,
  applicant.display_name AS applicant_name,
  approver.display_name AS approver_name
FROM crm_approval_request ar
LEFT JOIN sys_user applicant ON applicant.id = ar.applicant_user_id
LEFT JOIN sys_user approver ON approver.id = ar.approver_user_id
WHERE ar.target_type = '客户'
ORDER BY ar.id;

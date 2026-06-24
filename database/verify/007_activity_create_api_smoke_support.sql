-- Activity create API smoke support / 活动新增写接口数据库验证支撑
-- Scope:
--   This file is a QA/backend manual verification template for:
--     POST /api/customers/{customerId}/activities
--   Default active SQL is read-only. It does not insert, update, or delete data.
--
-- Suggested test values:
--   customerId:       3
--   activityId:       900301
--   unique title:     QA活动新增接口事务验证-900301
--   contactIds:       101, 103
--   opportunityId:    201
--   creatorId:        3
--   activityType:     拜访
--
-- Java analogy:
--   Use this after ActivityService(@Transactional) calls
--   ActivityMapper.insertActivity + insertActivityContacts.

SET NAMES utf8mb4;

USE crm;

-- ---------------------------------------------------------------------------
-- 1. Pre-create read-only baseline / 执行接口前只读基线
-- ---------------------------------------------------------------------------

SELECT
  COUNT(*) AS activity_count,
  MAX(id) AS max_activity_id
FROM crm_activity_record
WHERE is_deleted = 0;

SELECT
  COUNT(*) AS activity_contact_rel_count
FROM crm_activity_contact_rel;

SELECT
  id,
  title,
  customer_id,
  opportunity_id,
  task_id,
  activity_type,
  activity_purpose,
  DATE_FORMAT(activity_time, '%Y-%m-%d %H:%i:%s') AS activity_time,
  DATE_FORMAT(next_follow_time, '%Y-%m-%d %H:%i:%s') AS next_follow_time,
  created_by
FROM crm_activity_record
WHERE customer_id = 3
  AND is_deleted = 0
ORDER BY activity_time DESC, id DESC;

SELECT
  c.id,
  c.customer_id,
  cu.customer_name,
  c.name,
  c.mobile,
  c.status
FROM crm_contact c
JOIN crm_customer cu ON cu.id = c.customer_id
WHERE c.id IN (101, 103)
ORDER BY c.id;

SELECT
  COUNT(*) AS valid_contact_count_for_customer_3
FROM crm_contact
WHERE id IN (101, 103)
  AND customer_id = 3
  AND status = '正常';

SELECT
  id,
  opportunity_name,
  customer_id,
  status
FROM crm_opportunity
WHERE id = 201;

SELECT
  id,
  username,
  display_name,
  status
FROM sys_user
WHERE id = 3;

SELECT
  item_value,
  item_label,
  sort_order
FROM sys_dict_item
WHERE dict_code = 'activity_type'
  AND enabled = 1
ORDER BY sort_order;

-- The following two checks should both return 0 before the backend test call.
-- 下列两项在后端测试接口调用前应都返回 0，用来证明测试样例尚未写入。
SELECT
  COUNT(*) AS test_activity_id_exists
FROM crm_activity_record
WHERE id = 900301;

SELECT
  COUNT(*) AS test_activity_title_exists
FROM crm_activity_record
WHERE title = 'QA活动新增接口事务验证-900301';

-- ---------------------------------------------------------------------------
-- 2. Suggested backend request sample / 后端接口建议请求样例
-- ---------------------------------------------------------------------------
-- POST /api/customers/3/activities
-- {
--   "contactIds": [101, 103],
--   "activityType": "拜访",
--   "activityPurpose": "跟进项目",
--   "activityTime": "2026-06-23 10:00:00",
--   "title": "QA活动新增接口事务验证-900301",
--   "content": "QA 验证活动新增主表和联系人关联事务写入。",
--   "customerFeedback": "客户反馈待后续确认。",
--   "followResult": "需再次跟进",
--   "nextFollowTime": "2026-06-30 09:00:00",
--   "opportunityId": 201,
--   "creatorId": 3
-- }
--
-- Expected Service behavior:
--   1) Validate customer 3 exists.
--   2) Validate contacts 101 and 103 both belong to customer 3.
--   3) Validate opportunity 201 belongs to customer 3.
--   4) Validate activityType = '拜访' exists in enabled activity_type dictionary.
--   5) Generate Long id 900301 or another test id through backend IdGenerator.
--   6) Insert crm_activity_record and crm_activity_contact_rel in one transaction.

-- ---------------------------------------------------------------------------
-- 3. Post-create review queries / 接口创建成功后复核查询
-- ---------------------------------------------------------------------------
-- These queries are read-only and safe to run before or after the API call.
-- Before creation they should return 0 rows; after creation they should show
-- the inserted main row and contact relations.

SELECT
  a.id,
  a.title,
  a.customer_id,
  c.customer_name,
  a.opportunity_id,
  o.opportunity_name,
  a.task_id,
  a.activity_type,
  a.activity_purpose,
  DATE_FORMAT(a.activity_time, '%Y-%m-%d %H:%i:%s') AS activity_time,
  a.content,
  a.customer_feedback,
  a.follow_result,
  DATE_FORMAT(a.next_follow_time, '%Y-%m-%d %H:%i:%s') AS next_follow_time,
  a.location_text,
  a.created_by AS creator_id,
  u.display_name AS creator_name,
  DATE_FORMAT(a.created_time, '%Y-%m-%d %H:%i:%s') AS created_time,
  a.is_deleted
FROM crm_activity_record a
JOIN crm_customer c ON c.id = a.customer_id
LEFT JOIN crm_opportunity o ON o.id = a.opportunity_id
LEFT JOIN sys_user u ON u.id = a.created_by
WHERE a.id = 900301
   OR a.title = 'QA活动新增接口事务验证-900301';

SELECT
  rel.activity_id,
  rel.contact_id,
  ct.customer_id AS contact_customer_id,
  ct.name AS contact_name,
  ct.mobile AS contact_mobile,
  ct.status AS contact_status
FROM crm_activity_contact_rel rel
JOIN crm_contact ct ON ct.id = rel.contact_id
WHERE rel.activity_id = 900301
ORDER BY rel.contact_id;

SELECT
  a.id,
  a.customer_id,
  COUNT(rel.contact_id) AS relation_count,
  GROUP_CONCAT(rel.contact_id ORDER BY rel.contact_id SEPARATOR ',') AS contact_ids
FROM crm_activity_record a
LEFT JOIN crm_activity_contact_rel rel ON rel.activity_id = a.id
WHERE a.id = 900301
GROUP BY a.id, a.customer_id;

-- ---------------------------------------------------------------------------
-- 4. Negative scenario hints / 异常场景验证提示
-- ---------------------------------------------------------------------------
-- Backend should reject each case below and leave both tables unchanged.
-- After each failed API call, rerun the test id/title count checks and the
-- post-create review queries above. They should still return 0 rows.

-- A) Contact not under customer:
--    POST /api/customers/3/activities with contactIds [106]
--    Contact 106 belongs to customer 7, so Service should return 400.
SELECT
  id,
  customer_id,
  name,
  status
FROM crm_contact
WHERE id = 106;

-- B) Opportunity not under customer:
--    POST /api/customers/3/activities with opportunityId 203
--    Opportunity 203 belongs to customer 8, so Service should return 400.
SELECT
  id,
  opportunity_name,
  customer_id,
  status
FROM crm_opportunity
WHERE id = 203;

-- C) Illegal activity type:
--    POST /api/customers/3/activities with activityType '短信'
--    '短信' is not an enabled activity_type dictionary item, so Service should
--    return 400.
SELECT
  COUNT(*) AS illegal_activity_type_count
FROM sys_dict_item
WHERE dict_code = 'activity_type'
  AND item_value = '短信'
  AND enabled = 1;

-- ---------------------------------------------------------------------------
-- 5. Cleanup template / 测试数据清理模板
-- ---------------------------------------------------------------------------
-- The cleanup SQL below is intentionally commented out. Execute it manually
-- only after the backend API has created the test row and QA wants to clean
-- the shared local DB.
--
-- Delete relation rows first, then the main activity row. This mirrors the
-- Mapper transaction boundary and avoids leaving dangling relations if a
-- future FK definition changes.
--
-- START TRANSACTION;
--
-- DELETE FROM crm_activity_contact_rel
-- WHERE activity_id = 900301;
--
-- DELETE FROM crm_activity_record
-- WHERE id = 900301
--   AND title = 'QA活动新增接口事务验证-900301'
--   AND customer_id = 3;
--
-- COMMIT;
--
-- Cleanup review:
-- SELECT COUNT(*) AS test_activity_id_exists
-- FROM crm_activity_record
-- WHERE id = 900301;
--
-- SELECT COUNT(*) AS test_activity_relation_exists
-- FROM crm_activity_contact_rel
-- WHERE activity_id = 900301;

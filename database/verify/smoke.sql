USE crm;

SELECT 'customers' AS metric, COUNT(*) AS value FROM crm_customer
UNION ALL
SELECT 'contacts', COUNT(*) FROM crm_contact
UNION ALL
SELECT 'activities', COUNT(*) FROM crm_activity_record
UNION ALL
SELECT 'opportunities', COUNT(*) FROM crm_opportunity
UNION ALL
SELECT 'tasks', COUNT(*) FROM crm_task
UNION ALL
SELECT 'approvals', COUNT(*) FROM crm_approval_request;

SELECT 'expected_customers' AS metric, 9 AS expected, COUNT(*) AS actual FROM crm_customer
UNION ALL
SELECT 'expected_contacts', 7, COUNT(*) FROM crm_contact
UNION ALL
SELECT 'expected_activities', 5, COUNT(*) FROM crm_activity_record
UNION ALL
SELECT 'expected_opportunities', 5, COUNT(*) FROM crm_opportunity
UNION ALL
SELECT 'expected_tasks', 3, COUNT(*) FROM crm_task
UNION ALL
SELECT 'expected_approvals', 3, COUNT(*) FROM crm_approval_request;

SELECT
  c.id,
  c.customer_name,
  c.customer_short_name,
  c.customer_type,
  parent.customer_name AS parent_customer_name,
  owner.display_name AS owner_name,
  c.wechat_info,
  c.status,
  c.last_follow_time,
  c.next_follow_time
FROM crm_customer c
LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
ORDER BY c.id;

SELECT
  a.id AS activity_id,
  a.title,
  a.activity_type,
  GROUP_CONCAT(ct.name ORDER BY ct.id SEPARATOR '、') AS contacts
FROM crm_activity_record a
LEFT JOIN crm_activity_contact_rel rel ON rel.activity_id = a.id
LEFT JOIN crm_contact ct ON ct.id = rel.contact_id
GROUP BY a.id, a.title, a.activity_type
ORDER BY a.id;

SELECT
  ct.id,
  ct.name,
  ct.wechat,
  ct.influence_level
FROM crm_contact ct
WHERE ct.id IN (101, 103, 107)
ORDER BY ct.id;

SELECT
  o.id,
  o.opportunity_name,
  o.next_action
FROM crm_opportunity o
WHERE o.id IN (201, 203, 205)
ORDER BY o.id;

SELECT
  t.id,
  t.task_title,
  t.priority,
  t.next_action
FROM crm_task t
WHERE t.id IN (401, 402, 403)
ORDER BY t.id;

SELECT
  c.id,
  c.customer_name,
  c.customer_type,
  c.parent_customer_id,
  owner.display_name AS owner_name,
  COUNT(DISTINCT ct.id) AS contact_count,
  COUNT(DISTINCT ar.id) AS activity_count,
  COUNT(DISTINCT op.id) AS opportunity_count,
  COUNT(DISTINCT tk.id) AS task_count,
  COUNT(DISTINCT ap.id) AS approval_count,
  COUNT(DISTINCT pp.id) AS public_pool_count,
  CASE
    WHEN COUNT(DISTINCT ct.id) > 0
      OR COUNT(DISTINCT ar.id) > 0
      OR COUNT(DISTINCT op.id) > 0
      OR COUNT(DISTINCT tk.id) > 0
      OR COUNT(DISTINCT ap.id) > 0
      OR COUNT(DISTINCT pp.id) > 0
    THEN 'CUSTOMER' ELSE 'ORGANIZATION'
  END AS expected_node_type
FROM crm_customer c
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
LEFT JOIN crm_contact ct ON ct.customer_id = c.id AND ct.status <> '无效'
LEFT JOIN crm_activity_record ar ON ar.customer_id = c.id AND ar.is_deleted = 0
LEFT JOIN crm_opportunity op ON op.customer_id = c.id
LEFT JOIN crm_task tk ON tk.customer_id = c.id
LEFT JOIN crm_approval_request ap ON ap.target_type = '客户' AND ap.target_id = c.id
LEFT JOIN crm_public_pool_record pp ON pp.customer_id = c.id AND pp.exit_time IS NULL
WHERE c.id = 9
GROUP BY c.id, c.customer_name, c.customer_type, c.parent_customer_id, owner.display_name;

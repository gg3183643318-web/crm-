USE crm;

-- SMOKE-078 / SMOKE-079 support:
-- Customer 9 is intentionally a pure organization node.
-- It should appear in the customer tree, but it must not be counted as a real sales customer.

SELECT
  c.id,
  c.customer_name,
  c.customer_type,
  c.parent_customer_id,
  parent.customer_name AS parent_customer_name,
  owner.display_name AS owner_name,
  c.status,
  c.is_public_visible
FROM crm_customer c
LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
WHERE c.id = 9;

SELECT
  c.id,
  c.customer_name,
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
  END AS expected_node_type,
  CASE
    WHEN COUNT(DISTINCT ct.id) > 0
      OR COUNT(DISTINCT ar.id) > 0
      OR COUNT(DISTINCT op.id) > 0
      OR COUNT(DISTINCT tk.id) > 0
      OR COUNT(DISTINCT ap.id) > 0
      OR COUNT(DISTINCT pp.id) > 0
    THEN 1 ELSE 0
  END AS expected_is_real_customer
FROM crm_customer c
LEFT JOIN crm_contact ct ON ct.customer_id = c.id AND ct.status <> '无效'
LEFT JOIN crm_activity_record ar ON ar.customer_id = c.id AND ar.is_deleted = 0
LEFT JOIN crm_opportunity op ON op.customer_id = c.id
LEFT JOIN crm_task tk ON tk.customer_id = c.id
LEFT JOIN crm_approval_request ap ON ap.target_type = '客户' AND ap.target_id = c.id
LEFT JOIN crm_public_pool_record pp ON pp.customer_id = c.id AND pp.exit_time IS NULL
WHERE c.id = 9
GROUP BY c.id, c.customer_name;

-- Optional rollback for local/dev only:
-- DELETE FROM crm_customer WHERE id = 9 AND customer_name = '龙岗北区管理中心';

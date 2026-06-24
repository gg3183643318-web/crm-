-- CRM seed expansion proposal.
-- DO NOT EXECUTE WITHOUT PROJECT MANAGER APPROVAL.
-- This file is intentionally placed under database/proposals, not database/init,
-- so Docker MySQL will not run it automatically.
--
-- Goal:
-- Align current database seed rows with the richer frontend mock data in
-- crm-web/src/domain/demoData.ts, using only existing schema columns.
--
-- Not mapped on purpose:
-- - Contact.wechat: no crm_contact.wechat column yet.
-- - Contact.influenceLevel: no crm_contact.influence_level column yet.
-- - Opportunity.nextAction: no crm_opportunity.next_action column yet.
-- - TaskItem.priority: frontend uses 高/中/低, while current DB docs/seed use 普通/重要/紧急.
--
-- Review required before execution:
-- 1. Confirm adding sys_user id=5 李敏.
-- 2. Confirm whether customer created_time values should match frontend mock dates.
-- 3. Confirm task priority dictionary mapping.
-- 4. Confirm unsupported fields should remain omitted until schema decision.

USE crm;

START TRANSACTION;

-- 1. Required user for frontend mock owner/creator/executor/applicant values.
INSERT INTO sys_user (id, username, display_name, role_name, department_name, status, created_time) VALUES
  (5, 'li_min', '李敏', '销售员', '销售部', '正常', '2026-06-01 09:00:00')
ON DUPLICATE KEY UPDATE
  username = VALUES(username),
  display_name = VALUES(display_name),
  role_name = VALUES(role_name),
  department_name = VALUES(department_name),
  status = VALUES(status);

-- 2. Existing customer seed alignment with frontend mock stable fields.
INSERT INTO crm_customer (
  id, customer_name, customer_short_name, customer_type, parent_customer_id, phone,
  industry, province, city, district, address, customer_level, customer_source,
  owner_user_id, status, is_public_visible, last_follow_time, next_follow_time,
  remark, created_by, created_time
) VALUES
  (1, '龙岗水务集团', '龙岗水务', '集团', NULL, NULL, '水务/环保', '广东省', '深圳市', NULL, NULL, 'A(重点客户)', 'Excel导入', 3, '正常', 1, '2026-06-07 21:49:00', '2026-06-30 09:00:00', NULL, 3, '2026-05-06 09:18:00'),
  (2, '龙城水务', '龙城', '水司', 1, NULL, '水务/环保', NULL, '深圳市', NULL, NULL, 'A(重点客户)', 'Excel导入', 3, '正常', 1, '2026-06-12 10:30:00', '2026-06-26 18:00:00', NULL, 3, '2026-05-06 09:21:00'),
  (3, '中心城水厂', '中心城', '水厂', 2, '13972716789', NULL, '广东省', '深圳市', '龙岗区', '深圳市龙岗区中心城水厂', 'B(普通客户)', 'Excel导入', 3, '正常', 1, '2026-06-12 10:30:00', '2026-06-30 09:00:00', '从集团关系表导入，联系人较完整，已有改造机会。', 3, '2026-05-06 09:24:00'),
  (4, '獭湖水厂', NULL, '水厂', 2, NULL, NULL, NULL, NULL, NULL, NULL, 'C(潜在客户)', 'Excel导入', 3, '正常', 1, '2026-06-05 14:20:00', '2026-07-02 10:00:00', NULL, 3, '2026-05-06 09:28:00'),
  (5, '横岗水司', NULL, '水司', 1, NULL, NULL, NULL, NULL, NULL, NULL, 'B(普通客户)', 'Excel导入', NULL, '公海', 1, '2026-05-11 17:29:00', NULL, '原负责人离职后进入公海，主管待分配。', 3, '2026-05-06 09:31:00'),
  (6, '荷坳水厂', NULL, '水厂', 5, NULL, NULL, NULL, NULL, NULL, NULL, 'B(普通客户)', '离职继承', NULL, '待分配', 1, '2026-05-11 17:29:00', NULL, NULL, 3, '2026-05-06 09:35:00'),
  (7, '武汉某水务公司', '武汉水务', '公司', NULL, NULL, '水务/环保', '湖北省', '武汉市', NULL, NULL, 'B(普通客户)', '销售自拓', 4, '正常', 1, '2026-06-18 16:10:00', '2026-07-01 09:30:00', '销售拜访运营部王主任，先维护关系，暂未形成明确项目。', 4, '2026-06-18 16:30:00'),
  (8, '华中环保设备咨询客户', '华中咨询', '公司', NULL, '027-88112233', '环保工程', '湖北省', '武汉市', NULL, NULL, 'C(潜在客户)', '外部咨询', 5, '待接收', 1, '2026-06-20 11:20:00', '2026-06-24 10:00:00', '客户主动来电询问设备方案，待销售确认需求有效性。', 5, '2026-06-20 11:25:00')
ON DUPLICATE KEY UPDATE
  customer_short_name = VALUES(customer_short_name),
  customer_type = VALUES(customer_type),
  parent_customer_id = VALUES(parent_customer_id),
  phone = VALUES(phone),
  industry = VALUES(industry),
  province = VALUES(province),
  city = VALUES(city),
  district = VALUES(district),
  address = VALUES(address),
  customer_level = VALUES(customer_level),
  customer_source = VALUES(customer_source),
  owner_user_id = VALUES(owner_user_id),
  status = VALUES(status),
  is_public_visible = VALUES(is_public_visible),
  last_follow_time = VALUES(last_follow_time),
  next_follow_time = VALUES(next_follow_time),
  remark = VALUES(remark),
  created_by = VALUES(created_by),
  created_time = VALUES(created_time);

-- 3. Contacts.
-- Omitted frontend fields:
-- - wechat: example contact 101 has xyl-water, but DB has no column.
-- - influenceLevel: no DB column; do not overload contact_role or remark.
INSERT INTO crm_contact (
  id, customer_id, name, mobile, phone, department_name, position,
  contact_role, is_primary, owner_user_id, status, created_by, created_time
) VALUES
  (101, 3, '徐耀琳', '13713917218', NULL, '管网部', '部长', '管网部部长', 0, 3, '正常', 3, '2026-06-01 10:00:00'),
  (102, 3, '许龙', '13590146030', NULL, '生产部', '部长', '生产部部长', 0, 3, '正常', 3, '2026-06-01 10:05:00'),
  (103, 3, '邓海波', '13691768203', NULL, NULL, '厂长', '厂长', 1, 3, '正常', 3, '2026-06-01 10:10:00'),
  (104, 4, '张祥社', '13682475169', NULL, NULL, '厂长', '厂长', 1, 3, '正常', 3, '2026-06-05 14:20:00'),
  (105, 6, '张庆红', '15816897218', NULL, NULL, '厂长', '厂长', 1, NULL, '正常', 3, '2026-05-11 17:29:00'),
  (106, 7, '王主任', '13800008888', NULL, '运营部', '主任', '运营负责人', 1, 4, '正常', 4, '2026-06-18 16:30:00'),
  (107, 8, '陈经理', '13900009999', NULL, '项目部', '经理', '需求联系人', 1, 5, '正常', 5, '2026-06-20 11:25:00')
ON DUPLICATE KEY UPDATE
  customer_id = VALUES(customer_id),
  name = VALUES(name),
  mobile = VALUES(mobile),
  phone = VALUES(phone),
  department_name = VALUES(department_name),
  position = VALUES(position),
  contact_role = VALUES(contact_role),
  is_primary = VALUES(is_primary),
  owner_user_id = VALUES(owner_user_id),
  status = VALUES(status),
  created_by = VALUES(created_by),
  created_time = VALUES(created_time);

-- 4. Opportunities.
-- Omitted frontend field:
-- - nextAction: no crm_opportunity.next_action column.
-- latestActivityTime should be derived from crm_activity_record.activity_time.
INSERT INTO crm_opportunity (
  id, opportunity_name, customer_id, owner_user_id, amount,
  expected_close_date, stage, win_rate, forecast_amount, status,
  opportunity_source, created_by, created_time
) VALUES
  (201, '中心城水厂加药系统改造项目', 3, 3, 350000.00, '2026-12-31', '初步接洽 10%', 10.00, 35000.00, '进行中', '客户维护产生', 3, '2026-06-07 22:10:00'),
  (202, '獭湖水厂节能改造预研', 4, 3, 180000.00, '2026-10-15', '需求确定', 30.00, 54000.00, '进行中', '客户维护产生', 3, '2026-06-05 14:30:00'),
  (203, '外部咨询设备方案报价', 8, 5, 260000.00, '2026-08-30', '方案/报价', 60.00, 156000.00, '进行中', '外部咨询', 5, '2026-06-20 11:40:00'),
  (204, '集团年度框架合作谈判', 1, 2, 960000.00, '2026-09-30', '谈判审核', 80.00, 768000.00, '进行中', '领导分配', 2, '2026-06-19 15:20:00'),
  (205, '龙城水务备品备件采购', 2, 3, 92000.00, '2026-06-28', '赢单', 100.00, 92000.00, '赢单', '客户维护产生', 3, '2026-06-21 17:10:00')
ON DUPLICATE KEY UPDATE
  opportunity_name = VALUES(opportunity_name),
  customer_id = VALUES(customer_id),
  owner_user_id = VALUES(owner_user_id),
  amount = VALUES(amount),
  expected_close_date = VALUES(expected_close_date),
  stage = VALUES(stage),
  win_rate = VALUES(win_rate),
  forecast_amount = VALUES(forecast_amount),
  status = VALUES(status),
  opportunity_source = VALUES(opportunity_source),
  created_by = VALUES(created_by),
  created_time = VALUES(created_time);

-- 5. Tasks.
-- Priority review note:
-- Frontend uses 高/中/低, but current DB docs/seed use 普通/重要/紧急.
-- This proposal maps:
--   高 -> 重要
--   中 -> 普通
-- No frontend 低 seed row exists in current demoData.ts.
INSERT INTO crm_task (
  id, task_title, task_type, customer_id, contact_id, opportunity_id,
  assigner_user_id, executor_user_id, priority, due_time,
  task_content, status, created_time
) VALUES
  (401, '本周补充中心城水厂改造需求', '补充资料', 3, NULL, 201, 1, 3, '重要', '2026-06-26 18:00:00', '确认预算范围、现场设备参数和决策链。', '进行中', '2026-06-22 09:00:00'),
  (402, '跟进武汉某水务公司潜在改造计划', '电话跟进', 7, 106, NULL, 2, 4, '普通', '2026-07-01 12:00:00', '询问王主任下半年是否有明确预算节点。', '待处理', '2026-06-22 09:30:00'),
  (403, '提交外部咨询客户初版报价', '方案报价', 8, 107, 203, 1, 5, '重要', '2026-06-24 10:00:00', '根据来电参数整理设备配置、报价和交付周期。', '逾期', '2026-06-22 09:45:00')
ON DUPLICATE KEY UPDATE
  task_title = VALUES(task_title),
  task_type = VALUES(task_type),
  customer_id = VALUES(customer_id),
  contact_id = VALUES(contact_id),
  opportunity_id = VALUES(opportunity_id),
  assigner_user_id = VALUES(assigner_user_id),
  executor_user_id = VALUES(executor_user_id),
  priority = VALUES(priority),
  due_time = VALUES(due_time),
  task_content = VALUES(task_content),
  status = VALUES(status),
  created_time = VALUES(created_time);

-- 6. Activities.
INSERT INTO crm_activity_record (
  id, title, customer_id, opportunity_id, task_id, activity_type,
  activity_purpose, activity_time, content, customer_feedback,
  follow_result, next_follow_time, created_by, created_time
) VALUES
  (301, '拜访中心城水厂，了解加药系统改造计划', 3, 201, NULL, '拜访', '搜索项目', '2026-06-07 21:49:00', '与管网部徐部长、邓厂长沟通，客户年内可能有加药系统改造需求，预算尚未最终确定。', '客户希望先看初步方案和同类案例。', '需再次跟进', '2026-06-30 09:00:00', 3, '2026-06-07 21:49:00'),
  (302, '电话确认生产部现有设备情况', 3, NULL, NULL, '电话', '维护关系', '2026-06-12 10:30:00', '许部长反馈现有设备运行稳定，但后续有节能改造方向。', NULL, '有意向', NULL, 4, '2026-06-12 10:30:00'),
  (303, '拜访武汉某水务公司运营部王主任', 7, NULL, NULL, '拜访', '维护关系', '2026-06-18 16:10:00', '客户当前没有明确采购项目，但提到下半年可能会评估节能设备方案。', '希望先保持联系，后续如有预算会通知。', '需再次跟进', '2026-07-01 09:30:00', 4, '2026-06-18 16:10:00'),
  (304, '接听外部咨询电话，确认设备方案需求', 8, 203, NULL, '来电', '跟进项目', '2026-06-20 11:20:00', '客户询问某设备选型和大致价格，已记录基本工况参数。', '希望两天内收到初步方案。', '已推进', '2026-06-24 10:00:00', 5, '2026-06-20 11:20:00'),
  (305, '集团年度框架合作内部沟通', 1, 204, NULL, '会议', '合同谈判', '2026-06-19 15:00:00', '销售主管与老板复盘框架合作条款，准备下一轮谈判底线。', '客户侧等待内部审批。', '需再次跟进', '2026-06-27 14:00:00', 2, '2026-06-19 15:00:00')
ON DUPLICATE KEY UPDATE
  title = VALUES(title),
  customer_id = VALUES(customer_id),
  opportunity_id = VALUES(opportunity_id),
  task_id = VALUES(task_id),
  activity_type = VALUES(activity_type),
  activity_purpose = VALUES(activity_purpose),
  activity_time = VALUES(activity_time),
  content = VALUES(content),
  customer_feedback = VALUES(customer_feedback),
  follow_result = VALUES(follow_result),
  next_follow_time = VALUES(next_follow_time),
  created_by = VALUES(created_by),
  created_time = VALUES(created_time);

-- 7. Activity-contact relations.
-- Activity 305 has contactIds: [] in frontend mock, so it intentionally has no relation row.
INSERT INTO crm_activity_contact_rel (activity_id, contact_id) VALUES
  (301, 101),
  (301, 103),
  (302, 102),
  (303, 106),
  (304, 107)
ON DUPLICATE KEY UPDATE
  contact_id = VALUES(contact_id);

-- 8. Approvals.
INSERT INTO crm_approval_request (
  id, approval_type, target_type, target_id, applicant_user_id,
  approver_user_id, status, apply_reason, approve_comment,
  before_owner_user_id, after_owner_user_id, before_status, after_status,
  created_time, approved_time
) VALUES
  (501, '领取公海客户', '客户', 5, 4, 2, '待审批', '近期与横岗水司有联系，申请领取继续跟进。', NULL, NULL, 4, '公海', '正常', '2026-06-21 09:12:00', NULL),
  (502, '离职客户分配', '客户', 6, 2, 1, '待审批', '原销售离职，申请将荷坳水厂分配给侯志刚继续维护。', NULL, NULL, 3, '待分配', '正常', '2026-06-21 11:40:00', NULL),
  (503, '接收咨询客户', '客户', 8, 5, 2, '已通过', '客户主动咨询设备方案，已确认联系人和需求。', NULL, NULL, 5, '待接收', '正常', '2026-06-20 13:00:00', '2026-06-20 14:00:00')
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

-- No COMMIT should be run by reviewers accidentally in a SQL editor.
-- If the project manager approves execution, replace the following ROLLBACK with COMMIT
-- in the approved migration/seed file.
ROLLBACK;

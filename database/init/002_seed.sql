SET NAMES utf8mb4;

USE crm;

INSERT INTO sys_user (id, username, display_name, role_name, department_name, status, created_time) VALUES
  (1, 'boss', '老板', '老板', '销售部', '正常', '2026-06-01 09:00:00'),
  (2, 'sales_manager', '销售主管', '销售主管', '销售部', '正常', '2026-06-01 09:00:00'),
  (3, 'hou_zhigang', '侯志刚', '销售员', '销售部', '正常', '2026-06-01 09:00:00'),
  (4, 'xiao_youbing', '肖又兵', '销售员', '销售部', '正常', '2026-06-01 09:00:00'),
  (5, 'li_min', '李敏', '销售员', '销售部', '正常', '2026-06-01 09:00:00')
ON DUPLICATE KEY UPDATE
  username = VALUES(username),
  display_name = VALUES(display_name),
  role_name = VALUES(role_name),
  department_name = VALUES(department_name),
  status = VALUES(status);

INSERT INTO crm_customer (
  id, customer_name, customer_short_name, customer_type, parent_customer_id,
  phone, wechat_info, industry, province, city, district, address,
  customer_level, customer_source, owner_user_id, status, is_public_visible,
  last_follow_time, next_follow_time, remark, created_by, created_time
) VALUES
  (
    1, '龙岗水务集团', '龙岗水务', '集团', NULL,
    NULL,
    JSON_OBJECT('enterpriseWechat', '龙岗水务企微', 'customerGroupWechat', '龙岗水务客户群', 'officialAccount', '龙岗水务公众号'),
    '水务/环保', '广东省', '深圳市', NULL, NULL,
    'A(重点客户)', 'Excel导入', 3, '正常', 1,
    '2026-06-07 21:49:00', '2026-06-30 09:00:00', NULL, 3, '2026-05-06 09:18:00'
  ),
  (
    2, '龙城水务', '龙城', '水司', 1,
    NULL,
    JSON_OBJECT('enterpriseWechat', '龙城水务企微', 'customerGroupWechat', '龙城水务客户群'),
    '水务/环保', NULL, '深圳市', NULL, NULL,
    'A(重点客户)', 'Excel导入', 3, '正常', 1,
    '2026-06-12 10:30:00', '2026-06-26 18:00:00', NULL, 3, '2026-05-06 09:21:00'
  ),
  (
    3, '中心城水厂', '中心城', '水厂', 2,
    '13972716789',
    JSON_OBJECT('companyWechat', 'center-water-office', 'enterpriseWechat', '中心城水厂企微', 'customerGroupWechat', '中心城项目群', 'officialAccount', '中心城水厂公众号'),
    NULL, '广东省', '深圳市', '龙岗区', '深圳市龙岗区中心城水厂',
    'B(普通客户)', 'Excel导入', 3, '正常', 1,
    '2026-06-12 10:30:00', '2026-06-30 09:00:00', '从集团关系表导入，联系人较完整，已有改造机会。', 3, '2026-05-06 09:24:00'
  ),
  (
    4, '獭湖水厂', NULL, '水厂', 2,
    NULL,
    JSON_OBJECT('companyWechat', 'tahu-water-office'),
    NULL, NULL, NULL, NULL, NULL,
    'C(潜在客户)', 'Excel导入', 3, '正常', 1,
    '2026-06-05 14:20:00', '2026-07-02 10:00:00', NULL, 3, '2026-05-06 09:28:00'
  ),
  (
    5, '横岗水司', NULL, '水司', 1,
    NULL,
    JSON_OBJECT('customerGroupWechat', '横岗水司客户群'),
    NULL, NULL, NULL, NULL, NULL,
    'B(普通客户)', 'Excel导入', NULL, '公海', 1,
    '2026-05-11 17:29:00', NULL, '原负责人离职后进入公海，主管待分配。', 3, '2026-05-06 09:31:00'
  ),
  (
    6, '荷坳水厂', NULL, '水厂', 5,
    NULL,
    JSON_OBJECT('companyWechat', 'heao-water-office'),
    NULL, NULL, NULL, NULL, NULL,
    'B(普通客户)', '离职继承', NULL, '待分配', 1,
    '2026-05-11 17:29:00', NULL, NULL, 3, '2026-05-06 09:35:00'
  ),
  (
    7, '武汉某水务公司', '武汉水务', '公司', NULL,
    NULL,
    JSON_OBJECT('enterpriseWechat', '武汉水务企微', 'customerGroupWechat', '武汉水务关系维护群'),
    '水务/环保', '湖北省', '武汉市', NULL, NULL,
    'B(普通客户)', '销售自拓', 4, '正常', 1,
    '2026-06-18 16:10:00', '2026-07-01 09:30:00', '销售拜访运营部王主任，先维护关系，暂未形成明确项目。', 4, '2026-06-18 16:30:00'
  ),
  (
    8, '华中环保设备咨询客户', '华中咨询', '公司', NULL,
    '027-88112233',
    JSON_OBJECT('companyWechat', 'huazhong-consult', 'customerGroupWechat', '华中咨询项目群'),
    '环保工程', '湖北省', '武汉市', NULL, NULL,
    'C(潜在客户)', '外部咨询', 5, '待接收', 1,
    '2026-06-20 11:20:00', '2026-06-24 10:00:00', '客户主动来电询问设备方案，待销售确认需求有效性。', 5, '2026-06-20 11:25:00'
  ),
  (
    9, '龙岗北区管理中心', '北区管理中心', '水司', 1,
    NULL,
    NULL,
    '水务/环保', '广东省', '深圳市', NULL, NULL,
    NULL, 'Excel导入', NULL, '正常', 1,
    NULL, NULL, 'QA纯组织节点：无联系人、活动、机会、任务、审批、公海记录，用于验证 ORGANIZATION 展示和统计排除。', 3, '2026-06-23 16:00:00'
  )
ON DUPLICATE KEY UPDATE
  customer_name = VALUES(customer_name),
  customer_short_name = VALUES(customer_short_name),
  customer_type = VALUES(customer_type),
  parent_customer_id = VALUES(parent_customer_id),
  phone = VALUES(phone),
  wechat_info = VALUES(wechat_info),
  industry = VALUES(industry),
  province = VALUES(province),
  city = VALUES(city),
  district = VALUES(district),
  address = VALUES(address),
  customer_level = VALUES(customer_level),
  customer_source = VALUES(customer_source),
  owner_user_id = VALUES(owner_user_id),
  status = VALUES(status),
  last_follow_time = VALUES(last_follow_time),
  next_follow_time = VALUES(next_follow_time),
  remark = VALUES(remark),
  created_by = VALUES(created_by),
  created_time = VALUES(created_time);

INSERT INTO crm_contact (
  id, customer_id, name, mobile, phone, wechat, department_name, position,
  contact_role, influence_level, is_primary, owner_user_id, status, created_by, created_time
) VALUES
  (101, 3, '徐耀琳', '13713917218', NULL, 'xyl-water', '管网部', '部长', '管网部部长', '影响人', 0, 3, '正常', 3, '2026-06-01 10:00:00'),
  (102, 3, '许龙', '13590146030', NULL, NULL, '生产部', '部长', '生产部部长', '使用人', 0, 3, '正常', 3, '2026-06-01 10:05:00'),
  (103, 3, '邓海波', '13691768203', NULL, NULL, NULL, '厂长', '厂长', '关键决策人', 1, 3, '正常', 3, '2026-06-01 10:10:00'),
  (104, 4, '张祥社', '13682475169', NULL, NULL, NULL, '厂长', '厂长', '关键决策人', 1, 3, '正常', 3, '2026-06-05 14:20:00'),
  (105, 6, '张庆红', '15816897218', NULL, NULL, NULL, '厂长', '厂长', '未知', 1, NULL, '正常', 3, '2026-05-11 17:29:00'),
  (106, 7, '王主任', '13800008888', NULL, NULL, '运营部', '主任', '运营负责人', '影响人', 1, 4, '正常', 4, '2026-06-18 16:30:00'),
  (107, 8, '陈经理', '13900009999', NULL, NULL, '项目部', '经理', '需求联系人', '信息提供人', 1, 5, '正常', 5, '2026-06-20 11:25:00')
ON DUPLICATE KEY UPDATE
  customer_id = VALUES(customer_id),
  name = VALUES(name),
  mobile = VALUES(mobile),
  phone = VALUES(phone),
  wechat = VALUES(wechat),
  department_name = VALUES(department_name),
  position = VALUES(position),
  contact_role = VALUES(contact_role),
  influence_level = VALUES(influence_level),
  is_primary = VALUES(is_primary),
  owner_user_id = VALUES(owner_user_id),
  status = VALUES(status),
  created_by = VALUES(created_by),
  created_time = VALUES(created_time);

INSERT INTO crm_opportunity (
  id, opportunity_name, customer_id, owner_user_id, amount,
  expected_close_date, stage, win_rate, forecast_amount, status,
  opportunity_source, next_action, created_by, created_time
) VALUES
  (201, '中心城水厂加药系统改造项目', 3, 3, 350000.00, '2026-12-31', '初步接洽 10%', 10.00, 35000.00, '进行中', '客户维护产生', '补充现场设备参数和预算范围', 3, '2026-06-07 22:10:00'),
  (202, '獭湖水厂节能改造预研', 4, 3, 180000.00, '2026-10-15', '需求确定', 30.00, 54000.00, '进行中', '客户维护产生', '确认是否纳入第三季度采购计划', 3, '2026-06-05 14:30:00'),
  (203, '外部咨询设备方案报价', 8, 5, 260000.00, '2026-08-30', '方案/报价', 60.00, 156000.00, '进行中', '外部咨询', '提交初版配置清单和报价', 5, '2026-06-20 11:40:00'),
  (204, '集团年度框架合作谈判', 1, 2, 960000.00, '2026-09-30', '谈判审核', 80.00, 768000.00, '进行中', '领导分配', '等待客户内部审批意见', 2, '2026-06-19 15:20:00'),
  (205, '龙城水务备品备件采购', 2, 3, 92000.00, '2026-06-28', '赢单', 100.00, 92000.00, '赢单', '客户维护产生', '合同归档并维护复购计划', 3, '2026-06-21 17:10:00')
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
  next_action = VALUES(next_action),
  created_by = VALUES(created_by),
  created_time = VALUES(created_time);

INSERT INTO crm_task (
  id, task_title, task_type, customer_id, contact_id, opportunity_id,
  assigner_user_id, executor_user_id, priority, due_time,
  task_content, next_action, status, created_time
) VALUES
  (401, '本周补充中心城水厂改造需求', '补充资料', 3, NULL, 201, 1, 3, '紧急', '2026-06-26 18:00:00', '确认预算范围、现场设备参数和决策链。', '补充预算范围和现场设备参数', '进行中', '2026-06-22 09:00:00'),
  (402, '跟进武汉某水务公司潜在改造计划', '电话跟进', 7, 106, NULL, 2, 4, '重要', '2026-07-01 12:00:00', '询问王主任下半年是否有明确预算节点。', '电话询问王主任下半年预算节点', '待处理', '2026-06-22 09:30:00'),
  (403, '提交外部咨询客户初版报价', '方案报价', 8, 107, 203, 1, 5, '紧急', '2026-06-24 10:00:00', '根据来电参数整理设备配置、报价和交付周期。', '整理设备配置、报价和交付周期', '逾期', '2026-06-22 09:45:00')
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
  next_action = VALUES(next_action),
  status = VALUES(status),
  created_time = VALUES(created_time);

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

INSERT INTO crm_activity_contact_rel (activity_id, contact_id) VALUES
  (301, 101),
  (301, 103),
  (302, 102),
  (303, 106),
  (304, 107)
ON DUPLICATE KEY UPDATE
  contact_id = VALUES(contact_id);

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

INSERT INTO crm_public_pool_record (
  customer_id, enter_reason, enter_time, enter_by, approval_id
) VALUES
  (5, 'Excel导入后暂未分配负责人', '2026-06-01 09:30:00', 2, 501);

INSERT INTO crm_customer_owner_change (
  customer_id, change_type, from_user_id, to_user_id, reason, approval_id, created_by, created_time
) VALUES
  (1, '创建归属', NULL, 3, 'Excel导入后默认分配给侯志刚', NULL, 3, '2026-05-06 09:18:00'),
  (2, '创建归属', NULL, 3, 'Excel导入后默认分配给侯志刚', NULL, 3, '2026-05-06 09:21:00'),
  (3, '创建归属', NULL, 3, 'Excel导入后默认分配给侯志刚', NULL, 3, '2026-05-06 09:24:00'),
  (4, '创建归属', NULL, 3, 'Excel导入后默认分配给侯志刚', NULL, 3, '2026-05-06 09:28:00'),
  (7, '创建归属', NULL, 4, '销售自拓创建客户', NULL, 4, '2026-06-18 16:30:00'),
  (8, '创建归属', NULL, 5, '外部咨询客户接入', 503, 5, '2026-06-20 14:00:00');

INSERT INTO sys_dict_type (dict_code, dict_name, remark) VALUES
  ('customer_type', '客户类型', '集团、水司、水厂等'),
  ('customer_source', '客户来源', 'Excel导入、销售自拓等'),
  ('customer_status', '客户状态', '正常、公海、待分配等'),
  ('contact_role', '联系人角色', '厂长、管网部部长等'),
  ('influence_level', '联系人影响力', '关键决策人、影响人、使用人、信息提供人、未知'),
  ('activity_type', '活动类型', '拜访、电话、微信、会议等'),
  ('activity_purpose', '活动目的', '维护关系、搜索项目等'),
  ('opportunity_stage', '销售机会阶段', '固定五阶段'),
  ('opportunity_status', '销售机会状态', '进行中、赢单、输单等'),
  ('task_status', '任务状态', '待处理、进行中等'),
  ('task_priority', '任务优先级', '紧急、重要、普通'),
  ('approval_status', '审批状态', '待审批、已通过等')
ON DUPLICATE KEY UPDATE
  dict_name = VALUES(dict_name),
  remark = VALUES(remark);

INSERT INTO sys_dict_item (dict_code, item_value, item_label, sort_order) VALUES
  ('customer_type', '集团', '集团', 10),
  ('customer_type', '水司', '水司', 20),
  ('customer_type', '水厂', '水厂', 30),
  ('customer_type', '公司', '公司', 40),
  ('customer_type', '政府单位', '政府单位', 50),
  ('customer_type', '其他', '其他', 60),
  ('customer_source', 'Excel导入', 'Excel导入', 10),
  ('customer_source', '销售自拓', '销售自拓', 20),
  ('customer_source', '外部咨询', '外部咨询', 30),
  ('customer_source', '公司分配', '公司分配', 40),
  ('customer_source', '公海领取', '公海领取', 50),
  ('customer_source', '离职继承', '离职继承', 60),
  ('customer_source', '其他', '其他', 70),
  ('customer_status', '正常', '正常', 10),
  ('customer_status', '待分配', '待分配', 20),
  ('customer_status', '待接收', '待接收', 30),
  ('customer_status', '公海', '公海', 40),
  ('customer_status', '流失', '流失', 50),
  ('customer_status', '废弃', '废弃', 60),
  ('contact_role', '管网部部长', '管网部部长', 10),
  ('contact_role', '生产部部长', '生产部部长', 20),
  ('contact_role', '厂长', '厂长', 30),
  ('contact_role', '总经理', '总经理', 40),
  ('contact_role', '采购负责人', '采购负责人', 50),
  ('contact_role', '技术负责人', '技术负责人', 60),
  ('contact_role', '运营负责人', '运营负责人', 70),
  ('contact_role', '项目负责人', '项目负责人', 80),
  ('contact_role', '需求联系人', '需求联系人', 85),
  ('contact_role', '其他', '其他', 90),
  ('influence_level', '关键决策人', '关键决策人', 10),
  ('influence_level', '影响人', '影响人', 20),
  ('influence_level', '使用人', '使用人', 30),
  ('influence_level', '信息提供人', '信息提供人', 40),
  ('influence_level', '未知', '未知', 50),
  ('activity_type', '拜访', '拜访', 10),
  ('activity_type', '电话', '电话', 20),
  ('activity_type', '微信', '微信', 30),
  ('activity_type', '会议', '会议', 40),
  ('activity_type', '来电', '来电', 50),
  ('activity_type', '其他', '其他', 60),
  ('activity_purpose', '维护关系', '维护关系', 10),
  ('activity_purpose', '搜索项目', '搜索项目', 20),
  ('activity_purpose', '跟进项目', '跟进项目', 30),
  ('activity_purpose', '方案报价', '方案报价', 40),
  ('activity_purpose', '合同谈判', '合同谈判', 50),
  ('activity_purpose', '其他', '其他', 60),
  ('opportunity_stage', '初步接洽 10%', '初步接洽 10%', 10),
  ('opportunity_stage', '需求确定', '需求确定', 20),
  ('opportunity_stage', '方案/报价', '方案/报价', 30),
  ('opportunity_stage', '谈判审核', '谈判审核', 40),
  ('opportunity_stage', '赢单', '赢单', 50),
  ('opportunity_status', '进行中', '进行中', 10),
  ('opportunity_status', '赢单', '赢单', 20),
  ('opportunity_status', '输单', '输单', 30),
  ('opportunity_status', '暂停', '暂停', 40),
  ('task_status', '待处理', '待处理', 10),
  ('task_status', '进行中', '进行中', 20),
  ('task_status', '已完成', '已完成', 30),
  ('task_status', '已取消', '已取消', 40),
  ('task_status', '逾期', '逾期', 50),
  ('task_priority', '紧急', '紧急', 10),
  ('task_priority', '重要', '重要', 20),
  ('task_priority', '普通', '普通', 30),
  ('approval_status', '待审批', '待审批', 10),
  ('approval_status', '已通过', '已通过', 20),
  ('approval_status', '已驳回', '已驳回', 30),
  ('approval_status', '已撤回', '已撤回', 40)
ON DUPLICATE KEY UPDATE
  item_label = VALUES(item_label),
  sort_order = VALUES(sort_order),
  enabled = VALUES(enabled);

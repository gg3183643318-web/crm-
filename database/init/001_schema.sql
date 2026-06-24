SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS crm
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE crm;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录用户名或系统内唯一账号',
  display_name VARCHAR(50) NOT NULL COMMENT '页面展示姓名',
  role_name VARCHAR(30) NOT NULL COMMENT '老板、销售主管、销售员等',
  department_name VARCHAR(100) NULL COMMENT '所属部门',
  status VARCHAR(30) NOT NULL DEFAULT '正常',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户基础表，一期用于客户负责人、活动创建人、审批人关联';

CREATE TABLE IF NOT EXISTS crm_customer (
  id BIGINT PRIMARY KEY,
  customer_name VARCHAR(200) NOT NULL COMMENT '客户名称',
  customer_short_name VARCHAR(100) NULL COMMENT '客户简称',
  customer_type VARCHAR(30) NOT NULL COMMENT '集团、水司、水厂、公司、政府单位、其他',
  parent_customer_id BIGINT NULL COMMENT '上级客户ID',
  unified_social_credit_code VARCHAR(50) NULL COMMENT '统一社会信用代码',
  phone VARCHAR(50) NULL COMMENT '公司电话或主要联系电话',
  website VARCHAR(200) NULL COMMENT '公司网址',
  wechat_info JSON NULL COMMENT '客户微信信息，存公司微信、企业微信、客户群、公众号等结构化信息',
  industry VARCHAR(50) NULL COMMENT '行业',
  province VARCHAR(50) NULL COMMENT '省',
  city VARCHAR(50) NULL COMMENT '市',
  district VARCHAR(50) NULL COMMENT '区县',
  address VARCHAR(300) NULL COMMENT '详细地址',
  customer_level VARCHAR(30) NULL COMMENT '客户级别',
  customer_source VARCHAR(30) NOT NULL COMMENT '客户来源',
  owner_user_id BIGINT NULL COMMENT '客户主负责人',
  owner_dept_id BIGINT NULL COMMENT '客户所属部门',
  status VARCHAR(30) NOT NULL COMMENT '正常、待分配、待接收、公海、流失、废弃',
  is_public_visible TINYINT(1) NOT NULL DEFAULT 1 COMMENT '一期默认全员可见',
  last_follow_time DATETIME NULL COMMENT '最近一次跟进时间',
  next_follow_time DATETIME NULL COMMENT '下次跟进时间',
  remark TEXT NULL COMMENT '备注',
  created_by BIGINT NOT NULL COMMENT '创建人',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_by BIGINT NULL COMMENT '修改人',
  updated_time DATETIME NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  CONSTRAINT fk_crm_customer_parent FOREIGN KEY (parent_customer_id) REFERENCES crm_customer(id),
  CONSTRAINT fk_crm_customer_owner FOREIGN KEY (owner_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_customer_created_by FOREIGN KEY (created_by) REFERENCES sys_user(id),
  CONSTRAINT uk_crm_customer_credit_code UNIQUE (unified_social_credit_code),
  CONSTRAINT uk_crm_customer_parent_name UNIQUE (parent_customer_id, customer_name),
  INDEX idx_crm_customer_parent (parent_customer_id),
  INDEX idx_crm_customer_owner (owner_user_id),
  INDEX idx_crm_customer_status (status),
  INDEX idx_crm_customer_name (customer_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户主表，支持集团/水司/水厂上下级关系';

CREATE TABLE IF NOT EXISTS crm_contact (
  id BIGINT PRIMARY KEY,
  customer_id BIGINT NOT NULL COMMENT '所属客户',
  name VARCHAR(50) NOT NULL COMMENT '姓名',
  mobile VARCHAR(30) NULL COMMENT '手机号',
  phone VARCHAR(50) NULL COMMENT '固定电话',
  wechat VARCHAR(100) NULL COMMENT '联系人微信号',
  department_name VARCHAR(100) NULL COMMENT '客户内部部门',
  position VARCHAR(100) NULL COMMENT '职务',
  contact_role VARCHAR(50) NULL COMMENT '联系人角色',
  influence_level VARCHAR(30) NULL COMMENT '联系人影响力：关键决策人、影响人、使用人、信息提供人、未知',
  gender VARCHAR(10) NULL COMMENT '男、女、未知',
  email VARCHAR(100) NULL COMMENT '邮箱',
  is_primary TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否主要联系人',
  owner_user_id BIGINT NULL COMMENT '联系人负责人',
  status VARCHAR(30) NOT NULL DEFAULT '正常' COMMENT '正常、离职、无效',
  remark TEXT NULL COMMENT '备注',
  created_by BIGINT NOT NULL COMMENT '创建人',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_by BIGINT NULL COMMENT '修改人',
  updated_time DATETIME NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  CONSTRAINT fk_crm_contact_customer FOREIGN KEY (customer_id) REFERENCES crm_customer(id),
  CONSTRAINT fk_crm_contact_owner FOREIGN KEY (owner_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_contact_created_by FOREIGN KEY (created_by) REFERENCES sys_user(id),
  CONSTRAINT uk_crm_contact_mobile UNIQUE (mobile),
  INDEX idx_crm_contact_customer (customer_id),
  INDEX idx_crm_contact_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='联系人表，一个客户可以有多个联系人';

CREATE TABLE IF NOT EXISTS crm_opportunity (
  id BIGINT PRIMARY KEY,
  opportunity_name VARCHAR(200) NOT NULL COMMENT '销售机会/项目名称',
  customer_id BIGINT NOT NULL COMMENT '所属客户',
  owner_user_id BIGINT NOT NULL COMMENT '机会负责人',
  amount DECIMAL(12,2) NULL COMMENT '预计销售金额',
  expected_close_date DATE NULL COMMENT '预计结单日期',
  stage VARCHAR(30) NOT NULL COMMENT '固定五阶段',
  win_rate DECIMAL(5,2) NOT NULL DEFAULT 0 COMMENT '赢率',
  forecast_amount DECIMAL(12,2) NULL COMMENT '预测金额',
  status VARCHAR(30) NOT NULL COMMENT '进行中、赢单、输单、暂停',
  opportunity_source VARCHAR(30) NULL COMMENT '机会来源',
  next_action VARCHAR(300) NULL COMMENT '下一步动作',
  project_budget DECIMAL(12,2) NULL COMMENT '客户预算',
  lose_reason VARCHAR(100) NULL COMMENT '输单原因',
  remark TEXT NULL COMMENT '备注',
  created_by BIGINT NOT NULL COMMENT '创建人',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_by BIGINT NULL COMMENT '修改人',
  updated_time DATETIME NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  CONSTRAINT fk_crm_opportunity_customer FOREIGN KEY (customer_id) REFERENCES crm_customer(id),
  CONSTRAINT fk_crm_opportunity_owner FOREIGN KEY (owner_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_opportunity_created_by FOREIGN KEY (created_by) REFERENCES sys_user(id),
  INDEX idx_crm_opportunity_customer (customer_id),
  INDEX idx_crm_opportunity_owner (owner_user_id),
  INDEX idx_crm_opportunity_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售机会表，客户产生具体项目后创建';

CREATE TABLE IF NOT EXISTS crm_task (
  id BIGINT PRIMARY KEY,
  task_title VARCHAR(200) NOT NULL COMMENT '任务标题',
  task_type VARCHAR(30) NOT NULL COMMENT '任务类型',
  customer_id BIGINT NOT NULL COMMENT '关联客户',
  contact_id BIGINT NULL COMMENT '关联联系人',
  opportunity_id BIGINT NULL COMMENT '关联销售机会',
  assigner_user_id BIGINT NOT NULL COMMENT '指派人',
  executor_user_id BIGINT NOT NULL COMMENT '执行人',
  priority VARCHAR(20) NULL COMMENT '普通、重要、紧急',
  due_time DATETIME NULL COMMENT '截止时间',
  task_content TEXT NULL COMMENT '任务说明',
  next_action VARCHAR(300) NULL COMMENT '下一步动作',
  status VARCHAR(30) NOT NULL COMMENT '待处理、进行中、已完成、已取消、逾期',
  finish_content TEXT NULL COMMENT '完成说明',
  related_activity_id BIGINT NULL COMMENT '完成后关联的活动记录',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  finished_time DATETIME NULL COMMENT '完成时间',
  CONSTRAINT fk_crm_task_customer FOREIGN KEY (customer_id) REFERENCES crm_customer(id),
  CONSTRAINT fk_crm_task_contact FOREIGN KEY (contact_id) REFERENCES crm_contact(id),
  CONSTRAINT fk_crm_task_opportunity FOREIGN KEY (opportunity_id) REFERENCES crm_opportunity(id),
  CONSTRAINT fk_crm_task_assigner FOREIGN KEY (assigner_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_task_executor FOREIGN KEY (executor_user_id) REFERENCES sys_user(id),
  INDEX idx_crm_task_customer (customer_id),
  INDEX idx_crm_task_executor (executor_user_id),
  INDEX idx_crm_task_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='任务指派表';

CREATE TABLE IF NOT EXISTS crm_activity_record (
  id BIGINT PRIMARY KEY,
  title VARCHAR(200) NOT NULL COMMENT '活动标题',
  customer_id BIGINT NOT NULL COMMENT '所属客户',
  opportunity_id BIGINT NULL COMMENT '关联销售机会',
  task_id BIGINT NULL COMMENT '关联任务',
  activity_type VARCHAR(30) NOT NULL COMMENT '拜访、电话、微信、会议、来电、其他',
  activity_purpose VARCHAR(50) NULL COMMENT '维护关系、搜索项目、跟进项目等',
  activity_time DATETIME NOT NULL COMMENT '实际发生时间',
  content TEXT NOT NULL COMMENT '沟通内容',
  customer_feedback TEXT NULL COMMENT '客户反馈',
  follow_result VARCHAR(30) NULL COMMENT '跟进结果',
  next_follow_time DATETIME NULL COMMENT '下次跟进时间',
  location_text VARCHAR(200) NULL COMMENT '位置文本，不做强制签到',
  created_by BIGINT NOT NULL COMMENT '发布人',
  owner_dept_id BIGINT NULL COMMENT '所属部门',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  updated_by BIGINT NULL COMMENT '修改人',
  updated_time DATETIME NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  CONSTRAINT fk_crm_activity_customer FOREIGN KEY (customer_id) REFERENCES crm_customer(id),
  CONSTRAINT fk_crm_activity_opportunity FOREIGN KEY (opportunity_id) REFERENCES crm_opportunity(id),
  CONSTRAINT fk_crm_activity_task FOREIGN KEY (task_id) REFERENCES crm_task(id),
  CONSTRAINT fk_crm_activity_created_by FOREIGN KEY (created_by) REFERENCES sys_user(id),
  INDEX idx_crm_activity_customer (customer_id),
  INDEX idx_crm_activity_opportunity (opportunity_id),
  INDEX idx_crm_activity_time (activity_time),
  INDEX idx_crm_activity_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='销售活动记录表';

ALTER TABLE crm_task
  ADD CONSTRAINT fk_crm_task_related_activity
  FOREIGN KEY (related_activity_id) REFERENCES crm_activity_record(id);

CREATE TABLE IF NOT EXISTS crm_activity_contact_rel (
  activity_id BIGINT NOT NULL COMMENT '活动记录ID',
  contact_id BIGINT NOT NULL COMMENT '联系人ID',
  PRIMARY KEY (activity_id, contact_id),
  CONSTRAINT fk_crm_activity_contact_activity FOREIGN KEY (activity_id) REFERENCES crm_activity_record(id) ON DELETE CASCADE,
  CONSTRAINT fk_crm_activity_contact_contact FOREIGN KEY (contact_id) REFERENCES crm_contact(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='活动记录与联系人关联表';

CREATE TABLE IF NOT EXISTS crm_activity_attachment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  activity_id BIGINT NOT NULL COMMENT '活动记录ID',
  file_name VARCHAR(200) NOT NULL COMMENT '文件名',
  file_url VARCHAR(500) NOT NULL COMMENT '文件地址',
  file_type VARCHAR(30) NOT NULL COMMENT '图片、文档、其他',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_crm_activity_attachment_activity FOREIGN KEY (activity_id) REFERENCES crm_activity_record(id) ON DELETE CASCADE,
  INDEX idx_crm_activity_attachment_activity (activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='活动记录附件表';

CREATE TABLE IF NOT EXISTS crm_approval_request (
  id BIGINT PRIMARY KEY,
  approval_type VARCHAR(50) NOT NULL COMMENT '领取公海客户、客户转移、退回公海、废弃客户、客户合并',
  target_type VARCHAR(30) NOT NULL COMMENT '客户、联系人、销售机会',
  target_id BIGINT NOT NULL COMMENT '审批目标ID',
  applicant_user_id BIGINT NOT NULL COMMENT '申请人',
  approver_user_id BIGINT NULL COMMENT '审批人',
  status VARCHAR(30) NOT NULL COMMENT '待审批、已通过、已驳回、已撤回',
  apply_reason TEXT NULL COMMENT '申请原因',
  approve_comment TEXT NULL COMMENT '审批意见',
  before_owner_user_id BIGINT NULL COMMENT '原负责人',
  after_owner_user_id BIGINT NULL COMMENT '新负责人',
  before_status VARCHAR(30) NULL COMMENT '原客户状态',
  after_status VARCHAR(30) NULL COMMENT '新客户状态',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  approved_time DATETIME NULL COMMENT '审批时间',
  CONSTRAINT fk_crm_approval_applicant FOREIGN KEY (applicant_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_approval_approver FOREIGN KEY (approver_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_approval_before_owner FOREIGN KEY (before_owner_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_approval_after_owner FOREIGN KEY (after_owner_user_id) REFERENCES sys_user(id),
  INDEX idx_crm_approval_target (target_type, target_id),
  INDEX idx_crm_approval_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='审批申请表';

CREATE TABLE IF NOT EXISTS crm_public_pool_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_id BIGINT NOT NULL COMMENT '客户ID',
  enter_reason VARCHAR(100) NOT NULL COMMENT '进入公海原因',
  enter_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '进入时间',
  enter_by BIGINT NOT NULL COMMENT '操作人',
  exit_time DATETIME NULL COMMENT '离开时间',
  exit_to_user_id BIGINT NULL COMMENT '领取或分配给谁',
  approval_id BIGINT NULL COMMENT '关联审批',
  CONSTRAINT fk_crm_public_pool_customer FOREIGN KEY (customer_id) REFERENCES crm_customer(id),
  CONSTRAINT fk_crm_public_pool_enter_by FOREIGN KEY (enter_by) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_public_pool_exit_to FOREIGN KEY (exit_to_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_public_pool_approval FOREIGN KEY (approval_id) REFERENCES crm_approval_request(id),
  INDEX idx_crm_public_pool_customer (customer_id),
  INDEX idx_crm_public_pool_exit_time (exit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户公海池流转记录';

CREATE TABLE IF NOT EXISTS crm_customer_owner_change (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  customer_id BIGINT NOT NULL COMMENT '客户ID',
  change_type VARCHAR(50) NOT NULL COMMENT '创建归属、主管分配、公海领取、客户转移、离职继承',
  from_user_id BIGINT NULL COMMENT '原负责人',
  to_user_id BIGINT NULL COMMENT '新负责人',
  reason TEXT NULL COMMENT '变更原因',
  approval_id BIGINT NULL COMMENT '关联审批',
  created_by BIGINT NOT NULL COMMENT '操作人',
  created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  CONSTRAINT fk_crm_owner_change_customer FOREIGN KEY (customer_id) REFERENCES crm_customer(id),
  CONSTRAINT fk_crm_owner_change_from_user FOREIGN KEY (from_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_owner_change_to_user FOREIGN KEY (to_user_id) REFERENCES sys_user(id),
  CONSTRAINT fk_crm_owner_change_approval FOREIGN KEY (approval_id) REFERENCES crm_approval_request(id),
  CONSTRAINT fk_crm_owner_change_created_by FOREIGN KEY (created_by) REFERENCES sys_user(id),
  INDEX idx_crm_owner_change_customer (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户归属变更记录';

CREATE TABLE IF NOT EXISTS sys_dict_type (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  dict_code VARCHAR(50) NOT NULL UNIQUE COMMENT '字典编码',
  dict_name VARCHAR(100) NOT NULL COMMENT '字典名称',
  remark VARCHAR(300) NULL COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='字典类型表';

CREATE TABLE IF NOT EXISTS sys_dict_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  dict_code VARCHAR(50) NOT NULL COMMENT '字典编码',
  item_value VARCHAR(100) NOT NULL COMMENT '字典值',
  item_label VARCHAR(100) NOT NULL COMMENT '展示文本',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  CONSTRAINT fk_sys_dict_item_type FOREIGN KEY (dict_code) REFERENCES sys_dict_type(dict_code),
  CONSTRAINT uk_sys_dict_item_value UNIQUE (dict_code, item_value),
  INDEX idx_sys_dict_item_code (dict_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='字典项表';

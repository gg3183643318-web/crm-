# Database PM Progress / 数据库详细进度

## 基本信息

- 最后更新时间：2026-06-23 16:56:38 CST
- 负责范围：MySQL Docker 环境、schema/seed、验证 SQL、数据库修复方案、Mapper/API 数据契约、数据库 proposal。
- 不负责范围：前端页面开发、后端 Controller/Service/Mapper 代码实现、QA 用例执行、生产部署决策。
- 当前运行方式：`crm-mysql` MySQL 8.4 容器，本机端口 `3307`，数据库 `crm`。
- 本轮任务：补最小纯组织节点 seed 支撑 QA SMOKE-078 / SMOKE-079。

## 当前整体状态

数据库主链路稳定，当前状态相当于 Java 后端里的 Mapper 数据源已经准备好：

```text
database/init/001_schema.sql
  -> database/init/002_seed.sql
  -> crm-mysql
  -> database/verify/smoke.sql
  -> docs/crm-database-api-mapping.md
```

核心表、seed、中文编码、smoke、Mapper SQL 契约已经覆盖客户工作台、联系人、活动、机会、任务、审批、公海池、客户查重、客户新增、活动新增和联系人一级模块。

## 已完成阶段

### 1. 本地 MySQL 环境

- 新增 `docker-compose.yml`，使用 MySQL 8.4。
- 暴露本机端口 `3307`。
- 新增 `.env.example`。
- 新增 `docs/crm-database-environment.md`。
- 应用账号 `crm_app` 可查询业务表。

### 2. 一期 schema 和 seed

已覆盖核心表：

- `sys_user`
- `crm_customer`
- `crm_contact`
- `crm_activity_record`
- `crm_activity_contact_rel`
- `crm_opportunity`
- `crm_task`
- `crm_approval_request`
- `crm_public_pool_record`
- `crm_customer_owner_change`
- `sys_dict_type`
- `sys_dict_item`

当前正式 seed 基线：

```text
customers      9
contacts       7
activities     5
opportunities  5
tasks          3
approvals      3
```

新增 QA 覆盖 seed：

- `9 龙岗北区管理中心`，`customer_type = 水司`，`parent_customer_id = 1`。
- 无 `owner_user_id`、无 `wechat_info`、无跟进时间。
- 不在联系人、活动、机会、任务、审批、公海记录中出现。
- 用途：验证 `ORGANIZATION` 正向展示和统计排除。

### 3. 一期字段补齐

- `crm_customer.wechat_info`：客户微信 JSON。
- `crm_contact.wechat`：联系人微信。
- `crm_contact.influence_level`：联系人影响力。
- `crm_opportunity.next_action`：机会下一步动作。
- `crm_task.next_action`：任务下一步动作。
- `crm_task.priority` 字典统一为 `紧急 / 重要 / 普通`。
- 活动记录仍使用 `next_follow_time`，不新增 `next_action`。

### 4. 中文编码修复与防回退

曾出现 MySQL 自动初始化导入中文双重编码风险。已完成：

- 新增 `database/verify/encoding_check.sql`。
- 新增 `docs/crm-database-encoding-remediation.md`。
- 备份并重建本地测试库。
- 使用显式 `--default-character-set=utf8mb4` 导入修复。
- 在 `001_schema.sql` 和 `002_seed.sql` 开头加入 `SET NAMES utf8mb4;`，防止未来新 volume 回退。
- 当前中文、`target_type='客户'`、HEX 和 smoke 均正常。

### 5. Mapper/API 数据契约

主要文档：`docs/crm-database-api-mapping.md`。

已覆盖：

- `GET /api/customers/tree`
- `GET /api/customers/{id}`
- `GET /api/customers/{id}/contacts`
- `GET /api/customers/{id}/activities`
- `GET /api/customers/{id}/opportunities`
- `GET /api/customers/{id}/tasks`
- `GET /api/customers/{id}/approvals`
- `GET /api/public-pool/customers`
- `POST /api/customers/duplicate-check`
- `POST /api/customers`
- `POST /api/customers/{customerId}/activities`
- `GET /api/contacts`
- 后续 `POST /api/contacts` 草案

这些契约主要写清楚表来源、JOIN、字段映射、DTO 建议、排序、校验、事务边界和 QA 清理方式。

### 6. 写接口支撑材料

- 活动新增契约：主表 `crm_activity_record` + 关联表 `crm_activity_contact_rel` 同事务。
- 活动 ID 策略：一期推荐后端应用侧 `IdGenerator`，禁止 `MAX(id)+1`。
- 活动新增 QA 模板：`database/verify/007_activity_create_api_smoke_support.sql`。
- 客户新增契约：一期只写 `crm_customer`，客户电话和联系人手机号分开。
- 联系人新增草案：一期写 `crm_contact`，所属客户应选择真实客户，主联系人唯一由 Service 控制。

### 7. 客户/组织节点分层

PM 最新口径已收紧：

```text
isRealCustomer=true
  = 有联系人
    OR 有活动
    OR 有机会
    OR 有任务
    OR 有审批
    OR 有公海记录
```

- `ownerUserId/ownerName` 只作为负责人/归属展示字段。
- `owner_user_id` 和 `crm_customer_owner_change` 不再参与真实客户判断。
- 当前 seed 下客户 `1-8` 仍均为 `CUSTOMER` 候选，因为每个都有直接业务互动证据。
- 客户 `9 龙岗北区管理中心` 是纯 `ORGANIZATION` 节点，业务证据计数全为 0。
- `龙岗水务集团` 是因为活动/机会，`龙城水务` 是因为机会，不是因为 owner。

### 8. Proposal 和未执行草案

已准备但未执行：

- `database/proposals/003_seed_expand_proposal.sql`
- `database/proposals/004_customer3_approval_seed_proposal.sql`
- `database/proposals/006_customer_credit_code_duplicate_seed_proposal.sql`

这些 proposal 都不在 `database/init`，不会被 Docker 自动执行。

### 9. SMOKE-078 / SMOKE-079 组织节点覆盖

- 正式 seed 已补 `crm_customer.id = 9`。
- 当前 dev MySQL 已同步该 seed。
- `database/verify/smoke.sql` 已更新 expected customer count 为 9，并追加 id=9 分类检查。
- 新增 `database/verify/008_organization_node_smoke.sql`，专门验证 id=9：
  - 树节点存在。
  - 业务证据计数全为 0。
  - `expected_node_type = ORGANIZATION`。
  - `expected_is_real_customer = 0`。
- 脚本末尾提供本地/dev rollback 注释 SQL。
- 当前可交 QA 复测 SMOKE-078 / SMOKE-079。

## 当前数据库信息

```text
container: crm-mysql
database: crm
host: 127.0.0.1
port: 3307
app username: crm_app
app password: crm_app_123456
root password: crm_root_123456
```

## 未完成事项

- 没有执行可选 seed proposal。
- 没有新增长期人工分类字段 `node_type/is_real_customer`。
- 没有补统一社会信用代码正式 seed 样例。
- 没有对联系人新增、客户新增、公海写操作准备完整写后清理 SQL 套件。
- 没有生产环境迁移脚本和发布流程。

## 风险与问题

### 风险 1：客户/组织分类仍是派生规则

- 问题：当前没有物理字段人工标记组织节点或真实客户。
- 可选方案：继续派生；新增 `node_type`；新增 `is_real_customer`。
- 推荐方案：一期继续派生，等真实业务数据或产品规则稳定后再评审字段。
- 不决策影响：部分有业务记录的上级组织会按规则计入真实客户。

### 风险 1.1：纯组织节点为 dev/test seed

- 问题：`9 龙岗北区管理中心` 是为 QA 覆盖补的本地/dev 演示节点。
- 可选方案：保留在 dev/test seed；上线前移除；后续按真实组织目录数据替换。
- 推荐方案：一期保留在 dev/test seed，用于 SMOKE-078 / SMOKE-079；生产数据策略另行决定。
- 不决策影响：不影响当前 QA 复测，但生产 seed 是否保留需要发布前确认。

### 风险 2：客户 3 审批为空

- 问题：当前审批 seed 在客户 `5/6/8`，客户 `3` 无审批。
- 可选方案：保持现状；执行已准备的客户 3 审批 proposal。
- 推荐方案：按 PM/演示需要决定，未批准前不执行。
- 不决策影响：客户 3 审批 tab 是空态。

### 风险 3：信用代码正向 seed 样例不足

- 问题：`crm_customer.unified_social_credit_code` 有字段和唯一约束，但正式 seed 非空数量为 0。
- 可选方案：保持现状；执行信用代码 demo proposal。
- 推荐方案：如果 QA/演示需要正向命中，再由 PM 批准 proposal。
- 不决策影响：查重接口可用，但缺少信用代码正向演示数据。

### 风险 4：写接口清理脚本覆盖还不完整

- 问题：目前活动新增有较完整的验证/清理模板，联系人新增和客户新增仍主要是契约说明。
- 可选方案：等接口完成后补；提前准备模板。
- 推荐方案：后端进入对应写接口前，由数据库线程补验证/回滚支撑 SQL。
- 不决策影响：联调后共享库清理成本增加。

## 需要用户或 PM 决策

- 是否执行客户 3 审批 seed proposal。
- 是否执行统一社会信用代码 demo seed proposal。
- 是否需要长期物理字段 `crm_customer.node_type` 或 `crm_customer.is_real_customer`。
- 下一批数据库支撑优先级：联系人写接口、客户写接口、公海写操作、权限/归属规则。
- 生产或准生产环境是否需要迁移脚本体系，而不是仅依赖 `database/init`。
- 生产 seed 是否保留 QA 纯组织节点；当前本地/dev 复测不需要用户决策。

## 最近验证结果

本轮 PM 文档整理时执行了只读验证：

- `docker compose ps`：`crm-mysql` healthy。
- `database/verify/smoke.sql`：通过。

当前 smoke 结果：

```text
customers      9 / expected 9
contacts       7 / expected 7
activities     5 / expected 5
opportunities  5 / expected 5
tasks          3 / expected 3
approvals      3 / expected 3
```

组织节点专项验证：

```text
customer 9: 龙岗北区管理中心
contact/activity/opportunity/task/approval/public_pool counts: 0
expected_node_type: ORGANIZATION
expected_is_real_customer: 0
```

中文显示正常，客户微信 JSON、联系人 `wechat/influence_level`、机会/任务 `next_action` 样例均可查。

## 对 PM 的管理建议

- 把数据库当前状态视为“本地集成库和只读/低风险写接口契约已稳定”。
- 下一阶段数据库线程适合继续做 Mapper SQL 支撑、写接口验证/回滚模板和 seed proposal 评审。
- 任何正式改表、正式补 seed、清空或重建 volume 的操作，仍应先有 PM/用户明确决策。
- 普通文档更新、只读 SQL 验证、proposal 草案和 smoke 检查可以直接执行。

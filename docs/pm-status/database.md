# Database PM Status / 数据库短状态

## 最后更新时间

2026-06-23 16:56:38 CST

## 当前状态

已补最小纯组织节点 seed 支撑 QA SMOKE-078 / SMOKE-079。当前本地 MySQL `crm-mysql` healthy，seed 已包含 `9 龙岗北区管理中心`，该节点无任何直接业务互动记录，预期分类为 `ORGANIZATION`。

## 当前目标

让 QA 可以复测纯组织节点展示和统计排除；本轮只补最小 seed、验证 SQL 和文档，不做 schema 变更。

## 总计划

1. 先保证本地 MySQL 环境、schema、seed 和 smoke 稳定。
2. 再按前后端联调节奏补 Mapper/API 数据契约。
3. 写接口前先准备验证/回滚 SQL 或 proposal。
4. 需要改表或补正式 seed 时，先文档评审，再执行。

## 已完成

- MySQL 8.4 Docker 环境、`.env.example`、数据库说明文档。
- CRM 一期核心表和 seed：客户、联系人、活动、机会、任务、审批、公海、归属变更、字典。
- QA 纯组织节点 seed：`9 龙岗北区管理中心`，挂在 `1 龙岗水务集团` 下，无联系人/活动/机会/任务/审批/公海记录。
- 一期字段：客户微信 JSON、联系人微信/影响力、机会/任务下一步动作、优先级统一。
- 中文编码修复和防回退：`SET NAMES utf8mb4;`、编码检查脚本、修复文档。
- Mapper/API 契约：客户树/详情、联系人、活动、机会、任务、审批、公海、查重、客户新增、活动新增、联系人一级模块。
- 可选 proposal：补 seed、客户 3 审批、统一社会信用代码样例。
- QA 支撑：活动新增验证/清理 SQL 模板。

## 未完成

- 未执行可选 seed proposal。
- 未正式新增 `node_type/is_real_customer` 等人工分类字段。
- 未补统一社会信用代码正式 seed 样例。
- 未做联系人新增/客户新增等写接口真实落库后的专项清理脚本扩展。

## 下一步

- 交给 QA 复测 SMOKE-078 / SMOKE-079：客户树应展示 `龙岗北区管理中心`，真实客户统计应排除它。
- 按 PM 优先级继续支撑联系人新增、客户新增、公海写操作或权限相关数据库契约。
- 若前后端联调发现字段缺口，先补文档/SQL 样例，再评估是否改表。
- 保持 `docs/pm-status/database.md` 和 `docs/pm-progress/database.md` 随任务更新。

## 风险与问题

- 客户/组织分类当前用派生规则；若产品要人工覆盖上级组织是否计入客户统计，需要评审字段 proposal。
- 当前 seed 里 `龙岗水务集团`、`龙城水务` 因活动/机会仍为真实客户候选，这是 seed 事实，不是 owner 导致。
- `9 龙岗北区管理中心` 是 dev/test seed，用于覆盖纯组织节点；如果生产 seed 不需要演示节点，发布前需区分环境数据策略。
- 客户 3 无审批 seed；审批样例在客户 `5/6/8`。
- 统一社会信用代码非空 seed 为 0，查重正向演示需要 proposal 批准。

## 需要用户决策

- 是否批准执行客户 3 审批 seed proposal。
- 是否批准补统一社会信用代码演示 seed。
- 是否需要长期人工字段 `crm_customer.node_type` 或 `is_real_customer`。
- 下一批数据库支撑优先级：联系人写接口、客户写接口、公海写操作、权限/归属规则。
- 本轮纯组织节点 dev/test seed 不需要用户决策；已可交 QA 复测。

## 验证结果

- `docker compose ps`：`crm-mysql` healthy。
- `database/verify/smoke.sql`：通过，9 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批。
- `database/verify/008_organization_node_smoke.sql`：通过，客户 `9` 业务证据计数全为 0，预期 `ORGANIZATION` / `isRealCustomer=0`。
- 中文显示正常，客户微信 JSON、联系人影响力、机会/任务 `next_action` 样例可查。
- 本轮未修改 schema；已补最小 dev/test seed 并同步当前本地库。

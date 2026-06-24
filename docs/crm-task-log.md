# CRM Task Log / CRM 任务记录

更新时间 / Last updated: 2026-06-23 17:00:40 CST

维护规则 / Maintenance rule:

- 中文：每完成一个任务后，先更新本文档，再进行最终汇报。
- English: After each task is completed, update this document before sending the final report.

---

## 中文版

### 本轮目标

本轮处理 QA SMOKE-078 / SMOKE-079 纯组织节点覆盖缺口，补最小 dev/test seed、专项验证 SQL 和 PM 文档，不做 schema 重大变更。

### 当前任务目标

按照现有前端 mock 数据和业务文档，先把 CRM 项目的数据库和本地运行环境搭起来，让后续 Spring Boot 后端可以直接接入 MySQL。

用 Java 后端类比：

```text
前端 mock 数据
  ↓
MySQL 表结构和初始化数据
  ↓
后续 CustomerMapper / ContactMapper / ActivityMapper 接入
```

阶段验收后的数据库建模方向：

```text
crm_customer
  ↓
组织层级节点 + 真实客户节点
  ↓
crm_contact / crm_activity_record / crm_opportunity 等业务记录
  ↓
是否计入销售客户、联系人列表、公海池、统计口径
```

### 已完成

| 状态 | 事项 | 说明 |
|---|---|---|
| 已完成 | 梳理现有项目状态 | 确认当前已有 `crm-web` 前端原型，后端 `crm-server` 暂未开始编码。 |
| 已完成 | 检查本机环境 | 确认 Docker、Docker Compose、Node、npm 可用；本机暂未安装 Java Runtime、Maven、mysql 客户端。 |
| 已完成 | 设计数据库落地范围 | 以客户、联系人、活动记录、销售机会、任务、审批、公海池、客户归属变更为一期核心表。 |
| 已完成 | 新增 Docker MySQL 环境 | 创建 `docker-compose.yml`，使用 MySQL 8.4，映射端口 `3307`。 |
| 已完成 | 新增数据库连接示例 | 创建 `.env.example`，记录数据库 host、port、用户名和密码。 |
| 已完成 | 新增建表脚本 | 创建 `database/init/001_schema.sql`，包含 CRM 核心表和字典表。 |
| 已完成 | 新增初始化数据脚本 | 创建 `database/init/002_seed.sql`，把现有前端 mock 数据落库。 |
| 已完成 | 新增数据库验收脚本 | 创建 `database/verify/smoke.sql`，用于检查数据数量、客户层级、活动联系人关联。 |
| 已完成 | 新增环境说明文档 | 创建 `docs/crm-database-environment.md`，说明数据库启动、连接、验证和后端接入方式。 |
| 已完成 | 启动并验证数据库 | `crm-mysql` 容器已启动，状态为 `healthy`。 |
| 已完成 | 验证应用账号 | 使用 `crm_app` 账号成功查询 `crm_customer`。 |
| 已完成 | 验证前端未受影响 | `npm test -- --run` 通过，`npm run build` 通过。 |
| 已完成 | 创建并维护双语任务记录文档 | 创建 `docs/crm-task-log.md`，后续每完成一个任务都更新中英文两版记录。 |
| 已完成 | 项目经理联络测试 | 收到来源线程 `019eee36-e9df-7081-a47b-6855fee7e131` 的联络测试，并确认本线程可响应。 |
| 已完成 | 数据库字段映射/接口支撑文档 | 创建 `docs/crm-database-api-mapping.md`，围绕客户树、客户详情、联系人、活动、机会、任务、审批、公海池整理表字段来源、关联关系、查询条件、排序建议、seed 覆盖、前端字段映射和后端 DTO 命名建议；当轮未修改 schema。 |
| 已完成 | Seed 数据差异分析与补 seed 建议 | 创建 `docs/crm-seed-gap-analysis.md`，对比前端 `demoData.ts` 与当时数据库 seed 的客户、联系人、活动、机会、任务、审批数量和关键字段差异；列出只补 seed 即可的数据、需要项目经理确认的字段，以及不建议立即改表的阶段性结论；当轮未修改 `001_schema.sql` 或 `002_seed.sql`。 |
| 已完成 | 补 seed SQL proposal 草案 | 创建 `database/proposals/003_seed_expand_proposal.sql`，仅使用现有表字段覆盖可无损映射的用户、客户、联系人、机会、任务、活动、审批；对 `wechat`、`influenceLevel`、`nextAction`、priority 字典差异使用 SQL 注释说明；proposal 不在 `database/init`，未执行，当前数据库数据未修改。 |
| 已完成 | 一期确认字段文档同步 | 更新 `docs/crm-database-api-mapping.md` 和 `docs/crm-seed-gap-analysis.md`，将 `wechat_info`、`wechat`、`influence_level`、`next_action`、priority 统一值从“待确认”改为“一期正式字段”，并说明活动记录本轮不增加 `next_action`。 |
| 已完成 | 一期确认字段正式落库 | 更新 `database/init/001_schema.sql`，新增 `crm_customer.wechat_info`、`crm_contact.wechat`、`crm_contact.influence_level`、`crm_opportunity.next_action`、`crm_task.next_action`；更新 priority 字典为 `紧急 / 重要 / 普通`。 |
| 已完成 | 前端 mock 对齐 seed | 更新 `database/init/002_seed.sql`，补齐用户、客户、联系人、活动、机会、任务、审批 seed，当前初始化数据对齐为 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批。 |
| 已完成 | 新增字段 smoke 验证 | 更新 `database/verify/smoke.sql`，验证新增字段样例值；已重建本地 MySQL volume 并执行通过。 |
| 已完成 | 后端 Mapper 查询支撑文档 | 更新 `docs/crm-database-api-mapping.md` 第 13 节，围绕客户树、客户详情、联系人列表、活动记录、销售机会 5 个只读接口补充 Mapper 方法建议、SQL、JOIN、排序、字段别名和 DTO 映射；本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | 任务/审批 Mapper 查询支撑文档 | 继续更新 `docs/crm-database-api-mapping.md` 第 13 节，补齐 `GET /api/customers/{id}/tasks` 和 `GET /api/customers/{id}/approvals` 的 Mapper 方法建议、SQL、JOIN、排序、字段别名和 DTO 映射；本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | Mapper SQL 可执行性样例验证 | 使用运行中的 `crm-mysql` 执行客户树、客户详情 `id=3`、客户详情 `id=7`、任务 `customer_id=3`、审批客户 `5/6/8` 样例 SQL，并在 `docs/crm-database-api-mapping.md` 新增 `13.12 SQL verification samples / SQL 样例验证`；本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | MySQL 中文编码与审批条件风险复核 | 使用只读 SQL 复核当前 `crm-mysql` 字符集、客户 `1/2/3/7` 中文字段、审批 `target_type = '客户'` 条件、smoke 输出和 schema/seed checksum；当前工作区 volume 仍存在中文双重编码风险，已追加到 `docs/crm-database-api-mapping.md` 13.12。 |
| 已完成 | 数据库中文编码根因定位与修复方案准备 | 新增 `database/verify/encoding_check.sql` 和 `docs/crm-database-encoding-remediation.md`，通过当前库只读复核、Docker entrypoint 隔离复现、显式 `--default-character-set=utf8mb4` 手工导入、`SET NAMES utf8mb4` 导入对照，定位根因为自动初始化导入会话未按 UTF-8 解释 SQL；本轮未修改正式 schema、seed 或当前运行数据。 |
| 已完成 | 数据库中文编码修复执行 | 经用户批准后备份当前坏库，执行 `docker compose down -v` 重建本地 MySQL 测试库，并用显式 `--default-character-set=utf8mb4` 手工导入 `001_schema.sql` 和 `002_seed.sql`；修复后中文、审批 `target_type='客户'`、HEX 和 smoke 验证均通过，正式 schema/seed 源文件未修改。 |
| 已完成 | 数据库自动初始化中文编码防回退 | 在 `database/init/001_schema.sql` 和 `database/init/002_seed.sql` 开头加入 `SET NAMES utf8mb4;`，让 Docker entrypoint 自动初始化新 volume 时也按 UTF-8 读取中文；使用隔离临时 MySQL 完成红/绿验证，本轮未清空或重建当前主库。 |
| 已完成 | 客户微信字段长期接口/数据库契约说明 | 更新 `docs/crm-database-api-mapping.md`，新增 `13.2.1 Long-term customer WeChat contract / 客户微信长期接口契约`，明确 `crm_customer.wechat_info` 推荐 JSON 键、后端 DTO 长期返回形态、字段优先级、客户 `1/2/3/7/8` seed 样例和 MySQL 查询方式；本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | 审批 MySQL 读取契约与 seed 对齐复核 | 更新 `docs/crm-database-api-mapping.md` 审批模块和 `13.10` Mapper 支撑段，明确 `GET /api/customers/{id}/approvals` 使用 `target_type='客户' AND target_id=#{customerId}`、DTO 字段、`created_time -> applyTime`、排序、空列表/404 边界，以及客户 `5/6/8` 审批样例；本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | 客户 3 审批 seed 可选 proposal | 新增 `database/proposals/004_customer3_approval_seed_proposal.sql`，作为可选演示 seed 提案，建议新增审批 `504` 到客户 `3`，申请人 `侯志刚(id=3)`、审批人 `销售主管(id=2)`、状态 `待审批`；proposal 不在 `database/init`，未执行，未修改正式 seed 或当前数据库数据。 |
| 已完成 | 客户查重接口/数据库支撑契约 | 更新 `docs/crm-database-api-mapping.md`，新增 `10.1 Customer Duplicate Check / 客户查重`，明确 `POST /api/customers/duplicate-check` 的请求/响应 DTO、名称+上级、联系人手机号、统一社会信用代码、客户简称弱匹配的 Mapper SQL、强/弱重复判定和只读验证样例；本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | 活动记录新增接口/数据库支撑契约 | 更新 `docs/crm-database-api-mapping.md`，新增 `6.1 Create Activity Record / 活动记录新增`，明确推荐 `POST /api/customers/{customerId}/activities`、请求/返回 DTO、`crm_activity_record` 主表写入、`crm_activity_contact_rel` 联系人关联写入、外键校验、事务边界、活动类型字典校验和 ID 生成风险；本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | 活动记录 ID 生成策略 proposal | 更新 `docs/crm-database-api-mapping.md` 的 `6.1.5.1 Activity ID generation strategy proposal / 活动 ID 生成策略 proposal`，对比应用侧 Long ID、数据库 `AUTO_INCREMENT`、数据库序列表三种方案，记录对 Mapper、测试、迁移、seed、批量导入和回滚的影响；一期推荐应用侧 `IdGenerator`，本轮未修改 schema、seed 或数据库数据。 |
| 已完成 | 统一社会信用代码查重演示 seed 可选 proposal | 新增 `database/proposals/006_customer_credit_code_duplicate_seed_proposal.sql`，作为可选演示 seed 提案，建议给客户 `3 中心城水厂` 补 `unified_social_credit_code = 91440300MA5DEMO003`，用于后端/QA 验证信用代码查重正向命中；proposal 不在 `database/init`，未执行，未修改正式 seed 或当前数据库数据。 |
| 已完成 | 活动新增写接口数据库验证/回滚支撑 | 新增 `database/verify/007_activity_create_api_smoke_support.sql`，作为 `POST /api/customers/{customerId}/activities` 的 QA 手工验证模板；默认可执行 SQL 均为只读 baseline/review query，cleanup SQL 和异常场景写接口说明均为注释；同步更新 `docs/crm-database-api-mapping.md` 6.1.8，本轮未修改 schema、seed 或当前数据库数据。 |
| 已完成 | 客户新增写接口/数据库支撑契约 | 更新 `docs/crm-database-api-mapping.md`，新增 `10.2 Customer Create / 客户新增`，明确推荐 `POST /api/customers`、请求 DTO、`crm_customer` 单表写入、字段校验、唯一约束、默认值、应用侧 `IdGenerator`、返回客户详情 DTO、QA 清理 SQL；PM 已决策一期客户电话与联系人手机号分开，首联系人后续另开接口。本轮未修改 schema、seed 或当前数据库数据。 |
| 已完成 | 联系人一级模块与客户/组织节点分层契约 | 更新 `docs/crm-database-api-mapping.md`，新增 `5.1 Global Contact List / 联系人一级列表`、`5.2 Create Contact Draft / 联系人新增草案`、`5.3 Customer vs Organization Node Classification / 客户/组织节点分层` 和只读验证结果；明确 `GET /api/contacts`、后续 `POST /api/contacts`、联系人最新活动 JOIN、联系人新增校验、QA 清理 SQL，以及先用派生规则区分 `REAL_CUSTOMER`/`ORGANIZATION`。本轮未修改 schema、seed 或当前数据库数据。 |
| 已完成 | PM 修正真实客户派生口径 | 根据用户阶段验收反馈收紧客户/组织分层规则：真实客户必须有联系人、活动、机会、任务、审批或公海记录等直接业务互动证据；`ownerUserId/ownerName` 单独存在不能把集团/水司等上级组织计入销售客户。已通知后端和数据库线程按该口径修正测试、实现和契约文档；本轮未修改 schema、seed 或当前数据库数据。 |
| 已完成 | 数据库契约按新真实客户口径修正 | 更新 `docs/crm-database-api-mapping.md` 5.3/5.4，移除 `owner_user_id`、`crm_customer_owner_change` 对 `isRealCustomer/nodeType/hasBusinessActivity` 的判断影响；只读 SQL 复核 8 个 seed 客户的联系人、活动、机会、任务、审批、公海计数和新规则分类结果；本轮未修改 schema、seed 或当前数据库数据。 |
| 已完成 | PM 数据库状态/进度文档 | 新增 `docs/pm-status/database.md` 和 `docs/pm-progress/database.md`，按 PM 要求记录最后更新时间、当前状态、目标、总计划、已完成、未完成、下一步、风险、决策项和验证结果；本轮未修改 schema、seed 或当前数据库数据。 |
| 已完成 | 纯组织节点 seed 支撑 | 新增最小 dev/test seed 客户 `9 龙岗北区管理中心`，挂在 `1 龙岗水务集团` 下，无联系人、活动、机会、任务、审批、公海记录，用于 QA 复测 SMOKE-078 / SMOKE-079；同步更新 `database/init/002_seed.sql`、当前本地 MySQL、`database/verify/smoke.sql`、`database/verify/008_organization_node_smoke.sql`、`docs/crm-database-api-mapping.md`、PM 状态和进度文档；本轮未做 schema 变更。 |

### 当前数据库信息

```text
容器名: crm-mysql
数据库: crm
地址: 127.0.0.1
端口: 3307
应用账号: crm_app
应用密码: crm_app_123456
root 密码: crm_root_123456
```

### 历史已落库数据（字段确认前）

```text
customers      6
contacts       3
activities     2
opportunities  1
tasks          1
approvals      1
```

### 当前已落库数据（本轮纯组织节点 seed 后）

```text
customers      9
contacts       7
activities     5
opportunities  5
tasks          3
approvals      3
```

### 待做 / 下一步

| 状态 | 事项 | 说明 |
|---|---|---|
| 待做 | 配合后端源码骨架 | 后端开始编码后，按当前表结构补 `Controller -> Service -> Mapper` 的读取接口。 |
| 待做 | 准备后端运行环境 | 当前机器没有 Java Runtime 和 Maven，后续可选择本机安装 JDK/Maven，或补 Docker 化后端运行方案。 |
| 待做 | 前端切换真实接口 | 等后端接口完成后，把 `demoData.ts` 替换为 HTTP 请求。 |
| 待做 | 补充更多业务数据 | 如果拿到完整 Excel，可继续扩充集团、水司、水厂和联系人初始化数据。 |
| 待做 | 实现联系人一级模块接口 | 后端可按 `docs/crm-database-api-mapping.md` 5.1/5.2 实现 `GET /api/contacts` 和后续 `POST /api/contacts`；前端可接联系人一级列表和新增入口。 |
| 待做 | 评审客户/组织长期字段 | 一期先用派生规则；若产品需要人工覆盖 `龙岗水务集团`、`龙城水务` 等上级节点是否计入客户统计，再评审 `crm_customer.node_type` 或 `is_real_customer` schema proposal。 |

### 验证记录

```text
docker compose config        通过
docker compose up -d         通过
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过
crm_app 查询权限验证          通过
npm test -- --run            3 个测试文件 / 5 个测试通过
npm run build                通过
docs/crm-database-api-mapping.md 占位符检查 通过
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，当前 6 客户 / 3 联系人 / 2 活动 / 1 机会 / 1 任务 / 1 审批
docs/crm-seed-gap-analysis.md 占位符检查 通过
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，当前数据库仍为 6 客户 / 3 联系人 / 2 活动 / 1 机会 / 1 任务 / 1 审批
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，当前数据库仍保持 6 客户 / 3 联系人 / 2 活动 / 1 机会 / 1 任务 / 1 审批
database/proposals/003_seed_expand_proposal.sql 位于 proposals 目录，不会被 Docker 自动执行；文件末尾为 ROLLBACK
docker compose down -v       已执行，本地 MySQL 测试库 volume 已清空并重建
docker compose up -d crm-mysql 通过
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，当前 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批；新增字段 `wechat_info`、`wechat`、`influence_level`、机会/任务 `next_action` 均可查出样例数据
docs 字段决策扫描        通过，未发现仍把一期字段写成待确认或不建议改表的当前结论
docs/crm-database-api-mapping.md Mapper 支撑关键字段扫描 通过
database/init/001_schema.sql checksum 未变化 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum 未变化 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，当前仍为 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批
docs/crm-database-api-mapping.md 任务/审批 Mapper 关键字段扫描 通过
database/init/001_schema.sql checksum 未变化 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum 未变化 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，当前仍为 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批
Mapper SQL 样例验证        客户树返回 8 客户；客户详情 id=3/id=7 可返回 DTO 所需列；任务 customer_id=3 返回 task 401；审批 target_id 5/6/8 有 501/502/503 三条记录
Mapper SQL 风险记录        当前运行中 MySQL volume 的中文 seed 值显示为乱码，导致 `target_type = '客户'` 这类中文等值条件当前命中 0 行；审批 MySQL seed 客户为 5/6/8，内存 demo 审批客户为 3，后端测试需同步
database/init/001_schema.sql checksum 未变化 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum 未变化 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，当前仍为 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批；输出再次暴露当前 volume 中文乱码风险
MySQL 字符集复核          连接/库字符集均为 utf8mb4，schema/seed/smoke 源文件均为 UTF-8
MySQL 中文数据复核        当前工作区客户 1/2/3/7 和审批中文字段仍显示乱码；`HEX('客户') = E5AEA2E688B7`，但库内 `HEX(target_type) = C3A5C2AEC2A2C3A6CB86C2B7`
审批条件复核              `SELECT COUNT(*) FROM crm_approval_request WHERE target_type = '客户'` 当前返回 0；审批 501/502/503 行仍存在于 target_id 5/6/8
database/init/001_schema.sql checksum 未变化 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum 未变化 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    通过，数量仍为 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批；当前工作区输出仍有中文乱码
database/verify/encoding_check.sql 新增，只读检查字符集、关键中文字段 HEX、审批 target_type 命中数
隔离自动初始化复现        临时 MySQL 8.4 挂载同一 `database/init` 自动初始化后仍出现 `HEX(target_type)=C3A5...`、`target_type='客户'` 返回 0
隔离手工导入验证          使用 `mysql --default-character-set=utf8mb4 < database/init/*.sql` 后 `HEX(target_type)=E5AEA2E688B7`、`target_type='客户'` 返回 3、smoke 中文正常
隔离 SET NAMES 验证       导入流前加 `SET NAMES utf8mb4;` 也能得到正常中文
临时验证环境清理          `crm-mysql-encoding-check`、`crm-mysql-manual-charset-check`、`crm-mysql-setnames-check` 及其临时 volume 已删除
docs/crm-database-encoding-remediation.md 已新增双语修复方案：备份、重建、显式 utf8mb4 导入、修复后验证、后端临时解码移除条件
docs/crm-database-api-mapping.md 13.12 已追加根因更新和修复方案链接
database/init/001_schema.sql checksum 未变化 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum 未变化 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
当前库 encoding_check.sql   仍显示坏库现状：`HEX(target_type)=C3A5...`、`target_type='客户'` 返回 0
当前库 smoke.sql            数量仍为 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批；当前库中文仍乱码，等待审批后重建修复
逻辑备份                  database/backups/crm_before_encoding_fix_20260622_184006.sql
原始 volume 备份          database/backups/crm_mysql_data_before_encoding_fix_20260622_184006.tar.gz
docker compose down -v     已执行，经用户批准清空本地 MySQL 测试库 volume
数据库重建方式             使用空 `/docker-entrypoint-initdb.d` 覆盖启动，避免自动导入坏路径；随后用 `mysql --default-character-set=utf8mb4` 手工导入 `001_schema.sql` 和 `002_seed.sql`
docker compose ps          crm-mysql healthy
database/verify/encoding_check.sql 通过，`HEX(target_type)=E5AEA2E688B7`，`target_type='客户'` 返回 3，客户 3/7 中文正常
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
额外审批/客户验证          `target_type='客户'` 返回 3；客户 3 为 `中心城水厂`，客户 7 为 `武汉某水务公司`
docs/crm-database-encoding-remediation.md 已补执行结果、备份文件、重建方式和后端后续建议
database/init/001_schema.sql checksum 未变化 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum 未变化 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
防回退改动                `database/init/001_schema.sql`、`database/init/002_seed.sql` 均加入 `SET NAMES utf8mb4;`
隔离 RED 验证             修改前临时自动初始化复现旧问题：`HEX(target_type)=C3A5...`，`target_type='客户'` 返回 0
隔离 GREEN 验证           修改后临时自动初始化通过：`HEX(target_type)=E5AEA2E688B7`，`target_type='客户'` 返回 3，客户 3/7 中文正常，smoke 通过
当前主库保护              本轮未执行 `docker compose down -v`，未清空当前 `crm-mysql` volume；只做只读复核
当前主库 encoding_check.sql 通过，`HEX(target_type)=E5AEA2E688B7`，`target_type='客户'` 返回 3，客户 3/7 中文正常
当前主库 smoke.sql        通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
临时验证环境清理          `crm-mysql-regression-red`、`crm-mysql-regression-green` 及其临时 volume 已删除
docs/crm-database-encoding-remediation.md 已追加防回退记录和未来安全重建说明
客户微信样例查询          客户 1/2/3/7/8 的 `wechat_info` JSON 键和值正常；折叠 `wechat` 分别为龙岗水务客户群、龙城水务客户群、中心城项目群、武汉水务关系维护群、华中咨询项目群
docs/crm-database-api-mapping.md 客户微信契约扫描 通过，已包含四个推荐 JSON 键、DTO 返回建议、优先级、seed 样例和 SQL 取值方案
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
审批 seed 分布复核         `target_type='客户'` 返回 3，`HEX(target_type)=E5AEA2E688B7`；客户 3/5/6/8/999 审批数量分别为 0/1/1/1/0
审批 DTO 样例复核          客户 5/6/8 分别返回审批 501/502/503；`applyTime` 来自 `created_time`，表内不存在 `apply_time` 物理列
审批客户 3 风险记录        当前 MySQL seed 下客户 3 没有审批记录；若前端默认客户 3 需要展示审批，建议后续单独评审是否补一条客户 3 审批 seed，本轮未直接补 seed
docs/crm-database-api-mapping.md 审批契约扫描 通过，已包含 SQL 条件、DTO 字段、JOIN、排序、空列表/404 边界和 seed 样例
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
客户 3 审批 proposal      新增 `database/proposals/004_customer3_approval_seed_proposal.sql`，包含执行前确认点、insert 草案、review query 和 rollback SQL
proposal 未执行证明       当前库 `target_type='客户' AND target_id=3` 返回 0，审批 id 504 返回 0，总审批数仍为 3；`database/init` 下无 004 文件
docs/crm-database-api-mapping.md 已追加 proposal 状态说明：正式 seed 仍保持客户 3 无审批，批准前不执行
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
客户查重字段复核          `crm_customer.customer_name`、`parent_customer_id`、`customer_short_name`、`unified_social_credit_code` 和 `crm_contact.mobile` 均已存在；信用代码列带唯一约束，但当前 seed 非空信用代码数量为 0
客户查重 SQL 样例验证     `中心城水厂 + 龙城水务` 命中客户 3；手机号 `13713917218` 命中联系人 101/客户 3；简称关键字 `中心` 命中客户 3；信用代码无法用当前 seed 做正向命中样例
docs/crm-database-api-mapping.md 查重契约扫描 通过，已包含 endpoint、请求/响应 DTO、强/弱重复规则、Mapper SQL 和只读验证样例
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
活动新增字段复核          `crm_activity_record` 已支持标题、客户、机会、任务、类型、目的、时间、内容、反馈、结果、`next_follow_time`、位置、创建人、逻辑删除；`crm_activity_contact_rel` 支持活动-联系人多对多关联
活动新增 SQL 样例验证     客户 3 当前有活动 301/302；活动 301 关联联系人 101/103，活动 302 关联联系人 102，联系人均属于客户 3；机会 201 属于客户 3；活动类型字典为拜访/电话/微信/会议/来电/其他
活动新增风险记录          基础新增无需改表，但 `crm_activity_record.id` 不是自增，后端写接口前需要决定应用侧 ID 生成或后续 schema proposal；活动仍使用 `nextFollowTime`，不新增 `nextAction`
docs/crm-database-api-mapping.md 活动新增契约扫描 通过，已包含 endpoint、DTO、事务、外键校验、字典校验、返回 DTO 和只读验证样例
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
活动 ID 状态复核          `crm_activity_record.id` 为 `BIGINT PRIMARY KEY`，`EXTRA` 为空，不是 `AUTO_INCREMENT`；当前活动 seed 为连续 `301,302,303,304,305`
活动 ID 关联复核          `crm_activity_contact_rel.activity_id` 当前引用 `301-304`，共有 5 条关联，活动 305 无联系人关联是有意 seed
ID 策略 proposal           对比应用侧 `IdGenerator`、数据库 `AUTO_INCREMENT`、数据库序列表；一期推荐应用侧 Long ID，明确禁止 Mapper 使用 `MAX(id)+1` 作为并发写入方案
docs/crm-database-api-mapping.md ID 策略扫描 通过，已包含方案对比、推荐方案、影响面和只读验证结果
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
信用代码字段复核          `crm_customer.unified_social_credit_code` 存在，唯一约束/索引 `uk_crm_customer_credit_code` 正常；当前非空信用代码数量为 0
信用代码 proposal         新增 `database/proposals/006_customer_credit_code_duplicate_seed_proposal.sql`，建议客户 3 使用演示码 `91440300MA5DEMO003`，包含执行前确认点、review query、duplicate-check API smoke 示例和 rollback SQL
proposal 未执行证明       当前库客户 3 的 `unified_social_credit_code` 仍为 NULL，演示码命中数为 0，非空信用代码数量仍为 0；`database/init` 下无 006 文件
docs/crm-database-api-mapping.md 已追加 proposal 状态说明：正式 seed 仍保持信用代码全空，批准前不执行
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
活动新增验收模板          新增 `database/verify/007_activity_create_api_smoke_support.sql`，默认执行为只读查询，包含执行前基线、接口创建后 review query、异常场景检查提示和注释化 cleanup SQL
活动新增基线验证          当前活动 5 条、最大 id 305、活动联系人关联 5 条；客户 3 有活动 301/302；联系人 101/103 属于客户 3；机会 201 属于客户 3；用户 3 存在；活动类型字典为拜访/电话/微信/会议/来电/其他
活动新增未执行证明        模板执行后活动仍为 5 条、关联仍为 5 条；测试 id 900301 和标题 `QA活动新增接口事务验证-900301` 均命中 0 行
docs/crm-database-api-mapping.md 已追加 6.1.8 接口验收与清理支撑说明
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
客户新增契约文档          `docs/crm-database-api-mapping.md` 已新增 `10.2 Customer Create / 客户新增`，覆盖 endpoint、DTO、单表 insert、校验、默认值、手机号边界、微信 JSON、返回 DTO 和 QA cleanup
客户新增只读字段复核      `crm_customer` 支持客户名称、简称、类型、上级、统一社会信用代码、客户电话、`wechat_info`、行业、地址、来源、负责人、状态、创建人和创建时间；`crm_customer.id` 不是自增，需后端应用侧 `IdGenerator`
客户新增约束/样例复核     唯一约束 `uk_crm_customer_credit_code`、`uk_crm_customer_parent_name` 存在；父客户 `2 龙城水务` 存在；用户 `1/3/4/5` 正常；客户类型/来源/状态字典启用；测试客户名 `QA新增客户验收水厂-900401` 和信用代码 `91440300MACREATE401` 均命中 0 行
客户新增 PM 决策记录      一期只写 `crm_customer`；`phone` 是客户/公司电话，`mobile/contactMobile` 是联系人手机号或查重输入，不自动写入 `crm_customer.phone`；首联系人后续另开接口
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  已执行；当前客户/联系人/机会/任务/审批数量正常，但活动为 6 条而 smoke 期望 5 条，原因是当前库已有一条活动新增接口 QA 测试记录，需由 QA/后端按活动 cleanup 模板清理或同步 smoke 基线；本轮未写入客户数据
联系人一级列表 SQL 验证   `GET /api/contacts` 推荐 SQL 返回 7 个有效联系人，可查出 `contactId/name/mobile/wechat/title/role/influenceLevel/isPrimary/customerId/customerName/customerType/ownerName/latestActivityTime/latestActivityTitle`
客户/组织分层 SQL 验证    原宽口径曾把负责人维护也计入真实客户候选；PM 已按用户反馈修正：`ownerUserId/ownerName` 单独存在不计入真实客户，只有联系人/活动/机会/任务/审批/公海等直接业务互动证据才计入
分层风险记录              若当前 seed 中 `龙岗水务集团`、`龙城水务` 因机会/活动等直接业务记录仍被判为真实客户，需要如实记录为 seed 事实；但负责人字段单独存在不能作为统计客户依据。长期如需人工覆盖，再评审 `crm_customer.node_type` 或 `is_real_customer` 字段
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，当前 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
真实客户口径修正 SQL 复核 新规则不再使用 `owner_user_id` 或 `crm_customer_owner_change` 作为判断条件；当前 8 个 seed 客户仍均为 `REAL_CUSTOMER` 候选，原因均来自联系人/活动/机会/任务/审批/公海记录等直接业务证据
owner-only 规则说明       `ownerUserId/ownerName` 仅保留为负责人/归属展示字段；如果未来某上级组织只有 owner 而没有直接业务互动记录，应判定为 `ORGANIZATION`
当前 seed 分类说明         `龙岗水务集团` 仍为客户候选是因为有活动 1、机会 1；`龙城水务` 仍为客户候选是因为有机会 1，不是因为 owner；`中心城水厂` 有联系人 3、活动 2、机会 1、任务 1，是明确真实客户
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，当前 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
PM 状态文档               已新增 `docs/pm-status/database.md`，短状态控制在 80 行以内，包含 PM 要求的 10 个章节
PM 详细进度文档           已新增 `docs/pm-progress/database.md`，记录数据库环境、schema/seed、编码修复、API 契约、proposal、风险和决策项
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，当前 8 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
纯组织节点 seed            已补客户 `9 龙岗北区管理中心`，无直接业务互动证据，预期 `ORGANIZATION` / `isRealCustomer=0`
database/verify/008_organization_node_smoke.sql 通过，客户 9 的联系人/活动/机会/任务/审批/公海计数均为 0
docker compose ps          crm-mysql healthy
database/verify/smoke.sql  通过，当前 9 客户 / 7 联系人 / 5 活动 / 5 机会 / 3 任务 / 3 审批，中文显示正常
```

---

## English Version

### Current Round Goal

This round closes the QA SMOKE-078 / SMOKE-079 coverage gap by adding a minimal dev/test pure organization-node seed, a dedicated verification SQL script, and PM documentation updates. No major schema change is made.

### Current Goal

Build the CRM database and local runtime environment from the existing frontend mock data and business documents, so the future Spring Boot backend can connect to MySQL directly.

Java backend analogy:

```text
Frontend mock data
  ↓
MySQL schema and seed data
  ↓
Future CustomerMapper / ContactMapper / ActivityMapper integration
```

### Completed

| Status | Item | Notes |
|---|---|---|
| Done | Reviewed current project state | Confirmed `crm-web` exists as a frontend prototype, while `crm-server` has not started yet. |
| Done | Checked local environment | Docker, Docker Compose, Node, and npm are available; Java Runtime, Maven, and the local mysql client are not installed. |
| Done | Defined database scope | Phase 1 includes customers, contacts, activity records, opportunities, tasks, approvals, public pool records, and owner change records. |
| Done | Added Docker MySQL environment | Created `docker-compose.yml` with MySQL 8.4 exposed on port `3307`. |
| Done | Added database env example | Created `.env.example` with database host, port, username, and password. |
| Done | Added schema script | Created `database/init/001_schema.sql` for CRM core tables and dictionary tables. |
| Done | Added seed script | Created `database/init/002_seed.sql` based on the existing frontend mock data. |
| Done | Added smoke verification script | Created `database/verify/smoke.sql` to verify counts, customer hierarchy, and activity-contact relations. |
| Done | Added environment documentation | Created `docs/crm-database-environment.md` with startup, connection, verification, and backend integration notes. |
| Done | Started and verified database | The `crm-mysql` container is running and `healthy`. |
| Done | Verified application user | The `crm_app` user can query `crm_customer` successfully. |
| Done | Verified frontend remains stable | `npm test -- --run` passed, and `npm run build` passed. |
| Done | Created and maintained bilingual task log | Created `docs/crm-task-log.md`; after each future task, both Chinese and English records will be updated. |
| Done | Project manager contact test | Received the contact test from source thread `019eee36-e9df-7081-a47b-6855fee7e131` and confirmed this thread can respond. |
| Done | Database field mapping/API support document | Created `docs/crm-database-api-mapping.md`; documented table sources, relations, query conditions, sorting suggestions, seed coverage, frontend field mapping, and backend DTO naming for customer tree, customer detail, contacts, activities, opportunities, tasks, approvals, and public pool. No schema changes were made in that round. |
| Done | Seed gap analysis and seed recommendation | Created `docs/crm-seed-gap-analysis.md`; compared frontend `demoData.ts` with the then-current database seed for customers, contacts, activities, opportunities, tasks, approvals, and key field gaps; listed seed-only additions, PM-confirmation fields, and the stage-specific conclusion that immediate schema changes were not recommended. `001_schema.sql` and `002_seed.sql` were not modified in that round. |
| Done | Seed expansion SQL proposal draft | Created `database/proposals/003_seed_expand_proposal.sql`; used only existing table columns to cover losslessly mapped users, customers, contacts, opportunities, tasks, activities, and approvals; documented `wechat`, `influenceLevel`, `nextAction`, and priority dictionary gaps in SQL comments. The proposal is not under `database/init`, was not executed, and current DB data was not modified. |
| Done | Phase 1 confirmed field documentation sync | Updated `docs/crm-database-api-mapping.md` and `docs/crm-seed-gap-analysis.md`; changed `wechat_info`, `wechat`, `influence_level`, `next_action`, and standardized priority values from pending decisions into formal Phase 1 fields, and documented why activity records do not get `next_action` in this round. |
| Done | Formalized Phase 1 confirmed fields in schema | Updated `database/init/001_schema.sql`; added `crm_customer.wechat_info`, `crm_contact.wechat`, `crm_contact.influence_level`, `crm_opportunity.next_action`, and `crm_task.next_action`; standardized priority dictionary values as `紧急 / 重要 / 普通`. |
| Done | Aligned seed data with frontend mock | Updated `database/init/002_seed.sql`; added/updated users, customers, contacts, activities, opportunities, tasks, and approvals. Current initialized data is 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals. |
| Done | Added smoke verification for new fields | Updated `database/verify/smoke.sql` to verify new field sample values; rebuilt the local MySQL volume and verified successfully. |
| Done | Backend Mapper query support documentation | Updated section 13 of `docs/crm-database-api-mapping.md`; added Mapper method suggestions, SQL, joins, sorting, SQL aliases, and DTO mappings for customer tree, customer detail, contacts, activities, and opportunities. No schema, seed, or database rows were changed in this round. |
| Done | Task/approval Mapper query support documentation | Continued updating section 13 of `docs/crm-database-api-mapping.md`; added Mapper method suggestions, SQL, joins, sorting, SQL aliases, and DTO mappings for `GET /api/customers/{id}/tasks` and `GET /api/customers/{id}/approvals`. No schema, seed, or database rows were changed in this round. |
| Done | Mapper SQL executable sample verification | Executed sample SQL against the running `crm-mysql` instance for customer tree, customer detail `id=3`, customer detail `id=7`, task `customer_id=3`, and approval customers `5/6/8`; added `13.12 SQL verification samples / SQL 样例验证` to `docs/crm-database-api-mapping.md`. No schema, seed, or database rows were changed in this round. |
| Done | MySQL Chinese encoding and approval condition risk recheck | Used read-only SQL to recheck the current `crm-mysql` charset, customer `1/2/3/7` Chinese fields, approval `target_type = '客户'` condition, smoke output, and schema/seed checksums. This workspace's current volume still has double-encoded Chinese values; the recheck result was appended to section 13.12 of `docs/crm-database-api-mapping.md`. |
| Done | Database Chinese encoding root-cause analysis and remediation plan | Added `database/verify/encoding_check.sql` and `docs/crm-database-encoding-remediation.md`; compared the current running DB, an isolated Docker entrypoint repro, manual import with `--default-character-set=utf8mb4`, and import with `SET NAMES utf8mb4`. Root cause is the auto-init import session not interpreting SQL files as UTF-8. No formal schema, seed, or current running data was modified. |
| Done | Database Chinese encoding repair execution | After user approval, backed up the corrupted DB, ran `docker compose down -v`, rebuilt the local MySQL test database, and manually imported `001_schema.sql` and `002_seed.sql` with explicit `--default-character-set=utf8mb4`; Chinese text, approval `target_type='客户'`, HEX checks, and smoke checks now pass. Formal schema/seed source files were not modified. |
| Done | Database auto-init Chinese encoding regression prevention | Added `SET NAMES utf8mb4;` to the start of `database/init/001_schema.sql` and `database/init/002_seed.sql`, so Docker entrypoint auto-init reads Chinese SQL as UTF-8 for future new volumes. Verified with isolated red/green MySQL containers. The current main DB was not cleared or rebuilt in this round. |
| Done | Long-term customer WeChat API/database contract | Updated `docs/crm-database-api-mapping.md` with `13.2.1 Long-term customer WeChat contract / 客户微信长期接口契约`; documented recommended `crm_customer.wechat_info` JSON keys, backend DTO response shape, field precedence, seed examples for customers `1/2/3/7/8`, and MySQL query options. No schema, seed, or database rows were changed in this round. |
| Done | Approval MySQL read contract and seed alignment recheck | Updated the approval module and section `13.10` in `docs/crm-database-api-mapping.md`; documented `GET /api/customers/{id}/approvals` SQL condition `target_type='客户' AND target_id=#{customerId}`, DTO fields, `created_time -> applyTime`, sorting, empty-list/404 behavior, and approval samples for customers `5/6/8`. No schema, seed, or database rows were changed in this round. |
| Done | Optional customer 3 approval seed proposal | Added `database/proposals/004_customer3_approval_seed_proposal.sql` as an optional demo seed proposal. It proposes approval `504` for customer `3`, applicant `侯志刚(id=3)`, approver `销售主管(id=2)`, status `待审批`. The proposal is not under `database/init`, was not executed, and no formal seed or current database rows were changed. |
| Done | Customer duplicate-check API/database support contract | Updated `docs/crm-database-api-mapping.md` with `10.1 Customer Duplicate Check / 客户查重`; documented the proposed `POST /api/customers/duplicate-check` request/response DTOs, Mapper SQL for name+parent, contact mobile, unified social credit code, and short-name fuzzy match, strong/weak duplicate rules, and read-only verification samples. No schema, seed, or database rows were changed in this round. |
| Done | Create-activity API/database support contract | Updated `docs/crm-database-api-mapping.md` with `6.1 Create Activity Record / 活动记录新增`; documented recommended `POST /api/customers/{customerId}/activities`, request/response DTOs, `crm_activity_record` main insert, `crm_activity_contact_rel` contact relation insert, foreign-key validation, transaction boundary, activity-type dictionary validation, and id-generation risk. No schema, seed, or database rows were changed in this round. |
| Done | Activity ID generation strategy proposal | Updated `6.1.5.1 Activity ID generation strategy proposal / 活动 ID 生成策略 proposal` in `docs/crm-database-api-mapping.md`; compared application-side Long IDs, database `AUTO_INCREMENT`, and database sequence-table options, including Mapper, testing, migration, seed, batch import, and rollback impact. Phase 1 recommendation is an application-side `IdGenerator`. No schema, seed, or database rows were changed in this round. |
| Done | Optional unified-social-credit-code duplicate-check demo seed proposal | Added `database/proposals/006_customer_credit_code_duplicate_seed_proposal.sql` as an optional demo seed proposal. It proposes setting customer `3 中心城水厂` to `unified_social_credit_code = 91440300MA5DEMO003` for backend/QA positive credit-code duplicate-check smoke. The proposal is not under `database/init`, was not executed, and no formal seed or current database rows were changed. |
| Done | Create-activity write API database verification/rollback support | Added `database/verify/007_activity_create_api_smoke_support.sql` as a QA manual verification template for `POST /api/customers/{customerId}/activities`; active executable SQL is read-only baseline/review queries, while cleanup SQL and negative API scenario notes are commented. Also updated section 6.1.8 of `docs/crm-database-api-mapping.md`. No schema, seed, or current database rows were changed in this round. |
| Done | Create-customer write API/database support contract | Updated `docs/crm-database-api-mapping.md` with `10.2 Customer Create / 客户新增`; documented recommended `POST /api/customers`, request DTO, single-table `crm_customer` insert, validations, unique constraints, defaults, application-side `IdGenerator`, response DTO, and QA cleanup SQL. PM decided Phase 1 keeps customer phone and contact mobile separate, and primary-contact creation will be a later endpoint. No schema, seed, or current database rows were changed in this round. |
| Done | Top-level contact module and customer-vs-organization node contract | Updated `docs/crm-database-api-mapping.md` with `5.1 Global Contact List / 联系人一级列表`, `5.2 Create Contact Draft / 联系人新增草案`, `5.3 Customer vs Organization Node Classification / 客户/组织节点分层`, and read-only verification results. The doc now covers `GET /api/contacts`, future `POST /api/contacts`, latest-activity joins, contact-create validation, QA cleanup SQL, and the Phase 1 derived `REAL_CUSTOMER`/`ORGANIZATION` rule. No schema, seed, or current database rows were changed in this round. |
| Done | PM refined real-customer derivation rule | Based on the user's stage-acceptance feedback, PM tightened the customer-vs-organization rule: a real customer must have direct business interaction evidence such as contacts, activities, opportunities, tasks, approvals, or public-pool records. `ownerUserId/ownerName` alone must not count group/water-company hierarchy nodes as sales customers. Backend and database threads were instructed to revise tests, implementation, and contract docs accordingly. No schema, seed, or current database rows were changed in this round. |
| Done | Database contract corrected to the refined real-customer rule | Updated sections 5.3/5.4 of `docs/crm-database-api-mapping.md`; removed `owner_user_id` and `crm_customer_owner_change` from `isRealCustomer/nodeType/hasBusinessActivity` classification logic; ran read-only SQL over all 8 seed customers to recheck contact/activity/opportunity/task/approval/public-pool counts and revised node classification. No schema, seed, or current database rows were changed in this round. |
| Done | Database PM status/progress documents | Added `docs/pm-status/database.md` and `docs/pm-progress/database.md`; documented last update time, current status, goal, overall plan, completed work, unfinished work, next steps, risks, decisions needed, and verification results per PM requirements. No schema, seed, or current database rows were changed in this round. |
| Done | Pure organization-node seed support | Added minimal dev/test seed customer `9 龙岗北区管理中心` under `1 龙岗水务集团`, with no contacts, activities, opportunities, tasks, approvals, or public-pool records, so QA can retest SMOKE-078 / SMOKE-079. Updated `database/init/002_seed.sql`, the current local MySQL DB, `database/verify/smoke.sql`, `database/verify/008_organization_node_smoke.sql`, `docs/crm-database-api-mapping.md`, and PM status/progress docs. No schema change was made. |

### Current Database Info

```text
container: crm-mysql
database: crm
host: 127.0.0.1
port: 3307
app username: crm_app
app password: crm_app_123456
root password: crm_root_123456
```

### Historical Seed Data Before Field Confirmation

```text
customers      6
contacts       3
activities     2
opportunities  1
tasks          1
approvals      1
```

### Current Seed Data After Pure Organization-Node Seed

```text
customers      9
contacts       7
activities     5
opportunities  5
tasks          3
approvals      3
```

### Pending / Next Steps

| Status | Item | Notes |
|---|---|---|
| Pending | Support backend source skeleton | Once backend coding starts, add read APIs following `Controller -> Service -> Mapper` based on the current schema. |
| Pending | Prepare backend runtime | This machine does not have Java Runtime or Maven yet. Later we can install JDK/Maven locally or provide a Dockerized backend runtime. |
| Pending | Switch frontend to real APIs | After backend APIs are ready, replace `demoData.ts` with HTTP requests. |
| Pending | Add more business seed data | If the full Excel data is available, expand the group, water company, water plant, and contact seed data. |
| Pending | Implement top-level contact APIs | Backend can implement `GET /api/contacts` and future `POST /api/contacts` from `docs/crm-database-api-mapping.md` sections 5.1/5.2; frontend can wire the top-level contact list and create entry. |
| Pending | Review long-term customer/organization fields | Phase 1 uses derived rules. If product needs manual override for upper-level nodes such as `龙岗水务集团` or `龙城水务`, review a later `crm_customer.node_type` or `is_real_customer` schema proposal. |

### Verification Record

```text
docker compose config        passed
docker compose up -d         passed
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed
crm_app query permission     passed
npm test -- --run            3 test files / 5 tests passed
npm run build                passed
docs/crm-database-api-mapping.md placeholder scan passed
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, current 6 customers / 3 contacts / 2 activities / 1 opportunity / 1 task / 1 approval
docs/crm-seed-gap-analysis.md placeholder scan passed
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, database remains 6 customers / 3 contacts / 2 activities / 1 opportunity / 1 task / 1 approval
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, database remains 6 customers / 3 contacts / 2 activities / 1 opportunity / 1 task / 1 approval
database/proposals/003_seed_expand_proposal.sql is under proposals, will not be auto-executed by Docker, and ends with ROLLBACK
docker compose down -v       executed; local MySQL test volume was cleared and rebuilt
docker compose up -d crm-mysql passed
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, current 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals; new fields `wechat_info`, `wechat`, `influence_level`, opportunity/task `next_action` returned sample data
docs field-decision scan     passed; no current conclusion still marks Phase 1 fields as pending or not recommended for schema changes
docs/crm-database-api-mapping.md Mapper support key-field scan passed
database/init/001_schema.sql checksum unchanged 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum unchanged 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, database remains 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals
docs/crm-database-api-mapping.md task/approval Mapper key-field scan passed
database/init/001_schema.sql checksum unchanged 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum unchanged 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, database remains 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals
Mapper SQL sample verification customer tree returned 8 customers; customer detail id=3/id=7 returned DTO-ready columns; task customer_id=3 returned task 401; approval target_id 5/6/8 has approval rows 501/502/503
Mapper SQL risk record      The current running MySQL volume displays Chinese seed values as mojibake, so Chinese equality conditions such as `target_type = '客户'` currently match 0 rows; MySQL seed approvals are attached to customers 5/6/8 while the in-memory demo approval uses customer 3, so backend tests must be synchronized
database/init/001_schema.sql checksum unchanged 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum unchanged 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, database remains 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals; output again exposes the current volume's Chinese mojibake risk
MySQL charset recheck       Connection/database charset values are utf8mb4, and schema/seed/smoke source files are UTF-8
MySQL Chinese data recheck  Customer 1/2/3/7 and approval Chinese fields still display as mojibake in this workspace; `HEX('客户') = E5AEA2E688B7`, but stored `HEX(target_type) = C3A5C2AEC2A2C3A6CB86C2B7`
Approval condition recheck  `SELECT COUNT(*) FROM crm_approval_request WHERE target_type = '客户'` currently returns 0; approval rows 501/502/503 still exist under target_id 5/6/8
database/init/001_schema.sql checksum unchanged 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum unchanged 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
database/verify/smoke.sql    passed, counts remain 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals; this workspace's output still shows Chinese mojibake
database/verify/encoding_check.sql added as a read-only check for charset variables, key Chinese field HEX values, and approval target_type matches
Isolated auto-init repro    A temporary MySQL 8.4 container mounted the same `database/init`; auto-init reproduced `HEX(target_type)=C3A5...` and `target_type='客户'` returned 0
Isolated manual import test Importing with `mysql --default-character-set=utf8mb4 < database/init/*.sql` produced `HEX(target_type)=E5AEA2E688B7`, `target_type='客户'` returned 3, and smoke output displayed normal Chinese
Isolated SET NAMES test     Prefixing import streams with `SET NAMES utf8mb4;` also produced normal Chinese
Temporary verification cleanup `crm-mysql-encoding-check`, `crm-mysql-manual-charset-check`, `crm-mysql-setnames-check`, and their temporary volumes were deleted
docs/crm-database-encoding-remediation.md added with bilingual backup, rebuild, explicit utf8mb4 import, post-repair verification, and backend temporary decoder removal steps
docs/crm-database-api-mapping.md section 13.12 updated with root-cause findings and remediation link
database/init/001_schema.sql checksum unchanged 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum unchanged 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
docker compose ps            crm-mysql healthy
Current DB encoding_check.sql still shows the unfixed state: `HEX(target_type)=C3A5...` and `target_type='客户'` returns 0
Current DB smoke.sql         counts remain 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals; current DB Chinese remains mojibake pending approved rebuild
Logical backup              database/backups/crm_before_encoding_fix_20260622_184006.sql
Raw volume backup           database/backups/crm_mysql_data_before_encoding_fix_20260622_184006.tar.gz
docker compose down -v      executed after user approval; local MySQL test DB volume was cleared
Database rebuild method     Started with an empty `/docker-entrypoint-initdb.d` override to avoid the bad auto-import path, then manually imported `001_schema.sql` and `002_seed.sql` with `mysql --default-character-set=utf8mb4`
docker compose ps           crm-mysql healthy
database/verify/encoding_check.sql passed; `HEX(target_type)=E5AEA2E688B7`, `target_type='客户'` returns 3, and customer 3/7 Chinese text is normal
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Extra approval/customer verification `target_type='客户'` returns 3; customer 3 is `中心城水厂`, customer 7 is `武汉某水务公司`
docs/crm-database-encoding-remediation.md updated with execution result, backup files, rebuild method, and backend follow-up recommendation
database/init/001_schema.sql checksum unchanged 37df3c67a4ef5be2c6a2f5556b5e6b0f2c18297420a55dcfed5edad3843a99fc
database/init/002_seed.sql checksum unchanged 77752fd539dc6e3f5c6921ac715e1287b04edcf2dbcd7f50007a474ab9169352
Regression-prevention change `database/init/001_schema.sql` and `database/init/002_seed.sql` now start with `SET NAMES utf8mb4;`
Isolated RED verification  Before the change, temporary auto-init reproduced the old issue: `HEX(target_type)=C3A5...`, `target_type='客户'` returned 0
Isolated GREEN verification After the change, temporary auto-init passed: `HEX(target_type)=E5AEA2E688B7`, `target_type='客户'` returned 3, customer 3/7 Chinese text was normal, and smoke passed
Current main DB protection  This round did not run `docker compose down -v` and did not clear the current `crm-mysql` volume; only read-only checks were run
Current main DB encoding_check.sql passed; `HEX(target_type)=E5AEA2E688B7`, `target_type='客户'` returns 3, and customer 3/7 Chinese text is normal
Current main DB smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Temporary verification cleanup `crm-mysql-regression-red`, `crm-mysql-regression-green`, and their temporary volumes were deleted
docs/crm-database-encoding-remediation.md updated with regression-prevention notes and safe future rebuild guidance
Customer WeChat sample query customers 1/2/3/7/8 have valid `wechat_info` JSON keys and values; folded `wechat` values are 龙岗水务客户群, 龙城水务客户群, 中心城项目群, 武汉水务关系维护群, and 华中咨询项目群
docs/crm-database-api-mapping.md customer WeChat contract scan passed; the document now includes the four recommended JSON keys, DTO response recommendation, precedence, seed examples, and SQL extraction options
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Approval seed distribution recheck `target_type='客户'` returns 3 and `HEX(target_type)=E5AEA2E688B7`; approval counts for customers 3/5/6/8/999 are 0/1/1/1/0
Approval DTO sample recheck customers 5/6/8 return approvals 501/502/503; `applyTime` comes from `created_time`, and there is no physical `apply_time` column
Customer 3 approval risk recorded current MySQL seed has no approval row for customer 3; if the frontend default customer 3 must show approvals, add a separately reviewed customer 3 approval seed proposal later. No seed was added in this round
docs/crm-database-api-mapping.md approval contract scan passed; it now includes SQL condition, DTO fields, joins, sorting, empty-list/404 behavior, and seed examples
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Customer 3 approval proposal added `database/proposals/004_customer3_approval_seed_proposal.sql` with pre-execution review points, insert draft, review query, and rollback SQL
Proposal not executed proof current DB returns 0 for `target_type='客户' AND target_id=3`, 0 for approval id 504, and total approvals remain 3; there is no 004 file under `database/init`
docs/crm-database-api-mapping.md updated with proposal status: formal seed still has no customer 3 approval and the proposal must not run before approval
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Customer duplicate-check field recheck `crm_customer.customer_name`, `parent_customer_id`, `customer_short_name`, `unified_social_credit_code`, and `crm_contact.mobile` all exist; credit code has a unique constraint, but current seed has 0 non-null credit-code values
Customer duplicate-check SQL samples `中心城水厂 + 龙城水务` hits customer 3; mobile `13713917218` hits contact 101/customer 3; short-name keyword `中心` hits customer 3; credit-code positive hit cannot be demonstrated with current seed
docs/crm-database-api-mapping.md duplicate-check contract scan passed; it includes endpoint, request/response DTOs, strong/weak duplicate rules, Mapper SQL, and read-only verification samples
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Create-activity field recheck `crm_activity_record` supports title, customer, opportunity, task, type, purpose, time, content, feedback, result, `next_follow_time`, location, creator, and logical deletion; `crm_activity_contact_rel` supports activity-contact many-to-many links
Create-activity SQL samples customer 3 has activities 301/302; activity 301 links contacts 101/103 and activity 302 links contact 102, all under customer 3; opportunity 201 belongs to customer 3; enabled activity types are 拜访/电话/微信/会议/来电/其他
Create-activity risk recorded basic creation needs no schema change, but `crm_activity_record.id` is not auto-increment, so backend must decide application-side id generation or a later schema proposal; activity still uses `nextFollowTime`, not `nextAction`
docs/crm-database-api-mapping.md create-activity contract scan passed; it includes endpoint, DTOs, transaction, foreign-key validation, dictionary validation, response DTO, and read-only verification samples
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Activity ID state recheck   `crm_activity_record.id` is `BIGINT PRIMARY KEY`, `EXTRA` is empty, and it is not `AUTO_INCREMENT`; current activity seed ids are continuous `301,302,303,304,305`
Activity ID relation recheck `crm_activity_contact_rel.activity_id` currently references `301-304`, with 5 relation rows; activity 305 intentionally has no contact relation
ID strategy proposal        Compared application-side `IdGenerator`, database `AUTO_INCREMENT`, and database sequence table; Phase 1 recommends application-side Long IDs and explicitly rejects Mapper `MAX(id)+1` for concurrent writes
docs/crm-database-api-mapping.md ID strategy scan passed; it includes option comparison, recommendation, impact analysis, and read-only verification result
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Credit-code field recheck   `crm_customer.unified_social_credit_code` exists and unique constraint/index `uk_crm_customer_credit_code` is present; current non-null credit-code count is 0
Credit-code proposal        Added `database/proposals/006_customer_credit_code_duplicate_seed_proposal.sql`; it proposes demo code `91440300MA5DEMO003` for customer 3 and includes pre-execution review points, review query, duplicate-check API smoke example, and rollback SQL
Proposal not executed proof customer 3 still has `unified_social_credit_code = NULL`, the demo code matches 0 rows, non-null credit-code count remains 0, and there is no 006 file under `database/init`
docs/crm-database-api-mapping.md updated with proposal status: formal seed still has all credit codes empty and the proposal must not run before approval
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Create-activity smoke support added `database/verify/007_activity_create_api_smoke_support.sql`; default execution is read-only and includes pre-create baseline, post-create review queries, negative-scenario hints, and commented cleanup SQL
Create-activity baseline    Current activities 5, max id 305, activity-contact relations 5; customer 3 has activities 301/302; contacts 101/103 belong to customer 3; opportunity 201 belongs to customer 3; user 3 exists; enabled activity types are 拜访/电话/微信/会议/来电/其他
Create-activity not-executed proof after running the template, activities remain 5 and relations remain 5; test id 900301 and title `QA活动新增接口事务验证-900301` both match 0 rows
docs/crm-database-api-mapping.md updated with section 6.1.8 API smoke and cleanup support
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Create-customer contract    `docs/crm-database-api-mapping.md` now has `10.2 Customer Create / 客户新增`, covering endpoint, DTO, single-table insert, validation, defaults, phone boundary, WeChat JSON, response DTO, and QA cleanup
Create-customer field check `crm_customer` supports name, short name, type, parent, unified social credit code, phone, `wechat_info`, industry, address, source, owner, status, creator, and created time; `crm_customer.id` is not auto-increment, so backend must use application-side `IdGenerator`
Create-customer constraints/examples unique constraints `uk_crm_customer_credit_code` and `uk_crm_customer_parent_name` exist; parent customer `2 龙城水务` exists; users `1/3/4/5` are active; customer type/source/status dictionaries are enabled; test name `QA新增客户验收水厂-900401` and credit code `91440300MACREATE401` both match 0 rows
Create-customer PM decision Phase 1 writes only `crm_customer`; `phone` is customer/company phone, while `mobile/contactMobile` is contact mobile or duplicate-check input and must not be auto-persisted to `crm_customer.phone`; primary-contact creation is a later endpoint
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   executed; customer/contact/opportunity/task/approval counts are normal, but activities are 6 while smoke expects 5 because the current DB already contains one create-activity QA test row. QA/backend should clean it with the activity cleanup template or update the smoke baseline. No customer rows were written in this round
Global contact list SQL verification `GET /api/contacts` recommended SQL returned 7 active contacts and DTO-ready fields: `contactId/name/mobile/wechat/title/role/influenceLevel/isPrimary/customerId/customerName/customerType/ownerName/latestActivityTime/latestActivityTitle`
Customer/organization classification SQL verification The earlier broad rule counted owner-maintenance evidence. PM has refined the rule based on user feedback: `ownerUserId/ownerName` alone does not count as a real-customer signal; only direct business interaction evidence such as contacts, activities, opportunities, tasks, approvals, or public-pool records qualifies
Classification risk record If current seed classifies `龙岗水务集团` or `龙城水务` as real customers because they have direct opportunity/activity evidence, record that as seed fact. Owner fields alone must not drive customer statistics. If long-term manual override is needed, review a later `crm_customer.node_type` or `is_real_customer` schema proposal
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; current 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Real-customer rule correction SQL recheck The revised rule no longer uses `owner_user_id` or `crm_customer_owner_change`; all 8 current seed customers are still `REAL_CUSTOMER` candidates because each has direct contact/activity/opportunity/task/approval/public-pool evidence
Owner-only rule note       `ownerUserId/ownerName` remain display/ownership helper fields only; a future upper-level organization with owner only and no direct business-interaction rows should be classified as `ORGANIZATION`
Current seed classification note `龙岗水务集团` remains a customer candidate because it has 1 activity and 1 opportunity; `龙城水务` remains a customer candidate because it has 1 opportunity, not because of owner; `中心城水厂` is a clear real customer with 3 contacts, 2 activities, 1 opportunity, and 1 task
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; current 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
PM status document          Added `docs/pm-status/database.md`; the short status stays within 80 lines and includes the 10 PM-required sections
PM progress document        Added `docs/pm-progress/database.md`; it records database environment, schema/seed, encoding repair, API contracts, proposals, risks, and decision items
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; current 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
Pure organization-node seed added customer `9 龙岗北区管理中心`, with no direct business evidence; expected classification is `ORGANIZATION` / `isRealCustomer=0`
database/verify/008_organization_node_smoke.sql passed; customer 9 has zero contacts, activities, opportunities, tasks, approvals, and public-pool records
docker compose ps           crm-mysql healthy
database/verify/smoke.sql   passed; current 9 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals, with normal Chinese text
```

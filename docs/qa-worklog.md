# QA Worklog / 测试工作记录

Last updated: 2026-06-23 16:42 CST

---

## 中文版

### 角色定位

我在本项目中的角色是测试工程师，主要负责从测试视角保障 CRM 项目的业务流程、页面交互、接口联调、数据库数据和整体链路质量。

可以理解为：

```text
前端工程师：负责 Vue 页面和交互
后端工程师：负责 Spring Boot 接口和业务逻辑
数据库工程师：负责 MySQL 表结构和初始化数据
测试工程师：负责验证页面、接口、数据库和业务流程是否正确
```

### 我需要做的事情

1. 理解业务需求和项目文档，梳理 CRM 一期核心流程。
2. 根据客户、联系人、活动记录、销售机会、公海池、任务、审批等模块整理测试点。
3. 编写并维护测试用例，包括正常流程、异常流程、边界场景和权限场景。
4. 验证数据库建表、初始化数据和冒烟 SQL 是否符合业务预期。
5. 验证前端原型页面是否符合业务逻辑，检查页面展示、筛选、切换、数据计算和交互。
6. 后端接口完成后，进行接口测试和前后端联调测试。
7. 记录缺陷、复现步骤、期望结果和实际结果，协助开发定位问题。
8. 每完成一个测试任务，更新本文件的“已完成工作”和“后续待办”。

### 已完成工作

| 日期 | 工作内容 | 结果 |
|---|---|---|
| 2026-06-22 | 初步阅读项目结构 | 已识别前端、数据库、文档和测试相关目录 |
| 2026-06-22 | 阅读 CRM 系统概览文档 | 已了解一期核心目标是客户资产沉淀、跟进记录留痕和销售机会推进 |
| 2026-06-22 | 阅读技术选型文档 | 已了解项目推荐架构为 Vue 3 + Spring Boot 单体 + MySQL |
| 2026-06-22 | 阅读数据库环境说明 | 已了解 MySQL Docker 环境、连接信息、初始化脚本和冒烟 SQL |
| 2026-06-22 | 确认当前测试角色 | 已明确后续工作以 QA 测试为主，不参与抢占前后端和数据库开发职责 |
| 2026-06-22 | 建立 QA 工作记录文档 | 已创建本文件，后续每完成一个任务都会更新 |
| 2026-06-22 | 编写 CRM 一期 P0 模块测试用例 | 已创建 `docs/crm-phase1-test-cases.md`，覆盖客户管理、联系人、活动记录、销售机会 |
| 2026-06-22 | 补充数据库和前端冒烟测试用例 | 已在测试用例文档中记录数据库 smoke 与前端页面 smoke 验证项 |
| 2026-06-22 | 执行前端单元测试 | 已执行 `npm test -- --run`，3 个测试文件 / 5 个测试全部通过 |
| 2026-06-22 | 执行数据库 smoke 验证 | MySQL 容器 healthy，`database/verify/smoke.sql` 执行通过，核心初始化数据可查询 |
| 2026-06-22 | 补充 CRM 一期 P1 测试用例 | 已扩展 `docs/crm-phase1-test-cases.md`，覆盖客户公海池、任务与审批 |
| 2026-06-22 | 准备后端接口测试清单 | 已补充 `GET /api/health`、`GET /api/customers/tree`、`GET /api/customers/{id}` 的接口验收用例 |
| 2026-06-22 | 执行后端健康接口验证 | `GET http://localhost:8080/api/health` 返回 200，`status=ok`，`service=crm-server` |
| 2026-06-22 | 第二阶段回归验证 | 已重新执行前端单元测试和数据库 smoke：前端 5 个测试文件 / 8 个测试通过，数据库 smoke 通过 |
| 2026-06-22 | 创建 CRM 冒烟测试执行手册 | 已创建 `docs/crm-smoke-test-runbook.md`，包含本地环境前置条件、可复制命令、执行结果和排查方向 |
| 2026-06-22 | 执行第三阶段接口冒烟验证 | `GET /api/health`、`GET /api/customers/tree`、`GET /api/customers/3` 均返回 200，客户树和客户详情数据可查询 |
| 2026-06-22 | 执行第三阶段前端与数据库冒烟验证 | 前端 `npm test -- --run` 通过：5 个测试文件 / 8 个测试；数据库 `smoke.sql` 通过 |
| 2026-06-22 | 同步一期字段决策到 QA 测试范围 | 已记录客户微信、联系人微信、联系人影响力、机会/任务下一步动作、统一优先级字典进入一期范围 |
| 2026-06-22 | 补充新增字段测试用例和接口校验 | 已更新 `docs/crm-phase1-test-cases.md`，补充微信字段、影响力、nextAction、priority 的 DTO / 数据库 / 页面展示测试点 |
| 2026-06-22 | 补充新增字段冒烟待验证项 | 已更新 `docs/crm-smoke-test-runbook.md`，将新增字段纳入后续 smoke 待验证清单 |
| 2026-06-22 | 执行第四阶段当前可用项回归 | 已执行 `GET /api/health`、`GET /api/customers/tree`、`GET /api/customers/3` 和前端 `npm test -- --run`，均通过 |
| 2026-06-22 | 预置后端第三阶段只读子资源接口验收清单 | 已在 `docs/crm-smoke-test-runbook.md` 补充联系人、活动、机会三个客户子资源接口待测项 |
| 2026-06-22 | 执行第五阶段客户子资源接口 smoke | 已验证客户 3 联系人、活动、机会三个只读接口均返回 200，关键字段校验通过 |
| 2026-06-22 | 执行不存在客户子资源接口抽查 | `GET /api/customers/999/contacts` 返回 404，响应包含 `code/message/data` |
| 2026-06-22 | 执行第六阶段任务与审批接口 smoke | 已验证客户 3 任务、审批两个只读接口均返回 200，`priority`、`nextAction`、审批关键字段校验通过 |
| 2026-06-22 | 执行任务与审批不存在客户抽查 | `GET /api/customers/999/tasks` 和 `GET /api/customers/999/approvals` 均返回 404，响应包含 `code/message/data` |
| 2026-06-22 | 准备第七阶段 MySQL 读取回归清单 | 已在 `docs/crm-smoke-test-runbook.md` 新增后端第五阶段 A 客户树 / 客户详情 MySQL 读取回归待执行清单 |
| 2026-06-22 | 准备第九阶段联调缺陷模板和测试数据矩阵 | 已创建 `docs/crm-integration-defect-template.md`，统一缺陷记录字段、客户测试数据矩阵和定位路径 |
| 2026-06-22 | 执行第十阶段 MySQL 读取回归 | 已验证 `GET /api/health`、客户树、客户 3、客户 7、客户 999；SMOKE-021 到 SMOKE-025 均通过 |
| 2026-06-22 | 执行第十一阶段联系人 MySQL 读取回归 | 已验证 `GET /api/health`、客户 3 联系人、客户 999 联系人；SMOKE-032 到 SMOKE-034 均通过，无新增缺陷 |
| 2026-06-22 | 准备第十二阶段机会 MySQL 读取回归清单 | 已在 `docs/crm-smoke-test-runbook.md` 新增 SMOKE-035 到 SMOKE-037，状态均为待后端第五阶段 C 完成后执行 |
| 2026-06-22 | 执行第十二阶段机会 MySQL 读取回归 | 已验证 `GET /api/health`、客户 3 机会、客户 999 机会；SMOKE-035 到 SMOKE-037 均通过，无新增缺陷 |
| 2026-06-22 | 执行第十三阶段活动记录 MySQL 读取回归 | 已验证 `GET /api/health`、客户 3 活动、客户 999 活动；SMOKE-038 到 SMOKE-040 均通过，无新增缺陷 |
| 2026-06-22 | 准备第十四阶段任务 MySQL 读取回归清单 | 已在 `docs/crm-smoke-test-runbook.md` 新增 SMOKE-041 到 SMOKE-044，状态均为待后端第五阶段 E 完成后执行 |
| 2026-06-22 | 执行第十四阶段任务 MySQL 读取回归 | 已验证 `GET /api/health`、客户 3 任务、客户 7 任务、客户 999 任务；SMOKE-041 到 SMOKE-044 均通过，无新增缺陷 |
| 2026-06-22 | 执行第十五阶段审批 MySQL 读取回归 | 已验证 `GET /api/health`、客户 5 审批、客户 3 空审批、客户 999 审批；SMOKE-045 到 SMOKE-048 均通过，无新增缺陷 |
| 2026-06-22 | 准备第十六阶段客户工作台真实接口页面级 smoke 清单 | 已在 `docs/crm-smoke-test-runbook.md` 新增 SMOKE-049 到 SMOKE-055，状态均为待后端清理 Mapper 临时解码完成并重启后执行 |
| 2026-06-22 | 执行第十六阶段客户工作台真实接口页面级 smoke | 已执行 SMOKE-049 到 SMOKE-055；客户树、客户 3 详情、联系人、活动、客户 3 审批空态、客户 5 审批、404 错误态可用；发现 2 个 P2 前端展示缺陷 BUG-CRM-002、BUG-CRM-003 |
| 2026-06-22 | 准备第十七阶段前端缺陷复测和客户查重接口 smoke 待测清单 | 已在 `docs/crm-smoke-test-runbook.md` 新增 SMOKE-056 到 SMOKE-066，状态均为待前端修复或后端 duplicate-check 接口完成后执行 |
| 2026-06-22 | 执行第十八阶段客户查重只读接口 smoke | 已执行 SMOKE-061 到 SMOKE-066，名称+上级、手机号、简称弱匹配、无重复、缺字段、编辑排除自身和 999 可读错误均通过；信用代码正向命中记录为 seed 样例缺口 |
| 2026-06-22 | 执行第十九阶段 BUG-CRM-002/003 前端修复复测 | 已执行 SMOKE-056 到 SMOKE-060；真实接口模式下机会 `nextAction`、任务 `priority/nextAction`、审批 `applyTime` 均展示；默认 mock 模式和真实接口错误态未退化 |
| 2026-06-23 | 执行活动记录新增写接口 smoke | 已执行 SMOKE-067 到 SMOKE-073；成功创建客户 3 活动并读回，数据库主表/联系人关联表复核通过，负例 400/404 无新增，cleanup 后活动和关联表残留为 0 |
| 2026-06-23 | 补充联系人一级模块与客户/组织节点分层验收清单 | 已更新 `docs/crm-phase1-test-cases.md` 和 `docs/crm-smoke-test-runbook.md`；新增联系人一级模块用例、客户/组织节点分层口径，以及 SMOKE-074 到 SMOKE-079 待执行项 |
| 2026-06-23 | 补充阶段验收复核重点 | 已在 `docs/crm-smoke-test-runbook.md` 追加“阶段验收复核重点 / Stage Acceptance Review Focus”，覆盖一级联系人入口、联系人列表字段、新增联系人预览、所属客户选择、客户树/统计分层和联系人一致性；全部保持待执行 |
| 2026-06-23 | 修正真实客户派生验收口径 | 已按 PM 最新口径更新 `docs/crm-phase1-test-cases.md` 和 `docs/crm-smoke-test-runbook.md`：真实客户只认联系人/活动/机会/任务/审批/公海记录等直接业务互动证据；`ownerName/ownerUserId` 和客户类型 `水厂/公司` 只作展示/分类，不单独计入真实客户 |
| 2026-06-23 | 补齐 PM 视角 QA 状态与详细进度文档 | 已创建 `docs/pm-status/qa.md` 和 `docs/pm-progress/qa.md`；本轮不执行页面/API/数据库测试，不修改业务代码 |
| 2026-06-23 | 执行 SMOKE-074 到 SMOKE-079 阶段验收 | SMOKE-074/075 通过；SMOKE-076/077 失败并记录 BUG-CRM-004/005；SMOKE-078/079 因缺少纯组织节点 seed 只能部分验证 / 阻塞 |
| 2026-06-23 | 复测 BUG-CRM-005 / SMOKE-077 前端展示一致性 | 已通过；客户详情联系人 tab 已补齐“最近跟进/活动”，与全局联系人列表一致；BUG-CRM-004 本轮未复测 |

### 本轮目标

| 日期 | 目标 | 状态 |
|---|---|---|
| 2026-06-22 | QA 第二阶段：补充 P1 客户公海池、任务与审批测试用例，并准备后端接口测试清单 | 已完成 |
| 2026-06-22 | QA 第三阶段：把接口测试清单整理成可执行冒烟测试 runbook，并记录当前可执行命令结果 | 已完成 |
| 2026-06-22 | QA 字段决策同步：补充微信、影响力、下一步动作、优先级字典的测试用例、接口校验和 runbook 待验证项 | 已完成 |
| 2026-06-22 | QA 第四阶段：记录当前可用接口和前端字段适配测试回归结果，并预置联系人、活动、机会只读子资源接口验收清单 | 已完成 |
| 2026-06-22 | QA 第五阶段：验证客户联系人、活动、机会三个只读子资源接口，并抽查不存在客户响应 | 已完成 |
| 2026-06-22 | QA 第六阶段：验证客户任务、审批两个只读子资源接口，并抽查不存在客户响应 | 已完成 |
| 2026-06-22 | QA 第七阶段：准备客户树 / 客户详情从 Repository 切到 Mapper + MySQL 后的回归验收清单 | 已完成 |
| 2026-06-22 | QA 第八阶段：准备客户工作台从 `demoData.ts` 切到真实 HTTP 接口后的浏览器级 smoke 清单 | 已完成 |
| 2026-06-22 | QA 第九阶段：准备联调缺陷记录模板和测试数据矩阵 | 已完成 |
| 2026-06-22 | QA 第十阶段：执行后端第五阶段 A 客户树 / 客户详情 MySQL 读取回归 | 已完成 |
| 2026-06-22 | QA 第十一阶段：执行后端第五阶段 B 联系人 MySQL 读取回归 | 已完成 |
| 2026-06-22 | QA 第十二阶段：准备后端第五阶段 C 机会 MySQL 读取回归清单 | 已完成 |
| 2026-06-22 | QA 第十二阶段：执行后端第五阶段 C 机会 MySQL 读取回归 | 已完成 |
| 2026-06-22 | QA 第十三阶段：执行后端第五阶段 D 活动记录 MySQL 读取回归 | 已完成 |
| 2026-06-22 | QA 第十四阶段：准备后端第五阶段 E 任务 MySQL 读取回归清单 | 已完成 |
| 2026-06-22 | QA 第十四阶段：执行后端第五阶段 E 任务 MySQL 读取回归 | 已完成 |
| 2026-06-22 | QA 第十五阶段：执行后端第五阶段 F 审批 MySQL 读取回归 | 已完成 |
| 2026-06-22 | QA 第十六阶段：准备客户工作台真实接口页面级 smoke 清单 | 已完成 |
| 2026-06-22 | QA 第十六阶段：执行客户工作台真实接口页面级 smoke | 已完成，发现 2 个 P2 前端展示缺陷 |
| 2026-06-22 | QA 第十七阶段：准备前端联调缺陷复测清单和客户查重接口 smoke 待测清单 | 已完成，本轮未执行结果、未改业务代码 |
| 2026-06-22 | QA 第十八阶段：执行客户查重只读接口 smoke | 已完成，无新增接口缺陷 |
| 2026-06-22 | QA 第十九阶段：执行 BUG-CRM-002/003 前端修复复测 | 已完成，BUG-CRM-002/003 复测通过，可关闭 |
| 2026-06-23 | QA 下一阶段：执行活动记录新增写接口 smoke | 已完成，无新增缺陷，数据库无污染 |
| 2026-06-23 | QA 下一阶段：补充联系人一级模块与客户/组织节点分层验收清单 | 已完成，仅补测试用例和 runbook，不执行未完成页面或接口，不改业务代码 |
| 2026-06-23 | QA 下一阶段：补充阶段验收复核清单 / 验收口径差异检查 | 已完成，仅补复核 checklist；待前端/后端完成后执行，不误报通过 |
| 2026-06-23 | QA 下一阶段：修正真实客户派生验收口径 | 已完成，仅改 QA 文档；等待前端/后端实现后按新口径执行 SMOKE-074 到 SMOKE-079 |
| 2026-06-23 | QA PM 进度同步：补齐短状态和详细进度文档 | 已完成；PM 可通过 `docs/pm-status/qa.md` 快速判断阶段验收状态，通过 `docs/pm-progress/qa.md` 查看详细证据链 |
| 2026-06-23 | QA 下一阶段：执行 SMOKE-074 到 SMOKE-079 阶段验收 | 已完成；发现 2 个 P1 缺陷和 1 个 seed 覆盖缺口，不修改业务代码 |
| 2026-06-23 | QA 下一阶段：只复测 BUG-CRM-005 / SMOKE-077 | 已完成；BUG-CRM-005 复测通过，可关闭；BUG-CRM-004 保持待后端修复 |

### 后续待办

| 优先级 | 任务 | 状态 |
|---|---|---|
| P0 | 整理 CRM 一期整体测试范围 | 已完成第一版 |
| P0 | 编写客户管理模块测试用例 | 已完成第一版 |
| P0 | 编写联系人模块测试用例 | 已完成第一版 |
| P0 | 编写活动记录模块测试用例 | 已完成第一版 |
| P0 | 编写销售机会模块测试用例 | 已完成第一版 |
| P1 | 编写公海池测试用例 | 已完成第一版 |
| P1 | 编写任务与审批测试用例 | 已完成第一版 |
| P1 | 执行数据库冒烟 SQL 验证 | 已完成 |
| P1 | 执行前端页面冒烟测试 | 已完成单元测试；浏览器页面 smoke 待执行 |
| P2 | 后端接口完成后补充接口测试用例 | 首批只读接口已执行；写接口等待后端完成 |
| P2 | 新增字段 DTO / 数据库 / 页面展示联调验证 | 待执行，等待前后端和数据库字段实现 |
| P2 | 客户子资源只读接口验证 | 已完成 smoke；后续联调阶段继续回归 |
| P2 | 客户任务与审批只读接口验证 | 已完成 smoke；后续联调阶段继续回归 |
| P2 | 客户树 / 客户详情 MySQL 读取回归 | 已完成，SMOKE-021 到 SMOKE-025 均通过 |
| P2 | 联系人 MySQL 读取回归 | 已完成，SMOKE-032 到 SMOKE-034 均通过 |
| P2 | 机会 MySQL 读取回归 | 已完成，SMOKE-035 到 SMOKE-037 均通过 |
| P2 | 活动记录 MySQL 读取回归 | 已完成，SMOKE-038 到 SMOKE-040 均通过 |
| P2 | 任务 MySQL 读取回归 | 已完成，SMOKE-041 到 SMOKE-044 均通过 |
| P2 | 审批 MySQL 读取回归 | 已完成，SMOKE-045 到 SMOKE-048 均通过；客户 3 空审批为预期 seed 差异 |
| P2 | 客户工作台真实接口页面级 smoke | 已执行；SMOKE-049/050/051/053/055 通过，SMOKE-052/054 部分通过并记录 P2 前端展示缺陷 |
| P2 | 联调缺陷统一记录和定位 | 模板已完成；等待真实接口联调时使用 |
| P2 | 修复并复测客户工作台真实接口页面展示缺陷 | 已完成，SMOKE-056 到 SMOKE-060 均通过；BUG-CRM-002、BUG-CRM-003 可关闭 |
| P2 | 客户查重只读接口 smoke | 已完成，SMOKE-061 到 SMOKE-066 均通过；信用代码正向命中待 seed 样例补齐后加测 |
| P2 | 客户查重按钮接真实接口后的前端联调 | 待前端接入 `POST /api/customers/duplicate-check` 后执行页面级复测 |
| P2 | 活动记录新增写接口 smoke | 已完成，SMOKE-067 到 SMOKE-073 均通过；前端活动新增表单可进入真实接口页面联调 |
| P1 | 联系人一级模块验收用例 | 已执行；SMOKE-074/075 通过，SMOKE-076/077 失败并记录 BUG-CRM-004/005 |
| P1 | 客户/组织节点分层验收用例 | 已执行；SMOKE-078 部分通过，SMOKE-079 因缺少纯组织节点 seed 阻塞 / 覆盖缺口 |
| P1 | 阶段验收复核重点 | 已执行；联系人一级模块存在 P1 缺陷，客户/组织分层缺纯组织节点 seed 完整覆盖 |
| P1 | PM 视角 QA 短状态与详细进度 | 已完成；`docs/pm-status/qa.md` 和 `docs/pm-progress/qa.md` 已创建 |
| P1 | SMOKE-074 到 SMOKE-079 阶段验收复核 | 已执行；SMOKE-074/075 通过，SMOKE-076/077 失败，SMOKE-078/079 缺纯组织节点 seed 完整覆盖 |
| P2 | 前后端联调后补充联调测试记录 | 等待联调阶段 |

### 更新规则

每次完成一个任务后，需要同步更新：

1. `Last updated` 日期。
2. “已完成工作”表格，新增完成记录。
3. “后续待办”表格，更新任务状态。
4. 如果发现新的测试风险或缺陷，需要新增到对应测试文档或缺陷记录中。

---

## English Version

### Role

My role in this project is QA engineer. I am responsible for validating the CRM system from a testing perspective, including business flows, UI behavior, API integration, database correctness, and end-to-end quality.

In simple terms:

```text
Frontend engineers: build Vue pages and interactions
Backend engineers: build Spring Boot APIs and business logic
Database engineers: design MySQL tables and seed data
QA engineer: verifies pages, APIs, database data, and business flows
```

### What I Need To Do

1. Understand the business requirements and project documentation.
2. Identify test points for customers, contacts, activity records, opportunities, public pool, tasks, and approvals.
3. Write and maintain test cases, including happy paths, error paths, boundary cases, and permission scenarios.
4. Verify database schema, seed data, and smoke SQL against business expectations.
5. Validate frontend prototype pages, including display logic, filters, tabs, calculations, and interactions.
6. Run API tests and frontend-backend integration tests after backend APIs are ready.
7. Record defects with reproduction steps, expected results, and actual results.
8. Update this document after each completed QA task.

### Completed Work

| Date | Work Item | Result |
|---|---|---|
| 2026-06-22 | Reviewed initial project structure | Identified frontend, database, documentation, and test-related directories |
| 2026-06-22 | Read the CRM system overview document | Understood that phase one focuses on customer asset retention, activity tracking, and opportunity progress |
| 2026-06-22 | Read the technology selection document | Understood the recommended architecture: Vue 3 + Spring Boot monolith + MySQL |
| 2026-06-22 | Read the database environment document | Understood the MySQL Docker setup, connection details, initialization scripts, and smoke SQL |
| 2026-06-22 | Confirmed current QA responsibility | Confirmed that future work should focus on QA instead of frontend, backend, or database development ownership |
| 2026-06-22 | Created the QA worklog document | Created this file and will keep it updated after each completed task |
| 2026-06-22 | Wrote CRM phase-one P0 module test cases | Created `docs/crm-phase1-test-cases.md`, covering customer management, contacts, activity records, and opportunities |
| 2026-06-22 | Added database and frontend smoke test cases | Recorded database smoke and frontend page smoke checks in the test case document |
| 2026-06-22 | Ran frontend unit tests | Ran `npm test -- --run`; 3 test files / 5 tests passed |
| 2026-06-22 | Ran database smoke verification | MySQL container was healthy; `database/verify/smoke.sql` passed and core seed data was queryable |
| 2026-06-22 | Added CRM phase-one P1 test cases | Expanded `docs/crm-phase1-test-cases.md` to cover public pool, tasks, and approvals |
| 2026-06-22 | Prepared backend API test checklist | Added acceptance cases for `GET /api/health`, `GET /api/customers/tree`, and `GET /api/customers/{id}` |
| 2026-06-22 | Verified backend health API | `GET http://localhost:8080/api/health` returned 200 with `status=ok` and `service=crm-server` |
| 2026-06-22 | Ran phase-two regression checks | Re-ran frontend unit tests and database smoke: frontend 5 files / 8 tests passed, database smoke passed |
| 2026-06-22 | Created CRM smoke test runbook | Created `docs/crm-smoke-test-runbook.md` with local prerequisites, copyable commands, execution results, and troubleshooting notes |
| 2026-06-22 | Ran phase-three API smoke checks | `GET /api/health`, `GET /api/customers/tree`, and `GET /api/customers/3` all returned 200 with queryable customer tree and detail data |
| 2026-06-22 | Ran phase-three frontend and database smoke checks | Frontend `npm test -- --run` passed: 5 test files / 8 tests; database `smoke.sql` passed |
| 2026-06-22 | Synced phase-one field decisions into QA scope | Recorded customer WeChat info, contact WeChat, contact influence level, opportunity/task next action, and unified priority dictionary as phase-one scope |
| 2026-06-22 | Added new-field test cases and API checks | Updated `docs/crm-phase1-test-cases.md` with DTO / database / UI display checks for WeChat fields, influence level, nextAction, and priority |
| 2026-06-22 | Added new-field smoke pending checks | Updated `docs/crm-smoke-test-runbook.md` to include the new fields in future smoke verification |
| 2026-06-22 | Ran phase-four regression for currently available items | Ran `GET /api/health`, `GET /api/customers/tree`, `GET /api/customers/3`, and frontend `npm test -- --run`; all passed |
| 2026-06-22 | Prepared backend phase-three read subresource acceptance checklist | Added pending checks for customer contacts, activities, and opportunities subresource APIs in `docs/crm-smoke-test-runbook.md` |
| 2026-06-22 | Ran phase-five customer subresource API smoke | Verified customer 3 contacts, activities, and opportunities read APIs all returned 200 and key field checks passed |
| 2026-06-22 | Checked missing-customer subresource response | `GET /api/customers/999/contacts` returned 404 with `code/message/data` |
| 2026-06-22 | Ran phase-six task and approval API smoke | Verified customer 3 tasks and approvals read APIs returned 200; `priority`, `nextAction`, and approval key fields passed checks |
| 2026-06-22 | Checked missing-customer task and approval responses | `GET /api/customers/999/tasks` and `GET /api/customers/999/approvals` both returned 404 with `code/message/data` |
| 2026-06-22 | Prepared phase-seven MySQL read regression checklist | Added pending backend phase-five A customer tree / customer detail MySQL read regression checklist to `docs/crm-smoke-test-runbook.md` |
| 2026-06-22 | Prepared phase-nine integration defect template and test data matrix | Created `docs/crm-integration-defect-template.md` with standardized defect fields, customer test data matrix, and diagnosis paths |
| 2026-06-22 | Ran phase-ten MySQL read regression | Verified `GET /api/health`, customer tree, customer 3, customer 7, and customer 999; SMOKE-021 through SMOKE-025 all passed |
| 2026-06-22 | Ran phase-eleven contact MySQL read regression | Verified `GET /api/health`, customer 3 contacts, and customer 999 contacts; SMOKE-032 through SMOKE-034 all passed with no new defects |
| 2026-06-22 | Prepared phase-twelve opportunity MySQL read regression checklist | Added SMOKE-035 through SMOKE-037 to `docs/crm-smoke-test-runbook.md`; all are pending until backend phase-five C is complete |
| 2026-06-22 | Ran phase-twelve opportunity MySQL read regression | Verified `GET /api/health`, customer 3 opportunities, and customer 999 opportunities; SMOKE-035 through SMOKE-037 all passed with no new defects |
| 2026-06-22 | Ran phase-thirteen activity MySQL read regression | Verified `GET /api/health`, customer 3 activities, and customer 999 activities; SMOKE-038 through SMOKE-040 all passed with no new defects |
| 2026-06-22 | Prepared phase-fourteen task MySQL read regression checklist | Added SMOKE-041 through SMOKE-044 to `docs/crm-smoke-test-runbook.md`; all are pending until backend phase-five E is complete |
| 2026-06-22 | Ran phase-fourteen task MySQL read regression | Verified `GET /api/health`, customer 3 tasks, customer 7 tasks, and customer 999 tasks; SMOKE-041 through SMOKE-044 all passed with no new defects |
| 2026-06-22 | Ran phase-fifteen approval MySQL read regression | Verified `GET /api/health`, customer 5 approvals, customer 3 empty approvals, and customer 999 approvals; SMOKE-045 through SMOKE-048 all passed with no new defects |
| 2026-06-22 | Prepared phase-sixteen customer workspace real API browser smoke checklist | Added SMOKE-049 through SMOKE-055 to `docs/crm-smoke-test-runbook.md`; all are pending until backend finishes Mapper temporary decoding cleanup and restarts the container |
| 2026-06-22 | Ran phase-sixteen customer workspace real API browser smoke | Executed SMOKE-049 through SMOKE-055; customer tree, customer 3 detail, contacts, activities, customer 3 approval empty state, customer 5 approval, and 404 error state are usable; found two P2 frontend display defects: BUG-CRM-002 and BUG-CRM-003 |
| 2026-06-22 | Prepared phase-seventeen frontend defect retest and customer duplicate-check API smoke checklist | Added SMOKE-056 through SMOKE-066 to `docs/crm-smoke-test-runbook.md`; all are pending until frontend fixes or backend duplicate-check API completion |
| 2026-06-22 | Ran phase-eighteen customer duplicate-check read API smoke | Executed SMOKE-061 through SMOKE-066; name+parent, mobile, short-name weak match, no-duplicate, missing fields, edit self-exclusion, and customer 999 readable error passed; credit-code positive hit remains a seed sample gap |
| 2026-06-22 | Ran phase-nineteen BUG-CRM-002/003 frontend fix retest | Executed SMOKE-056 through SMOKE-060; real API mode now displays opportunity `nextAction`, task `priority/nextAction`, and approval `applyTime`; default mock mode and real API error state did not regress |
| 2026-06-23 | Ran create-activity write API smoke | Executed SMOKE-067 through SMOKE-073; created and read back a customer 3 activity, verified main/relation database rows, confirmed negative 400/404 cases created no rows, and cleanup left zero activity/relation residue |
| 2026-06-23 | Added acceptance checklist for top-level contacts and customer-vs-organization node separation | Updated `docs/crm-phase1-test-cases.md` and `docs/crm-smoke-test-runbook.md`; added top-level contacts test cases, customer-vs-organization acceptance scope, and pending SMOKE-074 through SMOKE-079 |
| 2026-06-23 | Added stage acceptance review focus checklist | Added `Stage Acceptance Review Focus` to `docs/crm-smoke-test-runbook.md`; covers top-level Contacts entry, contact list fields, create-contact preview, owning-customer selection, customer tree/statistics separation, and contact consistency; all items remain pending |
| 2026-06-23 | Corrected real-customer derivation acceptance scope | Updated `docs/crm-phase1-test-cases.md` and `docs/crm-smoke-test-runbook.md` to the latest PM rule: real customers require direct business interaction evidence from contacts/activities/opportunities/tasks/approvals/public-pool records; `ownerName/ownerUserId` and customer type `水厂/公司` are display/classification fields only |
| 2026-06-23 | Added PM-facing QA status and detailed progress documents | Created `docs/pm-status/qa.md` and `docs/pm-progress/qa.md`; no page/API/database tests were executed and no business code was changed this round |
| 2026-06-23 | Executed SMOKE-074 through SMOKE-079 stage acceptance | SMOKE-074/075 passed; SMOKE-076/077 failed and BUG-CRM-004/005 were recorded; SMOKE-078/079 are partially verified / blocked by missing pure organization-node seed |
| 2026-06-23 | Retested BUG-CRM-005 / SMOKE-077 frontend display consistency | Passed; customer detail contact tab now shows latest follow-up/activity consistently with the global contact list; BUG-CRM-004 was not retested this round |

### Current Round Goal

| Date | Goal | Status |
|---|---|---|
| 2026-06-22 | QA phase two: add P1 public pool, task and approval test cases, and prepare backend API test checklist | Completed |
| 2026-06-22 | QA phase three: turn the API checklist into an executable smoke test runbook and record current command results | Completed |
| 2026-06-22 | QA field-decision sync: add test cases, API checks, and runbook pending checks for WeChat, influence level, next action, and priority dictionary | Completed |
| 2026-06-22 | QA phase four: record regression results for currently available APIs and frontend field-adaptation tests, and prepare acceptance checklist for contact, activity, and opportunity read subresource APIs | Completed |
| 2026-06-22 | QA phase five: verify customer contacts, activities, and opportunities read subresource APIs, plus missing-customer response | Completed |
| 2026-06-22 | QA phase six: verify customer tasks and approvals read subresource APIs, plus missing-customer response | Completed |
| 2026-06-22 | QA phase seven: prepare customer tree / customer detail regression checklist for Repository to Mapper + MySQL switch | Completed |
| 2026-06-22 | QA phase eight: prepare browser-level smoke checklist for customer workspace switching from `demoData.ts` to real HTTP APIs | Completed |
| 2026-06-22 | QA phase nine: prepare integration defect template and test data matrix | Completed |
| 2026-06-22 | QA phase ten: run backend phase-five A customer tree / customer detail MySQL read regression | Completed |
| 2026-06-22 | QA phase eleven: run backend phase-five B contact MySQL read regression | Completed |
| 2026-06-22 | QA phase twelve: prepare backend phase-five C opportunity MySQL read regression checklist | Completed |
| 2026-06-22 | QA phase twelve: run backend phase-five C opportunity MySQL read regression | Completed |
| 2026-06-22 | QA phase thirteen: run backend phase-five D activity MySQL read regression | Completed |
| 2026-06-22 | QA phase fourteen: prepare backend phase-five E task MySQL read regression checklist | Completed |
| 2026-06-22 | QA phase fourteen: run backend phase-five E task MySQL read regression | Completed |
| 2026-06-22 | QA phase fifteen: run backend phase-five F approval MySQL read regression | Completed |
| 2026-06-22 | QA phase sixteen: prepare customer workspace real API browser smoke checklist | Completed |
| 2026-06-22 | QA phase sixteen: run customer workspace real API browser smoke | Completed with two P2 frontend display defects |
| 2026-06-22 | QA phase seventeen: prepare frontend integration defect retest checklist and customer duplicate-check API smoke checklist | Completed; no execution results and no business code changes this round |
| 2026-06-22 | QA phase eighteen: run customer duplicate-check read API smoke | Completed with no new API defects |
| 2026-06-22 | QA phase nineteen: run BUG-CRM-002/003 frontend fix retest | Completed; BUG-CRM-002/003 passed retest and are ready to close |
| 2026-06-23 | QA next phase: run create-activity write API smoke | Completed with no new defects and no database pollution |
| 2026-06-23 | QA next phase: add acceptance checklist for top-level contacts and customer-vs-organization node separation | Completed; documentation only, no unfinished page/API execution and no business code changes |
| 2026-06-23 | QA next phase: add stage acceptance review checklist / acceptance-scope difference check | Completed; checklist only, pending execution until frontend/backend completion |
| 2026-06-23 | QA next phase: correct real-customer derivation acceptance scope | Completed; QA documentation only, pending SMOKE-074 through SMOKE-079 execution after frontend/backend implementation |
| 2026-06-23 | QA PM progress sync: add short status and detailed progress documents | Completed; PM can use `docs/pm-status/qa.md` for quick status and `docs/pm-progress/qa.md` for the detailed QA evidence chain |
| 2026-06-23 | QA next phase: execute SMOKE-074 through SMOKE-079 stage acceptance | Completed; found two P1 defects and one seed coverage gap, with no business code changes |
| 2026-06-23 | QA next phase: retest only BUG-CRM-005 / SMOKE-077 | Completed; BUG-CRM-005 passed retest and is ready to close; BUG-CRM-004 remains pending backend fix |

### Next Tasks

| Priority | Task | Status |
|---|---|---|
| P0 | Define the overall CRM phase-one test scope | First version completed |
| P0 | Write customer management test cases | First version completed |
| P0 | Write contact module test cases | First version completed |
| P0 | Write activity record test cases | First version completed |
| P0 | Write opportunity module test cases | First version completed |
| P1 | Write public pool test cases | First version completed |
| P1 | Write task and approval test cases | First version completed |
| P1 | Run database smoke SQL verification | Completed |
| P1 | Run frontend page smoke testing | Unit tests completed; browser page smoke pending |
| P2 | Add API test cases after backend APIs are ready | Initial read APIs executed; waiting for backend write APIs |
| P2 | Verify new fields across DTO / database / page display | Pending; waiting for frontend, backend, and database field implementation |
| P2 | Verify customer read subresource APIs | Smoke completed; continue regression during integration |
| P2 | Verify customer task and approval read APIs | Smoke completed; continue regression during integration |
| P2 | Verify customer tree / customer detail MySQL read regression | Completed; SMOKE-021 through SMOKE-025 all passed |
| P2 | Verify contact MySQL read regression | Completed; SMOKE-032 through SMOKE-034 all passed |
| P2 | Verify opportunity MySQL read regression | Completed; SMOKE-035 through SMOKE-037 all passed |
| P2 | Verify activity MySQL read regression | Completed; SMOKE-038 through SMOKE-040 all passed |
| P2 | Verify task MySQL read regression | Completed; SMOKE-041 through SMOKE-044 all passed |
| P2 | Verify approval MySQL read regression | Completed; SMOKE-045 through SMOKE-048 all passed; customer 3 empty approvals are an expected seed difference |
| P2 | Run customer workspace real API browser smoke | Executed; SMOKE-049/050/051/053/055 passed, SMOKE-052/054 partially passed with P2 frontend display defects |
| P2 | Use standardized integration defect logging and diagnosis | Template completed; ready for real API integration |
| P2 | Fix and retest customer workspace real API page display defects | Completed; SMOKE-056 through SMOKE-060 passed, and BUG-CRM-002 / BUG-CRM-003 are ready to close |
| P2 | Smoke-test customer duplicate-check read API | Completed; SMOKE-061 through SMOKE-066 passed, with credit-code positive hit pending seed sample coverage |
| P2 | Frontend integration after duplicate-check button switches to real API | Pending frontend integration with `POST /api/customers/duplicate-check`, then run page-level retest |
| P2 | Smoke-test create-activity write API | Completed; SMOKE-067 through SMOKE-073 passed; frontend create-activity form can proceed to real API page integration |
| P1 | Top-level contacts module acceptance cases | Executed; SMOKE-074/075 passed, while SMOKE-076/077 failed with BUG-CRM-004/005 |
| P1 | Customer-vs-organization node separation acceptance cases | Executed; SMOKE-078 partially passed, while SMOKE-079 is blocked / coverage-limited by missing pure organization-node seed |
| P1 | Stage acceptance review focus | Executed; top-level Contacts still has P1 defects, and customer-vs-organization separation needs pure organization-node seed coverage |
| P1 | PM-facing QA short status and detailed progress | Completed; `docs/pm-status/qa.md` and `docs/pm-progress/qa.md` have been created |
| P1 | SMOKE-074 through SMOKE-079 stage acceptance review | Executed; SMOKE-074/075 passed, SMOKE-076/077 failed, and SMOKE-078/079 lack full coverage until a pure organization-node seed exists |
| P2 | Add integration test records after frontend-backend integration starts | Waiting for integration stage |

### Update Rules

After each completed task, update:

1. The `Last updated` date.
2. The `Completed Work` table with a new completion record.
3. The `Next Tasks` table with the latest task status.
4. Any new test risks or defects in the related test document or defect record.

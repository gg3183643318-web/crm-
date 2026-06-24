# QA PM Progress / QA 详细进度

## 基本信息

- 最后更新时间：2026-06-23 16:42 CST
- 负责范围：CRM 一期测试用例、接口 smoke、页面 smoke、数据库验证记录、联调缺陷模板、阶段验收口径。
- 不负责范围：前端业务代码、Spring Boot 后端实现、MySQL schema/seed 开发。
- 当前工作状态：BUG-CRM-005 / SMOKE-077 已复测通过；BUG-CRM-004 仍待后端修复，纯组织节点 seed 覆盖仍待补齐。

## 当前整体状态

QA 侧已完成一期核心模块的测试标准、runbook 和大部分已交付接口的回归验证。可以类比成 Java 项目里 Controller、Service、Mapper 都逐步接入后，QA 已经把已完成接口跑过 smoke，并把未完成 Controller 的验收清单先写好。

当前阶段验收还不能由 QA 宣布完全通过。前端/后端已到可联调状态，QA 已执行 SMOKE-074 到 SMOKE-079，结果如下：

- 联系人一级模块入口、全局联系人列表、新增联系人本地预览通过。
- `GET /api/contacts` 查询参数过滤失败，记录 BUG-CRM-004。
- BUG-CRM-005 已复测通过：客户详情联系人 tab 与全局联系人列表均展示“最近跟进/活动”。
- 客户树分层字段和页面标签可见，但当前 seed 没有纯组织节点，SMOKE-078 / SMOKE-079 只能部分验证。

## 已完成文档

- `docs/qa-worklog.md`：QA 双语工作记录，持续记录每轮目标、已完成项和后续待办。
- `docs/crm-phase1-test-cases.md`：CRM 一期测试用例，覆盖 P0/P1 模块、字段决策、联系人一级模块、客户/组织节点分层。
- `docs/crm-smoke-test-runbook.md`：本地 smoke SOP，覆盖 SMOKE-001 到 SMOKE-079。
- `docs/crm-integration-defect-template.md`：联调缺陷记录模板和测试数据矩阵。
- `docs/pm-status/qa.md`：PM 短状态，本轮新增。
- `docs/pm-progress/qa.md`：PM 详细进度，本轮新增。

## 已执行验证结果

### 1. 基础验证

- 前端单元测试曾多轮执行通过，最近 QA 记录中已覆盖字段适配、真实接口页面回归和缺陷复测。
- 数据库 smoke 曾执行通过，核心客户、联系人、活动、机会、任务、审批 seed 可查询。
- 后端健康检查 `GET /api/health` 在多轮接口回归中通过。

### 2. MySQL 读取回归

- SMOKE-021 到 SMOKE-025：客户树 / 客户详情 MySQL 读取回归通过。
- SMOKE-032 到 SMOKE-034：联系人 MySQL 读取回归通过。
- SMOKE-035 到 SMOKE-037：机会 MySQL 读取回归通过。
- SMOKE-038 到 SMOKE-040：活动记录 MySQL 读取回归通过。
- SMOKE-041 到 SMOKE-044：任务 MySQL 读取回归通过。
- SMOKE-045 到 SMOKE-048：审批 MySQL 读取回归通过。

### 3. 页面真实接口 smoke 与缺陷复测

- SMOKE-049 到 SMOKE-055：客户工作台真实接口页面级 smoke 已执行。
- 发现过两个 P2 前端展示缺陷：
  - BUG-CRM-002：机会 `nextAction`、任务 `priority/nextAction` 展示缺失。
  - BUG-CRM-003：审批 `applyTime` 展示缺失。
- SMOKE-056 到 SMOKE-060：前端修复后复测通过，BUG-CRM-002 / BUG-CRM-003 可关闭。

### 4. 客户查重接口

- SMOKE-061 到 SMOKE-066 已通过。
- 已覆盖名称 + 上级、手机号、简称弱匹配、无重复、缺字段可读提示、编辑排除自身和不存在客户 ID。
- 统一社会信用代码正向命中因当前 seed 无非空样例，记录为 seed 覆盖缺口，不作为接口失败。

### 5. 活动新增写接口

- SMOKE-067 到 SMOKE-073 已通过。
- 成功创建客户 3 活动并读回，验证主表和联系人关联表。
- 负例覆盖非法活动类型、联系人不属于客户、客户 999。
- cleanup 只删除本轮唯一测试数据，清理后主表和关联表残留为 0。
- 已知格式点：活动新增接口接受 `yyyy-MM-dd HH:mm`；带秒的 `yyyy-MM-dd HH:mm:ss` 返回 400。

### 6. 联系人一级模块与客户/组织分层验收

- SMOKE-074：通过。默认 mock 页面 `http://localhost:5174/` 有一级“联系人”导航、全局联系人列表、联系人关键字段和“新增联系人”入口。
- SMOKE-075：通过。新增联系人弹窗有必填校验；选择 `中心城水厂` 后可生成本地待保存预览，页面明确不请求后端联系人写接口。
- SMOKE-076：失败。`GET /api/contacts` 返回 200 且字段完整，但 `customerId=3` 和 `keyword=徐耀琳` 查询参数未过滤，详见 BUG-CRM-004。
- SMOKE-077：复测通过。真实接口模式 `http://localhost:5175/` 下，全局联系人列表和客户 3 详情联系人 tab 均展示“最近跟进/活动”；徐耀琳、邓海波均为 `2026-06-07 21:49`。
- SMOKE-078：部分通过。客户树 DTO 返回 `nodeType/isRealCustomer/contactCount/hasBusinessActivity`，页面显示“真实客户”；客户 1/2 为真实客户可由活动/机会证明。
- SMOKE-079：阻塞 / 覆盖缺口。当前 8 个节点均有直接业务证据，缺少纯组织节点 seed，无法验证组织节点统计排除。

## 当前待执行验收

| 编号 | 验收点 | 当前状态 |
|---|---|---|
| SMOKE-074 | 联系人一级模块 mock 页面入口和列表 | 已通过 |
| SMOKE-075 | 新增联系人本地待保存预览 | 已通过 |
| SMOKE-076 | `GET /api/contacts` 全局联系人接口 | 失败，BUG-CRM-004 |
| SMOKE-077 | 客户详情联系人 tab 与全局联系人列表一致性 | 复测通过，BUG-CRM-005 可关闭 |
| SMOKE-078 | 客户树组织节点和真实客户视觉/字段区分 | 部分通过，缺纯组织节点 seed |
| SMOKE-079 | 客户统计不把组织节点计入真实客户 | 阻塞 / 覆盖缺口，缺纯组织节点 seed |

## 最新验收口径

真实客户判定口径已经按 PM 最新规则收紧：

- `isRealCustomer=true`：必须有直接业务互动证据，即联系人 OR 活动 OR 机会 OR 任务 OR 审批 OR 公海记录。
- `ORGANIZATION`：没有上述直接业务互动证据的集团、水司、目录节点。
- `ownerName/ownerUserId`：只作为负责人/归属展示字段，不能单独计入真实客户。
- 客户类型 `水厂/公司`：只作为展示/分类字段，不能单独计入真实客户。
- 如果当前 seed 里 `龙岗水务集团`、`龙城水务` 仍被判定为 `CUSTOMER`，QA 需要验证原因是否来自直接业务记录，而不是 owner 或客户类型。

## 风险与问题

### P1 阶段验收风险

SMOKE-077 已复测通过，联系人页面展示一致性缺陷已闭环；SMOKE-076 / BUG-CRM-004 仍失败，QA 不建议 PM 宣布联系人接口验收完全通过。

### 口径一致性风险

如果前端或后端继续把 `ownerName/ownerUserId`、负责人维护、客户类型 `水厂/公司` 当作真实客户依据，QA 会按最新口径判定失败。

### seed 解释风险

客户树里集团/水司节点是否为 `CUSTOMER`，必须回到直接业务证据判断。本轮已抽查：客户 1 有活动 `305` 和机会 `204`，客户 2 有机会 `205`，因此当前 `龙岗水务集团`、`龙城水务` 显示真实客户是 seed 事实，不是 owner 或客户类型单独导致。

### seed 覆盖缺口

- 客户查重统一社会信用代码正向命中缺少非空 seed 样例。
- 客户/组织节点分层缺少纯组织节点 seed，导致 SMOKE-078 / SMOKE-079 无法验证 `ORGANIZATION` 正向展示和统计排除。

## 需要用户或 PM 决策

### 决策 1：阶段验收门槛

- 问题：是否把 SMOKE-074 到 SMOKE-079 设为本阶段验收必过门槛？
- 方案 A：设为必过门槛。
- 方案 B：只作为后续回归项，不阻塞阶段验收。
- QA 推荐：方案 A。
- 不决策影响：PM 难以判断用户反馈是否真正闭环。

### 决策 2：信用代码 seed 样例

- 问题：是否补充统一社会信用代码非空客户 seed，用于正向查重覆盖？
- 方案 A：数据库线程补充 seed 后 QA 加测。
- 方案 B：暂记为覆盖缺口，后续再补。
- QA 推荐：方案 A，但不阻塞联系人/客户分层验收。
- 不决策影响：信用代码正向命中长期只能停留在接口能力声明，缺少 QA 实证。

### 决策 3：客户树分层字段来源

- 问题：长期由后端返回 `nodeType/isRealCustomer`，还是由前端按 signals 派生？
- 方案 A：后端返回明确字段，前端直接展示。
- 方案 B：前端继续按联系人/活动/机会/任务/审批/公海记录 signals 派生。
- QA 推荐：长期采用方案 A，短期可接受方案 B 但必须文档化。
- 不决策影响：前后端统计口径可能不一致，验收时定位成本高。

## 下一步计划

1. 后端修复 BUG-CRM-004 后，复测 SMOKE-076。
2. 数据库或后端补充纯组织节点 seed 后，复测 SMOKE-078 / SMOKE-079。
3. 保留“SMOKE-074 到 SMOKE-079 是否作为阶段验收必过门槛”的用户决策项。

## 参考文档

- `docs/qa-worklog.md`
- `docs/crm-phase1-test-cases.md`
- `docs/crm-smoke-test-runbook.md`
- `docs/crm-integration-defect-template.md`

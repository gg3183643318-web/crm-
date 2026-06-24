# CRM Integration Defect Template / CRM 联调缺陷记录模板

Last updated: 2026-06-22

### BUG-CRM-004: 全局联系人接口查询参数未生效

```text
缺陷编号：BUG-CRM-004
发现日期：2026-06-23
模块：联系人
接口 / 页面：GET /api/contacts
前置数据：后端 http://localhost:8080，MySQL seed 当前 7 个联系人
复现步骤：
1. 执行 curl -i --max-time 5 http://localhost:8080/api/contacts。
2. 执行 curl -i --max-time 5 "http://localhost:8080/api/contacts?customerId=3"。
3. 执行 curl -i --max-time 5 --get --data-urlencode "keyword=徐耀琳" http://localhost:8080/api/contacts。
期望结果：
基础列表返回统一 JSON 和联系人字段；customerId=3 只返回客户 3 联系人；keyword=徐耀琳 只返回匹配联系人。
实际结果：
三个请求均返回 HTTP 200 和统一 JSON，但 customerId=3、keyword=徐耀琳 都返回 7 个全量联系人，包含客户 4/6/7/8 的联系人。
截图 / 响应片段：
GET /api/contacts?customerId=3 返回 data 中包含 customerId=4 张祥社、customerId=6 张庆红、customerId=7 王主任、customerId=8 陈经理。
GET /api/contacts --data-urlencode keyword=徐耀琳 同样返回 7 个全量联系人。
严重级别：P1
责任角色：后端
当前状态：新建
备注：SMOKE-076 失败。基础字段完整，问题集中在查询参数未参与过滤；类似 Controller 收到 request parameter 后 Service / Mapper 没用上。
```

```text
Defect ID: BUG-CRM-004
Date Found: 2026-06-23
Module: Contacts
API / Page: GET /api/contacts
Test Data: Backend http://localhost:8080, current MySQL seed has 7 contacts
Steps:
1. Run curl -i --max-time 5 http://localhost:8080/api/contacts.
2. Run curl -i --max-time 5 "http://localhost:8080/api/contacts?customerId=3".
3. Run curl -i --max-time 5 --get --data-urlencode "keyword=徐耀琳" http://localhost:8080/api/contacts.
Expected Result:
The base list returns unified JSON and contact fields; customerId=3 returns only customer 3 contacts; keyword=徐耀琳 returns only matched contacts.
Actual Result:
All three requests return HTTP 200 and unified JSON, but customerId=3 and keyword=徐耀琳 both return all 7 contacts, including contacts from customers 4/6/7/8.
Screenshot / Response Snippet:
GET /api/contacts?customerId=3 includes customerId=4 张祥社, customerId=6 张庆红, customerId=7 王主任, and customerId=8 陈经理.
GET /api/contacts with URL-encoded keyword=徐耀琳 also returns all 7 contacts.
Severity: P1
Owner Role: Backend
Status: New
Notes: SMOKE-076 failed. Fields are complete; the issue is that query parameters are not applied, similar to request parameters reaching Controller but not being used by Service / Mapper.
```

### BUG-CRM-005: 客户详情联系人 tab 缺少最近跟进/活动字段

```text
缺陷编号：BUG-CRM-005
发现日期：2026-06-23
模块：联系人 / 客户工作台
接口 / 页面：真实接口模式 http://localhost:5175/，联系人一级模块 + 客户详情联系人 tab
前置数据：客户 3 中心城水厂，联系人 徐耀琳 / 邓海波，后端 GET /api/contacts 返回 latestActivityTime
复现步骤：
1. 打开 http://localhost:5175/。
2. 进入一级“联系人”模块，查看客户 3 的徐耀琳、邓海波。
3. 返回客户工作台，打开客户 3 的“联系人 (3)”tab。
4. 对比同一联系人字段。
期望结果：
同一联系人在全局联系人列表和客户详情联系人 tab 中姓名、所属客户、手机号、微信、职务/角色、影响力、最近跟进/活动保持一致。
实际结果：
全局联系人列表展示“最近跟进/活动”，例如徐耀琳 2026-06-07 21:49；客户详情联系人 tab 展示姓名、角色、部门、职务、手机号、微信、影响力、主要联系人，但没有最近跟进/活动列。
截图 / 响应片段：
全局联系人列表行：徐耀琳 / 中心城水厂 / 13713917218 / xyl-water / 影响人 / 2026-06-07 21:49。
客户详情联系人 tab 行：徐耀琳 / 管网部部长 / 管网部 / 部长 / 13713917218 / xyl-water / 影响人 / 否，缺少最近跟进/活动。
严重级别：P1
责任角色：前端
当前状态：复测通过，可关闭
复测记录：2026-06-23 16:42 CST 只复测 BUG-CRM-005 / SMOKE-077。真实接口模式 `http://localhost:5175/` 下，全局联系人列表和客户 3 详情联系人 tab 均展示“最近跟进/活动”；徐耀琳行展示 `13713917218 / xyl-water / 影响人 / 2026-06-07 21:49`，邓海波行展示 `13691768203 / 关键决策人 / 2026-06-07 21:49`。
备注：SMOKE-077 复测通过。后端 BUG-CRM-004 查询过滤问题本轮未复测，仍单独保留。
```

```text
Defect ID: BUG-CRM-005
Date Found: 2026-06-23
Module: Contacts / customer workspace
API / Page: Real API mode http://localhost:5175/, top-level Contacts module + customer detail contact tab
Test Data: Customer 3 Central City Water Plant, contacts Xu Yaolin / Deng Haibo, backend GET /api/contacts returns latestActivityTime
Steps:
1. Open http://localhost:5175/.
2. Open the top-level Contacts module and inspect customer 3 contacts Xu Yaolin and Deng Haibo.
3. Return to customer workspace and open customer 3 "Contacts (3)" tab.
4. Compare fields for the same contacts.
Expected Result:
The same contact keeps consistent name, owning customer, mobile, WeChat, title/role, influence level, and latest follow-up/activity in both views.
Actual Result:
The global contact list shows latest follow-up/activity, for example Xu Yaolin 2026-06-07 21:49. The customer detail contact tab shows name, role, department, title, mobile, WeChat, influence level, and primary flag, but no latest follow-up/activity column.
Screenshot / Response Snippet:
Global list row: Xu Yaolin / Central City Water Plant / 13713917218 / xyl-water / 影响人 / 2026-06-07 21:49.
Customer detail tab row: 徐耀琳 / 管网部部长 / 管网部 / 部长 / 13713917218 / xyl-water / 影响人 / 否, missing latest follow-up/activity.
Severity: P1
Owner Role: Frontend
Status: Retest passed, ready to close
Retest Record: On 2026-06-23 16:42 CST, only BUG-CRM-005 / SMOKE-077 was retested. In real API mode `http://localhost:5175/`, both the global contact list and customer 3 detail contact tab display latest follow-up/activity; Xu Yaolin shows `13713917218 / xyl-water / 影响人 / 2026-06-07 21:49`, and Deng Haibo shows `13691768203 / 关键决策人 / 2026-06-07 21:49`.
Notes: SMOKE-077 passed retest. Backend BUG-CRM-004 query filtering was not retested in this round and remains open separately.
```

---

## 中文版

### 1. 用途

本文件用于前后端真实接口联调时统一记录缺陷和测试数据，避免每个人各记各的，最后分不清问题在页面、API、Service、Mapper 还是 seed 数据。

类比 Java 后端定位链路：

```text
页面展示
  -> API client / DTO adapter
  -> Controller
  -> Service
  -> Mapper SQL
  -> MySQL seed / schema
```

### 2. 缺陷记录模板

| 字段 | 填写说明 |
|---|---|
| 缺陷编号 | 例如 `BUG-CRM-001` |
| 发现日期 | 例如 `2026-06-22` |
| 模块 | 客户树 / 客户详情 / 联系人 / 活动 / 机会 / 任务 / 审批 / 公海池 |
| 接口 / 页面 | 例如 `GET /api/customers/3` 或客户工作台联系人页签 |
| 前置数据 | 使用的客户 ID、账号角色、seed 版本、接口环境 |
| 复现步骤 | 1、2、3 分步骤写清楚 |
| 期望结果 | 按测试用例或 runbook 应该出现的结果 |
| 实际结果 | 实际页面、接口响应、数据库查询结果 |
| 截图 / 响应片段 | 粘贴截图路径、HTTP 响应 JSON、Console 报错或 SQL 结果 |
| 严重级别 | P0 阻塞上线 / P1 核心流程错误 / P2 一般功能错误 / P3 文案或展示问题 |
| 责任角色 | 前端 / 后端 / 数据库 / 产品确认 / QA 复核 |
| 当前状态 | 新建 / 定位中 / 已修复待复测 / 复测通过 / 暂不处理 |
| 备注 | 关联任务、PR、提交记录或补充说明 |

### 3. 缺陷记录示例

```text
缺陷编号：BUG-CRM-001
模块：客户详情
接口 / 页面：GET /api/customers/3 + 客户工作台详情卡
前置数据：客户 3，中心城水厂，真实接口模式
复现步骤：
1. 启动前端真实接口模式。
2. 打开客户工作台。
3. 点击中心城水厂。
期望结果：详情卡展示中心城水厂基础信息和客户微信折叠值。
实际结果：接口返回了微信字段，但页面显示 undefined。
截图 / 响应片段：粘贴接口 JSON 和页面截图。
严重级别：P2
责任角色：前端
当前状态：新建
备注：疑似 DTO adapter 未映射 customerWechatSummary。
```

### 4. 测试数据矩阵

| 客户 ID | 客户名称 | 适合测试 | 重点说明 |
|---:|---|---|---|
| 1 | 龙岗水务集团 | 客户树根节点、集团层级、上级为空 | 用于验证树形结构根节点和集团级客户展示 |
| 2 | 龙城水务 | 客户树中间节点、水司层级、父子关系 | 用于验证 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` 中间层 |
| 3 | 中心城水厂 | 主链路详情、联系人、活动、机会、任务、审批 | 主力联调数据；适合测详情页五个区域和字段映射 |
| 5 | 横岗水司 | 公海状态、负责人为空、审批或公海差异 | 用于验证公海客户、空负责人、状态标签 |
| 6 | 荷坳水厂 | 待分配状态、离职继承来源、下级客户 | 用于验证待分配、继承来源和空负责人场景 |
| 7 | 武汉某水务公司 | MySQL seed 识别、新增 seed 数据、非旧内存 demo | 特别标注：用于证明数据来自 MySQL seed，不是旧内存数据 |
| 8 | 待确认 seed 客户 | 审批 seed 差异、边界数据、空态对比 | 用于配合客户 5/6 验证审批 seed 差异；名称以数据库最终 seed 为准 |
| 999 | 不存在客户 | 404、错误提示、页面容错 | 特别标注：用于统一 404 JSON 和前端失败空态验证 |

### 5. 重点数据说明

- 客户 `3` 是主链路详情客户，优先用于客户详情、联系人、活动、机会、任务、审批联调。
- 客户 `7` 是 MySQL seed 证明数据，用于确认后端已从旧内存 Repository 切到 Mapper + MySQL。
- 客户 `999` 是不存在客户，用于验证 HTTP 404、统一 JSON、页面不白屏。
- 客户 `5 / 6 / 8` 用于审批、公海、待分配、seed 差异类验证，适合发现状态和空值处理问题。

### 6. 常见定位路径

| 问题类型 | 表现 | 优先找谁 | 定位建议 |
|---|---|---|---|
| 页面问题 | 接口数据正确，但页面不显示、显示 undefined、样式错乱 | 前端 | 查 Vue 页面、API client、DTO adapter、字段命名映射 |
| API 字段问题 | 页面按字段取值，但接口缺字段、字段名不一致、空值不统一 | 后端 | 查 Controller 响应 DTO、Service 组装逻辑、字段命名 |
| Mapper SQL 问题 | 接口有字段但值错、关联数据缺失、数量不对 | 后端 + 数据库 | 查 Mapper SQL、JOIN 条件、where 条件、排序 |
| Seed 数据问题 | SQL 和接口都正常，但测试数据不符合预期 | 数据库 | 查 `database/init` seed、字段值、关联 ID |
| 规则未确认 | 重复微信、旧优先级兼容、影响力枚举展示有争议 | 产品 / 项目经理 | 先确认规则，再判断是否缺陷 |
| QA 误判 | 文档预期和最新需求不一致 | QA | 更新测试用例、runbook、缺陷模板 |

### 7. 严重级别建议

| 级别 | 定义 | 示例 |
|---|---|---|
| P0 | 阻塞主流程或无法进入系统 | 客户工作台白屏、核心接口全部 500 |
| P1 | 核心业务错误，影响主要验收 | 客户树层级错误、客户详情读错客户、任务审批数据串客户 |
| P2 | 单点功能错误，有替代路径 | 微信字段不展示、审批 remark 丢失、空态文案错误 |
| P3 | 轻微展示或文案问题 | 标签颜色、文案标点、列宽问题 |

---

## 实际缺陷记录 / Actual Defect Records

### BUG-CRM-002: 客户工作台机会和任务关键联调字段未展示

```text
缺陷编号：BUG-CRM-002
发现日期：2026-06-22
模块：销售机会 / 任务
接口 / 页面：客户工作台销售机会 tab、任务 tab
前置数据：真实接口模式 http://localhost:5175/，客户 3 中心城水厂，后端 Mapper + MySQL
复现步骤：
1. 启动前端真实接口模式：VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort。
2. 打开 http://localhost:5175/。
3. 默认查看客户 3 中心城水厂。
4. 分别打开销售机会 tab 和任务 tab。
期望结果：
机会区域展示真实机会数据，并显示 nextAction=补充现场设备参数和预算范围。
任务区域展示真实任务数据，并显示 priority=紧急、nextAction=补充预算范围和现场设备参数。
实际结果：
机会 tab 展示机会名称、阶段、状态、预计金额、预计结单、负责人，但未展示 nextAction。
任务 tab 展示任务标题、类型、指派人、执行人、截止时间、状态，但未展示 priority 和 nextAction。
截图 / 响应片段：
output/playwright/customer-workspace-real-api-smoke-customer3-task.png
Network 已确认 /api/customers/3/opportunities 和 /api/customers/3/tasks 均返回 200。
严重级别：P2
责任角色：前端
当前状态：复测通过，可关闭
复测记录：2026-06-22 执行 SMOKE-056 / SMOKE-057，真实接口模式下销售机会 tab 已展示 `下一步动作=补充现场设备参数和预算范围`，任务 tab 已展示 `优先级=紧急` 和 `下一步动作=补充预算范围和现场设备参数`。
复测截图：`output/playwright/customer-workspace-bugfix-retest-opportunity.png`，`output/playwright/customer-workspace-bugfix-retest-task.png`。
备注：后端接口字段已在前序 SMOKE-036、SMOKE-042 验证存在；本缺陷偏页面展示列缺失，前端修复后复测通过。
```

```text
Defect ID: BUG-CRM-002
Date Found: 2026-06-22
Module: Opportunities / tasks
API / Page: Customer workspace opportunity tab and task tab
Test Data: Real API mode http://localhost:5175/, customer 3 Central City Water Plant, backend Mapper + MySQL
Steps:
1. Start frontend real API mode: VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort.
2. Open http://localhost:5175/.
3. Use default customer 3 Central City Water Plant.
4. Open the opportunity tab and task tab.
Expected Result:
Opportunity area displays real opportunity data and shows nextAction=补充现场设备参数和预算范围.
Task area displays real task data and shows priority=紧急 plus nextAction=补充预算范围和现场设备参数.
Actual Result:
Opportunity tab shows name, stage, status, amount, expected close date, and owner, but does not show nextAction.
Task tab shows title, type, assigner, executor, due time, and status, but does not show priority or nextAction.
Screenshot / Response Snippet:
output/playwright/customer-workspace-real-api-smoke-customer3-task.png
Network confirmed /api/customers/3/opportunities and /api/customers/3/tasks both returned 200.
Severity: P2
Owner Role: Frontend
Status: Retest passed, ready to close
Retest Record: On 2026-06-22, SMOKE-056 / SMOKE-057 confirmed that real API mode opportunity tab displays `下一步动作=补充现场设备参数和预算范围`, and the task tab displays `优先级=紧急` plus `下一步动作=补充预算范围和现场设备参数`.
Retest Screenshots: `output/playwright/customer-workspace-bugfix-retest-opportunity.png`, `output/playwright/customer-workspace-bugfix-retest-task.png`.
Notes: Backend fields were already verified in SMOKE-036 and SMOKE-042; this defect was a page display-column gap and passed retest after the frontend fix.
```

### BUG-CRM-003: 客户工作台审批列表未展示申请时间

```text
缺陷编号：BUG-CRM-003
发现日期：2026-06-22
模块：审批
接口 / 页面：客户工作台审批 tab
前置数据：真实接口模式 http://localhost:5175/，客户 5 横岗水司，后端 Mapper + MySQL
复现步骤：
1. 启动前端真实接口模式：VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort。
2. 打开 http://localhost:5175/。
3. 在客户树点击横岗水司。
4. 打开审批 tab。
期望结果：
审批区域展示审批 501，并展示 approvalType=领取公海客户、status=待审批、applyTime=2026-06-21 09:12、applicantName=肖又兵、approverName=销售主管、reason。
实际结果：
审批区域展示审批类型、申请人、审批人、状态、申请原因，但未展示 applyTime。
截图 / 响应片段：
output/playwright/customer-workspace-real-api-smoke-customer5-approval.png
Network 已确认 /api/customers/5/approvals 返回 200，接口响应包含 applyTime=2026-06-21 09:12。
严重级别：P2
责任角色：前端
当前状态：复测通过，可关闭
复测记录：2026-06-22 执行 SMOKE-058，真实接口模式客户 5 审批 tab 已展示 `申请时间=2026-06-21 09:12`。
复测截图：`output/playwright/customer-workspace-bugfix-retest-approval.png`。
备注：后端接口字段已在 SMOKE-046 验证存在；本缺陷偏页面列缺失，前端修复后复测通过。
```

```text
Defect ID: BUG-CRM-003
Date Found: 2026-06-22
Module: Approvals
API / Page: Customer workspace approval tab
Test Data: Real API mode http://localhost:5175/, customer 5 Henggang Water Company, backend Mapper + MySQL
Steps:
1. Start frontend real API mode: VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort.
2. Open http://localhost:5175/.
3. Click Henggang Water Company in the customer tree.
4. Open the approval tab.
Expected Result:
Approval area displays approval 501 with approvalType=领取公海客户, status=待审批, applyTime=2026-06-21 09:12, applicantName=肖又兵, approverName=销售主管, and reason.
Actual Result:
Approval area shows approval type, applicant, approver, status, and reason, but does not show applyTime.
Screenshot / Response Snippet:
output/playwright/customer-workspace-real-api-smoke-customer5-approval.png
Network confirmed /api/customers/5/approvals returned 200 and the response includes applyTime=2026-06-21 09:12.
Severity: P2
Owner Role: Frontend
Status: Retest passed, ready to close
Retest Record: On 2026-06-22, SMOKE-058 confirmed that real API mode customer 5 approval tab displays `申请时间=2026-06-21 09:12`.
Retest Screenshot: `output/playwright/customer-workspace-bugfix-retest-approval.png`.
Notes: Backend field was already verified in SMOKE-046; this defect was a page display-column gap and passed retest after the frontend fix.
```

---

## English Version

### 1. Purpose

This document standardizes defect reporting and test data usage during frontend-backend integration. It helps the team identify whether an issue belongs to the page, API, Service, Mapper, or seed data.

Java backend diagnosis chain:

```text
Page display
  -> API client / DTO adapter
  -> Controller
  -> Service
  -> Mapper SQL
  -> MySQL seed / schema
```

### 2. Defect Template

| Field | Description |
|---|---|
| Defect ID | Example: `BUG-CRM-001` |
| Date Found | Example: `2026-06-22` |
| Module | Customer tree / detail / contacts / activities / opportunities / tasks / approvals / public pool |
| API / Page | Example: `GET /api/customers/3` or customer workspace contact tab |
| Test Data | Customer ID, user role, seed version, API environment |
| Steps to Reproduce | Use clear numbered steps |
| Expected Result | Expected behavior from test cases or runbook |
| Actual Result | Actual page, API response, or database query result |
| Screenshot / Response Snippet | Screenshot path, HTTP JSON, Console error, or SQL result |
| Severity | P0 blocker / P1 core flow / P2 normal defect / P3 display or copy issue |
| Owner Role | Frontend / backend / database / product confirmation / QA recheck |
| Status | New / investigating / fixed pending retest / retest passed / deferred |
| Notes | Related task, PR, commit, or extra context |

### 3. Example

```text
Defect ID: BUG-CRM-001
Module: Customer detail
API / Page: GET /api/customers/3 + customer workspace detail card
Test Data: Customer 3, Central City Water Plant, real API mode
Steps:
1. Start frontend in real API mode.
2. Open customer workspace.
3. Click Central City Water Plant.
Expected Result: Detail card shows base customer info and collapsed WeChat value.
Actual Result: API returns WeChat fields, but page shows undefined.
Screenshot / Response Snippet: Paste JSON and screenshot.
Severity: P2
Owner Role: Frontend
Status: New
Notes: Suspect DTO adapter missing customerWechatSummary mapping.
```

### 4. Test Data Matrix

| Customer ID | Customer Name | Best For | Notes |
|---:|---|---|---|
| 1 | Longgang Water Group | Customer tree root, group level, empty parent | Validates tree root and group-level display |
| 2 | Longcheng Water | Middle tree node, water company level, parent-child relation | Validates middle level in `Longgang -> Longcheng -> Central City` |
| 3 | Central City Water Plant | Main detail flow, contacts, activities, opportunities, tasks, approvals | Primary integration data for the full customer workspace |
| 5 | Henggang Water Company | Public pool status, empty owner, approval/public-pool differences | Validates public pool customer and empty owner handling |
| 6 | He'ao Water Plant | Unassigned status, resigned inheritance source, child customer | Validates unassigned, inherited source, and empty owner scenarios |
| 7 | Wuhan Water Company | MySQL seed proof, new seed data, not old in-memory demo | Special marker: proves data is from MySQL seed |
| 8 | Seed customer to confirm | Approval seed differences, edge data, empty-state comparison | Use with 5/6 for approval seed differences; final name follows DB seed |
| 999 | Missing customer | 404, error message, page tolerance | Special marker: validates unified 404 JSON and frontend empty/error state |

### 5. Key Data Notes

- Customer `3` is the main detail-flow customer for detail, contacts, activities, opportunities, tasks, and approvals.
- Customer `7` proves the backend is reading from MySQL seed rather than the old in-memory Repository.
- Customer `999` validates HTTP 404, unified JSON, and frontend no-blank-screen behavior.
- Customers `5 / 6 / 8` are useful for public pool, unassigned, approval, and seed-difference checks.

### 6. Common Diagnosis Paths

| Issue Type | Symptom | First Owner | Diagnosis Hint |
|---|---|---|---|
| Page issue | API data is correct, but page misses data, shows undefined, or layout breaks | Frontend | Check Vue page, API client, DTO adapter, field mapping |
| API field issue | Page expects a field, but API misses it or naming/null handling differs | Backend | Check Controller response DTO, Service assembly, field naming |
| Mapper SQL issue | API has fields but values are wrong, relations missing, or counts wrong | Backend + database | Check Mapper SQL, JOIN condition, WHERE condition, ordering |
| Seed data issue | SQL/API are normal, but test data does not match expectation | Database | Check `database/init` seed values and relation IDs |
| Rule unclear | Duplicate WeChat, legacy priority compatibility, influence enum display conflict | Product / PM | Confirm rule before marking as defect |
| QA expectation drift | Test doc is behind latest requirement | QA | Update test cases, runbook, and defect template |

### 7. Severity Guide

| Severity | Definition | Example |
|---|---|---|
| P0 | Blocks main flow or system entry | Customer workspace blank screen, all core APIs return 500 |
| P1 | Core business error affecting acceptance | Wrong customer tree, wrong detail customer, task/approval data mixed across customers |
| P2 | Single feature issue with workaround | WeChat field missing, approval remark lost, empty-state copy issue |
| P3 | Minor display or copy issue | Tag color, punctuation, column width |

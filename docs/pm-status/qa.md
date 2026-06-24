# QA PM Status / QA 短状态

## 最后更新时间

2026-06-23 16:42 CST

## 当前状态

QA 已完成 BUG-CRM-005 / SMOKE-077 前端展示一致性复测。客户详情联系人 tab 已补齐“最近跟进/活动”，与全局联系人列表一致；BUG-CRM-005 复测通过。BUG-CRM-004 后端过滤问题本轮未复测，仍待后端修复。

## 当前目标

聚焦复测 BUG-CRM-005 / SMOKE-077，不扩大到后端 BUG-CRM-004。

## 总计划

1. 维护一期测试用例和验收口径。
2. 将接口、页面、数据库验证沉淀为 runbook。
3. 对已完成接口执行 smoke / 回归。
4. 对阶段验收反馈按 SMOKE-074 到 SMOKE-079 收口。

## 已完成

- 已创建并持续维护 `docs/crm-phase1-test-cases.md`。
- 已创建并持续维护 `docs/crm-smoke-test-runbook.md`，目前覆盖 SMOKE-001 到 SMOKE-079。
- 已完成客户树/详情、联系人、机会、活动、任务、审批 MySQL 读取回归。
- 已完成客户工作台真实接口页面 smoke，并复测通过 BUG-CRM-002 / BUG-CRM-003。
- 已完成客户查重接口 SMOKE-061 到 SMOKE-066。
- 已完成活动新增写接口 SMOKE-067 到 SMOKE-073，cleanup 后无数据库污染。
- 已执行 SMOKE-074 到 SMOKE-079，并记录 BUG-CRM-004 / BUG-CRM-005。
- 已复测 BUG-CRM-005 / SMOKE-077，结果通过。

## 未完成

- BUG-CRM-004：`GET /api/contacts` 的 `customerId` / `keyword` 查询参数未过滤。
- SMOKE-078 / SMOKE-079 缺少纯组织节点 seed，无法验证 `ORGANIZATION` 正向展示和统计排除。
- 客户查重统一社会信用代码正向命中仍是 seed 样例缺口。

## 下一步

后端修复 BUG-CRM-004 后复测 SMOKE-076；补充纯组织节点 seed 后复测 SMOKE-078 / SMOKE-079。

## 风险与问题

- P1 阶段验收风险：SMOKE-076 / BUG-CRM-004 仍失败，`GET /api/contacts` 查询过滤未闭环。
- 口径风险：真实客户只认直接业务互动证据，不能用 `ownerName/ownerUserId` 或客户类型 `水厂/公司` 单独判定。
- seed 解释结果：`龙岗水务集团`、`龙城水务` 当前为 `CUSTOMER` 是因为有活动/机会等直接证据，不是 owner 或客户类型导致。
- seed 覆盖缺口：当前缺少纯组织节点，SMOKE-078 / SMOKE-079 无法完全闭环。
- seed 缺口：信用代码正向命中缺少非空样例，只能记录为覆盖缺口。

## 需要用户决策

- 问题：是否将 SMOKE-074 到 SMOKE-079 作为阶段验收必过门槛？
- 方案 A：作为必过门槛；方案 B：只作为后续回归项。
- 推荐：方案 A。
- 不决策影响：PM 无法稳定判断阶段验收反馈是否真正闭环。

## 验证结果

- SMOKE-074 / SMOKE-075：通过。
- SMOKE-076：失败，BUG-CRM-004 待后端修复。
- SMOKE-077：复测通过，BUG-CRM-005 可关闭。
- SMOKE-078：部分通过，字段和页面标签可见；缺少纯组织节点样例。
- SMOKE-079：阻塞 / 覆盖缺口，缺少纯组织节点 seed 验证统计排除。

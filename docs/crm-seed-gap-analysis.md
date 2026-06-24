# CRM Seed Gap Analysis / CRM Seed 数据差异分析

更新时间 / Last updated: 2026-06-22 16:41:54 CST

本文档对比前端 `crm-web/src/domain/demoData.ts` 与当前 MySQL seed 数据。本轮项目经理已确认原先待确认字段全部进入一期范围，因此本文档从“评审建议”更新为“差异关闭记录 + 后端/前端同步说明”。

This document compares frontend `crm-web/src/domain/demoData.ts` with the current MySQL seed data. The project manager has confirmed the previously pending fields as Phase 1 scope, so this document is now updated from a review proposal into a gap-closure record plus backend/frontend synchronization notes.

---

## 1. Executive Summary / 摘要

### 中文

前端 mock 比数据库 seed 更丰富的问题已在正式初始化脚本中处理：

- `database/init/001_schema.sql` 已加入一期确认字段。
- `database/init/002_seed.sql` 已补齐前端 mock 中可映射的数据。
- `database/verify/smoke.sql` 已增加新增字段和样例数据验证。
- `database/proposals/003_seed_expand_proposal.sql` 保留为历史 proposal，不作为当前初始化入口。

字段决策已经落库：

| Decision | Database result |
|---|---|
| 客户微信信息 | `crm_customer.wechat_info JSON` |
| 联系人微信号 | `crm_contact.wechat` |
| 联系人影响力 | `crm_contact.influence_level` |
| 机会下一步动作 | `crm_opportunity.next_action` |
| 任务下一步动作 | `crm_task.next_action` |
| priority 字典 | `紧急 / 重要 / 普通` |

活动记录没有新增 `next_action`。原因是活动是已经发生的历史沟通记录，下一步动作由机会和任务承载；活动保留 `next_follow_time` 表示下次跟进时间。

### English

The gap where frontend mock data was richer than database seed data has been handled in the formal initialization scripts:

- `database/init/001_schema.sql` now includes Phase 1 confirmed fields.
- `database/init/002_seed.sql` now includes frontend mock data that can be mapped to the database.
- `database/verify/smoke.sql` now verifies the new fields and sample values.
- `database/proposals/003_seed_expand_proposal.sql` remains as a historical proposal and is not the current initialization entry point.

Confirmed field decisions have been persisted:

| Decision | Database result |
|---|---|
| Customer WeChat info | `crm_customer.wechat_info JSON` |
| Contact WeChat account | `crm_contact.wechat` |
| Contact influence level | `crm_contact.influence_level` |
| Opportunity next action | `crm_opportunity.next_action` |
| Task next action | `crm_task.next_action` |
| Priority dictionary | `紧急 / 重要 / 普通` |

No `next_action` column was added to activity records. Activities are historical communication logs; next action is owned by opportunities and tasks, while activities keep `next_follow_time` for follow-up timing.

---

## 2. Count Comparison / 数量对比

| Object / 对象 | Database seed / 当前 seed | Frontend mock / 前端 mock | Status / 状态 |
|---|---:|---:|---|
| Customers / 客户 | 8 | 8 | Aligned / 已对齐 |
| Contacts / 联系人 | 7 | 7 | Aligned / 已对齐 |
| Activities / 活动记录 | 5 | 5 | Aligned / 已对齐 |
| Opportunities / 销售机会 | 5 | 5 | Aligned / 已对齐 |
| Tasks / 任务 | 3 | 3 | Aligned / 已对齐 |
| Approvals / 审批 | 3 | 3 | Aligned / 已对齐 |
| Users / 用户 | 5 | At least 5 names | Aligned / 已对齐 |

Current DB users:

```text
1 老板
2 销售主管
3 侯志刚
4 肖又兵
5 李敏
```

---

## 3. Customer Gap Closure / 客户差异关闭

### Customers now included / 当前已补齐客户

| ID | Customer | Source | Status | Owner | Seed status |
|---:|---|---|---|---|---|
| 1 | 龙岗水务集团 | Excel导入 | 正常 | 侯志刚 | Updated with short name, level, follow times, WeChat info. |
| 2 | 龙城水务 | Excel导入 | 正常 | 侯志刚 | Updated with short name, level, follow times, WeChat info. |
| 3 | 中心城水厂 | Excel导入 | 正常 | 侯志刚 | Updated with address, remark, WeChat info. |
| 4 | 獭湖水厂 | Excel导入 | 正常 | 侯志刚 | Updated with level, follow times, WeChat info. |
| 5 | 横岗水司 | Excel导入 | 公海 | Unassigned | Updated with public-pool seed and WeChat info. |
| 6 | 荷坳水厂 | 离职继承 | 待分配 | Unassigned | Updated with inherited source and WeChat info. |
| 7 | 武汉某水务公司 | 销售自拓 | 正常 | 肖又兵 | Added. |
| 8 | 华中环保设备咨询客户 | 外部咨询 | 待接收 | 李敏 | Added. |

### WeChat mapping / 微信字段映射

`crm_customer.wechat_info` 使用 JSON 存储客户层面的多种微信信息：

```json
{
  "companyWechat": "center-water-office",
  "enterpriseWechat": "中心城水厂企微",
  "customerGroupWechat": "中心城项目群",
  "officialAccount": "中心城水厂公众号"
}
```

Backend DTO options:

| Option | DTO shape | Note |
|---|---|---|
| Structured | `CustomerWechatInfoDto wechatInfo` | Cleaner for backend domain modeling. |
| Flattened | `companyWechat`, `enterpriseWechat`, `customerGroupWechat`, `officialAccount` | Matches current frontend `demoData.ts` directly. |

---

## 4. Contact Gap Closure / 联系人差异关闭

### Contacts now included / 当前已补齐联系人

| ID | Customer ID | Name | WeChat | Influence level | Seed status |
|---:|---:|---|---|---|---|
| 101 | 3 | 徐耀琳 | `xyl-water` | 影响人 | Updated with confirmed fields. |
| 102 | 3 | 许龙 | NULL | 使用人 | Updated with confirmed fields. |
| 103 | 3 | 邓海波 | NULL | 关键决策人 | Updated with confirmed fields. |
| 104 | 4 | 张祥社 | NULL | 关键决策人 | Added. |
| 105 | 6 | 张庆红 | NULL | 未知 | Added. |
| 106 | 7 | 王主任 | NULL | 影响人 | Added. |
| 107 | 8 | 陈经理 | NULL | 信息提供人 | Added. |

### Field closure / 字段关闭结果

| Frontend field | Previous gap | Current DB column | Status |
|---|---|---|---|
| `wechat` | No column | `crm_contact.wechat` | Closed / 已关闭 |
| `influenceLevel` | No column | `crm_contact.influence_level` | Closed / 已关闭 |

---

## 5. Activity Gap Closure / 活动记录差异关闭

### Activities now included / 当前已补齐活动

| ID | Customer ID | Opportunity ID | Title | Creator | Seed status |
|---:|---:|---:|---|---|---|
| 301 | 3 | 201 | 拜访中心城水厂，了解加药系统改造计划 | 侯志刚 | Present. |
| 302 | 3 | NULL | 电话确认生产部现有设备情况 | 肖又兵 | Present. |
| 303 | 7 | NULL | 拜访武汉某水务公司运营部王主任 | 肖又兵 | Added. |
| 304 | 8 | 203 | 接听外部咨询电话，确认设备方案需求 | 李敏 | Added. |
| 305 | 1 | 204 | 集团年度框架合作内部沟通 | 销售主管 | Added. |

Activity-contact relations are also seeded:

```text
301 -> 101, 103
302 -> 102
303 -> 106
304 -> 107
305 -> no contacts
```

活动记录不新增 `next_action`，避免和机会/任务上的下一步动作重复。

Activity records do not get `next_action` to avoid duplicating opportunity/task next-action ownership.

---

## 6. Opportunity Gap Closure / 销售机会差异关闭

### Opportunities now included / 当前已补齐机会

| ID | Customer ID | Name | Owner | Next action | Seed status |
|---:|---:|---|---|---|---|
| 201 | 3 | 中心城水厂加药系统改造项目 | 侯志刚 | 补充现场设备参数和预算范围 | Updated. |
| 202 | 4 | 獭湖水厂节能改造预研 | 侯志刚 | 确认是否纳入第三季度采购计划 | Added. |
| 203 | 8 | 外部咨询设备方案报价 | 李敏 | 提交初版配置清单和报价 | Added. |
| 204 | 1 | 集团年度框架合作谈判 | 销售主管 | 等待客户内部审批意见 | Added. |
| 205 | 2 | 龙城水务备品备件采购 | 侯志刚 | 合同归档并维护复购计划 | Added. |

### Field closure / 字段关闭结果

| Frontend field | Previous gap | Current DB support | Status |
|---|---|---|---|
| `nextAction` | No column | `crm_opportunity.next_action` | Closed / 已关闭 |
| `latestActivityTime` | Derived field | `MAX(crm_activity_record.activity_time)` | Still derived / 仍建议聚合计算 |

---

## 7. Task Gap Closure / 任务差异关闭

### Tasks now included / 当前已补齐任务

| ID | Customer ID | Opportunity ID | Title | Executor | Priority | Next action |
|---:|---:|---:|---|---|---|---|
| 401 | 3 | 201 | 本周补充中心城水厂改造需求 | 侯志刚 | 紧急 | 补充预算范围和现场设备参数 |
| 402 | 7 | NULL | 跟进武汉某水务公司潜在改造计划 | 肖又兵 | 重要 | 电话询问王主任下半年预算节点 |
| 403 | 8 | 203 | 提交外部咨询客户初版报价 | 李敏 | 紧急 | 整理设备配置、报价和交付周期 |

### Priority dictionary / priority 字典

Phase 1 standard:

```text
紧急
重要
普通
```

前端 `TaskPriority` 已改为 `紧急 | 重要 | 普通`，数据库字典 `task_priority` 也使用同一组值。旧的 `高 / 中 / 低` 不再作为一期接口返回值。

Frontend `TaskPriority` now uses `紧急 | 重要 | 普通`, and database dictionary `task_priority` uses the same values. Old `高 / 中 / 低` values are no longer Phase 1 API return values.

---

## 8. Approval Gap Closure / 审批差异关闭

### Approvals now included / 当前已补齐审批

| ID | Customer ID | Type | Applicant | Approver | Status | Seed status |
|---:|---:|---|---|---|---|---|
| 501 | 5 | 领取公海客户 | 肖又兵 | 销售主管 | 待审批 | Present. |
| 502 | 6 | 离职客户分配 | 销售主管 | 老板 | 待审批 | Added. |
| 503 | 8 | 接收咨询客户 | 李敏 | 销售主管 | 已通过 | Added. |

审批表不需要新增字段。`ApprovalRequest.applyTime` 继续映射 `crm_approval_request.created_time`。

No approval schema change is needed. `ApprovalRequest.applyTime` still maps to `crm_approval_request.created_time`.

---

## 9. Proposal SQL Status / Proposal SQL 状态

### 中文

`database/proposals/003_seed_expand_proposal.sql` 是上一轮“可评审但不执行”的草案。项目经理已确认字段进入一期后，正式落地点已经改为：

```text
database/init/001_schema.sql
database/init/002_seed.sql
database/verify/smoke.sql
```

因此 proposal 文件保留为历史记录，不再作为执行入口。后续如果要做迁移脚本，可以基于当前正式 schema/seed 另开 migration，而不是直接执行旧 proposal。

### English

`database/proposals/003_seed_expand_proposal.sql` was the previous review-only, non-executed proposal. After the project manager confirmed the fields as Phase 1 scope, the formal implementation moved to:

```text
database/init/001_schema.sql
database/init/002_seed.sql
database/verify/smoke.sql
```

The proposal file remains as historical context and is no longer the execution entry point. If future migration scripts are needed, create a new migration based on the current formal schema/seed instead of executing the old proposal directly.

---

## 10. Remaining Sync Points / 剩余同步点

| Area / 范围 | Sync point / 同步点 |
|---|---|
| Backend DTO | Add `wechatInfo` or flattened customer WeChat fields; add `wechat`, `influenceLevel`, `nextAction`. |
| Backend Mapper | Select `crm_customer.wechat_info`, `crm_contact.wechat`, `crm_contact.influence_level`, `crm_opportunity.next_action`, `crm_task.next_action`. |
| Frontend API integration | Keep priority values as `紧急 / 重要 / 普通`; do not expect `高 / 中 / 低` from backend. |
| Activity API | Keep `nextFollowTime`; do not expose activity-level `nextAction` unless a later business decision changes ownership. |
| Local verification | Rebuild MySQL volume when verifying `database/init` changes, because init scripts only run on a fresh volume. |

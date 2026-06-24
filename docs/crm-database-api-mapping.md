# CRM Database API Mapping / CRM 数据库接口字段映射

更新时间 / Last updated: 2026-06-22 20:28:55 CST

本文档用于支撑第一批只读接口开发。它的作用类似给 Java 后端写 `Mapper` 查询说明：每个 DTO 字段从哪张表来、怎么关联、按什么条件查、怎么排序，尽量不让后端和前端靠猜。

This document supports the first batch of read-only APIs. It is a Mapper-oriented guide for the backend: which table each DTO field comes from, how tables join, which conditions to use, how to sort, and how frontend `demoData.ts` fields map to database columns.

---

## 0. Current Decision / 当前结论

### 中文

项目经理已确认以下字段进入一期正式范围，本轮已按该决策更新正式 schema、seed 和 smoke 验证：

- 客户微信信息：`crm_customer.wechat_info`
- 联系人微信号：`crm_contact.wechat`
- 联系人影响力：`crm_contact.influence_level`
- 销售机会下一步动作：`crm_opportunity.next_action`
- 任务下一步动作：`crm_task.next_action`
- 任务优先级统一为：`紧急 / 重要 / 普通`

`crm_customer` 使用 `wechat_info JSON`，而不是单一 `wechat` 字段。原因是客户层面的微信信息可能包含公司微信、企业微信、客户群、公众号等多种结构；联系人层面才使用单值 `wechat`。

本轮没有给 `crm_activity_record` 增加 `next_action`。活动记录更像历史跟进日志，已有 `next_follow_time` 表达下次跟进时间；下一步动作由机会和任务维护，避免同一计划在活动、机会、任务三处重复维护。

### English

The project manager has confirmed the following fields as Phase 1 scope. The formal schema, seed data, and smoke verification have been updated accordingly:

- Customer WeChat info: `crm_customer.wechat_info`
- Contact WeChat account: `crm_contact.wechat`
- Contact influence level: `crm_contact.influence_level`
- Opportunity next action: `crm_opportunity.next_action`
- Task next action: `crm_task.next_action`
- Task priority values standardized as: `紧急 / 重要 / 普通`

`crm_customer` uses `wechat_info JSON` instead of a single `wechat` column because customer-level WeChat data can include company WeChat, enterprise WeChat, customer group WeChat, and official account values. Contact-level WeChat stays as a single `wechat` column.

No `next_action` column was added to `crm_activity_record`. Activity records are historical follow-up logs and already have `next_follow_time`; next action is maintained by opportunities and tasks to avoid duplicate maintenance.

### Current seed coverage / 当前 seed 覆盖

| Object | Database seed | Frontend demoData.ts | Status |
|---|---:|---:|---|
| Customers / 客户 | 8 | 8 | Aligned / 已对齐 |
| Contacts / 联系人 | 7 | 7 | Aligned / 已对齐 |
| Activities / 活动记录 | 5 | 5 | Aligned / 已对齐 |
| Opportunities / 销售机会 | 5 | 5 | Aligned / 已对齐 |
| Tasks / 任务 | 3 | 3 | Aligned / 已对齐 |
| Approvals / 审批 | 3 | 3 | Aligned / 已对齐 |
| Public pool / 公海池 | 1 | No direct frontend type | DB supports current public-pool list |

---

## 1. Recommended API List / 建议第一批只读接口

```text
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
GET /api/customers/{id}/tasks
GET /api/customers/{id}/approvals
GET /api/public-pool/customers
```

Java 后端建议包名和 DTO 命名：

```text
com.company.crm.customer.dto.CustomerTreeNodeDto
com.company.crm.customer.dto.CustomerDetailDto
com.company.crm.customer.dto.CustomerWechatInfoDto
com.company.crm.contact.dto.ContactListItemDto
com.company.crm.activity.dto.ActivityRecordDto
com.company.crm.opportunity.dto.OpportunityListItemDto
com.company.crm.task.dto.TaskListItemDto
com.company.crm.approval.dto.ApprovalRequestDto
com.company.crm.publicpool.dto.PublicPoolCustomerDto
```

字段命名建议：

```text
DB snake_case        -> Java DTO camelCase
wechat_info JSON    -> CustomerWechatInfoDto wechatInfo
influence_level     -> influenceLevel
next_action         -> nextAction
created_time        -> createdTime / applyTime
```

如果前端继续使用扁平字段，后端也可以把 `wechat_info` JSON 拆成 `companyWechat`、`enterpriseWechat`、`customerGroupWechat`、`officialAccount` 四个 DTO 字段。

If the frontend keeps flat fields, the backend can also parse `wechat_info` JSON into `companyWechat`, `enterpriseWechat`, `customerGroupWechat`, and `officialAccount` on the DTO.

---

## 2. Shared Mapping Rules / 通用映射规则

| Rule / 规则 | Detail / 说明 |
|---|---|
| Time format / 时间格式 | DB stores `DATETIME` or `DATE`; backend may return ISO strings or `yyyy-MM-dd HH:mm` strings, but should stay consistent across DTOs. |
| Boolean mapping / 布尔映射 | `TINYINT(1)` fields such as `is_primary` map to Java `Boolean` and frontend boolean. |
| Dictionary values / 字典值 | Phase 1 should return DB values directly. Task priority is now `紧急 / 重要 / 普通`. |
| Customer WeChat / 客户微信 | Store structured values in `crm_customer.wechat_info`; backend can expose `wechatInfo` or flattened frontend fields. |
| Opportunity latest activity / 机会最近活动 | `latestActivityTime` is derived from `MAX(crm_activity_record.activity_time)` by `opportunity_id`; it is not stored redundantly. |
| Activity next action / 活动下一步动作 | Not stored on activity records. Use `next_follow_time` for follow-up time and use opportunity/task `next_action` for plan text. |

---

## 3. Customer Tree / 客户树

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_customer`, `sys_user` |
| 关键关联 / Relations | `crm_customer.parent_customer_id -> crm_customer.id`; `crm_customer.owner_user_id -> sys_user.id` |
| 查询条件 / Conditions | 一期建议 `is_public_visible = 1`，可排除 `status = '废弃'`。 |
| 排序建议 / Sorting | `parent_customer_id IS NOT NULL`, `parent_customer_id`, `customer_type`, `id`; tree assembly happens in Service. |
| 是否已有 seed / Seed data | 有 / Yes. Current seed has 9 customers: `1 -> 2 -> 3/4`, `1 -> 5 -> 6`, pure organization node `1 -> 9`, and root customers `7/8`. |
| DTO 建议 / DTO | `CustomerTreeNodeDto extends CustomerSummaryDto` plus `List<CustomerTreeNodeDto> children`. |

客户树对应前端 `CustomerTreeNode extends Customer`，用于左侧集团 / 水司 / 水厂层级展示。这里的 Service 逻辑很像 Spring Boot 里先用 `CustomerMapper.selectVisibleCustomers()` 查平铺列表，再在 Service 里组装树。

The customer tree maps to frontend `CustomerTreeNode extends Customer`. The backend should query a flat list first, then assemble the tree in Service.

### demoData.ts mapping / 前端字段映射

| Frontend field | DB field / source | DTO field suggestion | Note |
|---|---|---|---|
| `id` | `crm_customer.id` | `id` | Direct. |
| `customerName` | `crm_customer.customer_name` | `customerName` | Direct. |
| `customerShortName` | `crm_customer.customer_short_name` | `customerShortName` | Direct. |
| `customerType` | `crm_customer.customer_type` | `customerType` | Direct. |
| `parentCustomerId` | `crm_customer.parent_customer_id` | `parentCustomerId` | Used to build tree. |
| `customerSource` | `crm_customer.customer_source` | `customerSource` | Direct. |
| `ownerName` | `owner.display_name` | `ownerName` | `LEFT JOIN sys_user owner`. |
| `status` | `crm_customer.status` | `status` | Direct. |
| `lastFollowTime` | `crm_customer.last_follow_time` | `lastFollowTime` | Direct. |
| `nextFollowTime` | `crm_customer.next_follow_time` | `nextFollowTime` | Direct. |
| `createdTime` | `crm_customer.created_time` | `createdTime` | Direct. |
| `companyWechat` | `wechat_info -> $.companyWechat` | `wechatInfo.companyWechat` or `companyWechat` | JSON key. |
| `enterpriseWechat` | `wechat_info -> $.enterpriseWechat` | `wechatInfo.enterpriseWechat` or `enterpriseWechat` | JSON key. |
| `customerGroupWechat` | `wechat_info -> $.customerGroupWechat` | `wechatInfo.customerGroupWechat` or `customerGroupWechat` | JSON key. |
| `officialAccount` | `wechat_info -> $.officialAccount` | `wechatInfo.officialAccount` or `officialAccount` | JSON key. |
| `children` | Service assembled | `children` | Not a DB column. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  c.id,
  c.customer_name,
  c.customer_short_name,
  c.customer_type,
  c.parent_customer_id,
  c.customer_source,
  owner.display_name AS owner_name,
  c.status,
  c.last_follow_time,
  c.next_follow_time,
  c.created_time,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.companyWechat')) AS company_wechat,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.enterpriseWechat')) AS enterprise_wechat,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')) AS customer_group_wechat,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.officialAccount')) AS official_account
FROM crm_customer c
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
WHERE c.is_public_visible = 1
  AND c.status <> '废弃'
ORDER BY
  c.parent_customer_id IS NOT NULL,
  c.parent_customer_id,
  c.customer_type,
  c.id;
```

---

## 4. Customer Detail / 客户详情

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_customer`, `sys_user`, optional parent `crm_customer` |
| 关键关联 / Relations | `owner_user_id -> sys_user.id`; `parent_customer_id -> crm_customer.id` |
| 查询条件 / Conditions | `crm_customer.id = #{customerId}` |
| 排序建议 / Sorting | Not needed for a single detail row. |
| 是否已有 seed / Seed data | 有 / Yes. Current seed has 8 customers aligned with frontend mock. |
| DTO 建议 / DTO | `CustomerDetailDto`; add `CustomerWechatInfoDto wechatInfo` or flattened WeChat fields. |

客户详情对应前端资料页 `selectedCustomer`。

Customer detail maps to frontend `selectedCustomer` on the profile tab.

### demoData.ts mapping / 前端字段映射

| Frontend field | DB field / source | DTO field suggestion | Note |
|---|---|---|---|
| `id` | `crm_customer.id` | `id` | Direct. |
| `customerName` | `customer_name` | `customerName` | Direct. |
| `customerShortName` | `customer_short_name` | `customerShortName` | Direct. |
| `customerType` | `customer_type` | `customerType` | Direct. |
| `parentCustomerId` | `parent_customer_id` | `parentCustomerId` | Direct. |
| `unifiedSocialCreditCode` | `unified_social_credit_code` | `unifiedSocialCreditCode` | Direct. |
| `phone` | `phone` | `phone` | Direct. |
| `companyWechat` | `wechat_info -> $.companyWechat` | `wechatInfo.companyWechat` or `companyWechat` | JSON key. |
| `enterpriseWechat` | `wechat_info -> $.enterpriseWechat` | `wechatInfo.enterpriseWechat` or `enterpriseWechat` | JSON key. |
| `customerGroupWechat` | `wechat_info -> $.customerGroupWechat` | `wechatInfo.customerGroupWechat` or `customerGroupWechat` | JSON key. |
| `officialAccount` | `wechat_info -> $.officialAccount` | `wechatInfo.officialAccount` or `officialAccount` | JSON key. |
| `industry` | `industry` | `industry` | Direct. |
| `province` | `province` | `province` | Direct. |
| `city` | `city` | `city` | Direct. |
| `district` | `district` | `district` | Direct. |
| `address` | `address` | `address` | Direct. |
| `customerLevel` | `customer_level` | `customerLevel` | Direct. |
| `customerSource` | `customer_source` | `customerSource` | Direct. |
| `ownerName` | `owner.display_name` | `ownerName` | Join owner. |
| `status` | `status` | `status` | Direct. |
| `lastFollowTime` | `last_follow_time` | `lastFollowTime` | Direct. |
| `nextFollowTime` | `next_follow_time` | `nextFollowTime` | Direct. |
| `createdTime` | `created_time` | `createdTime` | Direct. |
| `remark` | `remark` | `remark` | Direct. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  c.id,
  c.customer_name,
  c.customer_short_name,
  c.customer_type,
  c.parent_customer_id,
  parent.customer_name AS parent_customer_name,
  c.unified_social_credit_code,
  c.phone,
  c.industry,
  c.province,
  c.city,
  c.district,
  c.address,
  c.customer_level,
  c.customer_source,
  owner.display_name AS owner_name,
  c.status,
  c.last_follow_time,
  c.next_follow_time,
  c.created_time,
  c.remark,
  c.wechat_info
FROM crm_customer c
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
WHERE c.id = #{customerId};
```

---

## 5. Contact List / 联系人列表

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_contact`, `crm_customer`, `sys_user` |
| 关键关联 / Relations | `crm_contact.customer_id -> crm_customer.id`; `owner_user_id -> sys_user.id` |
| 查询条件 / Conditions | `crm_contact.customer_id = #{customerId}`，可加 `status <> '无效'`。 |
| 排序建议 / Sorting | `is_primary DESC`, `id ASC`. |
| 是否已有 seed / Seed data | 有 / Yes. Current seed has 7 contacts aligned with frontend mock. |
| DTO 建议 / DTO | `ContactListItemDto` |

联系人列表对应前端 `Contact[]`，从某个客户详情页进入。新增的 `wechat` 和 `influenceLevel` 都已经是一字段一列，后端直接映射即可。

The contact list maps to frontend `Contact[]`. Newly confirmed `wechat` and `influenceLevel` now map directly to database columns.

### demoData.ts mapping / 前端字段映射

| Frontend field | DB field / source | DTO field suggestion | Note |
|---|---|---|---|
| `id` | `crm_contact.id` | `id` | Direct. |
| `customerId` | `crm_contact.customer_id` | `customerId` | Direct. |
| `name` | `crm_contact.name` | `name` | Direct. |
| `mobile` | `crm_contact.mobile` | `mobile` | Direct. |
| `phone` | `crm_contact.phone` | `phone` | Direct. |
| `wechat` | `crm_contact.wechat` | `wechat` | Phase 1 confirmed. |
| `departmentName` | `crm_contact.department_name` | `departmentName` | Direct. |
| `position` | `crm_contact.position` | `position` | Direct. |
| `contactRole` | `crm_contact.contact_role` | `contactRole` | Direct. |
| `influenceLevel` | `crm_contact.influence_level` | `influenceLevel` | Phase 1 confirmed. |
| `isPrimary` | `crm_contact.is_primary` | `isPrimary` | `tinyint` to boolean. |
| `status` | `crm_contact.status` | `status` | Direct. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  id,
  customer_id,
  name,
  mobile,
  phone,
  wechat,
  department_name,
  position,
  contact_role,
  influence_level,
  is_primary,
  status
FROM crm_contact
WHERE customer_id = #{customerId}
  AND status <> '无效'
ORDER BY is_primary DESC, id ASC;
```

### 5.1 Global Contact List / 联系人一级列表

本节支持联系人从“客户详情页签”升级为一级模块。可以把它理解为新增一个独立的 `ContactController.list -> ContactService -> ContactMapper.findContacts(...)`，但 Mapper 仍然复用 `crm_contact` 主表，并 JOIN 客户和负责人做展示字段。

This section supports contacts as a first-level module instead of only a customer-detail tab. Treat it as a new `ContactController.list -> ContactService -> ContactMapper.findContacts(...)` path. The Mapper still reads from `crm_contact`, then joins customer and owner data for display fields.

Recommended endpoint:

```text
GET /api/contacts
```

Recommended query parameters:

| Parameter / 参数 | Meaning / 含义 | DB mapping / 数据库来源 |
|---|---|---|
| `keyword` | Search contact name, mobile, WeChat, position, or customer name. | `ct.name`, `ct.mobile`, `ct.wechat`, `ct.position`, `c.customer_name`. |
| `customerId` | Filter by one customer. | `ct.customer_id`. |
| `customerType` | Filter by customer type. | `c.customer_type`. |
| `ownerUserId` | Filter contact owner. | `ct.owner_user_id`. |
| `influenceLevel` | Filter contact influence. | `ct.influence_level`. |
| `isPrimary` | Filter primary contacts. | `ct.is_primary`. |
| `status` | Contact status. | `ct.status`; default should exclude `无效`. |
| `pageNo`, `pageSize` | Pagination for first-level list. | Apply `LIMIT/OFFSET` or backend paging plugin. |

Response DTO suggestion:

```java
class ContactListItemDto {
    private Long contactId;
    private String name;
    private String mobile;
    private String wechat;
    private String title;
    private String role;
    private String influenceLevel;
    private Boolean isPrimary;
    private Long customerId;
    private String customerName;
    private String customerType;
    private String ownerName;
    private String latestActivityTime;
    private String latestActivityTitle;
}
```

Field mapping:

| DTO field | DB source / 数据库来源 | Note / 说明 |
|---|---|---|
| `contactId` | `crm_contact.id` | Use `contactId` in this global list to avoid confusion with customer id. |
| `name` | `crm_contact.name` | Direct. |
| `mobile` | `crm_contact.mobile` | Unique when non-null because of `uk_crm_contact_mobile`. |
| `wechat` | `crm_contact.wechat` | Direct. |
| `title` | `crm_contact.position` | Frontend display name can be `title`; DB column stays `position`. |
| `role` | `crm_contact.contact_role` | Current customer-scoped DTO may call this `contactRole`; global list can expose `role` for compact display. |
| `influenceLevel` | `crm_contact.influence_level` | Direct. |
| `isPrimary` | `crm_contact.is_primary` | Convert `0/1` to boolean. |
| `customerId` | `crm_contact.customer_id` | Direct. |
| `customerName` | `crm_customer.customer_name` | `JOIN crm_customer c`. |
| `customerType` | `crm_customer.customer_type` | Useful for distinguishing group / water company / water plant / company. |
| `ownerName` | `sys_user.display_name` from `crm_contact.owner_user_id` | Contact owner, not necessarily customer owner. |
| `latestActivityTime` | `MAX(crm_activity_record.activity_time)` via `crm_activity_contact_rel` | Latest activity involving this contact. |
| `latestActivityTitle` | Latest activity title via `crm_activity_contact_rel` | Use `GROUP_CONCAT ... ORDER BY` or a window function. |

Recommended SQL:

```sql
SELECT
  ct.id AS contactId,
  ct.name AS name,
  ct.mobile AS mobile,
  ct.wechat AS wechat,
  ct.position AS title,
  ct.contact_role AS role,
  ct.influence_level AS influenceLevel,
  ct.is_primary AS isPrimary,
  ct.customer_id AS customerId,
  c.customer_name AS customerName,
  c.customer_type AS customerType,
  owner.display_name AS ownerName,
  DATE_FORMAT(latest.latest_activity_time, '%Y-%m-%d %H:%i') AS latestActivityTime,
  latest.latest_activity_title AS latestActivityTitle
FROM crm_contact ct
JOIN crm_customer c ON c.id = ct.customer_id
LEFT JOIN sys_user owner ON owner.id = ct.owner_user_id
LEFT JOIN (
  SELECT
    rel.contact_id,
    MAX(ar.activity_time) AS latest_activity_time,
    SUBSTRING_INDEX(
      GROUP_CONCAT(ar.title ORDER BY ar.activity_time DESC, ar.id DESC SEPARATOR '||'),
      '||',
      1
    ) AS latest_activity_title
  FROM crm_activity_contact_rel rel
  JOIN crm_activity_record ar ON ar.id = rel.activity_id
   AND ar.is_deleted = 0
  GROUP BY rel.contact_id
) latest ON latest.contact_id = ct.id
WHERE ct.status <> '无效'
  /* optional filters:
  AND (ct.name LIKE CONCAT('%', #{keyword}, '%')
       OR ct.mobile LIKE CONCAT('%', #{keyword}, '%')
       OR ct.wechat LIKE CONCAT('%', #{keyword}, '%')
       OR ct.position LIKE CONCAT('%', #{keyword}, '%')
       OR c.customer_name LIKE CONCAT('%', #{keyword}, '%'))
  AND ct.customer_id = #{customerId}
  AND c.customer_type = #{customerType}
  AND ct.owner_user_id = #{ownerUserId}
  AND ct.influence_level = #{influenceLevel}
  AND ct.is_primary = #{isPrimary}
  */
ORDER BY
  latest.latest_activity_time IS NULL,
  latest.latest_activity_time DESC,
  c.id ASC,
  ct.is_primary DESC,
  ct.id ASC;
```

Sorting note: for a first-level contact module, sort recently active contacts first. If the UI wants a stable customer-grouped view, use `c.id ASC, ct.is_primary DESC, ct.id ASC`.

### 5.2 Create Contact Draft / 联系人新增草案

本节是后续 `POST /api/contacts` 的数据库支撑草案。本轮不写接口、不改 schema、不写 seed，只先把写入字段、校验和清理方式定清楚。

This is a draft contract for the future `POST /api/contacts` API. This round does not implement the API, change schema, or change seed data. It only defines the write fields, validation, and cleanup guidance.

Recommended endpoint:

```text
POST /api/contacts
```

Because contacts will be a first-level module, `customerId` should be in the request body. The user selects the owning real customer from a customer picker.

因为联系人会成为一级模块，建议把所属客户 `customerId` 放在请求体里，由前端在联系人新增表单中选择一个真实客户。

Request DTO suggestion:

```java
class CreateContactRequest {
    private Long customerId;          // Required; selected real customer.
    private String name;              // Required.
    private String mobile;            // Optional, but validate format and uniqueness when present.
    private String phone;
    private String wechat;
    private String departmentName;
    private String position;          // DB field; frontend may label it as title.
    private String contactRole;       // Or role; map to crm_contact.contact_role.
    private String influenceLevel;
    private Boolean isPrimary;
    private Long ownerUserId;
    private String status;            // Optional; default 正常.
    private String remark;
}
```

Phase 1 write table:

| Step | Table | Operation |
|---|---|---|
| 1 | `crm_contact` | Insert one contact row. |

Mapper insert sketch:

```sql
INSERT INTO crm_contact (
  id,
  customer_id,
  name,
  mobile,
  phone,
  wechat,
  department_name,
  position,
  contact_role,
  influence_level,
  is_primary,
  owner_user_id,
  status,
  remark,
  created_by,
  created_time
) VALUES (
  #{id},
  #{customerId},
  #{name},
  #{mobile},
  #{phone},
  #{wechat},
  #{departmentName},
  #{position},
  #{contactRole},
  #{influenceLevel},
  #{isPrimary},
  #{ownerUserId},
  #{status},
  #{remark},
  #{createdBy},
  NOW()
);
```

Validation rules:

| Validation / 校验 | Suggested behavior / 建议处理 |
|---|---|
| Customer exists / 所属客户存在 | `crm_customer.id = #{customerId}` must exist and should not be `status = '废弃'`. |
| Select real customer / 选择真实客户 | Use the derived `isRealCustomer` rule in 5.3. If the selected node is `ORGANIZATION`, reject with a readable message or require PM/product override. |
| Name required / 联系人姓名必填 | Trimmed `name` cannot be blank. Missing value returns `400`. |
| Mobile format / 手机号格式 | If present, validate basic mobile format in Service. DB only enforces uniqueness, not format. |
| Mobile duplicate / 手机号重复 | `uk_crm_contact_mobile(mobile)` enforces uniqueness when non-null. Convert duplicate-key failure to readable `409` or `400`. |
| Owner exists / 负责人存在 | If `ownerUserId` is present, `sys_user.id = ownerUserId AND status = '正常'` should exist. |
| Influence level / 影响力 | Prefer enabled `sys_dict_item.dict_code = 'influence_level'`; allow blank as `NULL`. |
| Status / 状态 | Default `正常`; if provided, restrict to `正常 / 离职 / 无效` or a future contact-status dictionary. |
| Primary contact / 主联系人 | DB has no unique constraint for one primary contact per customer. Recommended Phase 1: if `isPrimary = true` and the customer already has a primary contact, return `409` unless a later API explicitly supports switching. |

Primary-contact transaction alternatives:

```text
Simple Phase 1:
  validate no existing primary if isPrimary = true
  insert crm_contact

If product wants "make this one primary" in the same submit:
  BEGIN
    UPDATE crm_contact SET is_primary = 0 WHERE customer_id = #{customerId}
    INSERT INTO crm_contact (...)
  COMMIT
```

Recommendation: keep Phase 1 simple and reject duplicate primary contacts. The "switch primary contact" action can be a later explicit endpoint, which avoids hidden updates in an insert API.

ID strategy: `crm_contact.id` is `BIGINT PRIMARY KEY` and is not `AUTO_INCREMENT`. Follow the same Phase 1 backend convention as customer/activity creation: call application-side `IdGenerator.nextId()` in Service before Mapper insert. Do not use `SELECT MAX(id)+1`.

QA cleanup guidance:

```sql
-- Review by returned id or unique mobile.
SELECT id, customer_id, name, mobile, is_primary, status
FROM crm_contact
WHERE id = #{returnedId}
   OR mobile = #{mobile};

-- Cleanup. If later tests attach this contact to activities, delete relations first.
START TRANSACTION;
DELETE FROM crm_activity_contact_rel WHERE contact_id = #{returnedId};
DELETE FROM crm_contact WHERE id = #{returnedId};
COMMIT;
```

### 5.3 Customer vs Organization Node Classification / 客户/组织节点分层

`crm_customer` 当前同时承载组织层级节点和真实客户节点。为了不盲目改表，本轮先用派生规则给后端和前端一个统一口径：客户树仍展示所有节点，但客户统计、联系人新增所属客户、销售持有量等场景，可以用 `isRealCustomer` 过滤。

`crm_customer` currently stores both hierarchy nodes and real customer nodes. To avoid a premature schema change, Phase 1 should derive the classification in SQL/Service first: the customer tree can still show every node, while customer statistics, contact creation target selection, and owner-holding metrics can filter by `isRealCustomer`.

Recommended derived rule:

```text
isRealCustomer =
  has contact
  OR has activity
  OR has opportunity
  OR has task
  OR has approval
  OR has active public-pool record

nodeType = isRealCustomer ? "CUSTOMER" : "ORGANIZATION"
```

`ownerUserId` / `ownerName` must stay as ownership and display fields only. They must not make a hierarchy node a real customer by themselves. In Java Service terms, this rule is now `hasDirectBusinessEvidence`, not `hasOwner || hasDirectBusinessEvidence`.

`ownerUserId` / `ownerName` 只作为负责人/归属和展示字段，不能单独让一个层级节点变成真实客户。用 Java Service 类比，这里的判断已经从 `hasOwner || hasDirectBusinessEvidence` 收紧为只看 `hasDirectBusinessEvidence`。

DTO field suggestions for customer tree/list rows:

```java
class CustomerTreeNodeDto {
    private String nodeType;              // CUSTOMER / ORGANIZATION
    private Boolean isRealCustomer;
    private Integer contactCount;
    private Boolean hasBusinessActivity;
    private String latestActivityTime;
    private String latestActivityTitle;
}
```

Recommended source fields:

| DTO field | Source / 来源 | Note / 说明 |
|---|---|---|
| `nodeType` | Derived by counts below. | `CUSTOMER` or `ORGANIZATION`. |
| `isRealCustomer` | Derived boolean. | Use for statistics and contact-create customer picker. |
| `contactCount` | `COUNT(DISTINCT crm_contact.id)` with `status <> '无效'`. | Direct contact count under this node only, not recursive child count. |
| `hasBusinessActivity` | Any direct contact/activity/opportunity/task/approval/public-pool evidence. | Same evidence set as `isRealCustomer` in Phase 1; owner fields are excluded. |
| `latestActivityTime` | `MAX(crm_activity_record.activity_time)`. | Direct activity under this node only. |
| `latestActivityTitle` | Latest direct activity title. | Optional display field. |

Recommended SQL sketch:

```sql
WITH customer_business AS (
  SELECT
    c.id,
    COUNT(DISTINCT ct.id) AS contact_count,
    COUNT(DISTINCT ar.id) AS activity_count,
    COUNT(DISTINCT op.id) AS opportunity_count,
    COUNT(DISTINCT tk.id) AS task_count,
    COUNT(DISTINCT ap.id) AS approval_count,
    COUNT(DISTINCT pp.id) AS public_pool_count,
    MAX(ar.activity_time) AS latest_activity_time,
    SUBSTRING_INDEX(
      GROUP_CONCAT(ar.title ORDER BY ar.activity_time DESC, ar.id DESC SEPARATOR '||'),
      '||',
      1
    ) AS latest_activity_title
  FROM crm_customer c
  LEFT JOIN crm_contact ct ON ct.customer_id = c.id
   AND ct.status <> '无效'
  LEFT JOIN crm_activity_record ar ON ar.customer_id = c.id
   AND ar.is_deleted = 0
  LEFT JOIN crm_opportunity op ON op.customer_id = c.id
  LEFT JOIN crm_task tk ON tk.customer_id = c.id
  LEFT JOIN crm_approval_request ap ON ap.target_type = '客户'
   AND ap.target_id = c.id
  LEFT JOIN crm_public_pool_record pp ON pp.customer_id = c.id
   AND pp.exit_time IS NULL
  GROUP BY c.id
)
SELECT
  c.id AS id,
  c.customer_name AS customerName,
  c.customer_type AS customerType,
  c.parent_customer_id AS parentCustomerId,
  owner.display_name AS ownerName,
  cb.contact_count AS contactCount,
  DATE_FORMAT(cb.latest_activity_time, '%Y-%m-%d %H:%i') AS latestActivityTime,
  cb.latest_activity_title AS latestActivityTitle,
  CASE
    WHEN cb.contact_count > 0
      OR cb.activity_count > 0
      OR cb.opportunity_count > 0
      OR cb.task_count > 0
      OR cb.approval_count > 0
      OR cb.public_pool_count > 0
    THEN 1 ELSE 0
  END AS isRealCustomer,
  CASE
    WHEN cb.contact_count > 0
      OR cb.activity_count > 0
      OR cb.opportunity_count > 0
      OR cb.task_count > 0
      OR cb.approval_count > 0
      OR cb.public_pool_count > 0
    THEN 'CUSTOMER' ELSE 'ORGANIZATION'
  END AS nodeType,
  CASE
    WHEN cb.contact_count > 0
      OR cb.activity_count > 0
      OR cb.opportunity_count > 0
      OR cb.task_count > 0
      OR cb.approval_count > 0
      OR cb.public_pool_count > 0
    THEN 1 ELSE 0
  END AS hasBusinessActivity
FROM crm_customer c
LEFT JOIN customer_business cb ON cb.id = c.id
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
WHERE c.is_public_visible = 1
  AND c.status <> '废弃'
ORDER BY
  c.parent_customer_id IS NOT NULL,
  c.parent_customer_id,
  c.customer_type,
  c.id;
```

Service/API behavior:

- `GET /api/customers/tree` should still include both `CUSTOMER` and `ORGANIZATION` nodes so the hierarchy is complete.
- Statistics such as "real customer count" or "owner holdings" can filter `isRealCustomer = true`.
- `POST /api/contacts` should require selecting a `CUSTOMER` node unless PM/product explicitly allows attaching contacts to organization nodes.
- Empty organization nodes are allowed in the tree, but should not inflate sales-customer counts.
- `ownerName` can still be returned in DTOs for display and assignment. It is not a real-customer classification signal.

Risk and future proposal:

- Under the Phase 1 derived rule, a node with opportunity, activity, public-pool record, approval, task, or contact evidence becomes a real-customer candidate even if it has no contacts.
- A node with only `owner_user_id` or only `crm_customer_owner_change` history remains `ORGANIZATION` unless it also has one of the direct business-interaction records above.
- If product wants group/water-company nodes such as `龙岗水务集团` or `龙城水务` to be excluded from customer statistics despite direct opportunities or activities, the derived rule is not enough. Prepare a later schema proposal for `crm_customer.node_type` or `crm_customer.is_real_customer`, plus a migration/backfill rule.
- Do not add those fields in this round.

### 5.4 Read-only verification for contacts and node classification / 只读验证结果

Verification time: `2026-06-23 12:02 CST`.

Read-only SQL was executed against the current `crm-mysql` database. No schema, seed, or current database rows were changed.

Global contact list sample:

| Result / 结果 | Detail / 明细 |
|---|---|
| Contact rows | `7` active contacts returned by `GET /api/contacts` SQL. |
| Customer 3 contacts | Contacts `103 邓海波`, `101 徐耀琳`, `102 许龙`; latest activity titles come from activities `301/302`. |
| Other contact customers | Customer `4` has contact `104`; customer `6` has contact `105`; customer `7` has contact `106`; customer `8` has contact `107`. |
| WeChat sample | Contact `101 徐耀琳` returns `wechat = xyl-water`; other seed contacts currently have `NULL` WeChat. |

Current customer/business distribution:

| id | customerName | type | contacts | activities | opportunities | tasks | approvals | public pool | ownerName | New derived node |
|---:|---|---|---:|---:|---:|---:|---:|---:|---|---|
| 1 | 龙岗水务集团 | 集团 | 0 | 1 | 1 | 0 | 0 | 0 | 侯志刚 | `CUSTOMER` by direct activity/opportunity evidence |
| 2 | 龙城水务 | 水司 | 0 | 0 | 1 | 0 | 0 | 0 | 侯志刚 | `CUSTOMER` by direct opportunity evidence |
| 3 | 中心城水厂 | 水厂 | 3 | 2 | 1 | 1 | 0 | 0 | 侯志刚 | clear `CUSTOMER` |
| 4 | 獭湖水厂 | 水厂 | 1 | 0 | 1 | 0 | 0 | 0 | 侯志刚 | `CUSTOMER` by direct contact/opportunity evidence |
| 5 | 横岗水司 | 水司 | 0 | 0 | 0 | 0 | 1 | 1 | `NULL` | `CUSTOMER` because of public-pool/approval records |
| 6 | 荷坳水厂 | 水厂 | 1 | 0 | 0 | 0 | 1 | 0 | `NULL` | `CUSTOMER` by direct contact/approval evidence |
| 7 | 武汉某水务公司 | 公司 | 1 | 1 | 0 | 1 | 0 | 0 | 肖又兵 | `CUSTOMER` by direct contact/activity/task evidence |
| 8 | 华中环保设备咨询客户 | 公司 | 1 | 1 | 1 | 1 | 1 | 0 | 李敏 | `CUSTOMER` by direct business evidence |
| 9 | 龙岗北区管理中心 | 水司 | 0 | 0 | 0 | 0 | 0 | 0 | `NULL` | `ORGANIZATION` pure hierarchy node |

Important interpretation:

- `中心城水厂` is the clearest real customer in current seed: it has contacts, activities, opportunity, and task evidence.
- `龙岗水务集团` and `龙城水务` are still not pure organization nodes in the current seed, but not because of owner fields. `龙岗水务集团` has direct activity/opportunity evidence; `龙城水务` has direct opportunity evidence.
- The acceptance-feedback example remains valid as a rule: if `龙岗水务集团` or `龙城水务` had only owner assignment but no contacts, activities, opportunities, tasks, approvals, or public-pool records, they would be derived as `ORGANIZATION` and excluded from real-customer statistics.
- Current seed includes pure `ORGANIZATION` node `9 龙岗北区管理中心`. It is attached under `1 龙岗水务集团`, has no owner, and has no contact/activity/opportunity/task/approval/public-pool evidence.

SMOKE-078 / SMOKE-079 QA recheck:

- Run `database/verify/008_organization_node_smoke.sql` against `crm-mysql`.
- Expected result for customer `9`: `expected_node_type = ORGANIZATION`, `expected_is_real_customer = 0`, and all business evidence counts are `0`.
- Frontend/backend tree checks should show customer `9` in the hierarchy under `龙岗水务集团`, but real-customer statistics should exclude it.
- Rollback for local/dev only is documented at the bottom of `database/verify/008_organization_node_smoke.sql`.

---

## 6. Activity Records / 活动记录

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_activity_record`, `crm_activity_contact_rel`, `crm_contact`, `sys_user`, optionally `crm_opportunity` |
| 关键关联 / Relations | `activity.customer_id -> customer.id`; `activity.created_by -> sys_user.id`; `rel.activity_id -> activity.id`; `rel.contact_id -> contact.id` |
| 查询条件 / Conditions | `activity.customer_id = #{customerId}` and `is_deleted = 0`. |
| 排序建议 / Sorting | `activity_time DESC`, `id DESC`. |
| 是否已有 seed / Seed data | 有 / Yes. Current seed has 5 activities aligned with frontend mock. |
| DTO 建议 / DTO | `ActivityRecordDto`; `contactIds` can be loaded with a second query or aggregation. |

活动记录对应前端 `ActivityRecord[]`。一次活动可能关联多个联系人，所以需要中间表。活动记录没有 `nextAction`；它用 `nextFollowTime` 表示下次跟进时间。

Activity records map to frontend `ActivityRecord[]`. One activity can involve multiple contacts, so the relation table is required. Activity does not have `nextAction`; use `nextFollowTime` for the next follow-up time.

### demoData.ts mapping / 前端字段映射

| Frontend field | DB field / source | DTO field suggestion | Note |
|---|---|---|---|
| `id` | `crm_activity_record.id` | `id` | Direct. |
| `customerId` | `customer_id` | `customerId` | Direct. |
| `opportunityId` | `opportunity_id` | `opportunityId` | Nullable. |
| `contactIds` | `crm_activity_contact_rel.contact_id` | `contactIds` | One-to-many relation. |
| `title` | `title` | `title` | Direct. |
| `activityType` | `activity_type` | `activityType` | Direct. |
| `activityPurpose` | `activity_purpose` | `activityPurpose` | Direct. |
| `activityTime` | `activity_time` | `activityTime` | Direct. |
| `content` | `content` | `content` | Direct. |
| `customerFeedback` | `customer_feedback` | `customerFeedback` | Direct. |
| `followResult` | `follow_result` | `followResult` | Direct. |
| `nextFollowTime` | `next_follow_time` | `nextFollowTime` | Direct. |
| `creatorName` | `creator.display_name` | `creatorName` | Join creator. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  a.id,
  a.customer_id,
  a.opportunity_id,
  a.title,
  a.activity_type,
  a.activity_purpose,
  a.activity_time,
  a.content,
  a.customer_feedback,
  a.follow_result,
  a.next_follow_time,
  creator.display_name AS creator_name
FROM crm_activity_record a
LEFT JOIN sys_user creator ON creator.id = a.created_by
WHERE a.customer_id = #{customerId}
  AND a.is_deleted = 0
ORDER BY a.activity_time DESC, a.id DESC;
```

```sql
SELECT activity_id, contact_id
FROM crm_activity_contact_rel
WHERE activity_id IN (...)
ORDER BY activity_id, contact_id;
```

---

## 6.1 Create Activity Record / 活动记录新增

本节给前端活动记录新增表单原型和后端后续写接口使用。可以把它理解成先给 `ActivityController -> ActivityService -> ActivityMapper` 定好 insert 字段、外键校验和事务范围。

This section supports the frontend create-activity form prototype and the future backend write API. Treat it as the contract for `ActivityController -> ActivityService -> ActivityMapper`: insert fields, foreign-key validation, and transaction boundary.

### 6.1.1 Recommended endpoint / 推荐接口

Recommended:

```text
POST /api/customers/{customerId}/activities
```

Reason: activity creation is naturally scoped by customer. The Service can first validate customer existence from the path variable, then validate contacts/opportunity under the same customer before inserting.

原因：活动记录新增天然处在某个客户详情页上下文里。路径上的 `customerId` 让 Service 可以先校验客户存在，再校验联系人和机会是否属于这个客户。

Alternative:

```text
POST /api/activities
```

This is also workable, but then `customerId` must be trusted from request body. For Phase 1, prefer the customer-scoped endpoint.

### 6.1.2 Request DTO suggestion / 请求 DTO 建议

```java
class CreateActivityRequest {
    private Long customerId;          // Optional mirror of path customerId; path value wins.
    private List<Long> contactIds;    // Optional, can be empty.
    private String activityType;      // Required: 拜访 / 电话 / 微信 / 会议 / 来电 / 其他.
    private String activityPurpose;   // Optional: 维护关系 / 搜索项目 / 跟进项目 / ...
    private String activityTime;      // Required, e.g. yyyy-MM-dd HH:mm.
    private String title;             // Required.
    private String content;           // Required.
    private String customerFeedback;  // Optional.
    private String followResult;      // Optional.
    private String nextFollowTime;    // Optional. Activity still uses nextFollowTime, not nextAction.
    private Long opportunityId;       // Optional, must belong to same customer if present.
    private Long taskId;              // Optional, must belong to same customer if present.
    private String locationText;      // Optional.
    private Long creatorId;           // Usually from login user; body value should not override auth user.
}
```

Recommended frontend behavior:

- Use the path `customerId` as the source of truth.
- Let `contactIds` be an empty array when no contact is selected.
- Keep using `nextFollowTime`; do not add `nextAction` to activity records.
- In a real Spring Security integration, `creatorId` should come from the authenticated user rather than arbitrary request body.

### 6.1.3 Tables and transaction boundary / 涉及表与事务边界

Tables written:

| Step | Table | Operation |
|---|---|---|
| 1 | `crm_activity_record` | Insert the activity main row. |
| 2 | `crm_activity_contact_rel` | Insert zero or more contact relation rows. |

Transaction boundary:

```text
BEGIN
  insert crm_activity_record
  delete/insert crm_activity_contact_rel rows for the new activity id
COMMIT
```

For create flow there should be no old relation rows, but using one transaction still matters. If the main activity insert succeeds but contact relation insert fails, rollback the whole transaction. In Spring terms, put the Service method under `@Transactional`.

新增场景理论上没有旧关联行，但仍建议一个事务包住主表和关联表。主表插入成功、联系人关联插入失败时，整次新增应回滚。Java 类比就是 Service 方法加 `@Transactional`。

### 6.1.4 Validation rules / 校验规则

| Validation / 校验 | Suggested behavior / 建议处理 |
|---|---|
| Customer exists / 客户存在 | `crm_customer.id = path customerId` must exist and should not be deleted/abandoned if product requires. Missing customer returns unified `404`. |
| Contacts belong to customer / 联系人属于客户 | Every `contactId` must exist in `crm_contact` and `crm_contact.customer_id = customerId`; otherwise return `400`. |
| Opportunity belongs to customer / 机会属于客户 | If `opportunityId` is present, `crm_opportunity.customer_id = customerId`; otherwise return `400`. |
| Task belongs to customer / 任务属于客户 | If `taskId` is present, `crm_task.customer_id = customerId`; otherwise return `400`. |
| Activity type legal / 活动类型合法 | Check `sys_dict_item.dict_code = 'activity_type' AND item_value = #{activityType} AND enabled = 1`. |
| Activity time required / 活动时间必填 | `activityTime` maps to `crm_activity_record.activity_time` and cannot be null. |
| Title/content required / 标题和内容必填 | `title` and `content` are required by schema. |
| nextAction absent / 活动不加 nextAction | Continue using `nextFollowTime`; no schema change needed for `next_action`. |

### 6.1.5 Mapper insert sketch / Mapper 写入示例

Main insert:

```sql
INSERT INTO crm_activity_record (
  id,
  title,
  customer_id,
  opportunity_id,
  task_id,
  activity_type,
  activity_purpose,
  activity_time,
  content,
  customer_feedback,
  follow_result,
  next_follow_time,
  location_text,
  created_by,
  created_time
) VALUES (
  #{id},
  #{title},
  #{customerId},
  #{opportunityId},
  #{taskId},
  #{activityType},
  #{activityPurpose},
  #{activityTime},
  #{content},
  #{customerFeedback},
  #{followResult},
  #{nextFollowTime},
  #{locationText},
  #{creatorId},
  NOW()
);
```

Contact relation insert:

```sql
INSERT INTO crm_activity_contact_rel (activity_id, contact_id)
VALUES
  <foreach collection="contactIds" item="contactId" separator=",">
    (#{activityId}, #{contactId})
  </foreach>;
```

If `contactIds` is empty, skip the relation insert and return `contactIds = []` in the response.

ID strategy note: current seed uses explicit ids. Backend implementation should choose one consistent strategy before coding: database auto-increment is not enabled on `crm_activity_record.id`, so either add an application-side id generator in backend, or prepare a later schema proposal to change id generation. Do not silently rely on MySQL auto-increment for this table.

ID 策略注意：当前 `crm_activity_record.id` 不是自增列，seed 使用显式 ID。后端真正写接口前要先定一种策略：后端应用生成 ID，或后续另走 schema proposal 调整为自增/雪花 ID。不要默认以为 MySQL 会自动生成。

### 6.1.5.1 Activity ID generation strategy proposal / 活动 ID 生成策略 proposal

This is a decision proposal only. It does not change schema, seed, or current database rows.

本节只是决策 proposal，不修改 schema、seed 或当前数据库数据。

Current verified state:

| Check / 检查 | Result / 结果 |
|---|---|
| `crm_activity_record.id` schema | `BIGINT PRIMARY KEY`, no `AUTO_INCREMENT`. |
| Current activity seed ids | `301,302,303,304,305`; min `301`, max `305`, count `5`, currently continuous. |
| Relation table ids | `crm_activity_contact_rel.activity_id` references activities `301-304`; activity `305` intentionally has no contact relation. |
| Related core tables | `crm_customer`, `crm_contact`, `crm_opportunity`, `crm_task`, `crm_approval_request`, and `crm_activity_record` all use explicit `BIGINT PRIMARY KEY` without auto-increment. Some log/attachment tables use `AUTO_INCREMENT`. |

Option A: application-side Long ID generation.

```text
ActivityService.createActivity()
  -> long activityId = idGenerator.nextId()
  -> ActivityMapper.insertActivity(activityId, ...)
  -> ActivityMapper.insertActivityContacts(activityId, contactIds)
```

Impact:

| Area / 影响面 | Detail / 说明 |
|---|---|
| Spring Boot Mapper | Mapper SQL keeps `id` in the insert column list and receives `#{id}` from Service. |
| Transaction | Service generates id before insert, then uses the same id for main row and relation rows in one `@Transactional` method. |
| Tests | Unit tests can inject a deterministic `IdGenerator` that returns a known id, for example `900001L`. |
| Migration | No DB migration needed for Phase 1. Existing seed ids `301-305` remain untouched. |
| Batch import | Works well if import jobs share the same IdGenerator or allocate non-overlapping id ranges. |
| Rollback | No schema rollback needed. If a created row must be removed, delete relation rows and activity row by id. |
| Risk | Backend must provide a reliable generator; simple `MAX(id)+1` is not safe under concurrent requests. |

Recommended implementation shape:

```java
public interface IdGenerator {
    long nextId();
}
```

For Phase 1, this can be implemented by a small Snowflake-style generator or a centralized project `IdGenerator` if the backend already has one. Avoid `SELECT MAX(id) + 1` in Mapper because two concurrent requests can produce the same id.

Option B: database-side `AUTO_INCREMENT`.

Proposed schema direction if chosen later:

```sql
ALTER TABLE crm_activity_record
  MODIFY id BIGINT NOT NULL AUTO_INCREMENT;
```

Impact:

| Area / 影响面 | Detail / 说明 |
|---|---|
| Spring Boot Mapper | Mapper omits `id` from insert and uses generated key retrieval, such as MyBatis `useGeneratedKeys=true keyProperty="id"`. |
| Transaction | Main row must be inserted first to obtain id, then relation rows can be inserted. Still needs one transaction. |
| Tests | Tests can no longer assume exact ids unless DB is reset or generated ids are read from insert result. |
| Migration | Requires schema migration and review. Existing explicit seed ids `301-305` can remain, but auto-increment counter must advance beyond current max. |
| Batch import | Easier for single DB instance; harder when importing rows that already have external ids. |
| Rollback | Requires an inverse schema migration to remove auto-increment if rejected. |
| Risk | Changes current core-table pattern because most CRM business tables currently use explicit `BIGINT` ids. |

Option C: database sequence table.

Example direction if chosen later:

```sql
CREATE TABLE sys_id_sequence (
  biz_type VARCHAR(50) PRIMARY KEY,
  next_id BIGINT NOT NULL
);
```

Impact:

| Area / 影响面 | Detail / 说明 |
|---|---|
| Spring Boot Mapper | Service or Mapper must lock/update sequence row, then insert activity with returned id. |
| Transaction | Needs careful row locking, for example `SELECT ... FOR UPDATE`, to avoid duplicate ids. |
| Tests | Deterministic if sequence table is reset in test setup, but heavier than application generator. |
| Migration | Requires a new table and seed row, so it is a schema proposal, not a documentation-only change. |
| Batch import | Can reserve ranges, but implementation complexity is higher. |
| Rollback | Drop sequence table or remove sequence row if not adopted. |
| Risk | More moving parts for Phase 1; can become a mini ID service inside MySQL. |

Phase 1 recommendation:

- Use Option A: application-side Long ID generation.
- Keep `crm_activity_record.id BIGINT PRIMARY KEY` unchanged for now.
- Add or reuse one backend `IdGenerator` abstraction and inject it into `ActivityService`.
- Use deterministic generator stubs in tests.
- Revisit database-side ID generation only if the project decides to standardize all CRM business table ids around MySQL-generated keys.

Java backend analogy:

```text
Recommended Phase 1:
Controller -> Service calls IdGenerator -> Mapper insert with explicit id

Not recommended for Phase 1:
Mapper relies on MySQL auto_increment that the table does not currently have
```

### 6.1.6 Response DTO suggestion / 返回 DTO 建议

Return the same shape as current `ActivityRecordDto` after creation:

```java
class ActivityRecordDto {
    private Long id;
    private Long customerId;
    private Long opportunityId;
    private List<Long> contactIds;
    private String title;
    private String activityType;
    private String activityPurpose;
    private String activityTime;
    private String content;
    private String customerFeedback;
    private String followResult;
    private String nextFollowTime;
    private String creatorName;
}
```

After insert, backend can either:

- re-query the created activity by id using the existing read Mapper shape; or
- assemble the response from request + generated id + creator display name.

Prefer re-query for Phase 1 because it keeps response formatting consistent with `GET /api/customers/{id}/activities`.

### 6.1.7 Read-only verification samples / 只读验证样例

Verification time: `2026-06-22 20:03 CST`.

Current DB supports the create-activity form fields:

| Check / 检查 | Result / 结果 |
|---|---|
| Activity main table fields | `crm_activity_record` has `title`, `customer_id`, `opportunity_id`, `task_id`, `activity_type`, `activity_purpose`, `activity_time`, `content`, `customer_feedback`, `follow_result`, `next_follow_time`, `location_text`, `created_by`, `created_time`, `is_deleted`. |
| Contact relation table | `crm_activity_contact_rel(activity_id, contact_id)` exists with cascade delete from activity. |
| Customer 3 activity samples | Customer `3` has activities `301` and `302`. |
| Contact relation samples | Activity `301` links contacts `101 徐耀琳` and `103 邓海波`; activity `302` links contact `102 许龙`; all contacts belong to customer `3`. |
| Activity type dictionary | `sys_dict_item` has enabled `activity_type` values: `拜访 / 电话 / 微信 / 会议 / 来电 / 其他`. |
| Opportunity relation sample | Opportunity `201 中心城水厂加药系统改造项目` belongs to customer `3`, so it is a valid `opportunityId` for a customer `3` create form. |

Current support conclusion:

- Existing tables support activity creation with contact associations.
- No schema change is required for the basic create-activity form, except that backend must decide activity id generation before implementing writes.
- Activity records still use `nextFollowTime`; do not add activity-level `nextAction` in this round.

### 6.1.8 API smoke and cleanup support / 接口验收与清理支撑

Support file:

```text
database/verify/007_activity_create_api_smoke_support.sql
```

Purpose:

- Give backend and QA a reviewable database-side checklist for `POST /api/customers/{customerId}/activities`.
- Keep the default executable SQL read-only: baseline checks, post-create review queries, and negative-scenario reference queries.
- Provide commented cleanup SQL for test rows created by the backend API, deleting `crm_activity_contact_rel` before `crm_activity_record`.

Recommended QA flow:

```text
1. Run the baseline SELECTs.
2. Call POST /api/customers/3/activities with a backend-generated Long id, for example 900301.
3. Run the post-create review queries by id/title.
4. Verify relation rows for contacts 101 and 103.
5. Run negative API cases: contact not under customer, opportunity not under customer, illegal activity type.
6. If a test row was created, manually execute the commented cleanup SQL after review.
```

Baseline verified on `2026-06-22 20:43 CST`:

| Check / 检查 | Result / 结果 |
|---|---|
| Current activities | `5`, max id `305`. |
| Current activity-contact relations | `5`. |
| Valid customer 3 contacts | Contacts `101 徐耀琳` and `103 邓海波` both belong to customer `3`. |
| Valid customer 3 opportunity | Opportunity `201 中心城水厂加药系统改造项目` belongs to customer `3`. |
| Creator sample | User `3 侯志刚` exists and is active. |
| Enabled activity types | `拜访 / 电话 / 微信 / 会议 / 来电 / 其他`. |
| Proposal/test row proof | Test id `900301` and title `QA活动新增接口事务验证-900301` currently match `0` rows. |

Important notes:

- This support file does not replace backend transaction tests. It is the database-side acceptance checklist after `ActivityService(@Transactional)` calls `insertActivity` and `insertActivityContacts`.
- Do not use `SELECT MAX(id)+1` for write tests; Phase 1 expects the backend application-side `IdGenerator` to provide the Long id.
- Activity records continue to use `nextFollowTime`; there is still no activity-level `nextAction`.

---

## 7. Opportunities / 销售机会

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_opportunity`, `sys_user`, `crm_activity_record` |
| 关键关联 / Relations | `opportunity.customer_id -> customer.id`; `owner_user_id -> sys_user.id`; `activity.opportunity_id -> opportunity.id` |
| 查询条件 / Conditions | `crm_opportunity.customer_id = #{customerId}`. |
| 排序建议 / Sorting | Active items first, then `expected_close_date ASC`, `id DESC`. |
| 是否已有 seed / Seed data | 有 / Yes. Current seed has 5 opportunities aligned with frontend mock. |
| DTO 建议 / DTO | `OpportunityListItemDto` |

销售机会对应前端 `Opportunity[]`。`nextAction` 已经落到 `crm_opportunity.next_action`；`latestActivityTime` 建议继续由活动表聚合出来。

Opportunities map to frontend `Opportunity[]`. `nextAction` now maps to `crm_opportunity.next_action`; `latestActivityTime` should still be derived from activity records.

### demoData.ts mapping / 前端字段映射

| Frontend field | DB field / source | DTO field suggestion | Note |
|---|---|---|---|
| `id` | `crm_opportunity.id` | `id` | Direct. |
| `customerId` | `crm_opportunity.customer_id` | `customerId` | Direct. |
| `opportunityName` | `crm_opportunity.opportunity_name` | `opportunityName` | Direct. |
| `ownerName` | `owner.display_name` | `ownerName` | Join owner. |
| `amount` | `amount` | `amount` | Direct. |
| `expectedCloseDate` | `expected_close_date` | `expectedCloseDate` | Direct. |
| `stage` | `stage` | `stage` | Direct. |
| `winRate` | `win_rate` | `winRate` | Direct. |
| `status` | `status` | `status` | Direct. |
| `opportunitySource` | `opportunity_source` | `opportunitySource` | Direct. |
| `nextAction` | `next_action` | `nextAction` | Phase 1 confirmed. |
| `latestActivityTime` | `MAX(activity_time)` from `crm_activity_record` | `latestActivityTime` | Derived; no extra column. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  o.id,
  o.customer_id,
  o.opportunity_name,
  owner.display_name AS owner_name,
  o.amount,
  o.expected_close_date,
  o.stage,
  o.win_rate,
  o.status,
  o.opportunity_source,
  o.next_action,
  latest.latest_activity_time
FROM crm_opportunity o
LEFT JOIN sys_user owner ON owner.id = o.owner_user_id
LEFT JOIN (
  SELECT opportunity_id, MAX(activity_time) AS latest_activity_time
  FROM crm_activity_record
  WHERE is_deleted = 0 AND opportunity_id IS NOT NULL
  GROUP BY opportunity_id
) latest ON latest.opportunity_id = o.id
WHERE o.customer_id = #{customerId}
ORDER BY
  CASE o.status WHEN '进行中' THEN 0 WHEN '暂停' THEN 1 WHEN '赢单' THEN 2 ELSE 3 END,
  o.expected_close_date ASC,
  o.id DESC;
```

---

## 8. Tasks / 任务

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_task`, `sys_user`, optionally `crm_opportunity`, `crm_contact` |
| 关键关联 / Relations | `task.customer_id -> customer.id`; `assigner_user_id -> sys_user.id`; `executor_user_id -> sys_user.id`; optional `contact_id` and `opportunity_id` |
| 查询条件 / Conditions | `crm_task.customer_id = #{customerId}`. |
| 排序建议 / Sorting | Unfinished first, overdue first, then `due_time ASC`, `id DESC`. |
| 是否已有 seed / Seed data | 有 / Yes. Current seed has 3 tasks aligned with frontend mock. |
| DTO 建议 / DTO | `TaskListItemDto` |

任务对应前端 `TaskItem[]`。`assignerName`、`executorName` 从 `sys_user` 查；`nextAction` 已落到 `crm_task.next_action`；`priority` 统一返回 `紧急 / 重要 / 普通`。

Tasks map to frontend `TaskItem[]`. Resolve `assignerName` and `executorName` from `sys_user`. `nextAction` maps to `crm_task.next_action`, and `priority` returns the standardized values `紧急 / 重要 / 普通`.

### demoData.ts mapping / 前端字段映射

| Frontend field | DB field / source | DTO field suggestion | Note |
|---|---|---|---|
| `id` | `crm_task.id` | `id` | Direct. |
| `customerId` | `crm_task.customer_id` | `customerId` | Direct. |
| `opportunityId` | `crm_task.opportunity_id` | `opportunityId` | Nullable. |
| `taskTitle` | `crm_task.task_title` | `taskTitle` | Direct. |
| `taskType` | `crm_task.task_type` | `taskType` | Direct. |
| `assignerName` | `assigner.display_name` | `assignerName` | Join `sys_user`. |
| `executorName` | `executor.display_name` | `executorName` | Join `sys_user`. |
| `dueTime` | `due_time` | `dueTime` | Direct. |
| `status` | `status` | `status` | Direct. |
| `taskContent` | `task_content` | `taskContent` | Direct. |
| `nextAction` | `next_action` | `nextAction` | Phase 1 confirmed. |
| `priority` | `priority` | `priority` | Return `紧急 / 重要 / 普通`. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  t.id,
  t.customer_id,
  t.opportunity_id,
  t.task_title,
  t.task_type,
  assigner.display_name AS assigner_name,
  executor.display_name AS executor_name,
  t.due_time,
  t.status,
  t.task_content,
  t.next_action,
  t.priority
FROM crm_task t
LEFT JOIN sys_user assigner ON assigner.id = t.assigner_user_id
LEFT JOIN sys_user executor ON executor.id = t.executor_user_id
WHERE t.customer_id = #{customerId}
ORDER BY
  CASE t.status WHEN '逾期' THEN 0 WHEN '待处理' THEN 1 WHEN '进行中' THEN 2 ELSE 3 END,
  t.due_time ASC,
  t.id DESC;
```

---

## 9. Approvals / 审批

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_approval_request`, `sys_user`, optionally `crm_customer` |
| 关键关联 / Relations | `applicant_user_id -> sys_user.id`; `approver_user_id -> sys_user.id`; `target_id -> crm_customer.id` when `target_type = '客户'` |
| 查询条件 / Conditions | `target_type = '客户' AND target_id = #{customerId}`. |
| 排序建议 / Sorting | `created_time DESC, id DESC` for API display; if product wants pending-first later, add a status CASE before time sorting. |
| 是否已有 seed / Seed data | 有 / Yes. Current seed has 3 approvals aligned with frontend mock. |
| DTO 建议 / DTO | `ApprovalRequestDto` |

审批对应前端 `ApprovalRequest[]`。前端字段 `customerId` 实际来自审批目标：`target_type = '客户'` 且 `target_id = customerId`。

Approvals map to frontend `ApprovalRequest[]`. Frontend `customerId` comes from approval target: `target_type = '客户'` and `target_id = customerId`.

### demoData.ts mapping / 前端字段映射

| Frontend field | DB field / source | DTO field suggestion | Note |
|---|---|---|---|
| `id` | `crm_approval_request.id` | `id` | Direct. |
| `customerId` | `target_id` | `customerId` | Only when `target_type = '客户'`. |
| `approvalType` | `approval_type` | `approvalType` | Direct. |
| `targetType` | `target_type` | `targetType` | Return `客户` for customer approvals. |
| `targetId` | `target_id` | `targetId` | Same value as customer id for this endpoint. |
| `applicantName` | `applicant.display_name` | `applicantName` | Join `sys_user`. |
| `approverName` | `approver.display_name` | `approverName` | Nullable. |
| `status` | `status` | `status` | Direct. |
| `reason` / `applyReason` | `apply_reason` | `reason` | Current customer DTO uses `reason`; older frontend naming may still read `applyReason`. |
| `applyTime` | `created_time` | `applyTime` | Alias DB `created_time`; there is no physical `apply_time` column. |
| `remark` | `approve_comment` | `remark` | Nullable for pending approvals. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  ar.id,
  ar.approval_type AS approvalType,
  ar.target_type AS targetType,
  ar.target_id AS targetId,
  ar.target_id AS customerId,
  ar.apply_reason AS reason,
  ar.status,
  DATE_FORMAT(ar.created_time, '%Y-%m-%d %H:%i') AS applyTime,
  applicant.display_name AS applicantName,
  approver.display_name AS approverName,
  ar.approve_comment AS remark
FROM crm_approval_request ar
LEFT JOIN sys_user applicant ON applicant.id = ar.applicant_user_id
LEFT JOIN sys_user approver ON approver.id = ar.approver_user_id
WHERE ar.target_type = '客户'
  AND ar.target_id = #{customerId}
ORDER BY
  ar.created_time DESC,
  ar.id DESC;
```

---

## 10. Public Pool / 公海池

### Module notes / 模块说明

| Item | Detail |
|---|---|
| 涉及表 / Tables | `crm_customer`, `crm_public_pool_record`, `crm_approval_request`, `sys_user` |
| 关键关联 / Relations | `pool.customer_id -> customer.id`; `pool.enter_by -> sys_user.id`; `pool.exit_to_user_id -> sys_user.id`; `pool.approval_id -> approval.id` |
| 查询条件 / Conditions | Current pool: `customer.status = '公海'` and latest pool record `exit_time IS NULL`. |
| 排序建议 / Sorting | `pool.enter_time DESC`, `customer.id DESC`. |
| 是否已有 seed / Seed data | 有 / Yes. Customer `5 横岗水司` has one public pool record. |
| DTO 建议 / DTO | `PublicPoolCustomerDto` |

公海池当前前端没有单独 Type，但左侧导航已有“公海池”。数据库用 `crm_customer.status = '公海'` 表示当前公海客户，并用 `crm_public_pool_record` 保留进入/离开公海历史。

The frontend has no standalone public-pool type yet, but the navigation already includes it. The DB represents current public-pool customers with `crm_customer.status = '公海'`, while `crm_public_pool_record` stores enter/exit history.

### DTO field suggestion / DTO 字段建议

| DTO field | DB field / source | Note |
|---|---|---|
| `customerId` | `crm_customer.id` | Customer id. |
| `customerName` | `crm_customer.customer_name` | Customer name. |
| `customerType` | `crm_customer.customer_type` | Customer type. |
| `customerLevel` | `crm_customer.customer_level` | Nullable. |
| `customerSource` | `crm_customer.customer_source` | Direct. |
| `lastFollowTime` | `crm_customer.last_follow_time` | Direct. |
| `enterReason` | `crm_public_pool_record.enter_reason` | Direct. |
| `enterTime` | `crm_public_pool_record.enter_time` | Direct. |
| `enterByName` | `enter_user.display_name` | Join `sys_user`. |
| `pendingApprovalId` | `crm_approval_request.id` | Nullable. |
| `pendingApprovalStatus` | `crm_approval_request.status` | Nullable. |

### Mapper SQL sketch / Mapper 查询示例

```sql
SELECT
  c.id AS customer_id,
  c.customer_name,
  c.customer_type,
  c.customer_level,
  c.customer_source,
  c.last_follow_time,
  pool.enter_reason,
  pool.enter_time,
  enter_user.display_name AS enter_by_name,
  approval.id AS pending_approval_id,
  approval.status AS pending_approval_status
FROM crm_customer c
JOIN crm_public_pool_record pool ON pool.customer_id = c.id
LEFT JOIN sys_user enter_user ON enter_user.id = pool.enter_by
LEFT JOIN crm_approval_request approval ON approval.id = pool.approval_id
WHERE c.status = '公海'
  AND pool.exit_time IS NULL
ORDER BY pool.enter_time DESC, c.id DESC;
```

---

## 10.1 Customer Duplicate Check / 客户查重

本节给前端客户查重原型和后端后续接口使用。可以把它理解为先给 `DuplicateCheckController -> DuplicateCheckService -> DuplicateCheckMapper` 画好 Mapper 查询图：哪些字段能查、哪些算强重复、哪些只是弱提示。

This section supports the frontend duplicate-check prototype and the future backend API. Treat it as the Mapper contract for `DuplicateCheckController -> DuplicateCheckService -> DuplicateCheckMapper`: which fields can be queried, which matches are strong duplicates, and which matches are weak warnings.

### 10.1.1 Scope and schema support / 范围与字段支持

Recommended endpoint:

```text
POST /api/customers/duplicate-check
```

Current Phase 1 duplicate-check dimensions:

| Dimension / 维度 | DB support / 数据库支持 | Suggested result level / 建议等级 | Note / 说明 |
|---|---|---|---|
| Customer name + parent / 客户名称 + 上级客户 | `crm_customer.customer_name` + `crm_customer.parent_customer_id` | Strong duplicate / 强重复 | Schema already has `uk_crm_customer_parent_name(parent_customer_id, customer_name)`. |
| Contact mobile / 联系人手机号 | `crm_contact.mobile` joined to `crm_customer` | Strong duplicate / 强重复 | Schema already has `uk_crm_contact_mobile(mobile)`. |
| Unified social credit code / 统一社会信用代码 | `crm_customer.unified_social_credit_code` | Strong duplicate / 强重复 | Schema exists and has `uk_crm_customer_credit_code`; current seed has no non-null sample value. |
| Customer short name fuzzy match / 客户简称弱匹配 | `crm_customer.customer_short_name` | Weak duplicate / 弱重复 | Use `LIKE` for warning only; do not block solely by this rule. |

Important correction: unified social credit code is not a schema gap. The column already exists. The current limitation is seed coverage: all current seed rows have `unified_social_credit_code IS NULL`, so this dimension can be documented but cannot be demonstrated with a positive seed hit yet.

重要纠正：统一社会信用代码不是 schema 缺口，当前表里已有 `unified_social_credit_code` 并带唯一约束。当前限制是 seed 覆盖：现有 seed 里该字段全为空，因此只能验证字段存在，不能用现有 seed 做命中样例。

### 10.1.2 Request DTO suggestion / 请求 DTO 建议

```java
class CustomerDuplicateCheckRequest {
    private Long customerId; // Nullable. Used to exclude self when editing.
    private String customerName;
    private Long parentCustomerId;
    private String parentCustomerName; // Optional helper for prototypes.
    private String contactMobile;
    private String unifiedSocialCreditCode;
    private String customerShortName;
}
```

Frontend may pass `parentCustomerName` during prototype work, but the stable backend contract should prefer `parentCustomerId` once the selected parent is known. This avoids ambiguous parent names.

前端原型阶段可以传 `parentCustomerName` 辅助查找，但长期后端合同建议优先使用 `parentCustomerId`。这和 Java 后端里不要只靠名称做外键关联是一个道理：ID 更稳定。

### 10.1.3 Response DTO suggestion / 响应 DTO 建议

```java
class CustomerDuplicateCheckResponse {
    private boolean hasStrongDuplicate;
    private boolean hasWeakDuplicate;
    private List<CustomerDuplicateMatchDto> matches;
}

class CustomerDuplicateMatchDto {
    private String matchType;      // NAME_PARENT / CONTACT_MOBILE / CREDIT_CODE / SHORT_NAME
    private String duplicateLevel; // STRONG / WEAK / ERROR
    private String message;
    private Long customerId;
    private String customerName;
    private Long parentCustomerId;
    private String parentCustomerName;
    private String customerShortName;
    private String matchedField;
    private String matchedValue;
    private Long contactId;
    private String contactName;
    private String status;
}
```

Recommended duplicate levels:

| Level / 等级 | Meaning / 含义 | Suggested frontend behavior / 前端建议 |
|---|---|---|
| `STRONG` | Same name under same parent, same contact mobile, or same credit code. | Block submit or require explicit manager override. |
| `WEAK` | Short-name fuzzy match only. | Show warning and related customers; do not block by default. |
| `ERROR` | Required check input is missing or ambiguous, for example `customerName` without `parentCustomerId` in strict mode. | Ask frontend/user to complete the missing field. |

### 10.1.4 Mapper SQL suggestions / Mapper SQL 建议

Name + parent strong duplicate:

```sql
SELECT
  c.id AS customerId,
  c.customer_name AS customerName,
  c.parent_customer_id AS parentCustomerId,
  parent.customer_name AS parentCustomerName,
  c.customer_short_name AS customerShortName,
  c.status AS status
FROM crm_customer c
LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
WHERE c.customer_name = #{customerName}
  AND (
    (#{parentCustomerId} IS NULL AND c.parent_customer_id IS NULL)
    OR c.parent_customer_id = #{parentCustomerId}
  )
  AND (#{customerId} IS NULL OR c.id <> #{customerId});
```

If prototype input only has `parentCustomerName`, first resolve it:

```sql
SELECT id
FROM crm_customer
WHERE customer_name = #{parentCustomerName}
ORDER BY id
LIMIT 2;
```

If this returns more than one row in a future larger dataset, return `ERROR` and ask the user to select a parent by id.

Contact mobile strong duplicate:

```sql
SELECT
  ct.id AS contactId,
  ct.name AS contactName,
  ct.mobile AS matchedValue,
  c.id AS customerId,
  c.customer_name AS customerName,
  c.parent_customer_id AS parentCustomerId,
  parent.customer_name AS parentCustomerName,
  c.customer_short_name AS customerShortName,
  c.status AS status
FROM crm_contact ct
JOIN crm_customer c ON c.id = ct.customer_id
LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
WHERE ct.mobile = #{contactMobile}
  AND (#{customerId} IS NULL OR c.id <> #{customerId});
```

Unified social credit code strong duplicate:

```sql
SELECT
  c.id AS customerId,
  c.customer_name AS customerName,
  c.parent_customer_id AS parentCustomerId,
  parent.customer_name AS parentCustomerName,
  c.customer_short_name AS customerShortName,
  c.unified_social_credit_code AS matchedValue,
  c.status AS status
FROM crm_customer c
LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
WHERE c.unified_social_credit_code = #{unifiedSocialCreditCode}
  AND c.unified_social_credit_code IS NOT NULL
  AND c.unified_social_credit_code <> ''
  AND (#{customerId} IS NULL OR c.id <> #{customerId});
```

Customer short-name weak duplicate:

```sql
SELECT
  c.id AS customerId,
  c.customer_name AS customerName,
  c.parent_customer_id AS parentCustomerId,
  parent.customer_name AS parentCustomerName,
  c.customer_short_name AS customerShortName,
  c.status AS status
FROM crm_customer c
LEFT JOIN crm_customer parent ON parent.id = c.parent_customer_id
WHERE c.customer_short_name IS NOT NULL
  AND c.customer_short_name <> ''
  AND c.customer_short_name LIKE CONCAT('%', #{customerShortNameKeyword}, '%')
  AND (#{customerId} IS NULL OR c.id <> #{customerId})
ORDER BY c.id;
```

Service assembly note:

- Run only the queries whose input values are present. Do not query `LIKE '%%'`.
- Trim request strings before querying.
- For create flow, `customerId` is null. For edit flow, pass current `customerId` to exclude self.
- Strong matches should set `hasStrongDuplicate = true`; weak matches only set `hasWeakDuplicate = true`.

### 10.1.5 Read-only verification samples / 只读验证样例

Verification time: `2026-06-22 19:43 CST`.

Current seed supports these positive checks:

| Check / 检查 | Input / 输入 | Result / 结果 |
|---|---|---|
| Name + parent / 名称 + 上级 | `customerName = 中心城水厂`, parent `龙城水务(id=2)` | Hits customer `3 中心城水厂`, `parentCustomerId = 2`, status `正常`. |
| Contact mobile / 联系人手机号 | `13713917218` | Hits contact `101 徐耀琳`, customer `3 中心城水厂`. |
| Short-name weak match / 简称弱匹配 | keyword `中心` | Hits customer `3 中心城水厂`, short name `中心城`. |
| Unified social credit code / 统一社会信用代码 | Any positive seed sample | Cannot demonstrate a positive hit because current seed has `0` non-null credit codes. Column and unique index exist. |

Current schema/seed conclusion:

- Existing schema supports all four Phase 1 dimensions.
- No schema change is required for the first duplicate-check API.
- If QA needs a positive credit-code duplicate sample, prepare a separate seed proposal later; do not silently add it in this documentation round.

Optional credit-code demo seed proposal:

- Proposal file: [006_customer_credit_code_duplicate_seed_proposal.sql](</Users/lijiahao/Desktop/Customer Management/database/proposals/006_customer_credit_code_duplicate_seed_proposal.sql>)
- Status: review draft only; not executed; not placed under `database/init`.
- Proposed sample: customer `3 中心城水厂`, `unified_social_credit_code = 91440300MA5DEMO003`.
- Intended smoke after approval: call `POST /api/customers/duplicate-check` with `unifiedSocialCreditCode = 91440300MA5DEMO003` and expect a strong `CREDIT_CODE` match for customer `3`.
- Formal seed remains unchanged until PM/user approval. Current running database should still report `0` non-null credit-code values.

## 10.2 Customer Create / 客户新增

本节给前端新建客户表单和后端后续 `POST /api/customers` 写接口使用。可以把它理解为先给 `CustomerController.create -> CustomerService -> CustomerMapper.insertCustomer` 定好 insert 字段、唯一校验、默认值、DTO 和 QA 清理方式。

This section supports the frontend create-customer form and the future backend `POST /api/customers` write API. Treat it as the contract for `CustomerController.create -> CustomerService -> CustomerMapper.insertCustomer`: insert fields, uniqueness validation, defaults, DTO shape, and QA cleanup.

### 10.2.1 Recommended endpoint / 推荐接口

Recommended:

```text
POST /api/customers
```

Create-customer is not scoped under an existing customer path, because the new row may be a root customer or a child customer. If a parent is selected, pass `parentCustomerId` in the request body.

客户新增不建议放在某个已有客户路径下面，因为新客户可能是根客户，也可能是子客户。若选择了上级客户，请在请求体里传 `parentCustomerId`。

### 10.2.2 Request DTO suggestion / 请求 DTO 建议

```java
class CreateCustomerRequest {
    private String customerName;               // Required.
    private String customerShortName;          // Optional.
    private String customerType;               // Required: 集团 / 水司 / 水厂 / 公司 / 政府单位 / 其他.
    private Long parentCustomerId;             // Optional; preferred over parentCustomerName.
    private String parentCustomerName;         // Prototype helper only; resolve to id before insert.
    private Long ownerUserId;                  // Optional; preferred stable owner identifier.
    private String ownerName;                  // Prototype helper only; resolve to sys_user.id if used.
    private String customerSource;             // Optional; default 销售自拓.
    private String status;                     // Optional; default 正常.
    private String phone;                      // Customer/company phone only.
    private String contactMobile;              // Optional duplicate-check input; do not write to crm_customer.
    private String mobile;                     // Frontend alias for contactMobile; do not persist to crm_customer.phone.
    private String unifiedSocialCreditCode;    // Optional; unique when nonblank.
    private String industry;
    private String province;
    private String city;
    private String district;
    private String address;
    private String remark;
    private CustomerWechatInfoDto wechatInfo;  // Preferred structured input.
    private String companyWechat;              // Optional flat input.
    private String enterpriseWechat;
    private String customerGroupWechat;
    private String officialAccount;
}
```

Phone/mobile boundary:

| Frontend field / 前端字段 | Recommended DB meaning / 推荐落库含义 | Contract decision / 合同建议 |
|---|---|---|
| `phone` | `crm_customer.phone` | Customer/company phone or main customer-level phone. |
| `mobile` | Frontend alias for contact mobile in the current create form. | Use for duplicate-check/contact-mobile warning only; do not persist to `crm_customer.phone`. |
| `contactMobile` | `crm_contact.mobile` if a contact is created later. | Phase 1 customer create should not insert `crm_contact`; use only for duplicate-check warning. |

PM 已拍板：客户电话与联系人手机号分开，客户新增一期只写 `crm_customer`，首联系人后续另开接口。当前前端新建客户表单显示“手机号”，并把同一个值传给查重的 `mobile/contactMobile`；后端应把它视为联系人手机号/查重输入，不要自动写入 `crm_customer.phone`。只有请求明确传 `phone` 时，才写 `crm_customer.phone`。

PM decision: customer/company phone and contact mobile are separate. Phase 1 create-customer writes only `crm_customer`; primary contact creation will be handled by a later endpoint. The current frontend create form labels the field as mobile and sends it to duplicate-check as both `mobile` and `contactMobile`; backend should treat it as contact-mobile/duplicate-check input and must not automatically persist it into `crm_customer.phone`. Write `crm_customer.phone` only when the request explicitly provides `phone`.

### 10.2.3 Tables and transaction boundary / 涉及表与事务边界

Phase 1 writes only:

| Step | Table | Operation |
|---|---|---|
| 1 | `crm_customer` | Insert the customer main row. |

一期客户新增建议只写 `crm_customer` 单表。不要在本接口里顺手写 `crm_contact`，否则手机号、联系人姓名、联系人角色、主联系人等字段都需要另一套校验和事务合同。

For Phase 1, the create-customer API should write only `crm_customer`. Do not silently insert `crm_contact` in this endpoint; that needs a separate contract for contact name, mobile, role, primary flag, and transaction behavior.

Transaction boundary:

```text
BEGIN
  insert crm_customer
COMMIT
```

For the single-table Phase 1 flow, a transaction is still acceptable but not complex. If the product later requires “create customer + primary contact” in one submit, define a new transaction boundary:

```text
BEGIN
  insert crm_customer
  insert crm_contact
COMMIT
```

### 10.2.4 Validation rules / 校验规则

| Validation / 校验 | Suggested behavior / 建议处理 |
|---|---|
| Customer name required / 客户名称必填 | Trimmed `customerName` cannot be blank. Missing value returns `400`. |
| Customer type legal / 客户类型合法 | Check `sys_dict_item.dict_code = 'customer_type' AND item_value = #{customerType} AND enabled = 1`. |
| Parent exists / 上级客户存在 | If `parentCustomerId` is present, `crm_customer.id = parentCustomerId` must exist. |
| Parent helper name / 上级名称辅助 | If only `parentCustomerName` is provided, resolve it to one id. If 0 or more than 1 rows match, return `400` and ask frontend to pass `parentCustomerId`. |
| Owner exists / 负责人存在 | If `ownerUserId` is present, `sys_user.id = ownerUserId AND status = '正常'` should exist. If only `ownerName` is provided, resolve `sys_user.display_name`; ambiguous names should return `400`. |
| Source legal / 来源合法 | Check `customer_source` dictionary; default to `销售自拓` when absent. |
| Status legal / 状态合法 | Check `customer_status` dictionary; default to `正常` when absent. |
| Name + parent unique / 名称 + 上级唯一 | Run duplicate-check first; DB also has `uk_crm_customer_parent_name(parent_customer_id, customer_name)`. Convert duplicate-key failure to readable `409` or `400`. |
| Credit code unique / 统一社会信用代码唯一 | Nonblank `unifiedSocialCreditCode` maps to `crm_customer.unified_social_credit_code`; DB has `uk_crm_customer_credit_code`. Convert duplicate-key failure to readable `409` or `400`. |
| WeChat JSON shape / 微信 JSON 结构 | Accept either `wechatInfo` object or flat fields; persist only the four recommended keys. Empty object can be stored as `NULL`. |
| Creator exists / 创建人存在 | `created_by` should come from logged-in user after auth. Before auth, use a known seed user such as `1` only as temporary backend behavior. |

Recommended pre-submit flow:

```text
Frontend form
  -> POST /api/customers/duplicate-check
  -> no strong duplicate or explicit override
  -> POST /api/customers
```

Java analogy:

```text
Controller receives CreateCustomerRequest
  -> Service trims/defaults/validates dictionaries and foreign keys
  -> Service calls IdGenerator.nextId()
  -> Mapper.insertCustomer(command)
  -> Service re-queries CustomerDetailDto by id and returns it
```

### 10.2.5 Defaults and ID strategy / 默认值与 ID 策略

Recommended defaults:

| Field / 字段 | Default / 默认值 | Note / 说明 |
|---|---|---|
| `id` | Backend application-side `IdGenerator.nextId()` | `crm_customer.id` is `BIGINT PRIMARY KEY` and is not `AUTO_INCREMENT`. Do not use `SELECT MAX(id)+1`. |
| `customerSource` | `销售自拓` | Matches current frontend create form default. Validate against `customer_source` dictionary. |
| `status` | `正常` | Matches current frontend create form default. Validate against `customer_status` dictionary. |
| `is_public_visible` | `1` | Existing DB default and Phase 1 visibility assumption. |
| `customerLevel` | `NULL` or optional request value | Current create form does not ask for level; avoid inventing a level silently. |
| `lastFollowTime` / `nextFollowTime` | `NULL` | New customer has no follow-up yet. |
| `createdBy` | Login user id | Before auth exists, backend may temporarily default to a known seed user, but document this as temporary. |
| `createdTime` | `NOW()` or DB default | Keep one backend convention consistent with existing Mapper style. |

### 10.2.6 Mapper insert sketch / Mapper 写入示例

Main insert:

```sql
INSERT INTO crm_customer (
  id,
  customer_name,
  customer_short_name,
  customer_type,
  parent_customer_id,
  unified_social_credit_code,
  phone,
  wechat_info,
  industry,
  province,
  city,
  district,
  address,
  customer_level,
  customer_source,
  owner_user_id,
  status,
  is_public_visible,
  remark,
  created_by,
  created_time
) VALUES (
  #{id},
  #{customerName},
  #{customerShortName},
  #{customerType},
  #{parentCustomerId},
  #{unifiedSocialCreditCode},
  #{phone},
  CAST(#{wechatInfoJson} AS JSON),
  #{industry},
  #{province},
  #{city},
  #{district},
  #{address},
  #{customerLevel},
  #{customerSource},
  #{ownerUserId},
  #{status},
  1,
  #{remark},
  #{createdBy},
  NOW()
);
```

If the backend builds JSON in SQL instead of Java:

```sql
JSON_OBJECT(
  'companyWechat', #{companyWechat},
  'enterpriseWechat', #{enterpriseWechat},
  'customerGroupWechat', #{customerGroupWechat},
  'officialAccount', #{officialAccount}
)
```

Prefer building a clean JSON object in Java, omitting blank values, then passing `wechatInfoJson` to Mapper. This avoids storing keys with empty strings.

建议后端在 Java 里先把四个微信字段清洗成 JSON，只保留非空值，再传给 Mapper。这样不会把一堆空字符串也写进 `wechat_info`。

### 10.2.7 Response DTO suggestion / 返回 DTO 建议

Return the same shape as `GET /api/customers/{id}` after creation:

```java
class CustomerDetailDto {
    private Long id;
    private String customerName;
    private String customerShortName;
    private String customerType;
    private Long parentCustomerId;
    private String parentCustomerName;
    private String unifiedSocialCreditCode;
    private String phone;
    private String companyWechat;
    private String enterpriseWechat;
    private String customerGroupWechat;
    private String officialAccount;
    private String industry;
    private String province;
    private String city;
    private String district;
    private String address;
    private String customerLevel;
    private String customerSource;
    private Long ownerUserId;
    private String ownerName;
    private String status;
    private String createdTime;
    private String remark;
}
```

Recommendation:

- Re-query the created customer by id using the existing detail Mapper shape.
- Frontend should refresh `GET /api/customers/tree` after a successful create, because a new root or child may change the left tree.
- If the API uses `code/message/data`, place the created `CustomerDetailDto` under `data`.

### 10.2.8 QA cleanup and rollback guidance / QA 清理与回滚建议

Use a unique test name and/or the returned id for manual cleanup. Example test values:

```text
customerName: QA新增客户验收水厂-900401
parentCustomerId: 2
unifiedSocialCreditCode: 91440300MACREATE401
ownerUserId: 3
customerType: 水厂
customerSource: 销售自拓
status: 正常
```

Review query after API call:

```sql
SELECT
  id,
  customer_name,
  customer_short_name,
  customer_type,
  parent_customer_id,
  unified_social_credit_code,
  phone,
  wechat_info,
  customer_source,
  owner_user_id,
  status,
  created_by,
  created_time
FROM crm_customer
WHERE id = #{returnedId}
   OR customer_name = 'QA新增客户验收水厂-900401';
```

Cleanup template:

```sql
START TRANSACTION;

DELETE FROM crm_customer
WHERE id = #{returnedId}
  AND customer_name = 'QA新增客户验收水厂-900401';

COMMIT;
```

If the created customer is referenced later by contacts, opportunities, activities, tasks, approvals, or public-pool records, delete those child rows first or use a fresh isolated test database. The current Phase 1 create API should not create child rows.

如果后续测试又给这个客户创建了联系人、机会、活动、任务、审批或公海记录，清理时要先删子表，再删 `crm_customer`。当前一期客户新增接口不应自动创建这些子表数据。

### 10.2.9 Read-only verification samples / 只读验证样例

Verification time: `2026-06-23 09:45 CST`.

Current DB support:

| Check / 检查 | Result / 结果 |
|---|---|
| `crm_customer` columns | Supports `customer_name`, `customer_short_name`, `customer_type`, `parent_customer_id`, `unified_social_credit_code`, `phone`, `wechat_info`, `industry`, `province/city/district`, `address`, `customer_level`, `customer_source`, `owner_user_id`, `status`, `is_public_visible`, `remark`, `created_by`, `created_time`. |
| Customer id generation | `crm_customer.id` is `BIGINT PRIMARY KEY`, no `AUTO_INCREMENT`; backend must use application-side `IdGenerator`. |
| Unique constraints | `uk_crm_customer_credit_code(unified_social_credit_code)` and `uk_crm_customer_parent_name(parent_customer_id, customer_name)` exist. |
| Parent sample | Customer `2 龙城水务` exists and can be used as parent sample for a new water-plant customer. |
| Owner/creator samples | Users `1 老板`, `3 侯志刚`, `4 肖又兵`, and `5 李敏` exist with status `正常`. |
| Dictionaries | Enabled values exist for `customer_type`, `customer_source`, and `customer_status`. |
| QA test row proof | `QA新增客户验收水厂-900401` under parent `2` returns `0`; credit code `91440300MACREATE401` returns `0`. |
| Credit-code seed state | Current seed still has `0` non-null credit-code rows; this does not block create, but limits positive duplicate-check seed demos unless proposal `006` is approved. |
| PM decision / PM 决策 | Phase 1 create-customer writes only `crm_customer`; `phone` and `mobile/contactMobile` stay separate; first-contact creation is a later endpoint. |

Current conclusion:

- Existing schema supports Phase 1 create-customer without schema changes.
- Phase 1 should write only `crm_customer`.
- PM has decided the phone boundary: `phone` means customer/company phone, while `mobile/contactMobile` means contact-mobile or duplicate-check input. Do not map `mobile` into `crm_customer.phone` automatically.
- First-contact creation should be a separate API/contract, not hidden inside `POST /api/customers`.

---

## 11. Backend DTO Synchronization / 后端 DTO 同步建议

后端可以把本轮新增字段当成普通 DTO 字段处理，类似 MyBatis 查询结果里的列别名映射：

```java
class CustomerWechatInfoDto {
    private String companyWechat;
    private String enterpriseWechat;
    private String customerGroupWechat;
    private String officialAccount;
}

class ContactListItemDto {
    private String wechat;
    private String influenceLevel;
}

class OpportunityListItemDto {
    private String nextAction;
    private String latestActivityTime;
}

class TaskListItemDto {
    private String nextAction;
    private String priority; // 紧急 / 重要 / 普通
}
```

English summary for backend DTOs:

- Customer DTO should expose either `CustomerWechatInfoDto wechatInfo` or the four flat fields used by frontend `demoData.ts`.
- Contact DTO should expose `wechat` and `influenceLevel`.
- Opportunity DTO should expose `nextAction`; keep `latestActivityTime` as a derived value.
- Task DTO should expose `nextAction` and `priority`; priority values are `紧急 / 重要 / 普通`.

---

## 12. Risks / 风险与注意事项

| Risk / 风险 | Impact / 影响 | Suggestion / 建议 |
|---|---|---|
| Customer WeChat JSON parsing | Backend Mapper must parse `wechat_info` keys or return an object. | Prefer `CustomerWechatInfoDto` to keep structure clear. |
| Activity `nextAction` absent | Frontend should not expect activity-level `nextAction`. | Use activity `nextFollowTime`; use opportunity/task `nextAction` for plan text. |
| Priority dictionary | Old frontend or old docs may still mention `高 / 中 / 低`. | Frontend and backend should use `紧急 / 重要 / 普通` in Phase 1. |
| Seed-only environment | `database/init` scripts run only when the MySQL volume is first created. | Rebuild local volume when verifying schema initialization. |

---

## 13. Backend Mapper Query Support / 后端 Mapper 查询支撑

### 13.1 Scope and current backend shape / 范围与当前后端形状

本节专门服务后端从内存 `DemoCustomerRepository` 切换到 `Mapper + MySQL`。可以把它理解为给 Spring Boot 的 `Mapper.xml` 写施工图：Controller 路径不变，Service 组装逻辑尽量不变，只把 Repository 的内存列表替换成 SQL 查询。

This section supports replacing the in-memory `DemoCustomerRepository` with `Mapper + MySQL`. The Controller paths should stay the same, and the Service can keep most assembly logic. Only repository list reads move to SQL.

Current backend DTO package:

```text
com.company.crm.customer.CustomerDto
com.company.crm.customer.CustomerTreeNodeDto
com.company.crm.customer.ContactDto
com.company.crm.customer.ActivityRecordDto
com.company.crm.customer.OpportunityDto
com.company.crm.customer.TaskDto
com.company.crm.customer.ApprovalRequestDto
```

Current read APIs covered in this round:

```text
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
GET /api/customers/{id}/tasks
GET /api/customers/{id}/approvals
```

No schema, seed, or database row changes are required for this Mapper support round.

本轮 Mapper 支撑不需要修改 schema、seed 或数据库正式数据。

### 13.2 CustomerDto.wechat conversion / CustomerDto.wechat 转换规则

当前 Java `CustomerDto` 仍是单字段：

```java
String wechat
```

但数据库客户微信字段是结构化 JSON：

```sql
crm_customer.wechat_info
```

推荐当前兼容规则：Mapper 查询时把 JSON 里的多个客户微信字段折叠成一个展示字段 `wechat`。优先级如下：

```text
customerGroupWechat -> enterpriseWechat -> companyWechat -> officialAccount
```

SQL expression:

```sql
COALESCE(
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')),
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.enterpriseWechat')),
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.companyWechat')),
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.officialAccount'))
) AS wechat
```

原因：`CustomerDto.wechat` 目前更像客户资料里的一个微信展示入口；客户群和企业微信通常比公众号更适合销售跟进。后续如果前端真实接口要使用 `companyWechat / enterpriseWechat / customerGroupWechat / officialAccount` 四个字段，建议扩展 `CustomerDto` 或新增 `CustomerWechatInfoDto`，不要把四种值拼接成一个字符串。

Reason: current `CustomerDto.wechat` is a single display entry. Customer group and enterprise WeChat are usually more useful for sales follow-up than official account. If the real frontend API needs the four flat fields, extend `CustomerDto` or add `CustomerWechatInfoDto`; do not concatenate multiple values into one string.

### 13.2.1 Long-term customer WeChat contract / 客户微信长期接口契约

This contract is the recommended Phase 1 stable shape between MySQL, backend DTOs, and frontend customer detail/workbench views. In Java backend terms, treat `crm_customer.wechat_info` as the persistence field, and treat the DTO fields below as the Controller response contract.

本节是一期建议长期稳定使用的 MySQL、后端 DTO、前端客户详情/客户工作台字段契约。用 Java 后端类比：`crm_customer.wechat_info` 是 Mapper 读取的持久化字段，下面这些 DTO 字段才是 Controller 对外返回的合同。

Recommended JSON keys in `crm_customer.wechat_info`:

| JSON key | Meaning / 含义 | Example source |
|---|---|---|
| `companyWechat` | Company or general WeChat account / 公司微信或通用微信 | `center-water-office` |
| `enterpriseWechat` | Enterprise WeChat / 企业微信 | `中心城水厂企微` |
| `customerGroupWechat` | Customer group WeChat / 客户群微信 | `中心城项目群` |
| `officialAccount` | Official account / 公众号 | `中心城水厂公众号` |

Long-term backend DTO recommendation:

```java
class CustomerDto {
    private String companyWechat;
    private String enterpriseWechat;
    private String customerGroupWechat;
    private String officialAccount;

    // Compatibility/display only. Do not use as the only long-term source.
    private String wechat;

    // Optional alternative to the four flat fields.
    private CustomerWechatInfoDto wechatInfo;
}

class CustomerWechatInfoDto {
    private String companyWechat;
    private String enterpriseWechat;
    private String customerGroupWechat;
    private String officialAccount;
}
```

Recommended API contract:

| Priority / 优先级 | Response shape / 返回形态 | Recommendation / 建议 |
|---|---|---|
| 1 | Four flat fields: `companyWechat`, `enterpriseWechat`, `customerGroupWechat`, `officialAccount` | Preferred for Phase 1 customer detail and tree DTOs. Easy for frontend forms and QA assertions. |
| 2 | `wechatInfo` object with the same four fields | Acceptable when backend wants a typed nested DTO. It should be an object, not an arbitrary JSON string. |
| 3 | Generic `wechat` | Compatibility/folded display field only. It should not be the only long-term source for structured WeChat data. |

前端取值优先级建议：拆分字段 > `wechatInfo` 对象 > 通用 `wechat`。也就是说，如果后端已经返回四个拆分字段，前端不要再从通用 `wechat` 反推企业微信或客户群。

Frontend precedence should be: split fields > `wechatInfo` object > generic `wechat`. If the backend already returns the four flat fields, the frontend should not infer enterprise WeChat or customer group WeChat from generic `wechat`.

Generic `wechat` folding rule stays:

```text
customerGroupWechat -> enterpriseWechat -> companyWechat -> officialAccount
```

Seed examples for backend/QA assertions:

| customer id | customerName | companyWechat | enterpriseWechat | customerGroupWechat | officialAccount | folded `wechat` |
|---:|---|---|---|---|---|---|
| 1 | 龙岗水务集团 | `NULL` | 龙岗水务企微 | 龙岗水务客户群 | 龙岗水务公众号 | 龙岗水务客户群 |
| 2 | 龙城水务 | `NULL` | 龙城水务企微 | 龙城水务客户群 | `NULL` | 龙城水务客户群 |
| 3 | 中心城水厂 | center-water-office | 中心城水厂企微 | 中心城项目群 | 中心城水厂公众号 | 中心城项目群 |
| 7 | 武汉某水务公司 | `NULL` | 武汉水务企微 | 武汉水务关系维护群 | `NULL` | 武汉水务关系维护群 |
| 8 | 华中环保设备咨询客户 | huazhong-consult | `NULL` | 华中咨询项目群 | `NULL` | 华中咨询项目群 |

MySQL option A: extract the four fields in SQL and map aliases directly to DTO fields.

```sql
SELECT
  c.id,
  c.customer_name AS customerName,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.companyWechat')) AS companyWechat,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.enterpriseWechat')) AS enterpriseWechat,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')) AS customerGroupWechat,
  JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.officialAccount')) AS officialAccount,
  COALESCE(
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.enterpriseWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.companyWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.officialAccount'))
  ) AS wechat
FROM crm_customer c
WHERE c.id = #{id};
```

MySQL option B: select `c.wechat_info AS wechatInfoJson` and parse it in Java into `CustomerWechatInfoDto`. This is also safe, but the Controller response should still return a typed object or flat fields, not an untyped JSON string.

```java
CustomerWechatInfoDto wechatInfo = objectMapper.readValue(
    row.wechatInfoJson(),
    CustomerWechatInfoDto.class
);
```

后端当前如果暂时只返回 `CustomerDto.wechat`，可以继续使用 13.2 的折叠逻辑；但长期接 MySQL 后，建议把四个拆分字段补到 DTO 或返回 `CustomerWechatInfoDto wechatInfo`，这样前端就不需要 Adapter 长期兜底。

If the backend temporarily returns only `CustomerDto.wechat`, keep using the folding logic in 13.2. For the long-term MySQL integration, add the four flat fields or return `CustomerWechatInfoDto wechatInfo`, so the frontend adapter does not need to keep guessing forever.

### 13.3 Recommended Mapper interface / 建议 Mapper 接口

```java
@Mapper
public interface CustomerMapper {
    List<CustomerDto> findVisibleCustomersForTree();

    Optional<CustomerDto> findById(long id);

    List<ContactDto> findContactsByCustomerId(long customerId);

    List<ActivityRecordRow> findActivityRowsByCustomerId(long customerId);

    List<ActivityContactRelRow> findContactIdsByActivityIds(List<Long> activityIds);

    List<OpportunityDto> findOpportunitiesByCustomerId(long customerId);

    List<TaskDto> findTasksByCustomerId(long customerId);

    List<ApprovalRequestDto> findApprovalsByCustomerId(long customerId);
}
```

`ActivityRecordDto.contactIds` is a `List<Long>`, so use two queries for activities: one query for activity rows, one query for contact relations, then group in Service. This is clearer than `GROUP_CONCAT` and avoids string splitting.

`ActivityRecordDto.contactIds` 是 `List<Long>`，建议活动记录用两次查询：第一次查活动主表行，第二次查活动联系人关系，再由 Service 分组组装。这比 `GROUP_CONCAT` 后拆字符串更稳。

Suggested small row records:

```java
public record ActivityRecordRow(
    long id,
    long customerId,
    Long opportunityId,
    String title,
    String activityType,
    String activityPurpose,
    String activityTime,
    String content,
    String customerFeedback,
    String followResult,
    String nextFollowTime,
    String creatorName
) {}

public record ActivityContactRelRow(
    long activityId,
    long contactId
) {}
```

### 13.4 `GET /api/customers/tree`

Recommended backend flow:

```text
CustomerController.tree()
  -> CustomerService.getCustomerTree()
  -> CustomerMapper.findVisibleCustomersForTree()
  -> Service groups rows by parentCustomerId and builds CustomerTreeNodeDto
```

Query fields:

| DTO field | SQL alias | Source |
|---|---|---|
| `id` | `id` | `crm_customer.id` |
| `customerName` | `customerName` | `crm_customer.customer_name` |
| `customerShortName` | `customerShortName` | `crm_customer.customer_short_name` |
| `customerType` | `customerType` | `crm_customer.customer_type` |
| `parentCustomerId` | `parentCustomerId` | `crm_customer.parent_customer_id` |
| `customerSource` | `customerSource` | `crm_customer.customer_source` |
| `wechat` | `wechat` | Derived from `crm_customer.wechat_info` JSON |
| `ownerName` | `ownerName` | `sys_user.display_name` |
| `status` | `status` | `crm_customer.status` |
| `lastFollowTime` | `lastFollowTime` | `crm_customer.last_follow_time` |
| `nextFollowTime` | `nextFollowTime` | `crm_customer.next_follow_time` |
| `createdTime` | `createdTime` | `crm_customer.created_time` |

Recommended SQL:

```sql
SELECT
  c.id AS id,
  c.customer_name AS customerName,
  c.customer_short_name AS customerShortName,
  c.customer_type AS customerType,
  c.parent_customer_id AS parentCustomerId,
  c.unified_social_credit_code AS unifiedSocialCreditCode,
  c.phone AS phone,
  c.industry AS industry,
  c.province AS province,
  c.city AS city,
  c.district AS district,
  c.address AS address,
  c.customer_level AS customerLevel,
  c.customer_source AS customerSource,
  COALESCE(
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.enterpriseWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.companyWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.officialAccount'))
  ) AS wechat,
  owner.display_name AS ownerName,
  c.status AS status,
  DATE_FORMAT(c.last_follow_time, '%Y-%m-%d %H:%i') AS lastFollowTime,
  DATE_FORMAT(c.next_follow_time, '%Y-%m-%d %H:%i') AS nextFollowTime,
  DATE_FORMAT(c.created_time, '%Y-%m-%d %H:%i') AS createdTime,
  c.remark AS remark
FROM crm_customer c
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
WHERE c.is_public_visible = 1
  AND c.status <> '废弃'
ORDER BY
  c.parent_customer_id IS NOT NULL,
  c.parent_customer_id,
  c.customer_type,
  c.id;
```

Service note: keep the existing tree assembly logic. SQL returns a flat list; `CustomerTreeNodeDto.children` is not a DB column.

### 13.5 `GET /api/customers/{id}`

Recommended backend flow:

```text
CustomerController.detail(id)
  -> CustomerService.getCustomer(id)
  -> CustomerMapper.findById(id)
```

Recommended SQL:

```sql
SELECT
  c.id AS id,
  c.customer_name AS customerName,
  c.customer_short_name AS customerShortName,
  c.customer_type AS customerType,
  c.parent_customer_id AS parentCustomerId,
  c.unified_social_credit_code AS unifiedSocialCreditCode,
  c.phone AS phone,
  c.industry AS industry,
  c.province AS province,
  c.city AS city,
  c.district AS district,
  c.address AS address,
  c.customer_level AS customerLevel,
  c.customer_source AS customerSource,
  COALESCE(
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.customerGroupWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.enterpriseWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.companyWechat')),
    JSON_UNQUOTE(JSON_EXTRACT(c.wechat_info, '$.officialAccount'))
  ) AS wechat,
  owner.display_name AS ownerName,
  c.status AS status,
  DATE_FORMAT(c.last_follow_time, '%Y-%m-%d %H:%i') AS lastFollowTime,
  DATE_FORMAT(c.next_follow_time, '%Y-%m-%d %H:%i') AS nextFollowTime,
  DATE_FORMAT(c.created_time, '%Y-%m-%d %H:%i') AS createdTime,
  c.remark AS remark
FROM crm_customer c
LEFT JOIN sys_user owner ON owner.id = c.owner_user_id
WHERE c.id = #{id};
```

Service note: keep the current `ResourceNotFoundException` behavior when `findById(id)` returns empty.

### 13.6 `GET /api/customers/{id}/contacts`

Recommended backend flow:

```text
CustomerController.contacts(id)
  -> CustomerService.getContacts(id)
  -> CustomerService.getCustomer(id) validates customer existence
  -> CustomerMapper.findContactsByCustomerId(id)
```

Field mapping:

| DTO field | DB source |
|---|---|
| `wechat` | `crm_contact.wechat` |
| `influenceLevel` | `crm_contact.influence_level` |
| `isPrimary` | `crm_contact.is_primary` |

Recommended SQL:

```sql
SELECT
  ct.id AS id,
  ct.customer_id AS customerId,
  ct.name AS name,
  ct.mobile AS mobile,
  ct.phone AS phone,
  ct.wechat AS wechat,
  ct.department_name AS departmentName,
  ct.position AS position,
  ct.contact_role AS contactRole,
  ct.influence_level AS influenceLevel,
  ct.is_primary AS isPrimary,
  ct.status AS status
FROM crm_contact ct
WHERE ct.customer_id = #{customerId}
  AND ct.status <> '无效'
ORDER BY
  ct.is_primary DESC,
  ct.id ASC;
```

Mapper risk: if MyBatis does not map `TINYINT(1)` to Java `boolean` automatically in the current configuration, change the SQL alias to `ct.is_primary = 1 AS isPrimary` or add an explicit type handler.

### 13.7 `GET /api/customers/{id}/activities`

Recommended backend flow:

```text
CustomerController.activities(id)
  -> CustomerService.getActivityRecords(id)
  -> CustomerService.getCustomer(id) validates customer existence
  -> CustomerMapper.findActivityRowsByCustomerId(id)
  -> CustomerMapper.findContactIdsByActivityIds(activityIds)
  -> Service groups contact ids and creates ActivityRecordDto
```

Activity field mapping:

| DTO field | DB source |
|---|---|
| `nextFollowTime` | `crm_activity_record.next_follow_time` |
| `contactIds` | `crm_activity_contact_rel.contact_id` grouped by activity |
| `creatorName` | `sys_user.display_name` |
| `nextAction` | Not mapped; activity records do not have `next_action`. |

Activity row SQL:

```sql
SELECT
  a.id AS id,
  a.customer_id AS customerId,
  a.opportunity_id AS opportunityId,
  a.title AS title,
  a.activity_type AS activityType,
  a.activity_purpose AS activityPurpose,
  DATE_FORMAT(a.activity_time, '%Y-%m-%d %H:%i') AS activityTime,
  a.content AS content,
  a.customer_feedback AS customerFeedback,
  a.follow_result AS followResult,
  DATE_FORMAT(a.next_follow_time, '%Y-%m-%d %H:%i') AS nextFollowTime,
  creator.display_name AS creatorName
FROM crm_activity_record a
LEFT JOIN sys_user creator ON creator.id = a.created_by
WHERE a.customer_id = #{customerId}
  AND a.is_deleted = 0
ORDER BY
  a.activity_time DESC,
  a.id DESC;
```

Activity-contact relation SQL:

```sql
SELECT
  rel.activity_id AS activityId,
  rel.contact_id AS contactId
FROM crm_activity_contact_rel rel
WHERE rel.activity_id IN
  /* MyBatis foreach activityIds */
  <foreach collection="activityIds" item="activityId" open="(" separator="," close=")">
    #{activityId}
  </foreach>
ORDER BY
  rel.activity_id,
  rel.contact_id;
```

Service note: if `activityIds` is empty, skip the relation query and return an empty activity list. Activity `305` intentionally has no contact relation row, so its `contactIds` should be `List.of()`, not `null`.

### 13.8 `GET /api/customers/{id}/opportunities`

Recommended backend flow:

```text
CustomerController.opportunities(id)
  -> CustomerService.getOpportunities(id)
  -> CustomerService.getCustomer(id) validates customer existence
  -> CustomerMapper.findOpportunitiesByCustomerId(id)
```

Field mapping:

| DTO field | DB source |
|---|---|
| `nextAction` | `crm_opportunity.next_action` |
| `latestActivityTime` | `MAX(crm_activity_record.activity_time)` by `opportunity_id` |
| `winRate` | `crm_opportunity.win_rate`, cast to integer for current Java DTO |

Recommended SQL:

```sql
SELECT
  o.id AS id,
  o.customer_id AS customerId,
  o.opportunity_name AS opportunityName,
  owner.display_name AS ownerName,
  o.amount AS amount,
  DATE_FORMAT(o.expected_close_date, '%Y-%m-%d') AS expectedCloseDate,
  o.stage AS stage,
  CAST(o.win_rate AS UNSIGNED) AS winRate,
  o.status AS status,
  o.opportunity_source AS opportunitySource,
  o.next_action AS nextAction,
  DATE_FORMAT(latest.latest_activity_time, '%Y-%m-%d %H:%i') AS latestActivityTime
FROM crm_opportunity o
LEFT JOIN sys_user owner ON owner.id = o.owner_user_id
LEFT JOIN (
  SELECT
    opportunity_id,
    MAX(activity_time) AS latest_activity_time
  FROM crm_activity_record
  WHERE is_deleted = 0
    AND opportunity_id IS NOT NULL
  GROUP BY opportunity_id
) latest ON latest.opportunity_id = o.id
WHERE o.customer_id = #{customerId}
ORDER BY
  CASE o.status
    WHEN '进行中' THEN 0
    WHEN '暂停' THEN 1
    WHEN '赢单' THEN 2
    ELSE 3
  END,
  o.expected_close_date ASC,
  o.id DESC;
```

Mapper risk: `crm_opportunity.win_rate` is `DECIMAL(5,2)` while current Java `OpportunityDto.winRate` is `int`. The SQL above casts it for the current DTO. If later the business wants decimal win rates, change Java DTO to `BigDecimal winRate` and remove the cast.

### 13.9 `GET /api/customers/{id}/tasks`

Recommended backend flow:

```text
CustomerController.tasks(id)
  -> CustomerService.getTasks(id)
  -> CustomerService.getCustomer(id) validates customer existence
  -> CustomerMapper.findTasksByCustomerId(id)
```

Field mapping:

| DTO field | DB source |
|---|---|
| `id` | `crm_task.id` |
| `customerId` | `crm_task.customer_id` |
| `opportunityId` | `crm_task.opportunity_id` |
| `taskTitle` | `crm_task.task_title` |
| `taskType` | `crm_task.task_type` |
| `assignerName` | `assigner.display_name` from `sys_user` |
| `executorName` | `executor.display_name` from `sys_user` |
| `dueTime` | `crm_task.due_time` |
| `status` | `crm_task.status` |
| `priority` | `crm_task.priority`; values are `紧急 / 重要 / 普通` |
| `taskContent` | `crm_task.task_content` |
| `nextAction` | `crm_task.next_action` |

Recommended SQL:

```sql
SELECT
  t.id AS id,
  t.customer_id AS customerId,
  t.opportunity_id AS opportunityId,
  t.task_title AS taskTitle,
  t.task_type AS taskType,
  assigner.display_name AS assignerName,
  executor.display_name AS executorName,
  DATE_FORMAT(t.due_time, '%Y-%m-%d %H:%i') AS dueTime,
  t.status AS status,
  t.priority AS priority,
  t.task_content AS taskContent,
  t.next_action AS nextAction
FROM crm_task t
LEFT JOIN sys_user assigner ON assigner.id = t.assigner_user_id
LEFT JOIN sys_user executor ON executor.id = t.executor_user_id
WHERE t.customer_id = #{customerId}
ORDER BY
  CASE t.status
    WHEN '逾期' THEN 0
    WHEN '待处理' THEN 1
    WHEN '进行中' THEN 2
    WHEN '已完成' THEN 3
    ELSE 4
  END,
  CASE t.priority
    WHEN '紧急' THEN 0
    WHEN '重要' THEN 1
    WHEN '普通' THEN 2
    ELSE 3
  END,
  t.due_time IS NULL,
  t.due_time ASC,
  t.id DESC;
```

Mapper notes:

- `TaskDto.priority` should return the DB value directly. Do not remap back to old frontend values `高 / 中 / 低`.
- `TaskDto.nextAction` maps directly from `crm_task.next_action`.
- `TaskDto.opportunityId` is nullable because some tasks are customer-level follow-ups without a sales opportunity.
- Current seed has tasks under customers `3`, `7`, and `8`. A customer without tasks should return an empty list after Service customer-existence validation.

### 13.10 `GET /api/customers/{id}/approvals`

Recommended backend flow:

```text
CustomerController.approvals(id)
  -> CustomerService.getApprovals(id)
  -> CustomerService.getCustomer(id) validates customer existence
  -> CustomerMapper.findApprovalsByCustomerId(id)
```

Field mapping:

| DTO field | DB source |
|---|---|
| `id` | `crm_approval_request.id` |
| `approvalType` | `crm_approval_request.approval_type` |
| `targetType` | `crm_approval_request.target_type`; must be `客户` for this endpoint |
| `targetId` | `crm_approval_request.target_id`; equals path `customerId` for this endpoint |
| `reason` | `crm_approval_request.apply_reason` |
| `status` | `crm_approval_request.status` |
| `applyTime` | `crm_approval_request.created_time` |
| `applicantName` | `applicant.display_name` from `sys_user` |
| `approverName` | `approver.display_name` from `sys_user` |
| `remark` | `crm_approval_request.approve_comment` |

Recommended SQL:

```sql
SELECT
  ar.id AS id,
  ar.approval_type AS approvalType,
  ar.target_type AS targetType,
  ar.target_id AS targetId,
  ar.apply_reason AS reason,
  ar.status AS status,
  DATE_FORMAT(ar.created_time, '%Y-%m-%d %H:%i') AS applyTime,
  applicant.display_name AS applicantName,
  approver.display_name AS approverName,
  ar.approve_comment AS remark
FROM crm_approval_request ar
LEFT JOIN sys_user applicant ON applicant.id = ar.applicant_user_id
LEFT JOIN sys_user approver ON approver.id = ar.approver_user_id
WHERE ar.target_type = '客户'
  AND ar.target_id = #{customerId}
ORDER BY
  ar.created_time DESC,
  ar.id DESC;
```

Mapper notes:

- SQL condition should stay `ar.target_type = '客户' AND ar.target_id = #{customerId}`. This is the approval equivalent of a MyBatis `WHERE customer_id = ?`, except the customer id is stored in a generic target table pattern.
- Applicant and approver display names must be joined from `sys_user`; do not return raw user ids to the current DTO.
- `approverName` can be `null` if an approval has no assigned approver yet.
- `ApprovalRequestDto.applyTime` is an API/DTO field name. The database column is `created_time`; do not query a non-existent `apply_time` column.
- Customer-existence handling stays in Service: if the customer id does not exist, return the existing unified `404`; if the customer exists but has no approval rows, return an empty array `[]`.
- Current MySQL seed approvals are under customers `5`, `6`, and `8`. Customer `3` currently has no MySQL approval row. The in-memory demo previously used customer `3` for API demonstration, so backend/QA tests should switch to seeded approval customers `5 / 6 / 8`, or a later approved seed proposal can add one customer `3` approval row.
- `ApprovalRequestDto.remark` currently maps best to `approve_comment`. If product later wants both applicant reason and approval comment in the frontend, split the DTO into `reason` and `approveComment`.

Current seed assertion samples:

| customerId | approval id | approvalType | status | applyTime | applicantName | approverName |
|---:|---:|---|---|---|---|---|
| 5 | 501 | 领取公海客户 | 待审批 | 2026-06-21 09:12 | 肖又兵 | 销售主管 |
| 6 | 502 | 离职客户分配 | 待审批 | 2026-06-21 11:40 | 销售主管 | 老板 |
| 8 | 503 | 接收咨询客户 | 已通过 | 2026-06-20 13:00 | 李敏 | 销售主管 |

Seed distribution note:

```text
customer 3   -> 0 approval rows
customer 5   -> 1 approval row
customer 6   -> 1 approval row
customer 8   -> 1 approval row
customer 999 -> customer does not exist; Service should return 404 before child-resource mapping
```

### 13.11 MyBatis XML notes / MyBatis XML 注意点

- Use explicit camelCase SQL aliases (`customerName`, `parentCustomerId`, `nextAction`) to reduce reliance on global `mapUnderscoreToCamelCase`.
- For Java records, confirm the MyBatis version supports constructor mapping, or define `resultMap` with constructor args.
- Keep customer existence validation in Service, as it is now. The child-resource Mapper methods can simply return empty lists if the customer has no children.
- Keep activity `nextAction` out of `ActivityRecordDto`; use `nextFollowTime`.
- Keep task priority values as `紧急 / 重要 / 普通`; old `高 / 中 / 低` handling belongs only in temporary frontend compatibility code.
- For approvals, always constrain `target_type = '客户'` before mapping `target_id` to `customerId`.
- Do not execute `database/proposals/003_seed_expand_proposal.sql`; current formal seed is already in `database/init/002_seed.sql`.

### 13.12 SQL verification samples / SQL 样例验证

Verification time: `2026-06-22 17:44 CST`.

验证方式：使用运行中的 `crm-mysql` 容器执行只读 SQL，不修改 `database/init/001_schema.sql`、`database/init/002_seed.sql`，不写入正式数据。

Command shape:

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 --table
```

Verified Mapper samples:

| API / Mapper sample | Result / 结果 | Backend note / 后端注意点 |
|---|---|---|
| `GET /api/customers/tree` / `findVisibleCustomersForTree()` | Query executed and returned `8` visible customers. Returned hierarchy columns include `id`, `parentCustomerId`, `parentCustomerName`, `customerType`, `ownerName`, folded `wechat`, and follow-time fields. | Service can keep current tree assembly logic: Mapper returns a flat list, Service groups by `parentCustomerId`. |
| `GET /api/customers/{id}` with `id = 3` / `findById(3)` | Query executed and returned customer `3`. `wechat_info` JSON can be folded into single alias `wechat`; intended seed value is `中心城项目群`. | `CustomerDto.wechat` can be populated from the `COALESCE(JSON_EXTRACT(...)) AS wechat` expression. |
| `GET /api/customers/{id}` with `id = 7` / `findById(7)` | Query executed and returned customer `7`, the MySQL seed-only customer. Intended seed values: `武汉某水务公司`, short name `武汉水务`, owner `肖又兵`, folded `wechat = 武汉水务关系维护群`. | Backend tests should include `id = 7` when verifying MySQL seed data beyond the original in-memory demo. |
| `GET /api/customers/{id}/tasks` with `customer_id = 3` / `findTasksByCustomerId(3)` | Query executed and returned task `401`, with `customerId = 3`, `opportunityId = 201`, `priority` intended as `紧急`, and `nextAction` intended as `补充预算范围和现场设备参数`. | `TaskDto.priority`, `TaskDto.nextAction`, and nullable `TaskDto.opportunityId` are covered by current DB columns. |
| `GET /api/customers/{id}/approvals` for seeded customers `5 / 6 / 8` / `findApprovalsByCustomerId(...)` | The approval rows exist by `target_id`: `501 -> 5`, `502 -> 6`, `503 -> 8`. However, the exact recommended condition `target_type = '客户'` returned `0` rows in the current running volume because Chinese seed values are stored as mojibake. | Mapper SQL shape is still correct, but the current local DB volume should be rebuilt or repaired with correct UTF-8 initialization before backend approval tests rely on Chinese equality conditions. |

Important verification finding:

- Current `crm_customer` and `crm_approval_request` Chinese text in the running MySQL volume is mojibake, although the source files are UTF-8 and MySQL variables report `utf8mb4`. Example: `crm_customer.id = 3` displays as mojibake for `中心城水厂`, and `HEX(customer_name)` begins with double-encoded bytes such as `C3A4C2B8...` instead of normal UTF-8 bytes `E4B8AD...`.
- Because of this, equality filters that compare Chinese literals are unsafe in the current local volume. The most visible example is approval SQL: `WHERE ar.target_type = '客户'` currently returns no rows even though the approval rows are present.
- For customer tree and customer detail, the SQL is executable and returns the needed DTO columns, but returned Chinese strings will display incorrectly until the local DB data is reinitialized or repaired with the correct encoding path.

Approval seed mismatch risk:

- MySQL seed approvals are currently attached to customers `5`, `6`, and `8`.
- The in-memory demo approval used for API demonstration includes customer `3`.
- When the backend switches approval APIs from memory to MySQL, tests should use seeded approval customers `5 / 6 / 8`, or a later approved seed change should add a customer `3` approval row.

Java backend analogy:

```text
Mapper XML select can compile and return the DTO-shaped columns.
But the current local seed data is like bad test data in an integration-test database:
the SQL path is usable, while Chinese equality assertions need the DB data fixed first.
```

Recheck result / 复核结果:

Recheck time: `2026-06-22 18:02 CST`.

本轮只做只读复核，未修改 schema、seed 或数据库数据。复核命令仍使用当前运行中的 `crm-mysql` 容器：

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 --table
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/verify/smoke.sql
```

Current evidence from this workspace:

| Check / 检查项 | Current result / 当前结果 | Meaning / 含义 |
|---|---|---|
| Connection and database charset | `character_set_client = utf8mb4`, `character_set_connection = utf8mb4`, `character_set_results = utf8mb4`, `character_set_database = utf8mb4`, `character_set_server = utf8mb4` | MySQL connection and database charset variables look correct. |
| Source SQL files | `database/init/001_schema.sql`, `database/init/002_seed.sql`, `database/verify/smoke.sql` are UTF-8 files. | Source files are not the visible cause of the current mojibake. |
| Customer text check | Customers `1 / 2 / 3 / 7` still display as mojibake in this running volume; for example customer `3` displays as `ä¸­å¿ƒåŸŽæ°´åŽ‚`. | Current running volume still contains corrupted Chinese values. |
| Stored-byte check | `HEX('客户') = E5AEA2E688B7`, but stored `HEX(target_type) = C3A5C2AEC2A2C3A6CB86C2B7`. | This is not only a terminal display issue; stored bytes differ from normal UTF-8 bytes for `客户`. |
| Approval condition | `SELECT COUNT(*) FROM crm_approval_request WHERE target_type = '客户'` returns `0` in this workspace. | The approval Mapper condition is still unsafe on this current volume. |
| Approval rows by id | Approval rows `501 / 502 / 503` still exist under target customers `5 / 6 / 8`. | Row count is intact; the issue is Chinese text value encoding. |
| Smoke script | Smoke count remains `8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals`, but Chinese text in smoke output is still mojibake. | Table counts are stable, while text data quality remains risky. |

Current conclusion:

- In this workspace's current `crm-mysql` container, the previous encoding risk is **not cleared**.
- The project manager's separate observation that smoke output is normal and `target_type = '客户'` returns `3` does not match this workspace's current evidence. The most likely explanation is that the two checks are hitting different MySQL volumes, different container lifecycles, or different client encoding paths.
- Backend Mapper SQL should keep the documented condition `target_type = '客户'`. Do not change Mapper logic to match the corrupted mojibake value.
- Before backend/QA relies on approval MySQL tests, align the environment and rerun the recheck commands above. A healthy recheck should show `HEX(target_type) = E5AEA2E688B7` and `COUNT(*) WHERE target_type = '客户' = 3`.

If the local development database is rebuilt later, recheck with:

```sql
SHOW VARIABLES WHERE Variable_name IN (
  'character_set_client',
  'character_set_connection',
  'character_set_results',
  'character_set_database',
  'character_set_server',
  'collation_connection',
  'collation_database',
  'collation_server'
);

SELECT id, customer_name, customer_short_name, customer_type, wechat_info
FROM crm_customer
WHERE id IN (1, 2, 3, 7)
ORDER BY id;

SELECT
  HEX('客户') AS literal_customer_hex,
  HEX(target_type) AS stored_target_type_hex,
  COUNT(*) AS rows_count
FROM crm_approval_request
GROUP BY target_type, HEX(target_type);

SELECT COUNT(*) AS approval_target_type_customer_count
FROM crm_approval_request
WHERE target_type = '客户';
```

Root-cause update / 根因更新:

Recheck time: `2026-06-22 18:31 CST`.

本轮新增了隔离临时 MySQL 验证，结果如下：

- `database/init/001_schema.sql` and `database/init/002_seed.sql` are UTF-8 source files.
- The current running `crm-mysql` volume stores double-encoded Chinese values, for example `HEX(target_type) = C3A5C2AEC2A2C3A6CB86C2B7`.
- A fresh isolated MySQL 8.4 container using the same `/docker-entrypoint-initdb.d` auto-init path reproduced the same double-encoded result.
- A fresh isolated MySQL 8.4 container imported manually with `mysql --default-character-set=utf8mb4 < database/init/*.sql` stored normal Chinese bytes, for example `HEX(target_type) = E5AEA2E688B7`, and `target_type = '客户'` returned `3`.
- Prefixing the import stream with `SET NAMES utf8mb4;` was also verified to store normal Chinese.

Current root-cause judgment:

- The problem is not the Mapper SQL and not the table charset.
- The source SQL file bytes are normal UTF-8.
- The likely root cause is the MySQL Docker entrypoint auto-init client session not interpreting SQL files as UTF-8 in this environment.
- Recommended repair is backup + rebuild local test volume + reimport seed with explicit `utf8mb4` client charset, then run `database/verify/encoding_check.sql` and smoke verification.

Detailed remediation plan:

- See [crm-database-encoding-remediation.md](</Users/lijiahao/Desktop/Customer Management/docs/crm-database-encoding-remediation.md>) for bilingual backup, rebuild, verification, and backend temporary decoder removal steps.

Approval MySQL contract recheck / 审批 MySQL 契约复核:

Recheck time: `2026-06-22 19:20 CST`.

本轮只做审批读取链路的只读复核，未修改 schema、seed 或当前数据库数据。当前 `crm-mysql` 已完成中文编码修复和自动初始化防回退后，审批中文条件可以正常使用。

This recheck is read-only and focuses on approval query support. No schema, seed, or current database rows were changed. After the database encoding repair and auto-init regression guard, the Chinese approval condition now works normally.

Current approval seed distribution:

| Check / 检查项 | Result / 结果 | Note / 说明 |
|---|---|---|
| `target_type = '客户'` count | `3` | `HEX(target_type) = E5AEA2E688B7`, no mojibake in the current volume. |
| Customer `3` approval count | `0` | Existing customer with no approval rows; API should return `[]` after Service customer validation. |
| Customer `5` approval count | `1` | Seed approval `501`. |
| Customer `6` approval count | `1` | Seed approval `502`. |
| Customer `8` approval count | `1` | Seed approval `503`. |
| Customer `999` existence | `0` | Service should return unified `404` before calling or returning child-resource rows. |

Verified approval DTO samples:

| id | approvalType | targetType | targetId | status | applyTime | applicantName | approverName | reason |
|---:|---|---|---:|---|---|---|---|---|
| 502 | 离职客户分配 | 客户 | 6 | 待审批 | 2026-06-21 11:40 | 销售主管 | 老板 | 原销售离职，申请将荷坳水厂分配给侯志刚继续维护。 |
| 501 | 领取公海客户 | 客户 | 5 | 待审批 | 2026-06-21 09:12 | 肖又兵 | 销售主管 | 近期与横岗水司有联系，申请领取继续跟进。 |
| 503 | 接收咨询客户 | 客户 | 8 | 已通过 | 2026-06-20 13:00 | 李敏 | 销售主管 | 客户主动咨询设备方案，已确认联系人和需求。 |

Product/QA risk:

- If the frontend default selected customer remains customer `3`, the MySQL-backed approval tab will be empty because customer `3` has no approval seed row.
- This is not a Mapper defect. It is a seed/demo alignment decision.
- Proposal direction: if PM/product wants customer `3` to keep showing an approval demo after MySQL migration, prepare a separate reviewed seed proposal to add one customer `3` approval row. Do not add it silently in Mapper work.

Optional proposal prepared:

- Proposal file: [004_customer3_approval_seed_proposal.sql](</Users/lijiahao/Desktop/Customer Management/database/proposals/004_customer3_approval_seed_proposal.sql>)
- Status: review draft only; not executed; not placed under `database/init`.
- Proposed sample: approval `504`, `target_type = '客户'`, `target_id = 3`, applicant `侯志刚(id=3)`, approver `销售主管(id=2)`, status `待审批`.
- Formal seed remains unchanged until PM/user approval. Current running database should still report customer `3` approval count as `0`.

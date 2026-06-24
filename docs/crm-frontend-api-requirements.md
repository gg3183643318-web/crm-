# CRM Frontend API Requirements / CRM 前端接口需求

Last updated / 更新时间: 2026-06-23 09:45:04 CST

Scope / 范围:

- 中文：本文档只整理当前 CRM 前端原型需要后端提供的 Controller API 契约，暂不切换真实接口。
- English: This document only defines the Controller API contract required by the current CRM frontend prototype. The frontend will not switch to real APIs yet.

Backend analogy / 后端类比:

```text
Vue 页面需要的数据
  ↓
Controller JSON 响应契约
  ↓
Service 组装业务数据
  ↓
Mapper 查询 MySQL
```

---

## 中文版

### 1. 联调原则

当前前端仍然使用 `crm-web/src/domain/demoData.ts` 中的 mock 数据。后端完成健康检查和第一批基础接口后，再逐步把 mock 数据替换为 HTTP 请求。

第一批必须接口只覆盖客户工作台最核心链路：

```text
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
```

建议统一响应格式：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

列表接口建议统一分页格式。客户详情页的子列表第一版数据量不大，可以先不分页；全局列表建议分页。

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "records": [],
    "total": 0,
    "pageNo": 1,
    "pageSize": 20
  }
}
```

### 2. 字段命名约定

前端当前使用 camelCase 字段，例如 `customerName`、`customerType`、`parentCustomerId`。

后端可以在数据库中继续使用 snake_case，例如 `customer_name`，但 Controller 返回 JSON 时建议转换为 camelCase，避免前端再做一层字段翻译。

### 2.1 一期字段决策

以下字段已确认进入一期范围：

| 对象 | 字段 | 说明 |
|---|---|---|
| 客户 | `companyWechat` | 公司微信。 |
| 客户 | `enterpriseWechat` | 企业微信。 |
| 客户 | `customerGroupWechat` | 客户群。 |
| 客户 | `officialAccount` | 公众号。 |
| 联系人 | `wechat` | 联系人个人微信号。 |
| 联系人 | `influenceLevel` | 联系人影响力。 |
| 销售机会 | `nextAction` | 下一步动作。 |
| 任务 | `nextAction` | 下一步动作。 |
| 任务 | `priority` | 统一字典：`紧急`、`重要`、`普通`。前端不再以 `高 / 中 / 低` 作为长期值。 |

### 3. P0 第一批必须接口

#### 3.1 客户树

| 项目 | 内容 |
|---|---|
| 优先级 | P0 |
| 请求方法 | GET |
| 路径 | `/api/customers/tree` |
| 用途 | 获取客户层级树，展示集团 / 水司 / 水厂 / 公司层级。 |
| 页面使用位置 | `CustomerWorkspace.vue` 左侧“客户层级”。 |
| 当前 mock 来源 | `customers` + `buildCustomerTree(customers)` |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| keyword | string | 否 | 按客户名称、简称、电话搜索。 |
| status | string | 否 | 客户状态，例如 `正常`、`公海`、`待分配`。 |
| customerType | string | 否 | 客户类型，例如 `集团`、`水司`、`水厂`、`公司`。 |

响应字段：

```ts
interface CustomerTreeNode {
  id: number;
  customerName: string;
  customerShortName?: string;
  customerType: '集团' | '水司' | '水厂' | '公司' | '政府单位' | '其他';
  parentCustomerId?: number;
  customerSource: string;
  companyWechat?: string;
  enterpriseWechat?: string;
  customerGroupWechat?: string;
  officialAccount?: string;
  ownerName?: string;
  status: string;
  lastFollowTime?: string;
  nextFollowTime?: string;
  children: CustomerTreeNode[];
}
```

示例响应：

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "id": 1,
      "customerName": "龙岗水务集团",
      "customerShortName": "龙岗水务",
      "customerType": "集团",
      "customerSource": "Excel导入",
      "ownerName": "侯志刚",
      "status": "正常",
      "lastFollowTime": "2026-06-07 21:49",
      "children": [
        {
          "id": 2,
          "customerName": "龙城水务",
          "customerType": "水司",
          "parentCustomerId": 1,
          "customerSource": "Excel导入",
          "ownerName": "侯志刚",
          "status": "正常",
          "children": []
        }
      ]
    }
  ]
}
```

#### 3.2 客户详情

| 项目 | 内容 |
|---|---|
| 优先级 | P0 |
| 请求方法 | GET |
| 路径 | `/api/customers/{id}` |
| 用途 | 获取单个客户基础资料。 |
| 页面使用位置 | `CustomerWorkspace.vue` 右侧“资料”页签和客户标题区。 |
| 当前 mock 来源 | `customers.find((customer) => customer.id === selectedCustomerId)` |

路径参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| id | number | 是 | 客户 ID。 |

响应字段：

```ts
interface Customer {
  id: number;
  customerName: string;
  customerShortName?: string;
  customerType: string;
  parentCustomerId?: number;
  unifiedSocialCreditCode?: string;
  phone?: string;
  companyWechat?: string;
  enterpriseWechat?: string;
  customerGroupWechat?: string;
  officialAccount?: string;
  industry?: string;
  province?: string;
  city?: string;
  district?: string;
  address?: string;
  customerLevel?: string;
  customerSource: string;
  ownerName?: string;
  status: string;
  lastFollowTime?: string;
  nextFollowTime?: string;
  createdTime?: string;
  remark?: string;
}
```

#### 3.3 客户联系人

| 项目 | 内容 |
|---|---|
| 优先级 | P0 |
| 请求方法 | GET |
| 路径 | `/api/customers/{id}/contacts` |
| 用途 | 获取客户下的联系人列表。 |
| 页面使用位置 | `CustomerWorkspace.vue` “联系人”页签。 |
| 当前 mock 来源 | `contacts.filter((contact) => contact.customerId === selectedCustomer.id)` |

路径参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| id | number | 是 | 客户 ID。 |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| status | string | 否 | 联系人状态，例如 `正常`、`离职`、`无效`。 |

响应字段：

```ts
interface Contact {
  id: number;
  customerId: number;
  name: string;
  mobile?: string;
  phone?: string;
  wechat?: string;
  departmentName?: string;
  position?: string;
  contactRole?: string;
  influenceLevel?: '关键决策人' | '影响人' | '使用人' | '信息提供人' | '未知';
  isPrimary: boolean;
  status: '正常' | '离职' | '无效';
}
```

#### 3.4 客户活动记录

| 项目 | 内容 |
|---|---|
| 优先级 | P0 |
| 请求方法 | GET |
| 路径 | `/api/customers/{id}/activities` |
| 用途 | 获取某客户的跟进记录时间线。 |
| 页面使用位置 | `CustomerWorkspace.vue` “活动记录”页签。 |
| 当前 mock 来源 | `activityRecords.filter((record) => record.customerId === selectedCustomer.id)` |

路径参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| id | number | 是 | 客户 ID。 |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| activityType | string | 否 | 活动类型：拜访、电话、微信、会议、来电、其他。 |
| startTime | string | 否 | 开始时间，格式建议 `YYYY-MM-DD HH:mm:ss`。 |
| endTime | string | 否 | 结束时间。 |

响应字段：

```ts
interface ActivityRecord {
  id: number;
  customerId: number;
  opportunityId?: number;
  contactIds: number[];
  contactNames?: string[];
  title: string;
  activityType: '拜访' | '电话' | '微信' | '会议' | '来电' | '其他';
  activityPurpose?: string;
  activityTime: string;
  content: string;
  customerFeedback?: string;
  followResult?: string;
  nextFollowTime?: string;
  creatorName: string;
}
```

说明：`contactIds` 是当前前端已有字段；为了减少前端二次匹配，后端可以额外返回 `contactNames`。

#### 3.4.1 客户活动记录新增

| 项目 | 内容 |
|---|---|
| 优先级 | P0.5 |
| 请求方法 | POST |
| 路径 | `/api/customers/{customerId}/activities` |
| 用途 | 活动记录中心“快速记录”表单提交新增跟进记录。 |
| 页面使用位置 | `ActivityCenter.vue` “新增活动记录”表单；默认 mock 模式只生成本地预览，显式真实接口模式才调用该接口。 |
| 当前 mock 来源 | 表单本地状态 + `customers` / `contacts` / `opportunities` 显示名称。 |

路径参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| customerId | number | 是 | 客户 ID，后端以路径值为准。 |

请求字段：

```ts
interface CustomerActivityCreateRequest {
  contactIds?: number[];
  activityType: '拜访' | '电话' | '微信' | '会议' | '来电' | '其他';
  activityTime: string;
  title?: string;
  content: string;
  nextFollowTime?: string;
  opportunityId?: number;
  creatorId?: number;
}
```

本轮前端只发送 `contactIds`、`activityType`、`activityTime`、`title`、`content`、`nextFollowTime`、`opportunityId`。`creatorId` 暂不传，依赖后端临时默认 seed 用户 `1`；后续接入登录后应改为后端从认证用户获取。

响应字段：

```ts
type CustomerActivityCreateResponse = ActivityRecord;
```

前端展示规则：

```text
默认 mock 模式 -> 只显示“本地待保存预览”，不请求后端
显式 api 模式成功 -> 显示“活动记录创建成功”和后端返回的活动 ID / 标题 / 创建人 / 摘要
显式 api 模式失败 -> 显示可读错误，保留表单输入方便修改
附件/图片本轮只保留占位文案，不上传真实文件
不写 demoData.ts，不联动机会阶段、任务完成或客户资料更新
```

#### 3.5 客户销售机会

| 项目 | 内容 |
|---|---|
| 优先级 | P0 |
| 请求方法 | GET |
| 路径 | `/api/customers/{id}/opportunities` |
| 用途 | 获取某客户下的销售机会列表。 |
| 页面使用位置 | `CustomerWorkspace.vue` “销售机会”页签。 |
| 当前 mock 来源 | `opportunities.filter((opportunity) => opportunity.customerId === selectedCustomer.id)` |

路径参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| id | number | 是 | 客户 ID。 |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| stage | string | 否 | 销售阶段。 |
| status | string | 否 | 机会状态：进行中、赢单、输单、暂停。 |

响应字段：

```ts
interface Opportunity {
  id: number;
  customerId: number;
  opportunityName: string;
  ownerName: string;
  amount?: number;
  expectedCloseDate?: string;
  stage: '初步接洽 10%' | '需求确定' | '方案/报价' | '谈判审核' | '赢单';
  winRate: number;
  status: '进行中' | '赢单' | '输单' | '暂停';
  opportunitySource?: string;
  nextAction?: string;
  latestActivityTime?: string;
}
```

### 3.6 客户查重只读接口

| 项目 | 内容 |
|---|---|
| 优先级 | P0.5 |
| 请求方法 | POST |
| 路径 | `/api/customers/duplicate-check` |
| 用途 | 新建客户表单提交前检查疑似重复客户，只读校验，不创建、不更新、不导入客户。 |
| 页面使用位置 | `CrmDashboard.vue` 顶部“新建客户”表单的“查重”按钮；默认 mock 模式仍走本地查重，显式真实接口模式才调用该接口。 |
| 当前 mock 来源 | `customers` + `contacts` 本地查重函数。 |

请求字段：

```ts
interface CustomerDuplicateCheckRequest {
  customerId?: number;
  customerName?: string;
  parentCustomerId?: number;
  parentCustomerName?: string;
  contactMobile?: string;
  mobile?: string;
  unifiedSocialCreditCode?: string;
  customerShortName?: string;
}
```

响应字段：

```ts
interface CustomerDuplicateCheckResponse {
  hasStrongDuplicate: boolean;
  hasWeakDuplicate: boolean;
  matches: Array<{
    customerId: number;
    customerName: string;
    parentCustomerId?: number;
    parentCustomerName?: string;
    customerShortName?: string;
    ownerName?: string;
    status?: string;
    contactId?: number;
    contactName?: string;
    matchType?: string;
    matchedField?: string;
    matchedValue?: string;
    duplicateLevel?: 'STRONG' | 'WEAK' | 'ERROR' | string;
    matchReasons?: string[];
    recommendedAction?: 'BLOCK_OR_MANAGER_OVERRIDE' | 'WARN_ONLY' | 'COMPLETE_REQUIRED_FIELDS' | 'CHECK_CUSTOMER_ID' | string;
    confidence?: number;
    message?: string;
  }>;
}
```

前端展示规则：

```text
duplicateLevel=STRONG -> 强重复，建议更新已有客户或走管理审批
duplicateLevel=WEAK -> 弱匹配，允许人工确认后继续创建
duplicateLevel=ERROR -> 缺字段或编辑排除 ID 错误，展示后端可读提示
matches=[] 且 hasStrongDuplicate/hasWeakDuplicate 均为 false -> 未发现重复
请求失败 -> 展示“真实查重接口请求失败”，不白屏，不影响继续编辑表单
```

### 4. P1 全局列表和管理接口

#### 4.1 销售机会全局列表

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/opportunities` |
| 用途 | 获取销售机会看板列表，并按阶段筛选。 |
| 页面使用位置 | `OpportunityBoard.vue`。 |
| 当前 mock 来源 | `opportunities` + `customers` + `getOpportunityStageSummary(opportunities)` |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| stage | string | 否 | `全部` 或固定五阶段之一。 |
| status | string | 否 | 进行中、赢单、输单、暂停。 |
| ownerName | string | 否 | 负责人。 |
| pageNo | number | 否 | 页码。 |
| pageSize | number | 否 | 每页数量。 |

响应字段建议：

```ts
interface OpportunityListItem extends Opportunity {
  customerName: string;
}
```

#### 4.2 销售机会阶段汇总

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/opportunities/stage-summary` |
| 用途 | 获取固定五阶段的机会数量和金额汇总。 |
| 页面使用位置 | `OpportunityBoard.vue` 顶部阶段卡片。 |
| 当前 mock 来源 | `getOpportunityStageSummary(opportunities)` |

响应字段：

```ts
interface OpportunityStageSummary {
  stage: string;
  count: number;
  amount: number;
}
```

#### 4.3 活动记录全局列表

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/activities` |
| 用途 | 获取活动记录中心的全局时间线。 |
| 页面使用位置 | `ActivityCenter.vue`。 |
| 当前 mock 来源 | `activityRecords` + `customers` + `contacts` + `opportunities` |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| activityType | string | 否 | `全部` 或拜访、电话、微信、会议、来电、其他。 |
| customerId | number | 否 | 客户 ID。 |
| opportunityId | number | 否 | 销售机会 ID。 |
| pageNo | number | 否 | 页码。 |
| pageSize | number | 否 | 每页数量。 |

响应字段建议：

```ts
interface ActivityListItem extends ActivityRecord {
  customerName: string;
  contactNames: string[];
  opportunityName?: string;
}
```

#### 4.4 任务列表

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/tasks` |
| 用途 | 获取任务列表。 |
| 页面使用位置 | `TaskApprovalDesk.vue` 任务列表。 |
| 当前 mock 来源 | `tasks` + `customers` |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| customerId | number | 否 | 客户 ID。 |
| executorName | string | 否 | 执行人。 |
| status | string | 否 | 待处理、进行中、已完成、已取消、逾期。 |
| pageNo | number | 否 | 页码。 |
| pageSize | number | 否 | 每页数量。 |

响应字段：

```ts
interface TaskItem {
  id: number;
  customerId: number;
  customerName?: string;
  opportunityId?: number;
  taskTitle: string;
  taskType: string;
  assignerName: string;
  executorName: string;
  dueTime?: string;
  status: '待处理' | '进行中' | '已完成' | '已取消' | '逾期';
  taskContent?: string;
  nextAction?: string;
  priority?: '紧急' | '重要' | '普通';
}
```

#### 4.5 审批列表

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/approvals` |
| 用途 | 获取客户领取、转移、离职分配等审批申请。 |
| 页面使用位置 | `TaskApprovalDesk.vue` 审批申请表格。 |
| 当前 mock 来源 | `approvals` + `customers` |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| customerId | number | 否 | 客户 ID。 |
| status | string | 否 | 待审批、已通过、已驳回、已撤回。 |
| approvalType | string | 否 | 领取公海客户、离职客户分配、接收咨询客户等。 |
| pageNo | number | 否 | 页码。 |
| pageSize | number | 否 | 每页数量。 |

响应字段：

```ts
interface ApprovalRequest {
  id: number;
  customerId: number;
  customerName?: string;
  approvalType: string;
  applicantName: string;
  approverName?: string;
  status: '待审批' | '已通过' | '已驳回' | '已撤回';
  applyReason?: string;
  applyTime?: string;
}
```

#### 4.6 审批统计

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/approvals/summary` |
| 用途 | 获取待审批、已通过、已驳回数量。 |
| 页面使用位置 | `TaskApprovalDesk.vue` 顶部统计。 |
| 当前 mock 来源 | `getApprovalSummary(approvals)` |

响应字段：

```ts
interface ApprovalSummary {
  pending: number;
  approved: number;
  rejected: number;
}
```

#### 4.7 客户公海池列表

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/public-pool/customers` |
| 用途 | 获取状态为公海或待分配的客户。 |
| 页面使用位置 | `PublicPool.vue` 公海客户列表。 |
| 当前 mock 来源 | `getPublicPoolCustomers(customers)` + `contacts` |

请求参数：

| 参数 | 类型 | 必填 | 说明 |
|---|---|---:|---|
| keyword | string | 否 | 客户名称搜索。 |
| status | string | 否 | 公海、待分配。 |
| customerSource | string | 否 | Excel导入、离职继承、公海领取等。 |
| pageNo | number | 否 | 页码。 |
| pageSize | number | 否 | 每页数量。 |

响应字段建议：

```ts
interface PublicPoolCustomer extends Customer {
  contactCount: number;
}
```

#### 4.8 销售客户持有量

| 项目 | 内容 |
|---|---|
| 优先级 | P1 |
| 请求方法 | GET |
| 路径 | `/api/customers/owner-holdings` |
| 用途 | 获取销售当前持有客户数量，展示客户持有上限使用情况。 |
| 页面使用位置 | `TaskApprovalDesk.vue` 销售持有量。 |
| 当前 mock 来源 | `getSalespersonHoldings(customers)` |

响应字段：

```ts
interface SalespersonHolding {
  ownerName: string;
  customerCount: number;
  holdingLimit?: number;
}

interface TaskItem {
  id: number;
  customerId: number;
  customerName?: string;
  opportunityId?: number;
  taskTitle: string;
  taskType: string;
  assignerName: string;
  executorName: string;
  dueTime?: string;
  status: '待处理' | '进行中' | '已完成' | '已取消' | '逾期';
  taskContent?: string;
  nextAction?: string;
  priority?: '紧急' | '重要' | '普通';
}
```

### 5. 暂不切换真实接口

当前前端不会改为 HTTP 请求。需要等后端至少提供以下能力后再切：

```text
GET /api/health
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
```

切换时建议先新增前端 API 层，例如：

```text
crm-web/src/api/customerApi.ts
crm-web/src/api/opportunityApi.ts
crm-web/src/api/activityApi.ts
```

不要直接在 Vue 组件里散写 `fetch`，否则后续改鉴权、错误处理、分页会比较乱。

### 6. 后端依赖清单

后端需要确认：

1. 统一响应格式是 `code/message/data` 还是直接返回 data。
2. 时间字段使用字符串格式还是 ISO 时间格式。
3. 金额字段单位是元还是万元，前端当前按“元”接收并展示为“万”。
4. 客户树是后端直接组装 `children`，还是前端拿平铺列表自己组装。建议后端直接返回树。
5. 是否统一返回 `customerName`、`contactNames`、`opportunityName` 等冗余展示字段，减少前端二次请求。
6. 第一版是否需要分页。客户详情页子列表可先不分页，全局列表建议分页。

---

## English Version

### 1. Integration Principles

The frontend still uses mock data from `crm-web/src/domain/demoData.ts`. After the backend provides a health check and the first batch of basic APIs, the frontend can gradually replace mock data with HTTP requests.

First required API batch:

```text
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
```

Recommended common response shape:

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

Recommended paged list response:

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "records": [],
    "total": 0,
    "pageNo": 1,
    "pageSize": 20
  }
}
```

### 2. Field Naming Convention

The frontend currently uses camelCase fields such as `customerName`, `customerType`, and `parentCustomerId`.

The database may keep snake_case column names such as `customer_name`, but Controller JSON responses should use camelCase to avoid extra frontend mapping.

### 2.1 Phase-One Field Decisions

The following fields are confirmed for phase one:

| Object | Field | Description |
|---|---|---|
| Customer | `companyWechat` | Company WeChat. |
| Customer | `enterpriseWechat` | Enterprise WeChat. |
| Customer | `customerGroupWechat` | Customer group WeChat. |
| Customer | `officialAccount` | Official account. |
| Contact | `wechat` | Contact personal WeChat ID. |
| Contact | `influenceLevel` | Contact influence level. |
| Opportunity | `nextAction` | Next action. |
| Task | `nextAction` | Next action. |
| Task | `priority` | Unified dictionary: `紧急`, `重要`, `普通`. The frontend should not keep `高 / 中 / 低` as long-term values. |

### 3. P0 Required APIs

#### 3.1 Customer Tree

| Item | Content |
|---|---|
| Priority | P0 |
| Method | GET |
| Path | `/api/customers/tree` |
| Purpose | Fetch the customer hierarchy tree for group / water company / water plant / company levels. |
| Page Usage | Left-side customer hierarchy in `CustomerWorkspace.vue`. |
| Current Mock Source | `customers` + `buildCustomerTree(customers)` |

Query parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| keyword | string | No | Search by customer name, short name, or phone. |
| status | string | No | Customer status, such as `正常`, `公海`, `待分配`. |
| customerType | string | No | Customer type, such as `集团`, `水司`, `水厂`, `公司`. |

Response fields:

```ts
interface CustomerTreeNode {
  id: number;
  customerName: string;
  customerShortName?: string;
  customerType: '集团' | '水司' | '水厂' | '公司' | '政府单位' | '其他';
  parentCustomerId?: number;
  customerSource: string;
  companyWechat?: string;
  enterpriseWechat?: string;
  customerGroupWechat?: string;
  officialAccount?: string;
  ownerName?: string;
  status: string;
  lastFollowTime?: string;
  nextFollowTime?: string;
  children: CustomerTreeNode[];
}
```

#### 3.2 Customer Detail

| Item | Content |
|---|---|
| Priority | P0 |
| Method | GET |
| Path | `/api/customers/{id}` |
| Purpose | Fetch base profile for one customer. |
| Page Usage | Customer title area and profile tab in `CustomerWorkspace.vue`. |
| Current Mock Source | `customers.find((customer) => customer.id === selectedCustomerId)` |

Path parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| id | number | Yes | Customer ID. |

Response fields:

```ts
interface Customer {
  id: number;
  customerName: string;
  customerShortName?: string;
  customerType: string;
  parentCustomerId?: number;
  unifiedSocialCreditCode?: string;
  phone?: string;
  companyWechat?: string;
  enterpriseWechat?: string;
  customerGroupWechat?: string;
  officialAccount?: string;
  industry?: string;
  province?: string;
  city?: string;
  district?: string;
  address?: string;
  customerLevel?: string;
  customerSource: string;
  ownerName?: string;
  status: string;
  lastFollowTime?: string;
  nextFollowTime?: string;
  createdTime?: string;
  remark?: string;
}
```

#### 3.3 Customer Contacts

| Item | Content |
|---|---|
| Priority | P0 |
| Method | GET |
| Path | `/api/customers/{id}/contacts` |
| Purpose | Fetch contacts under a customer. |
| Page Usage | Contacts tab in `CustomerWorkspace.vue`. |
| Current Mock Source | `contacts.filter((contact) => contact.customerId === selectedCustomer.id)` |

Path parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| id | number | Yes | Customer ID. |

Query parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| status | string | No | Contact status, such as `正常`, `离职`, `无效`. |

Response fields:

```ts
interface Contact {
  id: number;
  customerId: number;
  name: string;
  mobile?: string;
  phone?: string;
  wechat?: string;
  departmentName?: string;
  position?: string;
  contactRole?: string;
  influenceLevel?: '关键决策人' | '影响人' | '使用人' | '信息提供人' | '未知';
  isPrimary: boolean;
  status: '正常' | '离职' | '无效';
}
```

#### 3.4 Customer Activities

| Item | Content |
|---|---|
| Priority | P0 |
| Method | GET |
| Path | `/api/customers/{id}/activities` |
| Purpose | Fetch a customer's activity timeline. |
| Page Usage | Activity tab in `CustomerWorkspace.vue`. |
| Current Mock Source | `activityRecords.filter((record) => record.customerId === selectedCustomer.id)` |

Path parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| id | number | Yes | Customer ID. |

Query parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| activityType | string | No | Visit, call, WeChat, meeting, incoming call, or other. |
| startTime | string | No | Start time, recommended format `YYYY-MM-DD HH:mm:ss`. |
| endTime | string | No | End time. |

Response fields:

```ts
interface ActivityRecord {
  id: number;
  customerId: number;
  opportunityId?: number;
  contactIds: number[];
  contactNames?: string[];
  title: string;
  activityType: '拜访' | '电话' | '微信' | '会议' | '来电' | '其他';
  activityPurpose?: string;
  activityTime: string;
  content: string;
  customerFeedback?: string;
  followResult?: string;
  nextFollowTime?: string;
  creatorName: string;
}
```

#### 3.4.1 Customer Activity Creation

| Item | Content |
|---|---|
| Priority | P0.5 |
| Method | POST |
| Path | `/api/customers/{customerId}/activities` |
| Purpose | Create a follow-up activity from the Activity Center “Quick Record” form. |
| Page Usage | The “New Activity Record” form in `ActivityCenter.vue`; default mock mode only creates a local preview, while explicit real-API mode calls this endpoint. |
| Current Mock Source | Form local state plus `customers` / `contacts` / `opportunities` for display names. |

Path parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| customerId | number | Yes | Customer ID. The backend treats the path value as authoritative. |

Request fields:

```ts
interface CustomerActivityCreateRequest {
  contactIds?: number[];
  activityType: '拜访' | '电话' | '微信' | '会议' | '来电' | '其他';
  activityTime: string;
  title?: string;
  content: string;
  nextFollowTime?: string;
  opportunityId?: number;
  creatorId?: number;
}
```

This frontend round only sends `contactIds`, `activityType`, `activityTime`, `title`, `content`, `nextFollowTime`, and `opportunityId`. It does not send `creatorId` yet and relies on the backend's temporary default seed user `1`; after authentication is integrated, the backend should derive the creator from the authenticated user.

Response fields:

```ts
type CustomerActivityCreateResponse = ActivityRecord;
```

Frontend display rules:

```text
Default mock mode -> show “local pending-save preview” only, without backend requests
Explicit api mode success -> show “activity record created successfully” plus returned activity ID / title / creator / summary
Explicit api mode failure -> show readable error and keep form input editable
Attachments/images remain placeholder-only in this round and are not uploaded
Do not write demoData.ts, advance opportunity stage, complete tasks, or update customer profile
```

#### 3.5 Customer Opportunities

| Item | Content |
|---|---|
| Priority | P0 |
| Method | GET |
| Path | `/api/customers/{id}/opportunities` |
| Purpose | Fetch sales opportunities under a customer. |
| Page Usage | Opportunities tab in `CustomerWorkspace.vue`. |
| Current Mock Source | `opportunities.filter((opportunity) => opportunity.customerId === selectedCustomer.id)` |

Path parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| id | number | Yes | Customer ID. |

Query parameters:

| Parameter | Type | Required | Description |
|---|---|---:|---|
| stage | string | No | Opportunity stage. |
| status | string | No | Opportunity status: in progress, won, lost, paused. |

Response fields:

```ts
interface Opportunity {
  id: number;
  customerId: number;
  opportunityName: string;
  ownerName: string;
  amount?: number;
  expectedCloseDate?: string;
  stage: '初步接洽 10%' | '需求确定' | '方案/报价' | '谈判审核' | '赢单';
  winRate: number;
  status: '进行中' | '赢单' | '输单' | '暂停';
  opportunitySource?: string;
  nextAction?: string;
  latestActivityTime?: string;
}
```

#### 3.6 Customer Duplicate-Check Read API

| Item | Content |
|---|---|
| Priority | P0.5 |
| Method | POST |
| Path | `/api/customers/duplicate-check` |
| Purpose | Check suspected duplicate customers before submitting the new-customer form. This is read-only: it must not create, update, or import customers. |
| Page Usage | The duplicate-check button in the top “New Customer” form in `CrmDashboard.vue`; default mock mode still uses local duplicate-check logic, and explicit real-API mode calls this endpoint. |
| Current Mock Source | Local duplicate-check logic over `customers` + `contacts`. |

Request fields:

```ts
interface CustomerDuplicateCheckRequest {
  customerId?: number;
  customerName?: string;
  parentCustomerId?: number;
  parentCustomerName?: string;
  contactMobile?: string;
  mobile?: string;
  unifiedSocialCreditCode?: string;
  customerShortName?: string;
}
```

Response fields:

```ts
interface CustomerDuplicateCheckResponse {
  hasStrongDuplicate: boolean;
  hasWeakDuplicate: boolean;
  matches: Array<{
    customerId: number;
    customerName: string;
    parentCustomerId?: number;
    parentCustomerName?: string;
    customerShortName?: string;
    ownerName?: string;
    status?: string;
    contactId?: number;
    contactName?: string;
    matchType?: string;
    matchedField?: string;
    matchedValue?: string;
    duplicateLevel?: 'STRONG' | 'WEAK' | 'ERROR' | string;
    matchReasons?: string[];
    recommendedAction?: 'BLOCK_OR_MANAGER_OVERRIDE' | 'WARN_ONLY' | 'COMPLETE_REQUIRED_FIELDS' | 'CHECK_CUSTOMER_ID' | string;
    confidence?: number;
    message?: string;
  }>;
}
```

Frontend display rules:

```text
duplicateLevel=STRONG -> strong duplicate, recommend updating the existing customer or manager override
duplicateLevel=WEAK -> weak match, allow manual confirmation before continuing
duplicateLevel=ERROR -> missing fields or edit-exclusion ID error, show the backend readable message
matches=[] and both hasStrongDuplicate/hasWeakDuplicate are false -> no duplicate found
Request failure -> show “real duplicate-check API request failed”; do not white-screen and keep the form editable
```

### 4. P1 Global List and Management APIs

| Priority | Method | Path | Purpose | Page Usage | Current Mock Source |
|---|---|---|---|---|---|
| P1 | GET | `/api/opportunities` | Fetch opportunity board list with stage filters. | `OpportunityBoard.vue` | `opportunities` + `customers` |
| P1 | GET | `/api/opportunities/stage-summary` | Fetch count and amount summary for the five fixed stages. | `OpportunityBoard.vue` stage cards | `getOpportunityStageSummary(opportunities)` |
| P1 | GET | `/api/activities` | Fetch global activity timeline. | `ActivityCenter.vue` | `activityRecords` + `customers` + `contacts` + `opportunities` |
| P1 | GET | `/api/tasks` | Fetch task list. | `TaskApprovalDesk.vue` task list | `tasks` + `customers` |
| P1 | GET | `/api/approvals` | Fetch approval requests. | `TaskApprovalDesk.vue` approval table | `approvals` + `customers` |
| P1 | GET | `/api/approvals/summary` | Fetch approval count summary. | `TaskApprovalDesk.vue` summary cards | `getApprovalSummary(approvals)` |
| P1 | GET | `/api/public-pool/customers` | Fetch public-pool and unassigned customers. | `PublicPool.vue` | `getPublicPoolCustomers(customers)` + `contacts` |
| P1 | GET | `/api/customers/owner-holdings` | Fetch salesperson customer holding counts. | `TaskApprovalDesk.vue` holdings panel | `getSalespersonHoldings(customers)` |

Recommended additional fields:

```ts
interface OpportunityListItem extends Opportunity {
  customerName: string;
}

interface ActivityListItem extends ActivityRecord {
  customerName: string;
  contactNames: string[];
  opportunityName?: string;
}

interface PublicPoolCustomer extends Customer {
  contactCount: number;
}

interface SalespersonHolding {
  ownerName: string;
  customerCount: number;
  holdingLimit?: number;
}
```

### 5. Do Not Switch To Real APIs Yet

The frontend should not switch to HTTP requests yet. Wait until the backend provides at least:

```text
GET /api/health
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
```

When switching later, add a frontend API layer first:

```text
crm-web/src/api/customerApi.ts
crm-web/src/api/opportunityApi.ts
crm-web/src/api/activityApi.ts
```

Avoid scattering raw `fetch` calls inside Vue components, because authentication, error handling, and pagination will become harder to maintain.

### 6. Backend Dependency Checklist

The backend team needs to confirm:

1. Whether the unified response shape is `code/message/data` or direct data.
2. Whether time fields use formatted strings or ISO datetime strings.
3. Whether amount fields are returned in yuan or ten-thousand-yuan units. The frontend currently expects yuan and displays rounded ten-thousand-yuan values.
4. Whether the backend returns a ready-to-use customer tree with `children`, or a flat list. A backend-assembled tree is recommended.
5. Whether display fields such as `customerName`, `contactNames`, and `opportunityName` should be included to reduce extra frontend requests.
6. Whether pagination is required in phase one. Customer-detail child lists can be unpaged at first; global lists should use pagination.

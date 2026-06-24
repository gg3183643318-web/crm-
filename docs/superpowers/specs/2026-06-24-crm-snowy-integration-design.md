# CRM 接入 Snowy 系统集成方案

## 1. 文档结论

本文档用于给项目经理确认 CRM 后续集成方向。基于现有 CRM 原型、后端接口、数据库文档，以及 Snowy 项目现有模块结构，本次推荐采用：

```text
方案 C：CRM 原生接入 Snowy，成为 Snowy 的业务子模块。
数据库目标：PostgreSQL。
```

也就是说，后续不再把 CRM 当成独立登录、独立权限、独立前端样式的系统，而是把 CRM 放进 Snowy：

```text
Snowy
├─ 登录认证
├─ 用户 / 角色 / 菜单 / 按钮权限
├─ 报价模块
├─ 项目模块
└─ CRM 模块
   ├─ 客户管理
   ├─ 联系人
   ├─ 活动记录
   ├─ 销售机会
   ├─ 公海池
   └─ 任务审批
```

对用户来说，最终效果是：登录 Snowy 后，在 Snowy 菜单中看到 CRM，点击后进入 Snowy 风格的 CRM 页面；角色创建、权限分配、菜单授权和按钮授权都在 Snowy 后台完成。

## 2. 源码位置

本次集成涉及两个本地项目：

| 项目 | 本地路径 | 用途 |
|---|---|---|
| Snowy 主系统 | `/Users/lijiahao/Desktop/snowy` | 目标集成系统，CRM 后续作为 Snowy 业务子模块开发 |
| 现有 CRM 原型 | `/Users/lijiahao/Desktop/Customer Management` | 现有 CRM 原型、接口、字段、数据库和业务文档参考 |

后续正式开发主要落在 Snowy 项目中：

```text
/Users/lijiahao/Desktop/snowy
├─ snowy-plugin/snowy-plugin-crm                后端 CRM 业务模块
├─ snowy-admin-web/src/views/crm                前端 CRM 页面
├─ snowy-admin-web/src/api/crm                  前端 CRM API
└─ snowy-plugin/snowy-plugin-crm/src/main/resources/sql/pgsql
                                                PostgreSQL 初始化脚本
```

现有 CRM 项目不作为最终运行入口，主要用于迁移业务口径、页面原型、字段设计和已完成接口逻辑。

## 3. 背景与变更原因

现有 CRM 原型最初按独立系统建设：

| 层级 | 当前 CRM 口径 |
|---|---|
| 前端 | Vue 3 + TypeScript + Vite + Element Plus |
| 后端 | 独立 Spring Boot 服务 |
| 数据库 | MySQL |
| 权限 | 固定三类角色：老板、销售主管、销售员 |
| 登录 | 暂未接统一登录 |
| 用户 | CRM 自有 `sys_user` 表 |

领导最新要求已经改变系统边界：

- CRM 登录必须接 Snowy。
- 角色创建和角色权限分配必须在 Snowy 完成。
- CRM 挂进 Snowy 菜单。
- CRM 子模块显示在 Snowy 页面内。
- CRM 页面风格要符合 Snowy 整体样式。
- 数据库切换为 PostgreSQL。

这意味着 CRM 不适合继续作为“外部独立系统”推进。更合适的方向是把它做成 Snowy 内部业务模块，直接复用 Snowy 已有的登录、菜单、角色、权限、组件和部署体系。

## 4. 方案选择

### 4.1 不推荐独立系统接入

如果只把 CRM 前端挂到 Snowy 菜单，后端仍保持独立服务，那么请求链路会变成：

```text
浏览器
  ↓ 带 Snowy token
Snowy 前端页面
  ↓ 调独立 CRM 后端
CRM 后端
  ↓ 再校验 Snowy token / 查询 Snowy 用户 / 同步权限
Snowy 权限系统
```

这种方式短期能演示，但长期会带来额外成本：

- CRM 后端需要自己识别 Snowy token。
- CRM 后端需要处理 Snowy 用户和 CRM 用户映射。
- CRM 后端需要同步或远程查询 Snowy 权限。
- 前端样式仍要重写，不能直接复用原 Element Plus 页面。
- 系统看起来像“Snowy 里套了另一个系统”，不符合统一平台要求。

### 4.2 推荐 Snowy 原生子模块

推荐链路如下：

```text
浏览器
  ↓ 带 Snowy token
Snowy 前端 CRM 页面
  ↓ 调 Snowy 后端里的 CRM Controller
Snowy 后端
  ├─ Sa-Token 拦截器校验登录
  ├─ Snowy 已经加载当前用户、角色、权限
  └─ CRM Controller 直接处理业务
```

这种方式下，CRM 后端不需要再造一套认证权限逻辑。它只需要像 Snowy 现有报价模块、项目模块一样，在 Controller 上声明接口权限，在业务表中保存客户数据。

类比 Spring Boot 项目，可以理解为：

```text
原来：crm-server 是一个独立 Spring Boot 项目。
以后：crm 是 Snowy Spring Boot 项目里的一个业务模块。
```

## 5. 总体架构

### 5.1 后端架构

建议新增 Snowy CRM 模块：

```text
snowy-plugin/snowy-plugin-crm
```

如后续 CRM 需要被其他 Snowy 模块调用，再补充 API 模块：

```text
snowy-plugin-api/snowy-plugin-crm-api
```

第一期如果没有跨模块调用诉求，`snowy-plugin-crm-api` 可以保持很薄，甚至先不暴露复杂接口，避免过度设计。

后端包名建议：

```text
vip.xiaonuo.crm
```

模块内部按 Snowy 现有风格组织：

```text
vip.xiaonuo.crm.modular.customer
├─ controller
├─ service
├─ mapper
├─ entity
├─ param
└─ result
```

对应业务模块：

| 模块 | 职责 |
|---|---|
| customer | 客户树、客户列表、客户详情、新增、编辑、查重、归属 |
| contact | 联系人列表、详情、新增、编辑、查重 |
| activity | 活动记录、跟进时间线、附件 |
| opportunity | 销售机会、阶段推进、赢单/输单 |
| task | 任务指派、任务完成 |
| approval | 领取、转移、退回、废弃、合并等审批申请 |
| publicpool | 公海池列表、领取、分配、回收 |

后端统一复用 Snowy 能力：

| Snowy 能力 | CRM 使用方式 |
|---|---|
| Sa-Token | 登录校验、当前用户上下文 |
| `@SaCheckPermission` | 接口权限校验 |
| `CommonResult` | 统一接口响应 |
| `CommonPageRequest` / MyBatis-Plus Page | 分页查询 |
| Snowy 用户 / 组织 / 角色 | 客户负责人、创建人、审批人、数据范围 |
| Snowy 文件能力 | 活动附件、客户附件 |

### 5.2 前端架构

现有 CRM 前端使用 Element Plus，后续需要迁入 Snowy 前端：

```text
snowy-admin-web/src/views/crm
snowy-admin-web/src/api/crm
```

建议目录：

```text
snowy-admin-web/src/views/crm
├─ customer
│  ├─ index.vue
│  ├─ form.vue
│  └─ detail.vue
├─ contact
│  └─ index.vue
├─ activity
│  └─ index.vue
├─ opportunity
│  └─ index.vue
├─ public-pool
│  └─ index.vue
└─ task-approval
   └─ index.vue
```

API 文件：

```text
snowy-admin-web/src/api/crm/customerApi.js
snowy-admin-web/src/api/crm/contactApi.js
snowy-admin-web/src/api/crm/activityApi.js
snowy-admin-web/src/api/crm/opportunityApi.js
snowy-admin-web/src/api/crm/publicPoolApi.js
snowy-admin-web/src/api/crm/taskApprovalApi.js
```

前端不再使用原独立 `crm-web` 作为正式入口。原 `crm-web` 可作为业务原型和字段参考，但正式页面需要按 Snowy 风格重写。

页面组件建议复用：

| Snowy 前端能力 | CRM 使用场景 |
|---|---|
| `baseRequest` | 调 CRM 后端接口 |
| `hasPerm(...)` | 控制按钮显示 |
| `s-table` | 客户、联系人、公海、机会列表 |
| `xn-panel` | 页面区块 |
| `xn-form-container` | 新增/编辑抽屉或弹窗 |
| `xn-batch-button` | 批量操作 |
| `XnUserSelector` | 选择客户负责人、审批人、执行人 |
| `XnOrgSelector` | 部门/组织范围选择 |
| Ant Design Vue 表单组件 | 表单、筛选、标签、弹窗 |

## 6. PostgreSQL 数据库方案

### 6.1 数据库总体原则

目标库切换为 PostgreSQL，并与 Snowy 现有表结构风格保持一致。

建议原则：

| 项目 | 目标方案 |
|---|---|
| 数据库 | PostgreSQL |
| 表前缀 | `crm_` |
| 主键 | `varchar(20)`，对齐 Snowy 雪花 ID 风格 |
| 时间字段 | `timestamp` |
| 金额字段 | `numeric(18, 4)` 或按业务收敛到 `numeric(18, 2)` |
| JSON 字段 | `jsonb`，例如客户微信信息 |
| 逻辑删除 | `delete_flag varchar(20) default 'NOT_DELETE'` |
| 审计字段 | `create_time/create_user/update_time/update_user` |
| 用户字段 | 保存 Snowy 用户 ID，不再依赖 CRM 自有用户表 |

### 6.2 目标业务表

一期建议保留现有 CRM 核心对象，但转换为 PostgreSQL 语法和 Snowy 审计字段：

```text
crm_customer
crm_contact
crm_opportunity
crm_task
crm_activity_record
crm_activity_contact_rel
crm_activity_attachment
crm_approval_request
crm_public_pool_record
crm_customer_owner_change
```

现有独立 CRM 的 `sys_user` 不迁入目标业务库。目标系统统一使用 Snowy 的用户表、组织表、角色表。

字段调整重点：

| 当前字段/设计 | Snowy 集成后处理 |
|---|---|
| `sys_user.role_name` | 删除，角色由 Snowy 角色系统维护 |
| `owner_user_id bigint` | 改为 Snowy 用户 ID，建议 `varchar(20)` |
| `created_by bigint` | 改为 `create_user varchar(20)` 或保留业务创建人字段并指向 Snowy 用户 |
| `updated_by bigint` | 改为 `update_user varchar(20)` |
| `wechat_info JSON` | PostgreSQL 使用 `jsonb` |
| `DATETIME` | PostgreSQL 使用 `timestamp` |
| `TINYINT(1)` | 使用 `boolean` 或 Snowy 字符串字典，实施时统一 |
| `AUTO_INCREMENT` | 改为 Snowy ID 生成 |

### 6.3 字典数据

CRM 中的客户类型、客户来源、客户状态、活动类型、机会阶段、任务优先级等，不建议继续单独维护独立字典表。

推荐方式：

```text
优先使用 Snowy 系统字典能力。
CRM 只保存字典值或字典编码。
```

一期需要初始化的字典包括：

| 字典 | 示例值 |
|---|---|
| 客户类型 | 集团、水司、水厂、公司、政府单位、其他 |
| 客户来源 | Excel导入、销售自拓、外部咨询、公司分配、公海领取、离职继承 |
| 客户状态 | 正常、待分配、待接收、公海、流失、废弃 |
| 活动类型 | 拜访、电话、微信、会议、来电、其他 |
| 活动目的 | 维护关系、搜索项目、跟进项目、方案报价、合同谈判 |
| 机会阶段 | 初步接洽、需求确定、方案/报价、谈判审核、赢单、输单 |
| 任务优先级 | 紧急、重要、普通 |
| 审批状态 | 待审批、已通过、已驳回、已撤回 |

### 6.4 菜单与权限 SQL

CRM 初始化脚本需要同时包含：

- PostgreSQL 表结构。
- CRM 菜单资源。
- CRM 按钮资源。
- CRM 接口权限资源。
- 可选的演示角色和演示授权。

参考 Snowy 已有项目模块和报价模块脚本，建议新增：

```text
snowy-plugin/snowy-plugin-crm/src/main/resources/sql/pgsql/crm_init.sql
```

生产部署时再整理为 deploy 目录下的增量脚本。

## 7. 权限设计

### 7.1 权限分层

CRM 权限需要分两层理解：

```text
功能权限：这个用户能不能使用某个页面、按钮、接口。
数据权限：这个用户能不能看或操作某一条客户数据。
```

功能权限交给 Snowy 的菜单、按钮、接口权限处理。

数据权限由 CRM 业务规则处理，例如客户负责人、公海状态、部门范围、协作人等。

### 7.2 菜单建议

```text
CRM 管理
├─ 客户管理
├─ 联系人
├─ 活动记录
├─ 销售机会
├─ 公海池
└─ 任务审批
```

可选增加 CRM 工作台：

```text
CRM 管理
├─ CRM工作台
├─ 客户管理
├─ 联系人
├─ 活动记录
├─ 销售机会
├─ 公海池
└─ 任务审批
```

### 7.3 接口权限建议

接口权限使用 Snowy 风格，例如：

| 功能 | 接口权限 |
|---|---|
| 客户分页 | `/crm/customer/page` |
| 客户详情 | `/crm/customer/detail` |
| 新增客户 | `/crm/customer/add` |
| 编辑客户 | `/crm/customer/edit` |
| 删除/废弃客户 | `/crm/customer/delete` |
| 客户查重 | `/crm/customer/duplicate-check` |
| 联系人分页 | `/crm/contact/page` |
| 新增联系人 | `/crm/contact/add` |
| 编辑联系人 | `/crm/contact/edit` |
| 活动记录分页 | `/crm/activity/page` |
| 新增活动记录 | `/crm/activity/add` |
| 销售机会分页 | `/crm/opportunity/page` |
| 推进销售阶段 | `/crm/opportunity/stage/update` |
| 公海池分页 | `/crm/public-pool/page` |
| 领取公海客户 | `/crm/public-pool/claim` |
| 分配公海客户 | `/crm/public-pool/assign` |
| 审批分页 | `/crm/approval/page` |
| 审批处理 | `/crm/approval/handle` |

后端 Controller 示例口径：

```java
@SaCheckPermission("/crm/customer/page")
@GetMapping("/crm/customer/page")
public CommonResult<Page<CrmCustomerResult>> page(CrmCustomerPageParam param) {
    return CommonResult.data(crmCustomerService.page(param));
}
```

### 7.4 按钮权限建议

前端按钮使用 `hasPerm(...)` 控制显示：

| 页面 | 按钮权限 |
|---|---|
| 客户管理 | `crmCustomerAdd`、`crmCustomerEdit`、`crmCustomerDelete`、`crmCustomerDetail`、`crmCustomerDuplicateCheck` |
| 联系人 | `crmContactAdd`、`crmContactEdit`、`crmContactDelete`、`crmContactDetail` |
| 活动记录 | `crmActivityAdd`、`crmActivityEdit`、`crmActivityDelete`、`crmActivityDetail` |
| 销售机会 | `crmOpportunityAdd`、`crmOpportunityEdit`、`crmOpportunityStageUpdate`、`crmOpportunityWin`、`crmOpportunityLose` |
| 公海池 | `crmPublicPoolClaim`、`crmPublicPoolAssign`、`crmPublicPoolRecycle` |
| 任务审批 | `crmTaskAdd`、`crmTaskFinish`、`crmApprovalHandle` |

### 7.5 角色不再写死

现有 CRM 中“老板、销售主管、销售员”不能继续写死在代码或数据库字段中。

正确方式：

```text
Snowy 后台创建角色
  ↓
给角色勾选 CRM 菜单、按钮、接口权限
  ↓
用户绑定角色
  ↓
CRM 代码只检查权限码和数据规则
```

可以给 PM 一个初始授权模板，但模板只是初始化建议，不是代码固定规则：

| 角色模板 | 建议定位 |
|---|---|
| CRM 管理员 | 全部 CRM 菜单、按钮、接口、数据 |
| 销售主管 | 客户、联系人、活动、机会、公海、任务审批，多数管理操作 |
| 销售员 | 个人客户、联系人、活动、机会，公海领取申请 |

## 8. 数据权限与客户归属

Snowy 的菜单权限只能回答：

```text
这个人能不能打开客户管理页面？
这个人能不能点击新增客户？
这个人能不能调用新增客户接口？
```

但 CRM 还必须回答：

```text
这个人能不能看这个客户？
这个人能不能编辑这个客户？
这个人能不能领取这个公海客户？
这个人能不能审批这个转移申请？
```

因此 CRM 需要保留业务数据权限规则。

一期建议规则：

| 场景 | 建议规则 |
|---|---|
| 全员可见客户 | `is_public_visible = true` 的客户可被有页面权限的人查看 |
| 个人负责客户 | `owner_user_id = 当前 Snowy 用户 ID` |
| 部门客户 | 根据 `owner_dept_id` 和 Snowy 组织范围判断 |
| 公海客户 | 状态为公海或待分配的客户进入公海池页面 |
| 编辑客户 | 负责人、主管或有管理权限的人可编辑 |
| 客户转移 | 通过审批申请或主管分配完成 |
| 活动记录 | 创建人可编辑自己的记录，主管可查看团队记录 |

实施时建议先做“权限码 + 负责人 + 公海状态”三类规则，部门数据范围可以作为第二阶段增强。

## 9. 现有 CRM 功能迁移范围

### 9.1 已有能力可复用

现有 CRM 文档和代码已经沉淀了以下业务口径，可继续作为迁移依据：

- 客户树和客户详情。
- 联系人列表和客户联系人。
- 活动记录时间线。
- 销售机会五阶段。
- 任务和审批。
- 公海池。
- 客户查重规则。
- 客户/组织节点识别规则。
- 客户微信 JSON、联系人微信、影响力、机会下一步动作、任务下一步动作等字段。

### 9.2 需要重做的部分

| 部分 | 原因 |
|---|---|
| 登录认证 | 改由 Snowy 统一登录 |
| 固定角色权限 | 改由 Snowy 角色、菜单、按钮、接口权限配置 |
| CRM 自有 `sys_user` | 改为 Snowy 用户 |
| 前端 Element Plus 页面 | 改为 Snowy Ant Design Vue 风格 |
| MySQL schema/seed | 改为 PostgreSQL schema/seed |
| API 响应格式 | 改为 Snowy `CommonResult` |
| 分页结构 | 改为 Snowy 常用分页结构 |
| 文件附件 | 优先复用 Snowy 文件能力 |

## 10. 实施阶段建议

### 阶段一：Snowy CRM 骨架与 PostgreSQL 表结构

目标：

- 新增 `snowy-plugin-crm` 模块。
- 新增 PostgreSQL `crm_` 表结构。
- 新增 CRM 菜单、按钮、接口权限初始化 SQL。
- 跑通 Snowy 启动和菜单加载。

交付物：

- `snowy-plugin-crm` 后端模块。
- `crm_init.sql`。
- Snowy 菜单中出现 CRM 菜单。

### 阶段二：后端核心只读接口迁移

优先迁移现有已稳定读接口：

```text
GET /crm/customer/tree
GET /crm/customer/detail
GET /crm/customer/contact/list
GET /crm/customer/activity/list
GET /crm/customer/opportunity/list
GET /crm/customer/task/list
GET /crm/customer/approval/list
GET /crm/contact/page
GET /crm/public-pool/page
POST /crm/customer/duplicate-check
```

目标是先让 Snowy 内的 CRM 页面能读到 PostgreSQL 数据。

### 阶段三：前端页面迁移为 Snowy 风格

将现有 CRM 原型拆成 Snowy 页面：

| 原 CRM 页面 | Snowy 目标页面 |
|---|---|
| `CrmDashboard.vue` | `views/crm/dashboard/index.vue` |
| `CustomerWorkspace.vue` | `views/crm/customer/index.vue`、`detail.vue` |
| `ContactCenter.vue` | `views/crm/contact/index.vue` |
| `ActivityCenter.vue` | `views/crm/activity/index.vue` |
| `OpportunityBoard.vue` | `views/crm/opportunity/index.vue` |
| `PublicPool.vue` | `views/crm/public-pool/index.vue` |
| `TaskApprovalDesk.vue` | `views/crm/task-approval/index.vue` |

重点不是逐行搬代码，而是按 Snowy 页面风格重构。

### 阶段四：写接口与业务规则

建议按风险从低到高推进：

1. 新增活动记录。
2. 新增/编辑联系人。
3. 新增/编辑客户。
4. 销售机会新增与阶段推进。
5. 公海领取、分配、回收。
6. 审批处理。

每个写接口都需要同时检查：

```text
Snowy 接口权限
  +
CRM 数据权限 / 业务规则
```

### 阶段五：数据迁移与联调

如需迁移当前 MySQL dev/test 数据，需要单独做迁移脚本：

```text
MySQL CRM 数据
  ↓ 字段转换 / ID 转换 / 用户映射
PostgreSQL Snowy CRM 表
```

用户映射是关键点：

| 当前 CRM 用户 | 迁移后 |
|---|---|
| boss | 对应 Snowy 里的实际老板账号 |
| sales_manager | 对应 Snowy 里的销售主管账号 |
| hou_zhigang | 对应 Snowy 实际用户 |
| xiao_youbing | 对应 Snowy 实际用户 |
| li_min | 对应 Snowy 实际用户 |

没有明确映射前，不建议把历史客户负责人直接导入生产数据。

## 11. 工作量初估

以下为管理视角粗估，具体还要看 PM 确认的一期写接口范围和页面精细度。

| 阶段 | 粗估工作量 | 说明 |
|---|---:|---|
| Snowy 模块骨架与 PostgreSQL SQL | 1-2 人日 | 建模块、表、菜单权限 |
| 后端只读接口迁移 | 3-5 人日 | 复用现有业务口径，改 Snowy 风格和 PostgreSQL |
| 前端 Snowy 风格重构 | 5-8 人日 | Element Plus 到 Ant Design Vue/Snowy 组件，改动较大 |
| 写接口和业务规则 | 5-8 人日 | 客户、联系人、活动、机会、公海、审批 |
| 权限与数据范围联调 | 2-4 人日 | 角色授权、按钮显示、接口权限、数据可见性 |
| QA 与修复 | 3-5 人日 | 端到端回归、PG 数据验证、权限回归 |

一期完整落地粗估：

```text
约 19-32 人日
```

如果 PM 只要求先演示“Snowy 菜单 + 客户/联系人/活动只读 + 基础新增活动”，可以压缩第一批范围：

```text
约 7-12 人日
```

## 12. 风险与应对

| 风险 | 说明 | 应对建议 |
|---|---|---|
| 前端改造量较大 | 原 CRM 是 Element Plus 大页面，Snowy 是 Ant Design Vue 风格 | 不逐行搬迁，按 Snowy 页面重新拆模块 |
| 权限容易混淆 | 菜单权限不等于客户数据权限 | 文档和代码中明确“功能权限 + 数据权限”两层 |
| 用户映射不明确 | 现有 CRM seed 用户不等于 Snowy 生产用户 | PM 先确认账号映射，再迁移历史负责人 |
| PostgreSQL 语法差异 | MySQL JSON、AUTO_INCREMENT、DATETIME、TINYINT 写法不能直接用 | 单独编写 PG schema，不做简单替换 |
| 固定角色逻辑残留 | 旧系统有老板、销售主管、销售员判断 | 迁移时禁止使用 `role_name` 判断业务 |
| Mock 与真实接口混淆 | 现有前端默认 mock | Snowy 正式页面只保留真实接口，原 `crm-web` 仅作参考 |
| 数据范围一期过复杂 | 部门、协作人、公海、审批同时做会拖慢进度 | 第一批先做负责人和公海，部门范围后置 |

## 13. 需要 PM 确认的问题

实施前建议 PM 确认以下事项：

1. CRM 菜单名称是否使用“CRM 管理”，还是改为“客户管理”。
2. 一期是否需要 CRM 工作台，还是先做客户、联系人、公海等列表。
3. 一期写接口范围：客户新增、联系人新增、活动新增、机会推进、公海领取是否全部进入。
4. 初始角色模板是否需要预置：CRM 管理员、销售主管、销售员。
5. 客户数据范围一期是否全员可见，还是必须按负责人/部门限制。
6. 是否迁移当前 MySQL dev/test 数据到 PostgreSQL，还是只初始化结构和少量演示数据。
7. Snowy 生产库中现有用户账号如何对应当前 CRM seed 用户。
8. 是否需要保留原独立 `crm-web` 作为演示原型，还是迁移完成后停止维护。

## 14. 推荐落地顺序

推荐第一批不要一次性铺满全部 CRM 功能，而是先建立 Snowy 原生闭环：

```text
1. Snowy 菜单出现 CRM
2. Snowy 权限能控制 CRM 菜单和按钮
3. PostgreSQL 中有 CRM 客户、联系人、活动基础数据
4. Snowy 页面能查询客户树、客户详情、联系人、活动记录
5. 当前登录用户新增活动记录，创建人来自 Snowy 登录态
6. 再逐步扩展客户新增、联系人新增、公海、机会、审批
```

这样能最快验证领导最关心的事情：

- CRM 已经进入 Snowy。
- 登录和权限走 Snowy。
- 页面风格是 Snowy。
- 数据库已切到 PostgreSQL。
- 旧的固定三角色权限已被 Snowy 角色权限替代。

## 15. 当前设计结论

本次 CRM 集成不建议继续按独立系统推进。正式方向应调整为：

```text
CRM = Snowy 的一个业务子模块
后端 = snowy-plugin-crm
前端 = snowy-admin-web/src/views/crm
接口 = Snowy 后端 CRM Controller
权限 = Snowy 菜单 / 按钮 / 接口权限
用户 = Snowy 用户
数据库 = PostgreSQL
业务表 = crm_ 前缀
```

该方案改造量比简单 iframe 或外部服务对接更大，但更符合领导对统一登录、统一权限、统一菜单、统一页面风格的要求，也能减少后续 token 校验、用户映射和权限同步的长期维护成本。

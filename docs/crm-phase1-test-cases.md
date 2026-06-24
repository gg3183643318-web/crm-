# CRM Phase 1 Test Cases / CRM 一期测试用例

Last updated: 2026-06-23

---

## 中文版

### 1. 测试范围说明

本文件是 CRM 一期核心模块的测试用例初稿。当前项目后端接口尚未正式完成，所以本文件先作为验收标准使用。

用 Java 后端类比：

```text
这份文档不是 Controller 代码，
而是后续判断 Controller / Service / Mapper / 页面是否合格的验收标准。
```

当前覆盖范围：

| 模块 | 优先级 | 当前可执行状态 |
|---|---|---|
| 客户管理 | P0 | 部分可执行：前端原型展示、数据库数据校验；新增/编辑/查重需等后端接口 |
| 联系人 | P0 | 部分可执行：前端原型展示、数据库数据校验；新增/编辑/查重需等后端接口 |
| 活动记录 | P0 | 部分可执行：前端原型展示、数据库数据校验；新增/编辑/附件需等后端接口 |
| 销售机会 | P0 | 部分可执行：前端原型展示、数据统计；新建/推进阶段需等后端接口 |
| 客户公海池 | P1 | 部分可执行：前端原型展示、数据库数据校验；领取/分配/回收需等后端接口 |
| 任务与审批 | P1 | 部分可执行：前端原型展示、数据库数据校验；流转操作需等后端接口 |
| 联系人一级模块 | P1 | 待执行：等待前端联系人一级页面和后端 `GET /api/contacts` 完成 |
| 客户/组织节点分层 | P1 | 待执行：等待前后端补充分层字段或派生规则；组织节点不计入真实销售客户 |
| 一期新增字段 | P1 | 待执行：等待客户微信、联系人微信、影响力、nextAction、priority 字段在前后端和数据库落地 |
| 接口测试清单 | P1 | 部分可执行：`GET /api/health` 当前可测；客户接口需等后端实现 |
| 数据库 smoke | P1 | 当前可执行 |
| 前端页面 smoke | P1 | 当前可执行 |

### 2. 客户管理测试用例

#### 正常流程

| 编号 | 用例 | 前置条件 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|---|
| CUST-001 | 查看客户层级树 | 已有集团、水司、水厂数据 | 进入客户工作台，查看左侧客户层级 | 按集团 / 水司 / 水厂展示上下级关系，节点名称和客户类型正确 | 可执行：前端原型 |
| CUST-002 | 查看客户详情 | 已存在客户 | 点击客户树中的任一客户 | 右侧展示客户名称、状态、来源、负责人、类型、行业、电话、地址等信息 | 可执行：前端原型 |
| CUST-003 | 新建普通客户 | 后端新增客户接口完成 | 输入客户名称、类型、来源、负责人等必填字段并保存 | 保存成功，客户出现在列表或树中，数据库 `crm_customer` 新增记录 | 等后端接口 |
| CUST-004 | 新建上下级客户 | 后端新增客户接口完成 | 在水司下新建水厂客户 | 新客户的 `parent_customer_id` 正确指向上级客户 | 等后端接口 |
| CUST-005 | 编辑客户资料 | 后端编辑客户接口完成 | 修改电话、地址、客户级别、备注并保存 | 页面刷新后展示新值，数据库对应字段同步更新 | 等后端接口 |
| CUST-006 | 客户进入公海 | 后端状态变更或审批接口完成 | 将正常客户退回公海 | 客户状态变为公海，负责人为空或按规则清空，生成公海记录 | 等后端接口 |
| CUST-007 | 新增客户微信信息 | 后端新增客户接口完成 | 新建客户时填写公司微信、企业微信、客户群、公众号 | 保存成功，详情页展示一致，数据库字段正确落库 | 等字段实现 |
| CUST-008 | 编辑客户微信信息 | 后端编辑客户接口完成 | 修改公司微信、企业微信、客户群、公众号 | 页面、接口返回、数据库三层都更新为新值 | 等字段实现 |
| CUST-009 | 区分组织节点和真实客户 | 客户树包含集团、水司、水厂层级 | 查看客户树和客户统计 | `isRealCustomer=true` 只由直接业务互动证据决定：有联系人 OR 活动 OR 机会 OR 任务 OR 审批 OR 公海记录；无上述证据的集团/水司/目录节点显示为 `ORGANIZATION` | 等前后端分层实现 |
| CUST-010 | 真实客户统计口径 | 客户树同时包含组织节点和真实客户 | 查看客户数量、销售持有量、公海池相关统计 | 统计只计算真实客户，不把纯组织节点计入销售客户 | 等前后端分层实现 |

#### 异常 / 边界场景

| 编号 | 用例 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| CUST-101 | 客户名称为空 | 新建客户时不填客户名称 | 前端或后端提示必填，不允许保存 | 等后端接口 |
| CUST-102 | 同一上级下客户名称重复 | 在同一水司下创建同名水厂 | 默认拦截或强提示，不产生重复客户 | 等后端接口 |
| CUST-103 | 不同上级下客户同名 | 在不同水司下创建同名水厂 | 允许创建或提示确认，不应简单全局拦截 | 等后端接口 |
| CUST-104 | 统一社会信用代码重复 | 创建相同统一社会信用代码客户 | 直接拦截，返回明确错误 | 等后端接口 |
| CUST-105 | 客户状态为废弃 | 查看废弃客户 | 页面应明确显示废弃状态，普通销售不可继续推进机会 | 等后端接口 |
| CUST-106 | 客户微信字段为空 | 新建或编辑客户时不填微信相关字段 | 允许保存，详情页显示为空或未填写，不影响其他字段 | 等字段实现 |
| CUST-107 | 客户微信字段超长 | 输入超过字段长度限制的公司微信、客户群或公众号 | 前端或后端拦截，并提示长度限制 | 等字段实现 |
| CUST-108 | 客户微信字段特殊字符 | 输入 `@`、`-`、`_`、中文、数字等常见微信字符 | 合法字符应正常保存和展示；危险脚本内容必须转义或拦截 | 等字段实现 |

#### 数据校验点

| 校验点 | 期望 |
|---|---|
| `crm_customer.customer_name` | 必填，不应为空字符串 |
| `crm_customer.customer_type` | 必须在集团、水司、水厂、公司、政府单位、其他范围内；仅作为展示/分类字段，不能单独作为真实客户依据 |
| `crm_customer.parent_customer_id` | 下级客户必须能关联到有效上级客户 |
| `crm_customer.owner_user_id` | 负责人/归属展示字段；不能单独作为真实客户依据，公海或待分配客户可为空 |
| `crm_customer.status` | 必须在正常、待分配、待接收、公海、流失、废弃范围内 |
| `last_follow_time` | 新增活动记录后应同步为最近一次活动时间 |
| `next_follow_time` | 活动记录填写下次跟进时间后应同步到客户 |
| 客户微信相关字段 | 公司微信、企业微信、客户群、公众号应支持空值；非空时接口、页面、数据库保持一致 |
| 客户/组织节点分层口径 | 最新 PM 口径已收紧：`isRealCustomer=true` 只认直接业务互动证据，即有联系人 OR 活动 OR 机会 OR 任务 OR 审批 OR 公海记录；无上述证据的集团/水司/目录节点为 `ORGANIZATION`。`ownerName/ownerUserId`、客户类型 `水厂/公司` 仅作展示/分类，不能单独计入真实客户 |

#### 权限或角色差异点

| 角色 | 期望权限 |
|---|---|
| 销售 | 可查看一期默认全员可见客户；可维护自己负责的客户 |
| 销售主管 | 可查看团队客户；可分配、转移、退回客户 |
| 老板 / 管理员 | 可查看全部客户；可审批重要归属变更 |
| 无负责人客户 | 进入公海或待分配状态，普通销售只能领取或申请，不能直接改归属 |

### 3. 联系人测试用例

#### 正常流程

| 编号 | 用例 | 前置条件 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|---|
| CONT-001 | 查看客户联系人列表 | 客户下已有联系人 | 进入客户详情，切换到联系人页签 | 展示姓名、角色、部门、职务、手机号、是否主要联系人 | 可执行：前端原型 |
| CONT-002 | 新增联系人 | 后端新增联系人接口完成 | 在客户下输入姓名、手机号、部门、职务并保存 | 保存成功，联系人关联到当前客户 | 等后端接口 |
| CONT-003 | 设置主要联系人 | 后端编辑联系人接口完成 | 将某联系人设置为主要联系人 | 页面显示主要联系人标记；同一客户主要联系人规则符合产品定义 | 等后端接口 |
| CONT-004 | 联系人离职 | 后端编辑联系人接口完成 | 将联系人状态改为离职 | 联系人保留历史记录，但状态显示为离职 | 等后端接口 |
| CONT-005 | 新增联系人微信号 | 后端新增联系人接口完成 | 新建联系人时填写个人微信号 | 保存成功，联系人列表和详情展示微信号 | 等字段实现 |
| CONT-006 | 编辑联系人微信号 | 后端编辑联系人接口完成 | 修改联系人个人微信号 | 页面、接口返回、数据库三层都更新为新值 | 等字段实现 |
| CONT-007 | 设置联系人影响力 | 后端新增或编辑联系人接口完成 | 选择联系人影响力并保存 | 保存成功，列表和详情展示正确影响力 | 等字段实现 |
| CONT-008 | 查看全局联系人一级模块 | 前端新增联系人一级入口 | 从主导航或一级模块入口进入联系人页面 | 页面展示全局联系人列表，不只依赖客户详情联系人 tab | 待前端完成 |
| CONT-009 | 全局联系人列表字段展示 | 全局联系人列表有数据 | 查看联系人列表列和首屏数据 | 展示联系人姓名、所属客户、手机号、微信、职务/角色、影响力、最近跟进 | 待前后端完成 |
| CONT-010 | 新增联系人表单入口 | 前端新增联系人入口完成 | 在联系人一级模块点击新增联系人 | 弹出或进入新增联系人表单，能填写姓名、所属客户、手机号、微信、职务/角色、影响力等字段 | 待前端完成 |
| CONT-011 | 新增联系人本地待保存预览 | 新增联系人表单完成，后端写接口未完成 | 填写合法联系人信息并触发本地预览 | 页面展示待保存预览，不请求未完成写接口，不写入正式数据 | 待前端完成 |
| CONT-012 | 联系人所属客户选择真实客户 | 客户树包含组织节点和真实客户 | 新增联系人时打开所属客户选择器 | 默认只推荐/允许选择真实客户；纯组织节点不应作为默认所属客户 | 待前后端分层完成 |
| CONT-013 | 客户详情 tab 与全局联系人一致 | 客户 3 存在联系人 | 分别查看全局联系人列表筛选客户 3、客户详情联系人 tab | 同一联系人姓名、所属客户、手机号、微信、角色、影响力、最近跟进保持一致 | 待前后端完成 |

#### 异常 / 边界场景

| 编号 | 用例 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| CONT-101 | 联系人姓名为空 | 新增联系人不填姓名 | 提示姓名必填，不允许保存 | 等后端接口 |
| CONT-102 | 手机号重复 | 新增已有手机号联系人 | 强提示或拦截，避免重复联系人 | 等后端接口 |
| CONT-103 | 同一客户下姓名 + 职务重复 | 新增相同姓名和职务联系人 | 强提示疑似重复 | 等后端接口 |
| CONT-104 | 手机号格式异常 | 输入明显错误手机号 | 提示格式异常或允许保存但标记待确认，需产品确认 | 等后端接口 |
| CONT-105 | 联系人微信号为空 | 新增或编辑联系人时不填微信号 | 允许保存，页面显示为空或未填写 | 等字段实现 |
| CONT-106 | 联系人微信号重复 | 在同一客户或不同客户下录入相同微信号 | 是否允许重复需项目经理确认；测试时按最终规则校验 | 等规则确认 |
| CONT-107 | 联系人影响力非法值 | 接口传入不在枚举内的影响力值 | 后端拒绝并返回明确错误 | 等字段实现 |
| CONT-108 | 新增联系人未选择所属客户 | 在全局新增联系人表单中不选所属客户 | 提示所属客户必填，不允许进入待保存预览或提交 | 待前端完成 |
| CONT-109 | 所属客户选择纯组织节点 | 新增联系人时强行选择 `龙岗水务集团` 或 `龙城水务` 这类纯组织节点 | 前端拦截或后端返回可读错误，避免联系人挂到非真实客户节点 | 待前后端分层完成 |
| CONT-110 | 全局列表无联系人空态 | 当前筛选条件下无联系人 | 搜索不存在的联系人或筛选无结果客户 | 显示合理空态和清除筛选入口，不白屏 | 待前端完成 |

#### 数据校验点

| 校验点 | 期望 |
|---|---|
| `crm_contact.customer_id` | 必须指向有效客户 |
| `crm_contact.name` | 必填 |
| `crm_contact.mobile` | 建议作为强查重字段 |
| `crm_contact.is_primary` | 必须有明确布尔值 |
| `crm_contact.status` | 必须在正常、离职、无效范围内 |
| `crm_contact.wechat` | 支持空值；非空时应正确保存个人微信号 |
| `crm_contact.influence_level` | 必须在最终确认的联系人影响力枚举范围内 |
| 全局联系人 DTO | `GET /api/contacts` 应至少返回 `contactId/name/mobile/wechat/title或position/role/influenceLevel/customerId/customerName/latestActivityTime或latestFollowTime` 等页面字段 |
| 所属客户选择 | 新增联系人选择的 `customerId` 应指向按直接业务互动证据判定的真实客户；纯组织节点不应作为默认可选业务客户 |
| 一致性校验 | 客户详情联系人 tab 与全局联系人列表来自同一数据源或等价 DTO 映射，同一联系人字段不应出现一边有值一边丢失 |

#### 权限或角色差异点

| 角色 | 期望权限 |
|---|---|
| 销售 | 可维护自己负责客户下的联系人 |
| 销售主管 | 可维护团队客户下的联系人 |
| 老板 / 管理员 | 可维护全部客户联系人 |
| 非负责人销售 | 可查看全员可见客户联系人，但是否可编辑需产品确认 |

### 4. 活动记录测试用例

#### 正常流程

| 编号 | 用例 | 前置条件 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|---|
| ACT-001 | 查看客户活动时间线 | 客户下已有活动记录 | 进入客户详情，切换到活动记录页签 | 按活动时间展示标题、类型、内容、客户反馈 | 可执行：前端原型 |
| ACT-002 | 新增拜访记录 | 后端新增活动接口完成 | 填写标题、客户、联系人、类型、时间、内容并保存 | 生成活动记录，关联客户和联系人 | 等后端接口 |
| ACT-003 | 活动关联销售机会 | 后端新增活动接口完成 | 新增活动时选择销售机会 | 活动记录同时出现在客户时间线和机会跟进中 | 等后端接口 |
| ACT-004 | 填写下次跟进时间 | 后端新增活动接口完成 | 新增活动并填写 `next_follow_time` | 客户的下次跟进时间同步更新 | 等后端接口 |
| ACT-005 | 任务完成生成活动 | 后端任务接口完成 | 完成跟进任务并填写结果 | 任务状态变已完成，并生成对应活动记录 | 等后端接口 |

#### 异常 / 边界场景

| 编号 | 用例 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| ACT-101 | 活动标题为空 | 新增活动不填标题 | 提示标题必填，不允许保存 | 等后端接口 |
| ACT-102 | 活动内容为空 | 新增活动不填内容 | 提示内容必填，不允许保存 | 等后端接口 |
| ACT-103 | 活动时间为空 | 新增活动不填发生时间 | 提示活动时间必填 | 等后端接口 |
| ACT-104 | 联系人与客户不匹配 | 给 A 客户活动选择 B 客户联系人 | 后端拦截，避免错误关联 | 等后端接口 |
| ACT-105 | 未来活动时间 | 活动发生时间选择未来 | 应提示或禁止，需产品确认 | 等后端接口 |

#### 数据校验点

| 校验点 | 期望 |
|---|---|
| `crm_activity_record.customer_id` | 必须指向有效客户 |
| `crm_activity_record.opportunity_id` | 可为空；不为空时必须属于同一客户 |
| `crm_activity_record.activity_type` | 必须在拜访、电话、微信、会议、来电、其他范围内 |
| `crm_activity_record.activity_time` | 必填 |
| `crm_activity_contact_rel` | 一次活动可关联多个联系人，且联系人应属于同一客户 |
| 客户最近跟进时间 | 新增活动后应更新为最新 `activity_time` |

#### 权限或角色差异点

| 角色 | 期望权限 |
|---|---|
| 销售 | 可新增和查看自己负责客户的活动记录 |
| 销售主管 | 可查看团队活动记录 |
| 老板 / 管理员 | 可查看全部活动记录 |
| 活动创建人 | 是否可编辑或删除自己的活动记录需产品确认 |

### 5. 销售机会测试用例

#### 正常流程

| 编号 | 用例 | 前置条件 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|---|
| OPP-001 | 查看客户下销售机会 | 客户下已有机会 | 进入客户详情，切换到销售机会页签 | 展示机会名称、阶段、状态、预计金额、预计结单、负责人 | 可执行：前端原型 |
| OPP-002 | 查看销售机会看板 | 已有机会数据 | 进入销售机会看板 | 按固定阶段展示数量和金额汇总 | 可执行：前端原型 |
| OPP-003 | 按阶段筛选机会 | 已有多个阶段机会 | 点击阶段卡片或分段控件 | 列表只展示对应阶段机会 | 可执行：前端原型 |
| OPP-004 | 新建销售机会 | 后端新增机会接口完成 | 在客户下填写机会名称、金额、阶段、负责人并保存 | 机会创建成功，状态默认为进行中 | 等后端接口 |
| OPP-005 | 推进机会阶段 | 后端编辑机会接口完成 | 将机会从初步接洽推进到需求确定 | 阶段更新，赢率按规则变化 | 等后端接口 |
| OPP-006 | 赢单 | 后端编辑机会接口完成 | 将机会标记为赢单 | 状态为赢单，阶段为赢单，赢率 100% | 等后端接口 |
| OPP-007 | 输单 | 后端编辑机会接口完成 | 将机会标记为输单并填写原因 | 状态为输单，保留输单原因 | 等后端接口 |
| OPP-008 | 保存机会下一步动作 | 后端新增或编辑机会接口完成 | 填写 `nextAction` 并保存 | 机会列表、详情、接口返回均展示下一步动作 | 等字段实现 |

#### 异常 / 边界场景

| 编号 | 用例 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| OPP-101 | 机会名称为空 | 新建机会不填名称 | 提示机会名称必填 | 等后端接口 |
| OPP-102 | 客户为空 | 新建机会不选择客户 | 提示必须选择客户 | 等后端接口 |
| OPP-103 | 金额为负数 | 预计金额输入负数 | 不允许保存 | 等后端接口 |
| OPP-104 | 输单不填原因 | 标记输单但不填原因 | 提示输单原因必填，需产品确认 | 等后端接口 |
| OPP-105 | 废弃客户创建机会 | 在废弃客户下新建机会 | 应禁止或提示客户状态不可用 | 等后端接口 |
| OPP-106 | 机会下一步动作为空 | 新建或编辑机会时不填 `nextAction` | 允许保存，页面显示暂无下一步动作或空值 | 等字段实现 |
| OPP-107 | 机会下一步动作超长 | 输入超过长度限制的下一步动作 | 前端或后端拦截，并提示长度限制 | 等字段实现 |

#### 数据校验点

| 校验点 | 期望 |
|---|---|
| `crm_opportunity.customer_id` | 必须指向有效客户 |
| `crm_opportunity.owner_user_id` | 必填 |
| `crm_opportunity.stage` | 必须在初步接洽、需求确定、方案/报价、谈判审核、赢单范围内 |
| `crm_opportunity.status` | 必须在进行中、赢单、输单、暂停范围内 |
| `win_rate` | 应与阶段规则一致，或有明确人工覆盖规则 |
| `forecast_amount` | 如后端落库，应等于金额 * 赢率 |
| `next_action` | 支持空值；非空时应在列表、详情、接口 JSON 中一致 |

#### 权限或角色差异点

| 角色 | 期望权限 |
|---|---|
| 销售 | 可维护自己负责客户或机会 |
| 销售主管 | 可查看和管理团队机会 |
| 老板 / 管理员 | 可查看全部机会和金额汇总 |
| 非负责人销售 | 是否可查看金额、编辑机会需产品确认 |

### 6. 数据库 Smoke 验证

| 编号 | 用例 | 命令 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| DB-001 | MySQL 容器健康检查 | `docker compose ps crm-mysql` | 容器状态为 healthy，端口映射到 3307 | 已执行：通过 |
| DB-002 | 初始化数据数量检查 | `docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 < database/verify/smoke.sql` | 输出客户、联系人、活动、机会、任务、审批数量 | 已执行：通过 |
| DB-003 | 客户上下级关系检查 | 同 DB-002 | 查询结果能看到集团、水司、水厂父子关系 | 已执行：通过 |
| DB-004 | 活动联系人关系检查 | 同 DB-002 | 活动记录能通过中间表关联多个联系人 | 已执行：通过 |

本次执行结果：

```text
customers: 6
contacts: 3
activities: 2
opportunities: 1
tasks: 1
approvals: 1
```

已观察到的样例链路：

```text
龙岗水务集团 -> 龙城水务 -> 中心城水厂
活动 301 -> 徐耀琳、邓海波
活动 302 -> 许龙
```

### 7. 前端页面 Smoke 验证

| 编号 | 用例 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| FE-001 | 前端单元测试 | 在 `crm-web` 执行 `npm test -- --run` | Vitest 全部通过 | 已执行：通过，3 个测试文件 / 5 个测试 |
| FE-002 | 客户工作台加载 | 启动前端后进入客户工作台 | 页面能展示客户树和客户详情 | 待执行：需启动浏览器验证 |
| FE-003 | 客户页签切换 | 在客户详情切换资料、联系人、活动、机会、任务、审批 | 页签内容与选中客户匹配 | 待执行：需启动浏览器验证 |
| FE-004 | 销售机会看板加载 | 进入销售机会看板 | 阶段汇总和机会列表正常显示 | 待执行：需启动浏览器验证 |
| FE-005 | 销售机会阶段筛选 | 点击不同阶段 | 列表数量和阶段匹配 | 待执行：需启动浏览器验证 |

### 8. 当前风险

### 8. 客户公海池测试用例

#### 正常流程

| 编号 | 用例 | 前置条件 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|---|
| POOL-001 | 查看公海客户列表 | 已有状态为公海或待分配客户 | 进入客户公海池页面 | 展示客户名称、类型、来源、最近跟进时间、状态、可操作按钮 | 可执行：前端原型 |
| POOL-002 | 销售领取公海客户 | 后端领取接口完成，客户状态为公海 | 销售点击领取客户 | 客户负责人变为当前销售，状态变为正常或待接收，生成公海流转记录 | 等后端接口 |
| POOL-003 | 主管分配公海客户 | 后端分配接口完成，当前用户为主管 | 选择公海客户并分配给销售 | 客户负责人更新为目标销售，状态按规则变为待接收或正常 | 等后端接口 |
| POOL-004 | 离职客户进入待分配 | 后端客户继承或离职处理完成 | 将离职销售名下客户移入待分配 | 原资料、联系人、活动、机会保留，负责人清空或转为待分配 | 等后端接口 |
| POOL-005 | 沉睡客户自动回收 | 后端回收规则完成 | 客户超过未跟进天数 | 客户进入公海或待分配，并生成回收记录 | 等后端规则 |

#### 异常 / 边界场景

| 编号 | 用例 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| POOL-101 | 重复领取同一客户 | 两个销售几乎同时领取同一公海客户 | 只允许一个领取成功，另一个返回客户已被领取 | 等后端接口 |
| POOL-102 | 超过个人持有上限 | 销售客户数量已达上限后继续领取 | 拦截领取并提示超过上限 | 等后端接口 |
| POOL-103 | 非公海客户被领取 | 对正常客户调用领取接口 | 后端拒绝，客户状态不变化 | 等后端接口 |
| POOL-104 | 无权限分配客户 | 普通销售执行分配操作 | 返回无权限，不能修改负责人 | 等后端接口 |
| POOL-105 | 分配给无效用户 | 主管分配给禁用或不存在用户 | 后端拦截并返回明确错误 | 等后端接口 |

#### 数据校验点

| 校验点 | 期望 |
|---|---|
| `crm_customer.status` | 公海池客户应为公海、待分配或待接收等明确状态 |
| `crm_customer.owner_user_id` | 公海或待分配客户可为空；领取或分配后应更新为有效用户 |
| `crm_public_pool_record.customer_id` | 必须关联有效客户 |
| `crm_public_pool_record` | 应记录进入、领取、分配、回收等流转动作 |
| 客户历史资料 | 进入公海不应删除联系人、活动记录、销售机会 |

#### 权限或角色差异点

| 角色 | 期望权限 |
|---|---|
| 销售 | 可查看公海客户，可按规则领取 |
| 销售主管 | 可分配团队范围内客户，可查看团队公海记录 |
| 老板 / 管理员 | 可查看和分配全部公海客户，可配置回收规则 |
| 非负责人销售 | 领取前不能直接编辑客户归属，只能领取或发起申请 |

### 9. 任务与审批测试用例

#### 正常流程

| 编号 | 用例 | 前置条件 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|---|
| TASK-001 | 查看客户任务 | 客户下已有任务 | 进入客户详情任务页签 | 展示任务标题、类型、指派人、执行人、截止时间、状态 | 可执行：前端原型 |
| TASK-002 | 主管创建任务 | 后端任务接口完成 | 主管选择客户、执行人、截止时间并保存 | 任务创建成功，状态为待处理或进行中 | 等后端接口 |
| TASK-003 | 销售完成任务 | 后端任务接口完成 | 销售填写完成结果并提交 | 任务状态变为已完成，可按规则生成活动记录 | 等后端接口 |
| TASK-004 | 保存任务下一步动作 | 后端任务接口完成 | 创建或编辑任务时填写 `nextAction` | 任务列表、详情、接口返回均展示下一步动作 | 等字段实现 |
| TASK-005 | 设置任务优先级 | 后端任务接口完成 | 创建任务时选择紧急、重要或普通 | 保存成功，页面展示所选优先级 | 等字段实现 |
| APPR-001 | 查看客户审批 | 客户下已有审批记录 | 进入客户详情审批页签 | 展示审批类型、申请人、审批人、状态、原因 | 可执行：前端原型 |
| APPR-002 | 发起客户转移审批 | 后端审批接口完成 | 销售提交客户转移申请 | 生成待审批记录，客户归属暂不变化或进入待处理状态 | 等后端接口 |
| APPR-003 | 审批通过 | 后端审批接口完成，当前用户为审批人 | 审批人点击通过 | 审批状态变已通过，并生成客户归属变更记录 | 等后端接口 |
| APPR-004 | 审批驳回 | 后端审批接口完成，当前用户为审批人 | 审批人填写驳回原因并提交 | 审批状态变已驳回，客户归属不变化 | 等后端接口 |

#### 异常 / 边界场景

| 编号 | 用例 | 操作步骤 | 期望结果 | 当前状态 |
|---|---|---|---|---|
| TASK-101 | 任务标题为空 | 创建任务不填标题 | 提示标题必填，不允许保存 | 等后端接口 |
| TASK-102 | 执行人为空 | 创建任务不选执行人 | 提示执行人必填 | 等后端接口 |
| TASK-103 | 截止时间早于当前时间 | 创建任务选择过去时间 | 提示截止时间不合理，需产品确认是否允许 | 等后端接口 |
| TASK-104 | 非执行人完成任务 | 其他销售提交完成 | 返回无权限，任务状态不变化 | 等后端接口 |
| TASK-105 | 任务下一步动作为空 | 创建或编辑任务时不填 `nextAction` | 允许保存，页面显示为空或暂无下一步动作 | 等字段实现 |
| TASK-106 | 任务优先级非法值 | 接口传入非紧急、重要、普通的值 | 后端拒绝并返回明确错误 | 等字段实现 |
| TASK-107 | 旧优先级兼容显示 | 历史数据中存在高、中、低 | 是否兼容显示为紧急、重要、普通需项目经理确认；测试按最终映射验证 | 等规则确认 |
| APPR-101 | 重复提交同类待审批 | 同一客户已有待审批转移申请时再次提交 | 拦截或提示已有审批处理中 | 等后端接口 |
| APPR-102 | 申请人审批自己的申请 | 申请人尝试通过自己的申请 | 按权限规则拦截，避免自批 | 等后端接口 |
| APPR-103 | 已通过审批再次审批 | 对已通过记录再次点击通过或驳回 | 后端拒绝重复流转 | 等后端接口 |

#### 数据校验点

| 校验点 | 期望 |
|---|---|
| `crm_task.customer_id` | 必须关联有效客户 |
| `crm_task.executor_user_id` | 必须关联有效执行人 |
| `crm_task.status` | 必须在待处理、进行中、已完成、已取消、逾期范围内 |
| `crm_task.next_action` | 支持空值；非空时页面和接口展示一致 |
| `crm_task.priority` | 只允许紧急、重要、普通；旧值高、中、低是否兼容需确认 |
| `crm_approval_request.customer_id` | 必须关联有效客户 |
| `crm_approval_request.status` | 必须在待审批、已通过、已驳回、已撤回范围内 |
| `crm_customer_owner_change` | 审批通过后应记录客户归属变更 |

#### 权限或角色差异点

| 角色 | 期望权限 |
|---|---|
| 销售 | 可查看和完成分配给自己的任务；可发起客户归属相关审批 |
| 销售主管 | 可创建、分配、查看团队任务；可审批团队范围申请 |
| 老板 / 管理员 | 可查看全部任务与审批；可处理高权限审批 |
| 非审批人 | 只能查看自己相关审批，不能执行通过或驳回 |

### 10. 后端接口测试清单

后端接口出来后，优先按以下清单测试。类比 Spring Boot 分层，这里重点验证：

```text
Controller 是否接收正确路径
Service 是否按业务规则处理
Mapper 是否查到正确数据
最终 JSON 是否能被前端直接使用
```

#### API-001: GET /api/health

| 项目 | 内容 |
|---|---|
| 请求路径 | `GET http://localhost:8080/api/health` |
| 预期状态 | `200 OK` |
| 关键 JSON 字段 | `status`、`timestamp`、`service` |
| 正常期望 | `status` 为 `ok`，`service` 为 `crm-server`，`timestamp` 有值 |
| 异常场景 | 后端未启动时连接失败；服务内部异常时不应返回假 `ok` |
| 当前状态 | 已执行：通过 |

本次执行结果：

```json
{
  "status": "ok",
  "timestamp": "2026-06-22T08:15:08.099492292Z",
  "service": "crm-server"
}
```

#### API-002: GET /api/customers/tree

| 项目 | 内容 |
|---|---|
| 请求路径 | `GET http://localhost:8080/api/customers/tree` |
| 预期状态 | `200 OK` |
| 关键 JSON 字段 | `id`、`customerName`、`customerType`、`status`、`children`；如返回微信概要字段，应校验字段存在、值正确、空值处理正确 |
| 正常期望 | 返回数组；集团节点下包含水司，水司节点下包含水厂；`children` 为空时返回空数组而不是缺字段 |
| 数据校验 | 至少能体现 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` 这类层级 |
| 异常场景 | 无客户数据时返回空数组；数据库异常时返回 5xx 和错误信息；未授权时返回 401 或 403 |
| 当前状态 | 等后端接口 |

#### API-003: GET /api/customers/{id}

| 项目 | 内容 |
|---|---|
| 请求路径 | `GET http://localhost:8080/api/customers/{id}` |
| 示例 | `GET http://localhost:8080/api/customers/3` |
| 预期状态 | 有效 ID 返回 `200 OK`；不存在 ID 返回 `404 Not Found` |
| 关键 JSON 字段 | `id`、`customerName`、`customerType`、`parentCustomerId`、`customerSource`、`ownerName`、`status`、`lastFollowTime`、`nextFollowTime`、客户微信相关字段 |
| 正常期望 | 返回单个客户详情；字段命名与前端 `Customer` 类型一致 |
| 数据校验 | `id=3` 如对应中心城水厂，应返回上级客户 ID、负责人、状态、最近跟进时间、下次跟进时间 |
| 异常场景 | ID 不存在返回 404；ID 非数字返回 400；无权限访问返回 403；数据库异常返回 5xx |
| 当前状态 | 等后端接口 |

#### API-004: 新增字段 JSON 校验

| 对象 | 字段 | 预期 |
|---|---|---|
| 客户 | 公司微信 / 企业微信 / 客户群 / 公众号 | 客户详情接口应返回对应字段；空值返回 `null` 或空字符串需统一；页面展示不应报错 |
| 联系人 | 个人微信号 | 联系人列表或详情接口应返回；重复是否允许按最终规则校验 |
| 联系人 | `influenceLevel` | 只允许最终确认的枚举值；展示值需与项目经理确认 |
| 销售机会 | `nextAction` | 机会接口应返回；空值展示为暂无下一步动作或统一空态 |
| 任务 | `nextAction` | 任务接口应返回；空值展示为统一空态 |
| 任务 | `priority` | 只允许紧急、重要、普通；旧值高、中、低是否兼容显示需确认 |

### 11. 一期新增字段专项测试

| 编号 | 测试点 | DTO / 接口校验 | 数据库校验 | 页面展示校验 | 当前状态 |
|---|---|---|---|---|---|
| FIELD-001 | 客户微信信息新增 | 新增客户请求包含微信字段时后端接收并返回 | `crm_customer` 对应微信字段落库 | 客户详情展示公司微信、企业微信、客户群、公众号 | 等字段实现 |
| FIELD-002 | 客户微信信息编辑 | 编辑请求更新微信字段后查询返回新值 | 数据库更新为新值 | 页面刷新后显示新值 | 等字段实现 |
| FIELD-003 | 客户微信空值 | 接口允许空值并统一返回 `null` 或空字符串 | 数据库可为空 | 页面显示未填写或空态 | 等字段实现 |
| FIELD-004 | 客户微信超长和特殊字符 | 超长被拦截；合法特殊字符正常返回；脚本内容被转义或拦截 | 不保存危险内容 | 页面不出现脚本执行或错乱 | 等字段实现 |
| FIELD-005 | 联系人微信新增编辑 | 联系人接口接收并返回个人微信号 | `crm_contact.wechat` 落库 | 联系人列表和详情展示微信号 | 等字段实现 |
| FIELD-006 | 联系人微信重复 | 重复规则按最终决策执行 | 数据库约束或业务校验一致 | 页面提示与接口错误一致 | 等规则确认 |
| FIELD-007 | 联系人影响力 | 接口只接受最终枚举值 | `crm_contact.influence_level` 落库 | 页面展示项目经理确认的展示值 | 等枚举确认 |
| FIELD-008 | 机会下一步动作 | 机会接口接收并返回 `nextAction` | `crm_opportunity.next_action` 落库 | 机会列表和详情展示下一步动作 | 等字段实现 |
| FIELD-009 | 任务下一步动作 | 任务接口接收并返回 `nextAction` | `crm_task.next_action` 落库 | 任务列表和详情展示下一步动作 | 等字段实现 |
| FIELD-010 | 优先级字典 | 接口只接受紧急、重要、普通 | `priority` 字段只保存合法值 | 页面只展示紧急、重要、普通 | 等字段实现 |
| FIELD-011 | 旧优先级兼容 | 历史高、中、低的接口返回或映射规则需确认 | 旧数据是否迁移需确认 | 页面是否映射显示需确认 | 等规则确认 |

### 12. 当前风险

| 风险 | 说明 | 建议 |
|---|---|---|
| 后端接口未完成 | 多数新增、编辑、查重、权限用例暂不能执行 | 后端先提供 P0 只读接口，再逐步开放写接口 |
| 权限边界未完全确认 | 非负责人销售是否可编辑、是否可看金额等规则还不清晰 | 产品或项目经理需确认角色权限矩阵 |
| 部分边界规则需产品确认 | 例如未来活动时间、输单原因是否必填、主要联系人是否唯一、任务能否选择过去截止时间 | 在接口开发前确认，避免返工 |
| 新增字段枚举和兼容规则需确认 | 联系人影响力展示值、联系人微信重复规则、旧优先级高/中/低兼容方式还未完全确定 | 项目经理确认后同步到 DTO、字典表、前端选项和测试用例 |
| 前端当前仍使用 mock 数据 | 页面展示可测，但不能证明真实接口链路正确 | 接口完成后必须补联调测试 |

---

## English Version

### 1. Test Scope

This document is the first version of CRM phase-one test cases. Since backend APIs are not fully implemented yet, this document currently works as acceptance criteria.

Backend analogy:

```text
This document is not Controller code.
It is the acceptance standard used later to verify Controller / Service / Mapper / UI behavior.
```

Current scope:

| Module | Priority | Current Execution Status |
|---|---|---|
| Customer management | P0 | Partially executable: frontend prototype and database checks; create/edit/dedup require backend APIs |
| Contacts | P0 | Partially executable: frontend prototype and database checks; create/edit/dedup require backend APIs |
| Activity records | P0 | Partially executable: frontend prototype and database checks; create/edit/attachment require backend APIs |
| Opportunities | P0 | Partially executable: frontend prototype and summary logic; create/stage updates require backend APIs |
| Public pool | P1 | Partially executable: frontend prototype and database checks; claim/assign/recycle require backend APIs |
| Tasks and approvals | P1 | Partially executable: frontend prototype and database checks; workflow actions require backend APIs |
| Top-level contacts module | P1 | Pending: wait for frontend top-level Contacts page and backend `GET /api/contacts` |
| Customer-vs-organization node separation | P1 | Pending: wait for frontend/backend classification fields or derived rules; organization nodes should not count as real sales customers |
| New phase-one fields | P1 | Pending: waiting for customer WeChat, contact WeChat, influence level, nextAction, and priority fields to be implemented across frontend, backend, and database |
| API checklist | P1 | Partially executable: `GET /api/health` is testable now; customer APIs wait for backend implementation |
| Database smoke | P1 | Executable now |
| Frontend page smoke | P1 | Executable now |

### 2. Customer Management Test Cases

#### Happy Paths

| ID | Case | Preconditions | Steps | Expected Result | Status |
|---|---|---|---|---|---|
| CUST-001 | View customer hierarchy tree | Group, company, and plant data exist | Open customer workspace and view the tree | Hierarchy is shown correctly with customer names and types | Executable: frontend prototype |
| CUST-002 | View customer details | Customer exists | Click any customer node | Details show name, status, source, owner, type, industry, phone, and address | Executable: frontend prototype |
| CUST-003 | Create normal customer | Backend create API is ready | Fill required fields and save | Customer is saved and appears in list/tree; `crm_customer` has a new row | Waiting for backend API |
| CUST-004 | Create child customer | Backend create API is ready | Create a plant under a water company | `parent_customer_id` points to the selected parent | Waiting for backend API |
| CUST-005 | Edit customer profile | Backend update API is ready | Change phone, address, level, or remark | UI and database show updated values | Waiting for backend API |
| CUST-006 | Move customer to public pool | Backend status or approval API is ready | Return a normal customer to public pool | Status becomes public pool, owner is cleared according to rule, public pool record is created | Waiting for backend API |
| CUST-007 | Create customer WeChat info | Backend create API and fields are ready | Fill company WeChat, enterprise WeChat, customer group, and official account while creating customer | Save succeeds; detail page, API response, and database values are consistent | Waiting for field implementation |
| CUST-008 | Edit customer WeChat info | Backend update API and fields are ready | Update company WeChat, enterprise WeChat, customer group, and official account | Updated values are visible in UI, API response, and database | Waiting for field implementation |
| CUST-009 | Distinguish organization nodes from real customers | Customer tree contains group, water company, and plant levels | View customer tree and customer statistics | `isRealCustomer=true` is based only on direct business interaction evidence: contacts OR activities OR opportunities OR tasks OR approvals OR public-pool records. Group/water-company/directory nodes without that evidence display as `ORGANIZATION` | Waiting for frontend/backend classification |
| CUST-010 | Real-customer statistics scope | Customer tree contains organization nodes and real customers | Check customer count, sales-owned count, and public-pool related statistics | Statistics count only real customers and do not count pure organization nodes as sales customers | Waiting for frontend/backend classification |

#### Error / Boundary Cases

| ID | Case | Steps | Expected Result | Status |
|---|---|---|---|---|
| CUST-101 | Empty customer name | Create customer without name | Required-field error, save blocked | Waiting for backend API |
| CUST-102 | Duplicate name under same parent | Create same plant name under same water company | Block or strong warning, no duplicate record | Waiting for backend API |
| CUST-103 | Same name under different parents | Create same plant name under another parent | Allow or ask for confirmation; should not be globally blocked blindly | Waiting for backend API |
| CUST-104 | Duplicate unified social credit code | Create customer with existing code | Block with clear error | Waiting for backend API |
| CUST-105 | Abandoned customer | View or operate abandoned customer | Status is visible; normal salesperson cannot continue opportunities | Waiting for backend API |
| CUST-106 | Empty customer WeChat fields | Save customer without WeChat-related fields | Save succeeds; UI shows empty or not filled state | Waiting for field implementation |
| CUST-107 | Overlong customer WeChat fields | Enter values longer than field limits | Frontend or backend blocks with length message | Waiting for field implementation |
| CUST-108 | Special characters in customer WeChat fields | Enter common WeChat characters and script-like content | Valid characters save correctly; dangerous script content is escaped or blocked | Waiting for field implementation |

#### Data Validation Points

| Validation Point | Expected |
|---|---|
| `crm_customer.customer_name` | Required and not blank |
| `crm_customer.customer_type` | Must be one of group, water company, water plant, company, government, or other; display/classification only, never a standalone real-customer signal |
| `crm_customer.parent_customer_id` | Child customer should reference a valid parent |
| `crm_customer.owner_user_id` | Ownership/assignment display field only; it must not qualify a node as a real customer by itself, and public-pool or unassigned customers may be empty |
| `crm_customer.status` | Must be in the allowed status set |
| `last_follow_time` | Should update after a new activity record |
| `next_follow_time` | Should update when an activity includes next follow time |
| Customer WeChat fields | Company WeChat, enterprise WeChat, customer group, and official account support empty values; non-empty values are consistent across API, UI, and database |
| Customer-vs-organization classification | Latest PM scope is stricter: `isRealCustomer=true` requires direct business interaction evidence only, meaning contacts OR activities OR opportunities OR tasks OR approvals OR public-pool records. Group/water-company/directory nodes without that evidence are `ORGANIZATION`. `ownerName/ownerUserId` and customer type `水厂/公司` are display/classification fields only and must not qualify a node by themselves |

#### Permission / Role Differences

| Role | Expected Permission |
|---|---|
| Salesperson | Can view phase-one public customers; can maintain owned customers |
| Sales manager | Can view team customers; can assign, transfer, or return customers |
| Boss / admin | Can view all customers and approve ownership changes |
| Unowned customer | Should be public pool or unassigned; salesperson can claim or apply, not directly modify ownership |

### 3. Contact Test Cases

#### Happy Paths

| ID | Case | Preconditions | Steps | Expected Result | Status |
|---|---|---|---|---|---|
| CONT-001 | View contact list | Customer has contacts | Open customer details and switch to contacts tab | Shows name, role, department, position, mobile, primary flag | Executable: frontend prototype |
| CONT-002 | Create contact | Backend create API is ready | Add name, mobile, department, and position | Contact is saved under current customer | Waiting for backend API |
| CONT-003 | Set primary contact | Backend update API is ready | Mark one contact as primary | Primary flag is shown; uniqueness rule follows product decision | Waiting for backend API |
| CONT-004 | Mark contact resigned | Backend update API is ready | Change contact status to resigned | Contact history remains, status shows resigned | Waiting for backend API |
| CONT-005 | Create contact WeChat | Backend create API and field are ready | Fill personal WeChat while creating contact | Save succeeds; contact list/detail shows WeChat value | Waiting for field implementation |
| CONT-006 | Edit contact WeChat | Backend update API and field are ready | Update personal WeChat | UI, API response, and database show the new value | Waiting for field implementation |
| CONT-007 | Set contact influence level | Backend create/update API and field are ready | Select influence level and save | Saved value displays correctly in contact list/detail | Waiting for field implementation |
| CONT-008 | View top-level Contacts module | Frontend adds a top-level Contacts entry | Open Contacts from main navigation or a first-level module entry | Page shows a global contact list and is not only available through the customer detail contacts tab | Waiting for frontend |
| CONT-009 | Global contact list field display | Global contact list has data | Check list columns and first-screen rows | Shows contact name, owning customer, mobile, WeChat, title/role, influence level, and latest follow-up | Waiting for frontend/backend |
| CONT-010 | Create-contact form entry | Frontend adds contact creation entry | Click create contact in the top-level Contacts module | Opens a form for name, owning customer, mobile, WeChat, title/role, influence level, and related fields | Waiting for frontend |
| CONT-011 | Local pending-save preview for create contact | Create-contact form exists, backend write API is not ready | Fill valid contact data and trigger local preview | Page shows a pending-save preview without calling an unfinished write API or writing formal data | Waiting for frontend |
| CONT-012 | Owning customer selection uses real customers | Customer tree contains organization nodes and real customers | Open owning-customer selector while creating a contact | Selector should recommend or allow real customers by default; pure organization nodes should not be the default owning customer | Waiting for frontend/backend classification |
| CONT-013 | Customer detail tab and global list consistency | Customer 3 has contacts | Compare global contact list filtered by customer 3 with the customer detail contacts tab | Same contact has consistent name, owning customer, mobile, WeChat, role, influence level, and latest follow-up | Waiting for frontend/backend |

#### Error / Boundary Cases

| ID | Case | Steps | Expected Result | Status |
|---|---|---|---|---|
| CONT-101 | Empty contact name | Create contact without name | Required-field error, save blocked | Waiting for backend API |
| CONT-102 | Duplicate mobile | Add contact with existing mobile | Strong warning or block | Waiting for backend API |
| CONT-103 | Same name and position under same customer | Add duplicate name and position | Strong duplicate warning | Waiting for backend API |
| CONT-104 | Invalid mobile format | Enter clearly invalid mobile | Warn or allow with confirmation; product decision needed | Waiting for backend API |
| CONT-105 | Empty contact WeChat | Save contact without personal WeChat | Save succeeds; UI shows empty or not filled state | Waiting for field implementation |
| CONT-106 | Duplicate contact WeChat | Enter the same WeChat under same or different customers | Whether duplicates are allowed needs PM confirmation; test against final rule | Waiting for rule confirmation |
| CONT-107 | Invalid influence level | Send influence level outside final enum | Backend rejects with clear error | Waiting for field implementation |
| CONT-108 | Create contact without owning customer | Leave owning customer empty in the global create-contact form | Owning customer is required; pending preview or submit is blocked | Waiting for frontend |
| CONT-109 | Select pure organization node as owning customer | Force-select `龙岗水务集团` or `龙城水务` as owning customer | Frontend blocks it or backend returns readable error, so contacts are not attached to non-real customer nodes | Waiting for frontend/backend classification |
| CONT-110 | Global list empty state | Current filters return no contacts | Search for a non-existing contact or filter to an empty customer | Shows readable empty state and clear-filter entry, with no blank screen | Waiting for frontend |

#### Data Validation Points

| Validation Point | Expected |
|---|---|
| `crm_contact.customer_id` | Must reference a valid customer |
| `crm_contact.name` | Required |
| `crm_contact.mobile` | Recommended strong dedup field |
| `crm_contact.is_primary` | Must have a clear boolean value |
| `crm_contact.status` | Must be normal, resigned, or invalid |
| `crm_contact.wechat` | Supports empty value; non-empty value stores personal WeChat correctly |
| `crm_contact.influence_level` | Must be within the final confirmed influence enum |
| Global contact DTO | `GET /api/contacts` should return at least `contactId/name/mobile/wechat/titleOrPosition/role/influenceLevel/customerId/customerName/latestActivityTimeOrLatestFollowTime` for page display |
| Owning customer selection | The selected `customerId` for contact creation should reference a real customer as defined by direct business interaction evidence; pure organization nodes should not be default selectable business customers |
| Consistency check | Customer detail contacts tab and global contact list should use the same data source or equivalent DTO mapping; the same contact should not lose fields in one view |

#### Permission / Role Differences

| Role | Expected Permission |
|---|---|
| Salesperson | Can maintain contacts under owned customers |
| Sales manager | Can maintain contacts under team customers |
| Boss / admin | Can maintain all contacts |
| Non-owner salesperson | Can view visible customer contacts; edit permission needs confirmation |

### 4. Activity Record Test Cases

#### Happy Paths

| ID | Case | Preconditions | Steps | Expected Result | Status |
|---|---|---|---|---|---|
| ACT-001 | View activity timeline | Customer has activity records | Open activity tab | Timeline shows title, type, content, and feedback | Executable: frontend prototype |
| ACT-002 | Create visit record | Backend create API is ready | Fill title, customer, contacts, type, time, and content | Activity is created and linked to customer and contacts | Waiting for backend API |
| ACT-003 | Link activity to opportunity | Backend create API is ready | Select an opportunity while creating activity | Activity appears in both customer timeline and opportunity follow-up | Waiting for backend API |
| ACT-004 | Save next follow time | Backend create API is ready | Add activity with next follow time | Customer next follow time is updated | Waiting for backend API |
| ACT-005 | Complete task and create activity | Backend task API is ready | Complete task with follow-up result | Task becomes completed and related activity is generated | Waiting for backend API |

#### Error / Boundary Cases

| ID | Case | Steps | Expected Result | Status |
|---|---|---|---|---|
| ACT-101 | Empty title | Create activity without title | Required-field error | Waiting for backend API |
| ACT-102 | Empty content | Create activity without content | Required-field error | Waiting for backend API |
| ACT-103 | Empty activity time | Create activity without time | Required-field error | Waiting for backend API |
| ACT-104 | Contact/customer mismatch | Select contact from another customer | Backend blocks invalid relation | Waiting for backend API |
| ACT-105 | Future activity time | Select a future activity time | Warn or block; product decision needed | Waiting for backend API |

#### Data Validation Points

| Validation Point | Expected |
|---|---|
| `crm_activity_record.customer_id` | Must reference a valid customer |
| `crm_activity_record.opportunity_id` | Optional; if set, must belong to the same customer |
| `crm_activity_record.activity_type` | Must be visit, phone, WeChat, meeting, inbound call, or other |
| `crm_activity_record.activity_time` | Required |
| `crm_activity_contact_rel` | Supports multiple contacts, all under the same customer |
| Customer latest follow time | Updates to latest `activity_time` |

#### Permission / Role Differences

| Role | Expected Permission |
|---|---|
| Salesperson | Can add and view activities for owned customers |
| Sales manager | Can view team activities |
| Boss / admin | Can view all activities |
| Activity creator | Edit/delete permission needs product confirmation |

### 5. Opportunity Test Cases

#### Happy Paths

| ID | Case | Preconditions | Steps | Expected Result | Status |
|---|---|---|---|---|---|
| OPP-001 | View customer opportunities | Customer has opportunities | Open opportunities tab | Shows name, stage, status, amount, close date, owner | Executable: frontend prototype |
| OPP-002 | View opportunity board | Opportunity data exists | Open opportunity board | Stage summary and list are displayed | Executable: frontend prototype |
| OPP-003 | Filter by stage | Opportunities exist in stages | Click a stage card or segmented control | List only shows selected stage | Executable: frontend prototype |
| OPP-004 | Create opportunity | Backend create API is ready | Fill name, amount, stage, owner, and save | Opportunity is created with status in progress | Waiting for backend API |
| OPP-005 | Move stage forward | Backend update API is ready | Change stage from initial contact to requirement confirmed | Stage changes and win rate follows rule | Waiting for backend API |
| OPP-006 | Mark won | Backend update API is ready | Mark opportunity as won | Status is won, stage is won, win rate is 100% | Waiting for backend API |
| OPP-007 | Mark lost | Backend update API is ready | Mark opportunity as lost with reason | Status is lost and lose reason is saved | Waiting for backend API |
| OPP-008 | Save opportunity next action | Backend create/update API and field are ready | Fill `nextAction` and save | Opportunity list/detail and API response show the next action | Waiting for field implementation |

#### Error / Boundary Cases

| ID | Case | Steps | Expected Result | Status |
|---|---|---|---|---|
| OPP-101 | Empty opportunity name | Create opportunity without name | Required-field error | Waiting for backend API |
| OPP-102 | Empty customer | Create opportunity without customer | Customer required error | Waiting for backend API |
| OPP-103 | Negative amount | Enter negative amount | Save blocked | Waiting for backend API |
| OPP-104 | Lost without reason | Mark lost without reason | Reason required, pending product confirmation | Waiting for backend API |
| OPP-105 | Create opportunity under abandoned customer | Create opportunity for abandoned customer | Block or warn that customer status is unavailable | Waiting for backend API |
| OPP-106 | Empty opportunity next action | Save opportunity without `nextAction` | Save succeeds; UI shows empty or no next action state | Waiting for field implementation |
| OPP-107 | Overlong opportunity next action | Enter value longer than field limit | Frontend or backend blocks with length message | Waiting for field implementation |

#### Data Validation Points

| Validation Point | Expected |
|---|---|
| `crm_opportunity.customer_id` | Must reference a valid customer |
| `crm_opportunity.owner_user_id` | Required |
| `crm_opportunity.stage` | Must be in the fixed phase-one stage set |
| `crm_opportunity.status` | Must be in progress, won, lost, or paused |
| `win_rate` | Should follow stage rule unless override is explicitly allowed |
| `forecast_amount` | If stored, should equal amount * win rate |
| `next_action` | Supports empty value; non-empty value is consistent in list, detail, and API JSON |

#### Permission / Role Differences

| Role | Expected Permission |
|---|---|
| Salesperson | Can maintain owned customers or opportunities |
| Sales manager | Can view and manage team opportunities |
| Boss / admin | Can view all opportunities and amount summary |
| Non-owner salesperson | Amount visibility and edit permission need product confirmation |

### 6. Database Smoke Verification

| ID | Case | Command | Expected Result | Status |
|---|---|---|---|---|
| DB-001 | MySQL container health check | `docker compose ps crm-mysql` | Container is healthy and mapped to port 3307 | Executed: passed |
| DB-002 | Seed data count check | `docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 < database/verify/smoke.sql` | Outputs counts for customers, contacts, activities, opportunities, tasks, approvals | Executed: passed |
| DB-003 | Customer hierarchy check | Same as DB-002 | Results show group, water company, and plant parent-child relations | Executed: passed |
| DB-004 | Activity-contact relation check | Same as DB-002 | Activities are linked to multiple contacts through relation table | Executed: passed |

Latest execution result:

```text
customers: 6
contacts: 3
activities: 2
opportunities: 1
tasks: 1
approvals: 1
```

Observed sample chain:

```text
Longgang Water Group -> Longcheng Water -> Central City Water Plant
Activity 301 -> Xu Yaolin, Deng Haibo
Activity 302 -> Xu Long
```

### 7. Frontend Page Smoke Verification

| ID | Case | Steps | Expected Result | Status |
|---|---|---|---|---|
| FE-001 | Frontend unit tests | Run `npm test -- --run` in `crm-web` | All Vitest tests pass | Executed: passed, 3 files / 5 tests |
| FE-002 | Customer workspace load | Start frontend and open customer workspace | Customer tree and details render | Pending: browser verification needed |
| FE-003 | Customer tab switching | Switch profile, contacts, activities, opportunities, tasks, approvals | Tab data matches selected customer | Pending: browser verification needed |
| FE-004 | Opportunity board load | Open opportunity board | Stage summary and list render | Pending: browser verification needed |
| FE-005 | Opportunity stage filter | Click different stages | List count and stage match selected filter | Pending: browser verification needed |

### 8. Public Pool Test Cases

#### Happy Paths

| ID | Case | Preconditions | Steps | Expected Result | Status |
|---|---|---|---|---|---|
| POOL-001 | View public pool customer list | Public pool or unassigned customers exist | Open public pool page | Shows name, type, source, latest follow time, status, and available actions | Executable: frontend prototype |
| POOL-002 | Salesperson claims public customer | Claim API is ready and customer is in public pool | Salesperson clicks claim | Owner becomes current salesperson; status changes to normal or pending receive; pool flow record is created | Waiting for backend API |
| POOL-003 | Manager assigns public customer | Assign API is ready and current user is manager | Select customer and assign to salesperson | Owner becomes target salesperson; status follows pending receive or normal rule | Waiting for backend API |
| POOL-004 | Resigned salesperson customers become unassigned | Inheritance or resignation handling is ready | Move resigned user's customers to unassigned | Existing profile, contacts, activities, and opportunities are preserved | Waiting for backend API |
| POOL-005 | Dormant customer auto recycling | Recycling rule is ready | Customer exceeds no-follow-up threshold | Customer moves to public pool or unassigned, with recycle record | Waiting for backend rule |

#### Error / Boundary Cases

| ID | Case | Steps | Expected Result | Status |
|---|---|---|---|---|
| POOL-101 | Duplicate claim | Two salespeople claim the same customer almost simultaneously | Only one succeeds; the other receives already-claimed response | Waiting for backend API |
| POOL-102 | Personal holding limit exceeded | Salesperson claims after reaching customer limit | Claim is blocked with clear message | Waiting for backend API |
| POOL-103 | Claim non-public customer | Call claim API for normal customer | Backend rejects and customer status stays unchanged | Waiting for backend API |
| POOL-104 | Unauthorized assignment | Salesperson tries to assign customer | Returns unauthorized/forbidden; owner unchanged | Waiting for backend API |
| POOL-105 | Assign to invalid user | Manager assigns to disabled or missing user | Backend rejects with clear error | Waiting for backend API |

#### Data Validation Points

| Validation Point | Expected |
|---|---|
| `crm_customer.status` | Public pool customers should have clear public/unassigned/pending status |
| `crm_customer.owner_user_id` | Public or unassigned customers may be empty; claim or assignment sets a valid user |
| `crm_public_pool_record.customer_id` | Must reference a valid customer |
| `crm_public_pool_record` | Should record enter, claim, assign, recycle actions |
| Customer history | Moving to public pool must not delete contacts, activities, or opportunities |

#### Permission / Role Differences

| Role | Expected Permission |
|---|---|
| Salesperson | Can view and claim public pool customers according to rules |
| Sales manager | Can assign team-scope customers and view team pool records |
| Boss / admin | Can view and assign all public pool customers and configure recycle rules |
| Non-owner salesperson | Cannot directly edit ownership before claiming or applying |

### 9. Task and Approval Test Cases

#### Happy Paths

| ID | Case | Preconditions | Steps | Expected Result | Status |
|---|---|---|---|---|---|
| TASK-001 | View customer tasks | Customer has tasks | Open customer task tab | Shows title, type, assigner, executor, due time, status | Executable: frontend prototype |
| TASK-002 | Manager creates task | Task API is ready | Manager selects customer, executor, due time and saves | Task is created with pending or in-progress status | Waiting for backend API |
| TASK-003 | Salesperson completes task | Task API is ready | Salesperson submits completion result | Task becomes completed and may generate activity record | Waiting for backend API |
| TASK-004 | Save task next action | Task API and field are ready | Fill `nextAction` while creating or editing task | Task list/detail and API response show the next action | Waiting for field implementation |
| TASK-005 | Set task priority | Task API and field are ready | Select urgent, important, or normal priority | Save succeeds; UI shows selected priority | Waiting for field implementation |
| APPR-001 | View customer approvals | Customer has approval records | Open approval tab | Shows type, applicant, approver, status, reason | Executable: frontend prototype |
| APPR-002 | Submit ownership transfer approval | Approval API is ready | Salesperson submits transfer request | Pending approval record is created; ownership waits for approval or enters pending state | Waiting for backend API |
| APPR-003 | Approve request | Approval API is ready and current user is approver | Approver clicks approve | Status becomes approved and owner change record is created | Waiting for backend API |
| APPR-004 | Reject request | Approval API is ready and current user is approver | Approver enters reject reason and submits | Status becomes rejected and ownership remains unchanged | Waiting for backend API |

#### Error / Boundary Cases

| ID | Case | Steps | Expected Result | Status |
|---|---|---|---|---|
| TASK-101 | Empty task title | Create task without title | Required-field error and save blocked | Waiting for backend API |
| TASK-102 | Empty executor | Create task without executor | Executor required error | Waiting for backend API |
| TASK-103 | Due time in the past | Create task with past due time | Warn or block; product decision needed | Waiting for backend API |
| TASK-104 | Non-executor completes task | Another salesperson submits completion | Forbidden, task status unchanged | Waiting for backend API |
| TASK-105 | Empty task next action | Save task without `nextAction` | Save succeeds; UI shows empty or no next action state | Waiting for field implementation |
| TASK-106 | Invalid task priority | Send value other than urgent, important, or normal | Backend rejects with clear error | Waiting for field implementation |
| TASK-107 | Legacy priority display | Existing data contains high, medium, or low | Compatibility display or migration rule needs PM confirmation; test against final mapping | Waiting for rule confirmation |
| APPR-101 | Duplicate pending approval | Submit same approval type while one is pending | Block or report existing pending approval | Waiting for backend API |
| APPR-102 | Applicant approves own request | Applicant tries to approve own request | Block according to permission rules | Waiting for backend API |
| APPR-103 | Approve already-approved request | Approve or reject a completed request again | Backend rejects duplicate workflow transition | Waiting for backend API |

#### Data Validation Points

| Validation Point | Expected |
|---|---|
| `crm_task.customer_id` | Must reference a valid customer |
| `crm_task.executor_user_id` | Must reference a valid executor |
| `crm_task.status` | Must be pending, in progress, completed, cancelled, or overdue |
| `crm_task.next_action` | Supports empty value; non-empty value displays consistently in UI and API |
| `crm_task.priority` | Only urgent, important, and normal are allowed; legacy high/medium/low compatibility needs confirmation |
| `crm_approval_request.customer_id` | Must reference a valid customer |
| `crm_approval_request.status` | Must be pending, approved, rejected, or withdrawn |
| `crm_customer_owner_change` | Should be created after approval passes |

#### Permission / Role Differences

| Role | Expected Permission |
|---|---|
| Salesperson | Can view and complete own tasks; can submit ownership-related approvals |
| Sales manager | Can create, assign, and view team tasks; can approve team-scope requests |
| Boss / admin | Can view all tasks and approvals; can process high-level approvals |
| Non-approver | Can only view related approvals, cannot approve or reject |

### 10. Backend API Test Checklist

When backend APIs are ready, test them with the following checklist first. Spring Boot analogy:

```text
Verify Controller path mapping
Verify Service business logic
Verify Mapper returns correct data
Verify final JSON can be consumed by frontend directly
```

#### API-001: GET /api/health

| Item | Content |
|---|---|
| Request path | `GET http://localhost:8080/api/health` |
| Expected status | `200 OK` |
| Key JSON fields | `status`, `timestamp`, `service` |
| Happy-path expectation | `status` is `ok`, `service` is `crm-server`, `timestamp` exists |
| Error scenarios | Connection failure when backend is down; internal server error should not return fake `ok` |
| Current status | Executed: passed |

Latest response:

```json
{
  "status": "ok",
  "timestamp": "2026-06-22T08:15:08.099492292Z",
  "service": "crm-server"
}
```

#### API-002: GET /api/customers/tree

| Item | Content |
|---|---|
| Request path | `GET http://localhost:8080/api/customers/tree` |
| Expected status | `200 OK` |
| Key JSON fields | `id`, `customerName`, `customerType`, `status`, `children`; if WeChat summary fields are returned, verify presence, values, and empty handling |
| Happy-path expectation | Returns an array; group nodes contain water companies, water companies contain plants; empty `children` should be an empty array |
| Data validation | Should show hierarchy such as `Longgang Water Group -> Longcheng Water -> Central City Water Plant` |
| Error scenarios | Empty database returns empty array; DB error returns 5xx; unauthorized returns 401 or 403 |
| Current status | Waiting for backend API |

#### API-003: GET /api/customers/{id}

| Item | Content |
|---|---|
| Request path | `GET http://localhost:8080/api/customers/{id}` |
| Example | `GET http://localhost:8080/api/customers/3` |
| Expected status | Valid ID returns `200 OK`; missing ID returns `404 Not Found` |
| Key JSON fields | `id`, `customerName`, `customerType`, `parentCustomerId`, `customerSource`, `ownerName`, `status`, `lastFollowTime`, `nextFollowTime`, customer WeChat fields |
| Happy-path expectation | Returns one customer detail object; field names match frontend `Customer` type |
| Data validation | If `id=3` is Central City Water Plant, response should include parent ID, owner, status, latest follow time, and next follow time |
| Error scenarios | Missing ID returns 404; non-numeric ID returns 400; forbidden access returns 403; DB error returns 5xx |
| Current status | Waiting for backend API |

#### API-004: New Field JSON Checks

| Object | Field | Expected |
|---|---|---|
| Customer | Company WeChat / enterprise WeChat / customer group / official account | Customer detail API returns fields; empty value handling is consistent as `null` or empty string; UI does not break |
| Contact | Personal WeChat | Contact list/detail API returns the value; duplicate rule follows final PM decision |
| Contact | `influenceLevel` | Only final confirmed enum values are allowed; display labels need PM confirmation |
| Opportunity | `nextAction` | Opportunity API returns the field; empty value uses the agreed empty state |
| Task | `nextAction` | Task API returns the field; empty value uses the agreed empty state |
| Task | `priority` | Only urgent, important, and normal are allowed; legacy high/medium/low compatibility needs confirmation |

### 11. New Phase-One Field Focus Tests

| ID | Test Point | DTO / API Check | Database Check | UI Display Check | Status |
|---|---|---|---|---|---|
| FIELD-001 | Create customer WeChat info | Create request accepts WeChat fields and query returns them | `crm_customer` WeChat fields are saved | Customer detail shows company WeChat, enterprise WeChat, customer group, and official account | Waiting for field implementation |
| FIELD-002 | Edit customer WeChat info | Update request changes WeChat fields and query returns new values | Database updates to new values | Page refresh shows new values | Waiting for field implementation |
| FIELD-003 | Empty customer WeChat values | API accepts empty values and returns agreed empty representation | Database allows empty values | UI shows not filled or empty state | Waiting for field implementation |
| FIELD-004 | Overlong and special customer WeChat values | Overlong values are blocked; valid special characters return correctly; script content is escaped or blocked | Dangerous content is not stored | Page does not execute scripts or break layout | Waiting for field implementation |
| FIELD-005 | Create/edit contact WeChat | Contact API accepts and returns personal WeChat | `crm_contact.wechat` is saved | Contact list/detail shows WeChat | Waiting for field implementation |
| FIELD-006 | Duplicate contact WeChat | Duplicate rule follows final decision | Database constraint or service validation matches rule | UI message matches API error | Waiting for rule confirmation |
| FIELD-007 | Contact influence level | API accepts only final enum values | `crm_contact.influence_level` is saved | UI shows PM-confirmed display label | Waiting for enum confirmation |
| FIELD-008 | Opportunity next action | Opportunity API accepts and returns `nextAction` | `crm_opportunity.next_action` is saved | Opportunity list/detail shows next action | Waiting for field implementation |
| FIELD-009 | Task next action | Task API accepts and returns `nextAction` | `crm_task.next_action` is saved | Task list/detail shows next action | Waiting for field implementation |
| FIELD-010 | Priority dictionary | API accepts only urgent, important, normal | `priority` stores only legal values | UI only shows urgent, important, normal | Waiting for field implementation |
| FIELD-011 | Legacy priority compatibility | API/mapping rule for high, medium, low needs confirmation | Whether old data is migrated needs confirmation | UI mapping display needs confirmation | Waiting for rule confirmation |

### 12. Current Risks

| Risk | Description | Recommendation |
|---|---|---|
| Backend APIs are not ready | Most create, update, dedup, and permission cases cannot run yet | Backend should provide P0 read APIs first, then write APIs |
| Permission boundaries are not fully confirmed | Non-owner edit rights and amount visibility are unclear | Product or PM should confirm role-permission matrix |
| Some boundary rules need product decisions | Future activity time, lost reason, primary contact uniqueness, task due time in the past | Confirm before API implementation to reduce rework |
| New field enum and compatibility rules need confirmation | Contact influence display labels, duplicate contact WeChat rule, and legacy high/medium/low priority compatibility are not fully decided | PM should confirm before DTO, dictionary table, frontend options, and test cases are finalized |
| Frontend still uses mock data | UI display can be tested, but real API chain is not proven | Run integration tests after APIs are ready |

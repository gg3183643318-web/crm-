# CRM一期字段字典与业务规则初稿

## 一、设计结论

结合销售访谈、截图和 Excel 客户表，CRM 一期建议以以下对象为核心：

```text
客户
├─ 上下级客户关系
├─ 联系人
├─ 活动记录
├─ 销售机会
├─ 任务指派
└─ 审批 / 客户归属变更
```

这里的重点不是把销售易 CRM 的所有字段全部照搬，而是先满足你们当前销售部门的真实使用方式：

- 团队规模小，约 8 人，客户信息可以默认全员可见。
- 客户资料当前主要来自微信、表格和销售个人积累。
- Excel 里体现出明显的“集团 / 水司 / 水厂 / 岗位联系人”层级。
- 活动记录用于沉淀销售过程，不建议每条都审批。
- 客户转移、领取公海、退回公海、废弃客户、客户合并等归属或状态变化，需要主管或老板审批。

用 Java 后端类比，一期不需要把每种来源写成完全不同的 Controller，而是围绕一个 `CustomerService` 做统一客户主流程，再用来源、状态、负责人、审批记录区分不同业务场景。

## 二、Excel 反映出的客户层级

用户提供的 Excel 不是标准数据库表，而是销售手里常见的“关系网表”。

表格结构可以理解为：

```text
龙岗水务集团
├─ 龙城水务
│  ├─ 中心城水厂
│  │  ├─ 管网部部长：徐耀琳 13713917218
│  │  ├─ 生产部部长：许龙 13590146030
│  │  └─ 厂长：邓海波 13691768203
│  ├─ 獭湖水厂
│  │  └─ 厂长：张祥社 13682475169
│  └─ 猫仔岭水厂
│     └─ 厂长：杨俊生 13530273338
├─ 横岗水司
│  ├─ 荷坳水厂
│  └─ 南坑水厂
├─ 平湖水司
│  ├─ 苗坑水厂
│  └─ 鹅公岭水厂
├─ 布吉水司
│  ├─ 沙湾二厂
│  └─ 坂雪岗水厂
├─ 坪山水司
│  └─ 塘岭水厂
└─ 坑梓水司
   └─ 坑梓水厂
```

从这张表中提取到：

- 1 个集团级客户：龙岗水务集团。
- 6 个水司级客户：龙城水务、横岗水司、平湖水司、布吉水司、坪山水司、坑梓水司。
- 11 个水厂级客户。
- 23 个联系人手机号，暂未发现重复手机号。
- 主要联系人角色：管网部部长、生产部部长、厂长。

因此一期客户模型必须支持“上下级客户关系”，否则以后查客户会很乱。

## 三、客户字段

客户是系统主对象，可以是集团、水司、水厂、普通公司或其他组织。

建议表名可暂定为 `crm_customer`。

| 字段 | 是否必填 | 业务类型 | MySQL 建议 | 说明 |
|---|---:|---|---|---|
| id | 是 | 主键 | bigint | 系统生成 |
| customer_name | 是 | 文本 | varchar(200) | 客户名称，例如“龙岗水务集团”“中心城水厂” |
| customer_short_name | 否 | 文本 | varchar(100) | 客户简称，方便搜索 |
| customer_type | 是 | 字典 | varchar(30) | 集团、水司、水厂、公司、政府单位、其他 |
| parent_customer_id | 否 | 关联客户 | bigint | 上级客户，例如水厂的上级是水司 |
| unified_social_credit_code | 否 | 文本 | varchar(50) | 统一社会信用代码，强唯一查重 |
| phone | 否 | 文本 | varchar(50) | 公司电话或主要联系电话 |
| website | 否 | 文本 | varchar(200) | 公司网址，可后置 |
| industry | 否 | 字典 | varchar(50) | 行业，可先默认“水务/环保/其他” |
| province | 否 | 文本/行政区 | varchar(50) | 省 |
| city | 否 | 文本/行政区 | varchar(50) | 市 |
| district | 否 | 文本/行政区 | varchar(50) | 区/县 |
| address | 否 | 文本 | varchar(300) | 详细地址 |
| customer_level | 否 | 字典 | varchar(30) | A重点、B普通、C潜在，可等更多 Excel 后再定 |
| customer_source | 是 | 字典 | varchar(30) | Excel导入、销售自拓、外部咨询、公司分配、公海领取、离职继承 |
| owner_user_id | 否 | 用户ID | bigint | 客户主负责人，公海或待分配时可为空 |
| owner_dept_id | 否 | 部门ID | bigint | 默认全公司 |
| status | 是 | 字典 | varchar(30) | 正常、待分配、待接收、公海、流失、废弃 |
| is_public_visible | 是 | 布尔 | tinyint | 一期默认 1，全员可见 |
| last_follow_time | 否 | 时间 | datetime | 最近一次活动记录时间，系统自动维护 |
| next_follow_time | 否 | 时间 | datetime | 下次跟进时间，可由活动记录带出 |
| remark | 否 | 长文本 | text | 备注 |
| created_by | 是 | 用户ID | bigint | 创建人 |
| created_time | 是 | 时间 | datetime | 创建时间 |
| updated_by | 否 | 用户ID | bigint | 修改人 |
| updated_time | 否 | 时间 | datetime | 修改时间 |

### 客户查重规则

| 规则 | 处理方式 |
|---|---|
| 统一社会信用代码重复 | 直接拦截 |
| 同一上级客户下客户名称重复 | 强提示，默认拦截 |
| 全局客户名称高度相似 | 弹出疑似重复提示 |
| 公司电话重复 | 弹出疑似重复提示 |
| Excel 导入时名称重复 | 进入导入预览，由主管确认创建或更新 |

注意：同名水厂在不同上级客户下理论上可能存在，所以不要简单用 `customer_name` 全局唯一。更合理的是：

```text
强判断：parent_customer_id + 标准化客户名称
弱判断：全局相似客户名称
```

## 四、联系人字段

联系人是客户公司内具体的人。一个客户可以有多个联系人，一个联系人一般归属于一个客户。

建议表名可暂定为 `crm_contact`。

| 字段 | 是否必填 | 业务类型 | MySQL 建议 | 说明 |
|---|---:|---|---|---|
| id | 是 | 主键 | bigint | 系统生成 |
| customer_id | 是 | 关联客户 | bigint | 所属客户 |
| name | 是 | 文本 | varchar(50) | 姓名 |
| mobile | 否 | 文本 | varchar(30) | 手机号，建议作为强查重字段 |
| phone | 否 | 文本 | varchar(50) | 固定电话 |
| department_name | 否 | 文本 | varchar(100) | 客户内部部门，例如管网部、生产部 |
| position | 否 | 文本 | varchar(100) | 职务，例如部长、厂长 |
| contact_role | 否 | 字典 | varchar(50) | 管网部部长、生产部部长、厂长、采购负责人等 |
| gender | 否 | 字典 | varchar(10) | 男、女、未知 |
| email | 否 | 文本 | varchar(100) | 邮箱 |
| is_primary | 是 | 布尔 | tinyint | 是否主要联系人 |
| owner_user_id | 否 | 用户ID | bigint | 联系人负责人，一期可默认客户负责人 |
| status | 是 | 字典 | varchar(30) | 正常、离职、无效 |
| remark | 否 | 长文本 | text | 备注 |
| created_by | 是 | 用户ID | bigint | 创建人 |
| created_time | 是 | 时间 | datetime | 创建时间 |
| updated_by | 否 | 用户ID | bigint | 修改人 |
| updated_time | 否 | 时间 | datetime | 修改时间 |

### 联系人查重规则

| 规则 | 处理方式 |
|---|---|
| 手机号重复 | 强提示，建议默认拦截或要求主管确认 |
| 同一客户下姓名重复 | 疑似重复提示 |
| 同一客户下姓名 + 职务重复 | 强提示 |

Excel 中手机号未重复，说明“手机号查重”对你们当前数据很适用。

## 五、活动记录字段

活动记录是销售过程留痕，不建议每条都审批。

原因很简单：如果销售每打一次电话、微信沟通、拜访一次都要等领导审批，系统会很重，销售很快不愿意用。更合理的方式是：

```text
活动记录：销售直接新增
任务指派：领导安排销售去做
审批申请：只管客户归属、状态变化、合并等重要动作
```

建议表名可暂定为 `crm_activity_record`。

| 字段 | 是否必填 | 业务类型 | MySQL 建议 | 说明 |
|---|---:|---|---|---|
| id | 是 | 主键 | bigint | 系统生成 |
| title | 是 | 文本 | varchar(200) | 活动标题，例如“拜访王主任，了解改造计划” |
| customer_id | 是 | 关联客户 | bigint | 所属客户 |
| opportunity_id | 否 | 关联销售机会 | bigint | 没有明确项目时可为空 |
| task_id | 否 | 关联任务 | bigint | 如果由任务完成生成，则关联任务 |
| activity_type | 是 | 字典 | varchar(30) | 拜访、电话、微信、会议、来电、其他 |
| activity_purpose | 否 | 字典 | varchar(50) | 维护关系、搜索项目、跟进项目、方案报价、合同谈判 |
| activity_time | 是 | 时间 | datetime | 实际发生时间 |
| content | 是 | 长文本 | text | 沟通内容 |
| customer_feedback | 否 | 长文本 | text | 客户反馈 |
| follow_result | 否 | 字典 | varchar(30) | 有意向、暂缓、无需求、已推进、需再次跟进 |
| next_follow_time | 否 | 时间 | datetime | 下次跟进时间 |
| location_text | 否 | 文本 | varchar(200) | 位置，不做强制签到 |
| created_by | 是 | 用户ID | bigint | 发布人 |
| owner_dept_id | 否 | 部门ID | bigint | 默认全公司 |
| created_time | 是 | 时间 | datetime | 发布时间 |
| updated_by | 否 | 用户ID | bigint | 修改人 |
| updated_time | 否 | 时间 | datetime | 修改时间 |
| is_deleted | 是 | 布尔 | tinyint | 逻辑删除 |

活动记录和联系人建议使用中间表，因为一次拜访可能见了多个人。

建议表名：`crm_activity_contact_rel`。

| 字段 | 说明 |
|---|---|
| activity_id | 活动记录ID |
| contact_id | 联系人ID |

活动记录附件也建议单独存。

建议表名：`crm_activity_attachment`。

| 字段 | 说明 |
|---|---|
| activity_id | 活动记录ID |
| file_name | 文件名 |
| file_url | 文件地址 |
| file_type | 图片、文档、其他 |

## 六、销售机会字段

销售机会代表客户下的具体项目。

建议表名可暂定为 `crm_opportunity`。

| 字段 | 是否必填 | 业务类型 | MySQL 建议 | 说明 |
|---|---:|---|---|---|
| id | 是 | 主键 | bigint | 系统生成 |
| opportunity_name | 是 | 文本 | varchar(200) | 机会/项目名称 |
| customer_id | 是 | 关联客户 | bigint | 所属客户 |
| owner_user_id | 是 | 用户ID | bigint | 销售机会负责人 |
| amount | 否 | 金额 | decimal(12,2) | 预计销售金额 |
| expected_close_date | 否 | 日期 | date | 预计结单日期 |
| stage | 是 | 字典 | varchar(30) | 固定五阶段 |
| win_rate | 否 | 数字 | decimal(5,2) | 赢率，可由阶段自动带出 |
| forecast_amount | 否 | 金额 | decimal(12,2) | 预测金额，金额 * 赢率 |
| status | 是 | 字典 | varchar(30) | 进行中、赢单、输单 |
| opportunity_source | 否 | 字典 | varchar(30) | 客户维护产生、外部咨询、领导分配、其他 |
| project_budget | 否 | 金额 | decimal(12,2) | 客户预算，可选 |
| lose_reason | 否 | 字典 | varchar(100) | 输单原因，状态为输单时填写 |
| remark | 否 | 长文本 | text | 备注 |
| created_by | 是 | 用户ID | bigint | 创建人 |
| created_time | 是 | 时间 | datetime | 创建时间 |
| updated_by | 否 | 用户ID | bigint | 修改人 |
| updated_time | 否 | 时间 | datetime | 修改时间 |

### 固定阶段

| 阶段 | 建议赢率 | 说明 |
|---|---:|---|
| 初步接洽 10% | 10 | 已接触客户，但需求不完全明确 |
| 需求确定 | 30 | 已明确需求、预算或决策链 |
| 方案/报价 | 60 | 已提交方案或报价 |
| 谈判审核 | 80 | 进入价格、合同或客户内部审批 |
| 赢单 | 100 | 合同或订单确认 |

`输单` 不作为阶段，而作为 `status`，因为任何阶段都可能输单。

## 七、任务指派字段

任务用于老板或销售主管给销售员安排事情，例如拜访、电话跟进、补充客户资料、推进某销售机会。

建议表名可暂定为 `crm_task`。

| 字段 | 是否必填 | 业务类型 | MySQL 建议 | 说明 |
|---|---:|---|---|---|
| id | 是 | 主键 | bigint | 系统生成 |
| task_title | 是 | 文本 | varchar(200) | 任务标题 |
| task_type | 是 | 字典 | varchar(30) | 拜访任务、电话跟进、补充资料、推进机会、其他 |
| customer_id | 是 | 关联客户 | bigint | 关联客户 |
| contact_id | 否 | 关联联系人 | bigint | 关联联系人 |
| opportunity_id | 否 | 关联销售机会 | bigint | 关联机会 |
| assigner_user_id | 是 | 用户ID | bigint | 指派人，老板或主管 |
| executor_user_id | 是 | 用户ID | bigint | 执行人，销售员 |
| priority | 否 | 字典 | varchar(20) | 普通、重要、紧急 |
| due_time | 否 | 时间 | datetime | 截止时间 |
| task_content | 否 | 长文本 | text | 任务说明 |
| status | 是 | 字典 | varchar(30) | 待处理、进行中、已完成、已取消、逾期 |
| finish_content | 否 | 长文本 | text | 完成说明 |
| related_activity_id | 否 | 活动记录ID | bigint | 完成后可关联活动记录 |
| created_time | 是 | 时间 | datetime | 创建时间 |
| finished_time | 否 | 时间 | datetime | 完成时间 |

建议任务完成时，可以让销售填写完成说明，并选择“生成活动记录”。这样领导派的任务和客户历史跟进能连起来。

## 八、审批申请字段

审批只处理重要动作，不处理普通活动记录。

建议表名可暂定为 `crm_approval_request`。

| 字段 | 是否必填 | 业务类型 | MySQL 建议 | 说明 |
|---|---:|---|---|---|
| id | 是 | 主键 | bigint | 系统生成 |
| approval_type | 是 | 字典 | varchar(50) | 领取公海客户、客户转移、退回公海、废弃客户、客户合并 |
| target_type | 是 | 字典 | varchar(30) | 客户、联系人、销售机会 |
| target_id | 是 | 目标ID | bigint | 被审批对象 |
| applicant_user_id | 是 | 用户ID | bigint | 申请人 |
| approver_user_id | 否 | 用户ID | bigint | 审批人 |
| status | 是 | 字典 | varchar(30) | 待审批、已通过、已驳回、已撤回 |
| apply_reason | 否 | 长文本 | text | 申请原因 |
| approve_comment | 否 | 长文本 | text | 审批意见 |
| before_owner_user_id | 否 | 用户ID | bigint | 原负责人 |
| after_owner_user_id | 否 | 用户ID | bigint | 新负责人 |
| before_status | 否 | 字典 | varchar(30) | 原客户状态 |
| after_status | 否 | 字典 | varchar(30) | 新客户状态 |
| created_time | 是 | 时间 | datetime | 申请时间 |
| approved_time | 否 | 时间 | datetime | 审批时间 |

一期建议审批类型：

| 审批类型 | 谁提交 | 谁审批 | 结果 |
|---|---|---|---|
| 领取公海客户 | 销售员 | 主管/老板 | 客户负责人变为申请人 |
| 客户转移 | 销售员/主管 | 主管/老板 | 客户负责人变更 |
| 退回公海 | 销售员 | 主管/老板 | 客户状态变为公海 |
| 废弃客户 | 销售员 | 主管/老板 | 客户状态变为废弃 |
| 客户合并 | 销售员/主管 | 主管/老板 | 合并重复客户 |

## 九、公海池设计

示例系统里没有明显公海池，但你们可以自己设计简单版。

公海池不一定要单独做一张客户表，可以先通过客户状态体现：

```text
crm_customer.status = PUBLIC_POOL
```

但为了保留历史，建议增加公海记录表。

建议表名可暂定为 `crm_public_pool_record`。

| 字段 | 说明 |
|---|---|
| id | 主键 |
| customer_id | 客户ID |
| enter_reason | 进入原因：长期未跟进、销售退回、离职继承、主管放入 |
| enter_time | 进入时间 |
| enter_by | 操作人 |
| exit_time | 离开时间 |
| exit_to_user_id | 领取或分配给谁 |
| approval_id | 关联审批 |

客户进入公海的场景：

- 销售主动申请退回。
- 销售离职后客户待分配。
- 主管或老板手动放入。
- 长期未跟进，后续可自动回收。

客户领取规则：

```text
销售提交领取申请
  ↓
主管或老板审批
  ↓
客户负责人变为该销售
  ↓
客户状态变为正常
  ↓
生成客户归属变更记录
```

每人持有客户上限建议先做成配置项，例如：

```text
sales_customer_hold_limit = 50
```

如果团队目前客户量不大，也可以先只提示，不强制拦截。

## 十、客户归属变更记录

客户负责人变化必须留痕。

建议表名可暂定为 `crm_customer_owner_change`。

| 字段 | 说明 |
|---|---|
| id | 主键 |
| customer_id | 客户ID |
| change_type | 创建归属、主管分配、公海领取、客户转移、离职继承 |
| from_user_id | 原负责人 |
| to_user_id | 新负责人 |
| reason | 原因 |
| approval_id | 关联审批 |
| created_by | 操作人 |
| created_time | 操作时间 |

这样销售离职、客户转移、公海领取都不会丢历史。

## 十一、字典项初稿

字典建议使用通用字典表，后续页面下拉统一从字典接口获取。

建议表名：

```text
sys_dict_type
sys_dict_item
```

### 客户类型 `customer_type`

```text
集团
水司
水厂
公司
政府单位
其他
```

### 客户来源 `customer_source`

```text
Excel导入
销售自拓
外部咨询
公司分配
公海领取
离职继承
其他
```

### 客户状态 `customer_status`

```text
正常
待分配
待接收
公海
流失
废弃
```

### 联系人角色 `contact_role`

```text
管网部部长
生产部部长
厂长
总经理
采购负责人
技术负责人
运营负责人
项目负责人
其他
```

### 活动类型 `activity_type`

```text
拜访
电话
微信
会议
来电
其他
```

### 活动目的 `activity_purpose`

```text
维护关系
搜索项目
跟进项目
方案报价
合同谈判
其他
```

### 销售机会阶段 `opportunity_stage`

```text
初步接洽 10%
需求确定
方案/报价
谈判审核
赢单
```

### 销售机会状态 `opportunity_status`

```text
进行中
赢单
输单
暂停
```

### 输单原因 `lose_reason`

```text
客户预算取消
客户选择竞品
价格原因
需求变化
项目延期
关系未推进
其他
```

## 十二、权限规则

一期权限可以宽松，但关键动作要管住。

| 角色 | 查看 | 新增 | 编辑 | 审批 |
|---|---|---|---|---|
| 老板 | 全部 | 全部 | 全部 | 全部 |
| 销售主管 | 全部 | 全部 | 全部或本部门 | 客户领取、转移、退回、废弃、合并 |
| 销售员 | 全部客户可见 | 可新增客户、联系人、活动、机会 | 可编辑自己负责客户和自己创建记录 | 可提交申请 |

建议规则：

- 客户资料全员可见。
- 客户负责人明确，避免“都能看但没人管”。
- 活动记录销售可直接新增。
- 销售可申请客户领取、转移、退回公海、废弃。
- 主管/老板审批客户归属和状态变化。
- 客户删除尽量不做物理删除，只做废弃或逻辑删除。

## 十三、统一客户主流程

销售自拓、外部咨询、离职继承，本质不需要做成三套系统流程。

统一主流程：

```text
客户信息进入
  ↓
查重
  ↓
创建或更新客户
  ↓
确定客户负责人
  ↓
维护联系人
  ↓
记录活动
  ↓
有明确项目时创建销售机会
```

不同来源只通过字段和记录体现。

| 场景 | 系统体现 |
|---|---|
| 销售拜访认识客户 | 客户来源=销售自拓，负责人=创建人 |
| 公司接到外部咨询电话 | 客户来源=外部咨询，状态=待分配或直接分配给销售 |
| 销售离职客户交接 | 客户不新建，只变更负责人，生成离职继承记录 |
| Excel 导入客户 | 客户来源=Excel导入，导入时生成客户层级和联系人 |

## 十四、Excel 导入建议

针对当前这种 Excel，导入逻辑可以这样设计：

```text
A1：识别为集团客户，例如龙岗水务集团
第1行第3列以后：识别为联系人角色，例如管网部部长、生产部部长、厂长
第2行开始：
  第1列非空：识别为水司客户，并挂到集团下
  第2列非空：识别为水厂客户，并挂到当前水司下
  第3列以后：按表头角色拆联系人
```

单元格“徐耀琳13713917218”拆分为：

```text
姓名：徐耀琳
手机号：13713917218
联系人角色：管网部部长
所属客户：中心城水厂
上级客户：龙城水务
```

导入时建议先进入预览页：

| 预览项 | 说明 |
|---|---|
| 将创建多少客户 | 集团、水司、水厂分别统计 |
| 将创建多少联系人 | 例如 23 个 |
| 疑似重复客户 | 名称相似或同上级下同名 |
| 疑似重复联系人 | 手机号重复 |
| 操作选项 | 创建、更新、跳过、人工处理 |

导入动作建议只有主管或老板可执行。

## 十五、一期优先级

### 必须做

- 客户上下级关系。
- 客户新增、编辑、查重。
- 联系人新增、编辑、手机号查重。
- 活动记录。
- 销售机会固定五阶段。
- 客户公海池。
- 客户领取、转移、退回、废弃审批。
- 客户归属变更留痕。
- Excel 导入预览。

### 可以后置

- 复杂客户评分。
- 复杂行业分类。
- 产品明细、价格表、订单、合同。
- 活动记录定位签到。
- 企业微信或钉钉深度集成。
- 复杂销售业绩拆分。
- 大屏统计分析。

## 十六、后续可转数据库表

按当前设计，后续数据库表可以先按下面几张做：

```text
crm_customer
crm_contact
crm_activity_record
crm_activity_contact_rel
crm_activity_attachment
crm_opportunity
crm_task
crm_approval_request
crm_public_pool_record
crm_customer_owner_change
sys_dict_type
sys_dict_item
```

这套结构对于 Spring Boot 项目来说比较自然：

```text
Controller：接收页面请求
Service：处理查重、审批、客户归属变更、导入预览
Mapper：操作 MySQL 表
DictService：统一提供下拉选项
```

后续如果要细化接口，可以继续把这份字段字典拆成：

- 数据库建表 SQL。
- Java Entity。
- 新增/编辑 DTO。
- 列表查询条件。
- 页面原型字段。

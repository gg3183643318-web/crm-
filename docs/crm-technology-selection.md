# CRM系统技术选型与关系图谱

## 一、推荐结论

CRM 一期建议采用：

```text
Vue 3 前端
  +
Spring Boot 单体后端
  +
MySQL 主数据库
```

不要一开始上 Spring Cloud 微服务。你们当前是销售部门内部使用，约 8 人规模，核心功能是客户、联系人、活动记录、销售机会、公海池、任务和审批。这个业务量用 Spring Boot 单体服务更适合，开发、部署、调试、维护都简单。

推荐技术栈：

| 层级 | 推荐技术 | 说明 |
|---|---|---|
| 前端框架 | Vue 3 | 适合后台管理系统 |
| 前端语言 | TypeScript | 比纯 JavaScript 更容易维护字段和接口 |
| 构建工具 | Vite | 前端开发启动快、打包简单 |
| UI 组件 | Element Plus | Vue 3 后台系统常用组件库 |
| 后端语言 | Java 21 LTS | 稳定、生态成熟；如果团队准备追新，可评估 Java 25 LTS |
| 后端框架 | Spring Boot 4.1.x | 当前新项目推荐方向，后续支持周期更长 |
| Web 接口 | Spring Web MVC | Controller / Service / Mapper 模式清晰 |
| 参数校验 | Spring Validation | 新增、编辑表单字段校验 |
| 持久层 | MyBatis Spring Boot Starter 4.x | 适合你熟悉的 Mapper 思路；MyBatis-Plus 需确认 Spring Boot 4 适配 |
| 数据库 | MySQL 8.4 LTS | 存客户、联系人、活动、机会、审批 |
| 权限认证 | Spring Security | 与 Spring Boot 4 生态匹配；若改用 Boot 3.5 可评估 Sa-Token |
| 接口文档 | Knife4j / OpenAPI | 方便前后端联调 |
| 文件存储 | 本地磁盘目录 | 一期存附件、图片；后续可换 MinIO |
| 缓存 | Redis 可后置 | 一期不是刚需 |
| 部署 | Nginx + Spring Boot Jar + MySQL | 一台服务器即可部署 |

### Spring Boot 4.1 和 3.5 怎么选

截至 2026-06-22，Spring Boot 4.1 已经发布，官方文档显示 Spring Boot 4.1.0 至少需要 Java 17，并兼容到 Java 26。MyBatis 官方也已经提供面向 Spring Boot 4 的 MyBatis-Spring-Boot-Starter 4.x。

所以新项目建议优先选：

```text
推荐落地：Java 21 + Spring Boot 4.1.x + MyBatis Spring Boot Starter 4.x
```

但如果后面你们明确要使用某些第三方库，例如 MyBatis-Plus、Sa-Token、Knife4j，并且它们在项目开始时对 Spring Boot 4 适配不稳定，可以短期退回：

```text
兼容兜底：Java 21 + Spring Boot 3.5.x
```

你可以理解为：Spring Boot 4.1 是“长期新项目路线”，Spring Boot 3.5 是“兼容兜底路线”。如果没有明确兼容阻碍，建议直接从 Spring Boot 4.1 开始。

## 二、为什么不先上 Spring Cloud

你熟悉 Nacos、OpenFeign、Gateway 这些 Spring Cloud 组件，但这套 CRM 一期不适合一开始就拆微服务。

如果用 Spring Cloud，可能会变成：

```text
crm-customer-service
crm-contact-service
crm-opportunity-service
crm-approval-service
crm-auth-service
gateway
nacos
openfeign
```

看起来很完整，但实际会带来：

- 服务拆分边界还没稳定，容易拆错。
- 本来一个接口调用 MySQL，现在变成多个服务互相 HTTP 调用。
- 部署复杂，需要维护注册中心、网关、多个服务进程。
- 8 人销售团队的业务量不需要这种复杂度。

一期更合适：

```text
crm-api 一个 Spring Boot 服务
├─ customer 模块
├─ contact 模块
├─ activity 模块
├─ opportunity 模块
├─ task 模块
├─ approval 模块
└─ system 模块
```

等以后用户变多、业务复杂后，再按模块拆成微服务也来得及。

## 三、系统部署关系图

```mermaid
flowchart LR
    U["销售员 / 销售主管 / 老板<br/>浏览器访问"] --> N["Nginx"]
    N --> FE["Vue 3 前端静态页面"]
    N -->|/api 转发| BE["Spring Boot CRM 后端"]
    BE --> DB[("MySQL 8.4<br/>业务数据库")]
    BE --> FS["本地文件目录<br/>图片 / 附件"]
    BE -. 二期可加 .-> R[("Redis<br/>缓存 / Token / 提醒")]
```

部署时可以理解为：

```text
Nginx 负责接收浏览器请求
Vue 负责页面展示
Spring Boot 负责业务逻辑
MySQL 负责保存数据
文件目录负责保存附件
```

## 四、HTTP 请求调用链

以“新增客户”为例：

```mermaid
sequenceDiagram
    participant Browser as 浏览器页面
    participant Vue as Vue 客户表单
    participant Nginx as Nginx
    participant Controller as CustomerController
    participant Service as CustomerService
    participant Mapper as CustomerMapper
    participant DB as MySQL

    Browser->>Vue: 点击保存客户
    Vue->>Nginx: POST /api/customers
    Nginx->>Controller: 转发请求
    Controller->>Service: createCustomer(dto)
    Service->>Service: 参数校验 / 查重 / 设置负责人
    Service->>Mapper: insert(customer)
    Mapper->>DB: INSERT INTO crm_customer
    DB-->>Mapper: 返回主键ID
    Mapper-->>Service: 保存成功
    Service-->>Controller: 返回客户详情
    Controller-->>Vue: JSON 响应
    Vue-->>Browser: 提示保存成功
```

这和你熟悉的 Spring Boot 分层基本一致：

```text
Controller：接收 HTTP 请求
Service：处理业务逻辑
Mapper：操作数据库
MySQL：保存数据
```

## 五、后端模块关系图

```mermaid
flowchart TB
    AUTH["认证与权限模块<br/>登录 / 角色 / 菜单 / 按钮权限"]
    SYS["系统基础模块<br/>用户 / 部门 / 字典 / 文件"]
    CUST["客户模块<br/>客户 / 上下级客户 / 查重"]
    CONT["联系人模块<br/>联系人 / 手机号查重 / 角色"]
    ACT["活动记录模块<br/>拜访 / 电话 / 微信 / 会议"]
    OPP["销售机会模块<br/>五阶段 / 赢单 / 输单"]
    TASK["任务模块<br/>主管指派 / 销售完成"]
    APP["审批模块<br/>领取 / 转移 / 退回 / 废弃 / 合并"]
    POOL["公海池模块<br/>待分配 / 领取 / 回收"]

    AUTH --> SYS
    SYS --> CUST
    CUST --> CONT
    CUST --> ACT
    CUST --> OPP
    CUST --> TASK
    CUST --> APP
    CUST --> POOL
    TASK --> ACT
    APP --> POOL
    APP --> CUST
```

模块说明：

- `系统基础模块`：先把用户、角色、部门、字典、附件做好。
- `客户模块`：系统核心，其他业务基本都围绕客户展开。
- `联系人模块`：一个客户多个联系人。
- `活动记录模块`：销售跟进留痕。
- `销售机会模块`：客户产生具体项目后再创建。
- `任务模块`：老板/主管安排销售跟进。
- `审批模块`：只处理客户归属和状态变化。
- `公海池模块`：管理暂时没有负责人的客户。

## 六、CRM 业务对象关系图

```mermaid
erDiagram
    SYS_USER ||--o{ CRM_CUSTOMER : "负责"
    SYS_USER ||--o{ CRM_ACTIVITY_RECORD : "创建"
    SYS_USER ||--o{ CRM_TASK : "执行"
    SYS_USER ||--o{ CRM_APPROVAL_REQUEST : "申请"

    CRM_CUSTOMER ||--o{ CRM_CUSTOMER : "上级-下级"
    CRM_CUSTOMER ||--o{ CRM_CONTACT : "拥有联系人"
    CRM_CUSTOMER ||--o{ CRM_ACTIVITY_RECORD : "产生跟进记录"
    CRM_CUSTOMER ||--o{ CRM_OPPORTUNITY : "产生销售机会"
    CRM_CUSTOMER ||--o{ CRM_TASK : "关联任务"
    CRM_CUSTOMER ||--o{ CRM_PUBLIC_POOL_RECORD : "进入/离开公海"
    CRM_CUSTOMER ||--o{ CRM_CUSTOMER_OWNER_CHANGE : "归属变更"

    CRM_CONTACT ||--o{ CRM_ACTIVITY_CONTACT_REL : "参与活动"
    CRM_ACTIVITY_RECORD ||--o{ CRM_ACTIVITY_CONTACT_REL : "关联联系人"
    CRM_ACTIVITY_RECORD ||--o{ CRM_ACTIVITY_ATTACHMENT : "附件"

    CRM_OPPORTUNITY ||--o{ CRM_ACTIVITY_RECORD : "机会跟进"
    CRM_TASK ||--o| CRM_ACTIVITY_RECORD : "完成后生成"
    CRM_APPROVAL_REQUEST ||--o| CRM_CUSTOMER_OWNER_CHANGE : "审批通过生成"
```

如果用数据库理解，核心就是这些表：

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
sys_user
sys_role
sys_dept
sys_dict_type
sys_dict_item
```

## 七、客户层级关系图

根据 Excel，客户不是平铺列表，而是层级关系。

```mermaid
flowchart TB
    A["龙岗水务集团<br/>集团级客户"]
    B1["龙城水务<br/>水司级客户"]
    B2["横岗水司<br/>水司级客户"]
    B3["平湖水司<br/>水司级客户"]
    B4["布吉水司<br/>水司级客户"]
    C1["中心城水厂<br/>水厂级客户"]
    C2["獭湖水厂<br/>水厂级客户"]
    C3["荷坳水厂<br/>水厂级客户"]
    C4["苗坑水厂<br/>水厂级客户"]
    P1["徐耀琳<br/>管网部部长"]
    P2["许龙<br/>生产部部长"]
    P3["邓海波<br/>厂长"]

    A --> B1
    A --> B2
    A --> B3
    A --> B4
    B1 --> C1
    B1 --> C2
    B2 --> C3
    B3 --> C4
    C1 --> P1
    C1 --> P2
    C1 --> P3
```

数据库上就是：

```text
crm_customer.parent_customer_id
```

例如：

```text
龙岗水务集团 parent_customer_id = null
龙城水务 parent_customer_id = 龙岗水务集团.id
中心城水厂 parent_customer_id = 龙城水务.id
```

## 八、客户生命周期图谱

```mermaid
stateDiagram-v2
    [*] --> 待分配: 外部咨询 / Excel导入 / 离职客户
    [*] --> 正常: 销售自拓创建
    待分配 --> 正常: 主管分配
    公海 --> 正常: 销售申请领取并审批通过
    正常 --> 公海: 销售申请退回 / 长期未跟进
    正常 --> 待分配: 销售离职
    正常 --> 流失: 长期无合作或明确无需求
    正常 --> 废弃: 重复/无效客户审批通过
    流失 --> 正常: 重新激活
    废弃 --> [*]
```

客户来源不同，不需要做三套流程，只需要字段体现：

```text
customer_source：销售自拓 / 外部咨询 / Excel导入 / 公海领取 / 离职继承
status：正常 / 待分配 / 待接收 / 公海 / 流失 / 废弃
owner_user_id：当前负责人
```

## 九、销售机会阶段图谱

```mermaid
stateDiagram-v2
    [*] --> 初步接洽10
    初步接洽10 --> 需求确定
    需求确定 --> 方案报价
    方案报价 --> 谈判审核
    谈判审核 --> 赢单

    初步接洽10 --> 输单
    需求确定 --> 输单
    方案报价 --> 输单
    谈判审核 --> 输单
```

说明：

- 阶段固定 5 个。
- `赢单` 是最后阶段。
- `输单` 不作为阶段，而作为状态，因为任何阶段都可能输单。

## 十、审批与任务关系图谱

```mermaid
flowchart LR
    Boss["老板 / 销售主管"] -->|创建任务| Task["任务"]
    Task -->|指派| Sales["销售员"]
    Sales -->|完成说明| Activity["活动记录"]
    Activity --> Customer["客户详情时间线"]

    Sales -->|提交申请| Approval["审批申请"]
    Approval --> Boss
    Boss -->|通过| Change["客户归属/状态变更"]
    Change --> Customer
```

活动记录不用每条审批，审批只管重要动作：

- 领取公海客户。
- 客户转移。
- 退回公海。
- 废弃客户。
- 客户合并。

## 十一、权限关系图谱

```mermaid
flowchart TB
    Boss["老板"]
    Manager["销售主管"]
    Sales["销售员"]
    Customer["客户资料<br/>全员可见"]
    EditOwn["编辑自己负责客户"]
    Approval["审批客户归属/状态"]
    Activity["新增活动记录"]
    Task["指派任务"]

    Boss --> Customer
    Boss --> Approval
    Boss --> Task
    Boss --> EditOwn

    Manager --> Customer
    Manager --> Approval
    Manager --> Task
    Manager --> EditOwn

    Sales --> Customer
    Sales --> EditOwn
    Sales --> Activity
    Sales -->|提交申请| Approval
```

一期权限建议：

| 角色 | 查看 | 新增 | 编辑 | 审批 |
|---|---|---|---|---|
| 老板 | 全部 | 全部 | 全部 | 全部 |
| 销售主管 | 全部 | 全部 | 全部或本部门 | 领取、转移、退回、废弃、合并 |
| 销售员 | 全部客户可见 | 客户、联系人、活动、机会 | 自己负责客户和自己创建记录 | 提交申请 |

## 十二、推荐项目结构

后端项目结构：

```text
crm-server
├─ src/main/java/com/company/crm
│  ├─ common
│  │  ├─ config
│  │  ├─ exception
│  │  ├─ response
│  │  └─ utils
│  ├─ system
│  │  ├─ user
│  │  ├─ role
│  │  ├─ dept
│  │  └─ dict
│  ├─ customer
│  ├─ contact
│  ├─ activity
│  ├─ opportunity
│  ├─ task
│  ├─ approval
│  └─ publicpool
└─ src/main/resources
   ├─ mapper
   └─ application.yml
```

前端项目结构：

```text
crm-web
├─ src
│  ├─ api
│  ├─ router
│  ├─ stores
│  ├─ views
│  │  ├─ customer
│  │  ├─ contact
│  │  ├─ activity
│  │  ├─ opportunity
│  │  ├─ task
│  │  └─ approval
│  ├─ components
│  └─ utils
└─ vite.config.ts
```

## 十三、一期不建议引入的技术

| 技术 | 一期不建议原因 |
|---|---|
| Spring Cloud / Nacos / OpenFeign / Gateway | 业务规模小，拆服务成本大 |
| Kafka / RabbitMQ | 暂无高并发异步消息场景 |
| Elasticsearch | 客户量不大，MySQL 模糊搜索先够用 |
| Kubernetes | 部署复杂，一台服务器先够 |
| 分布式事务 | 单体服务不需要 |
| 钉钉定位签到深度集成 | 会增加销售录入负担，后置 |
| 复杂 BI 大屏 | 一期先把数据录准 |

## 十四、二期可升级方向

后续如果系统使用稳定，可以逐步升级：

- Redis：缓存字典、登录 Token、提醒消息。
- MinIO：统一保存附件和图片。
- 消息队列：处理通知、导入任务、异步统计。
- Elasticsearch：客户和活动记录全文检索。
- Spring Cloud：当模块和团队规模扩大后再拆微服务。
- 钉钉/企业微信：做消息提醒或组织同步。

## 十五、参考资料

- Spring Boot 官方系统要求：<https://docs.spring.io/spring-boot/system-requirements.html>
- Spring Boot 4.1.0 发布说明：<https://spring.io/blog/2026/06/10/spring-boot-4>
- MyBatis Spring Boot Starter 官方文档：<https://mybatis.org/spring-boot-starter/mybatis-spring-boot-autoconfigure/>
- Oracle Java 下载页：<https://www.oracle.com/java/technologies/downloads/>
- Vite 7 Node.js 支持说明：<https://vite.dev/blog/announcing-vite7>
- Element Plus 官方文档：<https://element-plus.org/>
- MySQL 官方文档：<https://dev.mysql.com/doc/>

# Backend PM Progress / 后端详细进度

## 基本信息

- 最后更新时间：2026-06-23 16:58 CST
- 负责范围：Spring Boot 后端、接口 Controller/Service/Mapper、DTO、统一响应、测试、Docker Maven 验证、运行容器验证。
- 不负责范围：前端页面开发、MySQL schema/seed 修改、QA 用例执行、生产部署决策。
- 当前运行方式：本机 Java/Maven 不可用，后端使用 Docker Maven 构建测试，运行容器为 `crm-server-dev`，本机端口 `8080`。
- 本轮任务：修复 BUG-CRM-004，`GET /api/contacts` 的 `customerId` / `keyword` 查询参数未过滤。

## 当前整体状态

后端已从最小健康检查推进到客户工作台主要只读接口、客户查重、活动新增、公海池只读列表、联系人一级模块和客户/组织分类字段。当前核心读取链路已基本稳定，主要形态类似 Java 后端常见分层：

```text
Controller -> Service -> Repository/Mapper -> MySQL
          -> ApiResponse<T> / GlobalExceptionHandler
```

当前客户树、客户详情、联系人、活动、机会、任务、审批、公海池列表、联系人全局列表均已经有 MySQL 读取路径。活动记录新增是目前已交付的唯一业务写接口。BUG-CRM-004 已修复，联系人全局列表的 `customerId` 和 `keyword` 查询参数已进入 Controller -> Service -> Repository/Mapper -> MySQL 链路。

## 已完成阶段

### 1. 后端基础骨架

- 创建 `crm-server` Spring Boot 项目骨架。
- 新增 `CrmApplication`。
- 新增 `GET /api/health`。
- 新增 Dockerfile 和 Docker Maven 构建运行路径。
- 新增后端 README 运行说明。
- 处理本机无 Java/Maven 的环境限制，改用 Docker Maven。

### 2. 统一响应与异常处理

- 新增 `ApiResponse<T>`，统一返回 `code/message/data`。
- 新增全局异常处理。
- 客户不存在返回统一 404 JSON，例如 `{"code":404,"message":"客户不存在: 999","data":null}`。
- 后续接口均保持该响应结构。

### 3. 客户工作台只读接口

已交付接口：

- `GET /api/customers/tree`
- `GET /api/customers/{id}`
- `GET /api/customers/{id}/contacts`
- `GET /api/customers/{id}/activities`
- `GET /api/customers/{id}/opportunities`
- `GET /api/customers/{id}/tasks`
- `GET /api/customers/{id}/approvals`

这些接口最初用 Demo Repository 打通 Controller/Service 链路，之后按小步方式逐个替换为 `CustomerMapper + MySQL`：

- 第五阶段 A：客户树、客户详情。
- 第五阶段 B：联系人。
- 第五阶段 C：机会。
- 第五阶段 D：活动。
- 第五阶段 E：任务。
- 第五阶段 F：审批。

### 4. 字段范围同步

- 客户 DTO 支持 `wechat`。
- 联系人 DTO 支持 `wechat`、`influenceLevel`。
- 机会 DTO 支持 `nextAction`。
- 任务 DTO 支持 `nextAction`、`priority`。
- `priority` 使用统一字典：`紧急 / 重要 / 普通`。

### 5. MySQL 编码兼容清理

- 早期因数据库中文编码风险，`CustomerMapper` 曾有临时 mojibake 解码逻辑。
- 数据库编码修复后，已删除 `decodeMojibake`、`toOriginalBytes`、`toWindows1252Byte` 等临时代码。
- Mapper 现在直接使用 MySQL 返回的正常 UTF-8 字段。
- 后续不应再在 Service/Mapper 层偷偷修字符串，除非数据库再次出现明确编码问题。

### 6. 客户查重只读接口

- 已交付 `POST /api/customers/duplicate-check`。
- Request 支持 `customerId/customerName/parentCustomerId/parentCustomerName/contactMobile/mobile/unifiedSocialCreditCode/customerShortName`。
- Response 包含 `hasStrongDuplicate/hasWeakDuplicate/matches[]`。
- 强重复规则：客户名称 + 上级客户、联系人手机号、统一社会信用代码。
- 弱重复规则：客户简称模糊匹配。
- 缺关键字段时返回可读 ERROR 提示，不返回 500。
- `customerId` 用于编辑场景排除自身。
- 当前统一社会信用代码 seed 非空样例为 0，正向信用代码命中样例不足；后端未修改 seed。

### 7. 活动记录新增写接口

- 已交付 `POST /api/customers/{customerId}/activities`。
- 采用应用侧 `IdGenerator` 生成 `Long` ID，显式写入 `crm_activity_record.id`。
- 未使用 `MAX(id)+1`，未改数据库 `AUTO_INCREMENT`，未改 schema/seed。
- `CustomerService.createActivityRecord(...)` 使用事务包住活动主表 insert 和联系人关联表 insert。
- 校验客户存在、活动类型、活动时间、标题/内容、联系人归属、机会归属、创建人存在。
- `creatorId` 未传时临时默认 seed 用户 `1`，后续接登录后应改为当前认证用户。

### 8. 公海池只读列表

- 已交付 `GET /api/public-pool/customers`。
- 返回 `customerId/customerName/customerType/customerSource/ownerName/status/lastFollowTime/enterReason/enterTime/enterByName/approvalId/approvalStatus`。
- 按 MySQL 查询当前公海客户和未退出公海记录。
- 当前只读，不做领取、分配、回收或审批流写操作。
- 暂不分页。

### 9. 联系人一级模块与客户/组织分类

- 已交付 `GET /api/contacts`。
- 返回字段包括 `contactId/name/mobile/wechat/title/role/influenceLevel/isPrimary/customerId/customerName/customerType/ownerName/latestActivityTime/latestActivityTitle`。
- BUG-CRM-004 已修复：`customerId` 按 `ct.customer_id` 过滤，`keyword` 按联系人姓名、手机号、微信、职务和客户名称过滤。
- 客户树/详情 DTO 已补 `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime`。
- `nodeType` 取值：`CUSTOMER / ORGANIZATION`。
- 真实客户规则按 PM 最新口径：只有直接业务互动证据才算真实客户，包括联系人、活动、机会、任务、审批、公海记录之一。
- `ownerUserId/ownerName`、负责人维护记录、客户类型 `水厂/公司` 不能单独作为真实客户依据。
- 当前 MySQL seed 中 `龙岗水务集团` 因活动/机会、`龙城水务` 因机会仍是 `CUSTOMER`；这是 seed 事实，不是 owner 导致。

### 10. BUG-CRM-004 联系人查询参数过滤

- 缺陷现象：`GET /api/contacts?customerId=3` 和 `GET /api/contacts?keyword=徐耀琳` 返回全量联系人。
- 根因：`ContactController.list()` 未接收查询参数，`ContactService`、`ContactRepository`、`ContactMapper` 也都是无参 `findContacts()`，请求参数没有进入查询链路。
- 修复范围：只修改 `GET /api/contacts` 读取链路，不做联系人新增写接口、不做权限、不做分页。
- 实现方式：Controller 接收可选 `customerId` / `keyword`；Service 透传；Demo Repository 在内存中过滤；MySQL Mapper 使用参数化 SQL 追加可选 `WHERE` 条件。
- SQL 过滤：`customerId` 对应 `ct.customer_id`；`keyword` 匹配 `ct.name`、`ct.mobile`、`ct.wechat`、`ct.position`、`c.customer_name`。
- 测试覆盖：默认 `ContactControllerTest` 覆盖 `customerId` 和 `keyword`；显式 MySQL `CustomerMysqlIntegrationTest` 覆盖真实 seed 的客户 3 和徐耀琳过滤。

## 当前接口清单

- `GET /api/health`
- `GET /api/customers/tree`
- `GET /api/customers/{id}`
- `GET /api/customers/{id}/contacts`
- `GET /api/customers/{id}/activities`
- `GET /api/customers/{id}/opportunities`
- `GET /api/customers/{id}/tasks`
- `GET /api/customers/{id}/approvals`
- `POST /api/customers/duplicate-check`
- `POST /api/customers/{customerId}/activities`
- `GET /api/public-pool/customers`
- `GET /api/contacts`

## 未完成事项

- 联系人新增、编辑、删除。
- 客户新增、编辑、导入、删除。
- 公海领取、分配、回收等写操作。
- 机会阶段推进写操作。
- 任务创建、审批处理等写操作。
- 登录认证、权限、角色差异和当前用户上下文。
- 全局联系人、公海池等列表分页和复杂筛选。
- 生产环境配置、部署脚本、网关/域名策略。

## 风险与问题

### 风险 1：本机 Java/Maven 不可用

- 问题：无法直接在宿主机运行 `java`、`mvn`。
- 可选方案：安装本机 JDK/Maven；继续使用 Docker Maven。
- 推荐方案：当前继续使用 Docker Maven，等需要 IDE 深度调试时再安装本机环境。
- 不决策影响：不阻塞当前开发，但本机调试体验受限。

### 风险 2：临时 creatorId 策略

- 问题：活动新增在未传 `creatorId` 时临时默认 seed 用户 `1`。
- 可选方案：继续临时默认；强制前端传 `creatorId`；接入认证后从登录态取用户。
- 推荐方案：一期认证前保留临时默认并在联调说明中标注；认证完成后改为登录用户。
- 不决策影响：活动创建人不具备真实权限语义。

### 风险 3：客户 3 审批为空

- 问题：MySQL 审批 seed 主要在客户 `5/6/8`，客户 `3` 审批为空。
- 可选方案：按 seed 事实返回空数组；或由数据库线程调整 seed。
- 推荐方案：后端不改 seed，前端/QA 若验证审批数据可使用客户 `5/6/8`。
- 不决策影响：默认客户 3 的审批 tab 会展示空态。

### 风险 4：信用代码查重样例不足

- 问题：当前 seed 中统一社会信用代码非空样例为 0。
- 可选方案：保持现状并记录；或由数据库线程补 seed 样例。
- 推荐方案：后端不改 seed，等数据库/PM 决定是否补样例。
- 不决策影响：信用代码查重链路可用，但缺少正向 seed 演示数据。

### 风险 5：列表接口暂未分页

- 问题：`GET /api/contacts` 和 `GET /api/public-pool/customers` 当前先返回列表。
- 可选方案：一期保持简单列表；或下一阶段统一加分页参数和响应结构。
- 推荐方案：数据量上来前保持简单，正式联调前由 PM 决定分页合同。
- 不决策影响：数据量增大时接口和前端性能会受影响。

## 需要用户或 PM 决策

- 下一阶段后端优先级：联系人写接口、客户写接口、公海写操作、权限接入，先做哪一个。
- 一期是否必须包含登录认证和角色权限差异。
- `GET /api/contacts`、`GET /api/public-pool/customers` 是否一期必须分页。
- 活动新增的临时 `creatorId=1` 是否允许持续到认证模块完成。
- 是否需要数据库线程补统一社会信用代码查重 seed 正向样例。

## 最近验证结果

以下为 BUG-CRM-004 修复后的验证记录。

- 红灯复现：新增 `ContactControllerTest.contactsFilterByCustomerId` / `contactsFilterByKeyword` 后，旧实现仍返回全量 Demo 联系人，2 个测试失败，确认缺陷可复现。
- 默认聚焦测试：`ContactControllerTest` 3 个测试，0 失败。
- MySQL 聚焦测试：`CustomerMysqlIntegrationTest#contactsListFiltersByCustomerIdFromMysql` 和 `#contactsListFiltersByKeywordFromMysql` 2 个测试，0 失败。
- 默认 Docker Maven `mvn test`：61 个测试，0 失败，26 个 MySQL 集成测试默认跳过。
- 显式 MySQL `CustomerMysqlIntegrationTest`：26 个测试，0 失败。
- Docker Maven `mvn package`：通过，61 个测试，0 失败，26 个默认跳过，jar 重新生成成功。
- Docker 镜像：`crm-server:dev` 重建成功。
- Docker 容器：`crm-server-dev` 重启成功，监听本机 `8080`。
- `curl /api/health`：返回 `status=ok`。
- `curl /api/contacts`：返回 7 条 MySQL 联系人，基础列表未退化。
- `curl /api/contacts?customerId=3`：返回 3 条客户 3 联系人，均为 `中心城水厂`。
- `curl --get --data-urlencode keyword=徐耀琳 /api/contacts`：返回 1 条联系人，`contactId=101`，`wechat=xyl-water`。

## 对 PM 的管理建议

- 把后端当前状态视为“核心读链路已通，开始进入联调与小步写接口扩展”。
- 下一阶段不要一次性铺开所有写接口；继续按 Controller -> Service -> Mapper -> MySQL 一条链路一条链路交付。
- 涉及权限、当前用户、分页响应结构、客户/联系人创建规则时，先由 PM 固定接口合同再开发。
- 后端详细原始流水仍保留在 `docs/crm-backend-progress.md`；本文件用于 PM 快速掌握阶段状态。

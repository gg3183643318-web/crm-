# CRM Backend Progress / CRM 后端进度

Last updated / 更新时间: 2026-06-23 14:44 CST

Maintenance rule / 维护规则:

- 中文：每完成一个后端任务后，先更新本文档，再继续下一项或回复项目经理。
- English: After each backend task is completed, update this document before moving on or replying to the project manager.

---

## 中文版

### 当前目标

后端当前是项目主风险。第一阶段已经打通最小 Spring Boot 健康检查链路。

第二阶段已在健康检查基础上交付第一批客户只读接口。

第三阶段已在客户详情下交付三个只读子资源接口。

第四阶段已在客户详情下交付任务和审批两个只读子资源接口，补齐客户工作台剩余详情页数据。

第五阶段 A 已完成：已准备 `Mapper + MySQL` 最小读取链路，只先替换客户树和客户详情的数据源。

第五阶段 B 已完成：只把客户详情下的联系人接口从内存 Demo Repository 切到 `Mapper + MySQL`。

第五阶段 C 已完成：只把客户详情下的销售机会接口从内存 Demo Repository 切到 `Mapper + MySQL`。

第五阶段 D 已完成：只把客户详情下的活动记录接口从内存 Demo Repository 切到 `Mapper + MySQL`，继续保持任务、审批子资源不变。

第五阶段 E 已完成：只把客户详情下的任务接口从内存 Demo Repository 切到 `Mapper + MySQL`，审批子资源继续保持内存 Demo Repository。

第五阶段 F 已完成：只把客户详情下的审批接口从内存 Demo Repository 切到 `Mapper + MySQL`。

当前小范围清理任务已完成：已移除 `CustomerMapper` 中旧的临时中文 mojibake 兼容解码逻辑，恢复正常 `Mapper -> DTO` 字符串映射：

当前客户查重只读接口阶段已完成：新增 `POST /api/customers/duplicate-check`，只做查重读取和输入提示，不做客户创建、导入、编辑等写入接口，不改数据库 seed：

当前活动记录新增写接口阶段已完成：新增 `POST /api/customers/{customerId}/activities`，采用后端应用侧 `IdGenerator` 生成 `Long` ID，显式写入 `crm_activity_record.id`；本轮未改 schema、未改 seed、未使用 `MAX(id)+1`、未改为数据库 `AUTO_INCREMENT`，也未扩展到客户新增/编辑/导入、附件上传或登录权限。路径 `customerId` 为准；`creatorId` 未传时临时默认 seed 用户 `1`，后续接入认证后应改为登录用户。

当前客户公海池只读列表阶段已完成：新增 `GET /api/public-pool/customers`，只从 MySQL 读取当前公海客户列表，不做领取、分配、回收等会修改客户归属或审批流的写接口。本轮先不分页，按数据库文档查询 `crm_customer.status='公海'` 且最新未退出的 `crm_public_pool_record.exit_time IS NULL`。

当前联系人一级模块与客户/组织节点分类阶段已完成：新增 `GET /api/contacts` 只读接口，并给客户树/客户详情 DTO 补 `nodeType`、`isRealCustomer`、`contactCount`、`hasBusinessActivity`、`latestActivityTime`。本轮只做读取，不做联系人新增写接口，不改 schema、正式 seed 或当前数据库数据。类比 Java 分层：已补 `ContactController -> Service -> Mapper -> MySQL` 的全局联系人查询，并小步扩展客户 DTO。

```text
crm-server
  ↓
CrmApplication
  ↓
ApiResponse<T> / 全局异常处理
  ↓
CustomerController / CustomerService
  ↓
CustomerReadRepository
  ↓
CustomerMapper / MySQL 或 Demo Repository
  ↓
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/opportunities
GET /api/customers/{id}/activities
GET /api/customers/{id}/tasks
GET /api/customers/{id}/approvals
GET /api/contacts
POST /api/customers/duplicate-check
POST /api/customers/{customerId}/activities
GET /api/public-pool/customers
  ↓
客户树/客户详情/联系人/机会/活动/任务/审批/客户查重/活动新增/公海池列表/联系人一级模块测试 + MySQL curl 验证
  ↓
Docker / Maven 验证命令
```

本轮只清理 `CustomerMapper` 临时解码代码并做回归验证，未改 Controller 路径、`ApiResponse<T>`、DTO 字段名、404 结构，也未改数据库 seed。数据库中文编码修复和自动初始化防回退已完成，Mapper 已直接使用 MySQL 返回的正常 UTF-8 字段；回归验证确认客户详情、联系人、机会、活动、任务、审批中的中文字段仍正常，审批 `target_type='客户'` 查询仍正常。

本轮客户查重范围限制：只实现 Controller/Service/Mapper/DTO/测试，复用统一 `ApiResponse<T>`；强重复包括客户名称 + 上级客户、联系人手机号、统一社会信用代码，弱重复包括客户简称模糊匹配；缺少关键字段时返回可读 `ERROR` match 提示，不返回 500。当前 seed 统一社会信用代码非空样例为 0，本轮已记录为 seed 样例缺口，未临时改 seed。

本轮活动新增范围限制：只实现 `ActivityController/CustomerController -> CustomerService(@Transactional) -> IdGenerator -> CustomerMapper.insertActivity + insertActivityContacts -> MySQL` 这一条写链路；主表和联系人关联表必须在一个事务里提交或回滚。校验包括客户存在、活动类型启用、活动时间必填、标题或内容至少一个非空、联系人必须属于当前客户、机会必须属于当前客户、传入创建人必须存在。

活动新增实现说明：新增 `ActivityRecordCreateRequest`、`ActivityRecordInsertCommand`、`ActivityRecordRepository`、`MysqlActivityRecordRepository`、`DemoActivityRecordRepository`、`IdGenerator` / `TimestampIdGenerator` 和 `BadRequestException`。`CustomerService.createActivityRecord(...)` 负责业务校验和事务边界，`CustomerMapper` 负责显式 insert 主表和联系人关联表；写入后重新查询 `ActivityRecordDto` 返回，保持 POST 与 GET 的响应字段一致。为避免 MySQL `DATETIME` 被 JDBC/容器时区转换，Mapper 按 `yyyy-MM-dd HH:mm:ss` 字符串写入业务时间。若只传 `content` 未传 `title`，Service 会从内容派生最长 200 字符标题以满足表结构。

本轮公海池范围限制：只实现 `PublicPoolController -> PublicPoolService -> PublicPoolRepository/Mapper -> MySQL` 的只读查询链路；字段覆盖 `customerId`、`customerName`、`customerType`、`customerSource`、`ownerName`、`status`、`lastFollowTime`、`enterReason`、`enterTime`、`enterByName`、`approvalId`、`approvalStatus`，没有值的字段返回 `null`。暂不实现领取、分配、回收、审批流写操作，也暂不实现分页。

本轮联系人一级模块范围限制：新增 `GET /api/contacts`，返回联系人 `contactId/name/mobile/wechat/title/role/influenceLevel/isPrimary/customerId/customerName/customerType/ownerName/latestActivityTime/latestActivityTitle` 等字段；先不分页，先不做联系人新增写接口。客户树和客户详情 DTO 补充 `nodeType`（`ORGANIZATION` / `CUSTOMER`）、`isRealCustomer`、`contactCount`、`hasBusinessActivity`、`latestActivityTime`。一期真实客户派生规则按 PM 修正口径：只要有联系人、活动、机会、任务、审批、公海记录之一，就是 `CUSTOMER/isRealCustomer=true`；否则是 `ORGANIZATION/isRealCustomer=false`。`ownerUserId/ownerName`、负责人维护记录、客户类型 `水厂/公司` 都不能单独作为真实客户依据，只能作为展示、归属或分类字段。当前 MySQL seed 中 `龙岗水务集团` 因活动/机会、`龙城水务` 因机会仍被判为 `CUSTOMER`，这是当前 seed 事实，不是 owner 字段导致。

### 已完成

| 时间 | 事项 | 结果 |
|---|---|---|
| 2026-06-22 15:51 | 确认任务优先级 | 按项目经理要求，优先交付最小后端骨架，不继续长时间等待 Homebrew。 |
| 2026-06-22 15:51 | 复查本机 Java 状态 | `java -version` 仍提示没有 Java Runtime。 |
| 2026-06-22 15:51 | 复查本机 Maven 状态 | `mvn -version` 返回 `command not found`。 |
| 2026-06-22 15:51 | 复查 Docker 状态 | Docker `29.4.2`、Docker Compose `v5.1.3` 可用。 |
| 2026-06-22 15:51 | 创建后端进度文档 | 已创建 `docs/crm-backend-progress.md`。 |
| 2026-06-22 15:53 | 先写健康检查测试 | 新增 `HealthControllerTest`，验证 `GET /api/health` 返回 `status=ok`。 |
| 2026-06-22 15:53 | 执行红灯验证 | 使用 Docker Maven 执行测试，因缺少 `pom.xml` 失败，符合预期。 |
| 2026-06-22 15:55 | 创建最小后端骨架 | 新增 `crm-server/pom.xml`、`CrmApplication`、`HealthController`、`application.yml`。 |
| 2026-06-22 15:55 | 新增 Docker 化构建方案 | 新增 `crm-server/Dockerfile` 和 `.dockerignore`。 |
| 2026-06-22 15:56 | 执行 Docker Maven 测试 | 已启动测试，但 Maven Central 下载依赖时出现 `Remote host terminated the handshake`，未进入代码测试阶段。 |
| 2026-06-22 15:57 | 新增 Maven 镜像配置 | 新增 `crm-server/.mvn/settings.xml` 和 `maven.config`，优先使用 Aliyun Maven 公共镜像。 |
| 2026-06-22 15:58 | 修正 Maven 配置格式 | 首次重试发现 `maven.config` 参数格式错误，已拆成 Maven 可解析的多行参数。 |
| 2026-06-22 15:58 | Docker Maven 测试通过 | `mvn test` 通过，`HealthControllerTest` 1 个测试通过，0 失败。 |
| 2026-06-22 16:00 | 补充后端运行说明 | 新增 `crm-server/README.md`，记录本机 Maven、Docker Maven、Docker 运行和健康检查命令。 |
| 2026-06-22 16:00 | Docker Maven 打包通过 | `mvn package` 通过，1 个测试通过，生成 `crm-server-0.1.0-SNAPSHOT.jar`。 |
| 2026-06-22 16:01 | Docker 镜像构建遇到网络问题 | 构建时拉取 `eclipse-temurin:21-jre` 鉴权超时，未进入应用启动阶段。 |
| 2026-06-22 16:02 | 调整 Dockerfile 运行镜像 | 改为复用 `maven:3.9.9-eclipse-temurin-21` 作为运行阶段，避免额外拉取 JRE 镜像。 |
| 2026-06-22 16:03 | 简化 Dockerfile 构建方式 | Docker build 内部依赖下载仍受网络影响，已改为复制 `target` 中已打包 jar；构建由 Docker Maven 命令负责。 |
| 2026-06-22 16:04 | 修正 `.dockerignore` | Docker build 发现 `target` 被忽略导致 jar 无法复制，已允许 `target` 进入构建上下文。 |
| 2026-06-22 16:04 | Docker 运行镜像构建通过 | `docker build -t crm-server:dev crm-server` 通过。 |
| 2026-06-22 16:04 | 后端容器启动通过 | `crm-server-dev` 容器已启动，Spring Boot/Tomcat 监听 8080。 |
| 2026-06-22 16:04 | 健康检查 HTTP 验证通过 | `curl http://localhost:8080/api/health` 返回 `{"status":"ok",...,"service":"crm-server"}`。 |
| 2026-06-22 16:10 | 开始后端第二阶段 | 本轮目标是新增 `ApiResponse<T>`、资源不存在异常处理、客户树和客户详情只读接口。 |
| 2026-06-22 16:10 | 阅读接口需求文档 | 已参考 `docs/crm-frontend-api-requirements.md` 和 `docs/crm-database-api-mapping.md`，确认客户接口字段使用 camelCase。 |
| 2026-06-22 16:17 | 先写客户接口测试 | 新增 `CustomerControllerTest`，覆盖客户树根节点、客户详情、客户不存在错误。 |
| 2026-06-22 16:17 | 执行红灯验证 | `CustomerControllerTest` 3 个测试失败，原因是客户接口尚未实现，符合预期。 |
| 2026-06-22 16:19 | 实现客户查询链路 | 新增 `ApiResponse<T>`、`ResourceNotFoundException`、`GlobalExceptionHandler`、客户 DTO、内存 Repository、Service、Controller。 |
| 2026-06-22 16:19 | 客户接口测试通过 | `CustomerControllerTest` 3 个测试通过，0 失败。 |
| 2026-06-22 16:20 | 全量后端测试通过 | Docker Maven `mvn test` 通过，4 个测试通过，0 失败。 |
| 2026-06-22 16:21 | Docker Maven 打包通过 | `mvn package` 通过，4 个测试通过，jar 生成成功。 |
| 2026-06-22 16:22 | Docker 容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用新 jar 启动。 |
| 2026-06-22 16:22 | 健康检查未被破坏 | `curl /api/health` 返回 `status=ok`、`service=crm-server`。 |
| 2026-06-22 16:22 | 客户树 HTTP 验证通过 | `curl /api/customers/tree` 返回统一响应，根节点为 `龙岗水务集团`。 |
| 2026-06-22 16:23 | 客户详情 HTTP 验证通过 | `curl /api/customers/3` 返回统一响应，客户为 `中心城水厂`。 |
| 2026-06-22 16:22 | 客户不存在错误验证通过 | `curl -i /api/customers/999` 返回 HTTP 404 和 `{"code":404,"message":"客户不存在: 999","data":null}`。 |
| 2026-06-22 16:31 | 收到一期字段范围决策 | 客户/联系人支持微信，联系人支持 `influenceLevel`，销售机会和任务支持 `nextAction`，`priority` 统一为 `紧急/重要/普通`。 |
| 2026-06-22 16:32 | 先写客户微信字段测试 | 在 `CustomerControllerTest` 中增加客户详情 `wechat` 断言。 |
| 2026-06-22 16:32 | 执行客户微信红灯验证 | `CustomerControllerTest` 失败在 `$.data.wechat` 不存在，符合预期。 |
| 2026-06-22 16:33 | 同步客户 DTO 微信字段 | `CustomerDto` 新增 `wechat`，内存 Demo 数据为客户详情预留公司微信/客户群字段。 |
| 2026-06-22 16:33 | 客户微信字段测试通过 | `CustomerControllerTest` 3 个测试通过，0 失败。 |
| 2026-06-22 16:33 | 字段同步后全量测试通过 | Docker Maven `mvn test` 通过，4 个测试通过，0 失败。 |
| 2026-06-22 16:43 | 开始后端第三阶段 | 本轮目标是新增客户详情下联系人、活动记录、销售机会三个只读子资源接口。 |
| 2026-06-22 16:50 | 先写客户子资源接口测试 | 新增 `CustomerRelatedResourceControllerTest`，覆盖客户 3 的联系人、活动、机会和客户 999 的统一 404。 |
| 2026-06-22 16:50 | 执行客户子资源红灯验证 | 新测试类 4 个测试失败，原因是三个子资源路由尚未实现，符合预期。 |
| 2026-06-22 16:53 | 实现客户子资源查询链路 | 新增 `ContactDto`、`ActivityRecordDto`、`OpportunityDto`，并在内存 Repository、Service、Controller 中补三个只读接口。 |
| 2026-06-22 16:53 | 客户子资源接口测试通过 | `CustomerRelatedResourceControllerTest` 4 个测试通过，0 失败。 |
| 2026-06-22 16:55 | 第三阶段全量测试通过 | Docker Maven `mvn test` 通过，8 个测试通过，0 失败。 |
| 2026-06-22 16:55 | 第三阶段打包通过 | Docker Maven `mvn package` 通过，8 个测试通过，jar 生成成功。 |
| 2026-06-22 16:55 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用新 jar 启动。 |
| 2026-06-22 16:55 | 第三阶段 HTTP 验证通过 | `curl /api/health`、`/api/customers/3/contacts`、`/api/customers/3/activities`、`/api/customers/3/opportunities` 均返回预期 JSON。 |
| 2026-06-22 16:55 | 客户子资源 404 验证通过 | `curl -i /api/customers/999/contacts` 返回 HTTP 404 和 `{"code":404,"message":"客户不存在: 999","data":null}`。 |
| 2026-06-22 17:07 | 开始后端第四阶段 | 本轮目标是新增客户详情下任务、审批两个只读子资源接口，仍使用内存 Demo Repository。 |
| 2026-06-22 17:09 | 先写任务/审批接口测试 | 在 `CustomerRelatedResourceControllerTest` 中新增客户 3 任务、审批字段断言，并扩展客户 999 子资源 404 断言。 |
| 2026-06-22 17:09 | 执行任务/审批红灯验证 | 新增断言后测试类 6 个测试中 3 个失败，原因是 `/tasks` 和 `/approvals` 路由尚未实现，符合预期。 |
| 2026-06-22 17:11 | 实现任务/审批查询链路 | 新增 `TaskDto`、`ApprovalRequestDto`，并在内存 Repository、Service、Controller 中补两个只读接口。 |
| 2026-06-22 17:11 | 任务/审批接口测试通过 | `CustomerRelatedResourceControllerTest` 6 个测试通过，0 失败。 |
| 2026-06-22 17:12 | 第四阶段全量测试通过 | Docker Maven `mvn test` 通过，10 个测试通过，0 失败。 |
| 2026-06-22 17:12 | 第四阶段打包通过 | Docker Maven `mvn package` 通过，10 个测试通过，jar 生成成功。 |
| 2026-06-22 17:13 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用新 jar 启动。 |
| 2026-06-22 17:14 | 第四阶段 HTTP 验证通过 | `curl /api/health`、`/api/customers/3/tasks`、`/api/customers/3/approvals` 均返回预期 JSON。 |
| 2026-06-22 17:14 | 客户任务 404 验证通过 | `curl -i /api/customers/999/tasks` 返回 HTTP 404 和 `{"code":404,"message":"客户不存在: 999","data":null}`。 |
| 2026-06-22 17:22 | 开始后端第五阶段 A | 本轮目标是只把客户树和客户详情从内存列表切到 `Mapper + MySQL`，其他子资源仍保留内存 Demo Repository。 |
| 2026-06-22 17:27 | 阅读 Mapper 支撑文档 | 已读取 `docs/crm-database-api-mapping.md` 第 13.2-13.5 节，确认客户树/详情 SQL 和 `wechat_info` 折叠优先级。 |
| 2026-06-22 17:27 | 先写客户读取仓储解耦测试 | 新增 `CustomerServiceTest`，要求 `CustomerService` 依赖 `CustomerReadRepository` 抽象读取客户树/详情。 |
| 2026-06-22 17:27 | 执行客户读取仓储红灯验证 | `CustomerServiceTest` 编译失败，原因是 `CustomerReadRepository` 尚未存在且 Service 仍依赖 `DemoCustomerRepository`，符合预期。 |
| 2026-06-22 17:29 | 先写 MySQL 集成验证测试 | 新增默认跳过的 `CustomerMysqlIntegrationTest`，显式开启时断言客户 3 微信值来自数据库 seed 的 `中心城项目群`。 |
| 2026-06-22 17:35 | 实现客户 MySQL 读取链路 | 新增 `CustomerReadRepository`、`CustomerMapper`、`MysqlCustomerReadRepository`、`DemoCustomerReadRepository`，客户树/详情可切 MySQL。 |
| 2026-06-22 17:35 | 新增 JDBC/MySQL 配置 | `pom.xml` 增加 `spring-jdbc`、`mysql-connector-j`；运行默认连接 `host.docker.internal:3307/crm`，测试默认使用 demo repository。 |
| 2026-06-22 17:35 | 客户读取仓储测试通过 | `CustomerServiceTest` 3 个测试通过，0 失败。 |
| 2026-06-22 17:56 | MySQL 集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 2 个测试通过，0 失败，Hikari 已连接 MySQL。 |
| 2026-06-22 17:56 | 第五阶段 A 全量测试通过 | Docker Maven `mvn test` 通过，15 个测试执行，0 失败，2 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 17:56 | 第五阶段 A 打包通过 | Docker Maven `mvn package` 通过，15 个测试执行，0 失败，2 个默认跳过，jar 生成成功。 |
| 2026-06-22 17:56 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用第五阶段 A jar 启动。 |
| 2026-06-22 17:57 | 运行中接口验证通过 | `curl /api/health`、`/api/customers/tree`、`/api/customers/3`、`/api/customers/999` 均返回预期结果。 |
| 2026-06-22 17:57 | 确认客户树/详情真正读 MySQL | `/api/customers/tree` 返回数据库 seed 的 8 个客户层级；`/api/customers/3` 返回 `wechat=中心城项目群`，区别于旧内存 Demo 值。 |
| 2026-06-22 18:07 | 开始后端第五阶段 B | 本轮目标是只把 `GET /api/customers/{id}/contacts` 从内存 Demo Repository 切到 MySQL，活动/机会/任务/审批保持原状。 |
| 2026-06-22 18:07 | 阅读联系人 Mapper 支撑文档 | 已读取 `docs/crm-database-api-mapping.md` 联系人列表段和第 13.6 节，确认 `wechat`、`influenceLevel`、`isPrimary` 字段映射。 |
| 2026-06-22 18:09 | 先写 MySQL 联系人集成测试 | `CustomerMysqlIntegrationTest` 新增客户 3 联系人字段断言和客户 999 统一 404 断言。 |
| 2026-06-22 18:09 | 执行联系人 MySQL 红灯验证 | 显式 MySQL 集成测试失败，`/api/customers/3/contacts` 仍返回内存 Demo 顺序，符合预期。 |
| 2026-06-22 18:12 | 实现联系人 MySQL 读取链路 | `CustomerReadRepository` 扩展联系人查询，`CustomerMapper.findContactsByCustomerId` 按文档 SQL 查询 `crm_contact`，Service 联系人接口改走 read repository。 |
| 2026-06-22 18:12 | 联系人 MySQL 集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 4 个测试通过，0 失败。 |
| 2026-06-22 18:12 | 第五阶段 B 全量测试通过 | Docker Maven `mvn test` 通过，17 个测试执行，0 失败，4 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 18:13 | 第五阶段 B 打包通过 | Docker Maven `mvn package` 通过，17 个测试执行，0 失败，4 个默认跳过，jar 生成成功。 |
| 2026-06-22 18:13 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用第五阶段 B jar 启动。 |
| 2026-06-22 18:13 | 运行中联系人接口验证通过 | `curl /api/health`、`/api/customers/3/contacts`、`/api/customers/999/contacts` 均返回预期结果。 |
| 2026-06-22 18:13 | 确认联系人真正读 MySQL | `/api/customers/3/contacts` 返回 MySQL 排序结果，首个联系人为主联系人 `邓海波`，第二个联系人 `徐耀琳` 包含 `wechat=xyl-water`、`influenceLevel=影响人`。 |
| 2026-06-22 18:22 | 开始后端第五阶段 C | 本轮目标是只把 `GET /api/customers/{id}/opportunities` 从内存 Demo Repository 切到 MySQL，活动/任务/审批保持原状。 |
| 2026-06-22 18:22 | 阅读机会 Mapper 支撑文档 | 已读取 `docs/crm-database-api-mapping.md` 机会列表段和第 13.8 节，确认 `nextAction`、`latestActivityTime`、`winRate` 字段映射。 |
| 2026-06-22 18:24 | 先写 MySQL 机会集成测试 | `CustomerMysqlIntegrationTest` 新增客户 3 机会字段断言和客户 999 统一 404 断言。 |
| 2026-06-22 18:24 | 执行机会 MySQL 红灯验证 | 显式 MySQL 集成测试失败，`/api/customers/3/opportunities` 仍返回内存 Demo 的 `latestActivityTime=2026-06-12 10:30`，符合预期。 |
| 2026-06-22 18:26 | 实现机会 MySQL 读取链路 | `CustomerReadRepository` 扩展机会查询，`CustomerMapper.findOpportunitiesByCustomerId` 按文档 SQL 查询 `crm_opportunity` 并聚合最新活动时间，Service 机会接口改走 read repository。 |
| 2026-06-22 18:26 | 机会 MySQL 集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 6 个测试通过，0 失败。 |
| 2026-06-22 18:26 | 第五阶段 C 全量测试通过 | Docker Maven `mvn test` 通过，19 个测试执行，0 失败，6 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 18:27 | 第五阶段 C 打包通过 | Docker Maven `mvn package` 通过，19 个测试执行，0 失败，6 个默认跳过，jar 生成成功。 |
| 2026-06-22 18:27 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用第五阶段 C jar 启动。 |
| 2026-06-22 18:27 | 运行中机会接口验证通过 | `curl /api/health`、`/api/customers/3/opportunities`、`/api/customers/999/opportunities` 均返回预期结果。 |
| 2026-06-22 18:27 | 确认机会真正读 MySQL | `/api/customers/3/opportunities` 返回 `latestActivityTime=2026-06-07 21:49`，区别于旧内存 Demo 值 `2026-06-12 10:30`，并包含 `nextAction=补充现场设备参数和预算范围`。 |
| 2026-06-22 18:37 | 开始后端第五阶段 D | 本轮目标是只把 `GET /api/customers/{id}/activities` 从内存 Demo Repository 切到 MySQL，任务/审批保持原状。 |
| 2026-06-22 18:37 | 阅读活动 Mapper 支撑文档 | 已读取 `docs/crm-database-api-mapping.md` 活动记录段和第 13.7 节，确认 `nextFollowTime`、`contactIds`、`creatorName` 字段映射，活动不加 `nextAction`。 |
| 2026-06-22 18:40 | 先写 MySQL 活动集成测试 | `CustomerMysqlIntegrationTest` 新增客户 3 活动字段断言和客户 999 统一 404 断言。 |
| 2026-06-22 18:40 | 执行活动 MySQL 红灯验证 | 显式 MySQL 集成测试失败，`/api/customers/3/activities` 仍返回内存 Demo 第一条活动 `301`，符合预期。 |
| 2026-06-22 18:43 | 实现活动 MySQL 读取链路 | `CustomerReadRepository` 扩展活动查询，`CustomerMapper.findActivityRecordsByCustomerId` 按文档 SQL 两次查询活动主表和联系人关联表，Service 活动接口改走 read repository。 |
| 2026-06-22 18:43 | 活动 MySQL 集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 8 个测试通过，0 失败。 |
| 2026-06-22 18:43 | 第五阶段 D 全量测试通过 | Docker Maven `mvn test` 通过，21 个测试执行，0 失败，8 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 18:44 | 第五阶段 D 打包通过 | Docker Maven `mvn package` 通过，21 个测试执行，0 失败，8 个默认跳过，jar 生成成功。 |
| 2026-06-22 18:44 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用第五阶段 D jar 启动。 |
| 2026-06-22 18:44 | 运行中活动接口验证通过 | `curl /api/health`、`/api/customers/3/activities`、`/api/customers/999/activities` 均返回预期结果。 |
| 2026-06-22 18:44 | 确认活动真正读 MySQL | `/api/customers/3/activities` 返回 MySQL 排序结果，首条活动为 `302`，第二条活动 `301` 包含 `nextFollowTime=2026-06-30 09:00` 和 `contactIds=[101,103]`。 |
| 2026-06-22 18:47 | 交接后复核 MySQL 集成测试 | Docker Maven 显式 MySQL 集成测试重新通过，`CustomerMysqlIntegrationTest` 8 个测试，0 失败。 |
| 2026-06-22 18:47 | 交接后复核全量测试 | Docker Maven `mvn test` 重新通过，21 个测试执行，0 失败，8 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 18:48 | 交接后复核打包和容器 | Docker Maven `mvn package` 重新通过；`crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已重启；curl 验证健康检查、客户 3 活动、客户 999 活动 404 通过。 |
| 2026-06-22 18:58 | 开始后端第五阶段 E | 本轮目标是只把 `GET /api/customers/{id}/tasks` 从内存 Demo Repository 切到 MySQL，审批继续保持内存 Demo Repository。数据库中文编码已重建修复，但本轮暂不移除旧的临时解码逻辑。 |
| 2026-06-22 19:02 | 阅读任务 Mapper 支撑文档 | 已读取 `docs/crm-database-api-mapping.md` 任务段和第 13.9 节，确认 `priority`、`nextAction`、`opportunityId`、指派人/执行人和排序字段映射。 |
| 2026-06-22 19:02 | 先写任务 MySQL 红灯测试 | `CustomerServiceTest` 新增任务必须走 `CustomerReadRepository` 的断言；`CustomerMysqlIntegrationTest` 新增客户 3、客户 7、客户 999 任务断言。 |
| 2026-06-22 19:02 | 执行任务红灯验证 | Service 单测失败为任务数 `0`；显式 MySQL 集成测试中客户 7 任务返回空数组，证明当前仍走 Demo 路径，符合预期。 |
| 2026-06-22 19:04 | 实现任务 MySQL 读取链路 | `CustomerReadRepository` 扩展任务查询，`CustomerMapper.findTasksByCustomerId` 按文档 SQL 查询 `crm_task` 并 JOIN `sys_user`，Service 任务接口改走 read repository；审批接口保持 Demo Repository。 |
| 2026-06-22 19:04 | 任务 MySQL 集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 11 个测试通过，0 失败。 |
| 2026-06-22 19:04 | 第五阶段 E 全量测试通过 | Docker Maven `mvn test` 通过，25 个测试执行，0 失败，11 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 19:05 | 第五阶段 E 打包通过 | Docker Maven `mvn package` 通过，25 个测试执行，0 失败，11 个默认跳过，jar 生成成功。 |
| 2026-06-22 19:05 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用第五阶段 E jar 启动。 |
| 2026-06-22 19:05 | 运行中任务接口验证通过 | `curl /api/health`、`/api/customers/3/tasks`、`/api/customers/7/tasks`、`/api/customers/999/tasks` 均返回预期结果。 |
| 2026-06-22 19:05 | 确认任务真正读 MySQL | `/api/customers/7/tasks` 返回 MySQL seed-only 任务 `402`，且 `opportunityId=null`、`priority=重要`、`nextAction=电话询问王主任下半年预算节点`；审批接口仍返回 Demo 记录 `504`。 |
| 2026-06-22 19:09 | 第五阶段 E 最终复核 | 重新执行显式 MySQL 集成测试、默认全量测试、Docker Maven 打包、镜像重建、容器重启和 curl 验证，结果均通过。 |
| 2026-06-22 19:18 | 开始后端第五阶段 F | 本轮目标是只把 `GET /api/customers/{id}/approvals` 从内存 Demo Repository 切到 MySQL；审批 seed 以客户 `5/6/8` 为准，客户 `3` 可能因 seed 差异返回空数组，不改 seed。 |
| 2026-06-22 19:20 | 阅读审批 Mapper 支撑文档 | 已读取 `docs/crm-database-api-mapping.md` 审批段和第 13.10 节，确认 `target_type='客户'`、`target_id`、申请人/审批人、`applyTime`、`remark` 字段映射。 |
| 2026-06-22 19:20 | 确认审批 seed 状态 | MySQL 当前审批为 `501 -> 客户 5`、`502 -> 客户 6`、`503 -> 客户 8`；`target_type` 字节为正常 UTF-8，客户 `3` 没有审批。 |
| 2026-06-22 19:22 | 先写审批红灯测试 | `CustomerServiceTest` 新增审批必须走 `CustomerReadRepository` 的断言；`CustomerMysqlIntegrationTest` 新增客户 5、客户 3、客户 999 审批断言。 |
| 2026-06-22 19:22 | 执行审批红灯验证 | Service 单测失败为审批数 `0`；显式 MySQL 集成测试中客户 5 审批返回空数组，证明当前仍走 Demo 路径，符合预期。 |
| 2026-06-22 19:25 | 实现审批 MySQL 读取链路 | `CustomerReadRepository` 扩展审批查询，`CustomerMapper.findApprovalsByCustomerId` 按文档 SQL 查询 `crm_approval_request` 并 JOIN `sys_user`，Service 审批接口改走 read repository。 |
| 2026-06-22 19:25 | 审批 MySQL 聚焦测试通过 | 显式 MySQL 聚焦测试验证客户 5 审批、客户 3 空数组、客户 999 统一 404，3 个测试通过，0 失败。 |
| 2026-06-22 19:26 | 第五阶段 F MySQL 集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 14 个测试通过，0 失败。 |
| 2026-06-22 19:26 | 第五阶段 F 全量测试通过 | Docker Maven `mvn test` 通过，29 个测试执行，0 失败，14 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 19:26 | 第五阶段 F 打包通过 | Docker Maven `mvn package` 通过，29 个测试执行，0 失败，14 个默认跳过，jar 生成成功。 |
| 2026-06-22 19:27 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器已用第五阶段 F jar 启动。 |
| 2026-06-22 19:27 | 运行中审批接口验证通过 | `curl /api/health`、`/api/customers/5/approvals`、`/api/customers/3/approvals`、`/api/customers/999/approvals` 均返回预期结果。 |
| 2026-06-22 19:27 | 确认审批真正读 MySQL | `/api/customers/5/approvals` 返回 MySQL seed 审批 `501`；`/api/customers/3/approvals` 返回空数组，确认旧 Demo 客户 3 审批已不再作为数据源。 |
| 2026-06-22 19:35 | 开始清理临时 mojibake 解码 | 本轮目标是删除 `CustomerMapper` 中 `decodeMojibake`、`toOriginalBytes`、`toWindows1252Byte` 等旧兼容逻辑；不改接口合同、不改 seed。 |
| 2026-06-22 19:39 | 新增清理护栏测试 | 新增 `CustomerMapperCleanupTest`，先验证红灯：测试失败点正是 `CustomerMapper` 仍包含旧解码方法、调用点和临时编码类。 |
| 2026-06-22 19:40 | 移除旧解码逻辑 | 删除 `decodeMojibake`、`toOriginalBytes`、`toWindows1252Byte` 及相关 imports，所有 RowMapper 字符串字段改为直接 `resultSet.getString(...)`。 |
| 2026-06-22 19:41 | 清理护栏测试通过 | `CustomerMapper.java` 已无旧解码符号；`CustomerMapperCleanupTest` 1 个测试通过，0 失败。 |
| 2026-06-22 19:41 | MySQL 中文回归通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 14 个测试通过，0 失败，覆盖客户详情、联系人、机会、活动、任务、审批中文字段。 |
| 2026-06-22 19:41 | 默认全量测试通过 | Docker Maven `mvn test` 通过，30 个测试执行，0 失败，14 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 19:42 | Docker Maven 打包通过 | `mvn package` 通过，30 个测试执行，0 失败，14 个默认跳过，jar 重新生成成功。 |
| 2026-06-22 19:42 | 容器回归验证通过 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器重启成功；`curl /api/health`、`/api/customers/3`、`/api/customers/3/contacts`、`/api/customers/5/approvals`、`/api/customers/999/approvals` 均符合预期。 |
| 2026-06-22 19:42 | 确认中文字段未退化 | 运行中接口返回 `中心城水厂`、`中心城项目群`、`邓海波`、`徐耀琳`、`影响人`、`领取公海客户`、`近期与横岗水司有联系，申请领取继续跟进。` 等中文正常。 |
| 2026-06-22 20:04 | 开始客户查重只读接口阶段 | 本轮目标是实现 `POST /api/customers/duplicate-check`，范围限制为 Controller/Service/Mapper/DTO/测试；不改数据库 seed，不做创建、导入、编辑等写接口。 |
| 2026-06-22 20:04 | 阅读客户查重 Mapper 支撑文档 | 已读取 `docs/crm-database-api-mapping.md` 第 10.1 节，确认强重复/弱重复规则、请求/响应 DTO 建议、SQL 查询和 seed 信用代码样例缺口。 |
| 2026-06-22 20:08 | 先写客户查重红灯测试 | 新增 `CustomerDuplicateCheckControllerTest` 并扩展 `CustomerMysqlIntegrationTest`，红灯表现为 `POST /api/customers/duplicate-check` 返回 405，说明接口尚未实现。 |
| 2026-06-22 20:16 | 实现客户查重只读链路 | 新增 `CustomerDuplicateCheckRequest`、`CustomerDuplicateCheckResponse`、`CustomerDuplicateMatchDto`；扩展 `CustomerController`、`CustomerService`、`CustomerReadRepository`、`CustomerMapper`、MySQL/Demo Repository。 |
| 2026-06-22 20:17 | 默认查重聚焦测试通过 | Docker Maven 聚焦测试 `CustomerDuplicateCheckControllerTest,CustomerServiceTest` 通过，8 个测试，0 失败。 |
| 2026-06-22 20:17 | MySQL 查重聚焦测试通过 | 显式 MySQL 查重测试 7 个通过，覆盖名称+上级、手机号、简称弱匹配、无重复、缺字段提示、排除自身、customerId 不存在。 |
| 2026-06-22 20:18 | MySQL 全量集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，`CustomerMysqlIntegrationTest` 21 个测试通过，0 失败。 |
| 2026-06-22 20:18 | 默认全量测试通过 | Docker Maven `mvn test` 通过，40 个测试执行，0 失败，21 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 20:18 | Docker Maven 打包通过 | `mvn package` 通过，40 个测试执行，0 失败，21 个默认跳过，jar 重新生成成功。 |
| 2026-06-22 20:19 | 容器重建和 curl 验证通过 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器重启成功；`/api/health` 和 `/api/customers/duplicate-check` 强重复、弱重复、无重复、缺字段、排除自身、customerId 不存在、信用代码无命中样例均符合预期。 |
| 2026-06-22 20:19 | 信用代码 seed 缺口确认 | 统一社会信用代码字段和查询链路已实现，但当前 MySQL seed 非空样例为 0；curl 任意信用代码返回无重复，本轮未改 seed。 |
| 2026-06-22 20:39 | 开始活动记录新增写接口阶段 | 本轮目标是实现 `POST /api/customers/{customerId}/activities`；采用应用侧 `IdGenerator` 生成 Long ID，不改 schema/seed，不使用 `MAX(id)+1`，不改 `AUTO_INCREMENT`，不扩大到其他写接口。 |
| 2026-06-22 20:46 | 活动新增红灯测试通过 | 默认测试先失败于缺少 `IdGenerator` / POST 写链路，证明新接口尚未实现。 |
| 2026-06-22 20:55 | 默认活动新增聚焦测试通过 | `CustomerServiceTest` + `CustomerRelatedResourceControllerTest` 通过，覆盖成功创建、字段校验、客户不存在、联系人不属于客户、机会不属于客户、默认 `creatorId=1`。 |
| 2026-06-22 20:56 | MySQL 活动新增集成测试修复完成 | 首次集成测试发现 `Timestamp` 写入导致 DATETIME 时区漂移；已改为字符串写入业务时间，重跑 `CustomerMysqlIntegrationTest` 22 个测试通过。 |
| 2026-06-22 21:01 | 补充标题派生边界测试 | 先验证只传长 `content` 时派生标题超过 200 字符的红灯，再修正为最多 200 字符，避免数据库字段长度异常。 |
| 2026-06-22 21:02 | 默认全量测试通过 | Docker Maven `mvn test` 通过，53 个测试执行，0 失败，22 个 MySQL 集成测试默认跳过。 |
| 2026-06-22 21:02 | Docker Maven 打包通过 | `mvn package` 通过，53 个测试执行，0 失败，22 个默认跳过，jar 重新生成成功。 |
| 2026-06-22 21:03 | 容器重建和活动新增 curl 验证通过 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 容器重启成功；`/api/health` 正常；`POST /api/customers/3/activities` 成功写入并可通过 GET 读回，随后清理插入数据；非法活动类型、联系人不属于客户、客户 999 分别返回统一 400/404 JSON。 |
| 2026-06-22 21:03 | 活动新增数据库清理确认 | curl 成功样例创建的活动记录和联系人关系已删除，MySQL 查询确认残留为 0。 |
| 2026-06-23 09:45 | 开始后端公海池只读列表阶段 | 本轮新增 `GET /api/public-pool/customers`，只从 MySQL 读取当前公海客户列表，不做领取/分配/回收写操作或审批流变更。 |
| 2026-06-23 10:16 | 公海池接口红灯测试验证 | `PublicPoolControllerTest` 失败为 HTTP 404，证明 `/api/public-pool/customers` 路由尚未实现。 |
| 2026-06-23 10:21 | 实现公海池只读查询链路 | 新增 `PublicPoolCustomerDto`、`PublicPoolController`、`PublicPoolService`、`PublicPoolRepository`、`DemoPublicPoolRepository`、`MysqlPublicPoolRepository`、`PublicPoolMapper`。 |
| 2026-06-23 10:21 | 公海池默认 focused 测试通过 | Docker Maven `PublicPoolControllerTest` 通过，1 个测试，0 失败，默认走 Demo Repository，不依赖 MySQL。 |
| 2026-06-23 10:25 | 公海池 MySQL focused 集成测试通过 | 显式开启 `CRM_MYSQL_INTEGRATION_TEST=true` 后，客户 5 `横岗水司` 公海池 seed 数据断言通过。 |
| 2026-06-23 10:26 | 公海池全量回归通过 | 默认 `mvn test` 通过，55 个测试执行，0 失败，23 个 MySQL 集成测试默认跳过；显式 MySQL `CustomerMysqlIntegrationTest` 通过，23 个测试，0 失败。 |
| 2026-06-23 10:27 | 公海池打包通过 | Docker Maven `mvn package` 通过，55 个测试执行，0 失败，23 个默认跳过，jar 重新生成成功。 |
| 2026-06-23 10:37 | 后端容器重建并重启 | `crm-server:dev` 镜像重建成功，`crm-server-dev` 已用新 jar 启动，继续监听本机 `8080`。 |
| 2026-06-23 10:41 | 公海池运行态 curl 验证通过 | `/api/health` 返回 `status=ok`；`/api/public-pool/customers` 返回 MySQL seed 客户 5 `横岗水司`、`status=公海`、`enterReason=Excel导入后暂未分配负责人`、`approvalId=501`、`approvalStatus=待审批`。 |
| 2026-06-23 11:33 | 开始联系人一级模块与客户/组织节点分类阶段 | 本轮目标是新增 `GET /api/contacts`，并给客户树/详情 DTO 增加 `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime`；只读，不做联系人新增，不改 schema/seed/current DB。 |
| 2026-06-23 11:49 | 联系人一级模块和客户分类红灯测试通过 | `ContactControllerTest` 先失败为 `/api/contacts` HTTP 404；`CustomerControllerTest` 先失败为客户树/详情缺少 `nodeType`，证明新增行为尚未实现。 |
| 2026-06-23 11:55 | 实现联系人一级模块只读链路 | 新增 `com.company.crm.contact` 包：`ContactListItemDto`、`ContactController`、`ContactService`、`ContactRepository`、`DemoContactRepository`、`MysqlContactRepository`、`ContactMapper`。 |
| 2026-06-23 11:55 | 扩展客户树/详情分类字段 | `CustomerDto`、`CustomerTreeNodeDto`、`CustomerMapper` 和 Demo 数据补 `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime`；Mapper 通过联系人/活动/机会/任务/审批/公海记录聚合派生分类，owner 不参与判断。 |
| 2026-06-23 11:55 | 默认 focused 测试通过 | Docker Maven `ContactControllerTest,CustomerControllerTest,CustomerServiceTest` 通过，15 个测试，0 失败。 |
| 2026-06-23 12:20 | 默认全量和 MySQL 集成测试通过 | Docker Maven 默认 `mvn test` 通过，57 个测试执行，0 失败，24 个 MySQL 集成测试默认跳过；显式 `CRM_MYSQL_INTEGRATION_TEST=true` 的 `CustomerMysqlIntegrationTest` 通过，24 个测试，0 失败。 |
| 2026-06-23 12:20 | 打包和容器重建通过 | Docker Maven `mvn package` 通过，57 个测试执行，0 失败，24 个默认跳过；`crm-server:dev` 镜像重建成功，`crm-server-dev` 容器重启成功。 |
| 2026-06-23 14:43 | 联系人和客户分类运行态 curl 验证通过 | `/api/health` 返回 `status=ok`；`/api/contacts` 返回 7 个 MySQL 联系人，含 `徐耀琳 wechat=xyl-water influenceLevel=影响人`；`/api/customers/tree` 和 `/api/customers/3` 返回 `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime`。 |

### 进行中

| 事项 | 当前动作 |
|---|---|
| 保持后端健康检查容器可用 | 当前容器名 `crm-server-dev`，本机端口 `8080`。 |
| 保持后端当前容器可用 | 当前容器名 `crm-server-dev`，本机端口 `8080`，客户树/详情/联系人/机会/活动/任务/审批/公海池列表均读取 MySQL。 |

### 阻塞

| 阻塞项 | 影响 | 处理方式 |
|---|---|---|
| 本机 Java Runtime 不可用 | 不能直接执行本机 `mvn test` 或 `mvn spring-boot:run`。 | 改用 Docker Maven 镜像构建和测试。 |
| 本机 Maven 不可用 | 不能直接执行本机 Maven 命令。 | 提供 Docker 验证命令，并补 Maven Wrapper 相关方案。 |
| Maven Central 下载握手中断 | Docker Maven 首次测试未能解析完整依赖。 | 增加项目内 Maven settings 镜像配置，并挂载 `.m2` 缓存后重试。 |
| Docker Hub 运行时镜像拉取超时 | `docker build` 无法拉取 `eclipse-temurin:21-jre` 元数据。 | 临时改用已拉取成功的 `maven:3.9.9-eclipse-temurin-21` 作为运行阶段镜像。 |
| Docker build 内部 Maven 下载不稳定 | build 阶段无法挂载已验证可用的宿主 `.m2` 缓存，依赖下载再次握手中断。 | Dockerfile 只负责运行已打包 jar，构建测试继续使用 Docker Maven 命令。 |
| 客户 3 审批空态联调风险 | MySQL 审批 seed 在客户 `5/6/8`，旧 Demo 演示审批在客户 `3`。迁移后客户 `3` 返回空数组。 | 按真实 seed 处理，不改 seed；前端/QA 验证客户 3 时需预期审批空态，或切到客户 `5/6/8` 验证审批数据。 |

### 下一步

1. 客户详情所有只读子资源已具备 Mapper + MySQL 读取链路，下一步可进入接口联调和 QA 回归。
2. 继续保持 Controller、`ApiResponse<T>` 和客户不存在 404 响应结构不变，优先替换 Repository/Mapper 层。
3. `CustomerMapper` 中旧的临时中文兼容解码逻辑已清理完成，并已用 MySQL 集成测试和 curl 回归确认中文字段不退化。
4. 客户查重只读接口已交付，可给前端查重按钮接入真实后端数据；后续再进入全局列表或写接口前，继续保持小步 Mapper/Service/Controller 契约验证。
5. 活动记录新增写接口已交付，可给前端活动记录新增表单接入；请求路径使用 `POST /api/customers/{customerId}/activities`，body 可传 `contactIds/activityType/activityTime/title/content/nextFollowTime/opportunityId/creatorId/activityPurpose/customerFeedback/followResult/locationText`。
6. 公海池只读列表接口已交付，可给前端 `PublicPool.vue` 接入 `GET /api/public-pool/customers` 的真实后端数据。
7. 联系人一级模块和客户/组织分层字段已交付，前端联系人一级模块可接入 `GET /api/contacts`；客户树/详情可用 `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime` 区分组织目录和真实客户。
8. 下一步建议优先做前端联调和 QA 回归；后续接登录权限时，把临时 `creatorId=1` 默认策略替换为认证用户 ID。

### 验证记录

```text
java -version           失败：Unable to locate a Java Runtime
mvn -version            失败：command not found
docker --version        通过：Docker version 29.4.2
docker compose version  通过：Docker Compose version v5.1.3
docker maven red test   失败符合预期：MissingProjectException，缺少 pom.xml
docker mvn test         失败：依赖下载握手中断，未进入测试执行阶段
docker mvn test retry   失败：maven.config 参数格式错误，已修正
docker mvn test retry2  通过：1 个测试通过，0 失败
docker mvn package      通过：1 个测试通过，jar 生成成功
docker build            失败：拉取 eclipse-temurin:21-jre 鉴权超时
docker build retry      失败：Docker build 内部 Maven 依赖下载握手中断
docker build retry2     失败：`.dockerignore` 排除了 target jar，已修正
docker build retry3     通过：crm-server:dev 镜像构建成功
docker run              通过：crm-server-dev 容器启动成功
curl /api/health        通过：返回 status=ok, service=crm-server
customer api red test   失败符合预期：3 个测试失败，接口尚未实现
customer api green test 通过：3 个测试通过，0 失败
docker mvn test         通过：4 个测试通过，0 失败
docker mvn package      通过：4 个测试通过，jar 生成成功
docker build            通过：crm-server:dev 镜像重建成功
docker run              通过：crm-server-dev 容器启动成功
curl /api/health        通过：status=ok, service=crm-server
curl /api/customers/tree 通过：code=0, 根节点=龙岗水务集团
curl /api/customers/3   通过：code=0, customerName=中心城水厂
curl /api/customers/999 通过：HTTP 404, code=404, message=客户不存在: 999
customer wechat red test 失败符合预期：客户详情缺少 data.wechat
customer wechat green test 通过：3 个客户接口测试通过，0 失败
docker mvn test after field sync 通过：4 个测试通过，0 失败
customer sub-resource red test 失败符合预期：4 个测试失败，接口路由尚未实现
customer sub-resource green test 通过：4 个测试通过，0 失败
docker mvn test phase3 通过：8 个测试通过，0 失败
docker mvn package phase3 通过：8 个测试通过，jar 生成成功
docker build phase3 通过：crm-server:dev 镜像重建成功
docker run phase3 通过：crm-server-dev 容器启动成功
curl /api/health phase3 通过：status=ok, service=crm-server
curl /api/customers/3/contacts 通过：code=0, 首个联系人 wechat=xyl-water, influenceLevel=影响人
curl /api/customers/3/activities 通过：code=0, 活动 nextFollowTime=2026-06-30 09:00
curl /api/customers/3/opportunities 通过：code=0, 首个机会 nextAction=补充现场设备参数和预算范围
curl /api/customers/999/contacts 通过：HTTP 404, code=404, message=客户不存在: 999
customer task/approval red test 失败符合预期：6 个测试中 3 个失败，任务/审批路由尚未实现
customer task/approval green test 通过：6 个测试通过，0 失败
docker mvn test phase4 通过：10 个测试通过，0 失败
docker mvn package phase4 通过：10 个测试通过，jar 生成成功
docker build phase4 通过：crm-server:dev 镜像重建成功
docker run phase4 通过：crm-server-dev 容器启动成功
curl /api/health phase4 通过：status=ok, service=crm-server
curl /api/customers/3/tasks 通过：code=0, priority=紧急, nextAction=补充预算范围和现场设备参数
curl /api/customers/3/approvals 通过：code=0, applyTime=2026-06-22 10:15, status=待审批
curl /api/customers/999/tasks 通过：HTTP 404, code=404, message=客户不存在: 999
customer read repository red test 失败符合预期：CustomerReadRepository 不存在，Service 仍硬依赖 DemoCustomerRepository
customer service repository green test 通过：3 个测试通过，0 失败
docker mvn test phase5A 通过：15 个测试执行，0 失败，2 个 MySQL 集成测试默认跳过
mysql integration test phase5A 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 2 个测试通过，0 失败
docker mvn package phase5A 通过：15 个测试执行，0 失败，2 个默认跳过，jar 生成成功
docker build phase5A 通过：crm-server:dev 镜像重建成功
docker run phase5A 通过：crm-server-dev 容器启动成功
curl /api/health phase5A 通过：status=ok, service=crm-server
curl /api/customers/tree phase5A 通过：code=0，返回数据库 seed 的 8 个客户层级数据
curl /api/customers/3 phase5A 通过：customerName=中心城水厂，wechat=中心城项目群
curl /api/customers/999 phase5A 通过：HTTP 404, code=404, message=客户不存在: 999
mysql contact integration red test phase5B 失败符合预期：/api/customers/3/contacts 仍返回内存 Demo 顺序，首个联系人为徐耀琳
mysql integration test phase5B 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 4 个测试通过，0 失败
docker mvn test phase5B 通过：17 个测试执行，0 失败，4 个 MySQL 集成测试默认跳过
docker mvn package phase5B 通过：17 个测试执行，0 失败，4 个默认跳过，jar 生成成功
docker build phase5B 通过：crm-server:dev 镜像重建成功
docker run phase5B 通过：crm-server-dev 容器启动成功
curl /api/health phase5B 通过：status=ok, service=crm-server
curl /api/customers/3/contacts phase5B 通过：code=0，首个联系人=邓海波，第二个联系人 wechat=xyl-water, influenceLevel=影响人
curl /api/customers/999/contacts phase5B 通过：HTTP 404, code=404, message=客户不存在: 999
mysql opportunity integration red test phase5C 失败符合预期：/api/customers/3/opportunities 仍返回内存 Demo 的 latestActivityTime=2026-06-12 10:30
mysql integration test phase5C 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 6 个测试通过，0 失败
docker mvn test phase5C 通过：19 个测试执行，0 失败，6 个 MySQL 集成测试默认跳过
docker mvn package phase5C 通过：19 个测试执行，0 失败，6 个默认跳过，jar 生成成功
docker build phase5C 通过：crm-server:dev 镜像重建成功
docker run phase5C 通过：crm-server-dev 容器启动成功
curl /api/health phase5C 通过：status=ok, service=crm-server
curl /api/customers/3/opportunities phase5C 通过：code=0, nextAction=补充现场设备参数和预算范围, latestActivityTime=2026-06-07 21:49
curl /api/customers/999/opportunities phase5C 通过：HTTP 404, code=404, message=客户不存在: 999
mysql activity integration red test phase5D 失败符合预期：/api/customers/3/activities 仍返回内存 Demo 第一条活动 301
mysql integration test phase5D 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 8 个测试通过，0 失败
docker mvn test phase5D 通过：21 个测试执行，0 失败，8 个 MySQL 集成测试默认跳过
docker mvn package phase5D 通过：21 个测试执行，0 失败，8 个默认跳过，jar 生成成功
docker build phase5D 通过：crm-server:dev 镜像重建成功
docker run phase5D 通过：crm-server-dev 容器启动成功
curl /api/health phase5D 通过：status=ok, service=crm-server
curl /api/customers/3/activities phase5D 通过：code=0，首条活动=302，第二条活动 nextFollowTime=2026-06-30 09:00, contactIds=[101,103]
curl /api/customers/999/activities phase5D 通过：HTTP 404, code=404, message=客户不存在: 999
mysql integration retest phase5D 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 8 个测试通过，0 失败
docker mvn test retest phase5D 通过：21 个测试执行，0 失败，8 个 MySQL 集成测试默认跳过
docker mvn package retest phase5D 通过：21 个测试执行，0 失败，8 个默认跳过，jar 生成成功
docker build retest phase5D 通过：crm-server:dev 镜像重建成功
docker run retest phase5D 通过：crm-server-dev 容器重启成功
curl /api/health retest phase5D 通过：status=ok, service=crm-server
curl /api/customers/3/activities retest phase5D 通过：首条活动=302，第二条活动 nextFollowTime=2026-06-30 09:00, contactIds=[101,103]
curl /api/customers/999/activities retest phase5D 通过：HTTP 404, code=404, message=客户不存在: 999
customer tasks service red test phase5E 失败符合预期：Service 仍走 Demo Repository，任务数为 0
mysql task integration red test phase5E 失败符合预期：/api/customers/7/tasks 仍返回空数组
customer tasks service green test phase5E 通过：Service 任务接口改走 CustomerReadRepository
mysql task integration focused phase5E 通过：客户 3/7/999 任务测试 3 个通过，0 失败
mysql integration test phase5E 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 11 个测试通过，0 失败
docker mvn test phase5E 通过：25 个测试执行，0 失败，11 个 MySQL 集成测试默认跳过
docker mvn package phase5E 通过：25 个测试执行，0 失败，11 个默认跳过，jar 生成成功
docker build phase5E 通过：crm-server:dev 镜像重建成功
docker run phase5E 通过：crm-server-dev 容器重启成功
curl /api/health phase5E 通过：status=ok, service=crm-server
curl /api/customers/3/tasks phase5E 通过：任务 401, priority=紧急, nextAction=补充预算范围和现场设备参数, opportunityId=201
curl /api/customers/7/tasks phase5E 通过：MySQL seed-only 任务 402, priority=重要, opportunityId=null
curl /api/customers/999/tasks phase5E 通过：HTTP 404, code=404, message=客户不存在: 999
curl /api/customers/3/approvals phase5E 通过：仍返回 Demo 审批 504，审批未迁移
mysql integration final retest phase5E 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 11 个测试通过，0 失败
docker mvn test final retest phase5E 通过：25 个测试执行，0 失败，11 个 MySQL 集成测试默认跳过
docker mvn package final retest phase5E 通过：25 个测试执行，0 失败，11 个默认跳过，jar 生成成功
docker build/run final retest phase5E 通过：crm-server:dev 镜像重建成功，crm-server-dev 容器重启成功
curl final retest phase5E 通过：/api/health、/api/customers/3/tasks、/api/customers/7/tasks、/api/customers/999/tasks、/api/customers/3/approvals 均符合预期
customer approvals service red test phase5F 失败符合预期：Service 仍走 Demo Repository，审批数为 0
mysql approval integration red test phase5F 失败符合预期：/api/customers/5/approvals 仍返回空数组
customer approvals service green test phase5F 通过：Service 审批接口改走 CustomerReadRepository
mysql approval integration focused phase5F 通过：客户 5/3/999 审批测试 3 个通过，0 失败
mysql integration test phase5F 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 14 个测试通过，0 失败
docker mvn test phase5F 通过：29 个测试执行，0 失败，14 个 MySQL 集成测试默认跳过
docker mvn package phase5F 通过：29 个测试执行，0 失败，14 个默认跳过，jar 生成成功
docker build phase5F 通过：crm-server:dev 镜像重建成功
docker run phase5F 通过：crm-server-dev 容器重启成功
curl /api/health phase5F 通过：status=ok, service=crm-server
curl /api/customers/5/approvals phase5F 通过：审批 501, approvalType=领取公海客户, status=待审批, applicantName=肖又兵
curl /api/customers/3/approvals phase5F 通过：code=0, data=[]
curl /api/customers/999/approvals phase5F 通过：HTTP 404, code=404, message=客户不存在: 999
customer mapper cleanup red test 失败符合预期：CustomerMapperCleanupTest 发现 CustomerMapper 仍包含旧解码符号
customer mapper cleanup green test 通过：CustomerMapperCleanupTest 1 个测试通过，0 失败
rg CustomerMapper cleanup 通过：CustomerMapper.java 不再包含 decodeMojibake/toOriginalBytes/toWindows1252Byte 等旧符号
mysql integration test cleanup 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 14 个测试通过，0 失败
docker mvn test cleanup 通过：30 个测试执行，0 失败，14 个 MySQL 集成测试默认跳过
docker mvn package cleanup 通过：30 个测试执行，0 失败，14 个默认跳过，jar 生成成功
docker build cleanup 通过：crm-server:dev 镜像重建成功
docker run cleanup 通过：crm-server-dev 容器重启成功
curl /api/health cleanup 通过：status=ok, service=crm-server
curl /api/customers/3 cleanup 通过：customerName=中心城水厂, wechat=中心城项目群, 中文正常
curl /api/customers/3/contacts cleanup 通过：联系人 邓海波/徐耀琳 正常，wechat=xyl-water, influenceLevel=影响人
curl /api/customers/5/approvals cleanup 通过：审批 501, approvalType=领取公海客户, reason=近期与横岗水司有联系，申请领取继续跟进。
curl /api/customers/999/approvals cleanup 通过：HTTP 404, code=404, message=客户不存在: 999
duplicate-check red test 失败符合预期：POST /api/customers/duplicate-check 返回 405，接口尚未实现
duplicate-check focused test 通过：CustomerDuplicateCheckControllerTest + CustomerServiceTest 共 8 个测试通过，0 失败
duplicate-check mysql focused test 通过：显式 MySQL 查重测试 7 个通过，覆盖强/弱/无重复/缺字段/排除自身/customerId 不存在
mysql integration test duplicate-check 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 21 个测试通过，0 失败
docker mvn test duplicate-check 通过：40 个测试执行，0 失败，21 个 MySQL 集成测试默认跳过
docker mvn package duplicate-check 通过：40 个测试执行，0 失败，21 个默认跳过，jar 生成成功
docker build duplicate-check 通过：crm-server:dev 镜像重建成功
docker run duplicate-check 通过：crm-server-dev 容器重启成功
curl /api/health duplicate-check 通过：status=ok, service=crm-server
curl duplicate-check name+parent 通过：中心城水厂 + parentCustomerId=2 命中客户 3，duplicateLevel=STRONG
curl duplicate-check mobile 通过：13713917218 命中客户 3 / 联系人 101 徐耀琳，duplicateLevel=STRONG
curl duplicate-check shortName 通过：中心 命中客户 3，duplicateLevel=WEAK
curl duplicate-check no match 通过：新客户样例返回 hasStrongDuplicate=false, hasWeakDuplicate=false, matches=[]
curl duplicate-check missing fields 通过：缺少上级客户时返回 ERROR match，不返回 500
curl duplicate-check exclude self 通过：customerId=3 时排除自身，返回无重复
curl duplicate-check credit code seed gap 通过：任意信用代码无命中；当前 seed 非空信用代码样例为 0，未改 seed
public-pool red test 失败符合预期：GET /api/public-pool/customers 返回 HTTP 404，接口尚未实现
public-pool focused test 通过：PublicPoolControllerTest 1 个测试通过，0 失败
public-pool mysql focused test 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后，客户 5 横岗水司公海池 seed 断言通过
docker mvn test public-pool 通过：55 个测试执行，0 失败，23 个 MySQL 集成测试默认跳过
mysql integration test public-pool 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 CustomerMysqlIntegrationTest 23 个测试通过，0 失败
docker mvn package public-pool 通过：55 个测试执行，0 失败，23 个默认跳过，jar 重新生成成功
docker build public-pool 通过：crm-server:dev 镜像重建成功
docker run public-pool 通过：crm-server-dev 容器重启成功
curl /api/health public-pool 通过：status=ok, service=crm-server
curl /api/public-pool/customers 通过：code=0, customerId=5, customerName=横岗水司, status=公海, approvalId=501, approvalStatus=待审批
contact module red test 失败符合预期：/api/contacts 返回 HTTP 404，客户树/详情缺少 nodeType
contact module focused test 通过：ContactControllerTest, CustomerControllerTest, CustomerServiceTest 共 15 个测试通过，0 失败
docker mvn test contact module 通过：57 个测试执行，0 失败，24 个 MySQL 集成测试默认跳过
mysql integration test contact module 通过：显式开启 CRM_MYSQL_INTEGRATION_TEST=true 后 CustomerMysqlIntegrationTest 24 个测试通过，0 失败
docker mvn package contact module 通过：57 个测试执行，0 失败，24 个默认跳过，jar 重新生成成功
docker build contact module 通过：crm-server:dev 镜像重建成功
docker run contact module 通过：crm-server-dev 容器重启成功
curl /api/health contact module 通过：status=ok, service=crm-server
curl /api/contacts 通过：code=0，返回 7 个 MySQL 联系人，徐耀琳包含 wechat=xyl-water、influenceLevel=影响人
curl /api/customers/tree classification 通过：返回 nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime
curl /api/customers/3 classification 通过：中心城水厂 nodeType=CUSTOMER, isRealCustomer=true, contactCount=3, latestActivityTime=2026-06-12 10:30
```

---

## English Version

### Current Goal

The backend is currently the main project risk. Phase one already completed the minimal Spring Boot health-check path.

Phase two already added the first batch of read-only customer APIs.

Phase three has delivered three read-only sub-resource APIs under customer detail.

Phase four has delivered two more read-only sub-resource APIs under customer detail to cover the remaining customer workspace detail data.

Phase five A is complete: it prepared the minimal `Mapper + MySQL` read path, only replacing the customer tree and customer detail data source.

Phase five B is complete: only moved the customer contact sub-resource from the in-memory Demo Repository to `Mapper + MySQL`.

Phase five C is complete: only moved the customer opportunity sub-resource from the in-memory Demo Repository to `Mapper + MySQL`.

Phase five D is complete: only moved the customer activity-record sub-resource from the in-memory Demo Repository to `Mapper + MySQL`, while tasks and approvals stay unchanged.

Phase five E is complete: only moved the customer task sub-resource from the in-memory Demo Repository to `Mapper + MySQL`; approvals continue to use the in-memory Demo Repository.

Phase five F is complete: only moved the customer approval sub-resource from the in-memory Demo Repository to `Mapper + MySQL`.

The current small cleanup task is complete: removed the old temporary Chinese mojibake compatibility decoding from `CustomerMapper` and restored normal `Mapper -> DTO` string mapping.

The current customer duplicate-check read-only phase is complete: added `POST /api/customers/duplicate-check`, only for duplicate lookup and input guidance. This round did not add customer creation, import, edit, or any other write API, and it did not change database seed data:

The create-activity write API phase is complete: added `POST /api/customers/{customerId}/activities` using an application-side `IdGenerator` to generate `Long` IDs and explicitly insert `crm_activity_record.id`. This round did not change schema, seed data, use `MAX(id)+1`, or switch the table to database `AUTO_INCREMENT`; it also did not expand into customer create/edit/import, real attachment upload, or login/auth work. The path `customerId` is authoritative. If `creatorId` is omitted, the backend temporarily defaults to seed user `1`; once authentication is integrated, this should come from the logged-in user.

The current public-pool read-only list phase is complete: added `GET /api/public-pool/customers`, reading only the current public-pool customer list from MySQL. This round did not implement claim, assign, recycle, or any other write operation that would change customer ownership or approval flow. Pagination is intentionally deferred; this first step follows the database contract `crm_customer.status='公海'` plus current pool records with `crm_public_pool_record.exit_time IS NULL`.

The current top-level contacts and customer-vs-organization classification phase is complete: added read-only `GET /api/contacts` and added `nodeType`, `isRealCustomer`, `contactCount`, `hasBusinessActivity`, and `latestActivityTime` to customer tree/detail DTOs. This round did not implement contact create/update/delete APIs and did not change schema, formal seed data, or current database rows.

```text
crm-server
  ↓
CrmApplication
  ↓
ApiResponse<T> / global exception handling
  ↓
CustomerController / CustomerService
  ↓
CustomerReadRepository
  ↓
CustomerMapper / MySQL or Demo Repository
  ↓
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/opportunities
GET /api/customers/{id}/activities
GET /api/customers/{id}/tasks
GET /api/customers/{id}/approvals
GET /api/contacts
POST /api/customers/duplicate-check
POST /api/customers/{customerId}/activities
GET /api/public-pool/customers
  ↓
customer tree/detail/contact/opportunity/activity/task/approval/duplicate-check/create-activity/public-pool-list/top-level-contact tests + MySQL curl verification
  ↓
Docker / Maven verification commands
```

This round only cleaned up temporary decoding code in `CustomerMapper` and ran regression verification. It did not change Controller paths, `ApiResponse<T>`, DTO field names, 404 shape, or database seed data. Database Chinese encoding repair and automatic-initialization anti-regression are complete, so Mapper now directly uses normal UTF-8 strings returned by MySQL. Regression verification confirms Chinese fields in customer detail, contacts, opportunities, activities, tasks, and approvals are still normal, and approval `target_type='客户'` queries still work.

Duplicate-check scope for this round: implemented only Controller/Service/Mapper/DTO/tests and reused `ApiResponse<T>`. Strong duplicates include customer name + parent customer, contact mobile, and unified social credit code. Weak duplicates include customer short-name fuzzy match. Missing key fields return readable `ERROR` match guidance instead of HTTP 500. Current seed has `0` non-null unified social credit code samples, so this round records it as a seed sample gap and did not patch seed data.

Create-activity scope for this round: implement only `ActivityController/CustomerController -> CustomerService(@Transactional) -> IdGenerator -> CustomerMapper.insertActivity + insertActivityContacts -> MySQL`. The activity main row and contact relation rows must commit or roll back in one transaction. Validation covers customer existence, enabled activity type, required activity time, at least one nonblank title/content, contacts belonging to the current customer, opportunity belonging to the current customer, and provided creator existence.

Create-activity implementation notes: added `ActivityRecordCreateRequest`, `ActivityRecordInsertCommand`, `ActivityRecordRepository`, `MysqlActivityRecordRepository`, `DemoActivityRecordRepository`, `IdGenerator` / `TimestampIdGenerator`, and `BadRequestException`. `CustomerService.createActivityRecord(...)` owns business validation and the transaction boundary, while `CustomerMapper` explicitly inserts the activity main row and contact relation rows. After insertion, the backend re-queries `ActivityRecordDto` so POST and GET return the same response fields. To avoid JDBC/container timezone conversion for MySQL `DATETIME`, Mapper writes business time as `yyyy-MM-dd HH:mm:ss` strings. When only `content` is provided and `title` is omitted, Service derives a title capped at 200 characters to satisfy the table schema.

Public-pool scope for this round: implement only the read path `PublicPoolController -> PublicPoolService -> PublicPoolRepository/Mapper -> MySQL`. Fields cover `customerId`, `customerName`, `customerType`, `customerSource`, `ownerName`, `status`, `lastFollowTime`, `enterReason`, `enterTime`, `enterByName`, `approvalId`, and `approvalStatus`; absent values return `null`. Claim, assign, recycle, approval-flow writes, and pagination are out of scope for this round.

Top-level contact module scope for this round: `GET /api/contacts` returns `contactId/name/mobile/wechat/title/role/influenceLevel/isPrimary/customerId/customerName/customerType/ownerName/latestActivityTime/latestActivityTitle`. Pagination and contact write APIs are deferred. Customer tree/detail DTOs now include `nodeType` (`ORGANIZATION` / `CUSTOMER`), `isRealCustomer`, `contactCount`, `hasBusinessActivity`, and `latestActivityTime`. The PM-corrected real-customer rule only counts direct business evidence: contact, activity, opportunity, task, approval, or public-pool record. `ownerUserId/ownerName`, owner-change history, and customer type such as `水厂/公司` are display/ownership/classification fields only and cannot make a node a real customer by themselves. In the current MySQL seed, `龙岗水务集团` is still `CUSTOMER` because it has direct activity/opportunity evidence, and `龙城水务` is still `CUSTOMER` because it has direct opportunity evidence; that is a seed fact, not an owner-field rule.

### Completed

| Time | Item | Result |
|---|---|---|
| 2026-06-22 15:51 | Confirmed task priority | Following the project manager's direction, prioritize the minimal backend skeleton instead of waiting on Homebrew. |
| 2026-06-22 15:51 | Rechecked local Java status | `java -version` still reports no Java Runtime. |
| 2026-06-22 15:51 | Rechecked local Maven status | `mvn -version` returns `command not found`. |
| 2026-06-22 15:51 | Rechecked Docker status | Docker `29.4.2` and Docker Compose `v5.1.3` are available. |
| 2026-06-22 15:51 | Created backend progress document | Created `docs/crm-backend-progress.md`. |
| 2026-06-22 15:53 | Wrote health check test first | Added `HealthControllerTest` to verify `GET /api/health` returns `status=ok`. |
| 2026-06-22 15:53 | Ran red verification | Ran the test through Docker Maven; it failed because `pom.xml` was missing, as expected. |
| 2026-06-22 15:55 | Created minimal backend skeleton | Added `crm-server/pom.xml`, `CrmApplication`, `HealthController`, and `application.yml`. |
| 2026-06-22 15:55 | Added Dockerized build path | Added `crm-server/Dockerfile` and `.dockerignore`. |
| 2026-06-22 15:56 | Ran Docker Maven test | Test started, but Maven Central dependency download failed with `Remote host terminated the handshake`; code tests did not run yet. |
| 2026-06-22 15:57 | Added Maven mirror settings | Added `crm-server/.mvn/settings.xml` and `maven.config` to prefer Aliyun Maven public mirror. |
| 2026-06-22 15:58 | Fixed Maven config format | The first retry found invalid `maven.config` argument formatting; split it into Maven-compatible lines. |
| 2026-06-22 15:58 | Docker Maven test passed | `mvn test` passed, with 1 `HealthControllerTest` test and 0 failures. |
| 2026-06-22 16:00 | Added backend run instructions | Added `crm-server/README.md` with local Maven, Docker Maven, Docker runtime, and health check commands. |
| 2026-06-22 16:00 | Docker Maven package passed | `mvn package` passed, 1 test passed, and `crm-server-0.1.0-SNAPSHOT.jar` was generated. |
| 2026-06-22 16:01 | Docker image build hit network issue | Build timed out while authorizing pull for `eclipse-temurin:21-jre`; application startup was not reached. |
| 2026-06-22 16:02 | Adjusted Dockerfile runtime image | Reused `maven:3.9.9-eclipse-temurin-21` as runtime stage to avoid pulling another JRE image. |
| 2026-06-22 16:03 | Simplified Dockerfile build path | Docker build dependency download was still network-sensitive, so Dockerfile now copies the packaged jar from `target`; Docker Maven command owns build/test. |
| 2026-06-22 16:04 | Fixed `.dockerignore` | Docker build found `target` was ignored and could not copy the jar; `target` is now allowed in the build context. |
| 2026-06-22 16:04 | Docker runtime image build passed | `docker build -t crm-server:dev crm-server` passed. |
| 2026-06-22 16:04 | Backend container startup passed | The `crm-server-dev` container is running, and Spring Boot/Tomcat listens on 8080. |
| 2026-06-22 16:04 | Health check HTTP verification passed | `curl http://localhost:8080/api/health` returned `{"status":"ok",...,"service":"crm-server"}`. |
| 2026-06-22 16:10 | Started backend phase two | This round adds `ApiResponse<T>`, not-found handling, customer tree, and customer detail read-only APIs. |
| 2026-06-22 16:10 | Read API requirement docs | Reviewed `docs/crm-frontend-api-requirements.md` and `docs/crm-database-api-mapping.md`; customer API JSON fields should use camelCase. |
| 2026-06-22 16:17 | Wrote customer API tests first | Added `CustomerControllerTest` for customer tree root, customer detail, and not-found error. |
| 2026-06-22 16:17 | Ran red verification | `CustomerControllerTest` failed 3 tests because customer APIs were not implemented yet, as expected. |
| 2026-06-22 16:19 | Implemented customer query chain | Added `ApiResponse<T>`, `ResourceNotFoundException`, `GlobalExceptionHandler`, customer DTOs, in-memory repository, service, and controller. |
| 2026-06-22 16:19 | Customer API tests passed | `CustomerControllerTest` passed 3 tests with 0 failures. |
| 2026-06-22 16:20 | Full backend tests passed | Docker Maven `mvn test` passed with 4 tests and 0 failures. |
| 2026-06-22 16:21 | Docker Maven package passed | `mvn package` passed with 4 tests and generated the jar successfully. |
| 2026-06-22 16:22 | Rebuilt and restarted Docker container | Rebuilt `crm-server:dev` and started `crm-server-dev` with the new jar. |
| 2026-06-22 16:22 | Health check remains intact | `curl /api/health` returned `status=ok` and `service=crm-server`. |
| 2026-06-22 16:22 | Customer tree HTTP verification passed | `curl /api/customers/tree` returned wrapped response with root customer `龙岗水务集团`. |
| 2026-06-22 16:23 | Customer detail HTTP verification passed | `curl /api/customers/3` returned wrapped response with customer `中心城水厂`. |
| 2026-06-22 16:22 | Customer not-found verification passed | `curl -i /api/customers/999` returned HTTP 404 and `{"code":404,"message":"客户不存在: 999","data":null}`. |
| 2026-06-22 16:31 | Received phase-one field scope decision | Customers/contacts support WeChat, contacts support `influenceLevel`, opportunities/tasks support `nextAction`, and `priority` uses `紧急/重要/普通`. |
| 2026-06-22 16:32 | Wrote customer WeChat field test first | Added a customer detail `wechat` assertion in `CustomerControllerTest`. |
| 2026-06-22 16:32 | Ran customer WeChat red verification | `CustomerControllerTest` failed because `$.data.wechat` did not exist, as expected. |
| 2026-06-22 16:33 | Synced customer DTO WeChat field | Added `wechat` to `CustomerDto` and in-memory demo customer data for company WeChat/customer group information. |
| 2026-06-22 16:33 | Customer WeChat field tests passed | `CustomerControllerTest` passed 3 tests with 0 failures. |
| 2026-06-22 16:33 | Full tests passed after field sync | Docker Maven `mvn test` passed with 4 tests and 0 failures. |
| 2026-06-22 16:43 | Started backend phase three | This round adds read-only contacts, activity records, and opportunities under customer detail. |
| 2026-06-22 16:50 | Wrote customer sub-resource API tests first | Added `CustomerRelatedResourceControllerTest` for customer 3 contacts, activities, opportunities, and customer 999 wrapped 404 responses. |
| 2026-06-22 16:50 | Ran customer sub-resource red verification | The new test class failed 4 tests because the three sub-resource routes are not implemented yet, as expected. |
| 2026-06-22 16:53 | Implemented customer sub-resource query chain | Added `ContactDto`, `ActivityRecordDto`, `OpportunityDto`, plus three read-only APIs in the in-memory repository, service, and controller. |
| 2026-06-22 16:53 | Customer sub-resource API tests passed | `CustomerRelatedResourceControllerTest` passed 4 tests with 0 failures. |
| 2026-06-22 16:55 | Phase-three full tests passed | Docker Maven `mvn test` passed with 8 tests and 0 failures. |
| 2026-06-22 16:55 | Phase-three package passed | Docker Maven `mvn package` passed with 8 tests and generated the jar successfully. |
| 2026-06-22 16:55 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the new jar. |
| 2026-06-22 16:55 | Phase-three HTTP verification passed | `curl /api/health`, `/api/customers/3/contacts`, `/api/customers/3/activities`, and `/api/customers/3/opportunities` returned the expected JSON. |
| 2026-06-22 16:55 | Customer sub-resource 404 verification passed | `curl -i /api/customers/999/contacts` returned HTTP 404 and `{"code":404,"message":"客户不存在: 999","data":null}`. |
| 2026-06-22 17:07 | Started backend phase four | This round adds customer task and approval read-only sub-resource APIs, still using the in-memory Demo Repository. |
| 2026-06-22 17:09 | Wrote task/approval API tests first | Added customer 3 task/approval field assertions in `CustomerRelatedResourceControllerTest` and extended customer 999 sub-resource 404 assertions. |
| 2026-06-22 17:09 | Ran task/approval red verification | The test class failed 3 of 6 tests because `/tasks` and `/approvals` routes are not implemented yet, as expected. |
| 2026-06-22 17:11 | Implemented task/approval query chain | Added `TaskDto`, `ApprovalRequestDto`, plus two read-only APIs in the in-memory repository, service, and controller. |
| 2026-06-22 17:11 | Task/approval API tests passed | `CustomerRelatedResourceControllerTest` passed 6 tests with 0 failures. |
| 2026-06-22 17:12 | Phase-four full tests passed | Docker Maven `mvn test` passed with 10 tests and 0 failures. |
| 2026-06-22 17:12 | Phase-four package passed | Docker Maven `mvn package` passed with 10 tests and generated the jar successfully. |
| 2026-06-22 17:13 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the new jar. |
| 2026-06-22 17:14 | Phase-four HTTP verification passed | `curl /api/health`, `/api/customers/3/tasks`, and `/api/customers/3/approvals` returned the expected JSON. |
| 2026-06-22 17:14 | Customer task 404 verification passed | `curl -i /api/customers/999/tasks` returned HTTP 404 and `{"code":404,"message":"客户不存在: 999","data":null}`. |
| 2026-06-22 17:22 | Started backend phase five A | This round only moves customer tree and customer detail from in-memory lists to `Mapper + MySQL`; other sub-resources remain on the in-memory Demo Repository. |
| 2026-06-22 17:27 | Read Mapper support documentation | Read sections 13.2-13.5 of `docs/crm-database-api-mapping.md`, confirming customer tree/detail SQL and `wechat_info` folding priority. |
| 2026-06-22 17:27 | Wrote customer read repository decoupling test first | Added `CustomerServiceTest` requiring `CustomerService` to read customer tree/detail through a `CustomerReadRepository` abstraction. |
| 2026-06-22 17:27 | Ran customer read repository red verification | `CustomerServiceTest` failed to compile because `CustomerReadRepository` does not exist yet and Service still depends on `DemoCustomerRepository`, as expected. |
| 2026-06-22 17:29 | Wrote MySQL integration verification test first | Added default-skipped `CustomerMysqlIntegrationTest`; when enabled it asserts customer 3 WeChat comes from database seed value `中心城项目群`. |
| 2026-06-22 17:35 | Implemented customer MySQL read path | Added `CustomerReadRepository`, `CustomerMapper`, `MysqlCustomerReadRepository`, and `DemoCustomerReadRepository`; customer tree/detail can switch to MySQL. |
| 2026-06-22 17:35 | Added JDBC/MySQL configuration | Added `spring-jdbc` and `mysql-connector-j`; runtime defaults to `host.docker.internal:3307/crm`, while tests default to the demo repository. |
| 2026-06-22 17:35 | Customer read repository tests passed | `CustomerServiceTest` passed 3 tests with 0 failures. |
| 2026-06-22 17:56 | MySQL integration tests passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 2 tests with 0 failures, and Hikari connected to MySQL. |
| 2026-06-22 17:56 | Phase five A full tests passed | Docker Maven `mvn test` passed with 15 tests run, 0 failures, and 2 MySQL integration tests skipped by default. |
| 2026-06-22 17:56 | Phase five A package passed | Docker Maven `mvn package` passed with 15 tests run, 0 failures, 2 default skips, and the jar generated successfully. |
| 2026-06-22 17:56 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the phase five A jar. |
| 2026-06-22 17:57 | Runtime API verification passed | `curl /api/health`, `/api/customers/tree`, `/api/customers/3`, and `/api/customers/999` returned the expected results. |
| 2026-06-22 17:57 | Confirmed customer tree/detail read from MySQL | `/api/customers/tree` returned the 8-customer seed hierarchy; `/api/customers/3` returned `wechat=中心城项目群`, which differs from the old in-memory demo value. |
| 2026-06-22 18:07 | Started backend phase five B | This round only moves `GET /api/customers/{id}/contacts` from the in-memory Demo Repository to MySQL; activities/opportunities/tasks/approvals stay unchanged. |
| 2026-06-22 18:07 | Read contact Mapper support docs | Read the contact list section and section 13.6 in `docs/crm-database-api-mapping.md`, confirming the `wechat`, `influenceLevel`, and `isPrimary` mappings. |
| 2026-06-22 18:09 | Wrote MySQL contact integration tests first | Added customer 3 contact field assertions and customer 999 wrapped 404 assertion to `CustomerMysqlIntegrationTest`. |
| 2026-06-22 18:09 | Ran contact MySQL red verification | Explicit MySQL integration test failed because `/api/customers/3/contacts` still returned the in-memory demo order, as expected. |
| 2026-06-22 18:12 | Implemented contact MySQL read path | Extended `CustomerReadRepository` with contact lookup, added `CustomerMapper.findContactsByCustomerId` using the documented `crm_contact` SQL, and changed the Service contact API to use the read repository. |
| 2026-06-22 18:12 | Contact MySQL integration tests passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 4 tests with 0 failures. |
| 2026-06-22 18:12 | Phase five B full tests passed | Docker Maven `mvn test` passed with 17 tests run, 0 failures, and 4 MySQL integration tests skipped by default. |
| 2026-06-22 18:13 | Phase five B package passed | Docker Maven `mvn package` passed with 17 tests run, 0 failures, 4 default skips, and the jar generated successfully. |
| 2026-06-22 18:13 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the phase five B jar. |
| 2026-06-22 18:13 | Runtime contact API verification passed | `curl /api/health`, `/api/customers/3/contacts`, and `/api/customers/999/contacts` returned the expected results. |
| 2026-06-22 18:13 | Confirmed contacts read from MySQL | `/api/customers/3/contacts` returned the MySQL ordering: primary contact `邓海波` first, and second contact `徐耀琳` with `wechat=xyl-water` and `influenceLevel=影响人`. |
| 2026-06-22 18:22 | Started backend phase five C | This round only moves `GET /api/customers/{id}/opportunities` from the in-memory Demo Repository to MySQL; activities/tasks/approvals stay unchanged. |
| 2026-06-22 18:22 | Read opportunity Mapper support docs | Read the opportunities section and section 13.8 in `docs/crm-database-api-mapping.md`, confirming the `nextAction`, `latestActivityTime`, and `winRate` mappings. |
| 2026-06-22 18:24 | Wrote MySQL opportunity integration tests first | Added customer 3 opportunity field assertions and customer 999 wrapped 404 assertion to `CustomerMysqlIntegrationTest`. |
| 2026-06-22 18:24 | Ran opportunity MySQL red verification | Explicit MySQL integration test failed because `/api/customers/3/opportunities` still returned the in-memory demo `latestActivityTime=2026-06-12 10:30`, as expected. |
| 2026-06-22 18:26 | Implemented opportunity MySQL read path | Extended `CustomerReadRepository`, added `CustomerMapper.findOpportunitiesByCustomerId` using the documented `crm_opportunity` SQL and latest activity aggregation, and changed the Service opportunity API to use the read repository. |
| 2026-06-22 18:26 | Opportunity MySQL integration tests passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 6 tests with 0 failures. |
| 2026-06-22 18:26 | Phase five C full tests passed | Docker Maven `mvn test` passed with 19 tests run, 0 failures, and 6 MySQL integration tests skipped by default. |
| 2026-06-22 18:27 | Phase five C package passed | Docker Maven `mvn package` passed with 19 tests run, 0 failures, 6 default skips, and the jar generated successfully. |
| 2026-06-22 18:27 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the phase five C jar. |
| 2026-06-22 18:27 | Runtime opportunity API verification passed | `curl /api/health`, `/api/customers/3/opportunities`, and `/api/customers/999/opportunities` returned the expected results. |
| 2026-06-22 18:27 | Confirmed opportunities read from MySQL | `/api/customers/3/opportunities` returned `latestActivityTime=2026-06-07 21:49`, different from the old in-memory demo value `2026-06-12 10:30`, and included `nextAction=补充现场设备参数和预算范围`. |
| 2026-06-22 18:37 | Started backend phase five D | This round only moves `GET /api/customers/{id}/activities` from the in-memory Demo Repository to MySQL; tasks/approvals stay unchanged. |
| 2026-06-22 18:37 | Read activity Mapper support docs | Read the activity record section and section 13.7 in `docs/crm-database-api-mapping.md`, confirming the `nextFollowTime`, `contactIds`, and `creatorName` mappings, with no activity-level `nextAction`. |
| 2026-06-22 18:40 | Wrote MySQL activity integration tests first | Added customer 3 activity field assertions and customer 999 wrapped 404 assertion to `CustomerMysqlIntegrationTest`. |
| 2026-06-22 18:40 | Ran activity MySQL red verification | Explicit MySQL integration test failed because `/api/customers/3/activities` still returned in-memory demo first activity `301`, as expected. |
| 2026-06-22 18:43 | Implemented activity MySQL read path | Extended `CustomerReadRepository`, added `CustomerMapper.findActivityRecordsByCustomerId` using two documented queries for activity rows and contact relations, and changed the Service activity API to use the read repository. |
| 2026-06-22 18:43 | Activity MySQL integration tests passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 8 tests with 0 failures. |
| 2026-06-22 18:43 | Phase five D full tests passed | Docker Maven `mvn test` passed with 21 tests run, 0 failures, and 8 MySQL integration tests skipped by default. |
| 2026-06-22 18:44 | Phase five D package passed | Docker Maven `mvn package` passed with 21 tests run, 0 failures, 8 default skips, and the jar generated successfully. |
| 2026-06-22 18:44 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the phase five D jar. |
| 2026-06-22 18:44 | Runtime activity API verification passed | `curl /api/health`, `/api/customers/3/activities`, and `/api/customers/999/activities` returned the expected results. |
| 2026-06-22 18:44 | Confirmed activities read from MySQL | `/api/customers/3/activities` returned MySQL ordering with first activity `302`; second activity `301` includes `nextFollowTime=2026-06-30 09:00` and `contactIds=[101,103]`. |
| 2026-06-22 18:47 | Post-handoff MySQL integration retest | Docker Maven explicit MySQL integration retest passed again: `CustomerMysqlIntegrationTest` ran 8 tests with 0 failures. |
| 2026-06-22 18:47 | Post-handoff full test retest | Docker Maven `mvn test` passed again: 21 tests run, 0 failures, 8 MySQL integration tests skipped by default. |
| 2026-06-22 18:48 | Post-handoff package and container retest | Docker Maven `mvn package` passed again; `crm-server:dev` was rebuilt, `crm-server-dev` was restarted, and curl verified health, customer 3 activities, and customer 999 activities 404. |
| 2026-06-22 18:58 | Started backend phase five E | This round only moves `GET /api/customers/{id}/tasks` from the in-memory Demo Repository to MySQL; approvals continue to use the in-memory Demo Repository. Database Chinese encoding has been rebuilt and fixed, but this round will not remove the old temporary decoding logic. |
| 2026-06-22 19:02 | Read task Mapper support docs | Read the task section and section 13.9 in `docs/crm-database-api-mapping.md`, confirming `priority`, `nextAction`, `opportunityId`, assigner/executor, and ordering mappings. |
| 2026-06-22 19:02 | Wrote task MySQL red tests first | Added a `CustomerServiceTest` assertion requiring tasks to use `CustomerReadRepository`; added customer 3, customer 7, and customer 999 task assertions to `CustomerMysqlIntegrationTest`. |
| 2026-06-22 19:02 | Ran task red verification | The Service test failed with 0 tasks; explicit MySQL integration for customer 7 returned an empty task array, proving tasks still used the Demo path, as expected. |
| 2026-06-22 19:04 | Implemented task MySQL read path | Extended `CustomerReadRepository`, added `CustomerMapper.findTasksByCustomerId` using documented `crm_task` SQL with `sys_user` joins, and changed the Service task API to use the read repository; approvals remain on Demo Repository. |
| 2026-06-22 19:04 | Task MySQL integration tests passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 11 tests with 0 failures. |
| 2026-06-22 19:04 | Phase five E full tests passed | Docker Maven `mvn test` passed with 25 tests run, 0 failures, and 11 MySQL integration tests skipped by default. |
| 2026-06-22 19:05 | Phase five E package passed | Docker Maven `mvn package` passed with 25 tests run, 0 failures, 11 default skips, and the jar generated successfully. |
| 2026-06-22 19:05 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the phase five E jar. |
| 2026-06-22 19:05 | Runtime task API verification passed | `curl /api/health`, `/api/customers/3/tasks`, `/api/customers/7/tasks`, and `/api/customers/999/tasks` returned the expected results. |
| 2026-06-22 19:05 | Confirmed tasks read from MySQL | `/api/customers/7/tasks` returned MySQL seed-only task `402`, with `opportunityId=null`, `priority=重要`, and `nextAction=电话询问王主任下半年预算节点`; approval API still returns Demo record `504`. |
| 2026-06-22 19:09 | Phase five E final retest | Re-ran explicit MySQL integration tests, default full tests, Docker Maven package, image rebuild, container restart, and curl verification; all passed. |
| 2026-06-22 19:18 | Started backend phase five F | This round only moves `GET /api/customers/{id}/approvals` from the in-memory Demo Repository to MySQL; approval seed should use customers `5/6/8`, and customer `3` may return an empty array due to seed differences. Do not change seed data. |
| 2026-06-22 19:20 | Read approval Mapper support docs | Read the approval section and section 13.10 in `docs/crm-database-api-mapping.md`, confirming `target_type='客户'`, `target_id`, applicant/approver, `applyTime`, and `remark` mappings. |
| 2026-06-22 19:20 | Confirmed approval seed state | Current MySQL approvals are `501 -> customer 5`, `502 -> customer 6`, and `503 -> customer 8`; `target_type` bytes are valid UTF-8, and customer `3` has no approval rows. |
| 2026-06-22 19:22 | Wrote approval red tests first | Added a `CustomerServiceTest` assertion requiring approvals to use `CustomerReadRepository`; added customer 5, customer 3, and customer 999 approval assertions to `CustomerMysqlIntegrationTest`. |
| 2026-06-22 19:22 | Ran approval red verification | The Service test failed with 0 approvals; explicit MySQL integration for customer 5 returned an empty approval array, proving approvals still used the Demo path, as expected. |
| 2026-06-22 19:25 | Implemented approval MySQL read path | Extended `CustomerReadRepository`, added `CustomerMapper.findApprovalsByCustomerId` using documented `crm_approval_request` SQL with `sys_user` joins, and changed the Service approval API to use the read repository. |
| 2026-06-22 19:25 | Approval MySQL focused tests passed | Explicit MySQL focused tests verified customer 5 approval, customer 3 empty array, and customer 999 wrapped 404: 3 tests passed with 0 failures. |
| 2026-06-22 19:26 | Phase five F MySQL integration tests passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 14 tests with 0 failures. |
| 2026-06-22 19:26 | Phase five F full tests passed | Docker Maven `mvn test` passed with 29 tests run, 0 failures, and 14 MySQL integration tests skipped by default. |
| 2026-06-22 19:26 | Phase five F package passed | Docker Maven `mvn package` passed with 29 tests run, 0 failures, 14 default skips, and the jar generated successfully. |
| 2026-06-22 19:27 | Backend container rebuilt and restarted | Rebuilt `crm-server:dev` and started `crm-server-dev` with the phase five F jar. |
| 2026-06-22 19:27 | Runtime approval API verification passed | `curl /api/health`, `/api/customers/5/approvals`, `/api/customers/3/approvals`, and `/api/customers/999/approvals` returned the expected results. |
| 2026-06-22 19:27 | Confirmed approvals read from MySQL | `/api/customers/5/approvals` returned MySQL seed approval `501`; `/api/customers/3/approvals` returned an empty array, confirming old Demo customer 3 approval is no longer used as the data source. |
| 2026-06-22 19:35 | Started temporary mojibake decoding cleanup | This round removes old compatibility logic such as `decodeMojibake`, `toOriginalBytes`, and `toWindows1252Byte` from `CustomerMapper`; no API contract or seed changes. |
| 2026-06-22 19:39 | Added cleanup guard test | Added `CustomerMapperCleanupTest` and verified red first: the failure was caused by old decoding methods, call sites, and temporary encoding classes still existing in `CustomerMapper`. |
| 2026-06-22 19:40 | Removed old decoding logic | Removed `decodeMojibake`, `toOriginalBytes`, `toWindows1252Byte`, and related imports; all RowMapper string fields now directly use `resultSet.getString(...)`. |
| 2026-06-22 19:41 | Cleanup guard test passed | `CustomerMapper.java` no longer contains old decoding symbols; `CustomerMapperCleanupTest` passed 1 test with 0 failures. |
| 2026-06-22 19:41 | MySQL Chinese regression passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 14 tests with 0 failures, covering Chinese fields in customer detail, contacts, opportunities, activities, tasks, and approvals. |
| 2026-06-22 19:41 | Default full tests passed | Docker Maven `mvn test` passed with 30 tests run, 0 failures, and 14 MySQL integration tests skipped by default. |
| 2026-06-22 19:42 | Docker Maven package passed | `mvn package` passed with 30 tests run, 0 failures, 14 default skips, and the jar regenerated successfully. |
| 2026-06-22 19:42 | Container regression verification passed | Rebuilt `crm-server:dev`, restarted `crm-server-dev`, and verified `curl /api/health`, `/api/customers/3`, `/api/customers/3/contacts`, `/api/customers/5/approvals`, and `/api/customers/999/approvals`. |
| 2026-06-22 19:42 | Confirmed Chinese fields did not regress | Runtime APIs returned normal Chinese values such as `中心城水厂`, `中心城项目群`, `邓海波`, `徐耀琳`, `影响人`, `领取公海客户`, and `近期与横岗水司有联系，申请领取继续跟进。`. |
| 2026-06-22 20:04 | Started customer duplicate-check read-only phase | This round implements `POST /api/customers/duplicate-check`, limited to Controller/Service/Mapper/DTO/tests; no seed changes and no create/import/edit write APIs. |
| 2026-06-22 20:04 | Read duplicate-check Mapper support docs | Read section 10.1 of `docs/crm-database-api-mapping.md`, confirming strong/weak duplicate rules, request/response DTO suggestions, SQL queries, and the credit-code seed sample gap. |
| 2026-06-22 20:08 | Wrote duplicate-check red tests first | Added `CustomerDuplicateCheckControllerTest` and extended `CustomerMysqlIntegrationTest`; red result was HTTP 405 for `POST /api/customers/duplicate-check`, proving the endpoint was not implemented yet. |
| 2026-06-22 20:16 | Implemented duplicate-check read path | Added `CustomerDuplicateCheckRequest`, `CustomerDuplicateCheckResponse`, `CustomerDuplicateMatchDto`; extended `CustomerController`, `CustomerService`, `CustomerReadRepository`, `CustomerMapper`, and MySQL/Demo repositories. |
| 2026-06-22 20:17 | Default duplicate-check focused tests passed | Docker Maven focused test `CustomerDuplicateCheckControllerTest,CustomerServiceTest` passed 8 tests with 0 failures. |
| 2026-06-22 20:17 | MySQL duplicate-check focused tests passed | Explicit MySQL duplicate-check tests passed 7 tests covering name+parent, mobile, short-name weak match, no duplicate, missing fields, self exclusion, and missing customerId. |
| 2026-06-22 20:18 | Full MySQL integration tests passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, `CustomerMysqlIntegrationTest` passed 21 tests with 0 failures. |
| 2026-06-22 20:18 | Default full tests passed | Docker Maven `mvn test` passed with 40 tests run, 0 failures, and 21 MySQL integration tests skipped by default. |
| 2026-06-22 20:18 | Docker Maven package passed | `mvn package` passed with 40 tests run, 0 failures, 21 default skips, and the jar regenerated successfully. |
| 2026-06-22 20:19 | Container rebuild and curl verification passed | Rebuilt `crm-server:dev`, restarted `crm-server-dev`, and verified `/api/health` plus `/api/customers/duplicate-check` strong, weak, no-duplicate, missing-field, self-exclusion, missing-customerId, and credit-code no-hit samples. |
| 2026-06-22 20:19 | Confirmed credit-code seed gap | Unified social credit code field and query path are implemented, but current MySQL seed has 0 non-null samples; curl with any credit code returns no duplicate, and this round did not change seed data. |
| 2026-06-22 20:39 | Started create-activity write API phase | This round implements `POST /api/customers/{customerId}/activities`; it uses application-side Long ID generation, does not change schema/seed, does not use `MAX(id)+1`, does not switch to `AUTO_INCREMENT`, and does not expand into other write APIs. |
| 2026-06-22 20:46 | Create-activity red tests verified | Default tests first failed on missing `IdGenerator` / POST write path, proving the new endpoint was not implemented yet. |
| 2026-06-22 20:55 | Default focused create-activity tests passed | `CustomerServiceTest` + `CustomerRelatedResourceControllerTest` passed, covering successful creation, field validation, missing customer, contact not under customer, opportunity not under customer, and default `creatorId=1`. |
| 2026-06-22 20:56 | MySQL create-activity integration fix completed | The first integration run found DATETIME timezone drift caused by `Timestamp`; Mapper now writes business time as strings, and `CustomerMysqlIntegrationTest` passed 22 tests. |
| 2026-06-22 21:01 | Added derived-title boundary test | Verified red first for content-only requests deriving a title longer than 200 characters, then capped derived titles at 200 characters to avoid database length errors. |
| 2026-06-22 21:02 | Default full tests passed | Docker Maven `mvn test` passed with 53 tests run, 0 failures, and 22 MySQL integration tests skipped by default. |
| 2026-06-22 21:02 | Docker Maven package passed | `mvn package` passed with 53 tests run, 0 failures, 22 default skips, and the jar regenerated successfully. |
| 2026-06-22 21:03 | Container rebuild and create-activity curl verification passed | Rebuilt `crm-server:dev`, restarted `crm-server-dev`; `/api/health` passed; `POST /api/customers/3/activities` wrote successfully and was readable through GET, then the inserted data was cleaned up; invalid activity type, contact not under customer, and customer 999 returned wrapped 400/404 JSON. |
| 2026-06-22 21:03 | Create-activity database cleanup confirmed | The activity row and contact relation rows created by the curl success sample were deleted, and MySQL confirmed 0 residual rows. |
| 2026-06-23 09:45 | Started public-pool read-only list phase | This round adds `GET /api/public-pool/customers`, reads MySQL only, and does not implement claim/assign/recycle write operations or approval-flow changes. |
| 2026-06-23 10:16 | Public-pool endpoint red test verified | `PublicPoolControllerTest` failed with HTTP 404, proving `/api/public-pool/customers` was not implemented yet. |
| 2026-06-23 10:21 | Implemented public-pool read path | Added `PublicPoolCustomerDto`, `PublicPoolController`, `PublicPoolService`, `PublicPoolRepository`, `DemoPublicPoolRepository`, `MysqlPublicPoolRepository`, and `PublicPoolMapper`. |
| 2026-06-23 10:21 | Default public-pool focused test passed | Docker Maven `PublicPoolControllerTest` passed with 1 test and 0 failures, using Demo Repository by default and not depending on MySQL. |
| 2026-06-23 10:25 | Public-pool MySQL focused integration test passed | With `CRM_MYSQL_INTEGRATION_TEST=true`, seed customer 5 `横岗水司` public-pool assertions passed. |
| 2026-06-23 10:26 | Public-pool full regression passed | Default `mvn test` passed with 55 tests run, 0 failures, and 23 MySQL integration tests skipped by default; explicit MySQL `CustomerMysqlIntegrationTest` passed with 23 tests and 0 failures. |
| 2026-06-23 10:27 | Public-pool package passed | Docker Maven `mvn package` passed with 55 tests run, 0 failures, 23 default skips, and the jar regenerated successfully. |
| 2026-06-23 10:37 | Backend container rebuilt and restarted | `crm-server:dev` image rebuilt successfully; `crm-server-dev` is running the new jar on host port `8080`. |
| 2026-06-23 10:41 | Public-pool runtime curl verification passed | `/api/health` returned `status=ok`; `/api/public-pool/customers` returned MySQL seed customer 5 `横岗水司`, `status=公海`, `enterReason=Excel导入后暂未分配负责人`, `approvalId=501`, and `approvalStatus=待审批`. |
| 2026-06-23 11:33 | Started top-level contacts and customer-vs-organization classification phase | This round adds `GET /api/contacts` and adds `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime` to customer tree/detail DTOs; read-only only, with no contact write API and no schema/seed/current-DB changes. |
| 2026-06-23 11:49 | Contact module and customer classification red tests verified | `ContactControllerTest` first failed with `/api/contacts` HTTP 404; `CustomerControllerTest` first failed because customer tree/detail lacked `nodeType`, proving the new behavior was not implemented yet. |
| 2026-06-23 11:55 | Implemented top-level contact read path | Added package `com.company.crm.contact`: `ContactListItemDto`, `ContactController`, `ContactService`, `ContactRepository`, `DemoContactRepository`, `MysqlContactRepository`, and `ContactMapper`. |
| 2026-06-23 11:55 | Extended customer tree/detail classification fields | Added `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime` to `CustomerDto`, `CustomerTreeNodeDto`, `CustomerMapper`, and demo data. Mapper derives classification from contact/activity/opportunity/task/approval/public-pool aggregates; owner fields are excluded. |
| 2026-06-23 11:55 | Default focused tests passed | Docker Maven `ContactControllerTest,CustomerControllerTest,CustomerServiceTest` passed 15 tests with 0 failures. |
| 2026-06-23 12:20 | Default full tests and MySQL integration tests passed | Default Docker Maven `mvn test` passed with 57 tests run, 0 failures, and 24 MySQL integration tests skipped by default; explicit `CRM_MYSQL_INTEGRATION_TEST=true` `CustomerMysqlIntegrationTest` passed 24 tests with 0 failures. |
| 2026-06-23 12:20 | Package and container rebuild passed | Docker Maven `mvn package` passed with 57 tests run, 0 failures, and 24 default skips; `crm-server:dev` image rebuilt and `crm-server-dev` restarted successfully. |
| 2026-06-23 14:43 | Runtime curl verification for contacts and customer classification passed | `/api/health` returned `status=ok`; `/api/contacts` returned 7 MySQL contacts including `徐耀琳 wechat=xyl-water influenceLevel=影响人`; `/api/customers/tree` and `/api/customers/3` returned `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime`. |

### In Progress

| Item | Current Action |
|---|---|
| Keep backend health container available | Current container name is `crm-server-dev`, host port `8080`. |
| Keep current backend container available | Current container name is `crm-server-dev`, host port `8080`; customer tree/detail/contacts/opportunities/activities/tasks/approvals/public-pool list all read from MySQL. |

### Blockers

| Blocker | Impact | Handling |
|---|---|---|
| Local Java Runtime is unavailable | Cannot run local `mvn test` or `mvn spring-boot:run`. | Use a Docker Maven image for build and test. |
| Local Maven is unavailable | Cannot run local Maven commands. | Provide Docker verification commands and Maven Wrapper path. |
| Maven Central handshake interrupted | The first Docker Maven test could not resolve all dependencies. | Add project Maven mirror settings and mount `.m2` cache before retrying. |
| Docker Hub runtime image pull timed out | `docker build` could not pull `eclipse-temurin:21-jre` metadata. | Temporarily use the already pulled `maven:3.9.9-eclipse-temurin-21` image as runtime stage. |
| Maven download inside Docker build is unstable | The build stage cannot reuse the already verified host `.m2` cache, and dependency download hit another handshake failure. | Dockerfile only runs the packaged jar; build/test remain in the Docker Maven command. |
| Customer 3 approval empty-state integration risk | MySQL approval seed data belongs to customers `5/6/8`, while the old Demo approval was under customer `3`. After migration, customer `3` returns an empty approval array. | Use real seed results and do not change seed data; frontend/QA should expect customer `3` approval empty state or switch to customers `5/6/8` to verify approval data. |

### Next Steps

1. All customer detail read-only sub-resources now have Mapper + MySQL read paths; next steps can move to API integration and QA regression.
2. Keep Controller, `ApiResponse<T>`, and customer-not-found 404 response shape unchanged while replacing the Repository/Mapper layer.
3. The cleanup round for old temporary Chinese compatibility decoding in `CustomerMapper` is complete, with MySQL integration tests and curl regression confirming Chinese fields did not regress.
4. The customer duplicate-check read-only API is delivered, so the frontend duplicate-check button can use real backend data. Before global lists or write APIs, continue using small Mapper/Service/Controller contract validations.
5. The create-activity write API is delivered. The frontend create-activity form can call `POST /api/customers/{customerId}/activities`; body fields can include `contactIds/activityType/activityTime/title/content/nextFollowTime/opportunityId/creatorId/activityPurpose/customerFeedback/followResult/locationText`.
6. The public-pool read-only list API is delivered. Frontend `PublicPool.vue` can integrate `GET /api/public-pool/customers` with real backend data.
7. The top-level contacts API and customer-vs-organization classification fields are delivered. The frontend contact module can integrate `GET /api/contacts`; customer tree/detail can use `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime` to distinguish organization directory nodes from real customers.
8. Recommended next step: frontend integration and QA regression. When login/auth is added later, replace the temporary `creatorId=1` default with the authenticated user id.

### Verification Record

```text
java -version           failed: Unable to locate a Java Runtime
mvn -version            failed: command not found
docker --version        passed: Docker version 29.4.2
docker compose version  passed: Docker Compose version v5.1.3
docker maven red test   failed as expected: MissingProjectException, missing pom.xml
docker mvn test         failed: dependency download handshake interrupted before tests ran
docker mvn test retry   failed: invalid maven.config argument format, fixed
docker mvn test retry2  passed: 1 test passed, 0 failures
docker mvn package      passed: 1 test passed, jar generated successfully
docker build            failed: auth timeout pulling eclipse-temurin:21-jre
docker build retry      failed: dependency download handshake interrupted inside Docker build
docker build retry2     failed: `.dockerignore` excluded the target jar, fixed
docker build retry3     passed: crm-server:dev image built successfully
docker run              passed: crm-server-dev container started successfully
curl /api/health        passed: returned status=ok, service=crm-server
customer api red test   failed as expected: 3 tests failed because APIs were not implemented yet
customer api green test passed: 3 tests passed, 0 failures
docker mvn test         passed: 4 tests passed, 0 failures
docker mvn package      passed: 4 tests passed, jar generated successfully
docker build            passed: crm-server:dev image rebuilt successfully
docker run              passed: crm-server-dev container started successfully
curl /api/health        passed: status=ok, service=crm-server
curl /api/customers/tree passed: code=0, root customer=龙岗水务集团
curl /api/customers/3   passed: code=0, customerName=中心城水厂
curl /api/customers/999 passed: HTTP 404, code=404, message=客户不存在: 999
customer wechat red test failed as expected: customer detail was missing data.wechat
customer wechat green test passed: 3 customer API tests passed, 0 failures
docker mvn test after field sync passed: 4 tests passed, 0 failures
customer sub-resource red test failed as expected: 4 tests failed because routes are not implemented yet
customer sub-resource green test passed: 4 tests passed, 0 failures
docker mvn test phase3 passed: 8 tests passed, 0 failures
docker mvn package phase3 passed: 8 tests passed, jar generated successfully
docker build phase3 passed: crm-server:dev image rebuilt successfully
docker run phase3 passed: crm-server-dev container started successfully
curl /api/health phase3 passed: status=ok, service=crm-server
curl /api/customers/3/contacts passed: code=0, first contact wechat=xyl-water, influenceLevel=影响人
curl /api/customers/3/activities passed: code=0, activity nextFollowTime=2026-06-30 09:00
curl /api/customers/3/opportunities passed: code=0, first opportunity nextAction=补充现场设备参数和预算范围
curl /api/customers/999/contacts passed: HTTP 404, code=404, message=客户不存在: 999
customer task/approval red test failed as expected: 3 of 6 tests failed because task/approval routes are not implemented yet
customer task/approval green test passed: 6 tests passed, 0 failures
docker mvn test phase4 passed: 10 tests passed, 0 failures
docker mvn package phase4 passed: 10 tests passed, jar generated successfully
docker build phase4 passed: crm-server:dev image rebuilt successfully
docker run phase4 passed: crm-server-dev container started successfully
curl /api/health phase4 passed: status=ok, service=crm-server
curl /api/customers/3/tasks passed: code=0, priority=紧急, nextAction=补充预算范围和现场设备参数
curl /api/customers/3/approvals passed: code=0, applyTime=2026-06-22 10:15, status=待审批
curl /api/customers/999/tasks passed: HTTP 404, code=404, message=客户不存在: 999
customer read repository red test failed as expected: CustomerReadRepository is missing and Service still depends directly on DemoCustomerRepository
customer service repository green test passed: 3 tests passed, 0 failures
docker mvn test phase5A passed: 15 tests run, 0 failures, 2 MySQL integration tests skipped by default
mysql integration test phase5A passed: with CRM_MYSQL_INTEGRATION_TEST=true, 2 tests passed with 0 failures
docker mvn package phase5A passed: 15 tests run, 0 failures, 2 default skips, jar generated successfully
docker build phase5A passed: crm-server:dev image rebuilt successfully
docker run phase5A passed: crm-server-dev container started successfully
curl /api/health phase5A passed: status=ok, service=crm-server
curl /api/customers/tree phase5A passed: code=0, returned the 8-customer database seed hierarchy
curl /api/customers/3 phase5A passed: customerName=中心城水厂, wechat=中心城项目群
curl /api/customers/999 phase5A passed: HTTP 404, code=404, message=客户不存在: 999
mysql contact integration red test phase5B failed as expected: /api/customers/3/contacts still returned in-memory demo order, first contact was 徐耀琳
mysql integration test phase5B passed: with CRM_MYSQL_INTEGRATION_TEST=true, 4 tests passed with 0 failures
docker mvn test phase5B passed: 17 tests run, 0 failures, 4 MySQL integration tests skipped by default
docker mvn package phase5B passed: 17 tests run, 0 failures, 4 default skips, jar generated successfully
docker build phase5B passed: crm-server:dev image rebuilt successfully
docker run phase5B passed: crm-server-dev container started successfully
curl /api/health phase5B passed: status=ok, service=crm-server
curl /api/customers/3/contacts phase5B passed: code=0, first contact=邓海波, second contact wechat=xyl-water, influenceLevel=影响人
curl /api/customers/999/contacts phase5B passed: HTTP 404, code=404, message=客户不存在: 999
mysql opportunity integration red test phase5C failed as expected: /api/customers/3/opportunities still returned in-memory demo latestActivityTime=2026-06-12 10:30
mysql integration test phase5C passed: with CRM_MYSQL_INTEGRATION_TEST=true, 6 tests passed with 0 failures
docker mvn test phase5C passed: 19 tests run, 0 failures, 6 MySQL integration tests skipped by default
docker mvn package phase5C passed: 19 tests run, 0 failures, 6 default skips, jar generated successfully
docker build phase5C passed: crm-server:dev image rebuilt successfully
docker run phase5C passed: crm-server-dev container started successfully
curl /api/health phase5C passed: status=ok, service=crm-server
curl /api/customers/3/opportunities phase5C passed: code=0, nextAction=补充现场设备参数和预算范围, latestActivityTime=2026-06-07 21:49
curl /api/customers/999/opportunities phase5C passed: HTTP 404, code=404, message=客户不存在: 999
mysql activity integration red test phase5D failed as expected: /api/customers/3/activities still returned in-memory demo first activity 301
mysql integration test phase5D passed: with CRM_MYSQL_INTEGRATION_TEST=true, 8 tests passed with 0 failures
docker mvn test phase5D passed: 21 tests run, 0 failures, 8 MySQL integration tests skipped by default
docker mvn package phase5D passed: 21 tests run, 0 failures, 8 default skips, jar generated successfully
docker build phase5D passed: crm-server:dev image rebuilt successfully
docker run phase5D passed: crm-server-dev container started successfully
curl /api/health phase5D passed: status=ok, service=crm-server
curl /api/customers/3/activities phase5D passed: code=0, first activity=302, second activity nextFollowTime=2026-06-30 09:00, contactIds=[101,103]
curl /api/customers/999/activities phase5D passed: HTTP 404, code=404, message=客户不存在: 999
mysql integration retest phase5D passed: with CRM_MYSQL_INTEGRATION_TEST=true, 8 tests passed with 0 failures
docker mvn test retest phase5D passed: 21 tests run, 0 failures, 8 MySQL integration tests skipped by default
docker mvn package retest phase5D passed: 21 tests run, 0 failures, 8 default skips, jar generated successfully
docker build retest phase5D passed: crm-server:dev image rebuilt successfully
docker run retest phase5D passed: crm-server-dev container restarted successfully
curl /api/health retest phase5D passed: status=ok, service=crm-server
curl /api/customers/3/activities retest phase5D passed: first activity=302, second activity nextFollowTime=2026-06-30 09:00, contactIds=[101,103]
curl /api/customers/999/activities retest phase5D passed: HTTP 404, code=404, message=客户不存在: 999
customer tasks service red test phase5E failed as expected: Service still used Demo Repository and returned 0 tasks
mysql task integration red test phase5E failed as expected: /api/customers/7/tasks still returned an empty array
customer tasks service green test phase5E passed: Service task API now uses CustomerReadRepository
mysql task integration focused phase5E passed: customer 3/7/999 task tests passed, 0 failures
mysql integration test phase5E passed: with CRM_MYSQL_INTEGRATION_TEST=true, 11 tests passed with 0 failures
docker mvn test phase5E passed: 25 tests run, 0 failures, 11 MySQL integration tests skipped by default
docker mvn package phase5E passed: 25 tests run, 0 failures, 11 default skips, jar generated successfully
docker build phase5E passed: crm-server:dev image rebuilt successfully
docker run phase5E passed: crm-server-dev container restarted successfully
curl /api/health phase5E passed: status=ok, service=crm-server
curl /api/customers/3/tasks phase5E passed: task 401, priority=紧急, nextAction=补充预算范围和现场设备参数, opportunityId=201
curl /api/customers/7/tasks phase5E passed: MySQL seed-only task 402, priority=重要, opportunityId=null
curl /api/customers/999/tasks phase5E passed: HTTP 404, code=404, message=客户不存在: 999
curl /api/customers/3/approvals phase5E passed: still returned Demo approval 504, so approvals were not migrated
mysql integration final retest phase5E passed: with CRM_MYSQL_INTEGRATION_TEST=true, 11 tests passed with 0 failures
docker mvn test final retest phase5E passed: 25 tests run, 0 failures, 11 MySQL integration tests skipped by default
docker mvn package final retest phase5E passed: 25 tests run, 0 failures, 11 default skips, jar generated successfully
docker build/run final retest phase5E passed: crm-server:dev image rebuilt successfully and crm-server-dev container restarted successfully
curl final retest phase5E passed: /api/health, /api/customers/3/tasks, /api/customers/7/tasks, /api/customers/999/tasks, and /api/customers/3/approvals matched expectations
customer approvals service red test phase5F failed as expected: Service still used Demo Repository and returned 0 approvals
mysql approval integration red test phase5F failed as expected: /api/customers/5/approvals still returned an empty array
customer approvals service green test phase5F passed: Service approval API now uses CustomerReadRepository
mysql approval integration focused phase5F passed: customer 5/3/999 approval tests passed, 0 failures
mysql integration test phase5F passed: with CRM_MYSQL_INTEGRATION_TEST=true, 14 tests passed with 0 failures
docker mvn test phase5F passed: 29 tests run, 0 failures, 14 MySQL integration tests skipped by default
docker mvn package phase5F passed: 29 tests run, 0 failures, 14 default skips, jar generated successfully
docker build phase5F passed: crm-server:dev image rebuilt successfully
docker run phase5F passed: crm-server-dev container restarted successfully
curl /api/health phase5F passed: status=ok, service=crm-server
curl /api/customers/5/approvals phase5F passed: approval 501, approvalType=领取公海客户, status=待审批, applicantName=肖又兵
curl /api/customers/3/approvals phase5F passed: code=0, data=[]
curl /api/customers/999/approvals phase5F passed: HTTP 404, code=404, message=客户不存在: 999
customer mapper cleanup red test failed as expected: CustomerMapperCleanupTest found old decoding symbols still existed in CustomerMapper
customer mapper cleanup green test passed: CustomerMapperCleanupTest passed 1 test with 0 failures
rg CustomerMapper cleanup passed: CustomerMapper.java no longer contains decodeMojibake/toOriginalBytes/toWindows1252Byte or related temporary symbols
mysql integration test cleanup passed: with CRM_MYSQL_INTEGRATION_TEST=true, 14 tests passed with 0 failures
docker mvn test cleanup passed: 30 tests run, 0 failures, 14 MySQL integration tests skipped by default
docker mvn package cleanup passed: 30 tests run, 0 failures, 14 default skips, jar generated successfully
docker build cleanup passed: crm-server:dev image rebuilt successfully
docker run cleanup passed: crm-server-dev container restarted successfully
curl /api/health cleanup passed: status=ok, service=crm-server
curl /api/customers/3 cleanup passed: customerName=中心城水厂, wechat=中心城项目群, Chinese text remained normal
curl /api/customers/3/contacts cleanup passed: contacts 邓海波/徐耀琳 remained normal, wechat=xyl-water, influenceLevel=影响人
curl /api/customers/5/approvals cleanup passed: approval 501, approvalType=领取公海客户, reason=近期与横岗水司有联系，申请领取继续跟进。
curl /api/customers/999/approvals cleanup passed: HTTP 404, code=404, message=客户不存在: 999
duplicate-check red test failed as expected: POST /api/customers/duplicate-check returned 405 because the endpoint was not implemented yet
duplicate-check focused test passed: CustomerDuplicateCheckControllerTest + CustomerServiceTest passed 8 tests with 0 failures
duplicate-check mysql focused test passed: explicit MySQL duplicate-check tests passed 7 tests covering strong/weak/no duplicate/missing fields/self exclusion/missing customerId
mysql integration test duplicate-check passed: with CRM_MYSQL_INTEGRATION_TEST=true, 21 tests passed with 0 failures
docker mvn test duplicate-check passed: 40 tests run, 0 failures, 21 MySQL integration tests skipped by default
docker mvn package duplicate-check passed: 40 tests run, 0 failures, 21 default skips, jar generated successfully
docker build duplicate-check passed: crm-server:dev image rebuilt successfully
docker run duplicate-check passed: crm-server-dev container restarted successfully
curl /api/health duplicate-check passed: status=ok, service=crm-server
curl duplicate-check name+parent passed: 中心城水厂 + parentCustomerId=2 hit customer 3 with duplicateLevel=STRONG
curl duplicate-check mobile passed: 13713917218 hit customer 3 / contact 101 徐耀琳 with duplicateLevel=STRONG
curl duplicate-check shortName passed: 中心 hit customer 3 with duplicateLevel=WEAK
curl duplicate-check no match passed: new-customer sample returned hasStrongDuplicate=false, hasWeakDuplicate=false, matches=[]
curl duplicate-check missing fields passed: missing parent customer returned an ERROR match instead of HTTP 500
curl duplicate-check exclude self passed: customerId=3 excluded itself and returned no duplicate
curl duplicate-check credit code seed gap passed: arbitrary credit code returned no hit; current seed has 0 non-null credit-code samples and seed data was not changed
public-pool red test failed as expected: GET /api/public-pool/customers returned HTTP 404 because the endpoint was not implemented yet
public-pool focused test passed: PublicPoolControllerTest passed 1 test with 0 failures
public-pool mysql focused test passed: with CRM_MYSQL_INTEGRATION_TEST=true, seed customer 5 横岗水司 public-pool assertions passed
docker mvn test public-pool passed: 55 tests run, 0 failures, 23 MySQL integration tests skipped by default
mysql integration test public-pool passed: with CRM_MYSQL_INTEGRATION_TEST=true, CustomerMysqlIntegrationTest passed 23 tests with 0 failures
docker mvn package public-pool passed: 55 tests run, 0 failures, 23 default skips, jar regenerated successfully
docker build public-pool passed: crm-server:dev image rebuilt successfully
docker run public-pool passed: crm-server-dev container restarted successfully
curl /api/health public-pool passed: status=ok, service=crm-server
curl /api/public-pool/customers passed: code=0, customerId=5, customerName=横岗水司, status=公海, approvalId=501, approvalStatus=待审批
contact module red test failed as expected: /api/contacts returned HTTP 404, and customer tree/detail lacked nodeType
contact module focused test passed: ContactControllerTest, CustomerControllerTest, and CustomerServiceTest passed 15 tests with 0 failures
docker mvn test contact module passed: 57 tests run, 0 failures, 24 MySQL integration tests skipped by default
mysql integration test contact module passed: with CRM_MYSQL_INTEGRATION_TEST=true, CustomerMysqlIntegrationTest passed 24 tests with 0 failures
docker mvn package contact module passed: 57 tests run, 0 failures, 24 default skips, jar regenerated successfully
docker build contact module passed: crm-server:dev image rebuilt successfully
docker run contact module passed: crm-server-dev container restarted successfully
curl /api/health contact module passed: status=ok, service=crm-server
curl /api/contacts passed: code=0, returned 7 MySQL contacts, including 徐耀琳 with wechat=xyl-water and influenceLevel=影响人
curl /api/customers/tree classification passed: returned nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime
curl /api/customers/3 classification passed: 中心城水厂 returned nodeType=CUSTOMER, isRealCustomer=true, contactCount=3, latestActivityTime=2026-06-12 10:30
```

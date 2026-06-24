# CRM 数据库与环境说明

## 当前结论

本项目当前前端原型已经能运行，后端尚未正式编码。数据库环境先使用 Docker Compose 启动 MySQL 8.4，并把前端 `demoData.ts` 中的客户、联系人、活动记录、销售机会、任务、审批落成真实表和初始化数据。

你可以把它理解成先把 Java 后端中的 `Mapper` 依赖准备好：后端 `CustomerController -> CustomerService -> CustomerMapper -> MySQL` 这条链路里，目前先完成最后的 MySQL。

## 本机环境状态

已确认可用：

```text
Docker
Docker Compose
Node.js / npm
```

暂未安装：

```text
Java Runtime
Maven
mysql 本机客户端
```

所以数据库使用 Docker 内置的 MySQL 客户端验证，后端 Java 编译运行需要后续安装 JDK 21+ 和 Maven，或另外补后端 Docker 构建环境。

## 数据库连接信息

```text
host: 127.0.0.1
port: 3307
database: crm
username: crm_app
password: crm_app_123456
root password: crm_root_123456
```

Spring Boot 后续可使用：

```properties
spring.datasource.url=jdbc:mysql://127.0.0.1:3307/crm?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=crm_app
spring.datasource.password=crm_app_123456
```

## 启动数据库

在项目根目录执行：

```bash
docker compose up -d crm-mysql
```

查看状态：

```bash
docker compose ps
```

执行验收 SQL：

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 < database/verify/smoke.sql
```

停止数据库：

```bash
docker compose down
```

如果要清空数据库并重新执行初始化脚本：

```bash
docker compose down -v
docker compose up -d crm-mysql
```

## 已创建的核心表

```text
sys_user
sys_dict_type
sys_dict_item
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
```

## 和前端模拟数据的对应关系

```text
crm-web/src/domain/types.ts
├─ Customer          -> crm_customer
├─ Contact           -> crm_contact
├─ ActivityRecord    -> crm_activity_record + crm_activity_contact_rel
├─ Opportunity       -> crm_opportunity
├─ TaskItem          -> crm_task
└─ ApprovalRequest   -> crm_approval_request
```

前端里的 `ownerName`、`creatorName`、`applicantName`、`approverName` 在数据库中使用 `sys_user.id` 关联。比如 `侯志刚` 对应 `sys_user.id = 3`。

## 后端接入建议

一期后端可以先按单体 Spring Boot 分层：

```text
CustomerController
  -> CustomerService
  -> CustomerMapper
  -> crm_customer / crm_contact / crm_activity_record / crm_opportunity
```

建议优先实现这些只读接口，让前端从 mock 数据切到真实接口：

```text
GET /api/customers/tree
GET /api/customers/{id}
GET /api/customers/{id}/contacts
GET /api/customers/{id}/activities
GET /api/customers/{id}/opportunities
GET /api/customers/{id}/tasks
GET /api/customers/{id}/approvals
```

后续再做新增、编辑、查重、审批流转。

## 注意事项

- MySQL 映射端口使用 `3307`，避免和本机可能已有的 `3306` 冲突。
- 初始化 SQL 只在 Docker volume 第一次创建时自动执行。
- 如果修改了 `database/init/*.sql`，需要执行 `docker compose down -v` 后再启动，才能重新初始化。
- 当前 schema 使用中文业务字典值，方便和前端原型、字段文档直接对齐。后续如果需要国际化或更强约束，可以改成枚举编码加字典展示文本。

# Backend PM Status / 后端短状态

## 最后更新时间

2026-06-23 16:58 CST

## 当前状态

后端线程已完成 BUG-CRM-004 修复：`GET /api/contacts` 现在支持 `customerId` 和 `keyword` 查询参数过滤。运行态后端容器为 `crm-server-dev`，本机端口 `8080`。

## 当前目标

优先收敛 QA 发现的联系人一级模块过滤缺陷；本轮只修复读取过滤，不扩展联系人写接口、权限或分页。

## 总计划

1. 先保证 Spring Boot 最小链路和统一响应稳定。
2. 再把客户工作台只读接口逐步从 Demo Repository 切到 `Mapper + MySQL`。
3. 然后小步补只读全局模块和低风险写接口。
4. 后续再进入联系人/客户/公海等写操作、登录权限和生产化能力。

## 已完成

- 后端骨架：`crm-server`、Docker 化构建运行、`GET /api/health`。
- 基础能力：`ApiResponse<T>`、统一异常处理、客户不存在 404 JSON。
- MySQL 只读：客户树、客户详情、联系人、活动、机会、任务、审批。
- 清理：已移除旧的中文 mojibake 兼容解码逻辑。
- 查重：`POST /api/customers/duplicate-check` 只读查重。
- 写入：`POST /api/customers/{customerId}/activities`，应用侧 `IdGenerator` 生成 Long ID。
- 公海池：`GET /api/public-pool/customers` 只读列表。
- 联系人一级模块：`GET /api/contacts`。
- 缺陷修复：BUG-CRM-004，`GET /api/contacts?customerId=3` 和 `keyword=徐耀琳` 已按参数过滤。
- 客户/组织分类：客户树和详情已返回 `nodeType/isRealCustomer/contactCount/hasBusinessActivity/latestActivityTime`。

## 未完成

- 联系人新增/编辑/删除。
- 客户新增/编辑/导入/删除。
- 公海领取/分配/回收等写操作。
- 登录、权限、当前用户上下文。
- 全局联系人和公海池分页。
- 除活动记录新增外的业务写接口。

## 下一步

建议 QA 复测 BUG-CRM-004；后端下一批仍按 PM 优先级选择联系人写接口、客户写接口、公海写操作或权限接入。

## 风险与问题

- 本机 Java Runtime 和 Maven 不可用；推荐继续用 Docker Maven 验证，不阻塞当前后端开发。
- `creatorId` 未传时临时默认 seed 用户 `1`；接入登录后应改为认证用户 ID。
- 客户 3 的审批在 MySQL seed 中为空；审批 seed 主要在客户 `5/6/8`，这是数据事实，不是接口错误。
- 当前统一社会信用代码 seed 非空样例为 0；查重链路已支持，正向信用代码命中样例不足。

## 需要用户决策

- 下一阶段后端优先级：联系人写接口、客户写接口、公海写操作、权限接入，先做哪一个。
- 一期是否必须支持登录权限和角色差异。
- 是否要求全局列表接口一期都加入分页。
- 活动新增的临时 `creatorId=1` 是否可持续到认证模块完成。

## 验证结果

- BUG-CRM-004 红灯复现：新增 `ContactControllerTest` 过滤测试后，旧实现返回全量数据，测试失败。
- 默认 Docker Maven：`mvn test` 通过，61 个测试，0 失败，26 个 MySQL 集成测试默认跳过。
- 显式 MySQL 集成测试：`CustomerMysqlIntegrationTest` 26 个测试，0 失败。
- `mvn package`：通过，61 个测试，0 失败，26 个默认跳过。
- 容器验证：`crm-server:dev` 重建，`crm-server-dev` 重启成功。
- curl：`/api/health` 正常；`/api/contacts` 返回 7 条；`customerId=3` 返回 3 条；`keyword=徐耀琳` 返回 1 条。

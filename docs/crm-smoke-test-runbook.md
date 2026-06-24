# CRM Smoke Test Runbook / CRM 冒烟测试执行手册

Last updated: 2026-06-23

---

## 中文版

### 1. 用途

这份 runbook 是 CRM 项目本地环境的冒烟测试 SOP。它的作用类似 Java 项目上线前的检查清单：不改业务代码，只确认前端、后端、数据库和核心接口是否能跑通。

### 2. 本地环境前置条件

| 对象 | 确认方式 | 通过标准 |
|---|---|---|
| MySQL 容器 | `docker compose ps crm-mysql` | `crm-mysql` 状态为 `healthy`，端口映射 `3307->3306` |
| 后端服务 | `curl -i http://localhost:8080/api/health` | 返回 `200`，JSON 中 `status=ok`、`service=crm-server` |
| 前端工程 | `cd crm-web && npm test -- --run` | Vitest 测试全部通过 |
| 数据库初始化数据 | `docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 < database/verify/smoke.sql` | 能查到客户、联系人、活动、机会、任务、审批等初始化数据 |

如果需要启动 MySQL：

```bash
docker compose up -d crm-mysql
```

如果需要启动前端开发服务：

```bash
cd crm-web
npm run dev
```

如果后端未启动，需要由后端工程师启动 `crm-server`，确保监听 `localhost:8080`。

### 3. 可复制执行命令

#### 3.1 后端健康检查

```bash
curl -i --max-time 5 http://localhost:8080/api/health
```

预期：

```text
HTTP/1.1 200
```

关键 JSON 字段：

```json
{
  "service": "crm-server",
  "status": "ok",
  "timestamp": "..."
}
```

当前执行结果：已通过。2026-06-22 第四阶段回归复测仍通过。

本次实际返回：

```json
{"service":"crm-server","status":"ok","timestamp":"2026-06-22T08:46:14.634384544Z"}
```

#### 3.2 客户树接口

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/tree
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code`、`message`、`data`。
- `data` 是数组。
- 客户节点包含 `id`、`customerName`、`customerType`、`parentCustomerId`、`status`、`children`。
- 能看到类似 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` 的层级。

当前执行结果：已通过。2026-06-22 第四阶段回归复测仍通过。

本次实际返回节选：

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "id": 1,
      "customerName": "龙岗水务集团",
      "customerType": "集团",
      "children": [
        {
          "id": 2,
          "customerName": "龙城水务",
          "customerType": "水司"
        }
      ]
    }
  ]
}
```

#### 3.3 客户详情接口

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code`、`message`、`data`。
- `data.id` 为 `3`。
- `data.customerName` 为 `中心城水厂`。
- 关键字段包含 `customerType`、`parentCustomerId`、`phone`、`province`、`city`、`district`、`customerSource`、`ownerName`、`status`、`lastFollowTime`、`nextFollowTime`。

当前执行结果：已通过。2026-06-22 第四阶段回归复测仍通过。

本次实际返回：

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 3,
    "customerName": "中心城水厂",
    "customerType": "水厂",
    "parentCustomerId": 2,
    "phone": "13972716789",
    "province": "广东省",
    "city": "深圳市",
    "district": "龙岗区",
    "customerSource": "Excel导入",
    "ownerName": "侯志刚",
    "status": "正常",
    "lastFollowTime": "2026-06-12 10:30",
    "nextFollowTime": "2026-06-30 09:00"
  }
}
```

#### 3.4 前端单元测试

```bash
cd crm-web
npm test -- --run
```

预期：

- Vitest 正常启动。
- 所有测试文件通过。
- 所有测试用例通过。

当前执行结果：已通过。2026-06-22 前端字段适配测试红灯修复后，第四阶段回归复测通过。

本次实际结果：

```text
Test Files  6 passed (6)
Tests       12 passed (12)
```

#### 3.5 数据库 Smoke SQL

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 < database/verify/smoke.sql
```

预期：

- SQL 执行成功。
- 能查询到核心初始化数据。
- 能看到客户上下级关系。
- 能看到活动记录与联系人关联。

当前执行结果：已通过。

本次实际结果：

```text
customers      6
contacts       3
activities     2
opportunities  1
tasks          1
approvals      1
```

关键数据链路：

```text
龙岗水务集团 -> 龙城水务 -> 中心城水厂
活动 301 -> 徐耀琳、邓海波
活动 302 -> 许龙
```

### 4. 当前通过 / 待执行项

| 编号 | 检查项 | 当前状态 |
|---|---|---|
| SMOKE-001 | MySQL 容器健康检查 | 已通过 |
| SMOKE-002 | 后端 `GET /api/health` | 已通过 |
| SMOKE-003 | 后端 `GET /api/customers/tree` | 已通过 |
| SMOKE-004 | 后端 `GET /api/customers/3` | 已通过 |
| SMOKE-005 | 前端 `npm test -- --run` | 已通过，字段适配测试恢复后为 6 个测试文件 / 12 个测试 |
| SMOKE-006 | 数据库 `database/verify/smoke.sql` | 已通过 |
| SMOKE-007 | 浏览器页面级 smoke | 待执行，需要启动前端页面并人工或自动化验证 |
| SMOKE-008 | 客户新增、编辑、查重等写接口 smoke | 待执行，等待后端写接口完成 |
| SMOKE-009 | 客户微信字段 smoke | 待执行，等待客户微信字段在接口、数据库、页面落地 |
| SMOKE-010 | 联系人微信和影响力 smoke | 待执行，等待联系人字段和枚举落地 |
| SMOKE-011 | 机会和任务 `nextAction` smoke | 待执行，等待机会、任务接口和页面落地 |
| SMOKE-012 | 任务 `priority` 字典 smoke | 待执行，等待紧急 / 重要 / 普通字典落地，并确认旧值兼容规则 |
| SMOKE-013 | `GET /api/customers/{id}/contacts` | 已通过，客户 3 返回 3 个联系人；徐耀琳 `wechat=xyl-water`，`influenceLevel=影响人` |
| SMOKE-014 | `GET /api/customers/{id}/activities` | 已通过，客户 3 返回 2 条活动；活动项包含 `nextFollowTime` |
| SMOKE-015 | `GET /api/customers/{id}/opportunities` | 已通过，客户 3 返回 1 条机会；机会项包含 `nextAction=补充现场设备参数和预算范围` |
| SMOKE-016 | `GET /api/customers/999/contacts` | 已通过，不存在客户返回 `404`，响应包含 `code/message/data` |
| SMOKE-017 | `GET /api/customers/{id}/tasks` | 已通过，客户 3 返回 1 条任务；`priority=紧急`，`nextAction=补充预算范围和现场设备参数` |
| SMOKE-018 | `GET /api/customers/{id}/approvals` | 已通过，客户 3 返回 1 条审批；包含 `approvalType/reason/status/applyTime/approverName` |
| SMOKE-019 | `GET /api/customers/999/tasks` | 已通过，不存在客户返回 `404`，响应包含 `code/message/data` |
| SMOKE-020 | `GET /api/customers/999/approvals` | 已通过，不存在客户返回 `404`，响应包含 `code/message/data` |
| SMOKE-021 | 后端第五阶段 A：`GET /api/health` 不退化 | 已通过，HTTP 200，`status=ok`，`service=crm-server` |
| SMOKE-022 | 后端第五阶段 A：`GET /api/customers/tree` 读取 MySQL seed | 已通过，返回 8 个客户，包含 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` 和客户 7 `武汉某水务公司` |
| SMOKE-023 | 后端第五阶段 A：`GET /api/customers/3` 读取中心城水厂详情 | 已通过，返回 `中心城水厂`，`wechat=中心城项目群` |
| SMOKE-024 | 后端第五阶段 A：`GET /api/customers/7` 读取武汉某水务公司 | 已通过，返回 `武汉某水务公司`，可证明读取 MySQL seed |
| SMOKE-025 | 后端第五阶段 A：`GET /api/customers/999` 统一 404 | 已通过，HTTP 404，响应包含 `code/message/data` |
| SMOKE-026 | 前端客户工作台真实接口页面启动 | 待执行，等待前端页面正式切真实接口 |
| SMOKE-027 | 前端客户树真实接口渲染 | 待执行，等待前端页面正式切真实接口 |
| SMOKE-028 | 前端客户 3 详情和微信字段展示 | 待执行，等待前端页面正式切真实接口 |
| SMOKE-029 | 前端联系人 / 活动 / 机会 / 任务 / 审批区域真实数据或空态 | 待执行，等待前端页面正式切真实接口 |
| SMOKE-030 | 前端任务优先级与审批字段展示 | 待执行，等待前端页面正式切真实接口 |
| SMOKE-031 | 前端后端 404 / 接口失败页面容错 | 待执行，等待前端页面正式切真实接口 |
| SMOKE-032 | 后端第五阶段 B：`GET /api/health` 不退化 | 已通过，HTTP 200，`status=ok`，`service=crm-server` |
| SMOKE-033 | 后端第五阶段 B：`GET /api/customers/3/contacts` 读取 MySQL 联系人 | 已通过，返回 3 个联系人；主联系人 `邓海波` 第一且 `isPrimary=true`，`徐耀琳` 保留 `wechat=xyl-water`、`influenceLevel=影响人` |
| SMOKE-034 | 后端第五阶段 B：`GET /api/customers/999/contacts` 统一 404 | 已通过，HTTP 404，响应包含 `code/message/data` |
| SMOKE-035 | 后端第五阶段 C：`GET /api/health` 不退化 | 已通过，HTTP 200，`status=ok`，`service=crm-server` |
| SMOKE-036 | 后端第五阶段 C：`GET /api/customers/3/opportunities` 读取 MySQL 机会 | 已通过，返回 1 条机会；`latestActivityTime=2026-06-07 21:49`，`nextAction=补充现场设备参数和预算范围`，金额/阶段/负责人/状态字段存在 |
| SMOKE-037 | 后端第五阶段 C：`GET /api/customers/999/opportunities` 统一 404 | 已通过，HTTP 404，响应包含 `code/message/data` |
| SMOKE-038 | 后端第五阶段 D：`GET /api/health` 不退化 | 已通过，HTTP 200，`status=ok`，`service=crm-server` |
| SMOKE-039 | 后端第五阶段 D：`GET /api/customers/3/activities` 读取 MySQL 活动 | 已通过，返回 2 条活动；排序为 `302 -> 301`；活动 301 `nextFollowTime=2026-06-30 09:00`、`contactIds=[101,103]`，活动 302 `contactIds=[102]` |
| SMOKE-040 | 后端第五阶段 D：`GET /api/customers/999/activities` 统一 404 | 已通过，HTTP 404，响应包含 `code/message/data` |
| SMOKE-041 | 后端第五阶段 E：`GET /api/health` 不退化 | 已通过，HTTP 200，`status=ok`，`service=crm-server` |
| SMOKE-042 | 后端第五阶段 E：`GET /api/customers/3/tasks` 读取 MySQL 任务 | 已通过，返回 task `401`；`priority=紧急`、`nextAction=补充预算范围和现场设备参数`、`opportunityId=201` |
| SMOKE-043 | 后端第五阶段 E：`GET /api/customers/7/tasks` 读取 MySQL-only 任务 | 已通过，返回 task `402`，证明不是旧 Demo 路径 |
| SMOKE-044 | 后端第五阶段 E：`GET /api/customers/999/tasks` 统一 404 | 已通过，HTTP 404，响应包含 `code/message/data` |
| SMOKE-045 | 后端第五阶段 F：`GET /api/health` 不退化 | 已通过，HTTP 200，`status=ok`，`service=crm-server` |
| SMOKE-046 | 后端第五阶段 F：`GET /api/customers/5/approvals` 读取 MySQL 审批 | 已通过，返回审批 `501`；`approvalType=领取公海客户`、`status=待审批`、`applyTime=2026-06-21 09:12` |
| SMOKE-047 | 后端第五阶段 F：`GET /api/customers/3/approvals` 已存在客户空审批 | 已通过，HTTP 200，`data=[]`，符合 MySQL seed 差异 |
| SMOKE-048 | 后端第五阶段 F：`GET /api/customers/999/approvals` 统一 404 | 已通过，HTTP 404，响应包含 `code/message/data` |
| SMOKE-049 | 前端真实接口模式前置条件确认 | 已通过，后端 8080 正常、MySQL healthy、5175 真实接口模式和 `/api` 代理可用 |
| SMOKE-050 | 前端真实接口页面启动和客户树加载 | 已通过，页面可访问，客户树显示 8 个客户和 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` |
| SMOKE-051 | 默认客户 3 详情和客户微信字段展示 | 已通过，默认客户 3 显示 `中心城水厂`，客户群显示 `中心城项目群` |
| SMOKE-052 | 客户 3 联系人 / 活动 / 机会 / 任务区域展示 | 部分通过，联系人/活动/机会/任务数据可展示；发现 BUG-CRM-002：机会 `nextAction`、任务 `priority/nextAction` 未展示 |
| SMOKE-053 | 客户 3 审批空数组空态展示 | 已通过，`GET /api/customers/3/approvals` 为 200 + `data=[]`，页面显示 `当前客户暂无审批` |
| SMOKE-054 | 切换到客户 5 验证审批数据展示 | 部分通过，客户 5 审批 `501` 可展示；发现 BUG-CRM-003：审批 `applyTime` 未展示 |
| SMOKE-055 | 接口失败或 404 时页面错误态 | 已通过，模拟客户详情 404 时页面显示错误提示和空态，不白屏 |
| SMOKE-056 | BUG-CRM-002 复测：客户 3 销售机会展示 `nextAction` | 已通过，真实接口模式客户 3 销售机会 tab 展示列 `下一步动作` 和值 `补充现场设备参数和预算范围` |
| SMOKE-057 | BUG-CRM-002 复测：客户 3 任务展示 `priority` 和 `nextAction` | 已通过，真实接口模式客户 3 任务 tab 展示 `优先级=紧急` 和 `下一步动作=补充预算范围和现场设备参数` |
| SMOKE-058 | BUG-CRM-003 复测：客户 5 审批展示 `applyTime` | 已通过，真实接口模式客户 5 审批 tab 展示 `申请时间=2026-06-21 09:12` |
| SMOKE-059 | 前端缺陷修复回归：默认 mock 模式不退化 | 已通过，`http://localhost:5174/` 默认 mock 模式可打开，机会/任务/审批相关 tab 可切换，无客户工作台业务 JS 错误 |
| SMOKE-060 | 前端缺陷修复回归：真实接口模式不白屏 | 已通过，`http://localhost:5175/` 真实接口模式正常加载；模拟客户详情 404 时显示可读错误和空态，不白屏 |
| SMOKE-061 | 客户查重接口：名称 + 上级命中客户 3 | 已通过，HTTP 200，强重复命中客户 3，`duplicateLevel=STRONG` |
| SMOKE-062 | 客户查重接口：手机号命中联系人 / 客户 3 | 已通过，HTTP 200，手机号命中联系人 101 徐耀琳 / 客户 3，`duplicateLevel=STRONG` |
| SMOKE-063 | 客户查重接口：简称 `中心` 弱匹配 | 已通过，HTTP 200，弱匹配命中客户 3，`duplicateLevel=WEAK`、`recommendedAction=WARN_ONLY` |
| SMOKE-064 | 客户查重接口：无重复场景 | 已通过，HTTP 200，`hasStrongDuplicate=false`、`hasWeakDuplicate=false`、`matches=[]` |
| SMOKE-065 | 客户查重接口：缺字段提示可读且不是 500 | 已通过，HTTP 200，返回 `duplicateLevel=ERROR` 和可读补字段提示 |
| SMOKE-066 | 客户查重接口：编辑排除自身 / 不存在客户 ID / 信用代码样例缺口 | 已通过，编辑排除自身和 999 可读错误均非 500；信用代码正向命中记录为 seed 样例缺口 |
| SMOKE-067 | 活动新增写接口：后端健康与 MySQL 前置条件 | 已通过，`GET /api/health` 返回 HTTP 200 / `status=ok`，`crm-mysql` healthy |
| SMOKE-068 | 活动新增写接口：成功创建客户 3 活动并读回 | 已通过，唯一标题 `QA活动新增接口事务验证-20260623101513-v2` 创建成功，返回 id `1868752134075318272`，GET 可读回 |
| SMOKE-069 | 活动新增写接口：数据库复核主表与联系人关联表 | 已通过，主表 `customer_id=3`、`opportunity_id=201`、`activity_type=拜访`，关联表联系人为 `101/103` |
| SMOKE-070 | 活动新增写接口：清理本轮测试数据并确认残留为 0 | 已通过，按返回 id / 唯一标题删除本轮数据，活动主表和关联表残留均为 0 |
| SMOKE-071 | 活动新增写接口：非法活动类型回滚 | 已通过，`activityType=短信` 返回 HTTP 400，唯一标题和关联表均无新增 |
| SMOKE-072 | 活动新增写接口：联系人不属于客户回滚 | 已通过，客户 3 传联系人 106 返回 HTTP 400，唯一标题和关联表均无新增 |
| SMOKE-073 | 活动新增写接口：客户 999 返回统一 404 | 已通过，客户 999 返回 HTTP 404，唯一标题和关联表均无新增 |
| SMOKE-074 | 联系人一级模块：mock 页面入口和列表 smoke | 已通过，默认 mock 页面有一级“联系人”导航、全局联系人列表、关键字段和“新增联系人”入口 |
| SMOKE-075 | 联系人一级模块：新增联系人本地待保存预览 | 已通过，必填校验可读，选择中心城水厂后可生成本地待保存预览，页面明确不请求联系人写接口 |
| SMOKE-076 | 联系人真实接口：`GET /api/contacts` smoke | 失败，接口 200 且字段完整，但 `customerId=3` 和 `keyword` 查询参数未过滤，详见 BUG-CRM-004 |
| SMOKE-077 | 联系人一致性：客户详情 tab 与全局联系人列表 | 复测通过，客户详情联系人 tab 已补齐“最近跟进/活动”，BUG-CRM-005 可关闭 |
| SMOKE-078 | 客户树分层：组织节点和真实客户视觉/字段区分 | 部分通过，客户树有 `nodeType/isRealCustomer/contactCount/hasBusinessActivity` 与“真实客户”标签；当前 seed 无纯组织节点样例，无法验证 `ORGANIZATION` 正向展示 |
| SMOKE-079 | 客户统计口径：组织节点不计入真实客户 | 阻塞 / 覆盖缺口，当前 8 个节点均因联系人/活动/机会/任务/审批/公海证据被判为真实客户，缺少纯组织节点 seed，无法验证排除统计 |

### 4.2 后端第三阶段待测接口

以下接口已在 QA 第五阶段执行 smoke。数据库 smoke 本轮未执行，避免和数据库 schema/seed 重建验证混淆。

#### GET /api/customers/{id}/contacts

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/contacts
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code`、`message`、`data`。
- `data` 为数组。
- 联系人字段至少包含 `id`、`customerId`、`name`、`mobile`、`departmentName`、`position`、`contactRole`、`isPrimary`、`status`。
- 字段适配后还应校验 `wechat`、`influenceLevel`。
- 客户不存在时应返回 `404` 或明确业务错误。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=3
徐耀琳.wechat=xyl-water
徐耀琳.influenceLevel=影响人
```

#### GET /api/customers/{id}/activities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/activities
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code`、`message`、`data`。
- `data` 为数组。
- 活动字段至少包含 `id`、`customerId`、`opportunityId`、`contactIds`、`title`、`activityType`、`activityTime`、`content`、`creatorName`。
- 活动应只返回当前客户下的数据，不应串到其他客户。
- 客户不存在时应返回 `404` 或明确业务错误。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=2
所有活动项均包含 nextFollowTime
```

#### GET /api/customers/{id}/opportunities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/opportunities
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code`、`message`、`data`。
- `data` 为数组。
- 机会字段至少包含 `id`、`customerId`、`opportunityName`、`ownerName`、`amount`、`stage`、`winRate`、`status`。
- 字段适配后还应校验 `nextAction`。
- 客户不存在时应返回 `404` 或明确业务错误。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=1
nextAction=补充现场设备参数和预算范围
```

#### GET /api/customers/999/contacts

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/contacts
```

预期：

- 不存在客户返回 `404` 或明确业务错误。
- JSON 顶层包含 `code`、`message`、`data`。
- `data` 应为 `null` 或统一空态。

当前状态：已通过。

本次实际结果：

```json
{
  "code": 404,
  "message": "客户不存在: 999",
  "data": null
}
```

### 4.1 新增字段后续验证点

| 字段范围 | 后续验证命令或方式 | 预期 |
|---|---|---|
| 客户微信字段 | 调用客户详情接口和客户编辑接口后复查数据库 | 公司微信、企业微信、客户群、公众号在 JSON、数据库、页面展示一致 |
| 联系人微信字段 | 调用联系人列表 / 详情 / 编辑接口 | 个人微信号正确保存、返回和展示；重复规则按项目经理最终决策执行 |
| 联系人影响力 | 调用联系人新增 / 编辑接口 | 只接受最终枚举值，页面展示值与项目经理确认值一致 |
| 机会 `nextAction` | 调用机会列表 / 详情 / 编辑接口 | 下一步动作可保存、可为空、可展示 |
| 任务 `nextAction` | 调用任务列表 / 详情 / 编辑接口 | 下一步动作可保存、可为空、可展示 |
| 任务 `priority` | 调用任务新增 / 编辑接口 | 只允许紧急、重要、普通；旧值高、中、低兼容方式按最终规则验证 |

### 4.3 后端第四阶段任务 / 审批接口

以下接口已在 QA 第六阶段执行 smoke。数据库 smoke 本轮未执行，按项目经理要求避免重复混淆。

#### GET /api/customers/{id}/tasks

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/tasks
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code`、`message`、`data`。
- `data` 为数组。
- 任务字段至少包含 `id`、`customerId`、`opportunityId`、`taskTitle`、`taskType`、`assignerName`、`executorName`、`dueTime`、`status`、`priority`、`taskContent`、`nextAction`。
- `priority` 只能是 `紧急 / 重要 / 普通`。
- `nextAction` 字段必须存在。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=1
priority=紧急
nextAction=补充预算范围和现场设备参数
```

#### GET /api/customers/{id}/approvals

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/approvals
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code`、`message`、`data`。
- `data` 为数组。
- 审批字段至少包含 `id`、`customerId`、`applicantName`、`approvalType`、`reason`、`status`、`applyTime`、`approverName`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=1
approvalType=客户折扣申请
status=待审批
applyTime=2026-06-22 10:15
approverName=销售主管
```

#### GET /api/customers/999/tasks

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/tasks
```

当前状态：已通过。

本次实际结果：

```json
{
  "code": 404,
  "message": "客户不存在: 999",
  "data": null
}
```

#### GET /api/customers/999/approvals

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/approvals
```

当前状态：已通过。

本次实际结果：

```json
{
  "code": 404,
  "message": "客户不存在: 999",
  "data": null
}
```

### 4.4 后端第五阶段 A MySQL 读取回归

本节用于后端把客户树和客户详情从内存 Repository 切换到 `Mapper + MySQL` 后执行回归。QA 第十阶段已按本节执行回归。

类比 Java 分层：

```text
原来：Controller -> Service -> Memory Repository
切换后：Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-021: GET /api/health

```bash
curl -i --max-time 5 http://localhost:8080/api/health
```

预期：

- HTTP 状态为 `200`。
- JSON 包含 `status`、`timestamp`、`service`。
- `status=ok`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
status=ok
service=crm-server
timestamp 存在
```

#### SMOKE-022: GET /api/customers/tree

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/tree
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 为数组。
- 返回 MySQL seed 中的 8 个客户。
- 能看到 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` 层级。
- `children` 字段稳定存在，叶子节点为空数组。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data 客户总数=8
层级存在：龙岗水务集团 -> 龙城水务 -> 中心城水厂
客户 7 存在：武汉某水务公司
客户 8 存在：华中环保设备咨询客户
所有节点 children 字段均为数组，叶子节点为空数组
```

#### SMOKE-023: GET /api/customers/3

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data.id=3`。
- `data.customerName=中心城水厂`。
- 客户微信折叠值不为空，用于确认新增字段从 MySQL 正确读取。
- 关键字段仍包含 `customerType`、`parentCustomerId`、`customerSource`、`ownerName`、`status`、`lastFollowTime`、`nextFollowTime`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.id=3
data.customerName=中心城水厂
data.wechat=中心城项目群
关键字段 customerType/parentCustomerId/customerSource/ownerName/status/lastFollowTime/nextFollowTime 均存在
```

#### SMOKE-024: GET /api/customers/7

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/7
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data.id=7`。
- `data.customerName=武汉某水务公司`。
- 该客户用于证明数据来自 MySQL seed，而不是旧内存 demo 的少量数据。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.id=7
data.customerName=武汉某水务公司
data.customerType=公司
data.wechat=武汉水务关系维护群
说明：客户 7 不在旧内存 demo 少量数据中，可作为 MySQL seed 读取证据
```

#### SMOKE-025: GET /api/customers/999

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999
```

预期：

- HTTP 状态为 `404`。
- JSON 顶层包含 `code/message/data`。
- `code=404`。
- `message` 明确提示客户不存在。
- `data=null` 或统一空态。

当前状态：已通过。

本次实际结果：

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
JSON 顶层字段包含 code/message/data
```

### 4.5 后端第五阶段 B 联系人 MySQL 读取回归

本节用于后端把客户联系人列表从内存 Demo Repository 切换到 `Mapper + MySQL` 后执行回归。QA 第十一阶段已按本节执行回归。

类比 Java 分层：

```text
原来：Controller -> Service -> Demo Repository
切换后：Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-032: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

预期：

- HTTP 状态为 `200`。
- JSON 包含 `status`、`timestamp`、`service`。
- `status=ok`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
status=ok
service=crm-server
timestamp 存在
```

#### SMOKE-033: GET /api/customers/3/contacts

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/contacts
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 为数组。
- 客户 3 联系人数量为 `3`。
- 第一个联系人为主联系人 `邓海波`，且 `isPrimary=true`。
- `徐耀琳` 保留 `wechat=xyl-water`、`influenceLevel=影响人`。
- 字段名保持稳定，不出现中文乱码、字段缺失或字段名变化。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=3
第 1 位联系人=邓海波
邓海波.isPrimary=true
徐耀琳.wechat=xyl-water
徐耀琳.influenceLevel=影响人
联系人字段包含 id/customerId/name/mobile/phone/wechat/departmentName/position/contactRole/influenceLevel/isPrimary/status
未发现中文乱码、字段缺失或字段名变化
```

#### SMOKE-034: GET /api/customers/999/contacts

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/contacts
```

预期：

- HTTP 状态为 `404`。
- JSON 顶层包含 `code/message/data`。
- `code=404`。
- `message` 明确提示客户不存在。
- `data=null` 或统一空态。

当前状态：已通过。

本次实际结果：

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
JSON 顶层字段包含 code/message/data
```

### 4.6 后端第五阶段 C 机会 MySQL 读取回归

本节用于后端把客户机会列表从内存 Demo Repository 切换到 `Mapper + MySQL` 后执行回归。QA 第十二阶段已按本节执行回归。

类比 Java 分层：

```text
原来：Controller -> Service -> Demo Repository
切换后：Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-035: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

预期：

- HTTP 状态为 `200`。
- JSON 包含 `status`、`timestamp`、`service`。
- `status=ok`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
status=ok
service=crm-server
timestamp 存在
```

#### SMOKE-036: GET /api/customers/3/opportunities

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/opportunities
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 为数组。
- 客户 3 的机会数据来自 MySQL seed。
- 可使用 `latestActivityTime=2026-06-07 21:49` 证明不是旧内存 Demo 的 `2026-06-12 10:30`。
- `nextAction=补充现场设备参数和预算范围`。
- 金额、阶段、负责人、状态字段不丢失，至少校验 `amount`、`stage`、`ownerName`、`status`。
- 字段名保持稳定，不出现中文乱码、字段缺失或字段名变化。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=1
opportunityName=中心城水厂加药系统改造项目
latestActivityTime=2026-06-07 21:49
latestActivityTime 不是旧内存 Demo 值 2026-06-12 10:30
nextAction=补充现场设备参数和预算范围
amount=350000.00
stage=初步接洽 10%
ownerName=侯志刚
status=进行中
机会字段包含 id/customerId/opportunityName/ownerName/amount/expectedCloseDate/stage/winRate/status/opportunitySource/nextAction/latestActivityTime
未发现中文乱码、字段缺失或字段名变化
```

#### SMOKE-037: GET /api/customers/999/opportunities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/opportunities
```

预期：

- HTTP 状态为 `404`。
- JSON 顶层包含 `code/message/data`。
- `code=404`。
- `message` 明确提示客户不存在。
- `data=null` 或统一空态。

当前状态：已通过。

本次实际结果：

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
JSON 顶层字段包含 code/message/data
```

### 4.7 后端第五阶段 D 活动记录 MySQL 读取回归

本节用于后端把客户活动记录列表从内存 Demo Repository 切换到 `Mapper + MySQL` 后执行回归。QA 第十三阶段已按本节执行回归。

类比 Java 分层：

```text
原来：Controller -> Service -> Demo Repository
切换后：Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-038: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

预期：

- HTTP 状态为 `200`。
- JSON 包含 `status`、`timestamp`、`service`。
- `status=ok`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
status=ok
service=crm-server
timestamp 存在
```

#### SMOKE-039: GET /api/customers/3/activities

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/activities
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 为数组。
- 客户 3 活动数量为 `2`。
- MySQL 排序为第一条活动 `302`，第二条活动 `301`，不能误用旧 Demo 第一条 `301`。
- 活动字段不丢失，至少包含 `title`、`activityType`、`activityPurpose`、`activityTime`、`creatorName`、`followResult`。
- 活动 `301` 的 `nextFollowTime=2026-06-30 09:00`，`contactIds=[101,103]`。
- 活动 `302` 的 `contactIds=[102]`。
- 字段名保持稳定，不出现中文乱码、字段缺失或字段名变化。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=2
第 1 条活动 id=302
第 2 条活动 id=301
排序确认为 MySQL 结果 302 -> 301，未误用旧 Demo 301 -> 302
活动 301 nextFollowTime=2026-06-30 09:00
活动 301 contactIds=[101,103]
活动 302 contactIds=[102]
活动字段包含 title/activityType/activityPurpose/activityTime/creatorName/followResult
未发现中文乱码、字段缺失或字段名变化
```

#### SMOKE-040: GET /api/customers/999/activities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/activities
```

预期：

- HTTP 状态为 `404`。
- JSON 顶层包含 `code/message/data`。
- `code=404`。
- `message` 明确提示客户不存在。
- `data=null` 或统一空态。

当前状态：已通过。

本次实际结果：

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
JSON 顶层字段包含 code/message/data
```

### 4.8 后端第五阶段 E 任务 MySQL 读取回归

本节用于后端把客户任务列表从内存 Demo Repository 切换到 `Mapper + MySQL` 后执行回归。QA 第十四阶段已按本节执行回归。

类比 Java 分层：

```text
原来：Controller -> Service -> Demo Repository
切换后：Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-041: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

预期：

- HTTP 状态为 `200`。
- JSON 包含 `status`、`timestamp`、`service`。
- `status=ok`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
status=ok
service=crm-server
timestamp 存在
```

#### SMOKE-042: GET /api/customers/3/tasks

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/tasks
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 为数组。
- 客户 3 的任务数据来自 MySQL seed。
- 至少能看到 task `401`。
- task `401` 校验 `priority=紧急`、`nextAction=补充预算范围和现场设备参数`、`opportunityId=201`。
- 任务字段不丢失，至少包含 `taskTitle`、`taskType`、`assignerName`、`executorName`、`dueTime`、`status`、`priority`、`taskContent`、`nextAction`。
- 字段名保持稳定，不出现中文乱码、字段缺失或字段名变化。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=1
task id=401
customerId=3
opportunityId=201
priority=紧急
nextAction=补充预算范围和现场设备参数
taskTitle=本周补充中心城水厂改造需求
taskType=补充资料
assignerName=老板
executorName=侯志刚
dueTime=2026-06-26 18:00
status=进行中
任务字段包含 taskTitle/taskType/assignerName/executorName/dueTime/status/priority/taskContent/nextAction
未发现中文乱码、字段缺失或字段名变化
```

#### SMOKE-043: GET /api/customers/7/tasks

```bash
curl --max-time 5 http://localhost:8080/api/customers/7/tasks
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 为数组。
- 客户 7 用作 MySQL-only 参照，应返回 task `402`。
- task `402` 用于证明当前响应不是旧内存 Demo 路径。
- 字段名保持稳定，不出现中文乱码、字段缺失或字段名变化。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=1
task id=402
customerId=7
taskTitle=跟进武汉某水务公司潜在改造计划
priority=重要
nextAction=电话询问王主任下半年预算节点
说明：客户 7 返回 MySQL-only task 402，可证明不是旧 Demo 路径
未发现中文乱码、字段缺失或字段名变化
```

#### SMOKE-044: GET /api/customers/999/tasks

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/tasks
```

预期：

- HTTP 状态为 `404`。
- JSON 顶层包含 `code/message/data`。
- `code=404`。
- `message` 明确提示客户不存在。
- `data=null` 或统一空态。

当前状态：已通过。

本次实际结果：

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
JSON 顶层字段包含 code/message/data
```

### 4.9 后端第五阶段 F 审批 MySQL 读取回归

本节用于后端把客户审批列表从内存 Demo Repository 切换到 `Mapper + MySQL` 后执行回归。QA 第十五阶段已按本节执行回归。

类比 Java 分层：

```text
原来：Controller -> Service -> Demo Repository
切换后：Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-045: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

预期：

- HTTP 状态为 `200`。
- JSON 包含 `status`、`timestamp`、`service`。
- `status=ok`。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
status=ok
service=crm-server
timestamp 存在
```

#### SMOKE-046: GET /api/customers/5/approvals

```bash
curl --max-time 5 http://localhost:8080/api/customers/5/approvals
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 为数组。
- 客户 5 返回 MySQL seed 审批 `501`。
- 审批 `501` 至少校验 `approvalType=领取公海客户`、`reason`、`status=待审批`、`applyTime=2026-06-21 09:12`、`applicantName=肖又兵`、`approverName=销售主管`、`remark=null`。
- 字段名保持稳定，不出现中文乱码、字段缺失或字段名变化。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data.length=1
approval id=501
approvalType=领取公海客户
reason=近期与横岗水司有联系，申请领取继续跟进。
status=待审批
applyTime=2026-06-21 09:12
applicantName=肖又兵
approverName=销售主管
remark=null
审批字段包含 id/customerId/applicantName/approvalType/reason/status/applyTime/approverName/remark
未发现中文乱码、字段缺失或字段名变化
```

#### SMOKE-047: GET /api/customers/3/approvals

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/approvals
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- 客户 3 是已存在客户，但当前 MySQL seed 无审批。
- 应返回 `data=[]`。
- 不能误判为 `404` 或缺陷。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
data=[]
说明：客户 3 存在但当前 MySQL seed 无审批，空数组是预期结果
```

#### SMOKE-048: GET /api/customers/999/approvals

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/approvals
```

预期：

- HTTP 状态为 `404`。
- JSON 顶层包含 `code/message/data`。
- `code=404`。
- `message` 明确提示客户不存在。
- `data=null` 或统一空态。

当前状态：已通过。

本次实际结果：

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
JSON 顶层字段包含 code/message/data
```

### 4.10 QA 第十六阶段：客户工作台真实接口页面级 smoke 清单

本节用于前端客户工作台开启真实接口模式后执行浏览器级 smoke。QA 第十六阶段已执行本节，发现 2 个前端展示类 P2 缺陷，已记录到 `docs/crm-integration-defect-template.md`。

执行门槛：

- 后端完成“清理 CustomerMapper 临时 mojibake 解码”并重启容器。
- `http://localhost:8080/api/health` 返回 HTTP 200，`status=ok`。
- MySQL 容器为 `healthy`，数据库 seed 可供后端读取。
- 前端使用 Vite `/api` 代理访问后端，或明确开启 `VITE_CRM_USE_REAL_API=true`。
- 前端当前客户查重交互原型不影响客户工作台只读页面验证。

类比 Java 联调链路：

```text
浏览器页面 -> Vite /api 代理或真实 API 开关 -> 前端 API client / DTO adapter -> 后端 Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-049: 真实接口模式前置条件确认

命令 / 步骤：

```bash
curl -i --max-time 5 http://localhost:8080/api/health
docker compose ps crm-mysql
cd crm-web
VITE_CRM_USE_REAL_API=true npm run dev
```

如果前端通过 Vite `/api` 代理统一转发，也可以使用项目现有 dev 命令启动，但需要在 Network 中确认页面请求走真实 `/api/*`，不是 `demoData.ts`。

预期：

- 后端健康接口 HTTP 200，`status=ok`。
- MySQL 容器状态为 `healthy`。
- 前端 dev server 正常启动。
- 页面请求命中真实接口模式。

当前状态：已通过。

本次实际结果：

```text
curl -i --max-time 5 http://localhost:8080/api/health
结果：HTTP 200，status=ok，service=crm-server

docker compose ps crm-mysql
结果：crm-mysql Up，状态 healthy，端口 3307->3306

VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort
结果：Vite 启动成功，访问地址 http://localhost:5175/

curl -i --max-time 5 http://localhost:5175/api/health
结果：HTTP 200，确认 Vite /api 代理可用
```

#### SMOKE-050: 页面启动和客户树加载

步骤：

1. 打开 Vite 输出的本地地址。
2. 进入客户工作台页面。
3. 打开浏览器 Console 和 Network。
4. 查看客户树区域。

预期：

- 页面正常加载，不白屏。
- Console 无未捕获异常。
- 客户树接口成功返回并被页面渲染。
- 能看到 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` 层级。
- 客户树展开、收起、选中状态正常。

当前状态：已通过。

本次实际结果：

```text
访问地址：http://localhost:5175/
页面标题：CRM客户关系管理系统
客户树加载成功，顶部统计显示客户 8
客户树可见：龙岗水务集团 -> 龙城水务 -> 中心城水厂
Network：
GET /api/customers/tree -> 200
GET /api/customers/3 -> 200
GET /api/customers/3/contacts -> 200
GET /api/customers/3/activities -> 200
GET /api/customers/3/opportunities -> 200
GET /api/customers/3/tasks -> 200
GET /api/customers/3/approvals -> 200
Console：仅 favicon.ico 404，未发现客户工作台业务 JS 错误
截图：output/playwright/customer-workspace-real-api-smoke-customer3-overview.png
```

#### SMOKE-051: 默认客户 3 详情和微信字段展示

步骤：

1. 打开客户工作台真实接口页面。
2. 确认默认选中客户 3；如果页面不是默认客户 3，则点击 `中心城水厂`。
3. 查看客户详情卡。

预期：

- 详情区域显示 `中心城水厂`。
- 客户基础信息正常展示，包括类型、来源、负责人、状态、地址、最近跟进时间、下次跟进时间等页面已有字段。
- 客户微信折叠值或微信字段展示不为空，至少能看到 MySQL seed 的客户微信信息。
- 不出现 `undefined`、`null`、乱码或字段名直出。

当前状态：已通过。

本次实际结果：

```text
默认客户：中心城水厂
状态：正常
来源：Excel导入
负责人：侯志刚
客户群：中心城项目群
省市区：广东省 深圳市 龙岗区
详细地址：深圳市龙岗区中心城水厂
未发现 undefined/null 直出或中文乱码
截图：output/playwright/customer-workspace-real-api-smoke-customer3-overview.png
```

#### SMOKE-052: 客户 3 联系人 / 活动 / 机会 / 任务区域展示

步骤：

1. 选中客户 3。
2. 依次查看联系人、活动、机会、任务区域。
3. 必要时在 Network 中确认请求分别来自：
   - `GET /api/customers/3/contacts`
   - `GET /api/customers/3/activities`
   - `GET /api/customers/3/opportunities`
   - `GET /api/customers/3/tasks`

预期：

- 联系人区域展示真实联系人数据，包含联系人微信和影响力；`徐耀琳` 的 `wechat=xyl-water` 可作为抽查点。
- 活动区域展示真实活动数据；活动列表顺序和字段能正常展示。
- 机会区域展示真实机会数据；`nextAction=补充现场设备参数和预算范围` 可作为抽查点。
- 任务区域展示真实任务数据；`priority` 只显示 `紧急 / 重要 / 普通`，客户 3 任务可抽查 `priority=紧急`、`nextAction=补充预算范围和现场设备参数`。
- 每个区域加载态、空态和数据态切换正常。

当前状态：部分通过，发现 P2 前端展示缺陷 `BUG-CRM-002`。

本次实际结果：

```text
联系人 tab：通过
- 显示联系人 (3)
- 徐耀琳显示 wechat=xyl-water
- 徐耀琳显示 influenceLevel=影响人

活动记录 tab：通过
- 显示活动记录 (2)
- 显示 2026-06-12 10:30 电话确认生产部现有设备情况
- 显示 2026-06-07 21:49 拜访中心城水厂，了解加药系统改造计划

销售机会 tab：部分通过
- 显示销售机会 (1)
- 显示中心城水厂加药系统改造项目、阶段、状态、金额、预计结单、负责人
- 未展示 nextAction=补充现场设备参数和预算范围

任务 tab：部分通过
- 显示任务 (1)
- 显示本周补充中心城水厂改造需求、类型、指派人、执行人、截止时间、状态
- 未展示 priority=紧急
- 未展示 nextAction=补充预算范围和现场设备参数

截图：
output/playwright/customer-workspace-real-api-smoke-customer3-activities.png
output/playwright/customer-workspace-real-api-smoke-customer3-task.png
```

#### SMOKE-053: 客户 3 审批空数组空态展示

步骤：

1. 选中客户 3。
2. 打开审批 tab 或审批区域。
3. 在 Network 中确认 `GET /api/customers/3/approvals` 返回 HTTP 200 且 `data=[]`。

预期：

- 页面展示合理空态，例如暂无审批数据。
- 不把 `data=[]` 显示成接口错误。
- 不白屏，不出现未捕获异常。
- 不误提示“客户不存在”。

当前状态：已通过。

本次实际结果：

```text
客户 3 审批接口：GET /api/customers/3/approvals -> HTTP 200，data=[]
页面审批 tab：审批 (0)
页面空态：当前客户暂无审批
结论：客户 3 空审批被识别为正常空态，未误报客户不存在或接口错误
截图：output/playwright/customer-workspace-real-api-smoke-customer3-approval-empty.png
```

#### SMOKE-054: 切换到客户 5 验证审批数据展示

步骤：

1. 如果页面支持客户树切换，选择客户 5。
2. 打开审批 tab 或审批区域。
3. 在 Network 中确认 `GET /api/customers/5/approvals` 返回审批数据。

预期：

- 审批区域能展示 MySQL seed 审批 `501`。
- 页面展示 `approvalType=领取公海客户`、`status=待审批`、`applyTime=2026-06-21 09:12`、`applicantName=肖又兵`、`approverName=销售主管`。
- `reason` 正常展示。
- `remark=null` 时显示合理空态，不直出异常文本。
- 如果当前页面暂不支持切到客户 5，需要记录为页面能力限制，而不是接口失败。

当前状态：部分通过，发现 P2 前端展示缺陷 `BUG-CRM-003`。

本次实际结果：

```text
客户切换：可从客户树切到横岗水司（客户 5）
Network：
GET /api/customers/5 -> 200
GET /api/customers/5/contacts -> 200
GET /api/customers/5/activities -> 200
GET /api/customers/5/opportunities -> 200
GET /api/customers/5/tasks -> 200
GET /api/customers/5/approvals -> 200

审批 tab：审批 (1)
页面展示：
- approvalType=领取公海客户
- applicantName=肖又兵
- approverName=销售主管
- status=待审批
- reason=近期与横岗水司有联系，申请领取继续跟进。

问题：
- 页面未展示 applyTime=2026-06-21 09:12

截图：output/playwright/customer-workspace-real-api-smoke-customer5-approval.png
```

#### SMOKE-055: 接口失败或 404 时页面错误态

步骤：

1. 使用浏览器 DevTools、测试入口或临时断网模拟接口失败。
2. 如果页面支持输入或路由参数，访问不存在客户 999 的详情或子资源场景。
3. 观察页面错误提示和已加载区域状态。

预期：

- 接口失败时页面有错误提示、重试入口或合理空态。
- 不白屏，不出现未捕获异常。
- 客户不存在 404 与客户存在但子资源空数组能区分处理。
- 一个子资源接口失败，不应拖垮整个工作台页面。

当前状态：已通过。

本次实际结果：

```text
验证方式：Playwright CLI 拦截 **/api/customers/3，模拟 HTTP 404
模拟响应：{"code":404,"message":"客户不存在: 3","data":null}
页面展示：
- 客户工作台加载失败
- 客户不存在: 3
- 暂无客户数据
结论：页面不白屏，有明确错误态和空态
截图：output/playwright/customer-workspace-real-api-smoke-error-state.png
```

### 4.11 QA 第十七 / 十九阶段：前端缺陷复测与客户查重接口记录

第十七阶段先准备待执行清单。第十九阶段已在前端完成 `BUG-CRM-002/003` 修复后执行 SMOKE-056 到 SMOKE-060，客户查重接口 SMOKE-061 到 SMOKE-066 已在第十八阶段执行。

类比 Java 验收链路：

```text
前端缺陷复测：浏览器页面 -> Vue 表格列 / DTO adapter -> 已有只读接口
客户查重接口：HTTP POST -> DuplicateCheckController -> Service -> Mapper -> MySQL
```

#### SMOKE-056: BUG-CRM-002 复测 - 客户 3 销售机会展示 nextAction

步骤：

```bash
cd crm-web
VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort
```

1. 打开 `http://localhost:5175/`。
2. 默认选中客户 3 `中心城水厂`。
3. 打开销售机会 tab。
4. 必要时在 Network 中确认 `GET /api/customers/3/opportunities` 返回 200。

预期：

- 销售机会 tab 不白屏。
- 能看到 `中心城水厂加药系统改造项目`。
- 页面展示 `nextAction=补充现场设备参数和预算范围`。
- 不出现 `undefined`、`null` 或中文乱码。
- 若仍不展示，关联 `BUG-CRM-002` 继续保持未修复。

执行结果：

- 访问地址：`http://localhost:5175/`。
- 页面已展示销售机会列 `下一步动作`。
- 客户 3 机会 `中心城水厂加药系统改造项目` 展示 `补充现场设备参数和预算范围`。
- 截图：`output/playwright/customer-workspace-bugfix-retest-opportunity.png`。

当前状态：已通过。`BUG-CRM-002` 销售机会部分复测通过。

#### SMOKE-057: BUG-CRM-002 复测 - 客户 3 任务展示 priority 和 nextAction

步骤：

1. 打开真实接口模式客户工作台。
2. 默认选中客户 3 `中心城水厂`。
3. 打开任务 tab。
4. 必要时在 Network 中确认 `GET /api/customers/3/tasks` 返回 200。

预期：

- 任务 tab 不白屏。
- 能看到 `本周补充中心城水厂改造需求`。
- 页面展示 `priority=紧急`。
- 页面展示 `nextAction=补充预算范围和现场设备参数`。
- `priority` 不应显示旧值 `高 / 中 / 低`，除非产品确认兼容映射展示。
- 若仍不展示，关联 `BUG-CRM-002` 继续保持未修复。

执行结果：

- 访问地址：`http://localhost:5175/`。
- 页面已展示任务列 `优先级` 和 `下一步动作`。
- 客户 3 任务 `本周补充中心城水厂改造需求` 展示 `紧急` 和 `补充预算范围和现场设备参数`。
- 截图：`output/playwright/customer-workspace-bugfix-retest-task.png`。

当前状态：已通过。`BUG-CRM-002` 任务部分复测通过，可关闭该缺陷。

#### SMOKE-058: BUG-CRM-003 复测 - 客户 5 审批展示 applyTime

步骤：

1. 打开真实接口模式客户工作台。
2. 在客户树点击客户 5 `横岗水司`。
3. 打开审批 tab。
4. 必要时在 Network 中确认 `GET /api/customers/5/approvals` 返回 200。

预期：

- 审批 tab 不白屏。
- 能看到审批 `501` 对应信息：`领取公海客户`、`肖又兵`、`销售主管`、`待审批`、申请原因。
- 页面展示 `applyTime=2026-06-21 09:12`。
- `remark=null` 仍显示合理空态，不直出异常文本。
- 若仍不展示，关联 `BUG-CRM-003` 继续保持未修复。

执行结果：

- 访问地址：`http://localhost:5175/`。
- 客户 5 `横岗水司` 审批 tab 已展示列 `申请时间`。
- 审批 `领取公海客户` 展示 `肖又兵`、`销售主管`、`待审批`、`2026-06-21 09:12` 和申请原因。
- 截图：`output/playwright/customer-workspace-bugfix-retest-approval.png`。

当前状态：已通过。`BUG-CRM-003` 复测通过，可关闭该缺陷。

#### SMOKE-059: 前端缺陷修复回归 - 默认 mock 模式不退化

步骤：

```bash
cd crm-web
npm run dev
```

1. 打开默认 mock 地址，例如 `http://localhost:5174/` 或 Vite 输出地址。
2. 查看客户工作台默认页面。
3. 切换销售机会、任务、审批相关 tab。

预期：

- 默认 mock 模式仍能打开，不请求真实 `/api/customers/*`。
- 客户工作台、销售机会、活动记录、任务审批、公海池模块切换不退化。
- 修复新增列后，表格布局不明显错乱。
- Console 无客户工作台业务 JS 错误。

执行结果：

- 访问地址：`http://localhost:5174/`。
- 默认 mock 模式客户工作台可打开，客户树和客户 3 资料正常展示。
- 销售机会 tab 可展示 `下一步动作`；任务 tab 可展示 `优先级` 和 `下一步动作`；审批空态切换未白屏。
- Network 未出现真实 `/api/customers/*` 客户接口请求。
- Console 仅有 `favicon.ico` 404，不属于客户工作台业务 JS 错误。
- 截图：`output/playwright/customer-workspace-bugfix-retest-mock.png`。

当前状态：已通过。

#### SMOKE-060: 前端缺陷修复回归 - 真实接口模式不白屏

步骤：

```bash
cd crm-web
VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort
```

1. 打开 `http://localhost:5175/`。
2. 观察默认客户工作台。
3. 快速切换资料、联系人、活动、销售机会、任务、审批 tab。

预期：

- 页面不白屏。
- 客户树、客户 3 详情和各 tab 仍能加载。
- 修复 `nextAction`、`priority`、`applyTime` 展示后，不影响客户 3 审批空态 `当前客户暂无审批`。
- Console 无客户工作台业务 JS 错误。

执行结果：

- 访问地址：`http://localhost:5175/`。
- 后端 `GET /api/health` 返回 HTTP 200，`status=ok`；`crm-mysql` 容器状态 healthy。
- 真实接口模式客户工作台正常加载，客户树、客户 3 详情和客户 3 子资源接口均返回 200。
- Console 无客户工作台业务 JS 错误。
- 模拟 `GET /api/customers/3` 返回 404 时，页面展示 `客户工作台加载失败`、`客户不存在: 3`、`暂无客户数据`，不白屏。
- 截图：`output/playwright/customer-workspace-bugfix-retest-error-state.png`。

当前状态：已通过。

#### SMOKE-061: 客户查重接口 - 名称 + 上级命中客户 3

命令：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"中心城水厂","parentCustomerId":2}' \
  http://localhost:8080/api/customers/duplicate-check
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 中能识别强重复或等价 duplicate level。
- 命中客户 `id=3`、`customerName=中心城水厂`。
- 匹配原因包含“客户名称 + 上级客户”或等价可读说明。
- 不返回 500。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=true
hasWeakDuplicate=false
matches.length=1
matchType=NAME_PARENT
duplicateLevel=STRONG
customerId=3
customerName=中心城水厂
parentCustomerId=2
parentCustomerName=龙城水务
matchReasons=["客户名称与上级客户重复"]
recommendedAction=BLOCK_OR_MANAGER_OVERRIDE
confidence=100

补充验证：使用 parentCustomerName=龙城水务 也能命中同一客户 3
```

#### SMOKE-062: 客户查重接口 - 手机号命中联系人 / 客户 3

命令：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"mobile":"13713917218"}' \
  http://localhost:8080/api/customers/duplicate-check
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- `data` 中能识别强重复或等价 duplicate level。
- 命中联系人手机号 `13713917218`，关联客户 `id=3`。
- 返回信息能帮助前端展示命中联系人 / 所属客户。
- 不返回 500。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=true
hasWeakDuplicate=false
matches.length=1
matchType=CONTACT_MOBILE
duplicateLevel=STRONG
customerId=3
customerName=中心城水厂
contactId=101
contactName=徐耀琳
matchedField=contactMobile
matchedValue=13713917218
matchReasons=["联系人手机号重复"]
recommendedAction=BLOCK_OR_MANAGER_OVERRIDE
confidence=100
```

#### SMOKE-063: 客户查重接口 - 简称中心弱匹配

命令：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerShortName":"中心"}' \
  http://localhost:8080/api/customers/duplicate-check
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- 返回弱匹配或等价 warning level。
- 能命中客户 `id=3` 或至少返回包含 `中心` 的客户候选。
- 匹配原因包含“客户简称弱匹配”或等价可读说明。
- 不应把简称弱匹配当作强拦截。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=true
matches.length=1
matchType=SHORT_NAME
duplicateLevel=WEAK
customerId=3
customerName=中心城水厂
customerShortName=中心城
matchedField=customerShortName
matchedValue=中心城
matchReasons=["客户简称相似"]
recommendedAction=WARN_ONLY
confidence=60
```

#### SMOKE-064: 客户查重接口 - 无重复场景

命令：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"不存在的测试水厂QA","parentCustomerId":2,"mobile":"19900001111","customerShortName":"QA临时无重复"}' \
  http://localhost:8080/api/customers/duplicate-check
```

预期：

- HTTP 状态为 `200`。
- JSON 顶层包含 `code/message/data`。
- 返回无重复或等价 none level。
- 匹配列表为空。
- 推荐动作可为继续创建或等价提示。
- 不返回 500。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches=[]
```

#### SMOKE-065: 客户查重接口 - 缺字段提示可读且不是 500

命令：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{}' \
  http://localhost:8080/api/customers/duplicate-check
```

预期：

- 不返回 HTTP 500。
- 响应仍为统一 JSON，包含 `code/message/data`。
- 返回 `ERROR` 或等价可读提示。
- 提示说明需要至少填写客户名称、手机号、统一社会信用代码、简称等查重字段之一。
- 前端可直接用该提示展示错误态。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches.length=1
matchType=VALIDATION
duplicateLevel=ERROR
message=请至少提供客户名称+上级客户、联系人手机号、统一社会信用代码或客户简称之一
matchReasons=["请至少提供客户名称+上级客户、联系人手机号、统一社会信用代码或客户简称之一"]
recommendedAction=COMPLETE_REQUIRED_FIELDS
confidence=0
说明：缺字段提示可读，且不是 500
```

#### SMOKE-066: 客户查重接口 - 编辑排除自身 / 不存在客户 ID / 信用代码样例缺口

命令：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerId":3,"customerName":"中心城水厂","parentCustomerId":2}' \
  http://localhost:8080/api/customers/duplicate-check

curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerId":999,"customerName":"中心城水厂","parentCustomerId":2}' \
  http://localhost:8080/api/customers/duplicate-check

curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"unifiedSocialCreditCode":"QA-SEED-NOT-AVAILABLE"}' \
  http://localhost:8080/api/customers/duplicate-check
```

预期：

- 编辑场景传 `customerId=3` 时，应排除自身，不把客户 3 自己当作重复拦截。
- 不存在 `customerId=999` 时不应返回 500；可以返回可读错误、忽略排除 ID 后继续查重，或按后端最终契约处理，但必须统一 JSON。
- 统一社会信用代码字段存在，但当前 seed 没有非空正向样例；若无法命中，只记录为 seed 样例缺口，不误判接口失败。
- 如果后端后续补 seed 信用代码样例，再增加正向命中复测。

当前状态：已通过。

本次实际结果：

```text
编辑排除自身：
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches=[]
说明：customerId=3 时排除自身，未把客户 3 自己当重复拦截

不存在 customerId=999：
HTTP 200
code=0
message=success
matches.length=1
matchType=VALIDATION
duplicateLevel=ERROR
message=编辑查重客户不存在: 999
recommendedAction=CHECK_CUSTOMER_ID
说明：返回可读错误，且不是 500

统一社会信用代码：
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches=[]
说明：当前 seed 无非空信用代码正向命中样例，记录为 seed 样例缺口，不判为接口失败
```

### 4.12 活动记录新增写接口 smoke

本节用于验证 `POST /api/customers/{customerId}/activities` 写链路。类比 Java：

```text
ActivityController / CustomerController
  -> CustomerService(@Transactional)
  -> IdGenerator
  -> CustomerMapper.insertActivity + insertActivityContacts
  -> MySQL
```

本轮测试允许执行 curl、只读 SQL，以及必要 cleanup SQL。cleanup 只删除本轮唯一标题 / 返回 id 对应的测试数据。

#### SMOKE-067: 活动新增写接口 - 后端健康与 MySQL 前置条件

命令：

```bash
curl -i --max-time 5 http://localhost:8080/api/health
docker compose ps crm-mysql
```

预期：

- 后端返回 HTTP 200。
- JSON 中 `status=ok`、`service=crm-server`。
- `crm-mysql` 状态为 healthy。

当前状态：已通过。

本次实际结果：

```text
HTTP 200
status=ok
service=crm-server

crm-mysql Up 16 hours (healthy), port 3307->3306
```

#### SMOKE-068: 活动新增写接口 - 成功创建客户 3 活动并读回

命令模板：

```bash
TITLE="QA活动新增接口事务验证-<timestamp>"

curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{
    "contactIds":[101,103],
    "activityType":"拜访",
    "activityPurpose":"跟进项目",
    "activityTime":"2026-06-23 10:00",
    "title":"'"${TITLE}"'",
    "content":"QA 验证活动新增主表和联系人关联事务写入。",
    "customerFeedback":"客户反馈待后续确认。",
    "followResult":"需再次跟进",
    "nextFollowTime":"2026-06-30 09:00",
    "opportunityId":201,
    "creatorId":3,
    "locationText":"QA 本地联调"
  }' \
  http://localhost:8080/api/customers/3/activities

curl -s --max-time 5 http://localhost:8080/api/customers/3/activities
```

预期：

- POST 返回 HTTP 200 或 201，统一 JSON 包含 `code/message/data`。
- `data.id` 是后端应用侧 `IdGenerator` 生成的 Long ID。
- `data.customerId=3`，`data.opportunityId=201`。
- `data.contactIds=[101,103]`。
- `data.activityType=拜访`，`data.nextFollowTime=2026-06-30 09:00`。
- `creatorName` 可读；传 `creatorId=3` 时预期为 `侯志刚`。
- GET `/api/customers/3/activities` 能读回该唯一标题。

当前状态：已通过。

本次实际结果：

```text
唯一标题：QA活动新增接口事务验证-20260623101513-v2
POST HTTP 200
code=0
message=success
id=1868752134075318272
customerId=3
opportunityId=201
contactIds=[101,103]
activityType=拜访
activityPurpose=跟进项目
activityTime=2026-06-23 10:00
nextFollowTime=2026-06-30 09:00
creatorName=侯志刚

GET /api/customers/3/activities 按唯一标题读回 1 条。
```

补充观察：

- 请求使用 `activityTime=2026-06-23 10:00`、`nextFollowTime=2026-06-30 09:00` 时通过。
- 如果请求带秒，例如 `2026-06-23 10:00:00`，当前后端返回 HTTP 400：`活动时间格式无效，请使用 yyyy-MM-dd HH:mm`。
- 因此前端表单接入时应按 `yyyy-MM-dd HH:mm` 提交，或后端另行确认是否要兼容带秒格式。

#### SMOKE-069: 活动新增写接口 - 数据库复核主表与联系人关联表

命令模板：

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 --table crm -e "
SELECT a.id, a.title, a.customer_id, a.opportunity_id, a.activity_type,
       DATE_FORMAT(a.activity_time, '%Y-%m-%d %H:%i:%s') AS activity_time,
       DATE_FORMAT(a.next_follow_time, '%Y-%m-%d %H:%i:%s') AS next_follow_time,
       a.created_by, u.display_name AS creator_name
FROM crm_activity_record a
LEFT JOIN sys_user u ON u.id = a.created_by
WHERE a.id = <returnedId> OR a.title = '<uniqueTitle>';

SELECT rel.activity_id, rel.contact_id, ct.customer_id AS contact_customer_id, ct.name
FROM crm_activity_contact_rel rel
JOIN crm_contact ct ON ct.id = rel.contact_id
WHERE rel.activity_id = <returnedId>
ORDER BY rel.contact_id;
"
```

预期：

- 主表存在 1 行本轮唯一标题活动。
- `customer_id=3`，`opportunity_id=201`，`activity_type=拜访`。
- `next_follow_time=2026-06-30 09:00:00`。
- 关联表存在联系人 `101/103` 两行，且联系人都属于客户 3。

当前状态：已通过。

本次实际结果：

```text
crm_activity_record:
id=1868752134075318272
title=QA活动新增接口事务验证-20260623101513-v2
customer_id=3
opportunity_id=201
activity_type=拜访
activity_purpose=跟进项目
activity_time=2026-06-23 10:00:00
next_follow_time=2026-06-30 09:00:00
created_by=3
creator_name=侯志刚
location_text=QA 本地联调

crm_activity_contact_rel:
activity_id=1868752134075318272, contact_id=101, contact_customer_id=3, name=徐耀琳
activity_id=1868752134075318272, contact_id=103, contact_customer_id=3, name=邓海波
```

#### SMOKE-070: 活动新增写接口 - cleanup 并确认残留为 0

命令模板：

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 crm -e "
START TRANSACTION;
DELETE FROM crm_activity_contact_rel WHERE activity_id = <returnedId>;
DELETE FROM crm_activity_record
WHERE id = <returnedId>
  AND title = '<uniqueTitle>'
  AND customer_id = 3;
COMMIT;

SELECT COUNT(*) AS activity_residue
FROM crm_activity_record
WHERE id = <returnedId> OR title = '<uniqueTitle>';

SELECT COUNT(*) AS relation_residue
FROM crm_activity_contact_rel
WHERE activity_id = <returnedId>;
"
```

预期：

- 只删除本轮创建的唯一标题 / 返回 id 数据。
- cleanup 后主表残留为 0。
- cleanup 后关联表残留为 0。

当前状态：已通过。

本次实际结果：

```text
cleanup 条件：id=1868752134075318272
cleanup 标题：QA活动新增接口事务验证-20260623101513-v2
success_activity_residue=0
success_relation_residue=0
activity_count_after_cleanup=5
max_activity_id_after_cleanup=305
rel_count_after_cleanup=5
```

#### SMOKE-071: 活动新增写接口 - 非法活动类型回滚

命令模板：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"contactIds":[101,103],"activityType":"短信","activityTime":"2026-06-23 10:00","title":"QA非法活动类型-<timestamp>","content":"QA 负例验证。","opportunityId":201,"creatorId":3}' \
  http://localhost:8080/api/customers/3/activities
```

预期：

- 返回 HTTP 400。
- 仍为统一 JSON，包含 `code/message/data`。
- 错误信息可读，说明活动类型非法或不可用。
- 用唯一标题查询活动主表和关联表，均无新增。

当前状态：已通过。

本次实际结果：

```text
标题：QA非法活动类型-20260623101513
HTTP 400
code=400
message=活动类型无效: 短信
data=null
activity_rows=0
bad_type_rel_rows=0
```

#### SMOKE-072: 活动新增写接口 - 联系人不属于客户回滚

命令模板：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"contactIds":[106],"activityType":"拜访","activityTime":"2026-06-23 10:00","title":"QA联系人跨客户-<timestamp>","content":"QA 负例验证。","opportunityId":201,"creatorId":3}' \
  http://localhost:8080/api/customers/3/activities
```

预期：

- 返回 HTTP 400。
- 仍为统一 JSON，包含 `code/message/data`。
- 错误信息可读，说明联系人不属于当前客户。
- 用唯一标题查询活动主表和关联表，均无新增。

当前状态：已通过。

本次实际结果：

```text
标题：QA联系人跨客户-20260623101513
HTTP 400
code=400
message=联系人不属于当前客户: [106]
data=null
activity_rows=0
bad_contact_rel_rows=0
```

#### SMOKE-073: 活动新增写接口 - 客户 999 返回统一 404

命令模板：

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"contactIds":[],"activityType":"拜访","activityTime":"2026-06-23 10:00","title":"QA客户不存在-<timestamp>","content":"QA 负例验证。","creatorId":3}' \
  http://localhost:8080/api/customers/999/activities
```

预期：

- 返回 HTTP 404。
- 仍为统一 JSON，包含 `code/message/data`。
- 错误信息可读，说明客户不存在。
- 用唯一标题查询活动主表和关联表，均无新增。

当前状态：已通过。

本次实际结果：

```text
标题：QA客户不存在-20260623101513
HTTP 404
code=404
message=客户不存在: 999
data=null
activity_rows=0
missing_customer_rel_rows=0
```

### 4.13 联系人一级模块 + 客户/组织节点分层待执行 smoke

本节基于 2026-06-23 阶段验收反馈准备，只写验收清单，不执行未完成页面或接口。

验收口径调整：

- 联系人需要成为一级模块，不能只藏在客户详情 tab。
- 客户工作台仍需能看到当前客户联系人列表。
- `crm_customer` 当前可能同时承载组织层级和真实客户。最新 PM 口径已收紧：`isRealCustomer=true` 只认直接业务互动证据，即有联系人 OR 活动 OR 机会 OR 任务 OR 审批 OR 公海记录；无上述证据的集团/水司/目录节点应为 `ORGANIZATION`。
- `ownerName/ownerUserId` 只作为负责人/归属展示字段，客户类型 `水厂/公司` 只作为展示/分类字段，二者都不能单独作为真实客户依据。
- 当前 seed 若使 `龙岗水务集团`、`龙城水务` 仍被判为 `CUSTOMER`，必须记录为有活动/机会等直接业务记录导致的 seed 事实，不得写成 owner 或客户类型导致。
- 这是阶段验收口径调整，不把旧文档中“所有 customer 都算客户”的表述直接记为缺陷。

类比 Java 分层：

```text
联系人一级模块页面
  -> Contact API client / DTO adapter
  -> ContactController
  -> Service
  -> Mapper
  -> MySQL

客户树分层页面
  -> CustomerController
  -> Service 派生 nodeType/isRealCustomer/contactCount/hasBusinessActivity
  -> Mapper
  -> MySQL
```

#### 阶段验收复核重点

执行前置条件：前端联系人一级模块、客户/组织节点分层展示、后端 `GET /api/contacts` 或等价联系人读取接口、客户树/统计分层字段或派生规则完成后再执行。本节当前只作为复核 checklist，状态均为待前端/后端完成后执行。

| 复核项 | 必须确认的点 | 对应 SMOKE | 当前状态 |
|---|---|---|---|
| 一级导航联系人入口 | 一级导航或一级模块中能看到“联系人”，不只藏在客户详情 tab | SMOKE-074 | 已通过 |
| 联系人列表字段 | 全局联系人列表展示所属客户、手机号、微信、职务/角色、影响力、最近跟进 | SMOKE-074 / SMOKE-076 | 部分通过；接口过滤失败见 BUG-CRM-004 |
| 新增联系人入口与预览 | 有新增联系人入口；后端写接口未完成前支持本地待保存预览，不写正式数据 | SMOKE-075 | 已通过 |
| 所属客户选择口径 | 纯组织节点不应默认作为联系人所属客户；真实客户必须有联系人/活动/机会/任务/审批/公海记录任一直接业务证据 | SMOKE-075 / SMOKE-078 | 部分通过；当前 seed 无纯组织节点样例 |
| 客户树分层 | 客户树能区分组织节点和真实客户；owner、客户类型不能单独把集团/水司等目录节点判为真实客户 | SMOKE-078 | 部分通过；字段和标签可见，缺 `ORGANIZATION` 正向样例 |
| 客户统计口径 | 客户数量、销售持有量、公海池相关统计不把无直接业务互动证据的组织节点计入真实客户 | SMOKE-079 | 阻塞 / 覆盖缺口，缺纯组织节点 seed |
| 联系人一致性 | 客户详情联系人 tab 与全局联系人列表中同一联系人字段一致 | SMOKE-077 | 失败，见 BUG-CRM-005 |

#### SMOKE-074: 联系人一级模块 - mock 页面入口和列表 smoke

步骤：

1. 启动前端默认 mock 模式。
2. 打开 CRM 页面，查看主导航或一级模块入口。
3. 进入“联系人”模块。

预期：

- 能看到一级“联系人”入口，不只在客户详情 tab 中出现。
- 全局联系人列表可见。
- 列表至少展示联系人姓名、所属客户、手机号、微信、职务/角色、影响力、最近跟进。
- 页面有“新增联系人”入口。
- 页面无白屏、无未捕获前端异常。

实际结果：已通过。2026-06-23 16:16 CST 执行默认 mock 页面 `http://localhost:5174/`，一级“联系人”导航可见；全局联系人列表展示联系人姓名、所属客户、手机号、微信、职务/角色、影响力、最近跟进/活动；“新增联系人”入口可见，页面无白屏。

#### SMOKE-075: 联系人一级模块 - 新增联系人本地待保存预览

步骤：

1. 进入一级联系人模块。
2. 点击“新增联系人”。
3. 分别验证空姓名、未选所属客户、正常填写三种场景。
4. 所属客户选择器中尝试选择真实客户 `中心城水厂`，并观察纯组织节点 `龙岗水务集团`、`龙城水务` 的处理。

预期：

- 姓名、所属客户等必填项缺失时有可读提示。
- 所属客户默认选择按直接业务互动证据判定的真实客户，不应默认选择纯组织节点。
- 如果纯组织节点可见，应有视觉区分或禁用/提示，避免联系人挂到非真实客户节点。
- 后端写接口未完成前，只展示本地待保存预览，不请求未完成写接口，不写正式数据。

实际结果：已通过。2026-06-23 16:16 CST 在默认 mock 页面执行：空表单点击“生成本地预览”后提示“请选择所属真实客户”“请填写联系人姓名”；选择 `中心城水厂`，填写 `QA联系人预览 / 13900001111 / qa-contact-preview / QA工程师 / 测试角色 / 影响人` 后生成“本地待保存预览”，页面说明“没有请求后端接口”。

备注：所属客户下拉中 `龙岗水务集团`、`龙城水务` 可见；本轮后端客户树返回二者 `isRealCustomer=true`，且客户 1 有活动/机会、客户 2 有机会，因此记录为当前 seed 事实，不按“纯组织节点误选”报缺陷。

#### SMOKE-076: 联系人真实接口 - GET /api/contacts smoke

命令模板：

```bash
curl -i --max-time 5 http://localhost:8080/api/contacts
curl -i --max-time 5 "http://localhost:8080/api/contacts?customerId=3"
curl -i --max-time 5 "http://localhost:8080/api/contacts?keyword=徐耀琳"
```

预期：

- HTTP 200。
- 统一 JSON 包含 `code/message/data`。
- `data` 为数组或分页对象，按后端最终契约校验。
- 联系人字段至少包含 `contactId/id`、`name`、`mobile`、`wechat`、`title/position`、`role/contactRole`、`influenceLevel`、`customerId`、`customerName`、`latestActivityTime/latestFollowTime`。
- `customerId=3` 只返回客户 3 的联系人。
- 无结果时返回空数组或空分页，不返回 500。

实际结果：失败。2026-06-23 16:17 CST 执行：

```bash
curl -i --max-time 5 http://localhost:8080/api/contacts
curl -i --max-time 5 "http://localhost:8080/api/contacts?customerId=3"
curl -i --max-time 5 --get --data-urlencode "keyword=徐耀琳" http://localhost:8080/api/contacts
```

结果：

- `GET /api/contacts` 返回 HTTP 200，统一 JSON `code/message/data`，字段包含 `contactId/name/mobile/wechat/title/role/influenceLevel/customerId/customerName/latestActivityTime`。
- `customerId=3` 仍返回 7 个全量联系人，包含客户 4/6/7/8 联系人，不符合“只返回客户 3 联系人”的预期。
- `keyword=徐耀琳` 使用 URL 编码后仍返回 7 个全量联系人，不符合搜索过滤预期。

缺陷：已记录 BUG-CRM-004，严重级别 P1，责任角色后端。

#### SMOKE-077: 联系人一致性 - 客户详情 tab 与全局联系人列表

步骤：

1. 在全局联系人列表筛选或搜索客户 3。
2. 记录 `徐耀琳`、`邓海波` 等联系人展示字段。
3. 进入客户工作台，打开客户 3 详情联系人 tab。
4. 对比同一联系人字段。

预期：

- 同一联系人在两个入口中姓名、所属客户、手机号、微信、职务/角色、影响力、最近跟进一致。
- 不应出现全局列表有微信/影响力但客户详情 tab 丢失，或反向丢失。
- 客户详情联系人 tab 仍可用，定位为“当前客户联系人视图”。

首次执行结果：失败。2026-06-23 16:23 CST 执行真实接口模式 `http://localhost:5175/`：

- 全局联系人列表中客户 3 的 `徐耀琳`、`邓海波` 展示姓名、所属客户、手机号、微信、影响力、最近跟进/活动。
- 客户工作台客户 3 联系人 tab 中同一联系人展示姓名、角色、部门、职务、手机号、微信、影响力、主要联系人。
- 客户详情联系人 tab 缺少“最近跟进/活动”字段，导致与全局联系人列表不一致。

缺陷：已记录 BUG-CRM-005，严重级别 P1，责任角色前端。

复测结果：通过。2026-06-23 16:42 CST 只复测 BUG-CRM-005 / SMOKE-077：

- 全局联系人列表仍展示“最近跟进/活动”，徐耀琳 / 邓海波均可看到 `2026-06-07 21:49`。
- 客户工作台客户 3 “联系人 (3)”tab 已补齐“最近跟进/活动”列。
- 徐耀琳行展示 `13713917218 / xyl-water / 影响人 / 2026-06-07 21:49`。
- 邓海波行展示 `13691768203 / 关键决策人 / 2026-06-07 21:49`。

结论：BUG-CRM-005 复测通过，可关闭。

#### SMOKE-078: 客户树分层 - 组织节点和真实客户视觉/字段区分

步骤：

1. 打开客户工作台。
2. 查看 `龙岗水务集团 -> 龙城水务 -> 中心城水厂`。
3. 观察每个节点的视觉样式、标签或字段。
4. 如真实接口已完成，检查客户树 DTO 或详情 DTO 中的分层字段。

预期：

- `isRealCustomer=true` 只由直接业务互动证据决定：有联系人 OR 活动 OR 机会 OR 任务 OR 审批 OR 公海记录。
- 无上述证据的 `龙岗水务集团`、`龙城水务` 等集团/水司/目录节点显示为 `ORGANIZATION`。
- `ownerName/ownerUserId` 和客户类型 `水厂/公司` 不能单独把节点判为真实客户。
- 如果当前 seed 中 `龙岗水务集团`、`龙城水务` 因活动/机会等直接业务记录仍为 `CUSTOMER`，记录为 seed 事实，不误写成 owner 或客户类型导致。
- 后端可通过 `nodeType`、`isRealCustomer`、`contactCount`、`hasBusinessActivity` 或等价字段/派生规则支撑页面判断。

实际结果：部分通过 / 覆盖缺口。2026-06-23 16:28 CST 执行：

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/tree
curl -i --max-time 5 http://localhost:8080/api/customers/1/activities
curl -i --max-time 5 http://localhost:8080/api/customers/1/opportunities
curl -i --max-time 5 http://localhost:8080/api/customers/2/opportunities
```

结果：

- 客户树 DTO 已返回 `nodeType/isRealCustomer/contactCount/hasBusinessActivity`，页面也显示“真实客户”标签。
- 客户 1 `龙岗水务集团` 返回 `isRealCustomer=true`，且存在活动 `305` 和机会 `204`，符合“有直接业务证据即真实客户”。
- 客户 2 `龙城水务` 返回 `isRealCustomer=true`，且存在机会 `205`，符合“有直接业务证据即真实客户”。
- 当前 seed 中未发现无联系人、无活动、无机会、无任务、无审批、无公海记录的纯组织节点，因此无法验证 `ORGANIZATION` 正向展示。

结论：接口字段和页面标签链路可用；纯组织节点正向样例是 seed 覆盖缺口，不记录为业务缺陷。

#### SMOKE-079: 客户统计口径 - 组织节点不计入真实客户

步骤：

1. 打开客户工作台或统计区。
2. 查看客户数量、销售持有量、公海池入口或相关统计。
3. 对照客户树中组织节点和真实客户数量。

预期：

- 统计口径只计算按直接业务互动证据判定的真实客户。
- 无联系人、无活动、无机会、无任务、无审批、无公海记录的组织节点不计入销售客户。
- `ownerName/ownerUserId`、负责人归属、客户类型 `水厂/公司` 都不能单独计入真实客户。
- 若后端暂未提供显式字段，页面应使用约定派生规则；规则需与后端/数据库文档一致。
- 口径调整后，旧的“所有 customer 行都算客户”只能作为历史口径，不作为本阶段验收标准。

实际结果：阻塞 / 覆盖缺口。2026-06-23 16:28 CST 页面统计显示客户数 `8`，客户树 8 个节点均返回 `isRealCustomer=true`，且抽查客户 1/2 可证明存在直接业务互动证据。由于当前 seed 没有纯组织节点样例，无法验证“组织节点不计入真实客户统计”的排除逻辑。

建议：数据库或后端提供至少一个无联系人、无活动、无机会、无任务、无审批、无公海记录的集团/水司/目录节点，QA 再补跑 SMOKE-078 / SMOKE-079 的 `ORGANIZATION` 正向展示和统计排除验证。

### 4.14 前端客户工作台真实接口页面 smoke

本节用于前端客户工作台从 `demoData.ts` 切换到真实 HTTP 接口后执行浏览器级 smoke。当前仅准备待执行 SOP，不记录为真实接口页面结果。

类比前后端联调：

```text
浏览器页面 -> API client / DTO adapter -> 后端 Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-026: 页面启动与控制台检查

命令 / 步骤：

```bash
cd crm-web
npm run dev
```

然后在浏览器打开 Vite 输出的本地地址，进入客户工作台页面。

预期：

- 页面正常加载，不白屏。
- 浏览器 Console 没有未捕获异常。
- Network 中客户工作台相关接口没有持续 pending。
- 后端未启动时页面有合理错误提示或空态，不应白屏。

当前状态：待前端页面正式切真实接口后执行。

#### SMOKE-027: 客户树从接口渲染

步骤：

1. 打开客户工作台页面。
2. 查看左侧客户树。

预期：

- 客户树数据来自 `GET /api/customers/tree`。
- 能看到 `龙岗水务集团 -> 龙城水务 -> 中心城水厂` 层级。
- 节点展开 / 收起正常。
- 叶子节点没有子客户时不报错。

当前状态：待前端页面正式切真实接口后执行。

#### SMOKE-028: 点击客户 3 后详情展示

步骤：

1. 在客户树中点击 `中心城水厂`。
2. 或通过页面已有交互选中客户 ID 3。

预期：

- 详情卡展示 `中心城水厂`。
- 展示客户基础信息：类型、来源、负责人、状态、地址、最近跟进时间、下次跟进时间。
- 展示客户微信字段或微信折叠展示值。
- 微信字段为空时显示合理空态，不出现 `undefined`、`null` 直出。

当前状态：待前端页面正式切真实接口后执行。

#### SMOKE-029: 五个业务区域真实数据或空态

步骤：

1. 选中客户 3。
2. 依次查看联系人、活动、机会、任务、审批区域。

预期：

- 联系人区域调用 `GET /api/customers/3/contacts`，能展示联系人真实数据；字段包含微信和影响力。
- 活动区域调用 `GET /api/customers/3/activities`，能展示活动真实数据；字段包含 `nextFollowTime`。
- 机会区域调用 `GET /api/customers/3/opportunities`，能展示机会真实数据；字段包含 `nextAction`。
- 任务区域调用 `GET /api/customers/3/tasks`，能展示任务真实数据；字段包含 `priority` 和 `nextAction`。
- 审批区域调用 `GET /api/customers/3/approvals`，能展示审批真实数据。
- 如果某个区域接口返回空数组，页面显示合理空态，不白屏、不报错。

当前状态：待前端页面正式切真实接口后执行。

#### SMOKE-030: 任务优先级和审批字段展示

步骤：

1. 选中客户 3。
2. 查看任务区域和审批区域。

预期：

- 任务优先级只显示 `紧急 / 重要 / 普通`。
- 不应显示旧值 `高 / 中 / 低`，除非产品确认了兼容映射。
- 审批字段 `reason`、`applyReason`、`remark` 不丢失。
- 如果后端字段名是 `reason`，前端 adapter 应正确映射到页面展示所需字段。
- `applyTime`、`approverName` 正常展示。

当前状态：待前端页面正式切真实接口后执行。

#### SMOKE-031: 404 / 接口失败页面容错

步骤：

1. 使用浏览器 DevTools 或测试环境模拟客户详情 / 子资源接口返回 404 或 500。
2. 或访问不存在客户 ID 的详情入口。

预期：

- 页面有错误提示、空态或重试入口。
- 不白屏。
- 不出现未捕获异常。
- 已加载的其他区域不应被一个失败接口全部拖垮。

当前状态：待前端页面正式切真实接口后执行。

### 5. 失败时排查方向

| 现象 | 可能原因 | 排查命令 |
|---|---|---|
| `curl /api/health` 连接失败 | 后端未启动或端口不是 8080 | 确认后端启动日志 |
| MySQL 不是 healthy | 容器未启动或初始化失败 | `docker compose ps crm-mysql` |
| smoke SQL 报错 | 表结构或初始化数据异常 | 检查 `database/init/*.sql` |
| 前端测试失败 | 前端逻辑或测试断言变化 | `cd crm-web && npm test -- --run` |
| 客户接口返回字段缺失 | 后端 DTO 与前端类型不一致 | 对照 `crm-web/src/domain/types.ts` |

---

## English Version

### 1. Purpose

This runbook is the local smoke test SOP for the CRM project. It is like a pre-release checklist for a Java project: it does not change business code, and only verifies whether frontend tests, backend APIs, MySQL, and core data checks work.

### 2. Local Prerequisites

| Target | Command | Passing Standard |
|---|---|---|
| MySQL container | `docker compose ps crm-mysql` | `crm-mysql` is `healthy`, with port mapping `3307->3306` |
| Backend service | `curl -i http://localhost:8080/api/health` | Returns `200`, with `status=ok` and `service=crm-server` |
| Frontend project | `cd crm-web && npm test -- --run` | All Vitest tests pass |
| Seed data | `docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 < database/verify/smoke.sql` | Customer, contact, activity, opportunity, task, and approval seed data can be queried |

Start MySQL if needed:

```bash
docker compose up -d crm-mysql
```

Start frontend dev server if needed:

```bash
cd crm-web
npm run dev
```

If the backend is not running, ask the backend engineer to start `crm-server` on `localhost:8080`.

### 3. Copyable Commands

#### 3.1 Backend Health Check

```bash
curl -i --max-time 5 http://localhost:8080/api/health
```

Expected:

```text
HTTP/1.1 200
```

Key JSON fields:

```json
{
  "service": "crm-server",
  "status": "ok",
  "timestamp": "..."
}
```

Current result: passed. It still passed in the 2026-06-22 phase-four regression run.

Latest response:

```json
{"service":"crm-server","status":"ok","timestamp":"2026-06-22T08:46:14.634384544Z"}
```

#### 3.2 Customer Tree API

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/tree
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code`, `message`, and `data`.
- `data` is an array.
- Customer nodes contain `id`, `customerName`, `customerType`, `parentCustomerId`, `status`, and `children`.
- The hierarchy should include something like `Longgang Water Group -> Longcheng Water -> Central City Water Plant`.

Current result: passed. It still passed in the 2026-06-22 phase-four regression run.

Latest response excerpt:

```json
{
  "code": 0,
  "message": "success",
  "data": [
    {
      "id": 1,
      "customerName": "龙岗水务集团",
      "customerType": "集团",
      "children": [
        {
          "id": 2,
          "customerName": "龙城水务",
          "customerType": "水司"
        }
      ]
    }
  ]
}
```

#### 3.3 Customer Detail API

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code`, `message`, and `data`.
- `data.id` is `3`.
- `data.customerName` is `中心城水厂`.
- Key fields include `customerType`, `parentCustomerId`, `phone`, `province`, `city`, `district`, `customerSource`, `ownerName`, `status`, `lastFollowTime`, and `nextFollowTime`.

Current result: passed. It still passed in the 2026-06-22 phase-four regression run.

Latest response:

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 3,
    "customerName": "中心城水厂",
    "customerType": "水厂",
    "parentCustomerId": 2,
    "phone": "13972716789",
    "province": "广东省",
    "city": "深圳市",
    "district": "龙岗区",
    "customerSource": "Excel导入",
    "ownerName": "侯志刚",
    "status": "正常",
    "lastFollowTime": "2026-06-12 10:30",
    "nextFollowTime": "2026-06-30 09:00"
  }
}
```

#### 3.4 Frontend Unit Tests

```bash
cd crm-web
npm test -- --run
```

Expected:

- Vitest starts successfully.
- All test files pass.
- All test cases pass.

Current result: passed. After the frontend field-adaptation red state was fixed, the phase-four regression run passed.

Latest result:

```text
Test Files  6 passed (6)
Tests       12 passed (12)
```

#### 3.5 Database Smoke SQL

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 < database/verify/smoke.sql
```

Expected:

- SQL runs successfully.
- Core seed data can be queried.
- Customer hierarchy is visible.
- Activity records are linked to contacts.

Current result: passed.

Latest result:

```text
customers      6
contacts       3
activities     2
opportunities  1
tasks          1
approvals      1
```

Key data chain:

```text
Longgang Water Group -> Longcheng Water -> Central City Water Plant
Activity 301 -> Xu Yaolin, Deng Haibo
Activity 302 -> Xu Long
```

### 4. Passed / Pending Items

| ID | Check | Current Status |
|---|---|---|
| SMOKE-001 | MySQL container health check | Passed |
| SMOKE-002 | Backend `GET /api/health` | Passed |
| SMOKE-003 | Backend `GET /api/customers/tree` | Passed |
| SMOKE-004 | Backend `GET /api/customers/3` | Passed |
| SMOKE-005 | Frontend `npm test -- --run` | Passed, 6 test files / 12 tests after field-adaptation tests recovered |
| SMOKE-006 | Database `database/verify/smoke.sql` | Passed |
| SMOKE-007 | Browser-level page smoke | Pending; requires frontend page startup and manual or automated verification |
| SMOKE-008 | Customer create, update, dedup write API smoke | Pending; waiting for backend write APIs |
| SMOKE-009 | Customer WeChat field smoke | Pending; waiting for customer WeChat fields to land in API, database, and UI |
| SMOKE-010 | Contact WeChat and influence smoke | Pending; waiting for contact fields and enum to land |
| SMOKE-011 | Opportunity and task `nextAction` smoke | Pending; waiting for opportunity/task APIs and pages |
| SMOKE-012 | Task `priority` dictionary smoke | Pending; waiting for urgent / important / normal dictionary and legacy compatibility decision |
| SMOKE-013 | `GET /api/customers/{id}/contacts` | Passed; customer 3 returned 3 contacts; Xu Yaolin has `wechat=xyl-water` and `influenceLevel=影响人` |
| SMOKE-014 | `GET /api/customers/{id}/activities` | Passed; customer 3 returned 2 activities; activity items include `nextFollowTime` |
| SMOKE-015 | `GET /api/customers/{id}/opportunities` | Passed; customer 3 returned 1 opportunity; opportunity includes `nextAction=补充现场设备参数和预算范围` |
| SMOKE-016 | `GET /api/customers/999/contacts` | Passed; missing customer returned `404` with `code/message/data` |
| SMOKE-017 | `GET /api/customers/{id}/tasks` | Passed; customer 3 returned 1 task with `priority=紧急` and `nextAction=补充预算范围和现场设备参数` |
| SMOKE-018 | `GET /api/customers/{id}/approvals` | Passed; customer 3 returned 1 approval with `approvalType/reason/status/applyTime/approverName` |
| SMOKE-019 | `GET /api/customers/999/tasks` | Passed; missing customer returned `404` with `code/message/data` |
| SMOKE-020 | `GET /api/customers/999/approvals` | Passed; missing customer returned `404` with `code/message/data` |
| SMOKE-021 | Backend phase-five A: `GET /api/health` does not regress | Passed; HTTP 200, `status=ok`, `service=crm-server` |
| SMOKE-022 | Backend phase-five A: `GET /api/customers/tree` reads MySQL seed | Passed; returned 8 customers, including `龙岗水务集团 -> 龙城水务 -> 中心城水厂` and customer 7 `武汉某水务公司` |
| SMOKE-023 | Backend phase-five A: `GET /api/customers/3` reads Central City Water Plant detail | Passed; returned `中心城水厂` with `wechat=中心城项目群` |
| SMOKE-024 | Backend phase-five A: `GET /api/customers/7` reads Wuhan water company | Passed; returned `武汉某水务公司`, proving MySQL seed data is being read |
| SMOKE-025 | Backend phase-five A: `GET /api/customers/999` returns unified 404 | Passed; HTTP 404 with `code/message/data` |
| SMOKE-026 | Frontend customer workspace real API page startup | Pending; wait for frontend page to officially switch to real APIs |
| SMOKE-027 | Frontend customer tree real API rendering | Pending; wait for frontend page to officially switch to real APIs |
| SMOKE-028 | Frontend customer 3 detail and WeChat field display | Pending; wait for frontend page to officially switch to real APIs |
| SMOKE-029 | Frontend contacts / activities / opportunities / tasks / approvals real data or empty states | Pending; wait for frontend page to officially switch to real APIs |
| SMOKE-030 | Frontend task priority and approval field display | Pending; wait for frontend page to officially switch to real APIs |
| SMOKE-031 | Frontend backend 404 / API failure tolerance | Pending; wait for frontend page to officially switch to real APIs |
| SMOKE-032 | Backend phase-five B: `GET /api/health` does not regress | Passed; HTTP 200, `status=ok`, `service=crm-server` |
| SMOKE-033 | Backend phase-five B: `GET /api/customers/3/contacts` reads MySQL contacts | Passed; returned 3 contacts; primary contact `邓海波` is first with `isPrimary=true`; `徐耀琳` keeps `wechat=xyl-water` and `influenceLevel=影响人` |
| SMOKE-034 | Backend phase-five B: `GET /api/customers/999/contacts` returns unified 404 | Passed; HTTP 404 with `code/message/data` |
| SMOKE-035 | Backend phase-five C: `GET /api/health` does not regress | Passed; HTTP 200, `status=ok`, `service=crm-server` |
| SMOKE-036 | Backend phase-five C: `GET /api/customers/3/opportunities` reads MySQL opportunities | Passed; returned 1 opportunity; `latestActivityTime=2026-06-07 21:49`, `nextAction=补充现场设备参数和预算范围`, and amount/stage/owner/status fields exist |
| SMOKE-037 | Backend phase-five C: `GET /api/customers/999/opportunities` returns unified 404 | Passed; HTTP 404 with `code/message/data` |
| SMOKE-038 | Backend phase-five D: `GET /api/health` does not regress | Passed; HTTP 200, `status=ok`, `service=crm-server` |
| SMOKE-039 | Backend phase-five D: `GET /api/customers/3/activities` reads MySQL activities | Passed; returned 2 activities ordered `302 -> 301`; activity 301 has `nextFollowTime=2026-06-30 09:00` and `contactIds=[101,103]`; activity 302 has `contactIds=[102]` |
| SMOKE-040 | Backend phase-five D: `GET /api/customers/999/activities` returns unified 404 | Passed; HTTP 404 with `code/message/data` |
| SMOKE-041 | Backend phase-five E: `GET /api/health` does not regress | Passed; HTTP 200, `status=ok`, `service=crm-server` |
| SMOKE-042 | Backend phase-five E: `GET /api/customers/3/tasks` reads MySQL tasks | Passed; returned task `401` with `priority=紧急`, `nextAction=补充预算范围和现场设备参数`, and `opportunityId=201` |
| SMOKE-043 | Backend phase-five E: `GET /api/customers/7/tasks` reads MySQL-only task | Passed; returned task `402`, proving the response is not from the old Demo path |
| SMOKE-044 | Backend phase-five E: `GET /api/customers/999/tasks` returns unified 404 | Passed; HTTP 404 with `code/message/data` |
| SMOKE-045 | Backend phase-five F: `GET /api/health` does not regress | Passed; HTTP 200, `status=ok`, `service=crm-server` |
| SMOKE-046 | Backend phase-five F: `GET /api/customers/5/approvals` reads MySQL approval | Passed; returned approval `501` with `approvalType=领取公海客户`, `status=待审批`, and `applyTime=2026-06-21 09:12` |
| SMOKE-047 | Backend phase-five F: `GET /api/customers/3/approvals` existing customer with empty approvals | Passed; HTTP 200 with `data=[]`, matching MySQL seed difference |
| SMOKE-048 | Backend phase-five F: `GET /api/customers/999/approvals` returns unified 404 | Passed; HTTP 404 with `code/message/data` |
| SMOKE-049 | Frontend real API mode prerequisites | Passed; backend 8080 is healthy, MySQL is healthy, and 5175 real API mode with `/api` proxy is available |
| SMOKE-050 | Frontend real API page startup and customer tree loading | Passed; page is accessible and customer tree shows 8 customers plus `龙岗水务集团 -> 龙城水务 -> 中心城水厂` |
| SMOKE-051 | Default customer 3 detail and customer WeChat display | Passed; default customer 3 shows `中心城水厂`, and customer group shows `中心城项目群` |
| SMOKE-052 | Customer 3 contacts / activities / opportunities / tasks display | Partially passed; contacts/activities/opportunities/tasks data render, but BUG-CRM-002 found: opportunity `nextAction` and task `priority/nextAction` are not displayed |
| SMOKE-053 | Customer 3 approval empty-array empty state | Passed; `GET /api/customers/3/approvals` returns 200 + `data=[]`, and page shows `当前客户暂无审批` |
| SMOKE-054 | Switch to customer 5 and verify approval display | Partially passed; customer 5 approval `501` renders, but BUG-CRM-003 found: approval `applyTime` is not displayed |
| SMOKE-055 | Page error state for API failure or 404 | Passed; simulated customer detail 404 shows an error message and empty state without blank screen |
| SMOKE-056 | BUG-CRM-002 retest: customer 3 opportunity displays `nextAction` | Passed; real API mode customer 3 opportunity tab displays the `下一步动作` column and `补充现场设备参数和预算范围` |
| SMOKE-057 | BUG-CRM-002 retest: customer 3 task displays `priority` and `nextAction` | Passed; real API mode customer 3 task tab displays `priority=紧急` and `nextAction=补充预算范围和现场设备参数` |
| SMOKE-058 | BUG-CRM-003 retest: customer 5 approval displays `applyTime` | Passed; real API mode customer 5 approval tab displays `applyTime=2026-06-21 09:12` |
| SMOKE-059 | Frontend defect-fix regression: default mock mode does not regress | Passed; `http://localhost:5174/` mock mode opens, opportunity/task/approval tabs switch, and no customer-workspace business JS error appears |
| SMOKE-060 | Frontend defect-fix regression: real API mode does not blank-screen | Passed; `http://localhost:5175/` real API mode loads; simulated customer detail 404 shows readable error and empty states without a blank screen |
| SMOKE-061 | Customer duplicate-check API: name + parent hits customer 3 | Passed; HTTP 200, strong duplicate hits customer 3 with `duplicateLevel=STRONG` |
| SMOKE-062 | Customer duplicate-check API: mobile hits contact / customer 3 | Passed; HTTP 200, mobile hits contact 101 Xu Yaolin / customer 3 with `duplicateLevel=STRONG` |
| SMOKE-063 | Customer duplicate-check API: short name `中心` weak match | Passed; HTTP 200, weak match hits customer 3 with `duplicateLevel=WEAK` and `recommendedAction=WARN_ONLY` |
| SMOKE-064 | Customer duplicate-check API: no-duplicate scenario | Passed; HTTP 200 with `hasStrongDuplicate=false`, `hasWeakDuplicate=false`, and `matches=[]` |
| SMOKE-065 | Customer duplicate-check API: missing fields return readable guidance, not 500 | Passed; HTTP 200 with `duplicateLevel=ERROR` and readable required-field guidance |
| SMOKE-066 | Customer duplicate-check API: edit excludes self / missing customer ID / credit-code seed gap | Passed; edit self-exclusion and customer 999 readable error are not 500; credit-code positive hit remains a seed sample gap |
| SMOKE-067 | Create-activity write API: backend health and MySQL prerequisites | Passed; `GET /api/health` returned HTTP 200 / `status=ok`, and `crm-mysql` was healthy |
| SMOKE-068 | Create-activity write API: create customer 3 activity and read back | Passed; unique title `QA活动新增接口事务验证-20260623101513-v2` was created with id `1868752134075318272`, and GET read it back |
| SMOKE-069 | Create-activity write API: database review of main and relation rows | Passed; main row had `customer_id=3`, `opportunity_id=201`, `activity_type=拜访`; relation rows were contacts `101/103` |
| SMOKE-070 | Create-activity write API: cleanup test data and confirm zero residue | Passed; deleted this round's returned-id / unique-title data, and both activity and relation residue were 0 |
| SMOKE-071 | Create-activity write API: illegal activity type rolls back | Passed; `activityType=短信` returned HTTP 400, with no main/relation rows created |
| SMOKE-072 | Create-activity write API: contact outside customer rolls back | Passed; customer 3 with contact 106 returned HTTP 400, with no main/relation rows created |
| SMOKE-073 | Create-activity write API: customer 999 returns unified 404 | Passed; customer 999 returned HTTP 404, with no main/relation rows created |
| SMOKE-074 | Top-level Contacts module: mock page entry and list smoke | Passed; default mock page has first-level Contacts navigation, global contact list, required fields, and create-contact entry |
| SMOKE-075 | Top-level Contacts module: local pending-save preview for contact creation | Passed; readable required-field validation and local pending-save preview work without calling a contact write API |
| SMOKE-076 | Contact real API: `GET /api/contacts` smoke | Failed; endpoint returns 200 and fields are complete, but `customerId=3` and `keyword` query params do not filter results; see BUG-CRM-004 |
| SMOKE-077 | Contact consistency: customer detail tab vs global contact list | Retest passed; customer detail contact tab now shows latest follow-up/activity, BUG-CRM-005 can be closed |
| SMOKE-078 | Customer tree separation: organization nodes vs real customers | Partially passed; tree DTO and UI tags exist, but current seed has no pure organization node sample to verify `ORGANIZATION` positive display |
| SMOKE-079 | Customer statistics scope: organization nodes are not counted as real customers | Blocked / coverage gap; all 8 current nodes have direct business evidence and are real customers, so exclusion cannot be verified |

### 4.2 Backend Phase-Three Pending APIs

The following APIs were smoke-tested in QA phase five. Database smoke was intentionally skipped this round to avoid mixing with ongoing schema/seed rebuild validation.

#### GET /api/customers/{id}/contacts

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/contacts
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code`, `message`, and `data`.
- `data` is an array.
- Contact fields include at least `id`, `customerId`, `name`, `mobile`, `departmentName`, `position`, `contactRole`, `isPrimary`, and `status`.
- After field adaptation, also verify `wechat` and `influenceLevel`.
- Missing customer should return `404` or a clear business error.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=3
徐耀琳.wechat=xyl-water
徐耀琳.influenceLevel=影响人
```

#### GET /api/customers/{id}/activities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/activities
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code`, `message`, and `data`.
- `data` is an array.
- Activity fields include at least `id`, `customerId`, `opportunityId`, `contactIds`, `title`, `activityType`, `activityTime`, `content`, and `creatorName`.
- The API should return only activities for the requested customer.
- Missing customer should return `404` or a clear business error.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=2
All activity items include nextFollowTime
```

#### GET /api/customers/{id}/opportunities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/opportunities
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code`, `message`, and `data`.
- `data` is an array.
- Opportunity fields include at least `id`, `customerId`, `opportunityName`, `ownerName`, `amount`, `stage`, `winRate`, and `status`.
- After field adaptation, also verify `nextAction`.
- Missing customer should return `404` or a clear business error.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=1
nextAction=补充现场设备参数和预算范围
```

#### GET /api/customers/999/contacts

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/contacts
```

Expected:

- Missing customer returns `404` or a clear business error.
- Top-level JSON contains `code`, `message`, and `data`.
- `data` is `null` or an agreed empty state.

Current status: passed.

Latest result:

```json
{
  "code": 404,
  "message": "客户不存在: 999",
  "data": null
}
```

### 4.1 New Field Follow-Up Checks

| Field Scope | Future Verification Command or Method | Expected |
|---|---|---|
| Customer WeChat fields | Call customer detail and update APIs, then recheck database | Company WeChat, enterprise WeChat, customer group, and official account are consistent in JSON, database, and UI |
| Contact WeChat field | Call contact list / detail / update APIs | Personal WeChat is saved, returned, and displayed correctly; duplicate rule follows PM decision |
| Contact influence level | Call contact create / update APIs | Only final enum values are accepted; UI labels match PM-confirmed display values |
| Opportunity `nextAction` | Call opportunity list / detail / update APIs | Next action can be saved, empty, and displayed |
| Task `nextAction` | Call task list / detail / update APIs | Next action can be saved, empty, and displayed |
| Task `priority` | Call task create / update APIs | Only urgent, important, normal are accepted; legacy high/medium/low compatibility follows final rule |

### 4.3 Backend Phase-Four Task / Approval APIs

The following APIs were smoke-tested in QA phase six. Database smoke was intentionally skipped this round per PM instruction.

#### GET /api/customers/{id}/tasks

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/tasks
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code`, `message`, and `data`.
- `data` is an array.
- Task fields include at least `id`, `customerId`, `opportunityId`, `taskTitle`, `taskType`, `assignerName`, `executorName`, `dueTime`, `status`, `priority`, `taskContent`, and `nextAction`.
- `priority` is only `紧急`, `重要`, or `普通`.
- `nextAction` exists.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=1
priority=紧急
nextAction=补充预算范围和现场设备参数
```

#### GET /api/customers/{id}/approvals

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3/approvals
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code`, `message`, and `data`.
- `data` is an array.
- Approval fields include at least `id`, `customerId`, `applicantName`, `approvalType`, `reason`, `status`, `applyTime`, and `approverName`.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=1
approvalType=客户折扣申请
status=待审批
applyTime=2026-06-22 10:15
approverName=销售主管
```

#### GET /api/customers/999/tasks

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/tasks
```

Current status: passed.

Latest result:

```json
{
  "code": 404,
  "message": "客户不存在: 999",
  "data": null
}
```

#### GET /api/customers/999/approvals

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/approvals
```

Current status: passed.

Latest result:

```json
{
  "code": 404,
  "message": "客户不存在: 999",
  "data": null
}
```

### 4.4 Backend Phase-Five A MySQL Read Regression

Use this section after backend switches customer tree and customer detail from in-memory Repository to `Mapper + MySQL`. QA phase ten has executed this regression section.

Java layering analogy:

```text
Before: Controller -> Service -> Memory Repository
After:  Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-021: GET /api/health

```bash
curl -i --max-time 5 http://localhost:8080/api/health
```

Expected:

- HTTP status is `200`.
- JSON contains `status`, `timestamp`, and `service`.
- `status=ok`.

Current status: passed.

Latest result:

```text
HTTP 200
status=ok
service=crm-server
timestamp exists
```

#### SMOKE-022: GET /api/customers/tree

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/tree
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` is an array.
- Response contains the 8 customers from MySQL seed.
- Hierarchy includes `龙岗水务集团 -> 龙城水务 -> 中心城水厂`.
- `children` is stable; leaf nodes return empty arrays.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
total customers=8
Hierarchy exists: 龙岗水务集团 -> 龙城水务 -> 中心城水厂
Customer 7 exists: 武汉某水务公司
Customer 8 exists: 华中环保设备咨询客户
All nodes contain children arrays; leaf nodes return empty arrays
```

#### SMOKE-023: GET /api/customers/3

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/3
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data.id=3`.
- `data.customerName=中心城水厂`.
- Collapsed customer WeChat value is not empty, confirming new fields are read from MySQL.
- Key fields still include `customerType`, `parentCustomerId`, `customerSource`, `ownerName`, `status`, `lastFollowTime`, and `nextFollowTime`.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.id=3
data.customerName=中心城水厂
data.wechat=中心城项目群
Key fields customerType/parentCustomerId/customerSource/ownerName/status/lastFollowTime/nextFollowTime all exist
```

#### SMOKE-024: GET /api/customers/7

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/7
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data.id=7`.
- `data.customerName=武汉某水务公司`.
- This customer proves the response comes from MySQL seed rather than the old smaller in-memory demo data.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.id=7
data.customerName=武汉某水务公司
data.customerType=公司
data.wechat=武汉水务关系维护群
Note: customer 7 is not part of the old small in-memory demo data, so it proves MySQL seed data is being read
```

#### SMOKE-025: GET /api/customers/999

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999
```

Expected:

- HTTP status is `404`.
- Top-level JSON contains `code/message/data`.
- `code=404`.
- `message` clearly says the customer does not exist.
- `data=null` or agreed empty state.

Current status: passed.

Latest result:

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
Top-level JSON contains code/message/data
```

### 4.5 Backend Phase-Five B Contact MySQL Read Regression

Use this section after backend switches customer contacts from the in-memory Demo Repository to `Mapper + MySQL`. QA phase eleven has executed this regression section.

Java layering analogy:

```text
Before: Controller -> Service -> Demo Repository
After:  Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-032: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

Expected:

- HTTP status is `200`.
- JSON contains `status`, `timestamp`, and `service`.
- `status=ok`.

Current status: passed.

Latest result:

```text
HTTP 200
status=ok
service=crm-server
timestamp exists
```

#### SMOKE-033: GET /api/customers/3/contacts

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/contacts
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` is an array.
- Customer 3 has `3` contacts.
- The first contact is primary contact `邓海波`, with `isPrimary=true`.
- `徐耀琳` keeps `wechat=xyl-water` and `influenceLevel=影响人`.
- Field names remain stable, with no garbled Chinese, missing fields, or field-name changes.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=3
first contact=邓海波
邓海波.isPrimary=true
徐耀琳.wechat=xyl-water
徐耀琳.influenceLevel=影响人
Contact fields include id/customerId/name/mobile/phone/wechat/departmentName/position/contactRole/influenceLevel/isPrimary/status
No garbled Chinese, missing fields, or field-name changes found
```

#### SMOKE-034: GET /api/customers/999/contacts

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/contacts
```

Expected:

- HTTP status is `404`.
- Top-level JSON contains `code/message/data`.
- `code=404`.
- `message` clearly says the customer does not exist.
- `data=null` or agreed empty state.

Current status: passed.

Latest result:

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
Top-level JSON contains code/message/data
```

### 4.6 Backend Phase-Five C Opportunity MySQL Read Regression

Use this section after backend switches customer opportunities from the in-memory Demo Repository to `Mapper + MySQL`. QA phase twelve has executed this regression section.

Java layering analogy:

```text
Before: Controller -> Service -> Demo Repository
After:  Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-035: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

Expected:

- HTTP status is `200`.
- JSON contains `status`, `timestamp`, and `service`.
- `status=ok`.

Current status: passed.

Latest result:

```text
HTTP 200
status=ok
service=crm-server
timestamp exists
```

#### SMOKE-036: GET /api/customers/3/opportunities

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/opportunities
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` is an array.
- Customer 3 opportunity data comes from MySQL seed.
- Use `latestActivityTime=2026-06-07 21:49` to distinguish it from the old in-memory Demo value `2026-06-12 10:30`.
- `nextAction=补充现场设备参数和预算范围`.
- Amount, stage, owner, and status fields are not lost; verify at least `amount`, `stage`, `ownerName`, and `status`.
- Field names remain stable, with no garbled Chinese, missing fields, or field-name changes.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=1
opportunityName=中心城水厂加药系统改造项目
latestActivityTime=2026-06-07 21:49
latestActivityTime is not the old in-memory Demo value 2026-06-12 10:30
nextAction=补充现场设备参数和预算范围
amount=350000.00
stage=初步接洽 10%
ownerName=侯志刚
status=进行中
Opportunity fields include id/customerId/opportunityName/ownerName/amount/expectedCloseDate/stage/winRate/status/opportunitySource/nextAction/latestActivityTime
No garbled Chinese, missing fields, or field-name changes found
```

#### SMOKE-037: GET /api/customers/999/opportunities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/opportunities
```

Expected:

- HTTP status is `404`.
- Top-level JSON contains `code/message/data`.
- `code=404`.
- `message` clearly says the customer does not exist.
- `data=null` or agreed empty state.

Current status: passed.

Latest result:

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
Top-level JSON contains code/message/data
```

### 4.7 Backend Phase-Five D Activity MySQL Read Regression

Use this section after backend switches customer activities from the in-memory Demo Repository to `Mapper + MySQL`. QA phase thirteen has executed this regression section.

Java layering analogy:

```text
Before: Controller -> Service -> Demo Repository
After:  Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-038: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

Expected:

- HTTP status is `200`.
- JSON contains `status`, `timestamp`, and `service`.
- `status=ok`.

Current status: passed.

Latest result:

```text
HTTP 200
status=ok
service=crm-server
timestamp exists
```

#### SMOKE-039: GET /api/customers/3/activities

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/activities
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` is an array.
- Customer 3 has `2` activities.
- MySQL order is activity `302` first and activity `301` second; do not mistake the old Demo order `301` first as the result.
- Activity fields are not lost; verify at least `title`, `activityType`, `activityPurpose`, `activityTime`, `creatorName`, and `followResult`.
- Activity `301` has `nextFollowTime=2026-06-30 09:00` and `contactIds=[101,103]`.
- Activity `302` has `contactIds=[102]`.
- Field names remain stable, with no garbled Chinese, missing fields, or field-name changes.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=2
first activity id=302
second activity id=301
Order confirmed as MySQL result 302 -> 301, not old Demo order 301 -> 302
Activity 301 nextFollowTime=2026-06-30 09:00
Activity 301 contactIds=[101,103]
Activity 302 contactIds=[102]
Activity fields include title/activityType/activityPurpose/activityTime/creatorName/followResult
No garbled Chinese, missing fields, or field-name changes found
```

#### SMOKE-040: GET /api/customers/999/activities

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/activities
```

Expected:

- HTTP status is `404`.
- Top-level JSON contains `code/message/data`.
- `code=404`.
- `message` clearly says the customer does not exist.
- `data=null` or agreed empty state.

Current status: passed.

Latest result:

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
Top-level JSON contains code/message/data
```

### 4.8 Backend Phase-Five E Task MySQL Read Regression

Use this section after backend switches customer tasks from the in-memory Demo Repository to `Mapper + MySQL`. QA phase fourteen has executed this regression section.

Java layering analogy:

```text
Before: Controller -> Service -> Demo Repository
After:  Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-041: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

Expected:

- HTTP status is `200`.
- JSON contains `status`, `timestamp`, and `service`.
- `status=ok`.

Current status: passed.

Latest result:

```text
HTTP 200
status=ok
service=crm-server
timestamp exists
```

#### SMOKE-042: GET /api/customers/3/tasks

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/tasks
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` is an array.
- Customer 3 task data comes from MySQL seed.
- At least task `401` is returned.
- Task `401` has `priority=紧急`, `nextAction=补充预算范围和现场设备参数`, and `opportunityId=201`.
- Task fields are not lost; verify at least `taskTitle`, `taskType`, `assignerName`, `executorName`, `dueTime`, `status`, `priority`, `taskContent`, and `nextAction`.
- Field names remain stable, with no garbled Chinese, missing fields, or field-name changes.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=1
task id=401
customerId=3
opportunityId=201
priority=紧急
nextAction=补充预算范围和现场设备参数
taskTitle=本周补充中心城水厂改造需求
taskType=补充资料
assignerName=老板
executorName=侯志刚
dueTime=2026-06-26 18:00
status=进行中
Task fields include taskTitle/taskType/assignerName/executorName/dueTime/status/priority/taskContent/nextAction
No garbled Chinese, missing fields, or field-name changes found
```

#### SMOKE-043: GET /api/customers/7/tasks

```bash
curl --max-time 5 http://localhost:8080/api/customers/7/tasks
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` is an array.
- Customer 7 is the MySQL-only reference and should return task `402`.
- Task `402` proves the response does not come from the old in-memory Demo path.
- Field names remain stable, with no garbled Chinese, missing fields, or field-name changes.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=1
task id=402
customerId=7
taskTitle=跟进武汉某水务公司潜在改造计划
priority=重要
nextAction=电话询问王主任下半年预算节点
Note: customer 7 returned MySQL-only task 402, proving the response is not from the old Demo path
No garbled Chinese, missing fields, or field-name changes found
```

#### SMOKE-044: GET /api/customers/999/tasks

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/tasks
```

Expected:

- HTTP status is `404`.
- Top-level JSON contains `code/message/data`.
- `code=404`.
- `message` clearly says the customer does not exist.
- `data=null` or agreed empty state.

Current status: passed.

Latest result:

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
Top-level JSON contains code/message/data
```

### 4.9 Backend Phase-Five F Approval MySQL Read Regression

Use this section after backend switches customer approvals from the in-memory Demo Repository to `Mapper + MySQL`. QA phase fifteen has executed this regression section.

Java layering analogy:

```text
Before: Controller -> Service -> Demo Repository
After:  Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-045: GET /api/health

```bash
curl --max-time 5 http://localhost:8080/api/health
```

Expected:

- HTTP status is `200`.
- JSON contains `status`, `timestamp`, and `service`.
- `status=ok`.

Current status: passed.

Latest result:

```text
HTTP 200
status=ok
service=crm-server
timestamp exists
```

#### SMOKE-046: GET /api/customers/5/approvals

```bash
curl --max-time 5 http://localhost:8080/api/customers/5/approvals
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` is an array.
- Customer 5 returns MySQL seed approval `501`.
- Approval `501` verifies at least `approvalType=领取公海客户`, `reason`, `status=待审批`, `applyTime=2026-06-21 09:12`, `applicantName=肖又兵`, `approverName=销售主管`, and `remark=null`.
- Field names remain stable, with no garbled Chinese, missing fields, or field-name changes.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data.length=1
approval id=501
approvalType=领取公海客户
reason=近期与横岗水司有联系，申请领取继续跟进。
status=待审批
applyTime=2026-06-21 09:12
applicantName=肖又兵
approverName=销售主管
remark=null
Approval fields include id/customerId/applicantName/approvalType/reason/status/applyTime/approverName/remark
No garbled Chinese, missing fields, or field-name changes found
```

#### SMOKE-047: GET /api/customers/3/approvals

```bash
curl --max-time 5 http://localhost:8080/api/customers/3/approvals
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- Customer 3 exists, but current MySQL seed has no approvals for it.
- Response should be `data=[]`.
- Do not misclassify it as a `404` or defect.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
data=[]
Note: customer 3 exists but current MySQL seed has no approvals; empty array is expected
```

#### SMOKE-048: GET /api/customers/999/approvals

```bash
curl -i --max-time 5 http://localhost:8080/api/customers/999/approvals
```

Expected:

- HTTP status is `404`.
- Top-level JSON contains `code/message/data`.
- `code=404`.
- `message` clearly says the customer does not exist.
- `data=null` or agreed empty state.

Current status: passed.

Latest result:

```text
HTTP 404
code=404
message=客户不存在: 999
data=null
Top-level JSON contains code/message/data
```

### 4.10 QA Phase Sixteen: Customer Workspace Real API Browser Smoke Checklist

Use this section to run browser-level smoke after the frontend customer workspace enables real API mode. QA phase sixteen has executed this section. Two frontend display P2 defects were found and recorded in `docs/crm-integration-defect-template.md`.

Execution gate:

- Backend finishes the "clean up CustomerMapper temporary mojibake decoding" task and restarts the container.
- `http://localhost:8080/api/health` returns HTTP 200 with `status=ok`.
- MySQL container is `healthy`, and seed data is available through backend APIs.
- Frontend uses the Vite `/api` proxy or explicitly enables `VITE_CRM_USE_REAL_API=true`.
- The current frontend customer dedup interaction prototype does not block read-only customer workspace verification.

Java integration analogy:

```text
Browser page -> Vite /api proxy or real API flag -> Frontend API client / DTO adapter -> Backend Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-049: Real API Mode Prerequisites

Commands / steps:

```bash
curl -i --max-time 5 http://localhost:8080/api/health
docker compose ps crm-mysql
cd crm-web
VITE_CRM_USE_REAL_API=true npm run dev
```

If the frontend uses the Vite `/api` proxy instead, the existing project dev command is acceptable, but Network must confirm page requests hit real `/api/*` endpoints instead of `demoData.ts`.

Expected:

- Backend health API returns HTTP 200 with `status=ok`.
- MySQL container status is `healthy`.
- Frontend dev server starts successfully.
- Page requests use real API mode.

Current status: passed.

Latest result:

```text
curl -i --max-time 5 http://localhost:8080/api/health
Result: HTTP 200, status=ok, service=crm-server

docker compose ps crm-mysql
Result: crm-mysql is Up and healthy, port 3307->3306

VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort
Result: Vite started successfully at http://localhost:5175/

curl -i --max-time 5 http://localhost:5175/api/health
Result: HTTP 200, confirming the Vite /api proxy works
```

#### SMOKE-050: Page Startup and Customer Tree Loading

Steps:

1. Open the local Vite URL.
2. Navigate to the customer workspace page.
3. Open browser Console and Network.
4. Check the customer tree area.

Expected:

- Page loads without blank screen.
- Console has no uncaught exceptions.
- Customer tree API returns successfully and is rendered by the page.
- Hierarchy includes `龙岗水务集团 -> 龙城水务 -> 中心城水厂`.
- Customer tree expand, collapse, and selection states work.

Current status: passed.

Latest result:

```text
URL: http://localhost:5175/
Page title: CRM客户关系管理系统
Customer tree loaded; top statistic shows 8 customers
Customer tree includes: 龙岗水务集团 -> 龙城水务 -> 中心城水厂
Network:
GET /api/customers/tree -> 200
GET /api/customers/3 -> 200
GET /api/customers/3/contacts -> 200
GET /api/customers/3/activities -> 200
GET /api/customers/3/opportunities -> 200
GET /api/customers/3/tasks -> 200
GET /api/customers/3/approvals -> 200
Console: only favicon.ico 404; no customer-workspace business JS error found
Screenshot: output/playwright/customer-workspace-real-api-smoke-customer3-overview.png
```

#### SMOKE-051: Default Customer 3 Detail and WeChat Display

Steps:

1. Open the customer workspace real API page.
2. Confirm customer 3 is selected by default; if not, click `中心城水厂`.
3. Check the customer detail card.

Expected:

- Detail area displays `中心城水厂`.
- Basic customer information is shown, including page-supported fields such as type, source, owner, status, address, latest follow time, and next follow time.
- Customer WeChat folded value or WeChat fields are shown and not empty; at least the MySQL seed customer WeChat information is visible.
- No raw `undefined`, `null`, garbled text, or field-name leakage appears.

Current status: passed.

Latest result:

```text
Default customer: 中心城水厂
Status: 正常
Source: Excel导入
Owner: 侯志刚
Customer group WeChat: 中心城项目群
Province/city/district: 广东省 深圳市 龙岗区
Address: 深圳市龙岗区中心城水厂
No raw undefined/null or garbled Chinese found
Screenshot: output/playwright/customer-workspace-real-api-smoke-customer3-overview.png
```

#### SMOKE-052: Customer 3 Contacts / Activities / Opportunities / Tasks Display

Steps:

1. Select customer 3.
2. Check contacts, activities, opportunities, and tasks areas.
3. If needed, confirm the following Network requests:
   - `GET /api/customers/3/contacts`
   - `GET /api/customers/3/activities`
   - `GET /api/customers/3/opportunities`
   - `GET /api/customers/3/tasks`

Expected:

- Contacts area shows real contact data, including contact WeChat and influence level; `徐耀琳` with `wechat=xyl-water` is a valid spot check.
- Activities area shows real activity data; list order and fields render correctly.
- Opportunities area shows real opportunity data; `nextAction=补充现场设备参数和预算范围` is a valid spot check.
- Tasks area shows real task data; `priority` only displays `紧急 / 重要 / 普通`, and customer 3 task can spot-check `priority=紧急` and `nextAction=补充预算范围和现场设备参数`.
- Loading, empty, and data states work for each area.

Current status: partially passed; P2 frontend display defect `BUG-CRM-002` found.

Latest result:

```text
Contacts tab: passed
- Shows contacts (3)
- Xu Yaolin shows wechat=xyl-water
- Xu Yaolin shows influenceLevel=影响人

Activities tab: passed
- Shows activities (2)
- Shows 2026-06-12 10:30 电话确认生产部现有设备情况
- Shows 2026-06-07 21:49 拜访中心城水厂，了解加药系统改造计划

Opportunities tab: partially passed
- Shows opportunities (1)
- Shows opportunity name, stage, status, amount, expected close date, and owner
- Does not show nextAction=补充现场设备参数和预算范围

Tasks tab: partially passed
- Shows tasks (1)
- Shows task title, type, assigner, executor, due time, and status
- Does not show priority=紧急
- Does not show nextAction=补充预算范围和现场设备参数

Screenshots:
output/playwright/customer-workspace-real-api-smoke-customer3-activities.png
output/playwright/customer-workspace-real-api-smoke-customer3-task.png
```

#### SMOKE-053: Customer 3 Approval Empty-Array Empty State

Steps:

1. Select customer 3.
2. Open the approval tab or approval area.
3. Confirm in Network that `GET /api/customers/3/approvals` returns HTTP 200 with `data=[]`.

Expected:

- Page shows a reasonable empty state, such as no approval records.
- `data=[]` is not displayed as an API error.
- No blank screen or uncaught exception.
- Page does not incorrectly say the customer does not exist.

Current status: passed.

Latest result:

```text
Customer 3 approval API: GET /api/customers/3/approvals -> HTTP 200, data=[]
Page approval tab: 审批 (0)
Page empty state: 当前客户暂无审批
Conclusion: customer 3 empty approvals are treated as a normal empty state, not as missing customer or API failure
Screenshot: output/playwright/customer-workspace-real-api-smoke-customer3-approval-empty.png
```

#### SMOKE-054: Switch to Customer 5 and Verify Approval Display

Steps:

1. If the page supports customer tree switching, select customer 5.
2. Open the approval tab or approval area.
3. Confirm in Network that `GET /api/customers/5/approvals` returns approval data.

Expected:

- Approval area displays MySQL seed approval `501`.
- Page shows `approvalType=领取公海客户`, `status=待审批`, `applyTime=2026-06-21 09:12`, `applicantName=肖又兵`, and `approverName=销售主管`.
- `reason` is displayed correctly.
- `remark=null` renders as a reasonable empty state instead of abnormal raw text.
- If the current page cannot switch to customer 5 yet, record it as a page capability limitation, not an API failure.

Current status: partially passed; P2 frontend display defect `BUG-CRM-003` found.

Latest result:

```text
Customer switching: can switch from the customer tree to 横岗水司 (customer 5)
Network:
GET /api/customers/5 -> 200
GET /api/customers/5/contacts -> 200
GET /api/customers/5/activities -> 200
GET /api/customers/5/opportunities -> 200
GET /api/customers/5/tasks -> 200
GET /api/customers/5/approvals -> 200

Approval tab: 审批 (1)
Page displays:
- approvalType=领取公海客户
- applicantName=肖又兵
- approverName=销售主管
- status=待审批
- reason=近期与横岗水司有联系，申请领取继续跟进。

Issue:
- Page does not show applyTime=2026-06-21 09:12

Screenshot: output/playwright/customer-workspace-real-api-smoke-customer5-approval.png
```

#### SMOKE-055: Page Error State for API Failure or 404

Steps:

1. Use browser DevTools, a test entry, or temporary network interruption to simulate API failure.
2. If the page supports input or route parameters, navigate to missing customer 999 detail or subresource scenario.
3. Observe page error messages and already-loaded area states.

Expected:

- API failure shows an error message, retry entry, or reasonable empty state.
- No blank screen or uncaught exception.
- Missing-customer 404 is handled differently from existing-customer empty subresource arrays.
- One failed subresource API should not break the entire workspace page.

Current status: passed.

Latest result:

```text
Method: Playwright CLI intercepted **/api/customers/3 and simulated HTTP 404
Mock response: {"code":404,"message":"客户不存在: 3","data":null}
Page displays:
- 客户工作台加载失败
- 客户不存在: 3
- 暂无客户数据
Conclusion: page does not go blank and shows clear error/empty states
Screenshot: output/playwright/customer-workspace-real-api-smoke-error-state.png
```

### 4.11 QA Phase Seventeen / Nineteen: Frontend Defect Retest and Customer Duplicate-Check API Record

Phase seventeen prepared the pending checklist. Phase nineteen executed SMOKE-056 through SMOKE-060 after frontend fixed `BUG-CRM-002/003`; SMOKE-061 through SMOKE-066 were executed in phase eighteen for the customer duplicate-check API.

Java acceptance analogy:

```text
Frontend defect retest: browser page -> Vue table columns / DTO adapter -> existing read APIs
Customer duplicate check: HTTP POST -> DuplicateCheckController -> Service -> Mapper -> MySQL
```

#### SMOKE-056: BUG-CRM-002 Retest - Customer 3 Opportunity Displays nextAction

Steps:

```bash
cd crm-web
VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort
```

1. Open `http://localhost:5175/`.
2. Use the default selected customer 3 `中心城水厂`.
3. Open the opportunity tab.
4. If needed, confirm in Network that `GET /api/customers/3/opportunities` returns 200.

Expected:

- Opportunity tab does not blank-screen.
- Page shows `中心城水厂加药系统改造项目`.
- Page displays `nextAction=补充现场设备参数和预算范围`.
- No raw `undefined`, `null`, or garbled Chinese appears.
- If it is still missing, keep `BUG-CRM-002` unresolved.

Execution result:

- URL: `http://localhost:5175/`.
- The opportunity table now displays the `下一步动作` column.
- Customer 3 opportunity `中心城水厂加药系统改造项目` displays `补充现场设备参数和预算范围`.
- Screenshot: `output/playwright/customer-workspace-bugfix-retest-opportunity.png`.

Current status: passed. The opportunity part of `BUG-CRM-002` passed retest.

#### SMOKE-057: BUG-CRM-002 Retest - Customer 3 Task Displays priority and nextAction

Steps:

1. Open the customer workspace in real API mode.
2. Use the default selected customer 3 `中心城水厂`.
3. Open the task tab.
4. If needed, confirm in Network that `GET /api/customers/3/tasks` returns 200.

Expected:

- Task tab does not blank-screen.
- Page shows `本周补充中心城水厂改造需求`.
- Page displays `priority=紧急`.
- Page displays `nextAction=补充预算范围和现场设备参数`.
- `priority` should not display legacy values `高 / 中 / 低` unless product confirms compatible display mapping.
- If still missing, keep `BUG-CRM-002` unresolved.

Execution result:

- URL: `http://localhost:5175/`.
- The task table now displays `优先级` and `下一步动作`.
- Customer 3 task `本周补充中心城水厂改造需求` displays `紧急` and `补充预算范围和现场设备参数`.
- Screenshot: `output/playwright/customer-workspace-bugfix-retest-task.png`.

Current status: passed. The task part of `BUG-CRM-002` passed retest, so the defect can be closed.

#### SMOKE-058: BUG-CRM-003 Retest - Customer 5 Approval Displays applyTime

Steps:

1. Open the customer workspace in real API mode.
2. Click customer 5 `横岗水司` in the customer tree.
3. Open the approval tab.
4. If needed, confirm in Network that `GET /api/customers/5/approvals` returns 200.

Expected:

- Approval tab does not blank-screen.
- Page shows approval `501` fields: `领取公海客户`, `肖又兵`, `销售主管`, `待审批`, and reason.
- Page displays `applyTime=2026-06-21 09:12`.
- `remark=null` still renders as a reasonable empty state, not abnormal raw text.
- If still missing, keep `BUG-CRM-003` unresolved.

Execution result:

- URL: `http://localhost:5175/`.
- Customer 5 `横岗水司` approval tab now displays the `申请时间` column.
- Approval `领取公海客户` displays `肖又兵`, `销售主管`, `待审批`, `2026-06-21 09:12`, and the reason.
- Screenshot: `output/playwright/customer-workspace-bugfix-retest-approval.png`.

Current status: passed. `BUG-CRM-003` passed retest and can be closed.

#### SMOKE-059: Frontend Defect-Fix Regression - Default Mock Mode Does Not Regress

Steps:

```bash
cd crm-web
npm run dev
```

1. Open the default mock URL, for example `http://localhost:5174/` or the Vite output URL.
2. Check the default customer workspace page.
3. Switch opportunity, task, and approval related tabs.

Expected:

- Default mock mode still opens and does not call real `/api/customers/*`.
- Customer workspace, opportunities, activities, task approvals, and public pool modules still switch normally.
- Newly added display columns do not visibly break table layout.
- Console has no customer-workspace business JS errors.

Execution result:

- URL: `http://localhost:5174/`.
- Default mock mode customer workspace opens; customer tree and customer 3 detail render.
- Opportunity tab displays `下一步动作`; task tab displays `优先级` and `下一步动作`; approval empty-state switching does not blank-screen.
- Network did not show real `/api/customers/*` customer API requests.
- Console only showed `favicon.ico` 404, not a customer-workspace business JS error.
- Screenshot: `output/playwright/customer-workspace-bugfix-retest-mock.png`.

Current status: passed.

#### SMOKE-060: Frontend Defect-Fix Regression - Real API Mode Does Not Blank-Screen

Steps:

```bash
cd crm-web
VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort
```

1. Open `http://localhost:5175/`.
2. Observe the default customer workspace.
3. Quickly switch detail, contacts, activities, opportunities, tasks, and approvals tabs.

Expected:

- Page does not blank-screen.
- Customer tree, customer 3 detail, and all tabs still load.
- After fixing `nextAction`, `priority`, and `applyTime` display, customer 3 approval empty state `当前客户暂无审批` is not regressed.
- Console has no customer-workspace business JS errors.

Execution result:

- URL: `http://localhost:5175/`.
- Backend `GET /api/health` returned HTTP 200 with `status=ok`; `crm-mysql` container was healthy.
- Real API mode customer workspace loaded; customer tree, customer 3 detail, and customer 3 subresource requests returned 200.
- Console had no customer-workspace business JS errors.
- When `GET /api/customers/3` was simulated as 404, the page showed `客户工作台加载失败`, `客户不存在: 3`, and `暂无客户数据` without a blank screen.
- Screenshot: `output/playwright/customer-workspace-bugfix-retest-error-state.png`.

Current status: passed.

#### SMOKE-061: Customer Duplicate-Check API - Name + Parent Hits Customer 3

Command:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"中心城水厂","parentCustomerId":2}' \
  http://localhost:8080/api/customers/duplicate-check
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` identifies a strong duplicate or equivalent duplicate level.
- Matched customer includes `id=3`, `customerName=中心城水厂`.
- Match reason includes "customer name + parent" or equivalent readable text.
- Response is not 500.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=true
hasWeakDuplicate=false
matches.length=1
matchType=NAME_PARENT
duplicateLevel=STRONG
customerId=3
customerName=中心城水厂
parentCustomerId=2
parentCustomerName=龙城水务
matchReasons=["客户名称与上级客户重复"]
recommendedAction=BLOCK_OR_MANAGER_OVERRIDE
confidence=100

Additional check: parentCustomerName=龙城水务 also hits the same customer 3
```

#### SMOKE-062: Customer Duplicate-Check API - Mobile Hits Contact / Customer 3

Command:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"mobile":"13713917218"}' \
  http://localhost:8080/api/customers/duplicate-check
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- `data` identifies a strong duplicate or equivalent duplicate level.
- Matched mobile `13713917218` is tied to customer `id=3`.
- Response gives enough information for frontend to show the matched contact / owning customer.
- Response is not 500.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=true
hasWeakDuplicate=false
matches.length=1
matchType=CONTACT_MOBILE
duplicateLevel=STRONG
customerId=3
customerName=中心城水厂
contactId=101
contactName=徐耀琳
matchedField=contactMobile
matchedValue=13713917218
matchReasons=["联系人手机号重复"]
recommendedAction=BLOCK_OR_MANAGER_OVERRIDE
confidence=100
```

#### SMOKE-063: Customer Duplicate-Check API - Short Name 中心 Weak Match

Command:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerShortName":"中心"}' \
  http://localhost:8080/api/customers/duplicate-check
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- Response returns weak match or equivalent warning level.
- It matches customer `id=3` or at least returns candidates containing `中心`.
- Match reason includes "customer short-name weak match" or equivalent readable text.
- Short-name weak match should not be treated as a strong blocking duplicate.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=true
matches.length=1
matchType=SHORT_NAME
duplicateLevel=WEAK
customerId=3
customerName=中心城水厂
customerShortName=中心城
matchedField=customerShortName
matchedValue=中心城
matchReasons=["客户简称相似"]
recommendedAction=WARN_ONLY
confidence=60
```

#### SMOKE-064: Customer Duplicate-Check API - No-Duplicate Scenario

Command:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"不存在的测试水厂QA","parentCustomerId":2,"mobile":"19900001111","customerShortName":"QA临时无重复"}' \
  http://localhost:8080/api/customers/duplicate-check
```

Expected:

- HTTP status is `200`.
- Top-level JSON contains `code/message/data`.
- Response returns no duplicate or equivalent none level.
- Match list is empty.
- Recommended action can be continue create or equivalent guidance.
- Response is not 500.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches=[]
```

#### SMOKE-065: Customer Duplicate-Check API - Missing Fields Return Readable Guidance, Not 500

Command:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{}' \
  http://localhost:8080/api/customers/duplicate-check
```

Expected:

- Response is not HTTP 500.
- Response still uses unified JSON with `code/message/data`.
- Response returns `ERROR` or equivalent readable guidance.
- Message says at least one duplicate-check field is required, such as customer name, mobile, unified social credit code, or short name.
- Frontend can display the message directly as an error state.

Current status: passed.

Latest result:

```text
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches.length=1
matchType=VALIDATION
duplicateLevel=ERROR
message=请至少提供客户名称+上级客户、联系人手机号、统一社会信用代码或客户简称之一
matchReasons=["请至少提供客户名称+上级客户、联系人手机号、统一社会信用代码或客户简称之一"]
recommendedAction=COMPLETE_REQUIRED_FIELDS
confidence=0
Note: missing-field guidance is readable, and the response is not 500
```

#### SMOKE-066: Customer Duplicate-Check API - Edit Excludes Self / Missing Customer ID / Credit-Code Seed Gap

Commands:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerId":3,"customerName":"中心城水厂","parentCustomerId":2}' \
  http://localhost:8080/api/customers/duplicate-check

curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"customerId":999,"customerName":"中心城水厂","parentCustomerId":2}' \
  http://localhost:8080/api/customers/duplicate-check

curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"unifiedSocialCreditCode":"QA-SEED-NOT-AVAILABLE"}' \
  http://localhost:8080/api/customers/duplicate-check
```

Expected:

- Edit scenario with `customerId=3` excludes self and does not block customer 3 as its own duplicate.
- Missing `customerId=999` does not return 500; it may return a readable error, ignore the exclusion ID and continue duplicate checking, or follow the final backend contract, but it must use unified JSON.
- Unified social credit code column exists, but current seed has no non-null positive sample; if no hit is returned, record it as a seed sample gap rather than an API failure.
- If backend later adds a credit-code seed sample, add a positive-hit retest.

Current status: passed.

Latest result:

```text
Edit self-exclusion:
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches=[]
Note: customerId=3 excludes itself, so customer 3 is not blocked as its own duplicate

Missing customerId=999:
HTTP 200
code=0
message=success
matches.length=1
matchType=VALIDATION
duplicateLevel=ERROR
message=编辑查重客户不存在: 999
recommendedAction=CHECK_CUSTOMER_ID
Note: returns a readable error and is not 500

Unified social credit code:
HTTP 200
code=0
message=success
hasStrongDuplicate=false
hasWeakDuplicate=false
matches=[]
Note: current seed has no non-null positive credit-code sample; record this as a seed sample gap, not an API failure
```

### 4.12 Create-Activity Write API Smoke

This section verifies `POST /api/customers/{customerId}/activities`.

Java analogy:

```text
ActivityController / CustomerController
  -> CustomerService(@Transactional)
  -> IdGenerator
  -> CustomerMapper.insertActivity + insertActivityContacts
  -> MySQL
```

This round may run curl, read-only SQL, and necessary cleanup SQL. Cleanup must only delete this round's unique-title / returned-id test data.

#### SMOKE-067: Create-Activity Write API - Backend Health and MySQL Prerequisites

Commands:

```bash
curl -i --max-time 5 http://localhost:8080/api/health
docker compose ps crm-mysql
```

Expected:

- Backend returns HTTP 200.
- JSON contains `status=ok` and `service=crm-server`.
- `crm-mysql` is healthy.

Latest result:

```text
HTTP 200
status=ok
service=crm-server

crm-mysql Up 16 hours (healthy), port 3307->3306
```

Current status: passed.

#### SMOKE-068: Create-Activity Write API - Create Customer 3 Activity and Read Back

Command template:

```bash
TITLE="QA活动新增接口事务验证-<timestamp>"

curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{
    "contactIds":[101,103],
    "activityType":"拜访",
    "activityPurpose":"跟进项目",
    "activityTime":"2026-06-23 10:00",
    "title":"'"${TITLE}"'",
    "content":"QA 验证活动新增主表和联系人关联事务写入。",
    "customerFeedback":"客户反馈待后续确认。",
    "followResult":"需再次跟进",
    "nextFollowTime":"2026-06-30 09:00",
    "opportunityId":201,
    "creatorId":3,
    "locationText":"QA 本地联调"
  }' \
  http://localhost:8080/api/customers/3/activities

curl -s --max-time 5 http://localhost:8080/api/customers/3/activities
```

Expected:

- POST returns HTTP 200 or 201 with unified JSON `code/message/data`.
- `data.id` is a backend application-side Long ID from `IdGenerator`.
- `data.customerId=3`, `data.opportunityId=201`.
- `data.contactIds=[101,103]`.
- `data.activityType=拜访`, `data.nextFollowTime=2026-06-30 09:00`.
- `creatorName` is readable; with `creatorId=3`, expected value is `侯志刚`.
- `GET /api/customers/3/activities` can read back the unique title.

Latest result:

```text
Unique title: QA活动新增接口事务验证-20260623101513-v2
POST HTTP 200
code=0
message=success
id=1868752134075318272
customerId=3
opportunityId=201
contactIds=[101,103]
activityType=拜访
activityPurpose=跟进项目
activityTime=2026-06-23 10:00
nextFollowTime=2026-06-30 09:00
creatorName=侯志刚

GET /api/customers/3/activities read back 1 row by unique title.
```

Additional observation:

- Requests pass with `activityTime=2026-06-23 10:00` and `nextFollowTime=2026-06-30 09:00`.
- If seconds are included, for example `2026-06-23 10:00:00`, the current backend returns HTTP 400: `活动时间格式无效，请使用 yyyy-MM-dd HH:mm`.
- Frontend create form should submit `yyyy-MM-dd HH:mm`, or backend should explicitly decide whether to support seconds.

Current status: passed.

#### SMOKE-069: Create-Activity Write API - Database Review of Main and Relation Rows

Command template:

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 --table crm -e "
SELECT a.id, a.title, a.customer_id, a.opportunity_id, a.activity_type,
       DATE_FORMAT(a.activity_time, '%Y-%m-%d %H:%i:%s') AS activity_time,
       DATE_FORMAT(a.next_follow_time, '%Y-%m-%d %H:%i:%s') AS next_follow_time,
       a.created_by, u.display_name AS creator_name
FROM crm_activity_record a
LEFT JOIN sys_user u ON u.id = a.created_by
WHERE a.id = <returnedId> OR a.title = '<uniqueTitle>';

SELECT rel.activity_id, rel.contact_id, ct.customer_id AS contact_customer_id, ct.name
FROM crm_activity_contact_rel rel
JOIN crm_contact ct ON ct.id = rel.contact_id
WHERE rel.activity_id = <returnedId>
ORDER BY rel.contact_id;
"
```

Expected:

- Main table has exactly this round's unique-title activity.
- `customer_id=3`, `opportunity_id=201`, `activity_type=拜访`.
- `next_follow_time=2026-06-30 09:00:00`.
- Relation table has two rows for contacts `101/103`, and both contacts belong to customer 3.

Latest result:

```text
crm_activity_record:
id=1868752134075318272
title=QA活动新增接口事务验证-20260623101513-v2
customer_id=3
opportunity_id=201
activity_type=拜访
activity_purpose=跟进项目
activity_time=2026-06-23 10:00:00
next_follow_time=2026-06-30 09:00:00
created_by=3
creator_name=侯志刚
location_text=QA 本地联调

crm_activity_contact_rel:
activity_id=1868752134075318272, contact_id=101, contact_customer_id=3, name=徐耀琳
activity_id=1868752134075318272, contact_id=103, contact_customer_id=3, name=邓海波
```

Current status: passed.

#### SMOKE-070: Create-Activity Write API - Cleanup Test Data and Confirm Zero Residue

Command template:

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 crm -e "
START TRANSACTION;
DELETE FROM crm_activity_contact_rel WHERE activity_id = <returnedId>;
DELETE FROM crm_activity_record
WHERE id = <returnedId>
  AND title = '<uniqueTitle>'
  AND customer_id = 3;
COMMIT;

SELECT COUNT(*) AS activity_residue
FROM crm_activity_record
WHERE id = <returnedId> OR title = '<uniqueTitle>';

SELECT COUNT(*) AS relation_residue
FROM crm_activity_contact_rel
WHERE activity_id = <returnedId>;
"
```

Expected:

- Only this round's unique-title / returned-id data is deleted.
- Main table residue is 0.
- Relation table residue is 0.

Latest result:

```text
Cleanup id: 1868752134075318272
Cleanup title: QA活动新增接口事务验证-20260623101513-v2
success_activity_residue=0
success_relation_residue=0
activity_count_after_cleanup=5
max_activity_id_after_cleanup=305
rel_count_after_cleanup=5
```

Current status: passed.

#### SMOKE-071: Create-Activity Write API - Illegal Activity Type Rolls Back

Command template:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"contactIds":[101,103],"activityType":"短信","activityTime":"2026-06-23 10:00","title":"QA非法活动类型-<timestamp>","content":"QA negative test.","opportunityId":201,"creatorId":3}' \
  http://localhost:8080/api/customers/3/activities
```

Expected:

- Returns HTTP 400.
- Response uses unified JSON with `code/message/data`.
- Error message is readable and says the activity type is illegal or unavailable.
- Querying by unique title shows no new main/relation rows.

Latest result:

```text
Title: QA非法活动类型-20260623101513
HTTP 400
code=400
message=活动类型无效: 短信
data=null
activity_rows=0
bad_type_rel_rows=0
```

Current status: passed.

#### SMOKE-072: Create-Activity Write API - Contact Outside Customer Rolls Back

Command template:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"contactIds":[106],"activityType":"拜访","activityTime":"2026-06-23 10:00","title":"QA联系人跨客户-<timestamp>","content":"QA negative test.","opportunityId":201,"creatorId":3}' \
  http://localhost:8080/api/customers/3/activities
```

Expected:

- Returns HTTP 400.
- Response uses unified JSON with `code/message/data`.
- Error message is readable and says the contact does not belong to the current customer.
- Querying by unique title shows no new main/relation rows.

Latest result:

```text
Title: QA联系人跨客户-20260623101513
HTTP 400
code=400
message=联系人不属于当前客户: [106]
data=null
activity_rows=0
bad_contact_rel_rows=0
```

Current status: passed.

#### SMOKE-073: Create-Activity Write API - Customer 999 Returns Unified 404

Command template:

```bash
curl -i --max-time 5 \
  -H 'Content-Type: application/json' \
  -d '{"contactIds":[],"activityType":"拜访","activityTime":"2026-06-23 10:00","title":"QA客户不存在-<timestamp>","content":"QA negative test.","creatorId":3}' \
  http://localhost:8080/api/customers/999/activities
```

Expected:

- Returns HTTP 404.
- Response uses unified JSON with `code/message/data`.
- Error message is readable and says the customer does not exist.
- Querying by unique title shows no new main/relation rows.

Latest result:

```text
Title: QA客户不存在-20260623101513
HTTP 404
code=404
message=客户不存在: 999
data=null
activity_rows=0
missing_customer_rel_rows=0
```

Current status: passed.

### 4.13 Top-Level Contacts Module + Customer-Vs-Organization Node Separation Pending Smoke

This section is prepared from the 2026-06-23 stage acceptance feedback. It is a pending checklist only; do not execute unfinished pages or APIs yet.

Updated acceptance scope:

- Contacts need a top-level module and should not only live under the customer detail tab.
- The customer workspace must still show the selected customer's contact list.
- `crm_customer` may currently hold both organization hierarchy nodes and real customers. The latest PM scope is stricter: `isRealCustomer=true` requires direct business interaction evidence only, meaning contacts OR activities OR opportunities OR tasks OR approvals OR public-pool records. Group/water-company/directory nodes without that evidence should be `ORGANIZATION`.
- `ownerName/ownerUserId` are ownership/assignment display fields only, and customer type `水厂/公司` is a display/classification field only. Neither can qualify a node as a real customer by itself.
- If the current seed still classifies `龙岗水务集团` or `龙城水务` as `CUSTOMER`, record that as a seed fact caused by direct activity/opportunity evidence, not by owner or customer type.
- This is an acceptance-scope adjustment. Older documentation that treats every `customer` row as a customer is historical wording, not a defect by itself.

Java layering analogy:

```text
Top-level Contacts page
  -> Contact API client / DTO adapter
  -> ContactController
  -> Service
  -> Mapper
  -> MySQL

Customer tree separation page
  -> CustomerController
  -> Service derives nodeType/isRealCustomer/contactCount/hasBusinessActivity
  -> Mapper
  -> MySQL
```

#### Stage Acceptance Review Focus

Execution prerequisites: run this only after the frontend top-level Contacts module, customer-vs-organization visual separation, backend `GET /api/contacts` or equivalent contact read API, and customer-tree/statistics classification fields or derived rules are complete. This section is currently a review checklist only; all items remain pending until frontend/backend completion.

| Review Item | Must Verify | Related SMOKE | Current Status |
|---|---|---|---|
| Top-level Contacts navigation | A first-level Contacts entry is visible and contacts are not only hidden under the customer detail tab | SMOKE-074 | Passed |
| Contact list fields | Global contact list shows owning customer, mobile, WeChat, title/role, influence level, and latest follow-up | SMOKE-074 / SMOKE-076 | Partially passed; API filtering failed, see BUG-CRM-004 |
| Create-contact entry and preview | Create-contact entry exists; before write API completion, local pending-save preview works without writing formal data | SMOKE-075 | Passed |
| Owning customer selection scope | Pure organization nodes should not be the default owning customer; real customers must have at least one direct business evidence type: contact/activity/opportunity/task/approval/public-pool record | SMOKE-075 / SMOKE-078 | Partially passed; current seed has no pure organization-node sample |
| Customer tree separation | Customer tree distinguishes organization nodes from real customers; owner and customer type must not qualify group/water-company directory nodes by themselves | SMOKE-078 | Partially passed; fields and tags exist, but no positive `ORGANIZATION` sample |
| Customer statistics scope | Customer count, sales-owned count, and public-pool related statistics exclude organization nodes without direct business interaction evidence | SMOKE-079 | Blocked / coverage gap; missing pure organization-node seed |
| Contact consistency | Customer detail contacts tab and global contact list show consistent fields for the same contact | SMOKE-077 | Retest passed; BUG-CRM-005 can be closed |

#### SMOKE-074: Top-Level Contacts Module - Mock Page Entry and List Smoke

Steps:

1. Start frontend default mock mode.
2. Open the CRM page and check the main navigation or first-level module entry.
3. Open the Contacts module.

Expected:

- A first-level Contacts entry is visible, not only a customer-detail tab.
- Global contact list is visible.
- The list shows at least contact name, owning customer, mobile, WeChat, title/role, influence level, and latest follow-up.
- A create-contact entry is available.
- No blank screen or uncaught frontend exception.

Current status: pending until frontend top-level Contacts module is complete.

#### SMOKE-075: Top-Level Contacts Module - Local Pending-Save Preview for Contact Creation

Steps:

1. Open the top-level Contacts module.
2. Click create contact.
3. Verify empty name, missing owning customer, and valid form scenarios.
4. In the owning-customer selector, try real customer `中心城水厂` and observe pure organization nodes `龙岗水务集团` and `龙城水务`.

Expected:

- Missing required fields such as name or owning customer show readable validation messages.
- Owning customer defaults to or recommends real customers derived from direct business interaction evidence, not pure organization nodes.
- If pure organization nodes are visible, they are visually distinguished, disabled, or explained so contacts are not attached to non-real customer nodes.
- Before the backend write API is ready, the form only shows a local pending-save preview, does not call an unfinished write API, and does not write formal data.

Current status: pending until frontend create-contact prototype is complete.

#### SMOKE-076: Contact Real API - GET /api/contacts Smoke

Command template:

```bash
curl -i --max-time 5 http://localhost:8080/api/contacts
curl -i --max-time 5 "http://localhost:8080/api/contacts?customerId=3"
curl -i --max-time 5 "http://localhost:8080/api/contacts?keyword=徐耀琳"
```

Expected:

- HTTP 200.
- Unified JSON contains `code/message/data`.
- `data` is an array or page object, depending on the final backend contract.
- Contact fields include at least `contactId/id`, `name`, `mobile`, `wechat`, `title/position`, `role/contactRole`, `influenceLevel`, `customerId`, `customerName`, and `latestActivityTime/latestFollowTime`.
- `customerId=3` returns only customer 3 contacts.
- No-result scenarios return an empty array/page, not HTTP 500.

Current status: pending until backend `GET /api/contacts` is complete.

#### SMOKE-077: Contact Consistency - Customer Detail Tab vs Global Contact List

Steps:

1. Filter or search customer 3 in the global contact list.
2. Record fields for contacts such as `徐耀琳` and `邓海波`.
3. Open customer workspace and customer 3 detail contacts tab.
4. Compare the same contact fields.

Expected:

- The same contact has consistent name, owning customer, mobile, WeChat, title/role, influence level, and latest follow-up in both entries.
- It should not happen that the global list has WeChat/influence level while the customer detail tab loses it, or vice versa.
- Customer detail contacts tab remains usable and is positioned as the selected customer's contact view.

Current status: pending until frontend/backend top-level Contacts module is complete.

#### SMOKE-078: Customer Tree Separation - Organization Nodes vs Real Customers

Steps:

1. Open customer workspace.
2. Check `龙岗水务集团 -> 龙城水务 -> 中心城水厂`.
3. Observe each node's visual style, label, or fields.
4. If the real API is ready, inspect classification fields in customer tree DTO or customer detail DTO.

Expected:

- `isRealCustomer=true` is based only on direct business interaction evidence: contacts OR activities OR opportunities OR tasks OR approvals OR public-pool records.
- Group/water-company/directory nodes such as `龙岗水务集团` and `龙城水务` display as `ORGANIZATION` when they have none of that evidence.
- `ownerName/ownerUserId` and customer type `水厂/公司` must not qualify a node as a real customer by themselves.
- If the current seed keeps `龙岗水务集团` or `龙城水务` as `CUSTOMER` because of direct activity/opportunity rows, record it as a seed fact, not as owner/customer-type behavior.
- Backend can support the page through `nodeType`, `isRealCustomer`, `contactCount`, `hasBusinessActivity`, or equivalent fields/derived rules.

Current status: pending until frontend/backend customer-vs-organization separation is complete.

#### SMOKE-079: Customer Statistics Scope - Organization Nodes Are Not Counted as Real Customers

Steps:

1. Open customer workspace or statistics area.
2. Check customer count, sales-owned count, public-pool entry, or related metrics.
3. Compare against organization-node and real-customer counts in the tree.

Expected:

- Statistics count only real customers derived from direct business interaction evidence.
- Organization nodes without contacts, activities, opportunities, tasks, approvals, or public-pool records are not counted as sales customers.
- `ownerName/ownerUserId`, ownership assignment, and customer type `水厂/公司` must not count as real-customer evidence by themselves.
- If backend does not yet provide explicit fields, the page uses an agreed derived rule that matches backend/database documentation.
- After this scope adjustment, old wording that counts every `customer` row is historical scope only, not this phase's acceptance standard.

Current status: pending until frontend/backend customer-vs-organization separation is complete.

### 4.14 Frontend Customer Workspace Real API Page Smoke

Use this section after the frontend customer workspace switches from `demoData.ts` to real HTTP APIs. This is a pending SOP only; do not record these as real API page results yet.

Frontend-backend integration analogy:

```text
Browser page -> API client / DTO adapter -> Backend Controller -> Service -> Mapper -> MySQL
```

#### SMOKE-026: Page Startup and Console Check

Command / steps:

```bash
cd crm-web
npm run dev
```

Then open the local Vite URL in a browser and navigate to the customer workspace.

Expected:

- Page loads without blank screen.
- Browser Console has no uncaught exceptions.
- Network requests for customer workspace APIs do not stay pending.
- If backend is down, the page shows a reasonable error or empty state instead of blank screen.

Current status: pending until frontend page officially switches to real APIs.

#### SMOKE-027: Customer Tree Renders from API

Steps:

1. Open customer workspace.
2. Check the left customer tree.

Expected:

- Customer tree data comes from `GET /api/customers/tree`.
- Hierarchy includes `龙岗水务集团 -> 龙城水务 -> 中心城水厂`.
- Expand / collapse works.
- Leaf nodes with no children do not crash the UI.

Current status: pending until frontend page officially switches to real APIs.

#### SMOKE-028: Customer 3 Detail Display

Steps:

1. Click `中心城水厂` in the customer tree.
2. Or select customer ID 3 through the existing UI flow.

Expected:

- Detail card displays `中心城水厂`.
- Basic information is shown: type, source, owner, status, address, latest follow time, next follow time.
- Customer WeChat fields or collapsed WeChat display value is shown.
- Empty WeChat fields show a reasonable empty state, not raw `undefined` or `null`.

Current status: pending until frontend page officially switches to real APIs.

#### SMOKE-029: Five Business Areas Show Real Data or Empty States

Steps:

1. Select customer 3.
2. Check contacts, activities, opportunities, tasks, and approvals areas.

Expected:

- Contacts area calls `GET /api/customers/3/contacts` and shows real contact data, including WeChat and influence level.
- Activities area calls `GET /api/customers/3/activities` and shows real activity data, including `nextFollowTime`.
- Opportunities area calls `GET /api/customers/3/opportunities` and shows real opportunity data, including `nextAction`.
- Tasks area calls `GET /api/customers/3/tasks` and shows real task data, including `priority` and `nextAction`.
- Approvals area calls `GET /api/customers/3/approvals` and shows real approval data.
- If any area returns an empty array, the page shows a reasonable empty state without blank screen or error.

Current status: pending until frontend page officially switches to real APIs.

#### SMOKE-030: Task Priority and Approval Field Display

Steps:

1. Select customer 3.
2. Check tasks and approvals areas.

Expected:

- Task priority only displays `紧急 / 重要 / 普通`.
- Old values `高 / 中 / 低` should not appear unless product confirms compatibility mapping.
- Approval fields `reason`, `applyReason`, and `remark` are not lost.
- If backend field is `reason`, frontend adapter maps it correctly to the page display field.
- `applyTime` and `approverName` are displayed correctly.

Current status: pending until frontend page officially switches to real APIs.

#### SMOKE-031: 404 / API Failure Tolerance

Steps:

1. Use browser DevTools or test environment to simulate customer detail / subresource API returning 404 or 500.
2. Or navigate to a non-existing customer ID entry if available.

Expected:

- Page shows error message, empty state, or retry entry.
- No blank screen.
- No uncaught exception.
- One failed area should not break all already-loaded areas.

Current status: pending until frontend page officially switches to real APIs.

### 5. Troubleshooting

| Symptom | Possible Cause | Command |
|---|---|---|
| `curl /api/health` connection failure | Backend is not running or port is not 8080 | Check backend startup logs |
| MySQL is not healthy | Container is not started or init failed | `docker compose ps crm-mysql` |
| Smoke SQL fails | Schema or seed data issue | Check `database/init/*.sql` |
| Frontend tests fail | Frontend logic or assertions changed | `cd crm-web && npm test -- --run` |
| Customer API fields missing | Backend DTO does not match frontend type | Compare with `crm-web/src/domain/types.ts` |

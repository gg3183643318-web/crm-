# CRM Frontend Progress / CRM 前端进度记录

Last updated / 更新时间: 2026-06-23 11:58:21 CST

Maintenance rule / 维护规则:

- 中文：我后续只负责前端开发；每完成一个前端任务后，先更新本文档的中英文两版，再做最终汇报。
- English: I will only work on frontend development going forward. After each frontend task is completed, I will update both the Chinese and English sections of this document before sending the final report.

---

## 中文版

### 当前职责边界

当前分工已经明确：

```text
我负责：CRM 前端页面、前端交互、前端 mock 数据、前端测试、前端构建和浏览器验证
不负责：Spring Boot 后端、MySQL 表结构、真实接口实现、登录认证后端逻辑
```

用 Java 后端类比：

```text
我现在做的是 Controller 外面的浏览器页面
后端同事后续负责 Controller -> Service -> Mapper -> MySQL
```

### 当前前端目标

先做一个可运行、可演示、业务逻辑清楚的 CRM 前端原型，让领导和销售能看懂系统大概怎么用，也让后端同事能根据页面反推接口字段。

一期前端模块范围：

```text
客户工作台
联系人管理
销售机会
活动记录
任务审批
客户公海池
```

2026-06-23 阶段验收反馈：联系人需要成为一级模块，不应只藏在客户详情 tab 中；客户层级也需要区分“组织节点”和“真实客户”。例如 `龙岗水务集团`、`龙城水务` 如果没有联系人、活动、机会或销售维护记录，应作为组织层级节点，不计入销售客户；`中心城水厂` 这类实际有联系人和跟进对象的才是 CRM 真实客户。

### 本轮目标

根据 2026-06-23 阶段验收反馈，优先调整前端信息架构：新增一级“联系人”模块，并在客户工作台中把“组织层级节点”和“真实客户”视觉区分开。可以理解为客户树里有些节点只是组织目录，不是销售真正维护的客户；联系人模块才是销售日常找人、跟进、反查客户的入口。

本轮范围：

```text
新增一级联系人模块入口，展示全局联系人列表、所属客户、职务/角色、手机号、微信、影响力、最近跟进
提供联系人新增表单原型，先本地预览，不请求后端写接口
客户工作台客户树区分组织节点和真实客户，组织节点可展开但不计入客户统计
客户统计、销售持有量、公海池入口优先按真实客户口径展示
保留客户详情内联系人 tab，但把它定位为当前客户联系人视图
不改默认 mock 配置，不接联系人真实写接口，不扩大到权限和公海写操作
```

### 已完成

| 状态 | 事项 | 说明 |
|---|---|---|
| 已完成 | 搭建 Vue 前端项目 | 已创建 `crm-web`，使用 Vue 3 + TypeScript + Vite + Element Plus。 |
| 已完成 | 创建基础应用入口 | 已创建 `src/main.ts`、`src/App.vue`、`src/styles.css`。 |
| 已完成 | 建立 CRM 业务类型 | 已在 `src/domain/types.ts` 定义客户、联系人、活动记录、销售机会、任务、审批等前端类型。 |
| 已完成 | 建立客户层级工具 | 已在 `src/domain/customerGraph.ts` 实现客户树构建和扁平化方法。 |
| 已完成 | 编写客户层级测试 | 已在 `src/domain/customerGraph.test.ts` 覆盖集团 / 水司 / 水厂层级生成。 |
| 已完成 | 建立前端业务统计工具 | 已在 `src/domain/crmMetrics.ts` 实现销售阶段统计、公海客户筛选、销售持有量、审批统计。 |
| 已完成 | 编写业务统计测试 | 已在 `src/domain/crmMetrics.test.ts` 覆盖五阶段、公海、客户持有量、审批统计。 |
| 已完成 | 扩充前端模拟数据 | 已扩充 `src/domain/demoData.ts`，覆盖 Excel 导入、销售自拓、外部咨询、离职继承、公海待分配等场景。 |
| 已完成 | 创建 CRM 总工作台 | 已在 `src/views/CrmDashboard.vue` 创建侧边导航、统计卡片、模块切换和原型弹窗。 |
| 已完成 | 创建客户工作台 | 已在 `src/views/CustomerWorkspace.vue` 展示客户树、客户详情、联系人、活动、机会、任务和审批。 |
| 已完成 | 创建销售机会看板 | 已新增 `src/views/OpportunityBoard.vue`，展示固定五阶段和机会列表。 |
| 已完成 | 创建活动记录中心 | 已新增 `src/views/ActivityCenter.vue`，展示跟进时间线和常用记录模板。 |
| 已完成 | 创建任务与审批页面 | 已新增 `src/views/TaskApprovalDesk.vue`，展示任务列表、审批申请、销售持有量和客户持有上限。 |
| 已完成 | 创建客户公海池页面 | 已新增 `src/views/PublicPool.vue`，展示公海客户列表、待处理申请和处理规则。 |
| 已完成 | 编写页面切换测试 | 已新增 `src/views/CrmDashboard.test.ts`，覆盖客户、机会、活动、任务审批、公海池模块切换。 |
| 已完成 | 优化响应式布局 | 已修复窄屏下页面横向撑宽问题，侧边栏在小屏变为顶部横向菜单。 |
| 已完成 | 浏览器验证页面 | 已在浏览器验证五个模块可以切换，控制台无错误。 |
| 已完成 | 创建前端进度文档 | 已创建本文档，后续每完成前端任务都会更新中英文记录。 |
| 已完成 | 整理前端接口需求文档 | 已创建 `docs/crm-frontend-api-requirements.md`，按当前页面整理客户树、客户详情、联系人、活动记录、销售机会、任务、审批、公海池接口契约。 |
| 已完成 | 准备前端 API 调用层 | 已新增 `src/api/httpClient.ts`、`src/api/customersApi.ts`、`src/vite-env.d.ts` 和 `crm-web/.env.example`，页面仍保持使用 mock 数据。 |
| 已完成 | 编写 API 层测试 | 已新增 `src/api/httpClient.test.ts` 和 `src/api/customersApi.test.ts`，验证 baseUrl、JSON 解包、错误处理和客户 P0 接口路径。 |
| 已完成 | 准备客户 DTO 适配层 | 已新增 `src/api/customerAdapters.ts`，覆盖 `CustomerTreeNodeDto -> CustomerTreeNode`、`CustomerDto -> Customer`、`ApiResponse<T>` 解包边界。 |
| 已完成 | 编写客户 DTO 适配测试 | 已新增 `src/api/customerAdapters.test.ts`，用模拟后端响应验证字段能转换为客户工作台现有可用结构。 |
| 已完成 | 同步一期字段决策 | 已同步客户微信字段、联系人微信/影响力、机会和任务 `nextAction`，并将任务优先级长期字典统一为 `紧急 / 重要 / 普通`。 |
| 已完成 | 修复客户树微信字段适配 | 已确认并修复 `CustomerTreeNodeDto -> CustomerTreeNode` 适配中客户微信字段传递，`companyWechat` 可从后端 DTO 保留到前端结构。 |
| 已完成 | 补齐客户子资源 API client | 已确认并补齐 `getCustomerContacts`、`getCustomerActivities`、`getCustomerOpportunities`，覆盖客户详情页联系人、活动记录、销售机会三个子资源接口。 |
| 已完成 | 补齐客户子资源 DTO 适配层 | 已新增 `ContactDto -> Contact`、`ActivityRecordDto -> ActivityRecord`、`OpportunityDto -> Opportunity`，保留 `wechat`、`influenceLevel`、`nextFollowTime`、`nextAction` 等一期字段。 |
| 已完成 | 补齐客户任务/审批 API client | 已新增 `getCustomerTasks`、`getCustomerApprovals`，覆盖客户详情页任务和审批两个子资源接口。 |
| 已完成 | 补齐任务/审批 DTO 适配层 | 已确认 `TaskDto -> TaskItem` 保留 `priority`、`nextAction`，兼容 `高 / 中 / 低` 到 `紧急 / 重要 / 普通`；已新增 `ApprovalRequestDto -> ApprovalRequest`，保留 `approvalType`、`reason`、`status`、`applyTime`、`approverName`、`remark`，并兼容页面现有 `applyReason`。 |
| 已完成 | 准备客户工作台数据加载聚合层 | 已新增 `src/api/customerWorkspaceData.ts`，聚合客户树、客户详情、联系人、活动、机会、任务、审批，并统一通过 adapter 转成页面现有结构；支持注入 API client，方便测试和后续切换。 |
| 已完成 | 准备客户工作台数据源开关层 | 已新增 `src/api/customerWorkspaceDataSource.ts` 和测试，默认 `mock` 模式读取 `demoData.ts`，显式 `api` 模式调用 `loadCustomerWorkspaceData`；已在 `.env.example` 增加 `VITE_CRM_USE_REAL_API=false`。 |
| 已完成 | 客户工作台页面接入数据源开关层 | 已改造 `CustomerWorkspace.vue` 使用 `loadCustomerWorkspaceDataBySource` 作为数据边界；默认仍走 mock 并保持原演示视觉，显式 api 可通过 `VITE_CRM_USE_REAL_API=true` 或组件参数启用；已增加加载中、错误态、空态，api 模式下可展示客户/联系人微信等联调字段。 |
| 已完成 | 完成前端演示环境和真实接口模式预检 | 已确认 `http://localhost:5174/` 默认 mock 演示可访问并可切换五个模块；临时 `http://localhost:5175/` 使用 `VITE_CRM_USE_REAL_API=true` 和 Vite `/api` 代理预检真实接口，客户树、详情、联系人、活动、机会、任务、审批请求均返回 200；`.env.example` 仍保持 `VITE_CRM_USE_REAL_API=false`。 |
| 已完成 | 准备客户微信字段契约兼容 | 已更新 `src/api/customerAdapters.ts` 和测试，兼容后端当前通用 `wechat`、后续拆分字段、`wechatInfo` 对象和 `wechatInfo` JSON 字符串；拆分字段优先，通用 `wechat` 只作为客户群兜底，JSON 解析失败不会导致页面白屏。 |
| 已完成 | 完成客户新增表单原型 | 已把顶部“新建客户”入口升级为可操作表单，字段覆盖客户名称、简称、类型、上级客户、负责人、来源、状态、微信信息、行业、地址和备注；客户名称和客户类型必填，提交后只生成前端“本地待保存预览”，不请求后端写接口。 |
| 已完成 | 完成 Excel 导入预览页面原型 | 已把顶部“导入 Excel”入口升级为导入预览弹窗，支持文件选择 UI、加载示例数据、预览表格、重复/错误提示、每行创建/更新/跳过动作和汇总统计；当前只做前端本地预览，不解析真实 Excel、不写 `demoData.ts`、不请求后端导入接口。 |
| 已完成 | 完成客户查重交互原型 | 已在“新建客户”表单中增加手机号、统一社会信用代码和“本地查重”交互，使用前端 mock 客户/联系人数据模拟强重复、弱匹配、无重复和缺字段错误；支持继续创建、更新已有客户、跳过三种处理动作。Excel 导入预览继续展示行级重复/错误提示，并补充本地查重规则说明，不请求后端、不写 `demoData.ts`。 |
| 已完成 | 完成活动记录新增表单原型 | 已在活动记录中心“快速记录”入口增加新增活动记录弹窗，字段覆盖客户、联系人、活动类型、跟进时间、主题/标题、内容、下次跟进时间、关联机会和附件/图片占位；支持必填校验、活动类型提示、重置、取消关闭和本地待保存预览，不请求后端、不写 `demoData.ts`。 |
| 已完成 | 修复真实接口页面 smoke P2 展示缺陷 | 已修复 `BUG-CRM-002` 和 `BUG-CRM-003`：客户工作台销售机会表格展示 `nextAction`，任务表格展示 `priority` 和 `nextAction`，审批表格展示 `applyTime`；默认 mock 配置不变，未接写接口。 |
| 已完成 | 客户查重按钮接入真实只读接口 | 已新增 `POST /api/customers/duplicate-check` API client 和 HTTP POST 封装；“新建客户”表单默认仍走本地 mock 查重，显式真实接口模式下调用后端查重并展示强重复、弱匹配、缺字段、无重复和请求失败状态；不接客户创建、编辑、导入写接口，不写 `demoData.ts`。 |
| 已完成 | 活动新增表单接入真实写接口 | 已新增 `createCustomerActivity(customerId, request)` API client；活动记录中心默认仍生成本地待保存预览，显式真实接口模式下调用 `POST /api/customers/{customerId}/activities` 并展示后端返回摘要；不接附件上传、不写 `demoData.ts`、不扩展其它写接口。 |
| 已完成 | 新增联系人一级模块 | 已新增 `src/views/ContactCenter.vue`，并在 `CrmDashboard.vue` 中把“联系人”放到客户工作台之后；全局联系人列表展示联系人姓名、所属客户、客户类型、职务/角色、手机号、微信、影响力、是否主联系人、最近跟进/活动和负责人；新增联系人表单只生成本地待保存预览，不请求后端写接口。 |
| 已完成 | 完成客户/组织节点分层展示 | 已在 `src/domain/customerGraph.ts` 建立 `组织节点 / 真实客户` 判定规则；客户工作台客户树展示“组织节点”和“真实客户”标签，客户详情联系人 tab 明确为当前客户联系人视图；客户统计、销售持有量和公海池入口已改为真实客户口径。 |
| 已完成 | 收紧真实客户判定口径 | 已将前端真实客户规则从“客户类型/负责人也可能算”修正为“必须有直接业务互动证据”；`ownerName`、`水厂/公司` 类型单独存在不再计入真实客户，活动、机会、公海记录已纳入 signals 聚合。 |

### 当前可运行地址

```text
默认 mock 演示：http://localhost:5174/
临时真实接口预检：http://localhost:5175/
```

### 当前验证记录

```text
npm test -- --run
结果：3 个测试文件 / 5 个测试通过

npm run build
结果：构建通过

2026-06-22 15:52 接口需求文档任务
npm test -- --run
结果：3 个测试文件 / 5 个测试通过
npm run build
结果：本次只新增/更新 Markdown 文档，未修改前端代码，未执行构建

2026-06-22 16:19 API 调用层准备任务
npm test -- --run
结果：5 个测试文件 / 8 个测试通过
npm run build
结果：构建通过；仍有 Element Plus chunk 体积提示，不影响运行

2026-06-22 16:28 客户 DTO 适配层任务
npm test -- --run
结果：6 个测试文件 / 11 个测试通过
npm run build
结果：构建通过；仍有 Element Plus chunk 体积提示，不影响运行

2026-06-22 16:37 字段决策同步与巡检修复任务
npm test -- --run
结果：6 个测试文件 / 12 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行

2026-06-22 17:10 客户子资源 API client 与 DTO 适配层任务
npm test -- --run
结果：6 个测试文件 / 16 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行

2026-06-22 17:29 客户任务/审批 API client 与 DTO 适配层任务
npm test -- --run
结果：6 个测试文件 / 17 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行

2026-06-22 17:42 客户工作台数据加载聚合层任务
npm test -- --run
结果：7 个测试文件 / 18 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行

2026-06-22 17:50 客户工作台数据源开关层任务
npm test -- --run
结果：8 个测试文件 / 21 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行

2026-06-22 18:04 客户工作台页面接入数据源开关层任务
npm test -- --run
结果：9 个测试文件 / 24 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行

2026-06-22 18:33 前端演示环境与真实接口模式预检任务
npm test -- --run
结果：9 个测试文件 / 24 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
浏览器默认 mock 验证
结果：`http://localhost:5174/` 可访问，客户工作台、销售机会、活动记录、任务审批、公海池均可切换；控制台无业务错误；默认模式未请求 `/api/customers` 后端接口。
浏览器真实接口预检
结果：临时 `http://localhost:5175/` 使用 `VITE_CRM_USE_REAL_API=true` 和 Vite `/api` 代理访问后端；`/api/customers/tree`、`/api/customers/3`、`/api/customers/3/contacts`、`/api/customers/3/activities`、`/api/customers/3/opportunities`、`/api/customers/3/tasks`、`/api/customers/3/approvals` 均返回 200。
截图记录
结果：`output/playwright/customer-workspace-mock-demo.png`、`output/playwright/customer-workspace-api-preflight.png`
联调风险
结果：浏览器直连 `http://localhost:8080/api` 会触发 CORS，当前本地预检通过 Vite 代理解决；正式部署需要后端 CORS 或 Gateway/Nginx 同源代理。后端客户详情目前返回通用 `wechat` 字段，前端一期客户微信字段拆分为 `companyWechat`、`enterpriseWechat`、`customerGroupWechat`、`officialAccount`，后续正式联调前需要对齐字段契约。

2026-06-22 18:55 客户微信字段契约兼容任务
TDD 红灯验证
结果：新增 adapter 测试后，`npm test -- --run src/api/customerAdapters.test.ts` 出现 4 个预期失败，失败点为通用 `wechat` 和 `wechatInfo` 未映射到前端客户微信字段。
adapter 定向测试
结果：`npm test -- --run src/api/customerAdapters.test.ts` 通过，1 个测试文件 / 13 个测试通过。
npm test -- --run
结果：9 个测试文件 / 29 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
兼容字段形态
结果：兼容 `wechat`、`companyWechat`、`enterpriseWechat`、`customerGroupWechat`、`officialAccount`、`wechatInfo` 对象、`wechatInfo` JSON 字符串；拆分字段优先，`wechatInfo` 次之，通用 `wechat` 最后兜底到 `customerGroupWechat`。
后端字段合同建议
结果：正式接口建议优先直接返回拆分字段 `companyWechat`、`enterpriseWechat`、`customerGroupWechat`、`officialAccount`；如果使用 `wechatInfo`，请固定对象或 JSON 字符串的键名；通用 `wechat` 可保留为旧接口兼容字段，但不建议作为长期唯一字段。

2026-06-22 19:12 客户新增表单原型任务
TDD 红灯验证
结果：新增 `CrmDashboard` 表单交互测试后，`npm test -- --run src/views/CrmDashboard.test.ts` 出现 3 个预期失败，失败点为新建客户表单入口、字段和本地预览尚未实现。
组件定向测试
结果：`npm test -- --run src/views/CrmDashboard.test.ts` 通过，1 个测试文件 / 4 个测试通过。
npm test -- --run
结果：9 个测试文件 / 32 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
入口和字段范围
结果：入口位于顶部“新建客户”按钮；字段包含客户名称、客户简称、客户类型、上级客户、负责人、来源、状态、公司微信、企业微信、客户群、公众号、行业、地址、备注。
后端写接口合同建议
结果：后端后续需要补 `POST /api/customers` 请求字段、必填和重复校验错误格式、查重接口或创建前查重流程、创建成功返回的客户详情结构；当前前端只做本地预览，不调用真实写接口。

2026-06-22 19:24 Excel 导入预览页面原型任务
TDD 红灯验证
结果：新增 `CrmDashboard` 导入预览交互测试后，`npm test -- --run src/views/CrmDashboard.test.ts` 出现 3 个预期失败，失败点为导入预览入口、示例数据、处理动作和汇总统计尚未实现。
组件定向测试
结果：`npm test -- --run src/views/CrmDashboard.test.ts` 通过，1 个测试文件 / 7 个测试通过。
npm test -- --run
结果：9 个测试文件 / 35 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
入口和字段范围
结果：入口位于顶部“导入 Excel”按钮；预览字段包含客户名称、客户类型、上级客户、负责人、联系人、手机号、微信、来源、校验状态和处理动作。
后端导入接口合同建议
结果：后端后续需要补上传解析/预览接口、查重结果结构、每行动作提交格式、错误行回传结构、最终导入结果统计；当前前端只做示例数据预览，不调用真实 `POST /api/customers/import`。

2026-06-22 19:44 客户查重交互原型任务
TDD 红灯验证
结果：新增 `CrmDashboard` 查重交互测试后，`npm test -- --run src/views/CrmDashboard.test.ts` 出现 6 个预期失败，失败点为新建表单缺少手机号/统一社会信用代码输入、本地查重按钮、查重结果面板，以及导入预览缺少本地查重规则说明。
组件定向测试
结果：`npm test -- --run src/views/CrmDashboard.test.ts` 通过，1 个测试文件 / 12 个测试通过。
npm test -- --run
结果：9 个测试文件 / 40 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
入口和查重维度
结果：入口位于顶部“新建客户”表单内的“本地查重”按钮；查重维度包含客户名称 + 上级客户、客户电话/联系人手机号、统一社会信用代码强匹配，以及客户简称弱匹配。导入预览弹窗继续保留行级重复/错误提示，并说明复用同一套本地查重规则。
后端查重接口合同建议
结果：后端后续建议补 `POST /api/customers/check-duplicate` 或 `GET /api/customers/duplicates`，请求字段包含 `customerName`、`parentCustomerId` 或 `parentCustomerName`、`customerShortName`、`mobile`、`unifiedSocialCreditCode`；响应建议包含 `severity`、`matchedCustomers`、`matchReasons`、`ownerName`、`status`、`recommendedAction`、`confidence` 和缺字段错误格式。当前前端只做本地查重演示，不调用真实查重或写接口。

2026-06-22 20:09 活动记录新增表单原型任务
TDD 红灯验证
结果：新增 `ActivityCenter` 活动新增表单测试后，`npm test -- --run src/views/ActivityCenter.test.ts` 出现 4 个预期失败，失败点为活动记录中心缺少快速记录表单入口、字段、校验、预览和活动类型切换提示。
组件定向测试
结果：`npm test -- --run src/views/ActivityCenter.test.ts` 通过，1 个测试文件 / 4 个测试通过。
npm test -- --run
结果：10 个测试文件 / 44 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
入口和字段范围
结果：入口位于活动记录中心“快速记录”按钮，也可从右侧记录模板预置拜访、电话、微信、来电类型打开；字段包含客户、联系人、活动类型、跟进时间、主题/标题、内容、下次跟进时间、关联机会和附件/图片占位。
后端活动写接口合同建议
结果：后端后续建议补 `POST /api/customers/{id}/activities` 或 `POST /api/activities`，请求字段包含 `customerId`、`contactIds`、`activityType`、`activityTime`、`title`、`content`、`nextFollowTime`、`opportunityId`、`attachments`；响应建议返回创建后的活动记录详情、客户最新跟进时间、下次跟进时间更新结果和字段校验错误格式。当前前端只做本地待保存预览，不调用真实写接口。

2026-06-22 20:26 真实接口页面 smoke P2 展示缺陷修复
缺陷定位
结果：已读取 `docs/crm-integration-defect-template.md` 中 `BUG-CRM-002`、`BUG-CRM-003`，以及 `docs/crm-smoke-test-runbook.md` 中 SMOKE-052、SMOKE-054 实际结果；确认后端 DTO/API 已返回字段，前端 adapter/聚合层也保留字段，根因是客户工作台表格列未渲染。
TDD 红灯验证
结果：新增 `CustomerWorkspace` 页面字段展示测试后，`npm test -- --run src/views/CustomerWorkspace.test.ts` 出现 1 个预期失败，失败点为页面未展示“下一步动作 / 优先级 / 申请时间”。
组件定向测试
结果：`npm test -- --run src/views/CustomerWorkspace.test.ts` 通过，1 个测试文件 / 4 个测试通过。
npm test -- --run
结果：10 个测试文件 / 45 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
真实接口模式复核
结果：临时启动 `VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort` 复核；SMOKE-052 客户 3 销售机会显示 `下一步动作=补充现场设备参数和预算范围`，任务显示 `优先级=紧急` 和 `下一步动作=补充预算范围和现场设备参数`；SMOKE-054 客户 5 审批显示 `申请时间=2026-06-21 09:12`。控制台仅有 `favicon.ico` 404，非业务错误；复核后已停止临时 5175 服务。

2026-06-22 20:55 客户查重按钮接真实只读接口任务
接口合同更新
结果：已在 `docs/crm-frontend-api-requirements.md` 新增 `POST /api/customers/duplicate-check` 请求字段、响应字段和页面展示规则。
TDD 红灯验证
结果：新增 `customersApi` 和 `CrmDashboard` 测试后，`npm test -- --run src/api/customersApi.test.ts` 出现 2 个预期失败，失败点为 `checkCustomerDuplicate` 尚不存在；`npm test -- --run src/views/CrmDashboard.test.ts` 出现 2 个预期失败，失败点为显式 api 模式仍走本地查重。
定向测试
结果：`npm test -- --run src/api/httpClient.test.ts` 通过，1 个测试文件 / 3 个测试通过；`npm test -- --run src/api/customersApi.test.ts` 通过，1 个测试文件 / 4 个测试通过；`npm test -- --run src/views/CrmDashboard.test.ts` 通过，1 个测试文件 / 15 个测试通过。
npm test -- --run
结果：10 个测试文件 / 51 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
默认行为
结果：默认 mock 模式仍使用本地查重，不请求后端；显式 `VITE_CRM_USE_REAL_API=true` 或组件参数 `duplicateCheckSource="api"` 时，“查重”按钮调用真实只读接口；仍不调用 `POST /api/customers`，不接编辑/导入写接口。
QA 复测建议
结果：请按页面级场景复测名称+上级强重复、手机号强重复、简称弱匹配、缺字段 ERROR、无重复、请求失败可读提示；信用代码正向命中仍等待后端 seed 样例补齐后加测。
真实查重接口轻量预检
结果：`curl -H 'Content-Type: application/json' -d '{"customerName":"中心城水厂","parentCustomerName":"龙城水务"}' http://localhost:8080/api/customers/duplicate-check` 返回 `code=0`、`hasStrongDuplicate=true`、命中 `customerId=3`、`duplicateLevel=STRONG`、`recommendedAction=BLOCK_OR_MANAGER_OVERRIDE`。

2026-06-23 09:45 活动新增表单接真实写接口任务
接口合同更新
结果：已在 `docs/crm-frontend-api-requirements.md` 新增 `POST /api/customers/{customerId}/activities` 请求字段、响应字段、默认 mock / 显式 api 展示规则；记录 `creatorId` 本轮暂不传，依赖后端临时默认 seed 用户 `1`。
TDD 红灯验证
结果：新增 `customersApi` 和 `ActivityCenter` 测试后，`npm test -- --run src/api/customersApi.test.ts` 出现 2 个预期失败，失败点为 `createCustomerActivity` 尚不存在；`npm test -- --run src/views/ActivityCenter.test.ts` 出现 2 个预期失败，失败点为显式 api 模式仍走本地预览。
定向测试
结果：`npm test -- --run src/api/customersApi.test.ts` 通过，1 个测试文件 / 6 个测试通过；`npm test -- --run src/views/ActivityCenter.test.ts` 通过，1 个测试文件 / 7 个测试通过。
npm test -- --run
结果：10 个测试文件 / 56 个测试通过
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行
默认行为
结果：默认 mock 模式仍只生成本地待保存预览，不请求后端；显式 `VITE_CRM_USE_REAL_API=true` 或组件参数 `activitySubmitSource="api"` 时，快速记录表单调用真实活动新增接口；仍不接附件上传、客户新增、机会编辑、任务完成等其它写接口。
真实写接口预检说明
结果：本轮未直接 curl 写入真实活动记录，避免在 MySQL 留下测试数据；建议 QA 使用后端提供的 `database/verify/007_activity_create_api_smoke_support.sql` 执行页面级写入、读回和清理验证。
QA 复测建议
结果：请复测默认 mock 本地预览不退化；显式 api 模式活动新增成功展示活动 ID / 标题 / 创建人；400 字段错误、客户不存在、联系人不属于客户、机会不属于客户时展示可读错误且保留用户输入；确认附件占位不会上传真实文件。

2026-06-23 11:43 联系人一级模块与客户/组织节点分层展示任务
TDD 红灯验证
结果：新增 `customerGraph`、`crmMetrics`、`CrmDashboard`、`CustomerWorkspace` 测试后，定向测试出现 7 个预期失败，失败点包括联系人一级导航不存在、联系人新增本地预览不存在、客户统计仍显示 8、客户树未展示组织/真实客户标签、销售持有量仍统计组织节点。
定向测试
结果：`npm test -- --run src/domain/customerGraph.test.ts src/domain/crmMetrics.test.ts src/views/CrmDashboard.test.ts src/views/CustomerWorkspace.test.ts` 通过，4 个测试文件 / 29 个测试通过。
npm test -- --run
结果：10 个测试文件 / 62 个测试通过。
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行。
入口和字段范围
结果：一级导航已新增“联系人”，位于“客户工作台”之后；全局联系人列表字段覆盖联系人姓名、所属客户、客户类型、职务/角色、手机号、微信、影响力、是否主联系人、最近跟进/活动和负责人；新增联系人表单字段覆盖所属真实客户、姓名、手机号、微信、职务/角色、影响力和备注。
真实客户判定规则
结果：本条记录已被 2026-06-23 11:58 PM 收紧口径修正覆盖；最新规则是必须有联系人、活动、机会、任务、审批或公海记录等直接业务互动证据才按真实客户统计，客户类型和负责人不再单独作为依据。
默认行为
结果：默认 mock 演示不变；新增联系人仍只做前端本地预览，不请求联系人写接口，不写 `demoData.ts`；真实接口模式下全局联系人暂由现有 mock 聚合支撑，等待后端全局联系人接口。
QA / 后端配合建议
结果：QA 可复测一级联系人入口、联系人新增本地预览、客户树节点标签、销售持有量不再统计纯组织节点。客户统计值以当前 seed 是否存在直接业务互动证据为准。后端后续建议补 `GET /api/contacts` 全局联系人接口和 `POST /api/customers/{customerId}/contacts` 或 `POST /api/contacts` 联系人写接口。

2026-06-23 11:58 真实客户判定口径收紧任务
PM 记录阅读
结果：已阅读 `docs/crm-task-log.md` 最新 PM 修正记录，确认新口径为必须有联系人、活动、机会、任务、审批或公海记录等直接业务互动证据；`ownerName`、客户类型 `水厂 / 公司` 单独存在不能作为真实客户依据。
TDD 红灯验证
结果：新增 domain 测试后，`npm test -- --run src/domain/customerGraph.test.ts src/domain/crmMetrics.test.ts` 出现 2 个预期失败，失败点为旧规则仍把纯 `水厂/公司` 算成真实客户，且没有识别活动/机会 signals。
定向测试
结果：`npm test -- --run src/domain/customerGraph.test.ts src/domain/crmMetrics.test.ts src/views/CrmDashboard.test.ts src/views/CustomerWorkspace.test.ts` 通过，4 个测试文件 / 30 个测试通过。
npm test -- --run
结果：10 个测试文件 / 63 个测试通过。
npm run build
结果：构建通过；仍有 VueUse 注释提示和 Element Plus chunk 体积提示，不影响运行。
规则修正
结果：`realCustomer` 现在只由直接业务互动证据推导：联系人、活动、机会、任务、审批、公海/待分配/待接收记录；`organization` 是没有上述证据的集团、水司、上级目录或其它节点。`ownerName` 和客户类型不再单独参与判定。
页面影响
结果：联系人一级模块不受影响，新增联系人表单仍只允许选择按新规则推导出的真实客户；客户工作台、首页统计、任务审批持有量、公海池均统一使用 `buildCustomerNodeSignals` 聚合 contacts/activities/opportunities/tasks/approvals/customers。当前 mock 中 `龙岗水务集团` 和 `龙城水务` 因 seed 里存在活动/机会证据仍会显示为真实客户，这是数据事实，不再是类型或负责人推断。
QA / 后端配合建议
结果：QA 可重点复测纯 `水厂/公司` 且无任何联系人/活动/机会/任务/审批/公海记录时显示为组织节点、不进入统计；有活动或机会但无联系人时显示为真实客户。后端后续若提供客户树节点类型，需与此互动证据口径保持一致。

浏览器验证
结果：客户工作台、销售机会、活动记录、任务审批、公海池均可切换，控制台无错误

移动宽度验证
结果：390px 视口下页面不再横向溢出
```

说明：构建时 Element Plus 产生较大 chunk 警告，这是后台管理系统当前阶段可接受的体积提示，不影响运行。后续如果需要优化首屏加载，可以再做路由懒加载和组件按需拆包。

### 待做 / 下一步

| 状态 | 事项 | 说明 |
|---|---|---|
| 已完成 | 整理前端接口需求文档 | 已按当前页面列出后端需要提供的接口、请求参数、响应字段、页面使用位置和 mock 数据来源。 |
| 已完成 | 客户新增表单原型 | 已把当前“新建客户”说明弹窗升级为可操作前端表单，支持必填校验、重置、取消关闭和本地待保存预览。 |
| 已完成 | Excel 导入预览页面 | 已完成导入预览、重复/错误提示、创建/更新/跳过选择、汇总统计、重置和关闭交互。 |
| 已完成 | 客户查重交互原型 | 已在新建客户表单中实现本地查重提示和继续创建/更新已有客户/跳过动作，导入预览保留行级重复提示。 |
| 已完成 | 活动记录新增表单 | 已在活动记录中心完成拜访、电话、微信、会议、来电等活动记录快速新增表单和本地预览。 |
| 已完成 | 修复真实接口页面 smoke P2 展示缺陷 | 已补齐客户工作台机会、任务、审批表格的 `nextAction`、`priority`、`applyTime` 字段展示，SMOKE-052/054 可请 QA 复测。 |
| 已完成 | 客户查重按钮接真实只读接口 | 默认 mock 仍本地查重；显式真实接口模式下调用 `POST /api/customers/duplicate-check`，只做查重展示，不创建、不编辑、不导入客户。 |
| 已完成 | 活动新增表单接真实写接口 | 默认 mock 仍本地预览；显式真实接口模式下调用 `POST /api/customers/{customerId}/activities`，只新增活动记录，不上传附件、不联动其它写接口。 |
| 已完成 | 联系人一级模块 | 已新增“联系人”主导航，展示全局联系人列表、所属客户、手机号/微信/影响力/最近跟进，并提供联系人新增表单本地预览原型。 |
| 已完成 | 客户/组织节点分层展示 | 已在客户工作台中把集团/水司等组织层级节点和中心城水厂这类真实客户区分开；无销售维护信号的组织节点不计入客户统计、销售持有量和公海统计。 |
| 待做 | 机会阶段推进交互 | 做销售机会阶段切换、赢单、输单、下一步动作更新的交互原型。 |
| 待做 | 公海领取/分配弹窗 | 做销售申请领取、主管分配、离职客户继承的前端流程。 |
| 待做 | 权限视图差异 | 按老板、销售主管、销售员三个角色调整按钮和操作入口。 |
| 待做 | 正式联调客户工作台真实接口 | 已完成 API client、DTO adapter、聚合层、数据源开关和页面接入；待后端字段契约稳定、CORS/Gateway 方案确定后，再把联调 profile 做正式页面 smoke。 |
| 待做 | 上线环境真实接口切换策略 | 默认仍保持 mock；后续根据部署环境决定使用环境变量、网关路径或构建配置切到真实 API。 |
| 待做 | 确认后端客户微信字段合同 | 前端已兼容旧/新字段形态；后端仍需确认长期合同是直接拆分字段还是固定 `wechatInfo` 结构。 |

### 更新规则

每次完成前端任务后，需要同步更新：

1. `Last updated / 更新时间`。
2. 中文版“已完成”表格。
3. 英文版“Completed”表格。
4. 中文版和英文版“待做 / 下一步”状态。
5. 如果执行了验证，更新验证记录。

---

## English Version

### Current Responsibility Boundary

The current division of work is clear:

```text
My scope: CRM frontend pages, frontend interactions, frontend mock data, frontend tests, frontend builds, and browser verification
Out of scope: Spring Boot backend, MySQL schema, real API implementation, backend authentication logic
```

Java backend analogy:

```text
I am building the browser-facing pages outside the Controller
Backend engineers will later build Controller -> Service -> Mapper -> MySQL
```

### Current Frontend Goal

Build a runnable, demo-ready CRM frontend prototype with clear business logic, so leaders and sales users can understand the workflow, and backend engineers can infer the required API fields from the pages.

Phase-one frontend modules:

```text
Customer workspace
Contact management
Sales opportunities
Activity records
Tasks and approvals
Customer public pool
```

Stage acceptance feedback on 2026-06-23 changed the product direction: contacts need a top-level module, not only a tab inside customer detail. Customer hierarchy must distinguish organization nodes from real maintainable customers. For example, if `龙岗水务集团` and `龙城水务` have no contacts, activities, opportunities, or owner-maintained records, they should be treated as organization hierarchy nodes rather than counted as sales customers. A real customer is a concrete follow-up object such as `中心城水厂`.

### Current Round Goal

Based on the 2026-06-23 stage acceptance feedback, adjust the frontend information architecture first: add a top-level Contact module and visually separate organization hierarchy nodes from real customers in the Customer Workspace. In Java backend terms, some customer-tree nodes are more like directory nodes, while contacts and follow-up records mark the real sales-maintained customer.

Current scope:

```text
Add a top-level Contact module with global contact list, owning customer, role/title, mobile, WeChat, influence level, and latest follow-up
Provide a local-preview contact creation form prototype without calling a backend write API
Separate organization nodes and real customers in the customer tree
Make customer statistics, sales holdings, and public-pool entry points prefer the real-customer definition
Keep the customer-detail contacts tab as the current-customer contact view
Do not change the default mock configuration, connect real contact writes, or expand into permissions/public-pool write flows
```

### Completed

| Status | Item | Notes |
|---|---|---|
| Done | Set up Vue frontend project | Created `crm-web` with Vue 3, TypeScript, Vite, and Element Plus. |
| Done | Created base app entry | Created `src/main.ts`, `src/App.vue`, and `src/styles.css`. |
| Done | Defined CRM frontend domain types | Added customer, contact, activity record, opportunity, task, and approval types in `src/domain/types.ts`. |
| Done | Added customer hierarchy helper | Implemented customer tree building and flattening in `src/domain/customerGraph.ts`. |
| Done | Added customer hierarchy test | Covered group / water company / water plant hierarchy generation in `src/domain/customerGraph.test.ts`. |
| Done | Added frontend CRM metrics helper | Implemented opportunity stage summary, public pool filtering, salesperson holdings, and approval summary in `src/domain/crmMetrics.ts`. |
| Done | Added CRM metrics tests | Covered fixed stages, public pool customers, customer holdings, and approval summary in `src/domain/crmMetrics.test.ts`. |
| Done | Expanded frontend mock data | Expanded `src/domain/demoData.ts` to cover Excel import, self-developed customers, external inquiries, resignation inheritance, and public-pool assignment scenarios. |
| Done | Created CRM dashboard shell | Built sidebar navigation, statistic cards, module switching, and prototype dialogs in `src/views/CrmDashboard.vue`. |
| Done | Created customer workspace | Built customer tree, customer detail, contacts, activities, opportunities, tasks, and approvals in `src/views/CustomerWorkspace.vue`. |
| Done | Created opportunity board | Added `src/views/OpportunityBoard.vue` with fixed five-stage progress and opportunity list. |
| Done | Created activity center | Added `src/views/ActivityCenter.vue` with activity timeline and common activity templates. |
| Done | Created task and approval desk | Added `src/views/TaskApprovalDesk.vue` with task list, approval requests, salesperson holdings, and customer holding limit. |
| Done | Created public pool page | Added `src/views/PublicPool.vue` with public pool customer list, pending requests, and handling rules. |
| Done | Added module-switching test | Added `src/views/CrmDashboard.test.ts` covering customer, opportunity, activity, task approval, and public pool navigation. |
| Done | Improved responsive layout | Fixed narrow-screen horizontal overflow; sidebar becomes a top horizontal menu on smaller screens. |
| Done | Verified pages in browser | Verified all five modules switch correctly and no console errors are present. |
| Done | Created frontend progress document | Created this document; future frontend tasks will update both Chinese and English records. |
| Done | Wrote frontend API requirements | Created `docs/crm-frontend-api-requirements.md` and documented API contracts for customer tree, customer detail, contacts, activities, opportunities, tasks, approvals, and public pool based on current pages. |
| Done | Prepared frontend API client layer | Added `src/api/httpClient.ts`, `src/api/customersApi.ts`, `src/vite-env.d.ts`, and `crm-web/.env.example`; pages still use mock data. |
| Done | Added API-layer tests | Added `src/api/httpClient.test.ts` and `src/api/customersApi.test.ts` to verify base URL handling, JSON unwrapping, error handling, and customer P0 endpoint paths. |
| Done | Prepared customer DTO adapter layer | Added `src/api/customerAdapters.ts` covering `CustomerTreeNodeDto -> CustomerTreeNode`, `CustomerDto -> Customer`, and the `ApiResponse<T>` unwrapping boundary. |
| Done | Added customer DTO adapter tests | Added `src/api/customerAdapters.test.ts` with simulated backend responses to verify fields convert into structures usable by the customer workspace. |
| Done | Synchronized phase-one field decisions | Synchronized customer WeChat fields, contact WeChat/influence level, opportunity and task `nextAction`, and normalized long-term task priority values to `紧急 / 重要 / 普通`. |
| Done | Fixed customer tree WeChat field adaptation | Confirmed and fixed customer WeChat field propagation in `CustomerTreeNodeDto -> CustomerTreeNode`; `companyWechat` is preserved from backend DTOs to frontend structures. |
| Done | Completed customer sub-resource API client methods | Confirmed and completed `getCustomerContacts`, `getCustomerActivities`, and `getCustomerOpportunities` for the customer detail page's contacts, activity records, and sales opportunities sub-resources. |
| Done | Completed customer sub-resource DTO adapters | Added `ContactDto -> Contact`, `ActivityRecordDto -> ActivityRecord`, and `OpportunityDto -> Opportunity`, preserving phase-one fields such as `wechat`, `influenceLevel`, `nextFollowTime`, and `nextAction`. |
| Done | Completed customer task/approval API client methods | Added `getCustomerTasks` and `getCustomerApprovals` for the customer detail page's task and approval sub-resources. |
| Done | Completed task/approval DTO adapters | Confirmed `TaskDto -> TaskItem` preserves `priority` and `nextAction`, with legacy `高 / 中 / 低` mapped to `紧急 / 重要 / 普通`; added `ApprovalRequestDto -> ApprovalRequest`, preserving `approvalType`, `reason`, `status`, `applyTime`, `approverName`, and `remark`, while keeping the page-compatible `applyReason`. |
| Done | Prepared customer workspace data loading aggregation layer | Added `src/api/customerWorkspaceData.ts`, aggregating customer tree, customer detail, contacts, activities, opportunities, tasks, and approvals, then converting them through adapters into the page's existing structures; it supports injected API clients for tests and later switching. |
| Done | Prepared customer workspace data-source switch layer | Added `src/api/customerWorkspaceDataSource.ts` and tests. It defaults to `mock` mode using `demoData.ts`, while explicit `api` mode calls `loadCustomerWorkspaceData`; `.env.example` now includes `VITE_CRM_USE_REAL_API=false`. |
| Done | Connected customer workspace page to the data-source switch layer | Updated `CustomerWorkspace.vue` to use `loadCustomerWorkspaceDataBySource` as its data boundary. It still defaults to mock and keeps the original demo visuals; explicit API mode can be enabled through `VITE_CRM_USE_REAL_API=true` or component props. Loading, error, and empty states were added, and API mode can display integration fields such as customer/contact WeChat. |
| Done | Completed frontend demo environment and real-API mode preflight | Confirmed `http://localhost:5174/` is available in default mock mode and all five modules switch correctly. A temporary `http://localhost:5175/` server was used with `VITE_CRM_USE_REAL_API=true` and the Vite `/api` proxy; customer tree, detail, contacts, activities, opportunities, tasks, and approvals all returned 200. `.env.example` still keeps `VITE_CRM_USE_REAL_API=false`. |
| Done | Prepared customer WeChat field contract compatibility | Updated `src/api/customerAdapters.ts` and tests to support the current generic `wechat`, future split fields, `wechatInfo` objects, and `wechatInfo` JSON strings. Split fields win first, generic `wechat` is only a customer-group fallback, and invalid JSON does not break the page. |
| Done | Completed customer creation form prototype | Upgraded the top “New Customer” entry into an interactive form covering customer name, short name, type, parent customer, owner, source, status, WeChat fields, industry, address, and remark. Customer name and customer type are required, and submit only creates a frontend local pending-save preview without calling backend write APIs. |
| Done | Completed Excel import preview page prototype | Upgraded the top “Import Excel” entry into an import-preview dialog with file-selection UI, sample data loading, preview table, duplicate/error hints, per-row create/update/skip actions, and summary statistics. It is frontend-only and does not parse real Excel files, write `demoData.ts`, or call backend import APIs. |
| Done | Completed customer duplicate-check interaction prototype | Added mobile, unified social credit code, and local duplicate-check interaction to the “New Customer” form. It simulates strong duplicates, weak matches, no duplicates, and missing-field errors from frontend mock customer/contact data, and supports continue create, update existing customer, and skip actions. The Excel import preview keeps row-level duplicate/error hints and now documents the same local duplicate-check rules, with no backend calls and no `demoData.ts` writes. |
| Done | Completed activity-record creation form prototype | Added a new activity-record dialog behind the Activity Center “Quick Record” entry. Fields cover customer, contact, activity type, follow-up time, title, content, next follow-up time, related opportunity, and attachment/image placeholder. It supports required validation, activity-type hints, reset, cancel/close, and a local pending-save preview, with no backend calls and no `demoData.ts` writes. |
| Done | Fixed real-API page-smoke P2 display defects | Fixed `BUG-CRM-002` and `BUG-CRM-003`: Customer Workspace opportunity table now displays `nextAction`, task table displays `priority` and `nextAction`, and approval table displays `applyTime`. Default mock configuration is unchanged and no write APIs were added. |
| Done | Connected the duplicate-check button to the real read-only API | Added the `POST /api/customers/duplicate-check` API client and HTTP POST support. The “New Customer” form still defaults to local mock duplicate checking, while explicit real-API mode calls the backend duplicate-check endpoint and displays strong duplicate, weak duplicate, missing-field, no-duplicate, and request-failure states. Customer create/edit/import write APIs remain disconnected, and `demoData.ts` is not written. |
| Done | Connected the activity creation form to the real write API | Added the `createCustomerActivity(customerId, request)` API client. Activity Center still defaults to local pending-save preview, while explicit real-API mode calls `POST /api/customers/{customerId}/activities` and displays the backend returned summary. Real attachment upload, `demoData.ts` writes, and other write APIs remain disconnected. |
| Done | Added the top-level Contact module | Added `src/views/ContactCenter.vue` and placed “Contacts” immediately after the Customer Workspace in `CrmDashboard.vue`. The global contact list shows contact name, owning customer, customer type, title/role, mobile, WeChat, influence level, primary-contact flag, latest follow-up/activity, and owner. The new-contact form only creates a local pending-save preview and does not call backend write APIs. |
| Done | Completed customer/organization node separation | Added the `organization / realCustomer` classification rule in `src/domain/customerGraph.ts`. Customer Workspace now renders organization and real-customer tags in the tree, and the customer-detail contact tab is explicitly scoped to the current customer. Customer statistics, salesperson holdings, and public-pool entry points now use the real-customer definition. |
| Done | Tightened the real-customer classification rule | Updated the frontend real-customer rule from “type/owner may count” to “direct business interaction evidence is required”. `ownerName` and customer type `水厂 / 公司` no longer count by themselves, and activity, opportunity, and public-pool records are now included in the signal aggregation. |

### Current Local URL

```text
Default mock demo: http://localhost:5174/
Temporary real-API preflight: http://localhost:5175/
```

### Current Verification Record

```text
npm test -- --run
Result: 3 test files / 5 tests passed

npm run build
Result: build passed

2026-06-22 15:52 API requirement document task
npm test -- --run
Result: 3 test files / 5 tests passed
npm run build
Result: not run because this task only added/updated Markdown documentation and did not change frontend code

2026-06-22 16:19 API client layer preparation task
npm test -- --run
Result: 5 test files / 8 tests passed
npm run build
Result: build passed; Element Plus chunk-size warning remains and does not affect runtime

2026-06-22 16:28 customer DTO adapter task
npm test -- --run
Result: 6 test files / 11 tests passed
npm run build
Result: build passed; Element Plus chunk-size warning remains and does not affect runtime

2026-06-22 16:37 field decision sync and inspection fix task
npm test -- --run
Result: 6 test files / 12 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime

2026-06-22 17:10 customer sub-resource API client and DTO adapter task
npm test -- --run
Result: 6 test files / 16 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime

2026-06-22 17:29 customer task/approval API client and DTO adapter task
npm test -- --run
Result: 6 test files / 17 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime

2026-06-22 17:42 customer workspace data loading aggregation layer task
npm test -- --run
Result: 7 test files / 18 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime

2026-06-22 17:50 customer workspace data-source switch layer task
npm test -- --run
Result: 8 test files / 21 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime

2026-06-22 18:04 customer workspace page data-source switch connection task
npm test -- --run
Result: 9 test files / 24 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime

2026-06-22 18:33 frontend demo environment and real-API mode preflight task
npm test -- --run
Result: 9 test files / 24 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Browser default mock verification
Result: `http://localhost:5174/` is accessible, and customer workspace, opportunities, activities, task approvals, and public pool all switch correctly; no business console errors were found; default mode did not request `/api/customers` backend APIs.
Browser real-API preflight
Result: temporary `http://localhost:5175/` uses `VITE_CRM_USE_REAL_API=true` and the Vite `/api` proxy to reach the backend; `/api/customers/tree`, `/api/customers/3`, `/api/customers/3/contacts`, `/api/customers/3/activities`, `/api/customers/3/opportunities`, `/api/customers/3/tasks`, and `/api/customers/3/approvals` all returned 200.
Screenshot records
Result: `output/playwright/customer-workspace-mock-demo.png`, `output/playwright/customer-workspace-api-preflight.png`
Integration risks
Result: direct browser calls to `http://localhost:8080/api` are blocked by CORS, while the local preflight works through the Vite proxy; production deployment needs backend CORS or a Gateway/Nginx same-origin proxy. The backend customer detail currently returns a generic `wechat` field, while the frontend phase-one customer WeChat contract uses `companyWechat`, `enterpriseWechat`, `customerGroupWechat`, and `officialAccount`; the field contract needs alignment before formal integration smoke testing.

2026-06-22 18:55 customer WeChat field contract compatibility task
TDD red verification
Result: after adding adapter tests, `npm test -- --run src/api/customerAdapters.test.ts` produced 4 expected failures because generic `wechat` and `wechatInfo` were not mapped into frontend customer WeChat fields.
Adapter focused test
Result: `npm test -- --run src/api/customerAdapters.test.ts` passed, 1 test file / 13 tests passed.
npm test -- --run
Result: 9 test files / 29 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Compatible field shapes
Result: supports `wechat`, `companyWechat`, `enterpriseWechat`, `customerGroupWechat`, `officialAccount`, `wechatInfo` object, and `wechatInfo` JSON string. Split fields have highest priority, `wechatInfo` is second, and generic `wechat` falls back to `customerGroupWechat`.
Backend contract recommendation
Result: formal APIs should preferably return direct split fields `companyWechat`, `enterpriseWechat`, `customerGroupWechat`, and `officialAccount`. If `wechatInfo` is used, its object/JSON keys should be fixed. Generic `wechat` can remain as a legacy compatibility field, but should not be the long-term only field.

2026-06-22 19:12 customer creation form prototype task
TDD red verification
Result: after adding `CrmDashboard` form interaction tests, `npm test -- --run src/views/CrmDashboard.test.ts` produced 3 expected failures because the new customer form entry, fields, and local preview were not implemented yet.
Focused component test
Result: `npm test -- --run src/views/CrmDashboard.test.ts` passed, 1 test file / 4 tests passed.
npm test -- --run
Result: 9 test files / 32 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Entry and field scope
Result: the entry is the top “New Customer” button. Fields include customer name, short name, type, parent customer, owner, source, status, company WeChat, enterprise WeChat, customer group WeChat, official account, industry, address, and remark.
Backend write-contract recommendation
Result: the backend later needs `POST /api/customers` request fields, required-field and duplicate-check error format, a duplicate-check API or pre-create duplicate-check flow, and the created customer detail response shape. The current frontend only creates a local preview and does not call real write APIs.

2026-06-22 19:24 Excel import preview page prototype task
TDD red verification
Result: after adding `CrmDashboard` import-preview interaction tests, `npm test -- --run src/views/CrmDashboard.test.ts` produced 3 expected failures because the import preview entry, sample data, row actions, and summary statistics were not implemented yet.
Focused component test
Result: `npm test -- --run src/views/CrmDashboard.test.ts` passed, 1 test file / 7 tests passed.
npm test -- --run
Result: 9 test files / 35 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Entry and field scope
Result: the entry is the top “Import Excel” button. Preview fields include customer name, customer type, parent customer, owner, contact, mobile, WeChat, source, validation status, and row action.
Backend import-contract recommendation
Result: the backend later needs an upload parse/preview API, duplicate-check result structure, per-row action submit format, error-row response structure, and final import result statistics. The current frontend only previews sample data and does not call a real `POST /api/customers/import`.

2026-06-22 19:44 customer duplicate-check interaction prototype task
TDD red verification
Result: after adding `CrmDashboard` duplicate-check interaction tests, `npm test -- --run src/views/CrmDashboard.test.ts` produced 6 expected failures because the creation form lacked mobile/unified social credit code fields, the local duplicate-check button, the duplicate result panel, and the import preview local-rule note.
Focused component test
Result: `npm test -- --run src/views/CrmDashboard.test.ts` passed, 1 test file / 12 tests passed.
npm test -- --run
Result: 9 test files / 40 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Entry and duplicate-check dimensions
Result: the entry is the “Local Duplicate Check” button inside the top “New Customer” form. Dimensions include customer name + parent customer, customer phone/contact mobile, unified social credit code as strong matches, and customer short name as a weak match. The import preview dialog keeps row-level duplicate/error hints and documents the same local rules.
Backend duplicate-check contract recommendation
Result: the backend later should add `POST /api/customers/check-duplicate` or `GET /api/customers/duplicates`. Request fields should include `customerName`, `parentCustomerId` or `parentCustomerName`, `customerShortName`, `mobile`, and `unifiedSocialCreditCode`; the response should include `severity`, `matchedCustomers`, `matchReasons`, `ownerName`, `status`, `recommendedAction`, `confidence`, and missing-field error format. The current frontend only simulates duplicate checks locally and does not call real duplicate-check or write APIs.

2026-06-22 20:09 activity-record creation form prototype task
TDD red verification
Result: after adding `ActivityCenter` activity-creation tests, `npm test -- --run src/views/ActivityCenter.test.ts` produced 4 expected failures because Activity Center lacked the quick-record form entry, fields, validation, preview, and activity-type switching hint.
Focused component test
Result: `npm test -- --run src/views/ActivityCenter.test.ts` passed, 1 test file / 4 tests passed.
npm test -- --run
Result: 10 test files / 44 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Entry and field scope
Result: the entry is the “Quick Record” button in Activity Center, and the right-side templates can preselect visit, call, WeChat, or incoming-call types. Fields include customer, contact, activity type, follow-up time, title, content, next follow-up time, related opportunity, and attachment/image placeholder.
Backend activity write-contract recommendation
Result: the backend later should add `POST /api/customers/{id}/activities` or `POST /api/activities`. Request fields should include `customerId`, `contactIds`, `activityType`, `activityTime`, `title`, `content`, `nextFollowTime`, `opportunityId`, and `attachments`; the response should return the created activity record detail, customer latest-follow time, next-follow time update result, and validation error format. The current frontend only creates a local pending-save preview and does not call real write APIs.

2026-06-22 20:26 real-API page-smoke P2 display defect fix
Defect diagnosis
Result: read `BUG-CRM-002` and `BUG-CRM-003` in `docs/crm-integration-defect-template.md`, plus the SMOKE-052 and SMOKE-054 latest results in `docs/crm-smoke-test-runbook.md`; confirmed backend DTO/API responses already include the fields and frontend adapters/aggregation preserve them, so the root cause was missing Customer Workspace table rendering.
TDD red verification
Result: after adding `CustomerWorkspace` page field-display coverage, `npm test -- --run src/views/CustomerWorkspace.test.ts` produced 1 expected failure because the page did not render “next action / priority / apply time”.
Focused component test
Result: `npm test -- --run src/views/CustomerWorkspace.test.ts` passed, 1 test file / 4 tests passed.
npm test -- --run
Result: 10 test files / 45 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Real-API mode recheck
Result: temporarily started `VITE_CRM_USE_REAL_API=true npm run dev -- --port 5175 --strictPort`. SMOKE-052 customer 3 opportunities showed `下一步动作=补充现场设备参数和预算范围`, and tasks showed `优先级=紧急` plus `下一步动作=补充预算范围和现场设备参数`. SMOKE-054 customer 5 approval showed `申请时间=2026-06-21 09:12`. The only console error was `favicon.ico` 404, not a business error. The temporary 5175 server was stopped after recheck.

2026-06-22 20:55 customer duplicate-check button real read-only API task
API contract update
Result: added `POST /api/customers/duplicate-check` request fields, response fields, and frontend display rules to `docs/crm-frontend-api-requirements.md`.
TDD red verification
Result: after adding `customersApi` and `CrmDashboard` tests, `npm test -- --run src/api/customersApi.test.ts` produced 2 expected failures because `checkCustomerDuplicate` did not exist yet; `npm test -- --run src/views/CrmDashboard.test.ts` produced 2 expected failures because explicit API mode still used local duplicate-check logic.
Focused tests
Result: `npm test -- --run src/api/httpClient.test.ts` passed, 1 test file / 3 tests passed; `npm test -- --run src/api/customersApi.test.ts` passed, 1 test file / 4 tests passed; `npm test -- --run src/views/CrmDashboard.test.ts` passed, 1 test file / 15 tests passed.
npm test -- --run
Result: 10 test files / 51 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Default behavior
Result: default mock mode still uses local duplicate checking and does not request the backend. With explicit `VITE_CRM_USE_REAL_API=true` or component prop `duplicateCheckSource="api"`, the duplicate-check button calls the real read-only API. It still does not call `POST /api/customers` or connect edit/import write APIs.
QA retest recommendation
Result: please retest page-level scenarios for name+parent strong duplicate, mobile strong duplicate, short-name weak duplicate, missing-field ERROR, no duplicate, and readable request-failure messaging. Credit-code positive hit still waits for backend seed sample coverage.
Real duplicate-check API light preflight
Result: `curl -H 'Content-Type: application/json' -d '{"customerName":"中心城水厂","parentCustomerName":"龙城水务"}' http://localhost:8080/api/customers/duplicate-check` returned `code=0`, `hasStrongDuplicate=true`, `customerId=3`, `duplicateLevel=STRONG`, and `recommendedAction=BLOCK_OR_MANAGER_OVERRIDE`.

2026-06-23 09:45 activity creation form real write API task
API contract update
Result: added `POST /api/customers/{customerId}/activities` request fields, response fields, and default mock / explicit api display rules to `docs/crm-frontend-api-requirements.md`; documented that this frontend round omits `creatorId` and relies on the backend's temporary seed user `1` default.
TDD red verification
Result: after adding `customersApi` and `ActivityCenter` tests, `npm test -- --run src/api/customersApi.test.ts` produced 2 expected failures because `createCustomerActivity` did not exist yet; `npm test -- --run src/views/ActivityCenter.test.ts` produced 2 expected failures because explicit api mode still used local preview.
Focused tests
Result: `npm test -- --run src/api/customersApi.test.ts` passed, 1 test file / 6 tests passed; `npm test -- --run src/views/ActivityCenter.test.ts` passed, 1 test file / 7 tests passed.
npm test -- --run
Result: 10 test files / 56 tests passed
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime
Default behavior
Result: default mock mode still only creates a local pending-save preview without backend requests. With explicit `VITE_CRM_USE_REAL_API=true` or component prop `activitySubmitSource="api"`, the Quick Record form calls the real activity creation API. Real attachment upload, customer creation, opportunity editing, task completion, and other write APIs remain disconnected.
Real write API preflight note
Result: did not directly curl-create a real activity record this round to avoid leaving test data in MySQL. QA should use the backend-provided `database/verify/007_activity_create_api_smoke_support.sql` to run page-level create, read-back, and cleanup verification.
QA retest recommendation
Result: please retest default mock local preview, explicit api-mode successful creation showing activity ID / title / creator, readable errors for 400 validation, missing customer, contact outside customer, and opportunity outside customer, plus confirming attachment placeholders do not upload real files.

2026-06-23 11:43 top-level Contact module and customer/organization node separation task
TDD red verification
Result: after adding `customerGraph`, `crmMetrics`, `CrmDashboard`, and `CustomerWorkspace` tests, focused tests produced 7 expected failures. The failing points were missing top-level Contact navigation, missing local-preview contact creation, customer statistics still showing 8, customer tree missing organization/real-customer labels, and salesperson holdings still counting organization nodes.
Focused tests
Result: `npm test -- --run src/domain/customerGraph.test.ts src/domain/crmMetrics.test.ts src/views/CrmDashboard.test.ts src/views/CustomerWorkspace.test.ts` passed, 4 test files / 29 tests passed.
npm test -- --run
Result: 10 test files / 62 tests passed.
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime.
Entry and field scope
Result: the top-level navigation now includes “Contacts” immediately after “Customer Workspace”. The global contact list covers contact name, owning customer, customer type, title/role, mobile, WeChat, influence level, primary-contact flag, latest follow-up/activity, and owner. The new-contact form covers real customer selection, name, mobile, WeChat, title/role, influence level, and remark.
Real-customer classification rule
Result: this entry has been superseded by the PM-tightened rule recorded at 2026-06-23 11:58. The latest rule requires direct business interaction evidence such as contacts, activities, opportunities, tasks, approvals, or public-pool records; customer type and owner no longer count by themselves.
Default behavior
Result: the default mock demo remains unchanged. New-contact creation is still frontend-only local preview, does not request a contact write API, and does not write `demoData.ts`. In real-API mode, the global contact page is currently supported by existing mock aggregation until a backend global contacts API is available.
QA / backend coordination
Result: QA can retest the top-level Contact entry, local-preview contact creation, customer-tree node labels, and salesperson holdings excluding pure organization nodes. Customer statistic values should follow whether the current seed has direct business interaction evidence. Backend should later add `GET /api/contacts` for global contacts and `POST /api/customers/{customerId}/contacts` or `POST /api/contacts` for contact creation.

2026-06-23 11:58 tightened real-customer classification rule task
PM log review
Result: read the latest PM correction in `docs/crm-task-log.md`. The tightened rule is that a real customer must have direct business interaction evidence: contacts, activities, opportunities, tasks, approvals, or public-pool records. `ownerName` and customer type `水厂 / 公司` alone must not count.
TDD red verification
Result: after adding domain tests, `npm test -- --run src/domain/customerGraph.test.ts src/domain/crmMetrics.test.ts` produced 2 expected failures. The old rule still counted pure `水厂 / 公司` records as real customers and did not recognize activity/opportunity signals.
Focused tests
Result: `npm test -- --run src/domain/customerGraph.test.ts src/domain/crmMetrics.test.ts src/views/CrmDashboard.test.ts src/views/CustomerWorkspace.test.ts` passed, 4 test files / 30 tests passed.
npm test -- --run
Result: 10 test files / 63 tests passed.
npm run build
Result: build passed; VueUse comment warnings and Element Plus chunk-size warning remain and do not affect runtime.
Rule update
Result: `realCustomer` is now derived only from direct business interaction evidence: contacts, activities, opportunities, tasks, approvals, or public-pool/unassigned/pending-receive records. `organization` means a group, water company, parent directory, or other node without that evidence. `ownerName` and customer type no longer participate by themselves.
Page impact
Result: the top-level Contact module is not affected. The new-contact form still selects only customers derived as real customers under the new rule. Customer Workspace, dashboard statistics, task/approval holdings, and public-pool metrics now all use `buildCustomerNodeSignals` to aggregate contacts, activities, opportunities, tasks, approvals, and customers. In the current mock data, `龙岗水务集团` and `龙城水务` still appear as real customers because the seed has direct activity/opportunity evidence for them; this is data evidence, not type or owner inference.
QA / backend coordination
Result: QA should retest that a pure `水厂 / 公司` with no contacts, activities, opportunities, tasks, approvals, or public-pool records is shown as an organization node and excluded from statistics, while a node with an activity or opportunity but no contacts is shown as a real customer. If the backend later returns a customer-tree node type, it should follow this interaction-evidence rule.

Browser verification
Result: customer workspace, opportunities, activities, task approvals, and public pool all switch correctly; no console errors

Mobile-width verification
Result: no page-level horizontal overflow at a 390px viewport
```

Note: The build reports a large chunk warning caused by Element Plus. This is acceptable for the current admin-system prototype. If first-load performance becomes important later, route lazy loading and chunk splitting can be added.

### Pending / Next Steps

| Status | Item | Notes |
|---|---|---|
| Done | Write frontend API requirement document | Listed backend APIs, request parameters, response fields, page usage, and mock data sources based on the current pages. |
| Done | Build customer creation form prototype | Upgraded the current “new customer” explanation dialog into an interactive frontend form with required validation, reset, cancel/close, and local pending-save preview. |
| Done | Build Excel import preview page | Completed import preview, duplicate/error hints, create/update/skip choices, summary statistics, reset, and close interactions. |
| Done | Build duplicate-check interaction prototype | Implemented local duplicate-check hints and continue create/update existing/skip actions in the new customer form; the import preview keeps row-level duplicate hints. |
| Done | Build activity creation form | Added quick activity creation form for visits, calls, WeChat messages, meetings, and incoming inquiries, with local pending-save preview. |
| Done | Fix real-API page-smoke P2 display defects | Added Customer Workspace rendering for opportunity `nextAction`, task `priority/nextAction`, and approval `applyTime`; SMOKE-052/054 are ready for QA retest. |
| Done | Connect duplicate-check button to real read-only API | Default mock mode still checks locally; explicit real-API mode calls `POST /api/customers/duplicate-check` only for duplicate-check display, without creating, editing, or importing customers. |
| Done | Connect activity creation form to real write API | Default mock mode still previews locally; explicit real-API mode calls `POST /api/customers/{customerId}/activities` only for activity creation, without real attachment upload or other write API linkage. |
| Done | Add top-level Contact module | Added a main navigation entry for contacts, global contact list, owning customer, mobile/WeChat/influence/latest follow-up, and a local-preview contact creation form. |
| Done | Separate customer and organization nodes | Customer Workspace now distinguishes group/water-company hierarchy nodes from real customers; organization nodes without sales-maintenance signals are excluded from customer statistics, salesperson holdings, and public-pool metrics. |
| Pending | Build opportunity stage interaction | Add stage switching, won/lost handling, and next-action update interactions. |
| Pending | Build public-pool claim/assignment dialogs | Add frontend flows for salesperson claim requests, manager assignment, and resignation inheritance. |
| Pending | Add role-based view differences | Adjust buttons and operation entries for boss, sales manager, and salesperson roles. |
| Pending | Formally smoke-test the customer workspace against real APIs | API clients, DTO adapters, aggregation, data-source switch, and page wiring are already prepared; after backend field contracts stabilize and the CORS/Gateway plan is confirmed, run a formal page smoke test with the integration profile. |
| Pending | Define the production real-API switching strategy | Default remains mock; later decide whether production should switch through environment variables, gateway paths, or build configuration. |
| Pending | Confirm the backend customer WeChat field contract | The frontend now supports old and new field shapes; the backend still needs to confirm whether the long-term contract will be direct split fields or a fixed `wechatInfo` structure. |

### Update Rules

After each frontend task is completed, update:

1. `Last updated / 更新时间`.
2. The Chinese `已完成` table.
3. The English `Completed` table.
4. The Chinese and English next-task status.
5. The verification record if verification was executed.

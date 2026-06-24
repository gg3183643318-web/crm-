# CRM Database Encoding Remediation Plan / CRM 数据库中文编码修复方案

Last updated / 更新时间: 2026-06-22 18:59 CST

Scope / 范围:

- 中文：本方案只处理本地开发 MySQL 测试库中文双重编码风险，不修改正式 schema、seed 源文件或当前运行数据。
- English: This plan only addresses the local development MySQL test database double-encoded Chinese data risk. It does not modify formal schema, seed source files, or the current running data.

---

## 1. Current Finding / 当前结论

中文结论：

当前 `database/init/001_schema.sql`、`database/init/002_seed.sql` 文件本身是 UTF-8，MySQL server/database 也是 `utf8mb4`。但是 MySQL 8.4 官方 Docker entrypoint 自动执行 `/docker-entrypoint-initdb.d/*.sql` 时，内部 `mysql` 客户端默认字符集显示为 `auto`，在当前环境没有按 UTF-8 解释中文脚本，导致 UTF-8 中文被当成非 UTF-8 字节写入，再存进 `utf8mb4` 表中，形成双重编码。

English conclusion:

The source files `database/init/001_schema.sql` and `database/init/002_seed.sql` are UTF-8, and the MySQL server/database are `utf8mb4`. However, when the MySQL 8.4 official Docker entrypoint auto-runs `/docker-entrypoint-initdb.d/*.sql`, its internal `mysql` client reports `default-character-set=auto`. In this environment it does not interpret the Chinese SQL files as UTF-8, so UTF-8 Chinese text is inserted as misread bytes and stored into `utf8mb4` tables as double-encoded text.

Java backend analogy / Java 后端类比：

```text
不是 Mapper SQL 写错，也不是表字段 charset 错。
更像集成测试库初始化脚本被错误编码的 JDBC client 导入了一次，
导致数据库里的测试数据源已经污染。
```

---

## 2. Evidence / 证据

| Check / 检查 | Evidence / 证据 | Meaning / 含义 |
|---|---|---|
| Source file encoding / 源文件编码 | `file -I database/init/002_seed.sql` -> `charset=utf-8` | Seed source file is not mojibake. / seed 源文件不是乱码。 |
| Source bytes / 源文件字节 | `客户` in source is `E5AEA2E688B7`; `中心城水厂` is `E4B8ADE5BF83E59F8EE6B0B4E58E82` | Source literals are normal UTF-8. / 源文件字面量是正常 UTF-8。 |
| Current running volume / 当前运行库 | Stored `HEX(target_type) = C3A5C2AEC2A2C3A6CB86C2B7` | Current data is double-encoded. / 当前数据已经双重编码。 |
| Current approval condition / 当前审批条件 | `WHERE target_type = '客户'` returns `0` | Mapper condition cannot match corrupted values. / Mapper 条件无法命中坏值。 |
| Isolated entrypoint test / 隔离 entrypoint 测试 | Fresh temp MySQL with `/docker-entrypoint-initdb.d` auto-run reproduces `C3A5...` and `0` approval matches | Auto-init path reproduces the problem. / 自动初始化链路可复现问题。 |
| Manual import test / 手工导入测试 | `mysql --default-character-set=utf8mb4 < database/init/*.sql` stores `E5AEA2E688B7` and returns `3` approval matches | Explicit client charset fixes import. / 显式客户端字符集可修复导入。 |
| `SET NAMES` import test / `SET NAMES` 导入测试 | Prefixing import session with `SET NAMES utf8mb4;` also stores correct Chinese | SQL-session charset setup is also effective. / SQL 会话字符集设置也有效。 |

---

## 3. New Verification Script / 新增验证脚本

Use:

```bash
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/verify/encoding_check.sql
```

Healthy expected result / 健康期望：

```text
HEX('客户')                         E5AEA2E688B7
stored HEX(target_type)             E5AEA2E688B7
approval_target_type_customer_count 3
customer 3                          中心城水厂
customer 7                          武汉某水务公司
```

Unhealthy current result / 当前异常结果：

```text
stored HEX(target_type)             C3A5C2AEC2A2C3A6CB86C2B7
approval_target_type_customer_count 0
customer 3                          ä¸­å¿ƒåŸŽæ°´åŽ‚
```

---

## 4. Safe Remediation Plan / 安全修复方案

Important / 重要：

- 中文：以下步骤会涉及 `docker compose down -v`，会清空本地 MySQL 测试库 volume。必须先获得项目经理/用户确认后执行。
- English: The steps below include `docker compose down -v`, which deletes the local MySQL test database volume. Execute only after PM/user approval.

### 4.1 Backup current volume / 备份当前 volume

Backup logical dump / 逻辑备份：

```bash
mkdir -p database/backups
docker exec crm-mysql mysqldump \
  -uroot -pcrm_root_123456 \
  --default-character-set=utf8mb4 \
  --single-transaction \
  --routines \
  --triggers \
  crm > database/backups/crm_before_encoding_fix_$(date +%Y%m%d_%H%M%S).sql
```

Optional raw volume backup / 可选原始 volume 备份：

```bash
docker run --rm \
  -v customermanagement_crm_mysql_data:/volume:ro \
  -v "$PWD/database/backups:/backup" \
  alpine tar czf /backup/crm_mysql_data_before_encoding_fix_$(date +%Y%m%d_%H%M%S).tar.gz -C /volume .
```

### 4.2 Rebuild empty MySQL volume / 重建空 MySQL volume

After approval / 获得确认后：

```bash
docker compose down -v
docker compose up -d crm-mysql
```

The init scripts now set `SET NAMES utf8mb4;` at the start of both schema and seed sessions. New local volumes can use the Docker entrypoint auto-init path, but verification is still required.

初始化脚本已经在 schema 和 seed 两个会话开头设置 `SET NAMES utf8mb4;`。以后新建本地 volume 可以使用 Docker entrypoint 自动初始化路径，但仍必须执行验证。

### 4.3 Recommended import path / 推荐导入路径

Fallback local repair path / 本地兜底修复路径：

```bash
docker compose down -v
docker compose up -d crm-mysql

# Use this fallback only if auto-init verification fails.
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/init/001_schema.sql
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/init/002_seed.sql
```

Notes / 说明：

- The manual import must happen with `--default-character-set=utf8mb4`.
- Prefixing the import stream with `SET NAMES utf8mb4;` is also verified to work in an isolated container.
- Docker entrypoint auto-init is now protected by `SET NAMES utf8mb4;` in `001_schema.sql` and `002_seed.sql`.

### 4.4 Required verification after repair / 修复后必须验证

Run:

```bash
docker compose ps
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/verify/encoding_check.sql
docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/verify/smoke.sql
```

Pass criteria / 通过标准：

```text
crm-mysql healthy
database/verify/encoding_check.sql:
  stored HEX(target_type) = E5AEA2E688B7
  approval_target_type_customer_count = 3
  customer 3 displays 中心城水厂
  customer 7 displays 武汉某水务公司
database/verify/smoke.sql:
  8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals
  Chinese text displays normally
```

---

## 5. Backend Temporary Decoder Removal / 后端临时解码移除条件

中文：

后端可以移除 `CustomerMapper` 临时 mojibake 解码逻辑的条件：

1. 当前联调环境执行 `database/verify/encoding_check.sql` 通过。
2. `target_type = '客户'` 返回 3 条审批。
3. 客户树、客户详情、联系人、机会、任务、审批接口返回中文正常。
4. 后端 MySQL 回归测试通过，并且测试不再依赖临时解码兜底。

English:

The backend can remove temporary mojibake decoding in `CustomerMapper` only after:

1. The current integration environment passes `database/verify/encoding_check.sql`.
2. `target_type = '客户'` returns 3 approval rows.
3. Customer tree, customer detail, contacts, opportunities, tasks, and approvals return normal Chinese text.
4. Backend MySQL regression tests pass without depending on the temporary decoder.

---

## 6. Recommendation / 推荐决策

中文：

建议项目经理批准一次本地测试库重建，但不要直接在当前坏库上用 `UPDATE` 批量“反解码”。原因是当前所有中文字段都可能被污染，逐列修数据风险高，且 seed 本身已经完整。更干净的方案是备份后重建空库，并通过显式 `utf8mb4` 客户端字符集重新导入。

English:

Recommend PM approval for one local test database rebuild. Do not bulk `UPDATE` the current corrupted database to reverse-decode values. Many Chinese columns may be affected, row-by-row repair is risky, and the seed source is already complete. The cleaner path is backup, rebuild an empty database, and reimport with an explicit `utf8mb4` client charset.

---

## 7. Execution Result / 执行结果

Execution time / 执行时间: 2026-06-22 18:40 CST

中文：

用户已批准清空本地 MySQL 测试库 volume。本轮已完成备份、重建、显式 `utf8mb4` 导入和验证。正式 `database/init/001_schema.sql`、`database/init/002_seed.sql` 源文件未修改。

English:

The user approved clearing the local MySQL test database volume. This round completed backup, rebuild, explicit `utf8mb4` import, and verification. The formal source files `database/init/001_schema.sql` and `database/init/002_seed.sql` were not modified.

Backups / 备份文件:

```text
Logical dump / 逻辑备份:
database/backups/crm_before_encoding_fix_20260622_184006.sql

Raw volume tar / 原始 volume 备份:
database/backups/crm_mysql_data_before_encoding_fix_20260622_184006.tar.gz

Original volume / 原 volume:
customermanagement_crm_mysql_data
```

Rebuild method / 重建方式:

```text
1. docker compose down -v
2. Start crm-mysql with an empty /docker-entrypoint-initdb.d override to avoid the bad auto-init import path.
3. Import schema manually:
   docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/init/001_schema.sql
4. Import seed manually:
   docker exec -i crm-mysql mysql -uroot -pcrm_root_123456 --default-character-set=utf8mb4 < database/init/002_seed.sql
```

Verification result / 验证结果:

```text
docker compose ps:
crm-mysql healthy

database/verify/encoding_check.sql:
HEX('客户')                         E5AEA2E688B7
stored HEX(target_type)             E5AEA2E688B7
approval_target_type_customer_count 3
customer 3                          中心城水厂 / 中心城 / 水厂 / 中心城项目群
customer 7                          武汉某水务公司 / 武汉水务 / 公司 / 武汉水务关系维护群

database/verify/smoke.sql:
8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals
Chinese text displays normally.

Extra approval check:
target_type = '客户' returns 3
```

Backend follow-up / 后端后续:

中文：可以通知后端准备移除 `CustomerMapper` 临时 mojibake 解码逻辑。建议先跑后端 MySQL profile 下的客户、联系人、机会、任务、审批接口回归；确认返回中文正常后再删除临时解码。

English: The backend can prepare to remove the temporary mojibake decoding in `CustomerMapper`. Run the backend MySQL-profile regression for customer, contact, opportunity, task, and approval APIs first; remove the temporary decoder after API responses show normal Chinese text.

---

## 8. Regression Prevention / 防回退记录

Execution time / 执行时间: 2026-06-22 18:59 CST

中文：

为避免以后重新创建本地 MySQL volume 时再次走 Docker entrypoint 自动导入导致中文双重编码，已在初始化脚本中加入会话级 UTF-8 设置：

```sql
SET NAMES utf8mb4;
```

改动文件：

```text
database/init/001_schema.sql
database/init/002_seed.sql
```

为什么两个文件都加：

- Docker entrypoint 会分别执行 `001_schema.sql` 和 `002_seed.sql`。
- 每个 SQL 文件可能是独立 `mysql` 会话。
- 因此 schema 和 seed 两个导入会话都要显式声明 `utf8mb4`。

隔离验证：

```text
RED: 修改前隔离自动初始化复现旧问题
  stored HEX(target_type) = C3A5C2AEC2A2C3A6CB86C2B7
  target_type = '客户' returns 0

GREEN: 修改后隔离自动初始化通过
  stored HEX(target_type) = E5AEA2E688B7
  target_type = '客户' returns 3
  customer 3 displays 中心城水厂
  customer 7 displays 武汉某水务公司
  smoke passes with 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals
```

当前主库：

```text
This round did not run docker compose down -v.
Current crm-mysql was only checked with read-only SQL.
crm-mysql remains healthy.
encoding_check.sql passes.
smoke.sql passes.
```

English:

To prevent future local MySQL volumes from reintroducing double-encoded Chinese during Docker entrypoint auto-init, the init scripts now include a session-level UTF-8 setting:

```sql
SET NAMES utf8mb4;
```

Changed files:

```text
database/init/001_schema.sql
database/init/002_seed.sql
```

Why both files:

- Docker entrypoint executes `001_schema.sql` and `002_seed.sql` separately.
- Each SQL file can run in its own `mysql` session.
- Therefore both schema and seed import sessions must explicitly declare `utf8mb4`.

Isolated verification:

```text
RED: isolated auto-init before the change reproduced the old issue
  stored HEX(target_type) = C3A5C2AEC2A2C3A6CB86C2B7
  target_type = '客户' returns 0

GREEN: isolated auto-init after the change passed
  stored HEX(target_type) = E5AEA2E688B7
  target_type = '客户' returns 3
  customer 3 displays 中心城水厂
  customer 7 displays 武汉某水务公司
  smoke passes with 8 customers / 7 contacts / 5 activities / 5 opportunities / 3 tasks / 3 approvals
```

Current main DB:

```text
This round did not run docker compose down -v.
Current crm-mysql was only checked with read-only SQL.
crm-mysql remains healthy.
encoding_check.sql passes.
smoke.sql passes.
```

# Redis ACL 功能升级说明

> 适用版本：本版本起 CacheCloud 支持 Redis ACL（预置 3 个用户 + 内部管理连接改造）
> 影响对象：CacheCloud 管理的 Redis 6.0 及以上实例
> 文档状态：发布前评审稿。标 ⚠️ 的条目未确认前，不建议全量发布。

## 0. 结论先看

- 新部署的 6.0+ 实例会自动创建 `cachecloud`（管理员）和 `readonly`（只读）两个用户，并按规则设置 `default`。
- 存量实例不会被自动修改，需要逐个或批量执行“设置 ACL”。
- 发布前必须先做三件事：
  1. 决定 `default` 是“限制”还是“放开”，并保证所有环境一致（见第 3 节）；
  2. 在真实的 6.x、7.x 实例上各验证一次 ACL 规则能被接受（见第 3.3 节）；
  3. 处理“改密码后 ACL 用户密码不同步”的问题（见 8.1）。
- Redis 6.0 以下的实例完全不受影响。

## 1. 功能范围

### 1.1 三个预置用户

| 用户名 | 用途 | 密码来源                                    | SQL 脚本中的默认权限 |
|---|---|-----------------------------------------|---|
| `default` | 业务应用连接 | 应用原有密码（`requirepass`），不变                | 回收部分管理命令（见 7.1） |
| `cachecloud` | CacheCloud 内部管理 | 密码算法与default一致，盐值为`ADMIN_SECRET_KEY`    | `+@all`，所有 key |
| `readonly` | 只读查询 | 密码算法与default一致，盐值为`READONLY_SECRET_KEY` | `+@read`，所有 key |

- `pkey` 为空时无法派生管理员/只读密码，见第 2 节检查清单。
- 应用详情页展示 `readonly` 用户名和密码；管理员还能看到 `cachecloud` 的密码。
- 应用运维页的“acl 用户密码”区域展示三个用户。

### 1.2 生命周期中设置 ACL 的位置

| 场景 | 行为 |
|---|---|
| 新部署（standalone / sentinel / cluster） | 部署任务最后一步 `setAcl`，对每个节点执行 `ACL SETUSER` + `CONFIG REWRITE` |
| 新增从节点 | 从主节点 `ACL GETUSER` 读取规则并复制到新节点 |
| 实例重启 / 重建配置 | `bornConfigAndRunNode(..., isAclMeet=true)` 后重新设置 ACL |
| 修改应用密码 | 以管理员连接修改 `requirepass` / `masterauth`，Sentinel 改 `auth-user` + `auth-pass` |
| Redis 版本升级到 6.0+ | 版本落库后自动设置 ACL，失败可在升级页重试（`POST /manage/redis/upgrade/acl/set`） |
| 存量实例 | 应用运维页“设置 ACL”（`POST /manage/app/setAppAcl.json`） |
| 扫描清理、大 key / hot key 等诊断任务 | 6.0+ 部分任务改用 `cachecloud` 用户连接（`InstanceScanCleanKeyTask` 等） |

### 1.3 CacheCloud 内部连接变化

| 场景 | 以前 | 现在 |
|---|---|---|
| 管理操作（`getAdminJedis`：`config set`、`bgsave`、`shutdown`、`cluster` 等） | `default` + 应用密码 | 6.0+：`cachecloud` + 管理员密码；认证失败回退 `default` + 应用密码 |
| 普通读写、探活（`getJedis`） | `default` + 应用密码 | 不变 |
| shell 执行 `redis-cli` 管理命令 | `-a <应用密码>` | 6.0+：`--user cachecloud -a <管理员密码>` |
| 修改应用密码 | 改 `default` 密码 | 6.0+：用管理员连接改；Sentinel 的 `auth-user` 为 `cachecloud` |
| 新建 Sentinel | `sentinel auth-pass <应用密码>` | 6.0+：`sentinel auth-user cachecloud` + 管理员密码 |

未设置过 ACL 的旧实例上，`getAdminJedis` 会因为不存在 `cachecloud` 用户而认证失败，属于预期行为，代码在 debug 级别记录后回退到 `default`。

## 2. 发布前检查清单

- [ ] **Redis 版本确认。** ACL 只对 6.0 及以上实例生效，6.0 以下行为和以前一致。
- [ ] **前缀串确认（一次性）。** 管理员/只读密码由 `AuthUtil.ADMIN_SECRET_KEY`、`READONLY_SECRET_KEY` 和 `pkey` 派生。仓库默认值是公开的，建议在部署第一个应用之前改成自己的字符串。**设置过 ACL 后不要再改**：改了之后已部署应用的管理员/只读用户会认证失败，目前没有批量重置功能。
- [ ] **业务命令排查。** 若采用“限制 `default`”的规则，确认业务没有使用 `flushall`、`flushdb`、`config set`、`client kill`、`monitor`、`script`（除白名单）、`replicaof`/`slaveof`、`module` 等命令。客户端探活若发送 `ping`、`select`、`info`，也不属于 `@read`，只读用户需要额外放行。
- [ ] **`pkey` 非空。** 管理员/只读密码由 `app_desc.pkey` 派生；`pkey` 为空时两个密码为 `null`，会导致管理连接失败并回退 `default`，ACL 设置时也会写入无效密码。发布前检查存量应用的 `pkey`。
- [ ] **备份。** 备份 `system_config` 表、各实例的 `redis-<port>.conf` / `redis-cluster-<port>.conf`、Sentinel 配置。
- [ ] **数据库权限。** 执行 SQL 的账号需要 `ALTER` 权限（要改 `system_config.config_value` 的字段长度）。
- [ ] **规则与版本兼容性验证（见 3.3）。** 至少各挑一个 6.x、7.x 实例执行一次 `ACL SETUSER` 验证。

## 3. 默认规则：两个来源，发布前先统一

### 3.1 两个来源

ACL 规则可以来自数据库配置，也可以来自代码内置常量。两者的内容**目前不一致**：

| 情况 | 实际生效的 common 规则 | `default` 权限 |
|---|---|---|
| 执行了 SQL，数据库有 `cachecloud.redis.acl.common.rule` | 数据库中的值 | 脚本给的是“回收管理命令” |
| 没有执行 SQL，数据库没有这个 key | `ConstUtils.DEFAULT_REDIS_VERSION_ACL_USER_COMMON_RULE` | **放开**（`allchannels`、`allkeys`、`allcommands`） |
| key 存在但值为空串 | 空串解析失败，落到 `AclRuleConstant` | “回收管理命令” |

也就是说：**不执行 SQL 和执行 SQL 的行为正好相反。** 同一份代码在不同环境会表现不同，这是本次发布最容易踩的坑。

### 3.2 发布时怎么选

二选一，并在所有环境保持一致：

- **安全优先（推荐）**：执行 SQL，`default` 回收管理命令。发布说明里要明确告知业务方。
- **兼容优先**：执行 SQL 后，把 `cachecloud.redis.acl.common.rule` 显式改成放开的版本（见 7.2），不要依赖“不插入 key”这种隐式行为。

### 3.3 版本兼容性验证 ⚠️

common 规则里包含部分只有新版本才支持的写法：

- `allchannels`、`&*`：Pub/Sub 通道路由，7.0 及以上；
- `+client|no-evict`：7.0 及以上；
- `+client|no-touch`、`+client|setinfo`：7.2 及以上。

在低版本实例上执行这些规则时，`ACL SETUSER` 可能返回 `Unknown command or category name in ACL`，导致整个 ACL 设置失败。

**发布前必须验证**：在 6.0、6.2、7.0、7.2/7.4 各挑一个实例执行一次“设置 ACL”，或者在实例上直接用待发布的规则执行一次 `ACL SETUSER`（用临时用户名，验证后 `ACL DELUSER`），确认不报 `Unknown command or category name in ACL`：

```
ACL SETUSER acl-dryrun on '>test-password' '~*' '-client' '+client|no-evict'
ACL GETUSER acl-dryrun
ACL DELUSER acl-dryrun
```

如果低版本报错，用 `special.rule` 里对应版本的 `exclude` 把不支持的规则移除，或者把 common 规则按大版本拆分。

## 4. 发布步骤

1. **修改前缀串（可选，但只能现在改）。** 编辑 `AuthUtil.ADMIN_SECRET_KEY` / `READONLY_SECRET_KEY`，然后继续。
2. **执行数据库脚本。** 运行 `cachecloud-web/sql/update-system-config-20230628.sql`：
   - `ALTER TABLE system_config MODIFY COLUMN config_value varchar(2048) ...`，否则 ACL 规则放不下；
   - 插入两条配置：`cachecloud.redis.acl.common.rule`、`cachecloud.redis.acl.special.rule`。

   `system_config` 的主键是 `config_key`，如果这两个 key 已存在，`INSERT` 会报主键冲突。先确认不存在，或改成 `INSERT ... ON DUPLICATE KEY UPDATE config_value = VALUES(config_value)`。
3. **发布 CacheCloud 并重启。** 系统配置在 `@PostConstruct` 时加载；运行期可以通过后台“系统配置”页保存触发重载，定时任务也会周期刷新。
4. **确认配置已加载。** 日志中出现 `ConfigServiceImpl reload config start` / `reload config end`；把相关 logger 调到 debug 可以看到两条 ACL 规则的实际值。
5. **灰度一个应用。** 选一个 6.0+ 的测试应用，在“应用运维 → 应用密码初始化”页点击“设置 ACL”（或 `POST /manage/app/setAppAcl.json`）。
6. **验证（见第 5 节）。** 业务读写、管理操作、Sentinel 切换都要覆盖。
7. **批量存量实例（见第 6 节）。** 先跑一批，观察 1～2 天再全量。
8. **观察。** 关注 8.1 的改密码问题和 `NOPERM` 日志。

## 5. 验证方法

### 5.1 Redis 侧

```bash
# 确认三个用户存在，抄下规则
redis-cli -h <host> -p <port> --user cachecloud -a '<管理员密码>' --no-auth-warning ACL LIST

# 确认 default 的权限是否符合预期
redis-cli ... ACL GETUSER default

# 用应用密码连接，应返回 default
redis-cli -h <host> -p <port> -a '<应用密码>' ACL WHOAMI

# 用只读用户连接，读写应分别是成功 / NOPERM
redis-cli ... --user readonly -a '<只读密码>' GET some-key
redis-cli ... --user readonly -a '<只读密码>' SET some-key v
```

集群和主从的**每个节点**都要验证。`CONFIG REWRITE` 后检查配置文件里是否写入了 `user default` / `user cachecloud` / `user readonly`。

### 5.2 CacheCloud 侧

- 应用详情页能看到 `readonly` 用户名和密码；管理员能看到 `cachecloud`。
- 应用运维页三个密码都不为空。
- 对该应用执行一次管理操作：修改配置（`config set`）、手动 bgsave、集群 rebalance / failover、扫描清理任务。
- Sentinel 应用执行一次 `sentinel failover`，确认 Sentinel 能用 `cachecloud` 认证到主节点。

### 5.3 日志关键字

| 关键字 | 含义 |
|---|---|
| `set-acl-node:` | 正在对某个节点设置 ACL |
| `set-acl-error, please check` | 设置后校验失败 |
| `isAclSet ... acl users:` | 节点上已存在的用户列表 |
| `getAdminJedis acl admin user not set` | 管理员认证失败，已回退（debug 级别） |
| `set ACL failed with both default and admin users` | 默认用户和管理员用户都设置失败 |
| `NOPERM` | 权限不足，通常是 `default` 被限制后仍在执行管理命令 |
| `config-pass sentinel acl success` | Sentinel 的 `auth-user` / `auth-pass` 更新成功 |

## 6. 存量实例迁移

存量实例不会自动变更，继续按旧方式使用 `default`。

### 6.1 单个应用

在“应用运维”页点击“设置 ACL”。该操作会：

1. 先检查所有在线节点是否已有三个预置用户；
2. 已存在则跳过并提示“已设置过”；
3. 不存在则对每个节点执行 `ACL SETUSER` + `CONFIG REWRITE`。

### 6.2 批量

确认业务允许回收 `default` 的管理命令后，写脚本调用 `POST /manage/app/setAppAcl.json`，参数 `appId`。批量执行前先挑一个应用试跑，并观察 1～2 天。

### 6.3 Redis 6.0 以下 / 版本升级

- 6.0 以下实例不需要处理，行为不变。
- 6.0 以下升级到 6.0 及以上时，升级流程完成后会自动设置 ACL；失败时升级页面提示重试，版本信息已经落库，不需要重新升级。

## 7. 修改规则

登录后台“系统配置”页（`/manage/config/init`），修改下面两项并保存，保存后会立即重载。

- `cachecloud.redis.acl.common.rule`：所有版本通用。
- `cachecloud.redis.acl.special.rule`：按 `主版本.次版本` 追加/移除规则。

规则是 JSON，每个用户对应一个数组，数组元素就是 `ACL SETUSER` 的参数，按顺序生效。`%s` 会在设置时替换成对应用户的密码。

### 7.1 限制 default（SQL 脚本的默认值，节选）

```json
{
  "default":    ["-flushdb", "-flushall", "-save", "-bgsave", "-config", "+config|get", "-acl", "-client", "+client|id", "..."],
  "cachecloud": ["on", ">%s", "~*", "+@all"],
  "readonly":   ["on", ">%s", "allkeys", "-@all", "+@read"]
}
```

### 7.2 放开 default（兼容旧行为）

```json
{
  "default":    ["allchannels", "allkeys", "allcommands"],
  "cachecloud": ["on", ">%s", "~*", "allchannels", "+@all"],
  "readonly":   ["on", ">%s", "allkeys", "-@all", "+@read"]
}
```

注意：`allchannels` 是 7.0+ 的写法，6.x 上需要改用 `~*` 或省略通道路由。

### 7.3 按版本追加

```json
{
  "6.2": {
    "default":    { "include": ["-failover"], "exclude": [] },
    "cachecloud": { "include": [],            "exclude": [] },
    "readonly":   { "include": [],            "exclude": [] }
  }
}
```

比如给 7.0 的 `default` 放开 `client kill`，在 `"7.0"` 下 `default.include` 里加 `"+client|kill"`。

### 7.4 生效范围

**修改只对之后设置 ACL 的实例生效，不会改动已经设置过 ACL 的实例。** 已部署实例要改权限，用 `cachecloud` 用户登录每个节点手动执行：

```
ACL SETUSER default <新规则...>
CONFIG REWRITE
```

注意：

- 不要带 `resetpass` / `nopass`，否则会清掉现有密码；
- 规则按顺序生效，`-client` 后面要跟 `+client|xxx`；
- 主从和集群的每个节点都要执行。

## 8. 已知问题与风险

### 8.1 ⚠️ 修改应用密码后，ACL 用户密码不同步

- 现象：6.0+ 应用修改密码时，代码只更新了 `requirepass` / `masterauth`（`default` 用户），**没有更新 Redis 上 `cachecloud` 和 `readonly` 用户的密码**。
- 影响：管理员/只读密码由 `pkey` 派生。`pkey` 变化后，CacheCloud 会用新密码连接，而 Redis 里仍是旧密码：
  - `getAdminJedis` 认证失败，回退到 `default`；如果 `default` 已被限制，管理操作会报 `NOPERM`；
  - Sentinel 的 `auth-pass` 被更新为新管理员密码，导致 Sentinel 认证失败、监控和切换异常；
  - 如果 `default` 也被限制，“设置 ACL”按钮同样修不回来（默认用户和管理员用户都认证不了）。
- 建议：**发布前修复**。在修改密码的流程里，用当前管理员连接追加：

  ```
  ACL SETUSER cachecloud ><新的管理员密码>
  ACL SETUSER readonly  ><新的只读密码>
  ```

- 临时规避：在 ACL 启用之前完成密码变更；或变更后由管理员用旧管理员密码登录每个节点手动同步，再 `CONFIG REWRITE`。

### 8.2 默认规则双源不一致

数据库中的 common 规则与代码内置常量内容不同（见第 3 节）。建议发布前二选一，并删除另一处，避免后续改了一处却被另一处覆盖。

### 8.3 规则的新版本语法

`allchannels`、`&*`、`+client|no-evict`、`+client|no-touch`、`+client|setinfo` 等写法在低版本不支持，可能让 `ACL SETUSER` 整体失败。见 3.3。

### 8.4 “设置 ACL”的幂等判断只检查用户是否存在

`isAclSet` 只检查每个在线节点上是否存在 `default` / `cachecloud` / `readonly` 三个用户，并且管理员能认证，**不校验规则内容和密码**。

因此：

- 改了规则后点击“设置 ACL”会提示“已设置过”并跳过；
- 只想刷新密码时按钮也不一定生效。

需要刷新时请手动执行 `ACL SETUSER`，或先 `ACL DELUSER cachecloud readonly` 再点按钮（会影响正在使用这两个用户的客户端）。

### 8.5 special 规则的 include/exclude 可能修改内置规则

当 common 规则为空、回退到 `AclRuleConstant` 时，`include` / `exclude` 会直接修改该类的静态列表，可能跨应用累积。

- 规避：始终把 `cachecloud.redis.acl.common.rule` 配置成合法 JSON，不要留空。
- 长期：应改为先复制再修改。

### 8.6 空值与缺失值的行为不同

- key 不存在 → 使用代码内置默认（放开 `default`）；
- key 存在但值为空 → 解析失败，落到 `AclRuleConstant`（限制 `default`）。

配置时不要留空；要恢复默认请删除 key 或显式写入完整 JSON。

### 8.7 7.2 没有内置 special 规则

SQL 脚本覆盖 6.0 / 6.2 / 7.0，代码内置覆盖 6.2 / 7.0 / 7.4 / 8.0 / 8.2 / 8.4。**7.2 两边都没有特例。**

如果需要按版本调整 7.2 的规则，必须在 `cachecloud.redis.acl.special.rule` 里手动加 `"7.2"`。

另外，版本号取自 `system_resource.name`，格式必须是 `redis-x.y.z`；格式不符时取不到版本，special 规则不会生效。

### 8.8 Jedis 版本

本次发布将 Jedis 从 3.7.0 升级到官方 7.5.3，ACL 复制改用 `aclGetUser` 的类型化结果（`AccessControlUser.getKeysList()` / `getChannelsList()` 等），不再手工解析 `ACL GETUSER` 原始应答。

Jedis 4 起部分 API 有变化，升级后需要关注：

- `Tuple`、`ScanResult`、`Slowlog`、`AccessControlUser` 移到 `redis.clients.jedis.resps`；
- `ScanParams`、`DebugParams` 移到 `redis.clients.jedis.params`；
- `DebugParams` 已在 Jedis 5 移除，`PipelineUtil.debug` 一并删除；
- `configGet` 返回 `Map<String, String>`，不再返回 `List<String>`；
- `zrangeWithScores` 返回 `List<Tuple>`，不再返回 `Set<Tuple>`；
- `Jedis.getClient()` 返回 `Connection`，不再提供 `getHost()` / `getPort()` / `setConnectionTimeout()`，host/port 由 `JedisUtil.getHost/getPort` 从 `jedis.toString()` 解析（依赖 Jedis 的 toString 格式，升级 Jedis 时需回归 `migrate`、重分片和日志）;
- 连接超时通过 `new Jedis(host, port, connectionTimeout)` 指定，读超时通过 `getClient().setSoTimeout()` 指定。

### 8.9 只读用户的命令范围

`readonly` 是 `-@all +@read`。`ping`、`select`、`info` 等不属于 `@read`，如果客户端连接时会发送这些命令，需要按需在 special 规则里追加，例如 `"+ping"`、`"+select"`。

### 8.10 主从复制仍使用 default 用户

部署时写入的是 `requirepass` 和 `masterauth`（应用密码），没有设置 `masteruser`，所以从节点以 `default` 用户认证。

`default` 用户必须保持 `on` 且有密码，否则主从复制会中断。不要手动执行 `ACL SETUSER default off` 或 `nopass`。

## 9. 回滚

### 9.1 回滚顺序

1. 先评估：已设置 ACL 的实例上，`default` 是否被限制、业务是否已依赖 `cachecloud` / `readonly`。
2. 回滚 CacheCloud 代码。
3. 恢复 Redis 侧 ACL（见 9.2）。
4. 恢复 Sentinel 的 `auth-user` / `auth-pass`（旧代码只认 `auth-pass` + `default`）。

> 只回滚代码、不恢复 Redis 是有问题的：旧代码用 `default` 用户执行管理命令，而 `default` 可能已经被限制，会报 `NOPERM`。

### 9.2 恢复 Redis 侧

在每个节点执行（保留现有密码）：

```
ACL SETUSER default on '~*' '&*' '+@all'
ACL DELUSER cachecloud readonly
CONFIG REWRITE
```

如果实例是 6.x，去掉 `'&*'`。执行前确认 `default` 的密码没有被改动过。

### 9.3 降级 Redis 版本

从 6.0 及以上降级到 6.0 以下时，ACL 用户不存在，回退到 `requirepass` 行为；不需要额外清理，但要确认 CacheCloud 侧的应用版本信息也已回退。

## 10. 附录

### 10.1 数据库脚本

见 `cachecloud-web/sql/update-system-config-20230628.sql`，主要内容：

```sql
ALTER TABLE system_config MODIFY COLUMN config_value varchar(2048) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '配置value';

INSERT INTO system_config (config_key, config_value, info, status, order_id)
VALUES ('cachecloud.redis.acl.common.rule', '{"default":[...],"cachecloud":[...],"readonly":[...]}', 'redis通用 acl 用户rule配置', 1, 42);

INSERT INTO system_config (config_key, config_value, info, status, order_id)
VALUES ('cachecloud.redis.acl.special.rule', '{"6.0":{...},"6.2":{...},"7.0":{...}}', '各redis版本 acl 用户rule特殊配置', 1, 43);
```

### 10.2 相关代码位置

| 内容 | 位置 |
|---|---|
| 用户与规则合并逻辑 | `constant/AclUserEnum.java` |
| 内置规则常量 | `constant/AclRuleConstant.java`、`util/ConstUtils.java` |
| 密码派生 | `redis/util/AuthUtil.java` |
| 设置/复制/校验 ACL | `redis/impl/RedisDeployCenterImpl.java` |
| 管理员连接与回退 | `redis/impl/RedisCenterImpl.java`（`getAdminJedis`） |
| 后台入口 | `POST /manage/app/setAppAcl.json`、`POST /manage/redis/upgrade/acl/set` |
| 系统配置页 | `/manage/config/init` |

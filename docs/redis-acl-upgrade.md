# Redis ACL 升级说明

本版本新增对 Redis ACL 的支持。新部署的 Redis 6.0 及以上实例会回收 `default` 用户的部分管理命令权限，并自动创建管理员和只读两个用户。

## 1. 升级步骤

1. 修改 `AuthUtil.java` 里管理员和只读用户的默认前缀串（见下方说明），再继续后面的步骤。
2. 在 CacheCloud 的数据库里执行 `cachecloud-web/sql/update-system-config-20230628.sql`。脚本做三件事：
   - 把 `system_config.config_value` 加长到 `varchar(2048)`，否则 ACL 规则放不下。
   - 插入 `cachecloud.redis.acl.common.rule`，各用户的通用规则。
   - 插入 `cachecloud.redis.acl.special.rule`，各 Redis 版本的特殊规则。
   不执行这个脚本也能运行：配置项不存在时，代码会使用内置的默认规则（和第 3 节一致，只回收 `default` 的部分命令）。但不执行就没法在后台修改规则。
3. 重新打包并部署 CacheCloud。系统配置在启动时加载。之后在管理后台的“系统配置”页面修改并保存，也会立即重新加载。

## 2. 默认用户

只有 Redis 6.0 及以上版本会设置 ACL。6.0 以下版本不受影响，行为和以前一致。

| 用户名 | 用途 | 密码 | 默认权限 |
|---|---|---|---|
| `default` | 业务应用连接 | 应用原有密码，不变 | 回收部分管理命令，见第 3 节 |
| `cachecloud` | CacheCloud 内部管理 | 由应用 `pkey` 和管理员前缀串计算 | `+@all`，所有 key，所有命令 |
| `readonly` | 只读查询 | 由应用 `pkey` 和只读前缀串计算 | `+@read`，其余命令全部禁止 |

应用详情页会展示 `readonly` 的用户名和密码。管理员还能看到 `cachecloud` 的密码。应用运维页的“acl用户密码”表格里有三个用户的密码。

### 修改默认前缀串

管理员和只读用户的密码由前缀串和应用的 `pkey` 计算得出。前缀串定义在 `cachecloud-web/src/main/java/com/sohu/cache/redis/util/AuthUtil.java` 的 `ADMIN_SECRET_KEY` 和 `READONLY_SECRET_KEY`。仓库里的默认值是公开的，建议在部署第一个应用之前改成自己的字符串。

部署应用之后不要再改。Redis 实例里保存的是创建时的密码，改了前缀串后，已部署应用的管理员和只读用户会认证失败，目前没有批量重置密码的功能。

## 3. 默认权限

### `default` 用户被回收的命令

| 类别 | 命令 |
|---|---|
| 数据清空 | `flushdb`、`flushall` |
| 持久化 | `save`、`bgsave`、`bgrewriteaof` |
| 危险操作 | `shutdown`、`monitor`、`debug`、`slaveof`、`module`、`acl` |
| 配置 | `config`（保留 `config get`） |
| 客户端 | `client`（保留 `id`、`info`、`list`、`getname`、`setname`、`pause`、`unpause`、`reply`、`tracking`、`trackinginfo`、`caching`、`getredir`、`no-evict`、`no-touch`、`setinfo`、`unblock`） |
| 脚本 | `script`（保留 `script exists`、`script kill`、`script load`） |

6.2 的 `default` 用户额外回收 `failover`。其他命令保持原样，业务读写不受影响。

### 规则的存储格式

规则存放在 `system_config` 表，是 JSON。每个用户对应一个数组，元素就是 `ACL SETUSER` 的规则。`%s` 会在设置时替换成该用户的密码。

```json
{
  "default":    ["-flushdb", "-flushall", "..."],
  "cachecloud": ["on", ">%s", "~*", "+@all"],
  "readonly":   ["on", ">%s", "allkeys", "-@all", "+@read"]
}
```

## 4. 如何修改权限

登录管理后台，进入“系统配置”页，修改下面两个配置项并保存。

- `cachecloud.redis.acl.common.rule`：所有版本通用的规则。
- `cachecloud.redis.acl.special.rule`：按 `主版本.次版本` 区分的补充规则，每个用户都有 `include`（追加）和 `exclude`（移除）两个列表。

```json
{
  "6.2": {
    "default":    { "include": ["-failover"], "exclude": [] },
    "cachecloud": { "include": ["&*"],        "exclude": [] },
    "readonly":   { "include": [],            "exclude": [] }
  }
}
```

比如要给 7.0 的 `default` 用户放开 `client kill`，在 `"7.0"` 下 `default.include` 里加 `"+client|kill"`。

**修改只对之后设置 ACL 的实例生效，不会改动已经设置过 ACL 的实例。** 应用运维页的“设置acl”按钮会先检查实例上是否已有三个预置用户，已有就跳过。已部署的实例要改权限，请用 `cachecloud` 用户登录实例，手动执行：

```
ACL SETUSER default <新规则...>
CONFIG REWRITE
```

主从和集群的每个节点都要执行，`CONFIG REWRITE` 用来把变更持久化到配置文件。

## 5. CacheCloud 内部连接 Redis 的用户变化

| 场景 | 以前 | 现在 |
|---|---|---|
| 管理操作，如 `config set`、`bgsave`、`shutdown`、`cluster` 相关命令（`getAdminJedis`） | `default` 用户 + 应用密码 | Redis 6.0+：`cachecloud` 用户 + 管理员密码。认证失败时回退到 `default` 用户 |
| 普通读写和探活（`getJedis`） | `default` 用户 + 应用密码 | 不变 |
| 通过 shell 执行 `redis-cli` 的管理命令 | `-a <应用密码>` | Redis 6.0+：`--user cachecloud -a <管理员密码>` |
| 修改应用密码 | 修改 `default` 密码 | Redis 6.0+：用管理员用户修改，Sentinel 的 `auth-user` 用 `cachecloud` |

回退到 `default` 用户这一条，让没有设置过 ACL 的旧实例继续可用。此时 `getAdminJedis` 因为实例上没有 `cachecloud` 用户而认证失败，这属于预期情况，不当作异常处理。

### 已存在的 6.0+ 实例怎么办

已存在的实例不会自动变更，继续按旧方式使用 `default` 用户。要迁移，可以二选一：

- 逐个应用：在“应用运维”页点“设置acl”。
- 批量：确认业务允许回收 `default` 的管理命令后，写脚本调用该接口（`POST /manage/app/setAppAcl.json`，参数 `appId`），给存量实例统一回收权限并添加两个新用户。批量执行前先挑一个应用试跑。

回收 `default` 的管理命令前，请先确认业务代码没有使用 `flushall`、`config set`、`client kill`、`monitor` 等命令。

Redis 从 6.0 以下升级到 6.0 及以上时，升级流程完成后会自动设置 ACL。设置失败时升级页面会提示重试，版本信息已经更新。

## 6. 不使用 ACL 限制的配置

只要 Redis 版本是 6.0 以上，系统就会创建上述三个用户。如果不想回收 `default` 的权限，把 `cachecloud.redis.acl.common.rule` 改成：

```json
{
  "default":    ["allchannels", "allkeys", "allcommands"],
  "cachecloud": ["on", ">%s", "~*", "allchannels", "+@all"],
  "readonly":   ["on", ">%s", "allkeys", "-@all", "+@read"]
}
```

效果：

- `default` 用户保持全部权限，行为和升级前一致。
- `cachecloud` 用户保持全部权限。
- `readonly` 用户仍然是只读。

这个配置要在**部署应用之前**改好。已经设置过 ACL 的实例不会被改变。

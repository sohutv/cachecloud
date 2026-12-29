# CacheCloud 部署安全说明

仓库里的默认账号、密码和密钥都是公开的，默认配置只适合本机开发。部署到线上前，请逐项完成本文的修改。

## 1. 禁止用 `local` 环境部署

**`local` 环境下不需要登录，任何能访问服务端口的人都是超级管理员。禁止用于线上环境、公网环境和多人可访问的测试环境。**

`application.yml` 里的默认环境就是 `local`，启动时必须显式指定其他环境：

```bash
# 正确：-D 参数写在 -jar 前面
nohup java -Dspring.profiles.active=online -jar cachecloud-web.war &

# 错误：写在 war 包后面不会生效，仍然是 local 环境
java -jar cachecloud-web.war -Dspring.profiles.active=online
```

启动后检查两项：

- 启动日志里是 `The following profiles are active: online`。
- 用浏览器无痕窗口访问 `/manage/app/auditList`，应跳转到登录页。

## 2. 需要改源码后重新打包的项

这些值目前写死在源码里，改配置文件和后台页面都无效。

| 项 | 位置 | 默认值的风险 | 如何修改 |
|---|---|---|---|
| 登录 Cookie 密钥 | `ConstUtils.DEFAULT_USER_LOGIN_ENCRY_KEY` | 可以伪造任意用户（含管理员）的登录状态 | 换成自己的 16 位随机字符串（字母和数字）。多节点必须一致，修改后所有用户重新登录 |
| 密码校验开关 | `EnvCustomUtil.pwdswitch`（`cachecloud-custom` 模块） | 默认 `false`，知道用户名就能用**任意密码登录**该账号（含其他管理员，超级管理员账号除外） | 改为 `true`，影响见 2.1；或在 `DefaultLoginComponent.passportCheck` 中接入公司的登录系统 |
| 应用 Redis 密码前缀 | `AuthUtil.SECRET_KEY` | 可以按应用推算出 Redis 密码 | 换成自己的字符串，见 2.2 |
| ACL 管理员、只读用户前缀 | `AuthUtil.ADMIN_SECRET_KEY`、`AuthUtil.READONLY_SECRET_KEY` | 同上 | 见 2.2 和 [Redis ACL 升级说明](redis-acl-upgrade.md) |
| 应用密钥盐值 | `ConstUtils.DEFAULT_APP_SECRET_BASE_KEY` | 可以推算出应用密钥 | 换成自己的字符串 |

生成随机字符串可以用 `openssl rand -hex 8`（16 位）。改过密钥的源码不要提交到公开仓库。

### 2.1 打开密码校验前要注意

- 没有设置过密码的账号会无法登录。用超级管理员登录后，在用户管理里逐个设置。
- 后台添加的用户带有公开的默认密码，需要一并修改。
- 使用自定义登录实现时，收到的密码是 MD5 值。
- 默认实现会请求本机的 `http://<本机IP>:<server.port>/manage/loginCheck`。应用自身启用了 HTTPS 或配置了 context-path 时，需要相应调整。

### 2.2 Redis 密码前缀只能在部署第一个应用前修改

Redis 实例里保存的是创建时的密码。部署应用后再改前缀，已部署应用会认证失败。已经有应用的环境不要直接修改。

## 3. 需要在后台修改的项

用超级管理员登录，进入“系统配置”页修改。多节点部署时，修改后重启所有节点。

| 配置项 | 初始值 | 要求 |
|---|---|---|
| `cachecloud.admin.user.password` | `admin` | **首次登录后立即修改**，使用强密码 |
| `cachecloud.superAdmin` | `admin,xx,yy` | 删掉占位账号 `xx`、`yy`，只保留实际的管理员 |
| `cachecloud.machine.ssh.password` | `cachecloud-open` | 改成强密码，并与 Redis 机器上的账号一致 |
| `cachecloud.machine.ssh.name` | `cachecloud-open` | 建议改掉默认用户名 |
| `cachecloud.ssh.auth.type` | `1`（密码） | 建议改用公钥认证，私钥文件只允许运行 CacheCloud 的用户读取 |

## 4. 需要在配置文件里修改的项

文件是 `application-<环境>.yml`。仓库里的示例账号密码不要直接使用。

| 配置项 | 要求 |
|---|---|
| `cachecloud.primary.username` / `password` | 独立的数据库账号和强密码，只授予 CacheCloud 库的权限 |
| `cachecloud.redis.main.password` | 默认为空。给 CacheCloud 自用的 Redis 设置密码 |
| `cachecloud.api.operation.enabled` | 保持 `false` |
| `cachecloud.api.automation.enabled` | 保持 `false` |

两个 API 开关打开后会暴露 `/operation` 和 `/api/automation`。它们不校验登录，只校验写死在源码里的固定 token，能增删机器、添加用户和部署应用。确实需要时，必须在网关上限制来源 IP。

## 5. 网络隔离

**不要把 CacheCloud 直接暴露到公网。** 修改完上述配置后仍有下面这些风险，需要靠网络策略控制：

| 对象 | 现状 | 要求 |
|---|---|---|
| 管理端口 `8888` | 无认证，健康检查返回详细信息 | 只允许监控系统访问 |
| `/cache/client/**`、`/cachecloud/client/**` | 客户端上报和接入接口，无认证 | 只允许内网应用访问 |
| `/manage/loginCheck` | 校验账号密码，无次数限制 | 在反向代理上禁止外部访问（本机自调用不经过代理） |
| 登录 Cookie | 只加密，不做防篡改校验；没有 `HttpOnly` 和 `Secure` 属性 | 通过 HTTPS 反向代理访问，并限制访问来源 |
| Redis 机器、MySQL | 部署账号权限较高 | 不分配公网 IP，端口只对需要的机器开放 |

## 6. 上线检查清单

- [ ] 启动命令指定了非 `local` 环境，日志已确认
- [ ] 更换了 Cookie 密钥
- [ ] 打开了密码校验或接入了公司登录，用错误密码登录会失败
- [ ] 部署第一个应用前更换了 Redis 密码前缀和应用密钥盐值
- [ ] 修改了超级管理员密码、超级管理员组、机器 SSH 账号
- [ ] 修改了数据库和 Redis 密码
- [ ] 两个对外 API 保持关闭
- [ ] 公网无法访问服务端口和 `8888` 端口

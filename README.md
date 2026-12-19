# IM-Service

基于 Spring Boot 的即时通讯后端。支持账号登录、单聊、群聊、消息收发与已读、消息编辑和撤回，以及同一账号的多端草稿同步。接口由 HTTP 和 WebSocket 提供。

## 本地运行

需要 JDK 21 或更高版本、MySQL 8 和 Redis。Redis 用于实时消息的会话内序号分配。

在 MySQL 中创建空库，例如 `im_service`，并用应用账号导入 [建表脚本](db/schema.sql)。脚本只建表，不添加示例账号或业务数据。已有库的结构升级需要单独执行迁移。

在仓库目录下，用 PowerShell 设置当前会话的配置并启动服务。

```powershell
$env:IM_DB_URL = 'jdbc:mysql://127.0.0.1:3306/im_service'
$env:IM_DB_USERNAME = Read-Host 'MySQL 用户名'
$env:IM_DB_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'MySQL 密码' -AsSecureString)).Password
$env:JWT_SECRET = [Net.NetworkCredential]::new('', (Read-Host 'JWT 签名密钥' -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

`JWT_SECRET` 请使用高熵随机值，例如将至少 32 个随机字节编码成 Base64 后放入密钥存储。部署时使用同一持久密钥，重启后已签发令牌才能继续使用。Redis 默认使用 `localhost:6379`，可用 `SPRING_DATA_REDIS_HOST` 和 `SPRING_DATA_REDIS_PORT` 覆盖。

## 接口与草稿同步

- 接口文档位于 `http://localhost:8080/api/v1/doc.html`。
- 先调用 `POST /api/v1/auth/register` 和 `POST /api/v1/auth/login`。认证接口之外的业务请求使用 `Authorization: Bearer <accessToken>`。
- WebSocket 地址为 `ws://localhost:8080/api/v1/ws?token=<accessToken>`。部署时请使用 WSS，并避免记录带令牌的查询字符串。
- 草稿可通过 `GET` 和 `POST /api/v1/conversations/{conversationId}/draft` 读取和保存，也可通过 WebSocket `DRAFT_SYNC` 帧保存。保存后，同一账号的连接会收到包含 `conversationId`、`content` 和 `updatedAt` 的 `DRAFT_SYNC` 通知。

## 验证

```powershell
.\mvnw.cmd verify
```

Maven 测试覆盖应用上下文加载和草稿同步服务行为。运行测试不需要提供本机数据库密码或 JWT 密钥。

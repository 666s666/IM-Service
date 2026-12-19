# IM-Service

基于 Spring Boot 的即时通讯后端。支持账号登录、单聊、群聊、消息收发与已读、消息编辑和撤回，以及同一账号的多端草稿同步。接口由 HTTP 和 WebSocket 提供。

| 功能 | 入口 |
| --- | --- |
| 注册、登录、会话与消息 | [HTTP 控制器](src/main/java/com/yes/imservice/controller/) |
| 实时消息与多端草稿同步 | [WebSocket 处理器](src/main/java/com/yes/imservice/websocket/ImWebSocketHandler.java) |
| 会话、成员、消息和草稿数据 | [MySQL 表结构](db/schema.sql) |

## 本地运行

需要 JDK 21 或更高版本、MySQL 8 和 Redis。Redis 用于实时消息的会话内序号分配。

### 初始化 MySQL

从仓库根目录打开 MySQL 命令行，创建空库并导入 [建表脚本](db/schema.sql)。部署时，请给服务使用单独的 MySQL 应用账号，并授予它访问该库的权限。

```sql
CREATE DATABASE IF NOT EXISTS im_service CHARACTER SET utf8mb4;
USE im_service;
SOURCE db/schema.sql;
```

脚本只建表，不添加示例账号或业务数据。已有库的结构升级需要单独执行迁移。

### 启动服务

在仓库目录下，用 PowerShell 7 设置当前会话的配置并启动服务。

```powershell
$env:IM_DB_URL = 'jdbc:mysql://127.0.0.1:3306/im_service'
$env:IM_DB_USERNAME = Read-Host 'MySQL 用户名'
$env:IM_DB_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'MySQL 密码' -AsSecureString)).Password
$env:JWT_SECRET = [Net.NetworkCredential]::new('', (Read-Host 'JWT 签名密钥' -AsSecureString)).Password
.\mvnw.cmd spring-boot:run
```

`JWT_SECRET` 请使用高熵随机值，例如将至少 32 个随机字节编码成 Base64 后放入密钥存储。部署时使用同一持久密钥，重启后已签发令牌才能继续使用。Redis 默认使用 `localhost:6379`，可用 `SPRING_DATA_REDIS_HOST` 和 `SPRING_DATA_REDIS_PORT` 覆盖。

服务启动后，可打开 [本地接口文档](http://localhost:8080/api/v1/doc.html)。

## 快速验证

### 注册和登录

在单独的 PowerShell 7 窗口运行以下命令。用户名须为 4–32 位字母、数字或下划线，密码须为 6–32 个字符。准备两个不同的账号，并记下对方注册时返回的 `userId`。

```powershell
$api = 'http://localhost:8080/api/v1'
$jsonType = 'application/json; charset=utf-8'
$account = @{
    username = Read-Host '新用户名'
    password = [Net.NetworkCredential]::new('', (Read-Host '账号密码' -AsSecureString)).Password
} | ConvertTo-Json -Compress

$registration = Invoke-RestMethod "$api/auth/register" -Method Post -ContentType $jsonType -Body $account
if ($registration.code -ne 0) { throw $registration.message }
$registration.data.userId

$login = Invoke-RestMethod "$api/auth/login" -Method Post -ContentType $jsonType -Body $account
if ($login.code -ne 0) { throw $login.message }
$headers = @{ Authorization = "Bearer $($login.data.accessToken)" }
Invoke-RestMethod "$api/users/me" -Headers $headers
```

### 创建单聊和保存草稿

在已登录的窗口继续运行，输入另一账号的 `userId`。最后一条请求应返回刚保存的草稿。

```powershell
$peerId = [long](Read-Host '对方 userId')
$session = Invoke-RestMethod "$api/conversations/single" -Method Post -Headers $headers `
    -ContentType $jsonType -Body (@{ peerUserId = $peerId } | ConvertTo-Json -Compress)
if ($session.code -ne 0) { throw $session.message }

$conversationId = $session.data.conversationId
$draftUrl = "$api/conversations/$conversationId/draft"
$saved = Invoke-RestMethod $draftUrl -Method Post -Headers $headers `
    -ContentType $jsonType -Body (@{ content = '本地验证草稿' } | ConvertTo-Json -Compress)
if ($saved.code -ne 0) { throw $saved.message }
Invoke-RestMethod $draftUrl -Headers $headers
```

### 验证 WebSocket 多端同步

用同一账号的令牌建立两个 WebSocket 连接，地址为 `ws://localhost:8080/api/v1/ws?token=<accessToken>`。连接成功会收到 `READY` 帧。执行上面的 HTTP 草稿保存，两个连接均应收到 `DRAFT_SYNC`。也可以从其中一个连接发送下面的帧，将 `42` 换成实际的会话 ID。

```json
{"type":"DRAFT_SYNC","data":{"conversationId":42,"content":"多端同步草稿"}}
```

服务端同步帧包含 `conversationId`、`content` 和 `updatedAt`。草稿只同步给同一账号的连接。部署时请使用 WSS，并避免记录带令牌的查询字符串。

## 运行测试

```powershell
.\mvnw.cmd verify
```

Maven 测试覆盖应用上下文加载和草稿同步服务行为。运行测试不需要提供本机数据库密码或 JWT 密钥。

在 macOS 或 Linux 上，可用 `sh ./mvnw verify` 执行同一组 Maven 检查。

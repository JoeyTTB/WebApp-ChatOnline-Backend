# 即时通讯聊天应用后端

一个基于 Spring Boot 3 的即时通讯聊天应用后端系统，支持单聊、群聊、好友管理、文件传输等功能。

## 技术栈

- **框架**: Spring Boot 3.4.1
- **Java**: JDK 17
- **数据库**: MySQL 8.0+
- **缓存**: Redis 6.0+
- **ORM**: MyBatis Plus 3.5.10.1
- **认证**: JWT (jjwt 0.11.5)
- **实时通信**: WebSocket + STOMP
- **对象存储**: MinIO 8.5.7
- **工具库**: Hutool 5.8.23, Lombok 1.18.36

## 核心功能

### 已实现功能

- ✅ 用户认证（注册、登录、登出）
- ✅ 用户信息管理（查询、更新、搜索）
- ✅ 好友管理（添加、删除、备注、申请处理）
- ✅ 群组管理（创建、解散、成员管理）
- ✅ 实时消息（单聊、群聊、消息历史）
- ✅ 文件上传下载（头像、图片、文件）
- ✅ 会话管理（会话列表、未读消息）
- ✅ WebSocket 实时通信

### 功能特性

- JWT Token 无状态认证
- BCrypt 密码加密
- Redis 缓存支持
- 全局异常处理
- 统一响应格式
- 参数自动校验
- CORS 跨域支持
- MyBatis Plus 分页
- 逻辑删除
- 自动填充时间字段

## 项目结构

```
src/main/java/com/chat/
├── common/                 # 公共类
│   └── Result.java        # 统一响应结果
├── config/                # 配置类
│   ├── WebConfig.java     # Web配置（CORS、拦截器）
│   ├── WebSocketConfig.java  # WebSocket配置
│   ├── RedisConfig.java   # Redis配置
│   ├── MinioConfig.java   # MinIO配置
│   └── MybatisPlusConfig.java  # MyBatis Plus配置
├── controller/            # 控制器层
│   ├── AuthController.java      # 认证接口
│   ├── UserController.java      # 用户接口
│   ├── FriendController.java    # 好友接口
│   ├── GroupController.java     # 群组接口
│   ├── MessageController.java   # 消息接口
│   ├── ConversationController.java  # 会话接口
│   └── FileController.java      # 文件接口
├── dto/                   # 数据传输对象
│   ├── request/          # 请求DTO
│   └── response/         # 响应DTO
├── entity/               # 实体类
│   ├── User.java         # 用户
│   ├── Friend.java       # 好友关系
│   ├── FriendRequest.java  # 好友申请
│   ├── Group.java        # 群组
│   ├── GroupMember.java  # 群成员
│   ├── Message.java      # 消息
│   ├── Conversation.java # 会话
│   └── File.java         # 文件
├── exception/            # 异常处理
│   ├── BusinessException.java  # 业务异常
│   └── GlobalExceptionHandler.java  # 全局异常处理器
├── filter/               # 过滤器
│   └── SimpleCorsFilter.java  # CORS过滤器
├── interceptor/          # 拦截器
│   └── JwtInterceptor.java  # JWT拦截器
├── mapper/               # 数据访问层
├── service/              # 服务层
│   └── impl/            # 服务实现
├── util/                 # 工具类
│   ├── JwtUtil.java     # JWT工具
│   └── MinioUtil.java   # MinIO工具
└── ChatApplication.java  # 启动类
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- MinIO (可选，用于文件存储)

### 安装步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd chat
```

2. **创建数据库**
```sql
CREATE DATABASE IF NOT EXISTS chat_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;
```

3. **配置文件**

编辑 `src/main/resources/application.yml`，修改以下配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/chat_db
    username: root
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password

minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
```

4. **启动 Redis**
```bash
redis-server
```

5. **启动 MinIO (可选)**
```bash
# Docker方式
docker run -p 9000:9000 -p 9001:9001 \
  -e "MINIO_ROOT_USER=minioadmin" \
  -e "MINIO_ROOT_PASSWORD=minioadmin" \
  minio/minio server /data --console-address ":9001"
```

6. **运行项目**
```bash
mvn spring-boot:run
```

或在 IDE 中直接运行 `ChatApplication.java`

7. **访问应用**
- API 基础路径: http://localhost:8080/api
- WebSocket 端点: ws://localhost:8080/api/ws

## API 文档

### 认证接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /auth/register | 用户注册 | 否 |
| POST | /auth/login | 用户登录 | 否 |
| POST | /auth/logout | 用户登出 | 是 |

### 用户接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /user/info | 获取当前用户信息 | 是 |
| PUT | /user/info | 更新用户信息 | 是 |
| PUT | /user/password | 修改密码 | 是 |
| GET | /user/search | 搜索用户 | 是 |

### 好友接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /friend/list | 获取好友列表 | 是 |
| POST | /friend/request | 发送好友申请 | 是 |
| GET | /friend/request/list | 获取好友申请列表 | 是 |
| PUT | /friend/request/{id} | 处理好友申请 | 是 |
| DELETE | /friend/{id} | 删除好友 | 是 |
| PUT | /friend/{id}/remark | 设置好友备注 | 是 |

### 群组接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /group | 创建群组 | 是 |
| GET | /group/list | 获取群组列表 | 是 |
| GET | /group/{id} | 获取群组详情 | 是 |
| PUT | /group/{id} | 更新群组信息 | 是 |
| DELETE | /group/{id} | 解散群组 | 是 |
| GET | /group/{id}/members | 获取群成员列表 | 是 |
| POST | /group/{id}/members | 邀请成员 | 是 |
| DELETE | /group/{id}/members/{userId} | 移除成员 | 是 |
| DELETE | /group/{id}/quit | 退出群组 | 是 |

### 消息接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /conversation/list | 获取会话列表 | 是 |
| GET | /message/history | 获取聊天记录 | 是 |
| PUT | /message/{id}/recall | 撤回消息 | 是 |
| DELETE | /message/{id} | 删除消息 | 是 |
| PUT | /message/read | 标记消息已读 | 是 |

### 文件接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /file/upload | 上传文件 | 是 |
| GET | /file/download/{id} | 下载文件 | 是 |

详细的接口文档请参考 [接口开发文档.md](./接口开发文档.md)

## WebSocket 使用

### 连接

```javascript
const socket = new SockJS('http://localhost:8080/api/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({
  'Authorization': 'Bearer ' + token
}, function(frame) {
  console.log('Connected: ' + frame);
  
  // 订阅个人消息
  stompClient.subscribe('/user/queue/messages', function(message) {
    console.log('Received: ' + message.body);
  });
});
```

### 发送消息

```javascript
stompClient.send('/app/chat.send', {}, JSON.stringify({
  targetId: 123,
  chatType: 'private',
  messageType: 'text',
  content: 'Hello!'
}));
```

## 数据库设计

### 核心表

- `user` - 用户表
- `friend` - 好友关系表
- `friend_request` - 好友申请表
- `group` - 群组表
- `group_member` - 群成员表
- `message` - 消息表
- `conversation` - 会话表
- `file` - 文件表

详细的数据库设计请参考 [数据库和实体类创建报告.md](./数据库和实体类创建报告.md)

## 配置说明

### JWT 配置

```yaml
jwt:
  secret: your-secret-key  # 生产环境请使用更安全的密钥
  expiration: 604800000    # Token过期时间（毫秒）
```

### 文件上传配置

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB      # 单个文件最大大小
      max-request-size: 100MB  # 请求最大大小
```

### MinIO 配置

```yaml
minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: chat-files
  avatar-folder: avatars/
  image-folder: images/
```

## 开发指南

### 添加新接口

1. 在 `dto/request` 创建请求 DTO
2. 在 `dto/response` 创建响应 DTO
3. 在 `service` 定义服务接口
4. 在 `service/impl` 实现服务
5. 在 `controller` 创建控制器

### 统一响应格式

```java
// 成功响应
return Result.success(data);

// 失败响应
return Result.error("错误信息");

// 自定义状态码
return Result.error(401, "未授权");
```

### 异常处理

```java
// 抛出业务异常
throw new BusinessException("用户不存在");

// 自定义状态码
throw new BusinessException(404, "资源未找到");
```

### 获取当前用户

```java
@GetMapping("/info")
public Result<UserInfoResponse> getUserInfo(HttpServletRequest request) {
    Long userId = (Long) request.getAttribute("userId");
    // 业务逻辑
}
```

## 测试

### 运行测试

```bash
mvn test
```

### API 测试

推荐使用 Postman 或 Apifox 进行接口测试。

1. 注册用户: POST /api/auth/register
2. 登录获取 Token: POST /api/auth/login
3. 在后续请求的 Header 中添加: `Authorization: Bearer <token>`

## 部署

### 打包

```bash
mvn clean package -DskipTests
```

生成的 jar 文件位于 `target/chat-0.0.1.jar`

### 运行

```bash
java -jar target/chat-0.0.1.jar
```

### Docker 部署 (可选)

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/chat-0.0.1.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
docker build -t chat-backend .
docker run -p 8080:8080 chat-backend
```

## 常见问题

### 1. 数据库连接失败

检查 MySQL 是否启动，数据库是否创建，用户名密码是否正确。

### 2. Redis 连接失败

检查 Redis 是否启动，端口是否正确，密码是否配置。

### 3. JWT Token 验证失败

检查 Token 是否过期，Header 格式是否正确（`Authorization: Bearer <token>`）。

### 4. 文件上传失败

检查 MinIO 是否启动，配置是否正确，bucket 是否创建。

### 5. WebSocket 连接失败

检查 CORS 配置，Token 是否有效，端点路径是否正确。

## 性能优化

- Redis 缓存用户信息和会话数据
- MyBatis Plus 分页查询
- 数据库索引优化
- 连接池配置
- 异步消息处理

## 安全建议

- 生产环境修改 JWT 密钥
- 使用 HTTPS 协议
- 限制 CORS 允许的域名
- 添加请求频率限制
- 定期更新依赖版本
- 敏感信息加密存储

## 贡献

欢迎提交 Issue 和 Pull Request。

## 联系方式

如有问题，请提交 Issue 或联系项目维护者。

---

**项目版本**: 0.0.1  
**最后更新**: 2025-10-23

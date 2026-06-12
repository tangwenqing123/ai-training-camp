# 快速启动指南

本文档帮助你快速启动AI程序员技术练兵场项目。

## 前置要求

| 工具 | 版本要求 | 说明 |
|------|----------|------|
| Java | 17+ | JDK 17推荐使用Amazon Corretto或Eclipse Temurin |
| Node.js | 18+ | 前端开发需要 |
| MySQL | 8.0+ | 数据存储 |
| Maven | 3.8+ | 后端构建 |
| Redis | 6.0+ | 可选，用于缓存和会话 |

## 项目结构

```
ai-programmer-training/
├── backend/                 # Spring Boot后端
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── ai/
│   │       │           └── training/
│   │       │               ├── config/
│   │       │               ├── controller/
│   │       │               ├── service/
│   │       │               ├── repository/
│   │       │               ├── entity/
│   │       │               └── dto/
│   │       └── resources/
│   │           ├── application.yml
│   │           └── schema.sql
│   └── pom.xml
├── frontend/                # Vue 3前端
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── views/
│   │   ├── stores/
│   │   ├── router/
│   │   └── types/
│   ├── package.json
│   └── vite.config.ts
└── SPEC.md                  # 项目规格文档
```

## 后端启动步骤

### 1. 配置数据库

```sql
-- 创建数据库
CREATE DATABASE ai_training_camp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户(可选)
CREATE USER 'aitrain'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON ai_training_camp.* TO 'aitrain'@'localhost';
FLUSH PRIVILEGES;
```

### 2. 配置环境变量

创建 `backend/.env` 文件：

```bash
# 数据库配置
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/ai_training_camp?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_password

# Redis配置 (可选)
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379

# AI模型配置
OPENAI_API_KEY=sk-your-api-key
OPENAI_API_BASE_URL=https://api.openai.com/v1
OPENAI_MODEL_NAME=gpt-4

# JWT配置
JWT_SECRET=your-32-character-secret-key-here
JWT_EXPIRATION=86400000
```

### 3. 编译并运行

```bash
cd backend

# 使用Maven运行
mvn spring-boot:run

# 或者先打包再运行
mvn clean package -DskipTests
java -jar target/ai-training-camp-1.0.0.jar
```

后端服务将在 `http://localhost:8080` 启动。

## 前端启动步骤

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 配置环境变量

创建 `frontend/.env` 文件：

```bash
# API基础URL
VITE_API_BASE_URL=http://localhost:8080/api

# 应用标题
VITE_APP_TITLE=AI程序员技术练兵场
```

### 3. 启动开发服务器

```bash
npm run dev
```

前端应用将在 `http://localhost:5173` 启动。

### 4. 构建生产版本

```bash
npm run build
```

构建产物将输出到 `frontend/dist` 目录。

## 验证部署

### 后端健康检查

```bash
curl http://localhost:8080/actuator/health
```

预期响应：`{"status":"UP"}`

### API测试

#### 1. 注册新用户

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "test123456"
  }'
```

#### 2. 登录

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "test123456"
  }'
```

响应中的 `token` 字段即为JWT令牌。

#### 3. 获取挑战列表

```bash
curl -X GET "http://localhost:8080/api/challenges?page=0&size=10"
```

#### 4. 提交挑战答案

```bash
curl -X POST http://localhost:8080/api/challenges/1/submit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "answer": "这是我的答案..."
  }'
```

## 常见问题

### 1. 数据库连接失败

确保：
- MySQL服务正在运行
- 数据库已创建
- 用户名和密码正确

### 2. API调用返回401

确保：
- 请求头包含 `Authorization: Bearer <token>`
- token未过期

### 3. 前端无法连接后端

确保：
- 后端服务正在运行
- `.env` 中的 `VITE_API_BASE_URL` 正确
- 没有跨域问题

### 4. AI模型调用失败

确保：
- API密钥配置正确
- 网络可以访问AI服务提供商
- API配额充足

## 下一步

1. 查看 [数据模型](./data-model.md) 了解数据库结构
2. 查看 [实现计划](./impl-plan.md) 了解开发路线图
3. 开始实现核心功能

---

*最后更新: 2026-06-10*

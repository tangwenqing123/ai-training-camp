# AI程序员技术练兵场 - 实现计划

## 技术上下文

### 项目信息
- **项目名称**: AI程序员技术练兵场
- **技术栈**: Java 17 + Spring Boot 3.x + LangChain4j + Vue 3 + TypeScript
- **项目类型**: 全栈AI应用开发学习平台
- **架构**: 微服务架构 (后期可扩展)

### 已知技术决策
| 决策项 | 选择 | 理由 |
|--------|------|------|
| 后端框架 | Spring Boot 3.x | 企业级标准，生态完善，LangChain4j原生支持 |
| AI框架 | LangChain4j 0.35+ | Java生态最好的LLM框架，结构化输出支持好 |
| 前端框架 | Vue 3 + TypeScript | 现代化前端框架，类型安全 |
| UI组件库 | Element Plus | Vue 3官方推荐，组件丰富 |
| 数据库 | MySQL 8.0 | 成熟稳定，社区版免费 |
| 缓存 | Redis | 高性能缓存，会话存储 |
| 认证 | JWT | 无状态，易于扩展 |
| AI模型 | OpenAI / Anthropic | 通用能力强，支持结构化输出 |

### 待确认 (NEEDS CLARIFICATION)
- [x] ~~数据库具体版本和配置~~ → MySQL 8.0
- [x] ~~认证方案~~ → JWT (简单有效)
- [ ] 部署方案 (Docker/K8s/Serverless)
- [ ] AI模型提供商选择 (OpenAI/Azure OpenAI/Anthropic)
- [ ] 是否需要移动端支持

---

## 宪法检查

### 代码质量 ✓
- [x] 代码符合可读性优先原则 - 清晰命名，合理注释
- [x] 遵循单一职责原则 - 分层架构
- [x] 无重复代码 (DRY) - 抽象公共组件
- [x] 无不必要的功能 (YAGNI) - 按需实现

### 安全 ✓
- [x] 输入验证和清理 - Spring Validation + 消毒处理
- [x] 最小权限原则 - 基于角色的访问控制
- [x] 敏感数据加密 - 密码BCrypt，敏感字段加密
- [x] API安全设计 - HTTPS，限流防护

### 性能 ✓
- [x] 合适的算法和数据结构 - 合理选择集合类型
- [x] 数据库查询优化 - 索引优化，SQL审查
- [x] 适当的缓存策略 - Redis缓存热点数据

### 测试 ✓
- [x] 单元测试覆盖 - JUnit 5 + Mockito
- [x] 集成测试 - Spring Boot Test
- [x] 端到端测试 - Playwright (可选)

---

## 研究阶段

### 需要研究的领域

1. **LangChain4j最佳实践**: 在企业级应用中的使用模式
2. **Vue 3 + TypeScript项目结构**: 最佳实践和目录组织
3. **Spring Boot + LangChain4j集成**: 架构设计
4. **结构化输出实现**: LangChain4j的Structured Output用法
5. **提示词工程实践**: 最佳提示词设计模式
6. **游戏化学习设计**: 积分系统、成就系统设计模式

### 研究结果

#### 1. LangChain4j最佳实践

**核心组件**:
- `ChatLanguageModel` - 模型抽象，支持OpenAI、Anthropic等
- `PromptTemplate` - 提示词模板管理
- `AiServices` - 简化AI服务创建
- `StructuredOutput` - 结构化输出解析

**企业级模式**:
```java
// 1. 使用AiServices简化服务创建
@Bean
public AIService aiService(ChatLanguageModel model) {
    return AiServices.builder(AIService.class)
            .chatLanguageModel(model)
            .chatMemoryProvider(chatId -> new MessageWindowChatMemory(10))
            .build();
}

// 2. 结构化输出
public record ChallengeResult(int score, String feedback) {}

interface ChallengeAnalyzer {
    @UserMessage("分析这个挑战答案: {{answer}}")
    ChallengeResult analyzeAnswer(@V("answer") String answer);
}
```

**最佳实践**:
- 分离AI配置和业务逻辑
- 使用依赖注入管理AI组件
- 实现对话历史管理
- 添加重试和错误处理

#### 2. Vue 3 + TypeScript项目结构

**推荐目录结构**:
```
src/
├── api/           # API接口定义
├── assets/        # 静态资源
├── components/   # 公共组件
├── composables/   # 组合式API (hooks)
├── layouts/       # 布局组件
├── router/       # 路由配置
├── stores/       # Pinia状态管理
├── types/        # TypeScript类型定义
├── utils/        # 工具函数
└── views/        # 页面组件
```

**TypeScript最佳实践**:
- 严格模式启用
- 使用类型推断
- 定义接口而非使用any
- 统一导出类型

#### 3. Spring Boot + LangChain4j集成

**架构设计**:
```
┌─────────────────┐     ┌──────────────────┐     ┌─────────────────┐
│   Vue 3 Front   │────▶│  Spring Boot    │────▶│   LangChain4j  │
│                 │     │   REST API      │     │   AI Services   │
└─────────────────┘     └──────────────────┘     └─────────────────┘
                                │                        │
                                ▼                        ▼
                         ┌────────────┐          ┌──────────────┐
                         │   MySQL    │          │ LLM Provider │
                         │            │          │(OpenAI/等)   │
                         └────────────┘          └──────────────┘
                                │
                                ▼
                         ┌────────────┐
                         │   Redis    │
                         │  (缓存)    │
                         └────────────┘
```

**配置管理**:
```yaml
langchain4j:
  openai:
    api-key: ${OPENAI_API_KEY}
    model-name: gpt-4
  chat-model:
    temperature: 0.7
    max-tokens: 2000
```

#### 4. 结构化输出实现

**方法1: 使用AiServices + @SystemMessage**:
```java
public record ChallengeEvaluation(
    int score,
    String feedback,
    List<String> improvements
) {}

interface ChallengeEvaluator {
    @SystemMessage("你是一个AI编程教练，评估用户的答案并给出分数和反馈")
    ChallengeEvaluation evaluate(
        @UserMessage("挑战: {{challengeTitle}}\n用户答案: {{userAnswer}}") 
        String content
    );
}
```

**方法2: 使用StructuredOutputAdapter**:
```java
StructuredOutputTransformer<ChallengeEvaluation> transformer =
    StructuredOutputTransformer.builder(ChallengeEvaluation.class)
        .responseSchema(schema)
        .build();
```

#### 5. 提示词工程实践

**挑战评测提示词**:
```markdown
你是一个专业的AI编程教练，负责评估用户在AI应用开发挑战中的表现。

## 评分标准
- 代码质量: 40%
- AI框架使用正确性: 30%
- 最佳实践: 20%
- 创新性: 10%

## 输出格式
请严格按照以下JSON格式输出:
{
  "score": 0-100,
  "feedback": "具体反馈",
  "improvements": ["改进建议1", "改进建议2"]
}
```

**最佳实践**:
- 清晰的角色定义
- 明确的评分标准
- 结构化的输出要求
-few-shot示例（必要时）

#### 6. 游戏化学习设计

**积分系统**:
| 行为 | 积分 |
|------|------|
| 完成入门挑战 | +10 |
| 完成初级挑战 | +30 |
| 完成中级挑战 | +50 |
| 完成高级挑战 | +100 |
| 首次通过 | +20(额外奖励) |
| 连续学习7天 | +50(成就) |

**等级系统**:
| 等级 | 积分要求 | 称号 |
|------|----------|------|
| 1 | 0 | 入门学徒 |
| 2 | 100 | 初学者 |
| 3 | 300 | 进阶者 |
| 4 | 600 | 熟练工 |
| 5 | 1000 | 大师 |

**成就系统**:
- 首次挑战 ✅
- 连续学习7天 📅
- 完成所有提示词挑战 📝
- 获得1000积分 🏆

---

## Phase 1: 数据模型设计

### 核心实体

#### 用户 (User)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| username | String(50) | 用户名 | 唯一, 非空, 3-20字符 |
| email | String(100) | 邮箱 | 唯一, 邮箱格式 |
| password | String(255) | 密码(BCrypt加密) | 非空 |
| avatar | String(500) | 头像URL | 可选 |
| points | Integer | 当前积分 | 默认0 |
| level | Integer | 用户等级 | 默认1 |
| createdAt | DateTime | 创建时间 | 自动 |
| updatedAt | DateTime | 更新时间 | 自动 |

#### 挑战 (Challenge)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| title | String(200) | 挑战标题 | 非空 |
| description | String(1000) | 挑战描述 | 非空 |
| difficulty | Enum | 难度 | BEGINNER/INTERMEDIATE/ADVANCED/EXPERT |
| category | String(50) | 分类 | PROMPT_ENGINEERING/STRUCTURED_OUTPUT/AGENT/RAG |
| content | Text | 挑战内容 | 非空 |
| points | Integer | 完成奖励积分 | 默认10 |
| testCases | JSON | 测试用例 | 可选 |
| hints | JSON | 提示列表 | 可选 |
| createdAt | DateTime | 创建时间 | 自动 |
| updatedAt | DateTime | 更新时间 | 自动 |

#### 用户挑战进度 (UserChallengeProgress)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| userId | Long | 用户ID | 外键 |
| challengeId | Long | 挑战ID | 外键 |
| status | Enum | 状态 | NOT_STARTED/IN_PROGRESS/COMPLETED |
| score | Integer | 得分 | 可选 |
| feedback | Text | AI反馈 | 可选 |
| submission | Text | 提交内容 | 可选 |
| startedAt | DateTime | 开始时间 | 可选 |
| completedAt | DateTime | 完成时间 | 可选 |
| createdAt | DateTime | 创建时间 | 自动 |
| updatedAt | DateTime | 更新时间 | 自动 |

#### 学习路径 (LearningPath)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| title | String(200) | 路径标题 | 非空 |
| description | String(1000) | 路径描述 | 非空 |
| order | Integer | 顺序 | 非空 |
| thumbnail | String(500) | 封面图 | 可选 |
| skills | JSON | 技能点列表 | 可选 |
| isPublished | Boolean | 是否发布 | 默认false |
| createdAt | DateTime | 创建时间 | 自动 |
| updatedAt | DateTime | 更新时间 | 自动 |

#### 技能 (Skill)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| name | String(100) | 技能名称 | 非空 |
| description | String(500) | 技能描述 | 可选 |
| category | String(50) | 分类 | PROMPT_ENGINEERING/STRUCTURED_OUTPUT/AGENT/RAG |
| order | Integer | 顺序 | 非空 |
| createdAt | DateTime | 创建时间 | 自动 |

#### 用户技能 (UserSkill)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| userId | Long | 用户ID | 外键 |
| skillId | Long | 技能ID | 外键 |
| mastered | Boolean | 是否掌握 | 默认false |
| progress | Integer | 进度百分比 | 0-100 |
| createdAt | DateTime | 创建时间 | 自动 |
| updatedAt | DateTime | 更新时间 | 自动 |

#### 积分记录 (PointRecord)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| userId | Long | 用户ID | 外键 |
| points | Integer | 积分变动 | 非空 |
| type | Enum | 类型 | EARNED/SPENT |
| reason | String(200) | 原因 | 非空 |
| relatedId | Long | 关联ID | 可选 |
| createdAt | DateTime | 创建时间 | 自动 |

#### 成就 (Achievement)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| name | String(100) | 成就名称 | 非空 |
| description | String(500) | 成就描述 | 非空 |
| icon | String(50) | 图标 | 可选 |
| points | Integer | 奖励积分 | 默认0 |
| condition | JSON | 解锁条件 | 非空 |
| createdAt | DateTime | 创建时间 | 自动 |

#### 用户成就 (UserAchievement)
| 字段 | 类型 | 描述 | 验证 |
|------|------|------|------|
| id | Long | 主键 | AI |
| userId | Long | 用户ID | 外键 |
| achievementId | Long | 成就ID | 外键 |
| unlockedAt | DateTime | 解锁时间 | 自动 |

### 实体关系图

```
User 1───* UserChallengeProgress *───1 Challenge
User 1───* PointRecord
User 1───* UserSkill *───1 Skill
User 1───* UserAchievement *───1 Achievement
LearningPath 1───* Skill
```

---

## Phase 2: 接口设计

### API响应格式

**统一响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": { },
  "timestamp": "2026-06-10T10:00:00Z"
}
```

**分页响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [ ],
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5
  }
}
```

### 认证接口
| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| POST | /api/auth/register | 用户注册 | 否 |
| POST | /api/auth/login | 用户登录 | 否 |
| POST | /api/auth/logout | 用户登出 | 是 |
| GET | /api/auth/me | 获取当前用户 | 是 |

### 用户接口
| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | /api/users/{id} | 获取用户信息 | 否 |
| PUT | /api/users/me | 更新当前用户 | 是 |
| GET | /api/users/me/profile | 获取完整profile | 是 |

### 挑战接口
| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | /api/challenges | 获取挑战列表(分页) | 否 |
| GET | /api/challenges/{id} | 获取挑战详情 | 否 |
| GET | /api/challenges/categories | 获取分类列表 | 否 |
| GET | /api/challenges/difficulties | 获取难度列表 | 否 |
| GET | /api/challenges/my-progress | 我的进度列表 | 是 |
| POST | /api/challenges/{id}/start | 开始挑战 | 是 |
| POST | /api/challenges/{id}/submit | 提交挑战 | 是 |
| GET | /api/challenges/{id}/hints | 获取提示 | 是 |

### 学习路径接口
| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | /api/learning-paths | 获取学习路径列表 | 否 |
| GET | /api/learning-paths/{id} | 获取学习路径详情 | 否 |
| GET | /api/skills | 获取技能树 | 是 |
| GET | /api/skills/my-progress | 我的技能进度 | 是 |

### 积分接口
| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | /api/points/history | 获取积分历史 | 是 |
| GET | /api/points/leaderboard | 获取排行榜 | 否 |
| GET | /api/points/my-rank | 我的排名 | 是 |

### 成就接口
| 方法 | 路径 | 描述 | 认证 |
|------|------|------|------|
| GET | /api/achievements | 获取成就列表 | 是 |
| GET | /api/achievements/unlocked | 我的成就 | 是 |

---

## Phase 3: 快速启动指南

### 前置要求
- Java 17+
- Node.js 18+ 
- MySQL 8.0+
- Maven 3.8+
- Redis (可选，用于缓存)

### 环境变量配置

**后端 (.env)**:
```bash
# 数据库
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/ai_training_camp?useSSL=false&serverTimezone=UTC
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_password

# Redis (可选)
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379

# AI模型
OPENAI_API_KEY=sk-xxx
OPENAI_API_BASE_URL=https://api.openai.com/v1

# JWT
JWT_SECRET=your_jwt_secret_key_min_32_chars
JWT_EXPIRATION=86400000
```

**前端 (.env)**:
```bash
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_TITLE=AI程序员技术练兵场
```

### 后端启动
```bash
cd backend

# 1. 创建数据库
mysql -u root -p < src/main/resources/schema.sql

# 2. 配置环境变量
cp .env.example .env
# 编辑 .env 文件

# 3. 编译并运行
mvn clean install
mvn spring-boot:run
```

### 前端启动
```bash
cd frontend

# 1. 安装依赖
npm install

# 2. 配置环境变量
cp .env.example .env
# 编辑 .env 文件

# 3. 启动开发服务器
npm run dev

# 4. 构建生产版本
npm run build
```

### 验证场景

#### 1. 用户注册/登录流程
```bash
# 注册
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123"}'

# 登录 (获取token)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'

# 使用token访问受保护资源
curl -X GET http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <token>"
```

#### 2. 浏览挑战列表
```bash
curl -X GET "http://localhost:8080/api/challenges?page=0&size=10"
```

#### 3. 开始并完成一个挑战
```bash
# 开始挑战
curl -X POST http://localhost:8080/api/challenges/1/start \
  -H "Authorization: Bearer <token>"

# 提交答案
curl -X POST http://localhost:8080/api/challenges/1/submit \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"answer":"这里是用户的答案"}'
```

#### 4. 查看积分变化
```bash
curl -X GET http://localhost:8080/api/points/history \
  -H "Authorization: Bearer <token>"
```

#### 5. 学习路径进度跟踪
```bash
curl -X GET http://localhost:8080/api/skills/my-progress \
  -H "Authorization: Bearer <token>"
```

---

## 后续步骤

1. **创建项目脚手架**: 使用Spring Initializr和Vue CLI创建项目
2. **实现数据模型**: 创建JPA实体和数据库表
3. **实现核心API**: 开发REST控制器
4. **集成LangChain4j**: 配置AI服务和提示词
5. **开发前端界面**: 实现用户界面
6. **测试和优化**: 性能测试和Bug修复

---

*计划版本: 1.0*
*创建日期: 2026-06-10*
*更新日期: 2026-06-10*

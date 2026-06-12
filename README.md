# AI程序员技术练兵场

一个基于 Java + Vue 3 的企业级 AI 编程训练平台，帮助开发者通过实战编程挑战提升编码能力，并利用 AI 进行智能评分与反馈。

---

## 功能特性

- **用户管理**：注册、登录、JWT 认证
- **编程挑战**：精选算法与业务场景题目，支持多种编程语言
- **AI 自动评分**：借助 LangChain4j 集成大语言模型，智能评估代码质量、正确性、性能与风格
- **排行榜**：根据积分和完成度进行排名，激励学习进步
- **积分系统**：通过提交答案、优化代码获得积分

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Java 17 + Spring Boot 3 |
| AI 集成 | LangChain4j |
| 数据库 | （待定，支持 MySQL / PostgreSQL） |
| 前端框架 | Vue 3 + TypeScript |
| UI 组件库 | Element Plus |
| 状态管理 | Pinia |
| 路由管理 | Vue Router |
| 构建工具 | Vite |
| 身份认证 | JWT（JSON Web Token） |

---

## 项目结构

```
AI程序员技术练兵场/
├── backend/               # Spring Boot 后端项目
│   ├── src/
│   ├── pom.xml
│   └── ...
├── frontend/              # Vue 3 前端项目
│   ├── src/
│   ├── package.json
│   └── ...
├── .gitignore
└── README.md
```

---

## 运行说明

### 环境要求

- **JDK 17** 或更高版本
- **Node.js 18+** 与 npm / yarn / pnpm
- **Maven 3.8+**（或使用项目自带的 Maven Wrapper）

### 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务默认运行在 `http://localhost:8080`

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器默认运行在 `http://localhost:5173`

---

## 开发计划

- [x] 项目初始化与基础架构搭建
- [ ] 用户注册 / 登录模块
- [ ] 编程挑战管理与展示
- [ ] 代码提交与 AI 评分
- [ ] 排行榜与积分系统
- [ ] 部署与持续集成

---

## 许可证

本项目仅供学习和参考使用。

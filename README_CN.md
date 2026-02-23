<p align="center">
  <img src="./frontend/public/logo-horizontal.svg" alt="AgentGuard" width="400" height="100" />
</p>

<p align="center">
  <strong>AI Agent 治理与监控平台</strong>
</p>

<p align="center">
  帮助团队「管住自己到处跑的 AI Agent」，让 Agent 可控、可审计、算得清成本
</p>

<p align="center">
  <a href="./README.md">English</a> | <a href="./README_CN.md">中文</a>
</p>

---

## ✨ 核心功能

- **🔒 访问控制** - 基于策略的访问控制，支持 URL 模式匹配、方法限制和请求头验证
- **✅ 审批工作流** - 事件驱动的审批系统，支持高风险操作的人工审批和审批后自动执行
- **📊 成本追踪** - 实时 Token 使用量追踪和成本计算，支持预算管理和告警
- **📝 审计日志** - 完整的请求/响应日志记录，支持敏感数据脱敏
- **⚡ 频率限制** - 可配置的 Agent 级别频率限制，基于 Redis 实现
- **🚨 告警系统** - 多渠道通知（邮件、Webhook、钉钉、企业微信），支持成本阈值、错误率和审批超时告警
- **📈 数据分析** - 基于 Isolation Forest 算法的异常检测和多维度风险评分
- **👥 用户管理** - 基于 JWT 的身份认证，支持角色权限控制（管理员/普通用户）
- **💰 预算管理** - 为每个 Agent 设置和追踪预算，自动告警
- **🔌 易于集成** - 透明 HTTP 代理模式，最小化代码改动

## 🎯 解决的痛点

| 痛点 | 描述 |
|-----|------|
| 看不见 | 不知道有多少 Agent，在干什么，调了哪些接口 |
| 管不住 | 担心 Agent 乱发邮件、乱调支付接口、乱读隐私文档 |
| 算不清 | 不知道每个 Agent 的 LLM/接口成本，无法评估 ROI |
| 管不了 | 高风险操作没有审批流程，缺乏策略执行 |
| 监控难 | 成本飙升、错误增加、异常行为时没有告警 |

## 🚀 快速开始

### 环境要求

- **后端**: JDK 21+, Maven 3.9+, MySQL 8.0+, Redis 7.0+
- **前端**: Node.js 18+, pnpm 8+
- **分析服务**（可选）: Python 3.11+, Poetry

### 1. 数据库设置

```sql
CREATE DATABASE agent_guard DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. 启动后端

```bash
cd backend

# 在 src/main/resources/application-dev.yml 中配置数据库和 Redis
# 或设置环境变量：
export DB_HOST=localhost
export DB_PORT=3306
export DB_USERNAME=root
export DB_PASSWORD=your_password
export REDIS_HOST=localhost
export REDIS_PORT=6379

# 启动服务
mvn spring-boot:run
```

后端运行在 http://localhost:8080
API 文档: http://localhost:8080/swagger-ui.html

### 3. 启动前端

```bash
cd frontend
pnpm install
pnpm dev
```

前端运行在 http://localhost:3000

### 4. 启动分析服务（可选）

```bash
cd analytics
poetry install
poetry run uvicorn src.api.main:app --host 0.0.0.0 --port 8081 --reload
```

分析服务运行在 http://localhost:8081
API 文档: http://localhost:8081/docs

## 🏗️ 系统架构

AgentGuard 采用**透明 HTTP 代理**模式，包含三个主要服务：

```
┌─────────────┐
│  AI Agent   │
└──────┬──────┘
       │ HTTP 请求 (X-Agent-ID, X-Target-URL)
       ↓
┌──────────────────────────────────────────────────────────┐
│                 AgentGuard 平台                          │
│                                                          │
│  ┌────────────────────────────────────────────────────┐ │
│  │           前端 (Vue 3 + Element Plus)              │ │
│  │  仪表盘 | Agent | 策略 | 审批 | 统计               │ │
│  └────────────────────────────────────────────────────┘ │
│                          │                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │         后端 (Spring Boot + MyBatis-Plus)          │ │
│  │                                                    │ │
│  │  ┌──────────────┐  ┌──────────────┐              │ │
│  │  │策略引擎      │  │审批工作流    │              │ │
│  │  │- 访问控制    │  │- 事件驱动    │              │ │
│  │  │- 频率限制    │  │- 自动执行    │              │ │
│  │  │- 内容脱敏    │  │              │              │ │
│  │  └──────────────┘  └──────────────┘              │ │
│  │                                                    │ │
│  │  ┌──────────────┐  ┌──────────────┐              │ │
│  │  │ HTTP 代理    │  │告警系统      │              │ │
│  │  │- 转发请求    │  │- 多渠道通知  │              │ │
│  │  │- 日志追踪    │  │- 定时检查    │              │ │
│  │  └──────────────┘  └──────────────┘              │ │
│  └────────────────────────────────────────────────────┘ │
│                          │                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │      分析服务 (Python + FastAPI + scikit-learn)    │ │
│  │  异常检测 | 风险评分                               │ │
│  └────────────────────────────────────────────────────┘ │
│                          │                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │              数据层                                │ │
│  │  MySQL (Flyway) | Redis (频率限制)                │ │
│  └────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────┘
       │
       ↓
┌──────────────┐
│  目标 API    │
│(OpenAI 等)   │
└──────────────┘
```

### 工作原理

1. **Agent 发送 HTTP 请求**到 `/api/v1/proxy`，携带请求头：
   - `X-Agent-ID`: Agent 标识符
   - `X-Target-URL`: 目标 API URL（如 `https://api.openai.com/v1/chat/completions`）

2. **策略引擎评估**请求：
   - URL 模式匹配（允许/拒绝列表）
   - HTTP 方法限制
   - 频率限制（每分钟请求数）
   - 内容脱敏规则

3. **审批工作流**在需要时触发：
   - 高风险操作（如支付 API、敏感数据访问）
   - 授权用户人工审批
   - 审批通过后自动执行

4. **请求转发**到目标 API：
   - 完整的请求/响应日志
   - Token 使用量追踪
   - 成本计算

5. **响应返回**给 Agent，附带元数据：
   - 原始响应内容
   - Token 使用量和成本信息
   - 请求 ID 用于追踪

### 集成示例

```bash
# 原本直接调用 API：
curl https://api.openai.com/v1/chat/completions \
  -H "Authorization: Bearer sk-..." \
  -H "Content-Type: application/json" \
  -d '{"model": "gpt-4", "messages": [...]}'

# 通过 AgentGuard 代理：
curl http://localhost:8080/api/v1/proxy \
  -H "X-Agent-ID: agent-123" \
  -H "X-Target-URL: https://api.openai.com/v1/chat/completions" \
  -H "Authorization: Bearer sk-..." \
  -H "Content-Type: application/json" \
  -d '{"model": "gpt-4", "messages": [...]}'
```

**优势：**
- ✅ 最小化现有 Agent 代码改动
- ✅ 适用于任何 HTTP API（OpenAI、Anthropic、自定义 API）
- ✅ 集中式策略执行
- ✅ 完整的审计追踪
- ✅ 实时成本追踪
- ✅ 高风险操作审批工作流

## 🛠️ 技术栈

### 后端
- **框架**: Spring Boot 3.2, Spring Security 6.2
- **语言**: Java 21
- **ORM**: MyBatis-Plus 3.5, Flyway（数据库迁移）
- **数据库**: MySQL 8.0
- **缓存**: Redis 7.0
- **认证**: JWT + Spring Security
- **HTTP 客户端**: Spring WebFlux
- **API 文档**: Springdoc OpenAPI (Swagger)

### 前端
- **框架**: Vue 3.4, TypeScript 5.0
- **构建工具**: Vite 5.0
- **UI 库**: Element Plus 2.5
- **图表**: ECharts 5.5
- **状态管理**: Pinia
- **路由**: Vue Router
- **HTTP 客户端**: Axios
- **自动导入**: unplugin-auto-import, unplugin-vue-components

### 分析服务
- **框架**: FastAPI, Uvicorn
- **语言**: Python 3.11
- **机器学习**: scikit-learn (Isolation Forest)
- **数据处理**: pandas, numpy
- **ORM**: SQLAlchemy
- **数据库**: PyMySQL, Redis

## 📦 项目结构

```
agent-guard/
├── backend/              # Java/Spring Boot API 服务器（端口 8080）
│   ├── src/main/java/com/agentguard/
│   │   ├── agent/           # Agent 管理
│   │   ├── policy/          # 策略引擎
│   │   ├── proxy/           # HTTP 代理服务
│   │   ├── approval/        # 审批工作流
│   │   ├── log/             # 请求/响应日志
│   │   ├── stats/           # 成本和使用统计
│   │   ├── alert/           # 告警规则和通知
│   │   ├── budget/          # 预算管理
│   │   ├── user/            # 用户认证
│   │   ├── security/        # JWT 安全
│   │   └── common/          # 共享工具
│   └── src/main/resources/
│       ├── db/migration/    # Flyway 数据库迁移
│       └── mapper/          # MyBatis XML 映射器
├── frontend/             # Vue 3 Web 应用（端口 3000）
│   └── src/
│       ├── pages/           # 基于路由的页面
│       ├── api/             # API 客户端模块
│       ├── stores/          # Pinia 状态管理
│       ├── types/           # TypeScript 类型定义
│       └── utils/           # 工具函数
└── analytics/            # Python/FastAPI 分析服务（端口 8081）
    └── src/
        ├── api/             # FastAPI 路由
        └── services/        # 分析算法
```

## 🔐 环境变量

```bash
# 数据库
DB_HOST=localhost
DB_PORT=3306
DB_NAME=agent_guard
DB_USERNAME=root
DB_PASSWORD=your_password

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# 安全
JWT_SECRET=your-jwt-secret-key-at-least-256-bits
ENCRYPTION_KEY=your-encryption-key-32-bytes

# 告警
ALERT_DEFAULT_RECIPIENT=admin@example.com
ALERT_EMAIL_ENABLED=false
ALERT_EMAIL_FROM=noreply@example.com

# 应用
APP_FRONTEND_URL=http://localhost:3000
```

## 📖 文档

- [后端 README](backend/README.md) - 后端服务文档
- [前端 README](frontend/README.md) - 前端应用文档
- [分析服务 README](analytics/README.md) - 分析服务文档
- [CLAUDE.md](CLAUDE.md) - Claude Code 开发指南

## 🤝 参与贡献

我们欢迎各种形式的贡献！请遵循现有的代码模式和约定。

- 🐛 通过 GitHub Issues 报告 Bug
- 💡 通过 GitHub Issues 提出新功能建议
- 📖 改进文档
- 🔧 提交 Pull Request

## 📄 许可证

Copyright © 2026 AgentGuard. 保留所有权利。

## 🌟 Star 历史

如果这个项目对你有帮助，请给个 Star！⭐

## 📬 联系我们

- GitHub Issues: [报告问题](https://github.com/Calvin-Zhu01/agent-guard/issues)

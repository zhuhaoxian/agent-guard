<p align="center">
  <img src="./frontend/public/logo-horizontal.svg" alt="AgentGuard" width="400" height="100" />
</p>

<p align="center">
  <strong>AI Agent Governance & Monitoring Platform</strong>
</p>

<p align="center">
  Help teams manage their AI Agents - controllable, auditable, cost-trackable
</p>

<p align="center">
  <a href="./README.md">English</a> | <a href="./README_CN.md">中文</a>
</p>

---

## ✨ Features

- **🔒 Access Control** - Policy-based access control with URL pattern matching, method restrictions, and header validation
- **✅ Approval Workflow** - Event-driven approval system for high-risk operations with automatic execution after approval
- **📊 Cost Tracking** - Real-time token usage tracking and cost calculation with budget management and alerts
- **📝 Audit Logs** - Complete request/response logging with sensitive data masking capabilities
- **⚡ Rate Limiting** - Configurable rate limits per agent with Redis-backed enforcement
- **🚨 Alert System** - Multi-channel notifications (Email, Webhook, DingTalk, WeCom) for cost thresholds, error rates, and approval expiry
- **📈 Analytics** - Anomaly detection using Isolation Forest algorithm and multi-dimensional risk scoring
- **👥 User Management** - JWT-based authentication with role-based access control (ADMIN/USER)
- **💰 Budget Management** - Set and track budgets per agent with automatic alerts
- **🔌 Easy Integration** - Transparent HTTP proxy mode requiring minimal code changes

## 🎯 Problems We Solve

| Problem | Description |
|---------|-------------|
| Can't See | Don't know how many Agents exist, what they're doing, which APIs they call |
| Can't Control | Worried about Agents sending emails, making payments, accessing sensitive data |
| Can't Calculate | Don't know the LLM/API costs per Agent, can't evaluate ROI |
| Can't Govern | No approval process for high-risk operations, no policy enforcement |
| Can't Monitor | No alerts when costs spike, errors increase, or anomalies occur |

## 🚀 Quick Start

### Prerequisites

- **Backend**: JDK 21+, Maven 3.9+, MySQL 8.0+, Redis 7.0+
- **Frontend**: Node.js 18+, pnpm 8+
- **Analytics** (Optional): Python 3.11+, Poetry

### 1. Database Setup

```sql
CREATE DATABASE agent_guard DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Start Backend

```bash
cd backend

# Configure database and Redis in src/main/resources/application-dev.yml
# Or set environment variables:
export DB_HOST=localhost
export DB_PORT=3306
export DB_USERNAME=root
export DB_PASSWORD=your_password
export REDIS_HOST=localhost
export REDIS_PORT=6379

# Start the server
mvn spring-boot:run
```

Backend runs on http://localhost:8080
API Documentation: http://localhost:8080/swagger-ui.html

### 3. Start Frontend

```bash
cd frontend
pnpm install
pnpm dev
```

Frontend runs on http://localhost:3000

### 4. Start Analytics (Optional)

```bash
cd analytics
poetry install
poetry run uvicorn src.api.main:app --host 0.0.0.0 --port 8081 --reload
```

Analytics runs on http://localhost:8081
API Documentation: http://localhost:8081/docs

## 🏗️ Architecture

AgentGuard uses a **transparent HTTP proxy** approach with three main services:

```
┌─────────────┐
│  AI Agent   │
└──────┬──────┘
       │ HTTP Request (X-Agent-ID, X-Target-URL)
       ↓
┌──────────────────────────────────────────────────────────┐
│                 AgentGuard Platform                      │
│                                                          │
│  ┌────────────────────────────────────────────────────┐ │
│  │           Frontend (Vue 3 + Element Plus)          │ │
│  │  Dashboard | Agents | Policies | Approvals | Stats │ │
│  └────────────────────────────────────────────────────┘ │
│                          │                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │         Backend (Spring Boot + MyBatis-Plus)       │ │
│  │                                                    │ │
│  │  ┌──────────────┐  ┌──────────────┐              │ │
│  │  │Policy Engine │  │Approval Flow │              │ │
│  │  │- Access Ctrl │  │- Event-driven│              │ │
│  │  │- Rate Limit  │  │- Auto-execute│              │ │
│  │  │- Content Mask│  │              │              │ │
│  │  └──────────────┘  └──────────────┘              │ │
│  │                                                    │ │
│  │  ┌──────────────┐  ┌──────────────┐              │ │
│  │  │ HTTP Proxy   │  │Alert System  │              │ │
│  │  │- Forward Req │  │- Multi-channel│             │ │
│  │  │- Log & Track │  │- Scheduled   │              │ │
│  │  └──────────────┘  └──────────────┘              │ │
│  └────────────────────────────────────────────────────┘ │
│                          │                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │      Analytics (Python + FastAPI + scikit-learn)   │ │
│  │  Anomaly Detection | Risk Scoring                  │ │
│  └────────────────────────────────────────────────────┘ │
│                          │                               │
│  ┌────────────────────────────────────────────────────┐ │
│  │              Data Layer                            │ │
│  │  MySQL (Flyway) | Redis (Rate Limiting)           │ │
│  └────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────┘
       │
       ↓
┌──────────────┐
│  Target API  │
│(OpenAI, etc) │
└──────────────┘
```

### How It Works

1. **Agent sends HTTP request** to `/api/v1/proxy` with headers:
   - `X-Agent-ID`: Agent identifier
   - `X-Target-URL`: Target API URL (e.g., `https://api.openai.com/v1/chat/completions`)

2. **Policy engine evaluates** the request:
   - URL pattern matching (allow/deny lists)
   - HTTP method restrictions
   - Rate limiting (requests per minute)
   - Content masking rules

3. **Approval workflow** triggers if policy requires approval:
   - High-risk operations (e.g., payment APIs, sensitive data access)
   - Manual approval by authorized users
   - Automatic execution after approval

4. **Request forwarded** to target API:
   - Full request/response logging
   - Token usage tracking
   - Cost calculation

5. **Response returned** to Agent with metadata:
   - Original response body
   - Token usage and cost information
   - Request ID for tracking

### Integration Example

```bash
# Instead of calling API directly:
curl https://api.openai.com/v1/chat/completions \
  -H "Authorization: Bearer sk-..." \
  -H "Content-Type: application/json" \
  -d '{"model": "gpt-4", "messages": [...]}'

# Route through AgentGuard:
curl http://localhost:8080/api/v1/proxy \
  -H "X-Agent-ID: agent-123" \
  -H "X-Target-URL: https://api.openai.com/v1/chat/completions" \
  -H "Authorization: Bearer sk-..." \
  -H "Content-Type: application/json" \
  -d '{"model": "gpt-4", "messages": [...]}'
```

**Benefits:**
- ✅ Minimal code changes to existing Agents
- ✅ Works with any HTTP API (OpenAI, Anthropic, custom APIs)
- ✅ Centralized policy enforcement
- ✅ Complete audit trail
- ✅ Real-time cost tracking
- ✅ Approval workflow for high-risk operations

## 🛠️ Tech Stack

### Backend
- **Framework**: Spring Boot 3.2, Spring Security 6.2
- **Language**: Java 21
- **ORM**: MyBatis-Plus 3.5, Flyway (migrations)
- **Database**: MySQL 8.0
- **Cache**: Redis 7.0
- **Auth**: JWT with Spring Security
- **HTTP Client**: Spring WebFlux
- **API Docs**: Springdoc OpenAPI (Swagger)

### Frontend
- **Framework**: Vue 3.4, TypeScript 5.0
- **Build Tool**: Vite 5.0
- **UI Library**: Element Plus 2.5
- **Charts**: ECharts 5.5
- **State Management**: Pinia
- **Routing**: Vue Router
- **HTTP Client**: Axios
- **Auto-import**: unplugin-auto-import, unplugin-vue-components

### Analytics
- **Framework**: FastAPI, Uvicorn
- **Language**: Python 3.11
- **ML Library**: scikit-learn (Isolation Forest)
- **Data Processing**: pandas, numpy
- **ORM**: SQLAlchemy
- **Database**: PyMySQL, Redis

## 📦 Project Structure

```
agent-guard/
├── backend/              # Java/Spring Boot API server (port 8080)
│   ├── src/main/java/com/agentguard/
│   │   ├── agent/           # Agent management
│   │   ├── policy/          # Policy engine
│   │   ├── proxy/           # HTTP proxy service
│   │   ├── approval/        # Approval workflow
│   │   ├── log/             # Request/response logging
│   │   ├── stats/           # Cost and usage statistics
│   │   ├── alert/           # Alert rules and notifications
│   │   ├── budget/          # Budget management
│   │   ├── user/            # User authentication
│   │   ├── security/        # JWT security
│   │   └── common/          # Shared utilities
│   └── src/main/resources/
│       ├── db/migration/    # Flyway database migrations
│       └── mapper/          # MyBatis XML mappers
├── frontend/             # Vue 3 web application (port 3000)
│   └── src/
│       ├── pages/           # Route-based pages
│       ├── api/             # API client modules
│       ├── stores/          # Pinia state management
│       ├── types/           # TypeScript definitions
│       └── utils/           # Utility functions
└── analytics/            # Python/FastAPI analytics service (port 8081)
    └── src/
        ├── api/             # FastAPI routes
        └── services/        # Analytics algorithms
```

## 🔐 Environment Variables

```bash
# Database
DB_HOST=localhost
DB_PORT=3306
DB_NAME=agent_guard
DB_USERNAME=root
DB_PASSWORD=your_password

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# Security
JWT_SECRET=your-jwt-secret-key-at-least-256-bits
ENCRYPTION_KEY=your-encryption-key-32-bytes

# Alerts
ALERT_DEFAULT_RECIPIENT=admin@example.com
ALERT_EMAIL_ENABLED=false
ALERT_EMAIL_FROM=noreply@example.com

# Application
APP_FRONTEND_URL=http://localhost:3000
```

## 📖 Documentation

- [Backend README](backend/README.md) - Backend service documentation
- [Frontend README](frontend/README.md) - Frontend application documentation
- [Analytics README](analytics/README.md) - Analytics service documentation
- [CLAUDE.md](CLAUDE.md) - Development guide for Claude Code

## 🤝 Contributing

We welcome contributions! Please follow the existing code patterns and conventions.

- 🐛 Report bugs via GitHub Issues
- 💡 Suggest features via GitHub Issues
- 📖 Improve documentation
- 🔧 Submit pull requests

## 📄 License

Copyright © 2026 AgentGuard. All rights reserved.

## 🌟 Star History

If you find this project useful, please give it a star! ⭐

## 📬 Contact

- GitHub Issues: [Report a bug](https://github.com/Calvin-Zhu01/agent-guard/issues)



# WAKE 威客任务平台

一个面向雇主和威客（自由职业者）的双向任务对接平台，支持任务发布、承接、交付、评价和支付等核心功能。

## 项目简介

WAKE 平台是一个全栈式威客任务管理系统，采用前后端分离架构。雇主可以在平台上发布任务并支付报酬，威客可以承接任务并完成交付。平台提供完善的任务流程管理、支付集成（支付宝）、评价体系和后台管理功能。

## 技术栈

### 后端

- **框架**: Spring Boot 3.x
- **数据库**: MySQL + MyBatis-Flex
- **认证**: Sa-Token
- **支付**: 支付宝开放平台
- **邮件**: JavaMail
- **API文档**: SpringDoc OpenAPI (Swagger)

### 前端

- **框架**: Vue 3
- **UI组件**: Element Plus
- **路由**: Vue Router
- **状态管理**: Pinia
- **HTTP客户端**: Axios

## 核心功能

### 用户角色

| 角色 | 描述 |
|------|------|
| EMPLOYER | 雇主，发布任务并支付报酬 |
| FREELANCER | 威客，承接并完成任务 |
| ADMIN | 管理员，负责平台管理 |

### 任务流程

1. **发布任务** - 雇主创建任务，填写标题、描述和预算
2. **承接任务** - 威客选择任务并承接
3. **提交交付** - 威客完成工作并提交交付说明
4. **确认/驳回** - 雇主审核交付成果
5. **双方评价** - 任务完成后双方互评
6. **支付报酬** - 雇主通过支付宝支付

### API 分组

- **认证接口** `/api/auth` - 注册、登录、密码管理
- **任务接口** `/api/tasks` - 任务 CRUD、承接、交付
- **承接记录** `/api/assignments` - 任务承接记录查询
- **评价接口** `/api/reviews` - 任务评价
- **支付接口** `/api/payments` - 支付宝支付、退款
- **管理接口** `/api/admin` - 后台用户、任务、评价、支付、统计

## 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Node.js 18+ (前端)
- pnpm (推荐) 或 npm

### 后端配置

1. 创建数据库:

```sql
CREATE DATABASE wake_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 配置 `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/wake_platform
    username: your_username
    password: your_password
  mail:
    host: smtp.your-mail.com
    username: your_email
    password: your_password

wake:
  admin:
    username: admin
    password: admin123
    email: admin@example.com
  alipay:
    app-id: your_app_id
    gateway-url: https://openapi.alipay.com/gateway.do
    private-key: your_private_key
    alipay-public-key: alipay_public_key
```

3. 启动后端:

```bash
cd WAKE-backend
./mvnw spring-boot:run
```

服务启动后访问: http://127.0.0.1:8080

### 前端配置

1. 安装依赖:

```bash
cd WAKE-frontend
pnpm install
```

2. 启动开发服务器:

```bash
pnpm run serve
```

访问: http://localhost:8081

## 项目结构

```
wake-platform/
├── WAKE-backend/
│   ├── src/main/java/com/wake/platform/
│   │   ├── common/          # 通用响应、异常处理
│   │   ├── config/         # 配置类
│   │   ├── controller/     # 控制器
│   │   ├── dto/            # 请求对象
│   │   ├── entity/         # 实体类
│   │   ├── enums/          # 枚举定义
│   │   ├── mapper/          # 数据访问层
│   │   ├── service/        # 业务逻辑
│   │   └── vo/              # 响应对象
│   ├── src/main/resources/
│   │   ├── db/             # 数据库脚本
│   │   └── application.yml # 配置文件
│   └── pom.xml
│
├── WAKE-frontend/
│   ├── src/
│   │   ├── api/            # API 请求封装
│   │   ├── components/     # 公共组件
│   │   ├── router/         # 路由配置
│   │   ├── store/          # 状态管理
│   │   ├── utils/          # 工具函数
│   │   ├── views/          # 页面组件
│   │   └── main.js        # 入口文件
│   └── package.json
│
└── LICENSE
```

## 测试

后端集成测试:

```bash
cd WAKE-backend
./scripts/run-full-tests.sh
```

## 许可证

MIT License - 查看 [LICENSE](./LICENSE) 文件了解详情。
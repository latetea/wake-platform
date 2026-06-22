# WAKE Freelancer Task Platform

A two-way task matching platform for employers and freelancers, supporting core functionalities such as task posting, acceptance, delivery, evaluation, and payment.

## Project Overview

The WAKE platform is a full-stack freelancer task management system built with a frontend-backend separation architecture. Employers can post tasks and pay compensation on the platform, while freelancers can accept tasks and complete deliveries. The platform provides comprehensive task workflow management, payment integration (Alipay), an evaluation system, and administrative backend functions.

## Technology Stack

### Backend

- **Framework**: Spring Boot 3.x
- **Database**: MySQL + MyBatis-Flex
- **Authentication**: Sa-Token
- **Payment**: Alipay Open Platform
- **Email**: JavaMail
- **API Documentation**: SpringDoc OpenAPI (Swagger)

### Frontend

- **Framework**: Vue 3
- **UI Components**: Element Plus
- **Routing**: Vue Router
- **State Management**: Pinia
- **HTTP Client**: Axios

## Core Features

### User Roles

| Role | Description |
|------|-------------|
| EMPLOYER | Employer who posts tasks and pays compensation |
| FREELANCER | Freelancer who accepts and completes tasks |
| ADMIN | Administrator responsible for platform management |

### Task Workflow

1. **Post Task** – Employer creates a task by entering a title, description, and budget
2. **Accept Task** – Freelancer selects and accepts a task
3. **Submit Delivery** – Freelancer completes the work and submits a delivery description
4. **Approve/Reject** – Employer reviews the delivered outcome
5. **Mutual Evaluation** – Both parties rate each other after task completion
6. **Payment** – Employer pays via Alipay

### API Groups

- **Authentication APIs** `/api/auth` – Registration, login, password management
- **Task APIs** `/api/tasks` – Task CRUD, acceptance, delivery
- **Assignment Records** `/api/assignments` – Query task acceptance records
- **Review APIs** `/api/reviews` – Task evaluations
- **Payment APIs** `/api/payments` – Alipay payment and refunds
- **Admin APIs** `/api/admin` – Backend management for users, tasks, reviews, payments, and statistics

## Quick Start

### Environment Requirements

- JDK 17+
- MySQL 8.0+
- Node.js 18+ (frontend)
- pnpm (recommended) or npm

### Backend Configuration

1. Create the database:

```sql
CREATE DATABASE wake_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Configure `application.yml`:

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

3. Start the backend:

```bash
cd WAKE-backend
./mvnw spring-boot:run
```

Access the service after startup: http://127.0.0.1:8080

### Frontend Configuration

1. Install dependencies:

```bash
cd WAKE-frontend
pnpm install
```

2. Start the development server:

```bash
pnpm run serve
```

Access at: http://localhost:8081

## Project Structure

```
wake-platform/
├── WAKE-backend/
│   ├── src/main/java/com/wake/platform/
│   │   ├── common/          # Common responses and exception handling
│   │   ├── config/         # Configuration classes
│   │   ├── controller/     # Controllers
│   │   ├── dto/            # Request objects
│   │   ├── entity/         # Entity classes
│   │   ├── enums/          # Enum definitions
│   │   ├── mapper/         # Data access layer
│   │   ├── service/        # Business logic
│   │   └── vo/             # Response objects
│   ├── src/main/resources/
│   │   ├── db/             # Database scripts
│   │   └── application.yml # Configuration file
│   └── pom.xml
│
├── WAKE-frontend/
│   ├── src/
│   │   ├── api/            # API request encapsulation
│   │   ├── components/     # Common components
│   │   ├── router/         # Routing configuration
│   │   ├── store/          # State management
│   │   ├── utils/          # Utility functions
│   │   ├── views/          # Page components
│   │   └── main.js         # Entry file
│   └── package.json
│
└── LICENSE
```

## Testing

Backend integration tests:

```bash
cd WAKE-backend
./scripts/run-full-tests.sh
```

## License

MIT License – See the [LICENSE](./LICENSE) file for details.
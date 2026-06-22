# WAKE Backend

Spring Boot backend for the WAKE freelancer task platform.

## Stack

- Spring Boot 3
- Sa-Token
- MyBatis-Flex
- PostgreSQL
- Caffeine
- Lombok
- Alipay sandbox SDK

## Run

This open-source snapshot does not ship real deployment credentials, callback domains, or demo business data.

1. Create PostgreSQL database `wake_platform`.
2. Execute `src/main/resources/db/schema.sql`.
3. Edit the placeholder values in `src/main/resources/application-dev.yml` before local startup. Example:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://127.0.0.1:5432/wake_platform
    username: your-db-user
    password: your-db-password
  mail:
    host: smtp.example.com
    port: 587
    username: your-mail-user
    password: your-mail-password

wake:
  admin:
    init-enabled: false
    username: admin
    password: choose-a-strong-password
    email: admin@example.com
  mail:
    from: no-reply@example.com
  alipay:
    app-id: your-app-id
    private-key: your-app-private-key
    alipay-public-key: your-alipay-public-key
    notify-url: http://127.0.0.1:8080/api/payments/alipay/notify
    return-url: http://127.0.0.1:3000/payments/result
```

`wake.alipay.private-key` 填应用私钥，`wake.alipay.alipay-public-key` 必须填支付宝公钥，不能填由应用私钥对应导出的应用公钥，否则支付查询和回调验签都会失败。

4. Start the service:

```bash
mvn spring-boot:run
```

Swagger UI 地址：`http://127.0.0.1:8080/swagger-ui.html`

## OpenAPI

仓库内保留了一份生成后的 OpenAPI 文档：[OpenAPI.json](/Users/ximing/code/Practicum-2026Summer/WAKE-Platform/WAKE-backend/docs/OpenAPI.json)。

Regenerate it after any API signature or route change:

```bash
./scripts/update-openapi.sh
```

## Testing

Quick checks stay on `mvn test` and do not write retained business fixtures into `wake_platform`.

Full integration testing writes and keeps fake data in the current `wake_platform` database:

```bash
./scripts/run-full-tests.sh
```

This command runs the `full-test` profile, executes HTTP and service integration tests against the current PostgreSQL database, stubs SMTP and Alipay calls, and leaves `testkeep_` / `TEST_KEEP_` data in place for later manual inspection.

Demo seed SQL with prebuilt accounts and business fixtures has been removed from the open-source tree. Recreate local fixtures through tests or your own scripts.

## Main API Groups

- `/api/auth`: register, login, logout, profile, password reset
- `/api/tasks`: task publish, query, accept, deliver, confirm, close
- `/api/assignments`: assignment reports
- `/api/reviews`: task reviews
- `/api/payments`: Alipay sandbox payment, notification, query, refund
- `/api/admin`: user, task, review, payment and platform stats management

Alipay sandbox configuration follows the official sandbox guide: https://opendocs.alipay.com/open/00dn7o?pathHash=c1e36251

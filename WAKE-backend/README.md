# 威客任务平台后端

基于 Spring Boot 3 的威客任务平台后端服务，提供用户认证、任务发布与承接、交付确认、评价、支付和后台管理能力。

## 技术栈

- Spring Boot 3
- Sa-Token
- MyBatis-Flex
- PostgreSQL
- Caffeine
- Lombok
- 支付宝沙箱 SDK

## 本地运行

开源仓库不包含真实部署凭证、回调域名和演示业务数据，请先补齐本地配置。

1. 创建 PostgreSQL 数据库 `wake_platform`。
2. 执行 `src/main/resources/db/schema.sql` 初始化表结构。
3. 启动前修改 `src/main/resources/application-dev.yml` 中的占位配置，例如：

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

`wake.alipay.private-key` 填应用私钥，`wake.alipay.alipay-public-key` 必须填写支付宝公钥，不能填写由应用私钥导出的应用公钥，否则支付查询和回调验签会失败。

4. 启动服务：

```bash
mvn spring-boot:run
```

Swagger UI 地址：`http://127.0.0.1:8080/swagger-ui.html`

## OpenAPI 文档

仓库内保留了一份生成后的 OpenAPI 文档：[OpenAPI.json](/Users/ximing/code/Practicum-2026Summer/WAKE-Platform-opensource/WAKE-backend/docs/OpenAPI.json)。

接口签名或路由变更后，执行以下脚本重新生成：

```bash
./scripts/update-openapi.sh
```

## 测试说明

`mvn test` 用于快速校验，不会向 `wake_platform` 保留业务测试数据。

完整集成测试会向当前 `wake_platform` 数据库写入并保留模拟数据：

```bash
./scripts/run-full-tests.sh
```

该命令会启用 `full-test` profile，执行 HTTP 与服务层集成测试，模拟 SMTP 和支付宝调用，并保留 `testkeep_` / `TEST_KEEP_` 前缀的数据，便于后续人工检查。

开源仓库已移除预置账号和业务样例 SQL。如需本地演示数据，请通过测试或自定义脚本自行构造。

## 主要接口分组

- `/api/auth`：注册、登录、登出、个人资料、密码重置
- `/api/tasks`：任务发布、查询、承接、交付、确认、关闭
- `/api/assignments`：承接记录查询
- `/api/reviews`：任务评价
- `/api/payments`：支付宝沙箱支付、回调、查询、退款
- `/api/admin`：用户、任务、评价、支付与平台统计管理

支付宝沙箱配置可参考官方文档：<https://opendocs.alipay.com/open/00dn7o?pathHash=c1e36251>

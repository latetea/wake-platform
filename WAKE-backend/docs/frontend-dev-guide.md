# WAKE 前端开发对接文档

本文档面向前端开发，基于当前后端实现整理。内容重点是联调时真正需要知道的接口规则、状态流、鉴权方式和页面开发建议。

## 1. 基本信息

- 后端默认地址：`http://127.0.0.1:8080`
- Swagger 地址：`http://127.0.0.1:8080/swagger-ui.html`
- OpenAPI 文件：[OpenAPI.json](/Users/ximing/code/Practicum-2026Summer/WAKE-Platform/WAKE-backend/OpenAPI.json)
- 统一接口前缀：`/api`

## 2. 统一响应格式

所有业务接口统一返回 JSON：

```json
{
  "code": 0,
  "message": "OK",
  "data": {},
  "timestamp": "2026-06-09T14:00:00+08:00"
}
```

约定：

- `code = 0` 表示成功
- `code != 0` 表示失败
- 前端优先根据 `code` 判断成功失败，不要只依赖 HTTP 状态码
- 常见错误码：
  - `400` 参数错误 / 业务状态不允许
  - `401` 未登录
  - `403` 无权限
  - `404` 数据不存在
  - `500` 服务端异常

分页响应统一为：

```json
{
  "records": [],
  "total": 100,
  "pageNum": 1,
  "pageSize": 10
}
```

## 3. 登录与鉴权

### 3.1 Token 使用方式

登录成功后返回：

```json
{
  "token": "xxx",
  "user": {
    "id": 1,
    "username": "test",
    "email": "a@b.com",
    "phone": "13800000000",
    "role": "EMPLOYER",
    "status": "ENABLED",
    "createdAt": "2026-06-09T12:00:00"
  }
}
```

后续请求在 header 中携带：

```http
Authorization: <token>
```

注意：

- 这里不是标准 `Bearer <token>`，而是直接传 token 字符串
- 未登录访问受保护接口时，后端返回 `401`

### 3.2 不需要登录的接口

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/password-reset/code`
- `POST /api/auth/password-reset`
- `POST /api/payments/alipay/notify`

其他 `/api/**` 接口默认都需要登录。

## 4. 用户角色与前端路由建议

角色枚举：

- `ADMIN` 管理员
- `EMPLOYER` 雇主
- `FREELANCER` 威客

建议前端登录后立即根据 `user.role` 做界面分流：

- `ADMIN`：进入管理后台
- `EMPLOYER`：进入雇主工作台
- `FREELANCER`：进入威客工作台

用户状态枚举：

- `ENABLED`
- `DISABLED`

若用户被禁用，后续任意受保护接口都会失败，前端应跳回登录页并提示。

## 5. 核心业务状态

### 5.1 任务状态 `TaskStatus`

- `OPEN` 待承接
- `IN_PROGRESS` 进行中
- `DELIVERED` 已交付，等待雇主确认
- `COMPLETED` 已完成
- `CLOSED` 已关闭

### 5.2 交付状态 `DeliveryStatus`

- `NOT_DELIVERED` 未交付
- `DELIVERED` 已交付
- `CONFIRMED` 已确认

### 5.3 支付状态 `PaymentStatus`

- `PENDING` 待支付
- `PAID` 已支付
- `REFUND_PENDING` 退款中
- `REFUNDED` 已退款
- `FAILED` 失败

## 6. 实际业务流

### 6.1 雇主发任务

1. 雇主注册/登录
2. 调用 `POST /api/tasks` 创建任务
3. 任务初始状态为 `OPEN`

### 6.2 威客接任务

1. 威客浏览任务列表 `GET /api/tasks`
2. 调用 `POST /api/tasks/{id}/accept`
3. 接单成功后：
   - 任务状态变为 `IN_PROGRESS`
   - 任务只允许一个威客承接

### 6.3 威客交付

1. 只有承接该任务的威客可以调用 `POST /api/tasks/{id}/deliver`
2. 成功后：
   - 任务状态变为 `DELIVERED`
   - 承接记录状态变为 `DELIVERED`

### 6.4 雇主确认或拒绝交付

雇主确认：

- 调用 `POST /api/tasks/{id}/confirm-delivery`
- 成功后：
  - 任务状态变为 `COMPLETED`
  - 承接状态变为 `CONFIRMED`

雇主拒绝：

- 调用 `POST /api/tasks/{id}/reject-delivery`
- 成功后：
  - 任务状态回到 `IN_PROGRESS`
  - 承接状态回到 `NOT_DELIVERED`

### 6.5 评价

- 只有 `COMPLETED` 状态的任务允许评价
- 雇主和威客都可以评价
- 每个人对同一任务只能评价一次

### 6.6 支付

当前后端实现中，支付创建条件是：

- 只有雇主可以发起支付
- 只能支付自己的任务
- 任务必须已经是 `COMPLETED`
- 同一个任务只允许出现一条成功支付记录

调用 `POST /api/payments/tasks/{taskId}` 后，后端返回：

- `payment`：支付记录
- `paymentForm`：支付宝表单 HTML 字符串

前端需要把 `paymentForm` 插入页面并提交，或在新窗口中渲染它。

## 7. 前端页面与接口映射

### 7.1 登录注册

#### 注册

`POST /api/auth/register`

请求体：

```json
{
  "username": "user01",
  "password": "123456",
  "email": "user01@test.com",
  "phone": "13800000000",
  "role": "EMPLOYER"
}
```

说明：

- `role` 只能传 `EMPLOYER` 或 `FREELANCER`
- 不允许注册 `ADMIN`

#### 登录

`POST /api/auth/login`

请求体：

```json
{
  "username": "user01",
  "password": "123456"
}
```

#### 当前用户信息

`GET /api/auth/me`

#### 更新个人资料

`PUT /api/auth/me`

#### 修改密码

`PUT /api/auth/password`

#### 发送找回密码验证码

`POST /api/auth/password-reset/code`

#### 重置密码

`POST /api/auth/password-reset`

### 7.2 任务大厅页

#### 公共任务列表

`GET /api/tasks`

查询参数：

- `title`
- `status`
- `startDate`
- `endDate`
- `minBudget`
- `maxBudget`
- `pageNum`
- `pageSize`

示例：

```http
GET /api/tasks?status=OPEN&pageNum=1&pageSize=10
```

#### 任务详情

`GET /api/tasks/{id}`

### 7.3 雇主端

#### 我的任务列表

`GET /api/tasks/mine/employer`

支持和公共任务列表相同的查询参数。

#### 创建任务

`POST /api/tasks`

```json
{
  "title": "Logo 设计",
  "description": "需要科技风 logo",
  "budget": 500.00
}
```

#### 修改任务

`PUT /api/tasks/{id}`

限制：

- 只有任务所有者可以修改
- 只有 `OPEN` 状态可以修改

#### 关闭任务

`POST /api/tasks/{id}/close`

```json
{
  "reason": "暂时取消需求"
}
```

限制：

- 已完成任务不能关闭

#### 确认交付

`POST /api/tasks/{id}/confirm-delivery`

#### 拒绝交付

`POST /api/tasks/{id}/reject-delivery`

```json
{
  "reason": "请补充源文件"
}
```

### 7.4 威客端

#### 我的任务列表

`GET /api/tasks/mine/freelancer`

#### 承接任务

`POST /api/tasks/{id}/accept`

限制：

- 只有威客可以承接
- 只能承接 `OPEN` 状态任务
- 一个任务只能被承接一次

#### 提交交付

`POST /api/tasks/{id}/deliver`

```json
{
  "deliveryNote": "作品链接：https://example.com/file.zip"
}
```

限制：

- 只有承接该任务的威客可以交付
- 只有 `IN_PROGRESS` 状态才可交付

### 7.5 承接记录页

#### 查询承接记录

`GET /api/assignments`

查询参数：

- `taskId`
- `freelancerId`
- `pageNum`
- `pageSize`

#### 查询当前威客自己的承接记录

`GET /api/assignments/mine`

### 7.6 评价模块

#### 新增评价

`POST /api/reviews`

```json
{
  "taskId": 1,
  "content": "沟通顺畅，交付及时",
  "score": 5
}
```

#### 评价列表

`GET /api/reviews`

查询参数：

- `taskId`
- `reviewerId`
- `revieweeId`
- `pageNum`
- `pageSize`

### 7.7 支付模块

#### 创建支付单

`POST /api/payments/tasks/{taskId}`

返回示例：

```json
{
  "code": 0,
  "message": "OK",
  "data": {
    "payment": {
      "id": 1,
      "taskId": 2,
      "employerId": 10,
      "freelancerId": 20,
      "orderNo": "WAKE1717920000000abcd1234",
      "alipayTradeNo": null,
      "amount": 500.00,
      "status": "PENDING",
      "paidAt": null,
      "refundedAt": null
    },
    "paymentForm": "<form>...</form>"
  },
  "timestamp": "2026-06-09T14:00:00+08:00"
}
```

前端处理建议：

1. 取出 `paymentForm`
2. 写入一个新页面或新窗口 DOM
3. 自动提交表单到支付宝

#### 支付记录列表

`GET /api/payments`

查询参数：

- `taskId`
- `status`
- `pageNum`
- `pageSize`

#### 支付记录详情

`GET /api/payments/{id}`

#### 主动同步支付状态

`POST /api/payments/{id}/sync`

用途：

- 前端从支付宝回跳后，可以主动调用一次，刷新支付状态

#### 退款

`POST /api/payments/{id}/refund?reason=xxx`

## 8. 管理后台接口

### 用户管理

- `GET /api/admin/users`
- `PUT /api/admin/users/{id}/status`

筛选参数：

- `role`
- `status`
- `keyword`
- `pageNum`
- `pageSize`

### 任务管理

- `GET /api/admin/tasks`

### 评价管理

- `GET /api/admin/reviews`

### 支付管理

- `GET /api/admin/payments`

### 平台统计

- `GET /api/admin/stats`

返回字段：

- `userCount`
- `employerCount`
- `freelancerCount`
- `taskCount`
- `openTaskCount`
- `inProgressTaskCount`
- `completedTaskCount`
- `closedTaskCount`
- `paidAmount`
- `paidCount`
- `refundedCount`

## 9. 前端联调注意事项

### 9.1 状态驱动按钮显隐

建议前端按状态控制操作按钮：

- `OPEN`
  - 雇主可编辑、关闭
  - 威客可承接
- `IN_PROGRESS`
  - 威客可提交交付
- `DELIVERED`
  - 雇主可确认交付、拒绝交付
- `COMPLETED`
  - 双方可评价
  - 雇主可支付
- `CLOSED`
  - 只读展示

### 9.2 错误提示

后端很多业务限制直接通过 `message` 返回中文提示，前端可以直接 toast 展示，例如：

- `任务不可承接`
- `只有承接威客可以交付`
- `任务完成后才可以评价`
- `雇主确认交付后才能支付`

### 9.3 日期格式

- 查询日期 `startDate` / `endDate` 使用 `YYYY-MM-DD`
- 返回时间一般是 ISO 风格字符串，前端自行格式化展示

### 9.4 手机号校验

注册和修改资料时，手机号规则为中国大陆 11 位手机号；允许传空字符串。

### 9.5 支付实现方式

当前后端返回的是支付宝页面支付表单 HTML，不是二维码链接，也不是纯支付 URL。前端不要把它当普通字符串展示，需要按 HTML 表单处理。

## 10. 推荐开发顺序

建议前端按下面顺序开发：

1. 登录 / 注册 / 获取当前用户
2. 公共任务大厅
3. 雇主任务管理
4. 威客接单与交付
5. 评价模块
6. 支付模块
7. 管理后台

这样可以尽快打通最核心的主流程。

## 11. 已知实现口径

以下是当前后端的真实行为，前端以此为准：

- 支付创建依赖任务状态 `COMPLETED`
- `logout` 接口也需要登录后调用
- `Authorization` 头直接传 token，不加 `Bearer `
- 支付异步通知接口给支付宝使用，前端无需直接调用
- 支付成功不会自动推送给前端，前端回跳后建议主动调用 `POST /api/payments/{id}/sync`

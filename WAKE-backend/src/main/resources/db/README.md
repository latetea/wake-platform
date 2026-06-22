# 数据库说明

建议使用 PostgreSQL 14 或更高版本。

```sql
create database wake_platform;
```

创建数据库后，先执行当前目录下的 `schema.sql`，再启动威客任务平台后端服务。

如果你将 `wake.admin.init-enabled` 设置为 `true`，且配置中的管理员用户名尚不存在，系统会在首次启动时自动创建管理员账号：

```yaml
wake:
  admin:
    username: admin
    password: choose-a-strong-password
    email: admin@example.com
```

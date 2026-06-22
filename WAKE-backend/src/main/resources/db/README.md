# Database

Use PostgreSQL 14+.

```sql
create database wake_platform;
```

Then run `schema.sql` against the database before starting the application.

The first startup can create an administrator if you set `wake.admin.init-enabled: true` and the configured username does not already exist:

```yaml
wake:
  admin:
    username: admin
    password: choose-a-strong-password
    email: admin@example.com
```

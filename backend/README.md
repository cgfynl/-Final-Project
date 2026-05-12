# FinallyHome Mall Backend

Spring Boot 3 + MySQL 8 + MyBatis Plus + JWT backend for the course mall project.

## Run in IntelliJ IDEA

1. Open the `backend` folder in IDEA.
2. Wait for Maven dependencies to import.
3. Make sure MySQL is running and create/configure the database:

```sql
CREATE DATABASE IF NOT EXISTS finallyhome_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

4. Update `src/main/resources/application.yml` if your MySQL password is not `123456`.
5. Run `com.finallyhome.mall.MallApplication`.

The service starts at `http://localhost:8080`.

## Demo Accounts

The app seeds demo data on first startup:

- Admin: `admin / admin123`
- User: `user / user123`

## Main APIs

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/auth/me`
- `GET /api/categories`
- `GET /api/products`
- `GET /api/products/{id}`
- `GET|POST|PUT|DELETE /api/cart`
- `POST|GET /api/orders`
- `POST /api/orders/{id}/pay`
- `GET|POST|PUT|DELETE /api/admin/**`

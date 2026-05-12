# FinallyHome Mall

前后端分离商城系统，适用于《Web框架技术》期末大作业演示。

## Project Structure

```text
backend/   Spring Boot 3 + MySQL 8 + MyBatis Plus + JWT
frontend/  Vue3 + Vite + Vue Router + Pinia + Element Plus
docs/      实验报告素材预留目录
```

## Backend

Use IntelliJ IDEA to open the `backend` folder, import Maven dependencies, then run:

```text
com.finallyhome.mall.MallApplication
```

Default configuration:

- API: `http://localhost:8080`
- Database: `finallyhome_mall`
- MySQL username: `root`
- MySQL password: `cgf030804`

If your MySQL password is different, update `backend/src/main/resources/application.yml`.

## Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Demo Accounts

- Admin: `admin / admin123`
- User: `user / user123`

# 项目协作指南

## 用户信息

- 用户称呼：陈CCC。
- 用户希望说明使用中文，格式清晰。

## 项目概览

- 项目名：FinallyHome Mall。
- 项目性质：前后端分离的商城系统，面向《Web 框架技术》期末大作业演示。
- 主要功能：商品浏览、商品详情、购物车、下单、模拟支付、用户登录注册、后台分类/商品/用户/订单管理。
- 目录结构：
  - `backend/`：Spring Boot 后端。
  - `frontend/`：Vue 3 前端。
  - `docs/`：实验报告素材预留目录。

## 后端

- 技术栈：Java 17、Spring Boot 3.3.5、Spring Web、Spring Security、Spring Validation、MyBatis Plus、MySQL 8、JWT、BCrypt。
- 启动入口：`backend/src/main/java/com/finallyhome/mall/MallApplication.java`。
- 默认端口：`8080`。
- 配置文件：`backend/src/main/resources/application.yml`。
- 数据库：`finallyhome_mall`，连接地址默认带 `createDatabaseIfNotExist=true`。
- 数据库账号默认从环境变量读取：
  - `MYSQL_USER`，默认 `root`。
  - `MYSQL_PASSWORD`，默认 `cgf030804`。
  - `JWT_SECRET`，默认是演示用密钥。
- 表结构：`backend/src/main/resources/schema.sql` 会创建 `users`、`categories`、`products`、`cart_items`、`orders`、`order_items`。
- 手工初始化参考：`backend/src/main/resources/sql/init.sql`。
- 首次启动会通过 `DataInitializer` 填充演示账号、分类和商品数据，密码由 BCrypt 生成。
- 演示账号：
  - 管理员：`admin / admin123`。
  - 普通用户：`user / user123`。

## 后端代码组织

- `controller/`：REST API 入口。
- `service/`：业务逻辑。
- `entity/`：MyBatis Plus 实体，字段多为 public，依赖下划线转驼峰配置。
- `mapper/`：MyBatis Plus `BaseMapper`。
- `dto/`：登录注册、购物车、订单、分类、商品等 record DTO。
- `security/`：Spring Security、JWT 生成解析、认证过滤器、当前用户工具。
- `common/`：统一响应 `ApiResponse` 和全局异常处理。
- `config/`：分页插件、数据初始化等配置。

## 后端接口

- 认证：
  - `POST /api/auth/login`
  - `POST /api/auth/register`
  - `GET /api/auth/me`
- 商品与分类：
  - `GET /api/categories`
  - `GET /api/products`
  - `GET /api/products/{id}`
- 购物车：
  - `GET /api/cart`
  - `POST /api/cart`
  - `PUT /api/cart`
  - `DELETE /api/cart?productId=...`
  - `DELETE /api/cart/clear`
- 订单：
  - `POST /api/orders`
  - `GET /api/orders`
  - `GET /api/orders/{id}`
  - `POST /api/orders/{id}/pay`
- 后台：
  - `GET|POST|PUT|DELETE /api/admin/categories`
  - `GET|POST|PUT /api/admin/products`
  - `PUT /api/admin/products/{id}/status`
  - `GET /api/admin/users`
  - `PUT /api/admin/users/{id}/status`
  - `GET /api/admin/orders`

## 后端业务规则

- 公开接口：登录、注册、商品分类查询、商品查询。
- 其他接口需要 JWT 登录。
- `/api/admin/**` 需要 `ADMIN` 角色。
- JWT 从请求头 `Authorization: Bearer <token>` 读取。
- 用户状态必须是 `ACTIVE` 才能登录或通过过滤器认证。
- 商品前台只展示 `ON_SHELF` 状态。
- 商品分页默认第 1 页、每页 8 条，最大每页 50 条。
- 商品排序参数：`priceAsc`、`priceDesc`、`sales`，默认按创建时间倒序。
- 购物车数量会归一到 1 至 99，并校验库存。
- 下单来自当前用户购物车：创建订单、写入订单明细、扣减库存、增加销量、清空购物车。
- 支付是模拟支付：订单从 `UNPAID` 改为 `PAID`，记录 `paidAt`。
- 管理员账号不能被禁用。

## 前端

- 技术栈：Vue 3、TypeScript、Vite、Vue Router、Pinia、Element Plus、Axios。
- 前端目录：`frontend/`。
- 默认端口：`5173`。
- Vite 代理：`/api` 转发到 `http://localhost:8080`。
- 入口文件：`frontend/src/main.ts`。
- 根组件：`frontend/src/App.vue`，包含顶部导航、登录状态、后台入口和页面容器。
- 全局样式：`frontend/src/styles.css`。
- HTTP 封装：`frontend/src/api/http.ts`。
  - `baseURL` 是 `/api`。
  - 请求自动带 `mall_token`。
  - 响应统一拆出 `ApiResponse.data`。
  - 后端 `success=false` 或网络错误时用 Element Plus 消息提示。
- 本地存储键：
  - `mall_token`
  - `mall_user`

## 前端路由与页面

- `/`：首页，包含商城介绍和紧凑商品列表。
- `/login`：登录与注册。
- `/products`：商品列表，支持分类、关键词、排序和分页。
- `/products/:id`：商品详情，可加入购物车。
- `/cart`：购物车，需要登录。
- `/orders`：订单列表与支付，需要登录。
- `/admin`：后台布局，需要登录且是管理员。
- `/admin/products`：后台商品管理。
- `/admin/categories`：后台分类管理。
- `/admin/users`：后台用户管理。
- `/admin/orders`：后台订单查看。

## 前端状态管理

- `frontend/src/stores/auth.ts`：
  - 保存 token 和用户信息。
  - 提供 `login`、`register`、`fetchMe`、`logout`。
  - `isLogin` 依赖 token 和用户信息。
  - `isAdmin` 判断用户角色是否为 `ADMIN`。
- `frontend/src/stores/cart.ts`：
  - 保存购物车条目和总金额。
  - 提供 `fetchCart`、`add`、`update`、`remove`。

## 运行方式

- 后端：
  - 推荐用 IntelliJ IDEA 打开 `backend/`，导入 Maven 依赖。
  - 确认 MySQL 可用后运行 `com.finallyhome.mall.MallApplication`。
  - 也可以在 `backend/` 下使用 Maven/Spring Boot 命令运行。
- 前端：
  - 进入 `frontend/`。
  - 首次运行：`npm install`。
  - 开发服务：`npm run dev`。
  - 构建检查：`npm run build`。
  - 访问：`http://localhost:5173`。

## 开发注意事项

- 代码里已有中文内容，编辑中文文件时保持 UTF-8 编码；PowerShell 直接显示时可能出现乱码，不代表源文件一定不是 UTF-8。
- 不要把 `frontend/node_modules/`、`frontend/dist/`、日志文件或 `tsconfig.tsbuildinfo` 当作需要人工维护的源码。
- 前端调用后端时优先走 `frontend/src/api/http.ts` 的 `http` 实例，不要绕过统一拦截器。
- 新增前端登录保护页面时，在路由 `meta` 中设置 `requiresAuth`；管理员页面还要设置 `requiresAdmin`。
- 新增后台接口时注意 Spring Security 中 `/api/admin/**` 已按 `ADMIN` 角色保护。
- 后端返回值尽量继续使用 `ApiResponse.ok(...)` 和 `ApiResponse.fail(...)` 的统一结构。
- MyBatis Plus 已开启下划线转驼峰，数据库字段如 `created_at` 对应 Java 字段 `createdAt`。
- 购物车、订单等涉及库存和金额的逻辑在 service 层处理，涉及多步写库时保持事务。
- 当前目录不是 Git 仓库，不能依赖 `git status` 判断改动。

## 验证建议

- 后端改动后，至少启动 Spring Boot 应用，确认数据库连接、表初始化和接口启动正常。
- 前端改动后，在 `frontend/` 下运行 `npm run build`。
- 涉及前后端联调时，同时启动后端 `8080` 和前端 `5173`，用演示账号检查登录、浏览商品、加购、下单、支付和后台管理流程。

# 在线商城 Online Shopping Web

基于 Vue 3、Spring Boot 3 和 MySQL 的前后端分离商城项目。系统将用户划分为 `CUSTOMER`（顾客）和 `SALES`（销售）两种角色，分别提供购物流程与经营管理功能。
学号：202430450322
姓名：陈一畅

## 角色功能

### 顾客

- 注册、登录和退出登录。
- 浏览、搜索和查看商品详情。
- 将商品加入购物车，结算时创建订单。
- 在模拟付款页完成付款，并通过邮件接收订单确认。
- 查看订单状态、商品明细和全部历史订单。
- 商品详情浏览行为会写入客户浏览日志。

### 销售

- 商品目录管理：发布、编辑、删除、查询商品。
- 查看全部订单并更新订单状态。
- 取消订单时自动恢复对应商品库存。
- 查看销售总额、有效订单、客户数量和商品数量。
- 查看近 7 天销售统计。
- 查看客户列表、消费金额、订单数量和浏览次数。
- 查看单个客户的购买记录和浏览日志。
- 启用或停用客户账号。

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 前端 | Vue 3、Vite 5、Vue Router 4、Pinia 2、Axios |
| 后端 | Java 17、Spring Boot 3.2、Spring MVC、Spring Data JPA |
| 认证 | JWT、BCrypt |
| 邮件 | Spring Mail、SMTP |
| 数据库 | MySQL 8、Hibernate |
| 构建 | Maven、npm |

## 系统架构

```mermaid
flowchart LR
    C[顾客] --> V[Vue 3 前端]
    S[销售] --> V
    V -->|JWT + 角色权限| A[Spring Boot API]
    A --> DB[(MySQL)]
    A --> U[uploads 图片目录]
    A --> M[SMTP 邮件服务]
```

前端根据用户角色展示不同导航和页面；后端拦截器会校验 JWT、账号状态和角色权限，不能只依靠前端隐藏入口。

## 项目结构

```text
online-shopping-web/
├─ backend/
│  ├─ src/main/java/com/example/ecommerce/
│  │  ├─ common/           # 统一响应与异常处理
│  │  ├─ config/           # 鉴权、跨域、上传路径、初始化数据
│  │  ├─ controller/       # 顾客、商品、订单和销售 API
│  │  ├─ dto/              # 登录、购物车、统计和客户活动 DTO
│  │  ├─ entity/           # 用户、角色、商品、订单、日志实体
│  │  └─ repository/       # JPA Repository、业务 Service、JWT
│  ├─ src/main/resources/application.yml
│  └─ pom.xml
├─ frontend/
│  ├─ src/router/          # 页面路由与角色守卫
│  ├─ src/store/           # 登录账号、JWT 和角色状态
│  └─ src/views/           # 顾客页面与销售后台
└─ uploads/                # 商品图片
```

## 快速开始

### 1. 环境要求

- JDK 17 或更高版本
- Maven 3.8+
- Node.js 18+
- MySQL 8+

### 2. 创建数据库

```sql
CREATE DATABASE `online-shopping`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

启动时 Hibernate 会自动创建或更新数据表，当前配置为：

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

### 3. 配置数据库

默认连接为 `localhost:3306/online-shopping`。推荐通过环境变量配置：

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "你的数据库密码"
$env:JWT_SECRET = "请替换为长度足够且随机的密钥"
```

也可以直接修改 `backend/src/main/resources/application.yml`。

### 4. 启动后端

在项目根目录执行：

```bash
mvn -f backend/pom.xml spring-boot:run
```

后端默认地址为 `http://localhost:8080`。

### 5. 启动前端

另开终端：

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 `http://localhost:5173`。

### 6. 默认销售账号

首次启动时，如果数据库中不存在该账号，系统会自动创建：

| 用户名 | 密码 | 角色 |
| --- | --- | --- |
| `sales` | `Sales@123456` | `SALES` |

默认账号可通过 `application.yml` 中的 `app.default-sales` 配置修改，也可以使用环境变量：

```powershell
$env:DEFAULT_SALES_ENABLED = "true"
$env:DEFAULT_SALES_USERNAME = "sales"
$env:DEFAULT_SALES_PASSWORD = "Sales@123456"
$env:DEFAULT_SALES_EMAIL = "sales@example.com"
```

> 部署前必须修改默认销售密码。前台注册接口始终创建 `CUSTOMER` 账号，不允许公开注册销售账号。

## 页面说明

| 路径 | 页面 | 角色 |
| --- | --- | --- |
| `/` | 商品列表与搜索 | 全部用户 |
| `/products/:id` | 商品详情 | 全部用户 |
| `/login` | 顾客注册与所有角色登录 | 未登录用户 |
| `/cart` | 购物车 | 顾客 |
| `/payment/:id` | 模拟付款与邮件确认 | 顾客 |
| `/orders` | 订单状态与历史 | 顾客 |
| `/sales` | 销售概览、商品、订单、客户管理 | 销售 |
| `/add-product` | 新增或编辑商品 | 销售 |

## 核心业务流程

### 顾客购买流程

```mermaid
sequenceDiagram
    participant C as 顾客
    participant F as 前端
    participant O as OrderService
    participant DB as MySQL
    participant M as 邮件服务

    C->>F: 浏览或搜索商品
    F->>DB: 记录浏览日志
    C->>F: 加入购物车
    F->>O: 创建订单
    O->>DB: 原子扣减库存
    O->>DB: 保存待付款订单
    C->>F: 模拟付款
    F->>O: POST /orders/{id}/pay
    O->>DB: 更新为 PAID
    O->>M: 发送订单确认邮件
    M-->>C: 邮件通知
```

当前支付为模拟支付：不会调用支付宝、微信支付或银行卡接口。付款按钮会把订单从 `PENDING_PAYMENT` 更新为 `PAID`，然后尝试发送邮件。

### 订单状态

| 状态 | 含义 |
| --- | --- |
| `PENDING_PAYMENT` | 待付款 |
| `PAID` | 已付款 |
| `SHIPPED` | 已发货 |
| `COMPLETED` | 已完成 |
| `CANCELLED` | 已取消 |

销售修改订单状态。订单首次变为 `CANCELLED` 时，系统会恢复订单商品库存。

## 邮件配置

本地开发默认关闭真实邮件发送，付款后在日志中输出模拟邮件内容：

```yaml
app:
  email:
    enabled: false
```

启用真实 SMTP：

```powershell
$env:MAIL_ENABLED = "true"
$env:MAIL_HOST = "smtp.example.com"
$env:MAIL_PORT = "587"
$env:MAIL_USERNAME = "noreply@example.com"
$env:MAIL_PASSWORD = "你的 SMTP 授权码"
$env:MAIL_AUTH = "true"
$env:MAIL_STARTTLS = "true"
```

QQ 邮箱使用 SSL 的配置示例：

```powershell
$env:MAIL_ENABLED = "true"
$env:MAIL_HOST = "smtp.qq.com"
$env:MAIL_PORT = "465"
$env:MAIL_USERNAME = "你的QQ邮箱地址"
$env:MAIL_PASSWORD = "QQ邮箱SMTP授权码"
$env:MAIL_AUTH = "true"
$env:MAIL_SSL_ENABLED = "true"
$env:MAIL_STARTTLS = "false"
```

QQ 邮箱授权码需要在“QQ邮箱 → 设置 → 账号与安全 → 安全设置 → SMTP 服务”中生成，不是 QQ 登录密码。

顾客注册时填写的邮箱用于接收订单确认。付款成功但邮件发送失败时，订单仍保持已付款状态，接口会返回邮件发送失败提示。

## API 一览

接口前缀为 `http://localhost:8080/api`。受保护接口使用：

```http
Authorization: Bearer <JWT>
```

### 认证

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/auth/register` | 公开 | 注册顾客 |
| POST | `/auth/login` | 公开 | 登录，返回 token、用户名和角色 |
| POST | `/auth/logout` | 公开 | 退出登录提示，前端清除本地 JWT |

登录返回示例：

```json
{
  "code": 200,
  "data": {
    "token": "<JWT>",
    "username": "customer",
    "role": "CUSTOMER"
  }
}
```

### 商品

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/products?keyword=关键词` | 公开 | 商品列表和搜索 |
| GET | `/products/{id}` | 公开 | 商品详情，顾客访问时记录浏览日志 |
| POST | `/products` | 销售 | 新增商品 |
| PUT | `/products/{id}` | 销售 | 修改商品 |
| DELETE | `/products/{id}` | 销售 | 删除商品 |
| POST | `/upload/image` | 销售 | 上传商品图片 |

### 顾客购物

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/cart` | 顾客 | 加入购物车 |
| GET | `/cart` | 顾客 | 购物车列表和金额 |
| DELETE | `/cart/{id}` | 顾客 | 删除购物车条目 |
| POST | `/orders` | 顾客 | 从购物车创建订单 |
| GET | `/orders` | 顾客 | 当前顾客订单历史 |
| GET | `/orders/{id}` | 顾客 | 当前顾客订单详情 |
| POST | `/orders/{id}/pay` | 顾客 | 模拟付款并发送确认邮件 |

### 销售管理

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/sales/stats` | 销售 | 汇总统计与近 7 天销售数据 |
| GET | `/sales/orders` | 销售 | 全部订单 |
| PUT | `/sales/orders/{id}/status` | 销售 | 修改订单状态 |
| GET | `/sales/customers` | 销售 | 客户列表与消费汇总 |
| GET | `/sales/customers/{id}` | 销售 | 客户购买与浏览日志 |
| PUT | `/sales/customers/{id}/status` | 销售 | 启用或停用客户 |

修改订单状态请求：

```http
PUT /api/sales/orders/1/status
Authorization: Bearer <销售 JWT>
Content-Type: application/json

{
  "status": "SHIPPED"
}
```

启用或停用客户：

```http
PUT /api/sales/customers/2/status
Authorization: Bearer <销售 JWT>
Content-Type: application/json

{
  "enabled": false
}
```

## 数据模型

| 表 | 作用 |
| --- | --- |
| `user` | 用户账号、角色、启用状态和联系方式 |
| `product` | 商品、价格、库存与图片 |
| `cart` | 顾客购物车 |
| `orders` | 订单主表与状态 |
| `order_item` | 订单商品快照、数量与成交价 |
| `browse_log` | 顾客浏览商品记录 |

新增字段：

- `user.role`：`CUSTOMER` 或 `SALES`
- `user.enabled`：客户账号是否可用
- `order_item.product_name`：下单时的商品名称快照
- `browse_log.product_name`：浏览时的商品名称快照

## 构建部署

构建后端：

```bash
mvn -f backend/pom.xml clean package
```

构建前端：

```bash
cd frontend
npm run build
```

产物：

- 后端：`backend/target/ecommerce-0.0.1-SNAPSHOT.jar`
- 前端：`frontend/dist/`

从项目根目录启动后端：

```bash
java -jar backend/target/ecommerce-0.0.1-SNAPSHOT.jar
```

## 当前限制

- 支付流程为模拟支付，尚未接入真实支付平台及支付回调签名校验。
- JWT 退出后由前端清除本地令牌；当前未实现服务端 Token 黑名单。
- 销售账号通过启动配置创建，尚未提供独立的销售账号管理后台。
- 商品删除不会删除历史订单；订单明细通过商品名称和价格快照保留购买记录。
- 生产环境应使用环境变量管理数据库密码、JWT 密钥和 SMTP 凭据。

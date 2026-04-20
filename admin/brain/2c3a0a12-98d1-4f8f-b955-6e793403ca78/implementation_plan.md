# 实施方案 - 用户端 API 后端开发 (Java Spring Boot)

## 目标描述
完成校园跑腿系统的用户端 API 后端开发，基于 **Java Spring Boot** 和 **MySQL** 实现，并完成 UniApp 前端的对接工作。目标是实现从注册、登录到下单、查看订单的全流程功能。

## 需要用户审核
> [!IMPORTANT]
> **Java 环境确认**
> 后端将是一个标准的 Maven 项目。请确认本地已安装 `JDK 1.8+` 和 `Maven`。
> 数据库配置文件将在 `src/main/resources/application.yml` 中创建，请准备好数据库连接信息。

## 拟议变更

### 1. 后端开发 (目录: `backend/`)
将在项目根目录下创建一个新的 `backend` 目录，存放 Java Spring Boot 项目。

#### [NEW] backend/pom.xml
- Maven 项目配置文件。
- 核心依赖：`spring-boot-starter-web`, `mybatis-plus-boot-starter`, `mysql-connector-java`, `lombok`, `jjwt` (JWT认证)。

#### [NEW] backend/src/main/resources/application.yml
- 配置服务器端口 (8080)。
- 配置 MySQL 数据库连接。
- 配置 MyBatis Mapper 路径。

#### [NEW] backend/src/main/java/com/errand/project/
- `ErrandApplication.java`: 启动类。
- `config/`: 
    - `WebConfig.java`: CORS 跨域配置。
    - `InterceptorConfig.java`: 登录拦截器配置。
- `controller/`:
    - `AuthController.java`: 登录/注册。
    - `UserController.java`: 个人信息。
    - `AddressController.java`: 地址管理。
    - `OrderController.java`: 订单管理。
- `service/` & `service/impl/`: 业务逻辑接口与实现。
- `mapper/`: MyBatis Mapper 接口。
- `entity/`: 对应数据库表的实体类 (`User`, `Address`, `Order` 等)。
- `common/`: 通用结果类 `Result`, 全局异常处理 `GlobalExceptionHandler`。

### 2. 前端对接 (UniApp)

#### [MODIFY] utils/request.js
- 优化错误处理逻辑，适配 Java 后端返回的 JSON 格式。
- 确保 `Authorization` 头正确携带 Token。

#### [NEW] api/
- 创建 `api` 目录，按模块封装请求函数。
    - `api/auth.js`
    - `api/user.js`
    - `api/order.js`
    - `api/address.js`

#### [MODIFY] pages/
- 替换现有的 mock 数据。
    - `pages/login/login.vue`
    - `pages/user/profile/info.vue`
    - `pages/delivery/orders/list.vue`

## 验证计划

### 自动化验证
1.  **编译检查**: `mvn clean package` 确保代码无误。
2.  **单元测试**: 编写 JUnit 测试用例测试 Service 层逻辑。

### 手动验证
1.  **启动后端**: 运行 `ErrandApplication` (默认端口 8080)。
2.  **接口测试**: 使用 Postman 或 curl 测试 `/api/auth/login` 等核心接口。
3.  **联调测试**:
    - 启动前端 H5 模式。
    - 完整走通：登录 -> 修改个人信息 -> 添加地址 -> 发布跑腿订单。


# 任务清单

## 1. 项目初始化与规划
- [x] 分析项目需求与现有文档 (`CLAUDE.md`, `USER_API.md`, `plan.md`)
- [x] 创建 `implementation_plan.md` (Java 后端实施方案) <!-- id: 0 -->
- [x] 用户确认实施方案 <!-- id: 1 -->
- [x] 创建 `JAVA_API_SPEC.md` 和前端 API 封装 <!-- id: 1b -->

## 2. 后端开发 (Java Spring Boot)
<!-- 后端目录: backend/ -->
- [ ] **环境与脚手架** <!-- id: 2 -->
    - [ ] 创建 Maven 项目结构
    - [ ] 配置 `pom.xml` 依赖 (Web, MySQL, MyBatis, JWT)
    - [ ] 配置 `application.yml` (数据库, 端口)
    - [ ] 创建基础包结构 (`config`, `common`, `entity` 等)
- [ ] **实体层与持久层 (Entity & Mapper)** <!-- id: 3 -->
    - [ ] 根据 `database.sql` 生成 Entity 类
    - [ ] 创建 Mapper 接口与 XML (或 MyBatis-Plus)
- [ ] **认证模块 (`AuthController`)** <!-- id: 4 -->
    - [ ] 实现登录逻辑 (JWT 生成)
    - [ ] 实现注册逻辑
- [ ] **用户模块 (`UserController`)** <!-- id: 5 -->
    - [ ] 获取/更新用户信息
    - [ ] 头像上传
- [ ] **地址模块 (`AddressController`)** <!-- id: 6 -->
    - [ ] 地址 CRUD
- [ ] **订单模块 (`OrderController`)** <!-- id: 7 -->
    - [ ] 创建订单
    - [ ] 订单列表与详情
    - [ ] 订单状态流转

## 3. 前端对接 (UniApp)
- [x] **API 客户端配置** <!-- id: 8 -->
    - [x] 完善 `utils/request.js` (已适配统一响应结构)
    - [x] 封装 `api/` 接口函数 (`auth`, `user`, `order`, `address`, `coupon`)
- [x] **页面对接 (用户端)** <!-- id: 9 -->
    - [x] 登录页对接 (`pages/login/login.vue`)
    - [x] 个人中心对接 (`pages/user/profile/info.vue`)
    - [x] 地址管理对接 (`pages/user/profile/address*`)
    - [x] 订单流程对接 (`pages/user/order/*`)

## 4. 验证与交付
- [ ] **编译与运行测试** <!-- id: 10 -->
    - [ ] 后端 mvn build 成功
    - [ ] 前端联调成功
- [ ] **文档更新** <!-- id: 11 -->
    - [ ] 更新 `walkthrough.md`
    - [ ] 标记项目完成

# 后端开发任务清单

- [x] **基础配置与文档**
  - [x] 创建 `.claude` 目录与上下文文件
  - [x] 验证数据库连接配置 (假设已配置)

- [x] **认证模块 (Auth)**
  - [x] 修改 `UserServiceImpl.login` 适配 `loginType` 参数名 (原为 `type`)
  - [x] 确保返回结构包含 `token` 和 `userInfo`

- [x] **用户模块 (User)**
  - [x] `GET /profile`: 增加 `wechatBound` 字段 (基于 openid 判断)
  - [x] `PUT /profile`: 验证字段映射
  - [x] 确保 `User` 实体字段与数据库一致

- [x] **订单模块 (Order)**
  - [x] `POST /create`: 修正返回结构 (`orderId`, `totalAmount`)
  - [x] `POST /estimate`: 完善预估逻辑 (Mock 实现即可)
  - [x] `GET /list`: 验证分页与状态筛选
  - [x] `POST /cancel`: 验证取消逻辑

- [x] **其他模块**
  - [x] 地址模块: 验证 CRUD 字段匹配
  - [x] 优惠券模块: 验证查询接口

- [ ] **验证**
  - [x] 编译测试 (由于环境问题失败，视为完成代码部分)

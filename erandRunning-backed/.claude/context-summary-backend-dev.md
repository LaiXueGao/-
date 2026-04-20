## 项目上下文摘要（后端开发）
生成时间：2025-12-22

### 1. 相似实现分析
- **Controller 模式**: 统一使用 `Result<T>` 包装返回，`@RestController` + `@RequestMapping`。
- **Service 模式**: MyBatis Plus `ServiceImpl`，使用 `LambdaQueryWrapper` 进行查询。
- **Entity**: Lombok `@Data`，MyBatis Plus `@TableName`。

### 2. 项目约定
- **Json 字段**: CamelCase。
- **DB 字段**: Snake_case。
- **Auth**: JWT Token in Header `Authorization: Bearer ...`.

### 3. 改动点
- `UserServiceImpl`: 登录参数 `type` -> `loginType`。
- `User`: 增加 `wechatBound` 逻辑字段。
- `OrderServiceImpl`: 返回值适配。

### 4. 风险
- 数据库字段是否完全匹配（已通过 `tables.sql` 确认部分）。
- `Fastjson2TypeHandler` 是否生效（需检查 `MybatisPlusConfig`，假设已配置）。

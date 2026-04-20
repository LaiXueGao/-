## 操作日志 - 地址表名修正
时间：2025-12-23

### 1. 需求变更
- **地址**: 用户指出地址表名为 `addresses` (原文为 `ddresses`，推测为首字母漏打)。

### 2. 代码修改
- **Address.java**: 
  - 修改 `@TableName("address")` 为 `@TableName("addresses")`。

### 3. 注意事项
- 假定数据库中实际表名为复数形式 `addresses`。
- `User` 已改为 `users`。
- `Orders` 原本就是 `@TableName("orders")`。
- `Coupon` 目前仍为 `@TableName("coupon")` (未收到修改指令)。

### 4. 验证
- 重启服务后，Address 相关的 CRUD 操作将指向 `addresses` 表。

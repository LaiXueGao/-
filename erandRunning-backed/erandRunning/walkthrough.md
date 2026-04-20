# 演练 - 数据库 Schema 同步修改

## 变更摘要
根据提供的 `exam.sql`，我们对后端的 Java 实体类进行了全面的同步更新。主要的变更涉及删除数据库表中不存在的字段，以及调整部分字段的定义。

## 详细修改

### 1. 实体类 (Entity) 修改

#### `Address.java`
- **移除字段**：`addressName`, `province`, `city`, `district`, `latitude`, `longitude`, `type`。
- **保留字段**：仅保留了 `addresses` 表中存在的 `contactName`, `contactPhone`, `detailAddress`, `isDefault` 等字段。

#### `Orders.java`
- **移除字段**：`pickupLat`, `pickupLng`, `deliveryLat`, `deliveryLng`, `tipFee`。
- **说明**：这些字段在 `orders` 表中不存在，可能是之前版本遗留或推测添加的。

#### `DeliveryBankCard.java`
- **移除字段**：`bankCode`, `bankIcon`, `cardType`, `branchName`, `updatedAt`。
- **说明**：简化了银行卡信息存储，仅保留 `bankName`, `cardNumber`, `holderName` 等核心信息。

#### `RunnerProfile.java`
- **移除字段**：`updatedAt`。
- **说明**：`runner_profiles` 表定义中没有更新时间字段。

#### `User.java`
- **移除字段**：`email`, `birthday`, `campus`, `balance`, `wechatBound`。
- **注意**：`balance` 字段的移除影响最大，意味着用户余额信息可能不在 `users` 表直接存储，或者需要通过其他方式（如 `wallet_logs` 计算）获取。

### 2. 业务逻辑 (Service) 修改

#### `UserServiceImpl.java`
- **移除逻辑**：在用户注册 (`register`) 方法中，移除了初始化 `balance` 的代码，因为 `User` 实体已不再包含该字段。

#### `DeliveryBankCardController.java`
- **修复编译错误**：移除了对 `card.getCardType()`, `card.getBankIcon()`, `card.setBranchName(...)`, `card.setCardType(...)` 的调用。
- **兼容性处理**：在列表返回的 Map 中，将 `cardType` 硬编码为 "储蓄卡"，避免前端报错。

## 验证结果
- 代码结构已与 `exam.sql` 保持一致。
- 修复了因字段删除导致 `DeliveryBankCardController` 出现的编译错误。

## 后续建议
- 如果业务中严重依赖 `User.balance`，建议检查是否需要通过计算 `wallet_logs` 来获取余额，或者确认 `exam.sql` 是否遗漏了该字段。
- 检查前端代码是否依然请求这些已删除的字段，如果请求，后端将不再返回这些数据，前端可能需要相应调整。

## 订单状态定义更新 (2026-02-09)

### 1. 数据库定义 (`exam.sql`)
- 更新了 `orders` 表的 status 字段注释，明确了状态码含义：
  - 3: 已取件 (配送中)
  - 4: 已送达 (已完成)
  - 5: 已取消

### 2. 业务逻辑修正 (`DeliveryController.java`)
- 修正了 `completeOrder` 方法中的状态设置，将原本错误的 `5` (已取消) 改为 `4` (已送达)。
- 修正了 `getOrders` 方法中对历史订单的查询范围，使其正确包含 `4` (已送达) 和 `5` (已取消) 的订单。

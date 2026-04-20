�	# 实施计划 - 数据库 Schema 同步

## 1. 实体类因为 SQL 变更需要进行的修改

### Orders.java
- 删除字段 `pickupLat`, `pickupLng`, `deliveryLat`, `deliveryLng`, `tipFee`。
- 确认其他字段与 `orders` 表一致。

### Address.java
- 删除字段 `addressName`, `province`, `city`, `district`, `latitude`, `longitude`, `type`。
- 保留 `contactName`, `contactPhone`, `detailAddress`, `isDefault`。

### DeliveryBankCard.java
- 删除字段 `bankCode`, `bankIcon`, `cardType`, `branchName`, `updatedAt`。
- 保留基础银行卡信息。

### RunnerProfile.java
- 删除字段 `updatedAt`。

### User.java
- 删除字段 `email`, `birthday`, `campus`, `balance`, `wechatBound`。
- 这是一项重大变更，因为 `balance` 被移除了。

## 2. 业务逻辑修正

### UserServiceImpl.java
- 删除 `register` 方法中对 `user.setBalance` 的调用。
- 检查 `login` 方法是否依赖已删除字段（目前看来没有）。

## 3. 验证
- 编译项目，确保没有因字段缺失导致的编译错误。
- 此时无法运行完整的集成测试，因为没有提供运行环境，但应确保代码静态检查通过。
�	*cascade082Bfile:///d:/erandRunning-backed/erandRunning/implementation_plan.md
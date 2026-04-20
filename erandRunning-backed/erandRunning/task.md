# 任务：根据数据库 Schema 修改代码

## 任务背景
用户提供了新的数据库定义文件 `exam.sql`。现有的 Java 实体类（Entities）与新的数据库 Schema 不一致。需要调整 Java 代码以匹配数据库结构。

## 任务目标
1.  修正 Java 实体类，删除数据库中不存在的字段，调整类型和注解。
2.  修正因字段删除而导致编译错误的业务逻辑代码（如 Service 层）。

## 涉及文件
- `src/main/java/com/gk/erandrunning/entity/Orders.java`
- `src/main/java/com/gk/erandrunning/entity/Address.java`
- `src/main/java/com/gk/erandrunning/entity/DeliveryBankCard.java`
- `src/main/java/com/gk/erandrunning/entity/RunnerProfile.java`
- `src/main/java/com/gk/erandrunning/entity/User.java`
- `src/main/java/com/gk/erandrunning/service/impl/UserServiceImpl.java`

## 状态
- [x] 实体类 `Orders.java` 修正
- [x] 实体类 `Address.java` 修正
- [x] 实体类 `DeliveryBankCard.java` 修正
- [x] 实体类 `RunnerProfile.java` 修正
- [x] 实体类 `User.java` 修正
- [x] 业务逻辑 `UserServiceImpl.java` 修正

## 新增任务：订单状态定义更新
- [x] 更新 `exam.sql` 中的状态注释
- [x] 修正 `DeliveryController.java` 中的状态码使用 (4: 已送达, 5: 已取消)

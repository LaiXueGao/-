# 订单服务类型显示优化实施计划

我们的目标是确保在核心服务（校外服务、帮忙取、帮忙送、打印服务、行李代搬、驿站代取）下单时，订单在显示列表中能正确反映对应的服务类型名称。目前的逻辑中存在多处硬编码和未映射的 `serviceType`。

## 核心服务类型精简方案 (1-6)

| serviceType | 服务名称 | 对应页面 | 类型图标 |
| :--- | :--- | :--- | :--- |
| 1 | 帮忙取 | `order/create.vue?type=pickup` | 📥 |
| 2 | 帮忙送 | `order/create.vue?type=delivery` | 📤 |
| 3 | 校外服务 | `order/create_off_campus.vue` | 🏙️ |
| 4 | 打印服务 | `service/print.vue` | 🖨️ |
| 5 | 行李代搬 | `service/luggage.vue` | 🧳 |
| 6 | 驿站代取 | `service/express.vue` | 🏘️ |

## 实施步骤

### 1. 修改数据库注释
更新 `exam.sql` 中 `service_type` 字段，注释改为 1-6 对应的服务。

### 2. 修改各下单页面 ID
- `create.vue`: `pickup` -> `1`, `delivery` -> `2`
- `create_off_campus.vue`: `3`
- `service/print.vue`: `4`
- `service/luggage.vue`: `5`
- `service/express.vue`: `6`

### 3. 同步展示组件逻辑
更新 `user-order-list.vue`、`delivery-order-list.vue`、`user/order/detail.vue`、`delivery/orders/detail.vue`。

### 3. 更新订单列表展示组件
- **目标文件**: `d:\bishe\erandRunning-front\components\user-order-list\user-order-list.vue`
- **操作**: 完善 `getTypeName(type)` 和 `getTypeIcon(type)` 方法的映射列表。

## 验证与测试
- 启动前后端服务。
- 模拟从不同页面下单。
- 刷新订单列表，确认左上角显示的类型名称与下单页面一致。

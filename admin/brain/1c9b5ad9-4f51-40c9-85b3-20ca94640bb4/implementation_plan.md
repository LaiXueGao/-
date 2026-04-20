# 优惠券领取功能修复实施方案

## 1. 方案背景
当前优惠券页面（`new_user.vue`）仅使用前端本地存储记录领取状态。用户清除缓存后，按钮会变回可领取状态，且领取后不会在数据库 `user_coupons` 中记录，导致系统功能不完整。

## 2. 详细步骤

### 第一步：后端接口扩展 (`CouponController.java`)
1. **接口定义**：新增 `POST /api/coupon/claim`。
2. **入参校验**：支持 `couponId` 参数，或者硬编码（若是特定的新人专享页面，建议通过前端传 ID）。
3. **限领逻辑**：
    - 根据 `userId` 和 `couponId` 查询 `user_coupons` 表。
    - 如果已记录（不管状态如何），直接返回失败：“您已领取过该优惠券”。
4. **领取操作**：
    - 验证 `couponId` 是否合法。
    - 在 `user_coupons` 中插入新记录。
5. **查询接口增强**：
    - 增强某个查询接口，供前端在 `onLoad` 时快速探测特定优惠券是否已领过。

### 第二步：前端 `api/coupon.js` 适配
1. 添加 `claimCoupon(couponId)`：使用 `POST` 请求。
2. 添加 `checkClaimed(couponId)`：通过 `/api/coupon/my` 过滤查询或新增探测接口。

### 第三步：修改 `new_user.vue` 逻辑
1. **`onLoad` 钩子**：
    - 鉴于这是一款针对“新人”的优惠券，硬编码其 ID (例如 ID=1)。
    - 调用 API 查询该券在当前用户的领取记录。
    - 根据结果动态更新 `isClaimed` 状态。
2. **`handleClaim` 方法**：
    - 调用 `claimCoupon(1)`。
    - 成功后：
        - 设置 `this.isClaimed = true`。
        - 弹出成功提示。
        - 更新本地存储（作为降级或冗余记录）。

## 3. 风险点与注意事项
- **数据库一致性**：确认 `coupons` 表中的新人券 ID 必须与前端传入的 ID 一致。
- **用户鉴权**：领取接口必须通过 JWT Token 获取 `userId`。
- **多并发场景**：虽不常见，但数据库宜设置联合唯一索引 (`user_id`, `coupon_id`) 以防止极端下的重复领取。

## 4. 验证计划
1. **接口测试**：通过 Postman 或内部命令手动调用 `POST /api/coupon/claim`，观察 `user_coupons` 表是否有记录。
2. **UI 测试**：模拟真实用户点击领取，刷新页面并清除缓存，确认状态依然保持在已领取。

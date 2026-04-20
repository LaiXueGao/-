# 后端 API 接口需求文档

本文档整理了前端目前调用的所有后端 API 接口及其预期的数据结构。请按照此文档实现后端逻辑。

## 1. 公共接口 (Common)

### 1.2 文件上传
- **URL**: `/api/common/upload` (或 config.js 中配置的地址)
- **Method**: `POST`
- **Data**: multipart/form-data (key: file)
- **Response**:
```json
{
  "code": 200,
  "data": {
    "url": "https://your-domain.com/uploads/file.jpg"
  }
}
```

---

## 2. 用户接口 (User)

### 2.1 获取个人信息
- **URL**: `/api/user/profile`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "nickname": "张三",
    "avatar": "http://...",
    "phone": "13800138000",
    "memberLevel": "黄金会员",
    "points": 100,
    "reviewCount": 10,
    "complaintCount": 0,
    "aftersaleCount": 1
  }
}
```

### 2.2 更新个人信息
- **URL**: `/api/user/profile`
- **Method**: `PUT`
- **Data**: `{ "nickname": "...", "avatar": "..." }`

---

## 3. 骑手接口 (Delivery)

### 3.1 获取骑手个人信息与统计
- **URL**: `/api/delivery/profile`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "overallScore": 4.8,
    "totalOrders": 328,
    "goodRate": 96,
    "currentLevel": "LV.3",
    "levelName": "金牌骑手",
    "nextLevel": "LV.4 钻石骑手",
    "levelProgress": 65,
    "needOrders": 42,
    "dimensions": [
      { "name": "服务态度", "score": 4.9 },
      { "name": "配送速度", "score": 4.8 }
    ],
    "tags": [
      { "name": "速度快", "count": 156 },
      { "name": "态度好", "count": 142 }
    ],
    "suggestions": [
      "保持良好的服务态度",
      "注意物品完整"
    ]
  }
}
```

### 3.2 获取收入概览
- **URL**: `/api/delivery/income/overview`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "totalIncome": "1268.50",
    "todayIncome": "68.50",
    "monthIncome": "486.00",
    "availableBalance": "782.50"
  }
}
```

### 3.3 获取收入明细
- **URL**: `/api/delivery/income/list`
- **Method**: `GET`
- **Query**: `page=1&pageSize=10`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "type": "order",  // order, withdraw, bonus
        "title": "订单收入",
        "time": "2023-05-20 14:30",
        "amount": 8.50
      }
    ],
    "total": 100
  }
}
```

### 3.4 配送订单接口

#### 3.4.1 获取订单列表
- **URL**: `/api/delivery/orders`
- **Method**: `GET`
- **Query**:
    - `page`: 页码
    - `pageSize`: 每页数量
    - `status`: 状态筛选 (1:待接单, 2:已接单, 3:取货中, 4:配送中, 5:已完成, null:全部)
- **Response**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "ORD123",
        "orderNo": "DD20230520001",
        "serviceType": 1, // 1:配送, 2:代购, 3:其他
        "status": 1,
        "pickupName": "张三",
        "pickupAddress": "...",
        "pickupPhone": "13800000000",
        "deliveryName": "李四",
        "deliveryAddress": "...",
        "deliveryPhone": "13900000000",
        "createTime": "2023-05-20 14:30",
        "distance": "3.5",
        "income": "12.00"
      }
    ],
    "total": 50
  }
}
```

#### 3.4.2 获取订单详情
- **URL**: `/api/delivery/order/detail`
- **Method**: `GET`
- **Query**: `id`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "id": "ORD123",
    "orderNo": "DD20230520001",
    "serviceType": 1,
    "status": 2, // 状态码
    "createTime": "2023-05-20 14:30",
    "acceptedTime": "2023-05-20 14:35",
    "pickedUpTime": null,
    "completedTime": null,
    "distance": "3.5",
    "income": "12.00",
    "pickupName": "...",
    "pickupAddress": "...",
    "pickupPhone": "...",
    "deliveryName": "...",
    "deliveryAddress": "...",
    "deliveryPhone": "...",
    "remark": "...",
    "goods": [
      { "name": "咖啡", "price": 30, "quantity": 1, "image": "..." }
    ]
  }
}
```

#### 3.4.3 订单操作
- **URL**:
    - 接单: `/api/delivery/order/accept`
    - 拒绝: `/api/delivery/order/reject`
    - 确认取货: `/api/delivery/order/pickup`
    - 确认送达: `/api/delivery/order/complete`
- **Method**: `POST`
- **Data**: `{ "id": "ORD123" }`
- **Response**: `{ "code": 200, "msg": "操作成功" }`

### 3.5 身份认证接口

#### 3.5.1 获取认证信息
- **URL**: `/api/delivery/identity`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "status": 0, // 0:未认证, 1:审核中, 2:已认证, 3:驳回
    "realName": "张三",
    "idCard": "110101...",
    "phone": "...",
    "verifiedTime": "...",
    "rejectReason": "照片不清" // 仅驳回时有
  }
}
```

#### 3.5.2 提交认证
- **URL**: `/api/delivery/identity/submit`
- **Method**: `POST`
- **Data**:
```json
{
  "realName": "张三",
  "idCard": "...",
  "phone": "...",
  "idCardFront": "url...",
  "idCardBack": "url...",
  "idCardHand": "url...",
  "healthCert": "url...",
  "emergencyContact": "...",
  "emergencyPhone": "..."
}
```

### 3.6 评价管理接口

#### 3.6.1 获取评价列表
- **URL**: `/api/delivery/reviews`
- **Method**: `GET`
- **Query**: `page`, `pageSize`, `type` (good/medium/bad/null)
- **Response**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": 1,
        "userName": "用户A",
        "avatar": "...",
        "score": 5,
        "content": "速度快",
        "time": "2023-05-20",
        "reply": "谢谢支持", // 商家回复
        "replyTime": "..."
      }
    ],
    "stats": { // 可选，用于头部统计
        "total": 100,
        "goodRate": 98,
        "avgScore": 4.9,
        "goodCount": 90,
        "mediumCount": 8,
        "badCount": 2,
        "tags": [ { "label": "准时", "count": 50 } ]
    }
  }
}
```

#### 3.6.2 回复评价
- **URL**: `/api/delivery/review/reply`
- **Method**: `POST`
- **Data**: `{ "id": 1, "content": "谢谢" }`

### 3.7 提现接口

#### 3.7.1 申请提现
- **URL**: `/api/delivery/withdraw/apply`
- **Method**: `POST`
- **Data**:
```json
{
  "amount": 100.00,
  "actualAmount": 99.90, // 后端需校验
  "method": "alipay", // bank, alipay, wechat
  "accountInfo": { "alipayAccount": "..." } // 根据方式不同结构不同
}
```

---

## 4. 优惠券接口 (Coupon)

### 4.1 获取我的优惠券
- **URL**: `/api/coupon/my`
- **Method**: `GET`
- **Query**: `status` (0:可用, 1:已使用, 2:已过期)
- **Response**:
```json
{
  "code": 200,
  "data": [
    {
      "id": "1001",
      "name": "新人专享券",
      "desc": "无门槛使用",
      "value": 5,
      "condition": "满10元可用",
      "expireDate": "2023-12-31"
    }
  ]
}
```

---

## 5. 订单接口 (Order)

### 5.1 获取订单详情
- **URL**: `/api/order/detail`
- **Method**: `GET`
- **Query**: `id`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "id": "...",
    "status": 2, // 1:待接单, 2:已接单, 3:配送中, 4:已完成, 5:已取消
    "riderPhone": "13912345678",
    "riderName": "王五",
    "logs": [
       { "description": "订单已提交", "createTime": "..." }
    ]
    // ... 其他订单字段
  }
}
```

---

## 6. 投诉与售后接口 (Complaint)

### 6.1 获取投诉列表
- **URL**: `/api/complaint/list`
- **Method**: `GET`
- **Query**: `page`, `pageSize`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": "C20230501001",
        "target": "配送员小张",
        "type": "服务态度差",
        "content": "投诉内容...",
        "images": ["url1", "url2"],
        "status": "processing", // pending(0), processing(1), resolved(2), rejected(3), cancelled(4)
        "result": "处理结果...", // 可选
        "createTime": "2023-05-01 14:30"
      }
    ],
    "total": 5
  }
}
```

### 6.2 获取投诉详情
- **URL**: `/api/complaint/detail`
- **Method**: `GET`
- **Query**: `id`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "complaintId": "C20230501001",
    "orderId": "ORD123456",
    "target": "配送员小张",
    "type": "服务态度差",
    "status": "processing",
    "createTime": 1682922600000,
    "updateTime": 1682926200000,
    "content": "投诉内容...",
    "images": ["url1", "url2"],
    "timeline": [
      {"title": "提交投诉", "time": 1682922600000, "desc": "...", "completed": true},
      {"title": "处理完成", "time": null, "desc": "...", "completed": false}
    ],
    "result": "处理结果描述...",
    "resultImages": [],
    "resultTime": null,
    "contact": { "phone": "400-123-4567", "email": "help@example.com" }
  }
}
```

### 6.3 发起投诉
- **URL**: `/api/complaint/create`
- **Method**: `POST`
- **Data**:
```json
{
  "orderId": "ORD123456",
  "type": "服务态度",
  "content": "投诉内容...",
  "images": ["url1", "url2"]
}
```

### 6.4 取消投诉
- **URL**: `/api/complaint/cancel`
- **Method**: `POST`
- **Data**: `{ "id": "C20230501001" }`

### 6.5 评价投诉处理
- **URL**: `/api/complaint/evaluate`
- **Method**: `POST`
- **Data**:
```json
{
  "id": "C20230501001",
  "rating": 5, // 1-5 星
  "content": "处理得很及时..."
}
```

### 6.6 获取投诉统计
- **URL**: `/api/complaint/stats`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "totalCount": 10,
    "processingCount": 2,
    "resolvedCount": 8
  }
}
```

---

## 7. AI 智能助手接口 (AI Chat)

### 7.1 创建会话
- **URL**: `/api/ai/session`
- **Method**: `POST`
- **Response**: `{ "code": 200, "data": { "sessionId": "string" } }`

### 7.2 发送消息（核心对话接口）
- **URL**: `/api/ai/chat`
- **Method**: `POST`
- **Data**:
```json
{
  "sessionId": "string",
  "content": "string（用户消息）",
  "context": { "orderId": "string（可选）" }
}
```
- **Response `type` 枚举说明**：
  - `text` - 普通文字回复
  - `ask` - 正在收集下单信息，追问用户；`content` 为已收集的部分信息卡片，`content.isPartial=true`
  - `draft` - 信息已齐全，展示确认卡片；`content.isPartial=false`，显示「确认下单」和「修改」按钮
  - `order` - 订单状态查询结果卡片
- **Response data**:
```json
{
  "reply": "string（AI 回复文本）",
  "type": "text|ask|draft|order",
  "content": {
    "draftId": "string",
    "serviceType": 2,
    "serviceTypeName": "取快递",
    "pickupAddress": "菜鸟驿站B栋",
    "deliveryAddress": "6栋301",
    "contactName": "张三",
    "contactPhone": "13800138000",
    "remark": "原始指令",
    "estimatedAmount": 0,
    "isPartial": false
  }
}
```

### 7.3 确认下单（草稿转真实订单）
- **URL**: `/api/ai/order/confirm`
- **Method**: `POST`
- **Data**: `{ "draftId": "string" }`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "orderId": "string",
    "message": "下单成功！骑手正在抢单中，请耐心等待 🎉"
  }
}
```

### 7.4 获取历史消息
- **URL**: `/api/ai/session/{sessionId}/messages`
- **Method**: `GET`
- **Query**: `page=1&size=20`
- **Response**: `{ "total": int, "records": [...] }`


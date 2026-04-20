��# 后端 API 接口需求文档

本文档整理了前端目前调用的所有后端 API 接口及其预期的数据结构。请按照此文档实现后端逻辑。

## 1. 公共接口 (Common)

### 1.1 获取首页数据
- **URL**: `/api/common/home`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "userNotice": "不知道包裹大小可以下一元的订单 骑手取",
    "deliveryNotice": "今日订单较多，请及时接单",
    "banners": [
       { "id": 1, "imageUrl": "...", "linkUrl": "..." }
    ]
  }
}
```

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
    "availableBalance": "782.50",
    "dailyStats": [
      { "date": "13", "amount": 45.00 },
      { "date": "14", "amount": 80.00 },
      { "date": "15", "amount": 30.00 },
      { "date": "16", "amount": 120.00 },
      { "date": "17", "amount": 65.00 },
      { "date": "18", "amount": 90.00 },
      { "date": "19", "amount": 56.00 }
    ],
    "incomeTypes": [
      { "name": "订单配送", "amount": 350.00, "percent": 72, "color": "#FF6B35", "type": "order" },
      { "name": "活动奖励", "amount": 86.00, "percent": 18, "color": "#FFB300", "type": "bonus" },
      { "name": "其他收入", "amount": 50.00, "percent": 10, "color": "#4CAF50", "type": "other" }
    ]
  }
}
```

### 3.3 工作台接口 (Workbench)

#### 3.3.1 获取工作台数据
- **URL**: `/api/delivery/workbench`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "isWorking": true,
    "onlineTime": "2小时35分钟",
    "todayStats": {
      "orderCount": 12,
      "completedCount": 10,
      "income": "158.50",
      "rating": "4.9"
    },
    "pendingOrderCount": 2,
    "notices": [
      {
        "id": 1,
        "type": "system",
        "title": "周末高峰期配送费上调通知",
        "time": "2023-06-20 10:30",
        "content": "..."
      }
    ]
  }
}
```

#### 3.3.2 切换工作状态
- **URL**: `/api/delivery/work-status`
- **Method**: `POST`
- **Data**: `{ "working": true }`
- **Response**: `{ "code": 200, "msg": "success" }`

### 3.9 通知公告接口 (Notice)

#### 3.9.1 获取通知列表
- **URL**: `/api/delivery/notices`
- **Method**: `GET`
- **Query**: `page`, `pageSize`, `type` (optional)
- **Response**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": 1,
        "type": "system",
        "title": "...",
        "time": "...",
        "read": false
      }
    ],
    "total": 10
  }
}
```

#### 3.9.2 获取通知详情
- **URL**: `/api/delivery/notice/detail`
- **Method**: `GET`
- **Query**: `id`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "type": "system",
    "title": "...",
    "time": "...",
    "content": "..."
  }
}
```

### 3.8 违规管理接口 (Violation)

#### 3.8.1 获取违规列表
- **URL**: `/api/delivery/violations`
- **Method**: `GET`
- **Query**: `page`, `pageSize`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "id": 1,
        "type": "超时送达",
        "severity": "medium", // low, medium, high
        "status": "processed", // pending, processed, appealing, appealed
        "time": "2023-05-18 14:30",
        "reason": "订单超过预计送达时间30分钟以上",
        "penalty": "扣除5积分",
        "canAppeal": false
      }
    ],
    "total": 5
  }
}
```

#### 3.8.2 获取违规统计
- **URL**: `/api/delivery/violation/stats`
- **Method**: `GET`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "totalViolations": 2,
    "penaltyPoints": 10,
    "appealCount": 1
  }
}
```

#### 3.8.3 获取违规详情
- **URL**: `/api/delivery/violation/detail`
- **Method**: `GET`
- **Query**: `id`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "type": "超时送达",
    "severity": "medium",
    "status": "processed",
    "time": "2023-05-18 14:30",
    "reason": "...",
    "penalty": "...",
    "desc": "规则说明...",
    "evidence": ["url..."]
  }
}
```

#### 3.8.4 申诉违规
- **URL**: `/api/delivery/violation/appeal`
- **Method**: `POST`
- **Data**:
```json
{
  "id": 1,
  "content": "申诉理由...",
  "images": ["url..."]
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

### 5.1 Create Order
- **URL**: `/api/order/create`
- **Method**: `POST`
- **Data**:
```json
{
  "serviceType": 1,
  "pickupAddressJson": "{\"addressName\":\"...\", \"contactName\":\"...\", ...}", // JSON string
  "deliveryAddressJson": "{\"addressName\":\"...\", \"contactName\":\"...\", ...}", // JSON string
  "remark": "...",
  "weight": 1.5,
  "startTime": "2023-05-20 14:30:00",
  "genderLimit": 0, // 0:None, 1:Male, 2:Female
  "couponId": 123,
  "images": "[\"url1\", \"url2\"]", // JSON string of array
  "totalAmount": 12.50
}
```

### 5.2 Estimate Price
- **URL**: `/api/order/estimate`
- **Method**: `POST`
- **Data**:
```json
{
  "distance": 3.5,
  "weight": 2.0
}
```
- **Response**:
```json
{
  "code": 200,
  "data": {
    "total_fee": 12.50,
    "base_fee": 10.00
  }
}
```

### 5.3 Order List (User)
- **URL**: `/api/order/list`
- **Method**: `GET`
- **Query**:
    - `page`: 1
    - `pageSize`: 10
    - `status`: 1 (Optional)
    - `serviceType`: 1 (Optional)
    - `keyword`: "..." (Optional)
    - `startTime`: "2023-05-01" (Optional)
    - `endTime`: "2023-05-31" (Optional)

### 5.4 Get Order Detail
- **URL**: `/api/order/detail`
- **Method**: `GET`
- **Query**: `id`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "id": "...",
    "orderNo": "DD...",
    "status": 2, // 1:Wait, 2:Accepted, 3:Picking, 4:Delivering, 5:Complete, 6:Cancel
    "riderPhone": "13912345678",
    "riderName": "王五",
    "riderAvatar": "...",
    "riderRating": 4.8,
    "riderOrderCount": 100,
    "pickupAddress": "{\"addressName\":\"...\"...}", // JSON string or Object
    "deliveryAddress": "{\"addressName\":\"...\"...}", // JSON string or Object
    "serviceType": 1,
    "totalAmount": 15.00,
    "createTime": "...",
    "logs": [
       { "description": "订单已提交", "createTime": "..." }
    ]
  }
}
```

### 5.5 Cancel Order
- **URL**: `/api/order/cancel`
- **Method**: `POST`
- **Data**: `{ "id": "..." }`

### 5.6 Evaluate Order
- **URL**: `/api/order/evaluate`
- **Method**: `POST`
- **Data**:
```json
{
  "orderId": "...",
  "score": 5,
  "content": "Very good service",
  "images": "[\"url1\"]", // JSON String
  "isAnonymous": 0
}
```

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

## 7. AI 智能助手接口 (AI)

### 7.1 创建会话
- **URL**: `/api/ai/session`
- **Method**: `POST`
- **Data**: `{ "userId": 123 }`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "sessionId": "sess_202305200001",
    "createdAt": "..."
  }
}
```

### 7.2 发送消息
- **URL**: `/api/ai/chat`
- **Method**: `POST`
- **Data**:
```json
{
  "sessionId": "sess_202305200001",
  "content": "我的订单到哪了？",
  "context": { "orderId": "ORD123" } // 可选上下文
}
```
- **Response**:
```json
{
  "code": 200,
  "data": {
    "reply": "您的订单正在骑手配送中，距离您还有1.5km，预计5分钟送达。",
    "type": "text", // text, order, draft
    "payload": {} // 额外数据，如订单对象
  }
}
```

### 7.3 获取历史记录
- **URL**: `/api/ai/session/:sessionId/messages`
- **Method**: `GET`
- **Query**: `page`, `pageSize`
- **Response**:
```json
{
  "code": 200,
  "data": {
    "list": [
      {
        "role": "user",
        "content": "查订单",
        "time": "..."
      },
      {
        "role": "ai",
        "content": "...",
        "time": "..."
      }
    ]
  }
}
```
� *cascade08��*cascade08�� *cascade08���� *cascade08
�� ��*cascade08
�� ��$*cascade08
�$�0 �0�3 *cascade08�3�4*cascade08�4�4 *cascade08�4�4*cascade08�4�4 *cascade08�4�4*cascade08�4�4 *cascade08�4�S*cascade08�S�V *cascade08�V�V*cascade08�V�V *cascade08�V�V*cascade08�V�V *cascade08�V�V*cascade08�V�V *cascade08�V�[*cascade08�[�[ *cascade08�[�\*cascade08�\�\ *cascade08�\�\*cascade08�\�\ *cascade08�\�_*cascade08�_�a *cascade08�a�a*cascade08�a�a *cascade08�a�a*cascade08�a�a *cascade08�a�a*cascade08�a�a *cascade08�a�a*cascade08�a�a *cascade08�a�a*cascade08�a�a *cascade08�a�a*cascade08�a�b *cascade08�b�d*cascade08�d�e *cascade08�e�e*cascade08�e�e *cascade08�e�e*cascade08�e�e *cascade08�e�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�f*cascade08�f�f *cascade08�f�g*cascade08�g�g *cascade08�g�g*cascade08�g�g *cascade08�g�g*cascade08�g�g *cascade08�g�g*cascade08�g�g *cascade08�g�g*cascade08�g�g *cascade08�g�g*cascade08�g�g *cascade08�g�h*cascade08�h�h *cascade08�h�h *cascade08�h�o*cascade08�o�o *cascade08�o�o*cascade08�o�o *cascade08�o�o*cascade08�o�o *cascade08�o�p*cascade08�p�p *cascade08�p�p*cascade08�p�p *cascade08�p�q*cascade08�q�q *cascade08�q�q*cascade08�q�q *cascade08�q�q*cascade08�q�q *cascade08�q�q*cascade08�q�q *cascade08�q�r*cascade08�r�r *cascade08�r�r*cascade08�r�r *cascade08�r�r*cascade08�r�r *cascade08�r�r*cascade08�r�r *cascade08�r�s*cascade08�s�s *cascade08�s�s*cascade08�s�s *cascade08�s�s*cascade08�s�s *cascade08�s�s*cascade08�s�s *cascade08�s�s*cascade08�s�s *cascade08�s�u*cascade08�u�u *cascade08�u�u*cascade08�u�u *cascade08�u�u*cascade08�u�u *cascade08�u�u*cascade08�u�u *cascade08�u�v*cascade08�v�v *cascade08�v�v*cascade08�v�v *cascade08�v�z*cascade08�z�z *cascade08�z��*cascade082*file:///d:/erandRunning-front/API_NEEDS.md
# 校园跑腿系统 API 接口使用文档

本文档基于当前后端代码实现生成，供前端开发直接参考。

## 1. 基础规范

- **Base URL**: `http://localhost:8080` (本地开发)
- **接口前缀**: 见各模块说明
- **字符编码**: UTF-8
- **请求头**: 
  - 登录后所有接口需携带: `Authorization: Bearer <token>`
  - 内容类型: `Content-Type: application/json` (文件上传除外)

### 1.1 统一响应结构
所有接口均返回以下 JSON 格式：

```json
{
  "code": 200,          // 业务状态码：200 成功，其他失败
  "msg": "success",     // 提示信息
  "data": { ... }       // 业务数据
}
```

---

## 2. 认证模块 (Auth)

**Base URL**: `/api/auth`

### 2.1 用户登录
- **URL**: `/login`
- **Method**: `POST`
- **功能**: 支持微信授权登录或手机号密码登录。
- **请求参数**:
```json
{
  "loginType": "wechat",      // [必填] "wechat" 或 "phone"
  "code": "wx_code_...",      // [loginType="wechat" 时必填] 微信登录凭证
  "phone": "13800000000",     // [loginType="phone" 时必填]
  "password": "password"      // [loginType="phone" 时必填]
}
```
- **响应数据**:
```json
{
  "token": "eyJhbGciOi...",     // JWT Token，后续请求放入 Header
  "userInfo": {                 // 用户基本信息
    "id": 1,
    "nickname": "用户昵称",
    "avatarUrl": "http://...",
    "wechatBound": true         // 是否已绑定微信
    // ... 其他用户字段
  }
}
```

---

## 3. 用户模块 (User)

**Base URL**: `/api/user`

### 3.1 获取个人信息
- **URL**: `/profile`
- **Method**: `GET`
- **响应数据**: `User` 对象
```json
{
  "id": 1,
  "nickname": "测试用户",
  "phone": "13800138000",
  "gender": 1,                // 0:未知, 1:男, 2:女
  "avatarUrl": "http://...",
  "balance": 100.00,
  "school": "某某大学",
  "campus": "北校区",
  "studentId": "2021001",
  "wechatBound": true         // 是否绑定微信
}
```

### 3.2 修改个人信息
- **URL**: `/profile`
- **Method**: `PUT`
- **请求参数**: `User` 对象 (仅需传要修改的字段)
```json
{
  "nickname": "新昵称",
  "avatarUrl": "http://new_url...",
  "gender": 1,
  "school": "...",
  "campus": "..."
}
```
- **响应**: 成功返回 200。

### 3.3 头像文件上传
- **URL**: `/upload/avatar`
- **Method**: `POST`
- **Content-Type**: `multipart/form-data`
- **参数**: `file` (文件流)
- **响应**:
```json
{
  "url": "http://localhost:8080/images/uuid.jpg"
}
```

---

## 4. 地址模块 (Address)

**Base URL**: `/api/address`

### 4.1 地址列表
- **URL**: `/list`
- **Method**: `GET`
- **响应**: `Address` 数组
```json
[
  {
    "id": 10,
    "contactName": "张三",
    "contactPhone": "13900000000",
    "addressName": "图书馆",
    "detailAddress": "一楼大厅",
    "isDefault": 1,          // 1:是默认, 0:否
    "type": 0                // 0:通用/送件, 1:取件
  }
]
```

### 4.2 新增地址
- **URL**: `/create`
- **Method**: `POST`
- **请求参数**:
```json
{
  "contactName": "李四",
  "contactPhone": "13800000000",
  "addressName": "宿舍楼",
  "detailAddress": "302室",
  "isDefault": 0,
  "type": 0
}
```
- **响应**: 成功返回 200。

### 4.3 修改地址
- **URL**: `/update`
- **Method**: `PUT`
- **请求参数**: 包含 `id` 的地址对象
```json
{
  "id": 10,
  "contactName": "张三丰"
}
```

### 4.4 删除地址
- **URL**: `/delete`
- **Method**: `DELETE`
- **请求参数**: JSON Body
```json
{
  "id": 10
}
```

### 4.5 地址详情
- **URL**: `/detail`
- **Method**: `GET`
- **Query 参数**: `id=10`
- **响应**: 单个 `Address` 对象

---

## 5. 订单模块 (Order)

**Base URL**: `/api/order`

### 5.1 创建订单
- **URL**: `/create`
- **Method**: `POST`
- **请求参数**:
```json
{
  "serviceType": 1,           // 1:帮我买, 2:帮我送, 3:帮我取
  "pickupAddressJson": {      // 取件信息 (JSON对象)
    "addressName": "...", 
    "detailAddress": "..." 
  },
  "deliveryAddressJson": {    // 送达信息 (JSON对象)
    "addressName": "...", 
    "detailAddress": "..." 
  },
  "remark": "备注需求",
  "weight": 2.5,
  "startTime": "2025-01-01T12:00:00", // ISO 格式或 yyyy-MM-dd HH:mm:ss
  "genderLimit": 0,           // 0:不限, 1:男, 2:女
  "couponId": null,
  "images": ["url1", "url2"], // 图片列表
  "amount": 15.00             // 前端计算或预估的金额 (目前后端简易处理)
}
```
- **响应**:
```json
{
  "orderId": 20250001,
  "totalAmount": 15.00
}
```

### 5.2 价格预估
- **URL**: `/estimate`
- **Method**: `POST`
- **请求参数**: (自定义 Map)
```json
{
  "distance": 1.5,
  "weight": 2.0
}
```
- **响应**:
```json
{
  "base_fee": 5.00,
  "total_fee": 8.00
}
```

### 5.3 订单列表
- **URL**: `/list`
- **Method**: `GET`
- **Query 参数**:
  - `status`: (可选) 订单状态 (1:待支付, 2:待接单, 3:进行中, 4:已完成, 5:已取消)
  - `page`: 页码 (默认1)
  - `pageSize`: 每页数量 (默认10)
- **响应**:
```json
{
  "list": [ ...订单对象列表... ],
  "total": 100
}
```

### 5.4 订单详情
- **URL**: `/detail`
- **Method**: `GET`
- **Query 参数**: `id=1001`
- **响应**: `Orders` 完整对象

### 5.5 取消订单
- **URL**: `/cancel`
- **Method**: `POST`
- **请求参数**:
```json
{
  "id": 1001,
  "reason": "不想买了"
}
```

---

## 6. 优惠券模块 (Coupon)

**Base URL**: `/api/coupon`

### 6.1 我的优惠券
- **URL**: `/my`
- **Method**: `GET`
- **Query 参数**:
  - `status`: (可选) 0:未使用, 1:已使用, 2:已过期
- **响应**: `Coupon` 数组
```json
[
  {
    "id": 101,
    "name": "新手红包",
    "amount": 5.00,
    "minPoint": 10.00,
    "endTime": "2025-12-31T23:59:59"
  }
]
```

---

## 7. 公共模块 (Common)

**Base URL**: `/api/common`

### 7.1 通用文件上传
- **URL**: `/upload`
- **Method**: `POST`
- **Content-Type**: `multipart/form-data`
- **参数**: `file`
- **响应**:
```json
{
  "url": "http://localhost:8080/images/xxxx.jpg"
}
```

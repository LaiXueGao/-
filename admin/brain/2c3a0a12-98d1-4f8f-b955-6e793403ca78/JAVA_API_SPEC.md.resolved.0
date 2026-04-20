# Java 后端 API 接口文档

本文档定义了校园跑腿系统 Java Spring Boot 后端的接口规范。

## 1. 基础规范

### 1.1 协议
- **通信协议**: HTTP/1.1 (推荐使用 HTTPS)
- **数据格式**: JSON (Content-Type: application/json)
- **字符编码**: UTF-8

### 1.2 统响应结构 (`Result<T>`)
所有接口（除文件下载外）均返回如下统一格式：

```json
{
  "code": 200,          // 状态码：200 成功，其他为错误码
  "msg": "success",     // 提示信息
  "data": { ... }       // 业务数据
}
```

**常用状态码定义**:
- `200`: 成功
- `400`: 参数错误
- `401`: 未认证/Token失效
- `403`: 无权限
- `500`: 服务器内部错误

### 1.3 字段命名
- **JSON 字段**: 统一使用 **小驼峰 (camelCase)**，例如 `nickName`, `avatarUrl`。
- **数据库字段**: 保持 `snake_case`，后端 Entity/DTO 需自行处理映射。
- **时间格式**: `yyyy-MM-dd HH:mm:ss`

---

## 2. 认证模块 (`AuthController`)
**Base URL**: `/api/auth`

### 2.1 登录
- **URL**: `/login`
- **Method**: `POST`
- **说明**: 支持微信授权码登录或手机号密码登录
- **请求体**:
```json
{
  "loginType": "wechat", // 登录类型: "wechat" 或 "phone"
  "code": "wx_login_code...", // 微信登录必填
  "phone": "13800000000",     // 手机登录必填
  "password": "encrypted_pwd" // 手机登录必填
}
```
- **响应数据**:
```json
{
  "token": "eyJhbGciOiJIUzI1Ni...", // JWT Token
  "userInfo": {
    "id": 1001,
    "nickName": "用户A",
    "avatarUrl": "http://..."
  }
}
```

---

## 3. 用户模块 (`UserController`)
**Base URL**: `/api/user`

### 3.1 获取个人信息
- **URL**: `/profile`
- **Method**: `GET`
- **Header**: `Authorization: Bearer <token>`
- **响应数据**:
```json
{
  "id": 1001,
  "nickName": "跑腿小哥",
  "avatarUrl": "http://...",
  "phone": "13800000000",
  "gender": 1, // 0:未知, 1:男, 2:女
  "balance": 100.50,
  "school": "某某大学",
  "campus": "北校区",
  "studentId": "20210001",
  "wechatBound": true
}
```

### 3.2 更新个人信息
- **URL**: `/profile`
- **Method**: `PUT`
- **请求体** (选填需要修改的字段):
```json
{
  "nickName": "新昵称",
  "gender": 1,
  "birthday": "2000-01-01",
  "school": "大学名",
  "campus": "校区",
  "studentId": "2023001"
}
```
- **响应**: `null` (成功仅返回 code=200)

---

## 4. 地址模块 (`AddressController`)
**Base URL**: `/api/address`

### 4.1 地址列表
- **URL**: `/list`
- **Method**: `GET`
- **响应数据**:
```json
[
  {
    "id": 1,
    "contactName": "张三",
    "contactPhone": "13900000000",
    "addressName": "宿舍5栋",
    "detailAddress": "101室",
    "isDefault": true,
    "type": 0 // 0:通用, 1:取件, 2:送件
  }
]
```

### 4.2 新增地址
- **URL**: `/create`
- **Method**: `POST`
- **请求体**:
```json
{
  "contactName": "李四",
  "contactPhone": "13800000000",
  "addressName": "图书馆",
  "detailAddress": "正门",
  "isDefault": false,
  "type": 0
}
```
- **响应**: `{"id": 2}`

### 4.3 修改地址
- **URL**: `/update`
- **Method**: `PUT`
- **请求体**: `{ "id": 1, "contactName": "..." }`

### 4.4 删除地址
- **URL**: `/delete`
- **Method**: `DELETE`
- **Query**: `id=1`

---

## 5. 订单模块 (`OrderController`)
**Base URL**: `/api/order`

### 5.1 创建订单
- **URL**: `/create`
- **Method**: `POST`
- **请求体**:
```json
{
  "serviceType": 1, // 1:帮我买, 2:帮我送, 3:帮我取
  "pickupAddress": { // 取件地址快照 (可以是地址ID，也可以是完整对象)
    "addressName": "食堂",
    "detailAddress": "一楼窗口"
  },
  "deliveryAddress": { // 送达地址快照
    "addressName": "宿舍",
    "detailAddress": "5-101"
  },
  "remark": "不要辣",
  "weight": 2.5,
  "startTime": "2025-01-01 12:00:00",
  "genderLimit": 0, // 0:不限
  "tipFee": 2.00,
  "images": ["url1", "url2"]
}
```
- **响应**:
```json
{
  "orderId": "202501010001",
  "totalAmount": 12.50
}
```

### 5.2 订单列表
- **URL**: `/list`
- **Method**: `GET`
- **Query**:
    - `status`: (可选) 1:待接单, 2:进行中, 3:已完成...
    - `page`: 1
    - `pageSize`: 10
- **响应**:
```json
{
  "list": [
    {
      "id": "...",
      "serviceType": 1,
      "status": 1,
      "totalAmount": 12.50,
      "createTime": "..."
    }
  ],
  "total": 100
}
```

### 5.3 订单详情
- **URL**: `/detail/{id}`
- **Method**: `GET`

### 5.4 预估价格
- **URL**: `/estimate`
- **Method**: `POST`
- **请求体**: `{ "distance": 1.5, "weight": 2.0 }`
- **响应**: `{ "price": 5.00 }`

---

## 6. 公共模块 (`CommonController`)
**Base URL**: `/api/common`

### 6.1 文件上传
- **URL**: `/upload`
- **Method**: `POST`
- **Header**: `Content-Type: multipart/form-data`
- **Form-Data**: `file` (文件对象)
- **响应**:
```json
{
  "url": "https://oss.example.com/images/123.jpg"
}
```

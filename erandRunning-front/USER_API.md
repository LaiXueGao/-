# User-Side API Documentation

This document defines the REST API endpoints for the user client of the Erand Running app.
Base URL: `https://api.example.com` (Configure in `utils/config.js`)

Response Format:
```json
{
  "code": 200,      // 200: Success, other: Error
  "msg": "success", // Message
  "data": { ... }   // Data payload
}
```

## 1. Authentication (`/api/auth`)

### Login
- **URL**: `/api/auth/login`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "type": "wechat", // or "phone"
    "code": "wx_login_code", // for wechat
    "phone": "13800000000", // for phone (optional if type=wechat)
    "password": "hashed_password" // for phone
  }
  ```
- **Response**:
  ```json
  {
    "token": "jwt_token_string",
    "userInfo": { "id": 1, "nickname": "..." }
  }
  ```

## 2. User Profile (`/api/user`)

### Get Profile
- **URL**: `/api/user/profile`
- **Method**: `GET`
- **Headers**: `Authorization: Bearer <token>`
- **Response**:
  ```json
  {
    "id": 1,
    "nickname": "Runner",
    "avatar_url": "http://...",
    "phone": "138...",
    "gender": 1,
    "balance": 100.00
    // ... other fields
  }
  ```

### Update Profile
- **URL**: `/api/user/profile`
- **Method**: `PUT`
- **Body**:
  ```json
  {
    "nickname": "New Name",
    "gender": 1,
    "birthday": "2000-01-01",
    "school": "University",
    "campus": "North Campus",
    "student_id": "2021001"
  }
  ```

### Upload Avatar
- **URL**: `/api/user/upload/avatar`
- **Method**: `POST`
- **Content-Type**: `multipart/form-data`
- **File**: `file`
- **Response**: `{ "url": "http://.../avatar.jpg" }`

## 3. Address Management (`/api/address`)

### List Addresses
- **URL**: `/api/address/list`
- **Method**: `GET`
- **Response**: `[ { "id": 1, "address_name": "Dorm", ... }, ... ]`

### Get Address Detail
- **URL**: `/api/address/detail`
- **Method**: `GET`
- **Query**: `id=1`

### Create Address
- **URL**: `/api/address/create`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "contact_name": "John",
    "contact_phone": "138...",
    "address_name": "Dorm 5",
    "detail_address": "Room 302",
    "latitude": 39.9,
    "longitude": 116.4,
    "is_default": 1,
    "type": 0
  }
  ```

### Update Address
- **URL**: `/api/address/update`
- **Method**: `PUT`
- **Body**: `{ "id": 1, ...fields_to_update }`

### Delete Address
- **URL**: `/api/address/delete`
- **Method**: `DELETE`
- **Body**: `{ "id": 1 }`

## 4. Order Management (`/api/order`)

### Create Order
- **URL**: `/api/order/create`
- **Method**: `POST`
- **Body**:
  ```json
  {
    "service_type": 1, // 1: Buy, 2: Fetch, etc.
    "pickup_address_json": { ... }, // Full address object
    "delivery_address_json": { ... },
    "pickup_lat": 39.9,
    "pickup_lng": 116.3,
    "delivery_lat": 39.92,
    "delivery_lng": 116.35,
    "remark": "Fragile",
    "weight": 2.5,
    "start_time": "2023-10-01 14:00:00",
    "auto_cancel_minutes": 30,
    "gender_limit": 0,
    "images": ["url1", "url2"],
    "coupon_id": 1 // Optional
  }
  ```
- **Response**: `{ "orderId": 12345, "payParams": { ... } }`

### Calculate Fee (Estimate)
- **URL**: `/api/order/estimate`
- **Method**: `POST`
- **Body**: `{ "distance": 1.5, "weight": 2.0, "time": "..." }`
- **Response**: `{ "base_fee": 5.0, "total_fee": 5.0 }`

### Get Order List
- **URL**: `/api/order/list`
- **Method**: `GET`
- **Query**: `status=1&page=1&pageSize=10`
- **Response**:
  ```json
  {
    "list": [ ... ],
    "total": 100
  }
  ```

### Get Order Detail
- **URL**: `/api/order/detail`
- **Method**: `GET`
- **Query**: `id=12345`
- **Response**:
  ```json
  {
    "id": 12345,
    "status": 2,
    "runner": { "nickname": "Runner A", "phone": "..." },
    "logs": [ { "status": 1, "created_at": "..." }, ... ]
    // ... all order fields
  }
  ```

### Cancel Order
- **URL**: `/api/order/cancel`
- **Method**: `POST`
- **Body**: `{ "id": 12345, "reason": "..." }`

## 5. Coupon (`/api/coupon`)

### My Coupons
- **URL**: `/api/coupon/my`
- **Method**: `GET`
- **Query**: `status=0` (0: Unused, 1: Used, 2: Expired)

## 6. Common

### Upload File
- **URL**: `/api/common/upload`
- **Method**: `POST`
- **File**: `file`
- **Response**: `{ "url": "http://..." }`

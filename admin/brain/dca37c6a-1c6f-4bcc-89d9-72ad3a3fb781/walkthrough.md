# User API Backend Implementation Walkthrough

## 1. Overview
Completed the backend implementation for the User Client API of "Erand Running". The system provides Authentication, User Profile, Address, Order, and Coupon management.

## 2. Changes Made

### 2.1 Configuration & Dependencies
- **Dependencies**: 
    - `mybatis-plus-spring-boot3-starter` (3.5.7) - *Critical: use `boot3` starter for Spring Boot 3.x compatibility.*
    - `jjwt`
    - `fastjson2`
    - `mysql-connector-j`
    - `lombok`
- **Config**: Created `application.yml` with database and MyBatis Plus settings.
- **Web Config**: Added `WebConfig` and `LoginInterceptor` for JWT authentication.

### 2.2 Common Module
- `Result.java`: Standardized API response wrapper.
- `GlobalExceptionHandler.java`: Centralized error handling.
- `JwtUtils.java`: JWT generation and parsing.
- `CommonController.java`: Generic file upload endpoint.

### 2.3 Feature Modules
| Module | Components | Description |
| :--- | :--- | :--- |
| **User** | `User`, `UserMapper`, `UserService`, `UserController`, `AuthController` | Login (Phone/WeChat), Profile management, Avatar upload. |
| **Address** | `Address`, `AddressMapper`, `AddressService`, `AddressController` | CRUD for shipping addresses, Default address handling. |
| **Order** | `Orders`, `OrderMapper`, `OrderService`, `OrderController` | Create, Estimate, List, Detail, Cancel orders. |
| **Coupon** | `Coupon`, `CouponMapper`, `CouponService`, `CouponController` | List user coupons. |

## 3. Verification Plan

### 3.1 Prerequisite
- Ensure MySQL is running on `localhost:3306`.
- Create database `erandRunning`.
- Run the application `ErandRunningApplication`.
- **IMPORTANT**: If dependencies changed, reload Maven project in your IDE.

### 3.2 Verification Steps (Curl)

#### **1. Authentication**
Login to get a token.
```bash
curl -X POST http://localhost:8080/api/auth/login \
-H "Content-Type: application/json" \
-d '{"type":"phone", "phone":"13800000000", "password":"mock_password"}'
```
*Note: In `UserServiceImpl`, password check is currently simple equality. For phone login, you need to manually insert a user with phone/password in DB first, or use "wechat" type to auto-register.*

**Auto-Register via WeChat Mock:** 
```bash
curl -X POST http://localhost:8080/api/auth/login \
-H "Content-Type: application/json" \
-d '{"type":"wechat", "code":"test_code_123"}'
```
*Response will contain `token`. Use this token in subsequent requests as `Authorization: Bearer <token>`.*

#### **2. User Profile**
```bash
curl -X GET http://localhost:8080/api/user/profile \
-H "Authorization: Bearer <YOUR_TOKEN>"
```

#### **3. Address**
Create Address:
```bash
curl -X POST http://localhost:8080/api/address/create \
-H "Authorization: Bearer <YOUR_TOKEN>" \
-H "Content-Type: application/json" \
-d '{"contactName":"John", "contactPhone":"13800138000", "addressName":"Uni Dorm", "detailAddress":"Room 101", "isDefault":1}'
```

List Addresses:
```bash
curl -X GET http://localhost:8080/api/address/list \
-H "Authorization: Bearer <YOUR_TOKEN>"
```

#### **4. Order**
Create Order:
```bash
curl -X POST http://localhost:8080/api/order/create \
-H "Authorization: Bearer <YOUR_TOKEN>" \
-H "Content-Type: application/json" \
-d '{"serviceType":1, "remark":"Help me buy lunch", "amount": 15.00}'
```

List Orders:
```bash
curl -X GET "http://localhost:8080/api/order/list?status=1" \
-H "Authorization: Bearer <YOUR_TOKEN>"
```

## 4. Notes
- **Database Schema**: The entities expect tables `user`, `address`, `orders`, `coupon` to exist. You may need to enable `auto-ddl` or manually create these tables matching the Entity fields.
- **Images**: Uploaded images are stored in `src/main/resources/static/images`.

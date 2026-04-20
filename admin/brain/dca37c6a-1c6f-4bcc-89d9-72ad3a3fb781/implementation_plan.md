# User API Backend Implementation Plan

## Goal Description
Implement the backend REST API for the User Client of "Erand Running". This includes Authentication, User Profile, Address Management, Order Management, and Coupon functionalities as defined in `USER_API.md`.

## User Review Required
> [!IMPORTANT]
> The original request mentioned `API_DOCUMENTATION.md` for schema, but it could not be found. Entities will be designed based on JSON responses in `USER_API.md`. Please review the inferred schema in the "Proposed Changes" section.

## Proposed Changes

### Dependencies
#### [MODIFY] [pom.xml](file:///d:/erandRunning-backed/erandRunning/pom.xml)
- Add `mybatis-plus-boot-starter` (replace standard mybatis if compatible, or add alongside).
- Add `jjwt` for JWT authentication.
- Add `fastjson2` for JSON parsing.

### Common Module
#### [NEW] [Result.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/common/Result.java)
- Standard response wrapper (code, msg, data).

#### [NEW] [GlobalExceptionHandler.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/common/GlobalExceptionHandler.java)
- Handle runtime exceptions and return `Result`.

#### [NEW] [JwtUtils.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/utils/JwtUtils.java)
- Token generation and parsing.

#### [NEW] [LoginInterceptor.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/interceptor/LoginInterceptor.java)
- Verify JWT token for protected endpoints.

#### [NEW] [WebConfig.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/config/WebConfig.java)
- Register interceptors and CORS configuration.

### User Module
#### [NEW] [User.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/User.java)
- Fields: `id`, `nickname`, `phone`, `password`, `gender`, `avatarUrl`, `balance`, `birthday`, `school`, `campus`, `studentId`, `openid` (for WeChat).

#### [NEW] [UserController.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/UserController.java)
- `/api/auth/login`: Support WeChat (mock if no appid) and Phone login.
- `/api/user/profile`: Get/Update user info.
- `/api/user/upload/avatar`: Upload avatar image.

### Address Module
#### [NEW] [Address.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Address.java)
- Fields: `id`, `userId`, `contactName`, `contactPhone`, `addressName`, `detailAddress`, `latitude`, `longitude`, `isDefault`, `type`.

#### [NEW] [AddressController.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/AddressController.java)
- CRUD operations for user addresses.

### Order Module
#### [NEW] [Orders.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Orders.java)
- Fields: `id`, `userId`, `status`, `serviceType`, `pickupAddress`, `deliveryAddress`, `amount`, `remark`, `createTime`, `payTime`, `runnerId`.
- Note: Using `Orders` to avoid SQL keyword conflict with `ORDER`.

#### [NEW] [OrderController.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/OrderController.java)
- `/api/order/create`: Create new order.
- `/api/order/estimate`: Calculate fee.
- `/api/order/list`: List user orders.
- `/api/order/detail`: Get order details.
- `/api/order/cancel`: Cancel order.

### Coupon Module
#### [NEW] [Coupon.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/entity/Coupon.java)
- Basic fields.

#### [NEW] [CouponController.java](file:///d:/erandRunning-backed/erandRunning/src/main/java/com/gk/erandrunning/controller/CouponController.java)
- `/api/coupon/my`: valid/used/expired coupons.

## Verification Plan
### Manual Verification
Since there is no frontend provided in the user workspaces for testing (metadata only defines backend workspace), I will verify using generated `curl` commands or manual Unit Tests.

1.  **Start Application**: Run `ErandRunningApplication`.
2.  **Test Login**:
    - POST `/api/auth/login` with phone/password.
    - Verify token returned.
3.  **Test Profile**:
    - GET `/api/user/profile` with token.
4.  **Test Address**:
    - POST `/api/address/create` to add an address.
    - GET `/api/address/list` to see it.
5.  **Test Order**:
    - POST `/api/order/create` to create an order.
    - GET `/api/order/detail?id={id}` to verify.

### Automated Tests
- Create `UserApiTest.java` to invoke controller methods directly or using MockMvc if feasible fast setup.

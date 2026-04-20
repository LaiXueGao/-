# 微信一键授权登录任务清单

## 前端部分 (Uni-app)
- [x] 确认登录页面已有微信登录按钮。
- [x] 实现 `handleWechatLogin` 方法调用 `uni.login`。
- [x] 调用后端登录接口并处理 Token 存储与页面跳转。

## 后端部分 (Spring Boot)
- [x] 在 `application.yml` 中添加微信小程序配置（AppID, AppSecret）。
- [x] 创建微信服务配置类或工具类，用于调用微信 API (WebConfig 中注册 RestTemplate)。
- [x] 替换 `UserServiceImpl` 中的模拟逻辑为真实微信 API 调用逻辑。
- [x] 完善用户自动注册逻辑（首次登录自动创建账号）。

## 测试与联调
- [ ] 重启后端服务并测试小程序环境下的登录流程。
- [x] 验证 OpenID 唯一性及 Token 有效性。

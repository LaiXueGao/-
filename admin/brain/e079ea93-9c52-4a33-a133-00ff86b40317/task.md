# 订单服务类型显示优化任务

## 任务背景
在目前的系统中，多个不同的服务（如校外服务、打印服务、行李代搬等）在订单列表中统一显示为“代买咖啡”或通用的“跑腿服务”。这是因为前端订单创建页面使用了相同的或不唯一的 `serviceType`，且订单列表组件的类型映射关系不完整。

## 任务目标
1.  **精简服务类型映射**，仅保留六种：帮忙取、帮忙送、校外服务、打印服务、行李代搬、驿站代取。
2.  **更新数据库文档**，反映新的 1-6 映射关系。
3.  **重新配置所有下单页面**，使用新的 ID。
4.  **同步优化所有显示组件**。

## 待办清单
- [ ] 重新定义服务类型映射表 (1-6)
- [ ] 修改 `exam.sql` 中的 `service_type` 字段注释
- [ ] 修改 `pages/user/order/create.vue` 处理 `pickup(1)` 和 `delivery(2)`
- [ ] 修改 `pages/user/order/create_off_campus.vue` 发送 `serviceType: 3`
- [ ] 修改 `pages/user/service/print.vue` 发送 `serviceType: 4`
- [ ] 修改 `pages/user/service/luggage.vue` 发送 `serviceType: 5`
- [ ] 修改 `pages/user/service/express.vue` 发送 `serviceType: 6`
- [ ] 同步修改 `user-order-list.vue`、`delivery-order-list.vue`、以及两个详情页的映射逻辑
- [ ] 验证显示是否正确

# 任务描述：基于数据库结构生成后端 API 清单及管理后台接口配置

## 目标
1. 分析提供的 `exam.sql` 数据库文件。
2. 梳理业务涉及的后台管理 API 接口需求。
3. 在现有的 Vue2 后台管理项目中生成对应的 API 请求封装文件（Axios）。
4. 向用户返回后端开发需要实现的核心 API 列表。

## 进度
- [x] 读取 `exam.sql` 并解析相关表结构（用户、骑手、订单、金额、售后、配置等）。
- [x] 分析 Vue2 项目路由结构（`src/router/index.js`），与数据库对应。
- [x] 创建并写入前端请求工具与接口文件（`src/utils/request.js`, `src/api/user.js`, `src/api/order.js`, `src/api/config.js`, `src/api/data.js`）。
- [x] 整理后端 API 清单并输出给用户，用于下一步的后端开发。

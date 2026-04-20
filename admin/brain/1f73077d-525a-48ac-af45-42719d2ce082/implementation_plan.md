# 实施计划：修复收入详情页默认时间与数据展示问题

## 1. 问题分析
- **数据库查询表**：后端使用的是 `wallet_logs` 表，记录用户的资金流水。
- **数据为空原因**：前端请求参数中的 `month` 为 `2025-11`，后端根据该月份过滤，若库中无数据则返回空。
- **时间不默认原因**：前端 `income-detail.vue` 的 `data` 选项中 `selectedMonth` 被硬编码为 `2025-11`。

## 2. 修改方案
### 前端修改 (`erandRunning-front/pages/delivery/income/income-detail.vue`)
- 在 `onLoad` 生命周期或 `data` 初始化时，动态获取当前年份和月份，格式化为 `YYYY-MM` 后赋值给 `selectedMonth`。
- 清理 `data` 中残留的硬编码模拟数据，如 `monthIncome` 和 `dailyStats` 等。

## 3. 预期效果
- 打开“流水详情”页，默认显示当前月份。
- 若当前月份有真实流水（`wallet_logs` 表对应记录），则能正确加载展示。

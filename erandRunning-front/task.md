# 任务清单

## ✅ 已完成

### AI 智能助手 - 多轮对话下单流程 (2026-03-01)
- [x] 重写 `pages/user/assistant/chat.vue`，实现完整下单对话流程
- [x] 实现 `type=ask` 信息收集卡片（字段进度展示）
- [x] 实现 `type=draft` 草稿确认卡片（一键确认下单）
- [x] 实现 `type=chips` 快捷选项气泡
- [x] 自定义渐变导航栏 + 打字指示器动画
- [x] 降级本地模拟逻辑（后端未通时多轮收集地址）
- [x] `api/ai.js` 新增 `confirmOrder` 接口
- [x] `pages.json` 设置 chat 页为自定义导航

### 之前的任务
- [x] AI 机器人悬浮按钮 (`components/ai-agent/ai-agent.vue`)
- [x] AI 对话页面初版 (`pages/user/assistant/chat.vue`)
- [x] 通义千问 API 集成（后端）
- [x] 促销页面开发（new_user.vue, door_service.vue, limited_discount.vue）

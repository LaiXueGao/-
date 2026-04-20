# 实施计划 (Implementation Plan)

## 目标
响应用户需求，在用户端的右下角增加一个名为 `ai-agent` 的悬浮机器人组件，点击后跳转到系统的 `chat.vue`，实现智能回复交互（支持下单、查单等功能）。

## 技术实现步骤
1. **构建全局悬浮组件 `ai-agent.vue`**：
   - 使用绝对流定位 `fixed` 并定位于页面右下底部区域。
   - 增加微互动效果：进入页面后自动向上漂浮气泡文本和默认微动画。
   - 点击组件触发 `openChat` 事件，通过 `uni.navigateTo` 导航至预开发好的 `pages/user/assistant/chat` 智能助手页。

2. **视图层按角色植入组件**：
   - 用户端主要涉及三个底层关键页面：
     - `pages/index/index.vue`
     - `pages/user/order/list.vue`
     - `pages/user/profile/index.vue`
   - 对以上所有的入口应用 `v-if="currentRole === 'user'"` 控制访问。在此条件之外的“骑手视角”，机器人助手不会抛出遮挡视线。

3. **测试与交互集成**：
   - 确保 `chat.vue` 的机器人占位符 `static/ai-avatar.png` 失效时能稳定降级或呈现（如果系统已有图片即可渲染，悬浮机器人本身使用纯文本 Emoji 避免加载问题）。
   - 检查打包兼容性和报错情况。

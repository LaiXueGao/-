# AI 智能体后端开发文档

> [!IMPORTANT]
> 编译状态：✅ Maven 编译通过（`mvn compile` 退出码 0）

## 代码架构总览

```
controller/
  └── AiController.java          ← 对外暴露 4 个 API 端点

service/
  ├── AiChatService.java         ← 核心聊天接口
  ├── AiSessionService.java      ← 会话管理接口
  ├── AiMessageService.java      ← 消息 CRUD 接口
  ├── AiOrderDraftService.java   ← 草稿生成接口
  └── impl/
      ├── AiChatServiceImpl.java       ← 🧠 意图识别 & 消息分发核心
      ├── AiSessionServiceImpl.java    ← 会话创建（UUID）
      ├── AiMessageServiceImpl.java    ← 消息持久化
      └── AiOrderDraftServiceImpl.java ← 自然语言解析 → 草稿

entity/
  ├── AiSession.java      ← 映射 ai_sessions 表
  ├── AiMessage.java      ← 映射 ai_messages 表
  └── AiOrderDraft.java   ← 映射 ai_order_drafts 表

mapper/
  ├── AiSessionMapper.java
  ├── AiMessageMapper.java
  └── AiOrderDraftMapper.java
```

## API 接口说明

### 1. 创建会话

**`POST /api/ai/session`**

| 字段 | 说明 |
|------|------|
| 鉴权 | ✅ 需要 Bearer Token |
| 请求体 | 可为空（userId 从 token 解析） |

**响应示例：**
```json
{
  "code": 200,
  "msg": "success",
  "data": {
    "sessionId": "15"
  }
}
```

---

### 2. 发送消息（核心对话）

**`POST /api/ai/chat`**

**请求体：**
```json
{
  "sessionId": "15",
  "content": "帮我取一下菜鸟驿站的快递送到3号宿舍",
  "context": { "orderId": "123" },
  "type": "text"
}
```

**响应类型说明：**

| type | 含义 | content 内容 |
|------|------|-------------|
| `text` | 纯文本回复 | `null` |
| `order` | 推荐订单卡片 | 订单对象（id/orderNo/statusText/description） |
| `draft` | 订单草稿气泡 | 草稿对象（draftId/pickupAddress/deliveryAddress/...） |

**跑腿指令响应示例（type = draft）：**
```json
{
  "code": 200,
  "data": {
    "reply": "好的！我已经根据您的描述生成了一个订单草稿，请确认信息后提交。",
    "type": "draft",
    "content": {
      "draftId": "3",
      "serviceType": 2,
      "pickupAddress": { "detailAddress": "菜鸟驿站", "contactName": "", "contactPhone": "" },
      "deliveryAddress": { "detailAddress": "3号宿舍", "contactName": "", "contactPhone": "" },
      "remark": "帮我取一下菜鸟驿站的快递送到3号宿舍",
      "estimatedAmount": 0.00,
      "status": 0
    }
  }
}
```

---

### 3. 获取历史消息

**`GET /api/ai/session/{sessionId}/messages?page=1&size=20`**

**响应示例：**
```json
{
  "code": 200,
  "data": {
    "total": 4,
    "records": [
      {
        "id": "1",
        "isMe": true,
        "type": "text",
        "content": "帮我看看订单 DD202305200001",
        "createTime": "2026-02-28 20:00:00"
      },
      {
        "id": "2",
        "isMe": false,
        "type": "order",
        "content": {
          "id": "123",
          "orderNo": "DD123",
          "statusText": "配送中",
          "description": "取快递 · 帮我取菜鸟驿站"
        },
        "createTime": "2026-02-28 20:00:05"
      }
    ]
  }
}
```

---

### 4. 独立草稿生成（可选）

**`POST /api/ai/order/draft`**

```json
{ "content": "帮我去东门超市买一瓶农夫山泉送到图书馆门口" }
```

> [!NOTE]
> chat 接口已整合此能力（识别到跑腿意图自动返回 `type=draft`），此接口为独立调用备用。

---

## 意图识别逻辑

```
用户输入
  │
  ├── 含跑腿关键词（帮我/取快递/送到/买...）& 无查询词 → ORDER_CREATE → 返回 draft
  │
  ├── 含订单号/查询词（DD/查订单/状态/进度...）      → ORDER_QUERY → 返回 order 卡片
  │
  └── 其他（你好/收费/多久/取消...）                → CONSULT    → 返回 text 文本
```

## 大模型接入扩展点

> [!TIP]
> 以下两处 TODO 注释是接入真实大模型的扩展点，无需改动其他代码

| 文件 | 方法 | 说明 |
|------|------|------|
| `AiOrderDraftServiceImpl.java` | `parseContentToAddresses()` | 替换为 LLM API 解析地址，返回结构化 JSON |
| `AiChatServiceImpl.java` | `handleConsult()` / `generateConsultReply()` | 替换为 LLM API 问答，获取智能回复文本 |

**接入示例（DeepSeek/通义千问）：**
```java
// 在 parseContentToAddresses() 中替换：
String prompt = "从以下文本提取收件地址和取件地址，返回JSON格式：\\n" + content;
String llmResponse = callLlmApi(prompt); // 调用大模型 API
return JSON.parseObject(llmResponse);
```

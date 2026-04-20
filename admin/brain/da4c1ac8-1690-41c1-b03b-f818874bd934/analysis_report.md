# 电商客服 AI 智能体项目全方位分析报告

## 一、项目核心信息梳理

### 1. 项目定位与目标
*   **核心业务场景**：电商行业售后与日常咨询自动化。
*   **解决痛点**：减轻人工客服压力、提速常见问题（订单查询、退货、政策咨询）的回应。
*   **目标用户**：电商平台运营方（B端）及最终消费者（C端）。
*   **核心价值**：通过 RAG（检索增强生成）和 Tool-use（工具调用）实现 7x24 小时精准服务。

### 2. 技术栈全景
| 维度 | 技术选型 | 说明 |
| :--- | :--- | :--- |
| **前端** | Streamlit | 快速构建响应式聊天界面，支持会话状态管理。 |
| **核心框架** | LangChain & LangGraph | 负责 Agent 编排、工具路由、多轮对话状态机。 |
| **LLM** | Ollama (Qwen 4B) | 本地化部署模型，兼顾隐私、延迟与成本。 |
| **向量数据库** | FAISS | 本地向量存储，用于存储政策文档（Shipping, Returns, FAQ）。 |
| **持久化** | SQLite | 存储对话 Checkpoints，支持多线程会话恢复。 |
| **中间件** | LangSmith (可选) | 链路追踪与调试（需 API Key 配置）。 |
| **数据格式** | JSON/SQLite | 存储工单数据与聊天记录。 |

### 3. 项目架构
```mermaid
graph TD
    User((用户)) <--> Streamlit[Streamlit UI]
    Streamlit <--> Main[LangGraph Agent]
    
    subgraph "LangGraph 状态机"
        Main --> AgentNode[Agent Node: Reasoning]
        AgentNode -- "Need Tool?" --> ToolNode[Tool Node: Execution]
        ToolNode --> AgentNode
        AgentNode -- "Final Answer" --> END
    end
    
    ToolNode --> Tools{工具集}
    Tools --> OrderDB[(订单模拟库)]
    Tools --> RAG[RAG Retriever]
    Tools --> TicketStore[工单存储 - JSON]
    
    RAG --> FAISS[(FAISS Vector Stores)]
    FAISS --> PDF_Docs[政策 PDFs]
    
    Main <--> SQLite[(SQLite: 会话持久化)]
```

### 4. 核心功能模块
| 模块 | 输入 | 输出 | 核心逻辑 | 依赖 |
| :--- | :--- | :--- | :--- | :--- |
| **Agent 控制中枢** | 用户消息、会话上下文 | AI 回复、工具调用指令 | 基于 System Prompt 进行意图识别与推理 | `main.py`, `prompt.py` |
| **RAG 检索模块** | 语义查询字符串 | 相关文档片段 | 加载 FAISS 索引并进行相似度计算 | `retriever.py`, FAISS |
| **订单查询工具** | Order ID | 订单状态描述 | 内存模拟数据库匹配（可扩展至 SQL） | `tools.py` |
| **工单管理模块** | 问题详情 | Ticket ID、存储记录 | 创建 JSON 持久化记录并返回工单号 | `ticket_store.py` |

---

## 二、代码质量与技术实现分析

### 1. 代码结构与规范
*   **优点**：
    *   目录分工明确：`rag/` 处理检索，`storage/` 处理持久化。
    *   模块化程度高：Tools 独立于 Agent 逻辑，易于扩展。
    *   System Prompt 独立：维护方便。
*   **不足**：
    *   **缺乏类型守卫**：虽然使用了 `TypedDict`，但运行时校验较弱。
    *   **配置硬编码**：数据库路径、模型名称直接硬编码在代码中，未完全使用 `.env`。
    *   **错误处理覆盖率**：部分工具（如 RAG）在文档缺失时返回字符串，未通过异常机制上报给 Agent 处理。

### 2. 核心业务逻辑分析
*   **LangGraph 实现**：采用了 `StateGraph` 构建循环逻辑（Agent -> Tools -> Agent），这是处理多步任务的标准做法。
*   **RAG 实现**：
    *   **优点**：按类别（Returns/Shipping/General）拆分向量空间，减少干扰。
    *   **缺点**：每次启动加载多个 Retriever，内存开销大；冷启动慢（如果没有生成索引）。
*   **Streamlit 交互**：使用了 `st.write_stream` 提升用户体验，支持流式输出。

### 3. 安全性分析
*   **API 密钥**：建议将 `LANGCHAIN_API_KEY` 等环境变量强制放入 `.env` 并加入 `.gitignore`。
*   **输入校验**：`check_order_status` 有基础校验，但缺乏对非法字符（如 SQL 注入风险，若后续换成实时 DB）的深度防控。
*   **反序列化风险**：`FAISS.load_local` 使用了 `allow_dangerous_deserialization=True`。在加载不可信的索引文件时存在安全隐患，应确保索引文件只能由系统生成。

---

## 三、环境与部署分析

### 1. 环境依赖根因分析
*   **过往问题回顾**：Python 环境冲突、Streamlit 启动失败。
*   **根因分析**：
    *   **冲突**：langchain、langchain-community 与 langchain-core 版本不一致。
    *   **失败**：Streamlit 在 Windows 下如果没有正确安装 C++ Build Tools，某些 C 扩展（如 FAISS）可能报错。
    *   **CSP 拦截**：如果 Streamlit 运行在代理环境下，Websocket 连接常被 CSP 策略或防火墙拦截。

### 2. 部署方案建议
*   **本地开发**：使用 `Venv` 或 `Conda` 环境隔离。
*   **生产环境 (Docker)**：
    ```dockerfile
    FROM python:3.10-slim
    WORKDIR /app
    COPY requirements.txt .
    RUN pip install -r requirements.txt
    COPY . .
    # Ollama 由于需要 GPU 建议单独作为容器运行并网络互通
    EXPOSE 8501
    CMD ["streamlit", "run", "app.py", "--server.port=8501", "--server.address=0.0.0.0"]
    ```

---

## 四、测试与质量保障

### 1. 测试用例设计
| 分类 | 场景 | 预期结果 |
| :--- | :--- | :--- |
| **单元测试** | 输入 ORD-123 调用 `check_order_status` | 返回 "In Transit" |
| **集成测试** | 提问 "我的订单 ORD-123 在哪？" | Agent 准确调用工具并总结状态 |
| **边界测试** | 输入超长非法 Order ID | 系统提示 ID 格式不正确，不崩溃 |
| **RAG 测试** | 提问偏僻政策内容 | 检索出的 Top-K 文档与其语义高度相关 |

### 2. 自动化框架建议
*   使用 **Pytest** 框架。
*   针对 LLM 输出稳定性，引入 **LangSmith Evaluation** 或自定义语义基准测试集。

---

## 五、优化与迭代建议

1.  **代码优化**：
    *   引入 `pydantic` 进行严格的输入模型校验。
    *   实现 RAG 的 **Lazy Loading**，仅在需要特定分类时加载向量库。
2.  **功能优化**：
    *   **智能兜底**：当工具返回错误时，Agent 自动切换至人工客服建议。
    *   **多语言支持**：集成翻译 Prompt 模板。
3.  **架构优化**：
    *   由 `SqliteSaver` 升级为 **Persistent VectorStore**（如 Pinecone 或 Milvus），支持海量文档。
    *   引入 **Celery** 异步处理耗时长的工单创建或通知任务。
4.  **成本优化**：
    *   模型蒸馏：使用 4B 模型处理简单意图，复杂推理转发给 14B 模型。
    *   缓存机制：引入语义缓存（Semantic Cache），对重复问题直接返回。

---

## 六、项目交付文档 (摘要)

### 1. README (核心内容)
*   **启动步骤**：`pip install`, `ollama pull qwen3:4b`, `streamlit run app.py`。
*   **环境变量**：创建 `.env` 并填写 `LANGCHAIN_TRACING_V2=true` 等。

### 2. 上线检查清单
- [ ] 环境变量配置（.env）
- [ ] 向量库索引是否已预构建
- [ ] 数据库权限是否正确（./chatbot.db）
- [ ] Ollama 服务是否在后台运行

---

## 七、项目亮点与风险预警

*   **亮点**：本地化全栈链路，不依赖外网 API（保护数据隐私）；LangGraph 编排使逻辑高度可控。
*   **风险**：本地 LLM 性能上限（可能在复杂推理中幻觉）；FAISS 索引文件损坏风险。

---
**分析人**：Antigravity (系统架构师/资深全栈专家)
**日期**：2026-04-12

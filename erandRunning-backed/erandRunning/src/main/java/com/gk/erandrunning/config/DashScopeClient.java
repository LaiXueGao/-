package com.gk.erandrunning.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * 通义千问 DashScope API 客户端
 * 封装 HTTP 调用，提供简洁的 chat / extract 两个方法
 *
 * 文档参考：https://help.aliyun.com/zh/model-studio/use-qwen-by-calling-api
 */
@Slf4j
@Component
public class DashScopeClient {

    @Value("${ai.dashscope.api-key}")
    private String apiKey;

    @Value("${ai.dashscope.model}")
    private String model;

    @Value("${ai.dashscope.base-url}")
    private String baseUrl;

    /** 复用 HttpClient 实例，线程安全 */
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * 通用对话接口
     * 支持传入 system prompt + 用户消息列表
     *
     * @param systemPrompt 系统提示词（可为 null）
     * @param userMessage  用户消息
     * @return 模型回复文本
     */
    public String chat(String systemPrompt, String userMessage) {
        // 构建 messages 数组
        JSONArray messages = new JSONArray();

        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            JSONObject sysMsg = new JSONObject();
            sysMsg.put("role", "system");
            sysMsg.put("content", systemPrompt);
            messages.add(sysMsg);
        }

        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        return callApi(messages);
    }

    /**
     * 信息提取接口：专门用于从自然语言中提取结构化 JSON
     *
     * @param content 用户自然语言输入
     * @return 大模型返回的原始 JSON 字符串（调用方负责解析）
     */
    public String extractJson(String content) {
        String systemPrompt = """
                你是一个物流信息提取助手。请从用户的自然语言描述中提取取件地址和送达地址信息。
                你必须严格返回以下 JSON 格式，不要包含任何解释文字，只返回 JSON：
                {
                  "serviceType": 1,
                  "pickupAddress": {
                    "detailAddress": "取件地点描述",
                    "contactName": "",
                    "contactPhone": ""
                  },
                  "deliveryAddress": {
                    "detailAddress": "送达地点描述",
                    "contactName": "",
                    "contactPhone": ""
                  },
                  "remark": "原始指令"
                }
                serviceType 规则：1=帮忙取，2=帮忙送，6=驿站代取，3=其他跑腿。
                如果信息不完整，对应字段填空字符串即可。
                """;
        return chat(systemPrompt, content);
    }

    /**
     * 多轮信息收集专用接口：根据用户补充内容和已有草稿状态，提取新填充的字段
     *
     * @param content 用户本轮输入的内容
     * @param state   当前已收集的草稿状态（用于在 prompt 中说明哪些字段已有值）
     * @return 大模型返回的原始 JSON 字符串，包含本轮能提取到的字段
     */
    public String extractOrderFields(String content,
            com.gk.erandrunning.service.impl.AiChatServiceImpl.OrderCollectState state) {
        String alreadyHas = buildAlreadyHasDesc(state);
        String systemPrompt = """
                你是一个跑腿订单信息智能提取助手。用户正在通过多轮对话填写跑腿订单信息。
                请从用户本轮的输入中提取以下字段，已有值的字段不需要再提取。
                
                已收集信息：
                """ + alreadyHas + """
                
                请从用户输入中提取以下 JSON 格式的信息（如果无法提取到有效信息，对应字段请务必返回 null 或空字符串，禁止填入"未知"或猜测信息）：
                {
                  "serviceType": null,
                  "remark": "具体寄取物品的名称或要求，如'一杯奶茶'、'一串钥匙'",
                  "pickupAddress": "取件地点的具体描述",
                  "deliveryAddress": "送达地点的具体描述",
                  "contactName": "联系人姓名",
                  "contactPhone": "11位手机号码"
                }
                serviceType 规则：1=帮忙取（如取文件/外卖），2=帮忙送（如送钥匙/送文件），6=驿站代取（专门取快递包裹），3=其他跑腿。
                只返回 JSON，不要任何解释。
                """;
        return chat(systemPrompt, content);
    }

    /**
     * 构建已有字段的描述文字，供 Prompt 中说明已知信息
     */
    private String buildAlreadyHasDesc(
            com.gk.erandrunning.service.impl.AiChatServiceImpl.OrderCollectState state) {
        StringBuilder sb = new StringBuilder();
        if (state.getRemark() != null && !state.getRemark().isEmpty()) {
            sb.append("物品/需求: ").append(state.getRemark()).append("\n");
        }
        if (state.getPickupAddress() != null && !state.getPickupAddress().isEmpty()) {
            sb.append("取件地址: ").append(state.getPickupAddress()).append("\n");
        }
        if (state.getDeliveryAddress() != null && !state.getDeliveryAddress().isEmpty()) {
            sb.append("送达地址: ").append(state.getDeliveryAddress()).append("\n");
        }
        if (state.getContactName() != null && !state.getContactName().isEmpty()) {
            sb.append("联系人称呼: ").append(state.getContactName()).append("\n");
        }
        if (state.getContactPhone() != null && !state.getContactPhone().isEmpty()) {
            sb.append("联系电话: ").append(state.getContactPhone()).append("\n");
        }
        if (sb.length() == 0) {
            return "暂无已收集信息";
        }
        return sb.toString();
    }

    /**
     * 智能客服对话接口：基于跑腿平台业务知识回答用户问题
     *
     * @param userMessage 用户问题
     * @return 模型回答文本
     */
    public String consultAnswer(String userMessage) {
        String systemPrompt = """
                你是"飞毛腿"跑腿平台的智能客服助手，名字叫小飞。你的职责是：
                1. 用简洁友好的语言回答用户关于平台的问题
                2. 解答订单流程、收费标准、配送时效、售后投诉等常见问题
                3. 引导用户使用平台功能（如下单、查询订单、联系配送员）
                
                平台基本信息：
                - 服务类型：取快递、帮我买、其他跑腿
                - 基础起步价：3元起，根据距离计算
                - 校内配送时效：正常 15~30 分钟
                - 待接单状态可免费取消
                - 所有跑腿员均经过实名认证
                
                回答要求：
                - 语气亲切，适当使用 emoji
                - 回复控制在 100 字以内
                - 不确定的信息不要编造，引导用户联系人工客服
                """;
        return chat(systemPrompt, userMessage);
    }

    // ===== 私有核心 HTTP 调用方法 =====

    /**
     * 调用 DashScope Chat Completions API
     *
     * @param messages JSONArray 格式的消息列表
     * @return 模型输出的文本内容
     */
    private String callApi(JSONArray messages) {
        // 构建请求体
        JSONObject input = new JSONObject();
        input.put("messages", messages);

        JSONObject parameters = new JSONObject();
        parameters.put("result_format", "message");

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        requestBody.put("input", input);
        requestBody.put("parameters", parameters);

        String bodyStr = requestBody.toJSONString();
        log.debug("DashScope 请求体: {}", bodyStr);

        try {
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(bodyStr))
                    .timeout(Duration.ofSeconds(30))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            String responseBody = response.body();
            log.debug("DashScope 响应: {}", responseBody);

            if (response.statusCode() != 200) {
                log.error("DashScope API 调用失败，状态码: {}, 响应: {}", response.statusCode(), responseBody);
                throw new RuntimeException("AI 服务调用失败，状态码: " + response.statusCode());
            }

            // 解析标准响应
            return parseResponse(responseBody);

        } catch (IOException | InterruptedException e) {
            log.error("DashScope API 网络异常: {}", e.getMessage(), e);
            throw new RuntimeException("AI 服务网络连接异常，请稍后重试");
        }
    }

    /**
     * 解析 DashScope 响应体，提取 content 文本
     *
     * 标准响应结构：
     * {
     *   "output": {
     *     "choices": [{
     *       "message": { "role": "assistant", "content": "..." }
     *     }]
     *   }
     * }
     */
    private String parseResponse(String responseBody) {
        try {
            JSONObject json = JSON.parseObject(responseBody);
            JSONObject output = json.getJSONObject("output");
            if (output == null) {
                log.error("DashScope 响应缺少 output 字段: {}", responseBody);
                throw new RuntimeException("AI 响应格式异常");
            }

            JSONArray choices = output.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject message = firstChoice.getJSONObject("message");
                if (message != null) {
                    return message.getString("content");
                }
            }

            // 兼容旧版 text 格式
            String text = output.getString("text");
            if (text != null) return text;

            throw new RuntimeException("AI 响应内容为空");
        } catch (Exception e) {
            log.error("DashScope 响应解析失败: {}", responseBody, e);
            throw new RuntimeException("AI 响应解析失败");
        }
    }
}

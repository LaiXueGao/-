package com.gk.erandrunning.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 【模拟微信支付网关 (Mock WebHook Gateway)】
 * 此模块专门部署于本地，伪装成独立的第三方支付服务器，用于验证跑腿系统对抗复杂状态机的鲁棒性。
 */
@RestController
@RequestMapping("/api/mock-wechat")
public class MockPayGatewayController {

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/unifiedOrder")
    public Map<String, Object> unifiedOrder(@RequestBody Map<String, Object> params) {
        String outTradeNo = (String) params.get("outTradeNo");
        // 获取前端传入的统一下单金额 (系统实际通过 order 查询算出的价格)
        BigDecimal totalAmount = new BigDecimal(params.get("totalAmount").toString());
        // 提取要回调给主系统的 webhook 接口地址
        String notifyUrl = (String) params.get("notifyUrl");

        // 1. 生成虚拟的 prepay_id
        String prepayId = "wx_mock_" + UUID.randomUUID().toString().replace("-", "");

        // 2. 状态机：拦截与控制点
        // 响应你的要求，目前已关闭所有故障与超时模拟规则，确保每一个订单 100% 畅通无阻，全部成功。
        boolean shouldFail = false;
        boolean shouldTimeout = false;

        // 3. 开启异步线程下发 WebHook 支付结果（模拟微信异步处理延迟）
        if (!shouldTimeout) {
            CompletableFuture.runAsync(() -> {
                try {
                    // 模拟网络处理或者用户正在输入指纹密码，强制延时 3 秒
                    Thread.sleep(3000); 

                    // 构建向外发送的回调报文载荷
                    Map<String, Object> notifyBody = new HashMap<>();
                    notifyBody.put("outTradeNo", outTradeNo);
                    notifyBody.put("transactionId", "txn_mock_" + System.currentTimeMillis());
                    
                    if (shouldFail) {
                        notifyBody.put("status", "PAY_FAIL");
                        System.out.println("====== [模拟网关] 正在发送失败回调, 单号: " + outTradeNo);
                    } else {
                        notifyBody.put("status", "SUCCESS");
                        System.out.println("====== [模拟网关] 正在发送成功回调, 单号: " + outTradeNo);
                    }

                    // 作为"微信"调用跑腿主系统提供的 notifyUrl 暴露端点
                    restTemplate.postForObject(notifyUrl, notifyBody, String.class);

                } catch (Exception e) {
                    System.err.println("模拟网关回调发生异常: " + e.getMessage());
                }
            });
        } else {
            System.out.println("====== [模拟网关] 触发超时测试异常情况，放弃回调。单号: " + outTradeNo);
        }

        // 4. 对刚请求统一下单的操作予以秒回（返回签名参数给前端进行拉起）
        Map<String, Object> response = new HashMap<>();
        response.put("code", "SUCCESS");
        response.put("prepay_id", prepayId);
        response.put("nonceStr", UUID.randomUUID().toString().substring(0, 16));
        response.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        
        // 我们甚至把签名也发回去（即便这里只是摆设）
        response.put("paySign", "MOCK_SIGNATURE_" + UUID.randomUUID().toString().substring(0, 8));

        return response;
    }
}

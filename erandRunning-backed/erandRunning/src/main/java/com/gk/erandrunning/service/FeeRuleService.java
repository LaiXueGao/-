package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.FeeRule;
import java.math.BigDecimal;
import java.util.Map;

public interface FeeRuleService extends IService<FeeRule> {
    /**
     * 根据服务类型、子类型、重量、数量计算费用
     */
    Map<String, BigDecimal> calculateFee(Integer serviceType, String subtype, BigDecimal weight, Integer qty);
}

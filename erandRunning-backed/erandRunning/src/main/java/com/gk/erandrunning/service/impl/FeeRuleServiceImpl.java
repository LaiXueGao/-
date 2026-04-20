package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.FeeRule;
import com.gk.erandrunning.mapper.FeeRuleMapper;
import com.gk.erandrunning.service.FeeRuleService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
public class FeeRuleServiceImpl extends ServiceImpl<FeeRuleMapper, FeeRule> implements FeeRuleService {

    @Override
    public Map<String, BigDecimal> calculateFee(Integer serviceType, String subtype, BigDecimal weight, Integer qty) {
        BigDecimal baseFee = BigDecimal.ZERO;
        BigDecimal totalFee = BigDecimal.ZERO;

        // 默认值处理
        if (weight == null) weight = BigDecimal.ONE;
        if (qty == null) qty = 1;

        // 1. 获取规则：精准匹配类型 + 激活状态
        LambdaQueryWrapper<FeeRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FeeRule::getServiceType, serviceType)
                    .eq(FeeRule::getIsActive, 1);
        
        // 匹配子类型 (如: 打印服务的黑白/彩色, 行李的大/小)
        if (subtype != null && !subtype.isEmpty()) {
            queryWrapper.eq(FeeRule::getServiceSubtype, subtype);
        }

        // 匹配重量区间 (如果规则库定义了重量范围)
        if (weight != null) {
            queryWrapper.le(FeeRule::getWeightMin, weight)
                        .ge(FeeRule::getWeightMax, weight);
        }

        // 匹配件数区间 (如果规则库定义了件数范围)
        if (qty != null) {
            queryWrapper.le(FeeRule::getQtyMin, qty)
                        .ge(FeeRule::getQtyMax, qty);
        }

        queryWrapper.last("LIMIT 1");
        FeeRule rule = this.getOne(queryWrapper);

        // 2. 如果没找到规则，使用 plan.md 中的硬编码默认值作为兜底
        if (rule == null) {
            return calculateDefaultFee(serviceType, subtype, weight, qty);
        }

        baseFee = rule.getBaseFee();
        totalFee = baseFee;

        // 3. 根据计费模式计算
        if (rule.getChargeMode() == 1) { // 按重量
            BigDecimal calcWeight = weight.setScale(0, RoundingMode.UP); // 不足1kg按1kg计
            if (calcWeight.compareTo(BigDecimal.ONE) > 0) {
                BigDecimal extraWeight = calcWeight.subtract(BigDecimal.ONE);
                totalFee = totalFee.add(extraWeight.multiply(rule.getPerKgFee() != null ? rule.getPerKgFee() : BigDecimal.ZERO));
            }
        } else if (rule.getChargeMode() == 2 || rule.getChargeMode() == 3) { // 按件数或按页数
            // 阶梯计费（如校外服务）通常 qtyMin/qtyMax 匹配后 baseFee 就是总价
            // 而累加计费（如驿站、行李、打印）需要额外加每件/每页的钱
            if (serviceType == 6) { // 驿站代取：1件基础3元，之后每件加价
                if (qty > 1) {
                    totalFee = totalFee.add(new BigDecimal(qty - 1).multiply(rule.getPerUnitFee() != null ? rule.getPerUnitFee() : BigDecimal.ZERO));
                }
            } else if (serviceType == 4 || serviceType == 5) { // 打印或行李：基础 + 全部件数*单价
                totalFee = totalFee.add(new BigDecimal(qty).multiply(rule.getPerUnitFee() != null ? rule.getPerUnitFee() : BigDecimal.ZERO));
            }
        }

        Map<String, BigDecimal> result = new HashMap<>();
        result.put("base_fee", baseFee);
        result.put("total_fee", totalFee);
        return result;
    }

    private Map<String, BigDecimal> calculateDefaultFee(Integer serviceType, String subtype, BigDecimal weight, Integer qty) {
        BigDecimal base = new BigDecimal("3.00");
        BigDecimal total = new BigDecimal("3.00");

        switch (serviceType) {
            case 1: // 帮忙取
            case 2: // 帮忙送
                base = new BigDecimal("3.00");
                BigDecimal w = weight.setScale(0, RoundingMode.UP);
                total = base.add(w.subtract(BigDecimal.ONE).max(BigDecimal.ZERO).multiply(new BigDecimal("2.00")));
                break;
            case 3: // 校外服务
                if (qty <= 1) { base = total = new BigDecimal("5.00"); }
                else if (qty <= 3) { base = total = new BigDecimal("7.00"); }
                else if (qty <= 5) { base = total = new BigDecimal("9.00"); }
                else { base = total = new BigDecimal("11.00"); }
                break;
            case 4: // 打印服务
                base = new BigDecimal("3.00");
                BigDecimal perPage = "彩色".equals(subtype) ? new BigDecimal("1.00") : new BigDecimal("0.50");
                total = base.add(new BigDecimal(qty).multiply(perPage));
                break;
            case 5: // 行李代搬
                if ("大件".equals(subtype)) {
                    base = new BigDecimal("8.00");
                    total = base.add(new BigDecimal(qty).multiply(new BigDecimal("4.00")));
                } else {
                    base = new BigDecimal("5.00");
                    total = base.add(new BigDecimal(qty).multiply(new BigDecimal("2.00")));
                }
                break;
            case 6: // 驿站代取
                base = new BigDecimal("3.00");
                total = base.add(new BigDecimal(Math.max(0, qty - 1)).multiply(new BigDecimal("1.00")));
                break;
        }

        Map<String, BigDecimal> result = new HashMap<>();
        result.put("base_fee", base);
        result.put("total_fee", total);
        return result;
    }
}

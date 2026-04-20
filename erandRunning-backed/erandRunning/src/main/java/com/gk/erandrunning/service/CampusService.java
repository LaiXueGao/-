package com.gk.erandrunning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gk.erandrunning.entity.Campus;

import java.math.BigDecimal;
import java.util.Map;

public interface CampusService extends IService<Campus> {
    
    /**
     * 根据经纬度匹配服务校区
     * 
     * @param latitude  用户当前维度
     * @param longitude 用户当前经度
     * @return 匹配结果，若匹配失败返回 null
     */
    Map<String, Object> matchCampus(BigDecimal latitude, BigDecimal longitude);
}

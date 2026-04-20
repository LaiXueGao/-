package com.gk.erandrunning.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gk.erandrunning.common.Result;
import com.gk.erandrunning.entity.Campus;
import com.gk.erandrunning.service.CampusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/campus")
@CrossOrigin
public class SystemCampusController {

    @Autowired
    private CampusService campusService;

    // 接口一：根据经纬度匹配服务校区
    @GetMapping("/match")
    public Result<Map<String, Object>> matchCampus(
            @RequestParam BigDecimal latitude,
            @RequestParam BigDecimal longitude) {
        
        Map<String, Object> matchedData = campusService.matchCampus(latitude, longitude);
        if (matchedData != null) {
            return Result.success(matchedData);
        } else {
            return Result.error(404, "当前区域暂未开通服务");
        }
    }

    // 接口二：获取所有已开通校区列表
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getCampusList() {
        List<Campus> activeCampuses = campusService.list(
                new LambdaQueryWrapper<Campus>().eq(Campus::getIsActive, 1));
        
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Campus c : activeCampuses) {
            Map<String, Object> item = new HashMap<>();
            item.put("campusId", c.getId());
            item.put("campusName", c.getName());
            item.put("latitude", c.getLatitude());
            item.put("longitude", c.getLongitude());
            item.put("isActive", c.getIsActive() == 1);
            resultList.add(item);
        }
        
        return Result.success(resultList);
    }
}

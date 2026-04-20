package com.gk.erandrunning.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gk.erandrunning.entity.Campus;
import com.gk.erandrunning.mapper.CampusMapper;
import com.gk.erandrunning.service.CampusService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CampusServiceImpl extends ServiceImpl<CampusMapper, Campus> implements CampusService {

    private static final double EARTH_RADIUS = 6371.0; // km

    @Override
    public Map<String, Object> matchCampus(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null || longitude == null) {
            return null;
        }

        List<Campus> activeCampuses = this.list(new LambdaQueryWrapper<Campus>().eq(Campus::getIsActive, 1));
        
        Campus matchedCampus = null;
        double minDistance = Double.MAX_VALUE;

        double userLat = latitude.doubleValue();
        double userLng = longitude.doubleValue();

        for (Campus campus : activeCampuses) {
            if (campus.getLatitude() == null || campus.getLongitude() == null) continue;
            
            double campusLat = campus.getLatitude().doubleValue();
            double campusLng = campus.getLongitude().doubleValue();
            
            double distance = calculateDistance(userLat, userLng, campusLat, campusLng);
            double limitRadius = campus.getRadius() != null ? campus.getRadius().doubleValue() : 3.0; // 默认3公里
            
            if (distance <= limitRadius && distance < minDistance) {
                minDistance = distance;
                matchedCampus = campus;
            }
        }

        if (matchedCampus != null) {
            Map<String, Object> result = new HashMap<>();
            result.put("campusId", matchedCampus.getId());
            result.put("campusName", matchedCampus.getName());
            
            // FastJSON 会自动将 Object (List 等) 顺畅格式化，如果是 JSON Array 字符串也可能需要解析一下。
            // 这里我们直接原样返回，交由最终的 Fastjson HttpMessageConverter 推理。
            result.put("polygon", matchedCampus.getPolygonJson()); 
            
            // 距离保留两小数
            result.put("distance", BigDecimal.valueOf(minDistance).setScale(2, BigDecimal.ROUND_HALF_UP));
            return result;
        }

        return null;
    }

    /**
     * 基于 Haversine 公式计算两点之间距离（千米）
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2);
                
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS * c;
    }
}

package com.gk.erandrunning.interceptor;

import com.alibaba.fastjson2.JSON;
import com.gk.erandrunning.common.JwtUtils;
import com.gk.erandrunning.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String url = request.getRequestURL().toString();
        
        // Skip login check for login and register endpoints
        if(url.contains("/login") || url.contains("/register") || url.contains("/upload")){
             return true;
        }

        String jwt = request.getHeader("Authorization");

        if(!StringUtils.hasLength(jwt)){
            log.info("Request token header is empty, returning not_login");
            Result<String> error = Result.error("NOT_LOGIN");
            String notLogin = JSON.toJSONString(error);
            response.getWriter().write(notLogin);
            return false;
        }
        
        if (jwt.startsWith("Bearer ")) {
            jwt = jwt.substring(7);
        }

        try {
            JwtUtils.parseJWT(jwt);
        } catch (Exception e) {
            log.info("Token parsing failed, returning not_login");
            Result<String> error = Result.error("NOT_LOGIN");
            String notLogin = JSON.toJSONString(error);
            response.getWriter().write(notLogin);
            return false;
        }

        return true;
    }
}

package com.et.hotspot.interceptor;

import com.et.hotspot.common.Constants;
import com.et.hotspot.common.ErrorCode;
import com.et.hotspot.common.HotspotException;
import com.et.hotspot.entity.AdminUser;
import com.et.hotspot.mapper.AdminUserMapper;
import com.et.hotspot.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class AdminLoginInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(AdminLoginInterceptor.class);


    @Autowired
    private AdminUserMapper adminUserMapper;
//    private

    /**
     * 目标资源方法运行前运行
     * 返回true：放行
     * 返回false：不放行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws HotspotException {
        log.debug("preHander begin");
//        if (request.getMethod().equals("OPTIONS")) { // 如果是预检请求
//            String headers = request.getHeader("Access-Control-Request-Headers"); // 获取请求头信息
//            if (headers != null && headers.contains("Authorization")) { // 检查请求头信息是否包含 Authorization
//                response.setHeader("Access-Control-Allow-Headers", "Authorization"); // 在响应中包含 Access-Control-Allow-Headers 头部信息，允许实际请求中包含 Authorization 请求头
//                return true;
//            }
//        }
//        response.setHeader("Access-Control-Allow-Origin", "*");
//        response.setHeader("Access-Control-Allow-Methods", "*");
//        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        //当前拦截到的不是动态方法，直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        //1、从请求头中获取令牌
        String token = request.getHeader(Constants.HTTP_HEADER_AUTHORIZATION);
        log.debug("token:{}", token);
        //2、校验令牌
        try {
            Claims claims = JwtUtils.parseToken(token);
            AdminUser adminUser = adminUserMapper.getAdminUserByName(claims.getSubject());
            if (null == adminUser || JwtUtils.isTokenExpired(claims)){
                throw new HotspotException(ErrorCode.INVALID_TOKEN);
            }

//            log.debug("claims:{}", claims.toString());
//            log.info("当前admin的id: {}", Long.valueOf(claims.get("id").toString()));
            // BaseContext.setCurrentId(empId); //设置该线程当前使用的id
            //3、通过，放行
            log.debug("preHander end true");
            return true;
        } catch (Exception e) {
            //4、不通过，响应401状态码
            throw new HotspotException(ErrorCode.INVALID_TOKEN);
//            log.debug("preHander end false");
//            return false;
        }
    }

}

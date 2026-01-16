package com.et.radius.interceptor;


import com.et.radius.common.Constants;
import com.et.radius.common.ErrorCode;
import com.et.radius.common.HotspotException;
import com.et.radius.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


//@Component
public class RadiusInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(RadiusInterceptor.class);

//    private

    /**
     * 目标资源方法运行前运行
     * 返回true：放行
     * 返回false：不放行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws HotspotException {
        log.debug("preHander begin");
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
            if (!Constants.RADIUS_TOKEN_SUBJECT.equals(claims.getSubject())){
                throw new HotspotException(ErrorCode.INVALID_TOKEN);
            }
            log.debug("preHander end true");
            return true;
        } catch (Exception e) {
            throw new HotspotException(ErrorCode.INVALID_TOKEN);
        }
    }

}

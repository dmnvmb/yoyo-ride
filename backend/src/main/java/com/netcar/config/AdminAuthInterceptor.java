package com.netcar.config;

import com.netcar.common.TokenContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.Writer;

/**
 * 管理端鉴权拦截器：与用户端 {@link AuthInterceptor} 组成双拦截器。
 *
 * <p>管理端 /api/admin/** 只走本拦截器，除校验 JWT 外还强制要求 admin 角色；
 * 其余 /api/** 走用户端拦截器。两端鉴权互不干扰，避免用户端令牌越权访问管理接口。</p>
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    /** 复用用户端拦截器的 token 解析逻辑 */
    @Autowired
    private AuthInterceptor userInterceptor;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!userInterceptor.preHandle(request, response, handler)) {
            return false;
        }
        if (!"admin".equals(TokenContext.getRole())) {
            writeForbidden(response);
            TokenContext.clear();
            return false;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TokenContext.clear();
    }

    private void writeForbidden(HttpServletResponse response) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        Writer writer = response.getWriter();
        writer.write("{\"code\":403,\"msg\":\"无访问权限\",\"data\":null}");
        writer.flush();
    }
}

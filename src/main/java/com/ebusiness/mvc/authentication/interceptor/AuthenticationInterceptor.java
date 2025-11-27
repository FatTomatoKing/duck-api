package com.ebusiness.mvc.authentication.interceptor;

import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.mvc.authentication.LoginUser;
import com.ebusiness.mvc.authentication.annotation.Permit;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.ebusiness.rouyi.constants.UserConstants;
import com.ebusiness.rouyi.entity.SysUser;
import com.ebusiness.rouyi.service.SysPermissionService;
import com.ebusiness.system.service.UserService;
import com.ebusiness.util.TokenUtils;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@RequiredArgsConstructor
@Slf4j
public class AuthenticationInterceptor implements HandlerInterceptor {
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();
    private final UserService userService;
    private final SysPermissionService permissionService;

    /**
     * 对于非业务API 接口忽略认证的API 配置
     * 如果是业务相关的API 接口忽略认证使用注解{@link Permit}
     */
    private final String[] ignoreAuthPathPatterns = {
            // spring mvc 基础错误重定向API 接口
            "/error",
            "/**/*.js", "/**/*.css",
            // knife4j
            "/doc.html", "/v3/api-docs/**"};

    // 这个方法是在访问接口之前执行的，我们只需要在这里写验证登陆状态的业务逻辑，就可以在用户调用指定接口之前验证登陆状态了
    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler) throws Exception {
        HandlerMethod handlerMethod = (handler instanceof HandlerMethod) ? (HandlerMethod) handler : null;
        if (handlerMethod == null) {
            return true;
        }

        authentication(request, handlerMethod);

        return true;
    }

    @Override
    public void postHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);

        request.removeAttribute(LoginUser.LOGIN_USER_ATTRIBUTE_KEY);
    }

    // 认证
    private void authentication(@NonNull HttpServletRequest request, @NonNull HandlerMethod handlerMethod) {
        // 匹配无需认证路径
        String servletPath = request.getServletPath();
        for (String pattern : ignoreAuthPathPatterns) {
            if (antPathMatcher.match(pattern, servletPath)) {
                return;
            }
        }

        // 匹配无需认证注解
        Permit permit = handlerMethod.getMethodAnnotation(Permit.class);
        if (permit != null && !permit.required()) {
            return;
        }

        String userToken = request.getHeader(HttpHeaders.AUTHORIZATION);
        LoginUser loginUser = parseLoginUser(userToken);

        // 正常登录
        if (loginUser != null) {
            String status = loginUser.getUser().getStatus();
            if (status == null || !status.trim().equals(UserConstants.NORMAL)) {
                throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_USER_DISABLED);
            }
            request.setAttribute(LoginUser.LOGIN_USER_ATTRIBUTE_KEY, loginUser);
            UsernamePasswordAuthenticationToken authenticationToken
                    = new UsernamePasswordAuthenticationToken(loginUser, null, null);
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            return;
        }

        throw ExceptionUtil.business(ErrorCodeConstants.TOKEN_ERROR_OR_EXPIRE);
    }

    @Nullable
    private LoginUser parseLoginUser(String userToken) {
        if (!StringUtils.hasText(userToken)) {
            return null;
        }

        Claims claims = TokenUtils.parseToken(userToken);
        if (claims == null) {
            return null;
        }

        String username = claims.getSubject();
        String tokenIdStr = claims.getId();
        Long userId = claims.get(TokenUtils.USER_ID_KEY, Long.class);
        if (username == null || userId == null || tokenIdStr == null) {
            log.error("invalid token, claims value null, username: {}, userId: {}, tokenId: {}", username, userId, tokenIdStr);
            throw ExceptionUtil.business(ErrorCodeConstants.TOKEN_ERROR_OR_EXPIRE);
        }

        if (userService == null) {
            log.error("{} bean is null", UserService.class.getSimpleName());
            throw ExceptionUtil.business(ErrorCodeConstants.SERVICE_ERROR);
        }

        SysUser sysUser = userService.obtainUserById(userId);
        if (sysUser == null) {
            log.warn("parse user token, user not exists, by id: {}", userId);
            throw ExceptionUtil.business(ErrorCodeConstants.USER_NOT_EXISTS);
        }

        Integer tokenId = sysUser.getTokenId();
        if (tokenId == null || tokenId < 0 || !tokenIdStr.equals(tokenId + "")) {
            log.warn("tokenId(SysUser): {}, tokenId(JWT): {}", tokenId, tokenIdStr);
            throw ExceptionUtil.business(ErrorCodeConstants.TOKEN_ERROR_OR_EXPIRE);
        }

        return new LoginUser(sysUser, permissionService);
    }
}

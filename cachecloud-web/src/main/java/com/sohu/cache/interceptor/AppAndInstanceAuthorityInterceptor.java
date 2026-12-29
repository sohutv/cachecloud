package com.sohu.cache.interceptor;

import com.sohu.cache.constant.AppUserTypeEnum;
import com.sohu.cache.entity.AppToUser;
import com.sohu.cache.entity.AppUser;
import com.sohu.cache.entity.InstanceInfo;
import com.sohu.cache.stats.instance.InstanceStatsCenter;
import com.sohu.cache.web.service.AppService;
import com.sohu.cache.web.service.UserLoginStatusService;
import com.sohu.cache.web.service.UserService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 应用和实例权限验证
 *
 * @author leifu
 * @Date 2014年10月29日
 * @Time 下午3:18:00
 */
public class AppAndInstanceAuthorityInterceptor implements HandlerInterceptor {
    private Logger logger = LoggerFactory.getLogger(AppAndInstanceAuthorityInterceptor.class);
    @Autowired
    private AppService appService;
    @Autowired
    private UserService userService;
    @Autowired
    private InstanceStatsCenter instanceStatsCenter;
    @Autowired
    private UserLoginStatusService userLoginStatusService;

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取用户
        String userName = userLoginStatusService.getUserNameFromLoginStatus(request);
        //未登录
        if (StringUtils.isBlank(userName)) {
            String redirectUrl = userLoginStatusService.getRedirectUrl(request);
            response.sendRedirect(redirectUrl);
            return false;
        }
        AppUser user = userService.getByName(userName);
        if (user == null || user.getType() == -1) {
            String redirectUrl = userLoginStatusService.getRegisterUrl(user);
            response.sendRedirect(redirectUrl);
            return false;
        }

        String[] appIds = request.getParameterValues("appId");
        long appId = parseId(appIds);
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        if (pattern instanceof String && ((String) pattern).startsWith("/client/show/") && appId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }

        // 2. 管理员直接跳过
        if (AppUserTypeEnum.ADMIN_USER.value().equals(user.getType())) {
            return true;
        }

        String[] instanceIds = request.getParameterValues("instanceId");
        long instanceId = parseId(instanceIds);
        boolean hasInstanceId = hasRequestedId(instanceIds);
        if ((hasRequestedId(appIds) && appId <= 0)
                || (hasInstanceId && (instanceId <= 0 || instanceId > Integer.MAX_VALUE))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }

        if (hasInstanceId) {
            InstanceInfo instance = instanceStatsCenter.getInstanceInfo(instanceId);
            if (instance == null || instance.getAppId() <= 0 || (appId > 0 && instance.getAppId() != appId)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return false;
            }
            appId = instance.getAppId();
        }
        if (appId > 0 && !hasAppAccess(user, appId)) {
            response.sendRedirect(request.getContextPath() + "/web/resource/noPower?appId=" + appId);
            return false;
        }

        return true;
    }

    private boolean hasAppAccess(AppUser user, long appId) {
        List<AppToUser> appToUsers = appService.getAppToUserList(appId);
        return CollectionUtils.isNotEmpty(appToUsers) && user.getId() != null
                && appToUsers.stream().anyMatch(member -> user.getId().equals(member.getUserId()));
    }

    private long parseId(String[] values) {
        return values != null && values.length == 1 ? NumberUtils.toLong(values[0], -1) : -1;
    }

    private boolean hasRequestedId(String[] values) {
        return values != null && (values.length != 1 || StringUtils.isNotBlank(values[0]));
    }

    @Override
    public void postHandle(HttpServletRequest request,
            HttpServletResponse response, Object handler,
            ModelAndView modelAndView) throws Exception {
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
            HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
    }
}
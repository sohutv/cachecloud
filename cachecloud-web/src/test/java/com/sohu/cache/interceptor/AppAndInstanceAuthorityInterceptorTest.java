package com.sohu.cache.interceptor;

import com.sohu.cache.constant.AppUserTypeEnum;
import com.sohu.cache.entity.AppToUser;
import com.sohu.cache.entity.AppUser;
import com.sohu.cache.entity.InstanceInfo;
import com.sohu.cache.stats.instance.InstanceStatsCenter;
import com.sohu.cache.web.service.AppService;
import com.sohu.cache.web.service.UserLoginStatusService;
import com.sohu.cache.web.service.UserService;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AppAndInstanceAuthorityInterceptorTest {

    private AppAndInstanceAuthorityInterceptor interceptor;
    private AppService appService;
    private UserService userService;
    private InstanceStatsCenter instanceStatsCenter;
    private UserLoginStatusService userLoginStatusService;

    @BeforeEach
    void setUp() {
        interceptor = new AppAndInstanceAuthorityInterceptor();
        appService = mock(AppService.class);
        userService = mock(UserService.class);
        instanceStatsCenter = mock(InstanceStatsCenter.class);
        userLoginStatusService = mock(UserLoginStatusService.class);
        ReflectionTestUtils.setField(interceptor, "appService", appService);
        ReflectionTestUtils.setField(interceptor, "userService", userService);
        ReflectionTestUtils.setField(interceptor, "instanceStatsCenter", instanceStatsCenter);
        ReflectionTestUtils.setField(interceptor, "userLoginStatusService", userLoginStatusService);
        when(userLoginStatusService.getUserNameFromLoginStatus(org.mockito.ArgumentMatchers.any()))
                .thenReturn("alice");
    }

    private MockHttpServletRequest request(String... keyValues) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/app/detail");
        request.setSession(new MockHttpSession());
        for (int i = 0; i + 1 < keyValues.length; i += 2) {
            request.addParameter(keyValues[i], keyValues[i + 1]);
        }
        return request;
    }

    private AppUser user(long id, int type) {
        AppUser user = new AppUser();
        user.setId(id);
        user.setType(type);
        when(userService.getByName("alice")).thenReturn(user);
        return user;
    }

    private AppToUser member(long userId, long appId) {
        AppToUser appToUser = new AppToUser();
        appToUser.setUserId(userId);
        appToUser.setAppId(appId);
        return appToUser;
    }

    @Test
    void deniesNonMemberOfExistingApplication() throws Exception {
        user(7L, AppUserTypeEnum.REGULAR_USER.value());
        when(appService.getAppToUserList(1L)).thenReturn(Collections.singletonList(member(2L, 1L)));
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request("appId", "1"), response, new Object());

        assertFalse(allowed);
        assertEquals("/web/resource/noPower?appId=1", response.getRedirectedUrl());
    }

    @Test
    void allowsMemberOfApplication() throws Exception {
        user(7L, AppUserTypeEnum.REGULAR_USER.value());
        when(appService.getAppToUserList(1L)).thenReturn(Arrays.asList(member(2L, 1L), member(7L, 1L)));
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request("appId", "1"), response, new Object());

        assertTrue(allowed);
        assertEquals(null, response.getRedirectedUrl());
    }

    @Test
    void deniesApplicationWithoutMembers() throws Exception {
        user(7L, AppUserTypeEnum.REGULAR_USER.value());
        when(appService.getAppToUserList(2L)).thenReturn(Collections.<AppToUser>emptyList());
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request("appId", "2"), response, new Object());

        assertFalse(allowed);
        assertEquals("/web/resource/noPower?appId=2", response.getRedirectedUrl());
    }

    @Test
    void deniesNonMemberForInstanceApplication() throws Exception {
        user(7L, AppUserTypeEnum.REGULAR_USER.value());
        InstanceInfo info = new InstanceInfo();
        info.setAppId(3L);
        when(instanceStatsCenter.getInstanceInfo(11L)).thenReturn(info);
        when(appService.getAppToUserList(3L)).thenReturn(Collections.singletonList(member(2L, 3L)));
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request("instanceId", "11"), response, new Object());

        assertFalse(allowed);
        assertEquals("/web/resource/noPower?appId=3", response.getRedirectedUrl());
    }

    @Test
    void allowsMemberForInstanceApplication() throws Exception {
        user(7L, AppUserTypeEnum.REGULAR_USER.value());
        InstanceInfo info = new InstanceInfo();
        info.setAppId(3L);
        when(instanceStatsCenter.getInstanceInfo(11L)).thenReturn(info);
        when(appService.getAppToUserList(3L)).thenReturn(Collections.singletonList(member(7L, 3L)));
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request("instanceId", "11"), response, new Object());

        assertTrue(allowed);
        assertEquals(null, response.getRedirectedUrl());
    }

    @Test
    void deniesUnknownInstance() throws Exception {
        user(7L, AppUserTypeEnum.REGULAR_USER.value());
        when(instanceStatsCenter.getInstanceInfo(99L)).thenReturn(null);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request("instanceId", "99"), response, new Object());

        assertFalse(allowed);
    }

    @Test
    void adminIsNotAffectedByMembership() throws Exception {
        user(1L, AppUserTypeEnum.ADMIN_USER.value());
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request("appId", "2"), response, new Object());

        assertTrue(allowed);
    }
}

package com.sohu.cache.web.controller;

import com.sohu.cache.entity.AppDesc;
import com.sohu.cache.redis.RedisDeployCenter;
import com.sohu.cache.util.ConstUtils;
import com.sohu.cache.web.enums.SuccessEnum;
import com.sohu.cache.web.service.AppService;
import com.sohu.cache.web.service.ResourceService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class AppManageControllerSetAclTest {

    private AppManageController controller;
    private AppService appService;
    private ResourceService resourceService;
    private RedisDeployCenter redisDeployCenter;
    private HttpServletRequest request;
    private ExtendedModelMap model;

    @BeforeEach
    void setUp() {
        controller = spy(new AppManageController());
        appService = mock(AppService.class);
        resourceService = mock(ResourceService.class);
        redisDeployCenter = mock(RedisDeployCenter.class);
        ReflectionTestUtils.setField(controller, "appService", appService);
        ReflectionTestUtils.setField(controller, "resourceService", resourceService);
        ReflectionTestUtils.setField(controller, "redisDeployCenter", redisDeployCenter);
        request = mock(HttpServletRequest.class);
        doReturn(null).when(controller).getUserInfo(any());
        when(request.getParameter("appId")).thenReturn("1");
        model = new ExtendedModelMap();
    }

    private AppDesc app(int type) {
        AppDesc appDesc = new AppDesc();
        appDesc.setAppId(1L);
        appDesc.setType(type);
        appDesc.setVersionId(7);
        when(appService.getByAppId(1L)).thenReturn(appDesc);
        return appDesc;
    }

    @Test
    void setsAclForRedisApp() {
        app(ConstUtils.CACHE_TYPE_REDIS_CLUSTER);
        when(resourceService.checkRedisVersionGreater(eq(7), any())).thenReturn(true);
        when(redisDeployCenter.setAcl(1L)).thenReturn(true);

        controller.doSetAppAcl(request, null, model);

        assertEquals(SuccessEnum.SUCCESS.value(), model.get("status"));
        verify(redisDeployCenter).setAcl(1L);
    }

    @Test
    void skipsWhenAclAlreadySet() {
        app(ConstUtils.CACHE_TYPE_REDIS_CLUSTER);
        when(resourceService.checkRedisVersionGreater(eq(7), any())).thenReturn(true);
        when(redisDeployCenter.isAclSet(1L)).thenReturn(true);

        controller.doSetAppAcl(request, null, model);

        assertEquals(SuccessEnum.REPEAT.value(), model.get("status"));
        verify(redisDeployCenter, never()).setAcl(anyLong());
    }

    @Test
    void rejectsNonRedisApp() {
        app(0); // 0 不属于任何 redis 类型(sentinel/cluster/standalone/twemproxy/pika)

        controller.doSetAppAcl(request, null, model);

        assertEquals(SuccessEnum.FAIL.value(), model.get("status"));
        assertEquals("仅支持 redis 类型应用", model.get("message"));
        verify(redisDeployCenter, never()).setAcl(anyLong());
    }

    @Test
    void rejectsRedisBelow6() {
        app(ConstUtils.CACHE_REDIS_STANDALONE);
        when(resourceService.checkRedisVersionGreater(eq(7), any())).thenReturn(false);

        controller.doSetAppAcl(request, null, model);

        assertEquals(SuccessEnum.FAIL.value(), model.get("status"));
        verify(redisDeployCenter, never()).setAcl(anyLong());
    }

    @Test
    void reportsFailureWhenSetAclFails() {
        app(ConstUtils.CACHE_REDIS_SENTINEL);
        when(resourceService.checkRedisVersionGreater(eq(7), any())).thenReturn(true);
        when(redisDeployCenter.setAcl(1L)).thenReturn(false);

        controller.doSetAppAcl(request, null, model);

        assertEquals(SuccessEnum.FAIL.value(), model.get("status"));
    }
}

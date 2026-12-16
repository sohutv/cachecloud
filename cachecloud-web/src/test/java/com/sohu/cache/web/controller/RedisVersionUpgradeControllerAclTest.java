package com.sohu.cache.web.controller;

import com.alibaba.fastjson2.JSONObject;
import com.sohu.cache.entity.AppDesc;
import com.sohu.cache.entity.SystemResource;
import com.sohu.cache.redis.RedisCenter;
import com.sohu.cache.redis.RedisConfigTemplateService;
import com.sohu.cache.util.ConstUtils;
import com.sohu.cache.web.enums.SuccessEnum;
import com.sohu.cache.web.service.AppService;
import com.sohu.cache.web.service.ResourceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RedisVersionUpgradeControllerAclTest {
    private final RedisVersionUpgradeController controller = new RedisVersionUpgradeController();
    private final RedisConfigTemplateService upgrade = mock(RedisConfigTemplateService.class);
    private final AppService apps = mock(AppService.class);
    private final RedisCenter redis = mock(RedisCenter.class);
    private final ResourceService resources = mock(ResourceService.class);
    private AppDesc app;

    @BeforeEach
    public void setup() {
        ReflectionTestUtils.setField(controller, "redisConfigTemplateService", upgrade);
        ReflectionTestUtils.setField(controller, "appService", apps);
        ReflectionTestUtils.setField(controller, "redisCenter", redis);
        ReflectionTestUtils.setField(controller, "resourceService", resources);
        app = new AppDesc();
        app.setAppId(1L);
        app.setType(ConstUtils.CACHE_REDIS_STANDALONE);
        when(apps.getByAppId(1L)).thenReturn(app);
        SystemResource target = new SystemResource();
        target.setName("redis-7.2.4");
        when(resources.getResourceById(7)).thenReturn(target);
        when(upgrade.setUpgradeAcl(1L, 7)).thenReturn(outcome(true));
    }

    @Test
    public void savesVersionBeforeSettingAcl() throws Exception {
        JSONObject response = complete();
        assertEquals(SuccessEnum.SUCCESS.value(), response.getIntValue("status"));
        assertEquals(7, (int) app.getVersionId());
        org.mockito.InOrder order = inOrder(apps, upgrade);
        order.verify(apps).update(app);
        order.verify(upgrade).setUpgradeAcl(1L, 7);
    }

    @Test
    public void aclFailureKeepsNewVersionAndOffersRetry() throws Exception {
        when(upgrade.setUpgradeAcl(1L, 7)).thenReturn(outcome(false));
        JSONObject response = complete();
        assertEquals(SuccessEnum.ERROR.value(), response.getIntValue("status"));
        assertTrue(response.getBooleanValue("aclNotSet"));
        assertEquals(7, (int) app.getVersionId());
    }

    @Test
    public void sentinelAndClusterAlsoSetAcl() throws Exception {
        app.setType(ConstUtils.CACHE_REDIS_SENTINEL);
        assertEquals(SuccessEnum.SUCCESS.value(), complete().getIntValue("status"));
        app.setType(ConstUtils.CACHE_TYPE_REDIS_CLUSTER);
        assertEquals(SuccessEnum.SUCCESS.value(), complete().getIntValue("status"));
        verify(upgrade, times(2)).setUpgradeAcl(1L, 7);
    }

    @Test
    public void olderTargetDoesNotAttemptUnsupportedAcl() throws Exception {
        SystemResource target = new SystemResource();
        target.setName("redis-5.0.14");
        when(resources.getResourceById(7)).thenReturn(target);
        JSONObject response = complete();
        assertEquals(SuccessEnum.SUCCESS.value(), response.getIntValue("status"));
        verify(upgrade, never()).setUpgradeAcl(anyLong(), any());
    }

    @Test
    public void manualAclRetryUsesSharedService() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        controller.setUpgradeAcl(response, 1L, 7);
        assertEquals(SuccessEnum.SUCCESS.value(),
                JSONObject.parseObject(response.getContentAsString()).getIntValue("status"));
        verify(upgrade).setUpgradeAcl(1L, 7);
    }

    @Test
    public void manualAclRetryRejectsMissingArguments() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        controller.setUpgradeAcl(response, 1L, null);
        assertEquals(SuccessEnum.ERROR.value(),
                JSONObject.parseObject(response.getContentAsString()).getIntValue("status"));
        verify(upgrade, never()).setUpgradeAcl(anyLong(), any());
    }

    private JSONObject complete() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        controller.completeCheck(response, 1L, 7);
        return JSONObject.parseObject(response.getContentAsString());
    }

    private Map<String, Object> outcome(boolean success) {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("status", success ? SuccessEnum.SUCCESS.value() : SuccessEnum.ERROR.value());
        result.put("message", success ? "ok" : "failed");
        return result;
    }
}

package com.sohu.cache.redis.impl;

import com.sohu.cache.constant.InstanceStatusEnum;
import com.sohu.cache.dao.AppDao;
import com.sohu.cache.dao.InstanceDao;
import com.sohu.cache.entity.AppDesc;
import com.sohu.cache.entity.InstanceInfo;
import com.sohu.cache.redis.RedisCenter;
import com.sohu.cache.util.ConstUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import redis.clients.jedis.Jedis;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class RedisDeployCenterIsAclSetTest {

    private RedisDeployCenterImpl center;
    private RedisCenter redisCenter;
    private InstanceDao instanceDao;

    @BeforeEach
    void setUp() {
        center = new RedisDeployCenterImpl();
        AppDao appDao = mock(AppDao.class);
        redisCenter = mock(RedisCenter.class);
        instanceDao = mock(InstanceDao.class);
        ReflectionTestUtils.setField(center, "appDao", appDao);
        ReflectionTestUtils.setField(center, "redisCenter", redisCenter);
        ReflectionTestUtils.setField(center, "instanceDao", instanceDao);
        AppDesc appDesc = new AppDesc();
        appDesc.setAppId(1L);
        appDesc.setPkey("pkey");
        when(appDao.getAppDescById(1L)).thenReturn(appDesc);
    }

    private InstanceInfo node(String ip, int status) {
        InstanceInfo info = new InstanceInfo();
        info.setIp(ip);
        info.setPort(6379);
        info.setType(ConstUtils.CACHE_TYPE_REDIS_CLUSTER);
        info.setStatus(status);
        return info;
    }

    private Jedis jedisWithUsers(String... users) {
        Jedis jedis = mock(Jedis.class);
        when(jedis.aclUsers()).thenReturn(Arrays.asList(users));
        return jedis;
    }

    @Test
    void trueWhenAllOnlineNodesHavePresetUsers() {
        when(instanceDao.getInstListByAppId(1L)).thenReturn(Arrays.asList(
                node("10.0.0.1", InstanceStatusEnum.GOOD_STATUS.getStatus()),
                node("10.0.0.2", InstanceStatusEnum.GOOD_STATUS.getStatus())));
        Jedis j1 = jedisWithUsers("default", "cachecloud", "readonly");
        Jedis j2 = jedisWithUsers("cachecloud", "default", "readonly", "custom");
        when(redisCenter.getAdminJedis(eq("10.0.0.1"), anyInt(), anyString())).thenReturn(j1);
        when(redisCenter.getAdminJedis(eq("10.0.0.2"), anyInt(), anyString())).thenReturn(j2);

        assertTrue(center.isAclSet(1L));
        verify(j1).close();
        verify(j2).close();
    }

    @Test
    void falseWhenAnyNodeMissesPresetUser() {
        when(instanceDao.getInstListByAppId(1L)).thenReturn(Arrays.asList(
                node("10.0.0.1", InstanceStatusEnum.GOOD_STATUS.getStatus()),
                node("10.0.0.2", InstanceStatusEnum.GOOD_STATUS.getStatus())));
        Jedis full = jedisWithUsers("default", "cachecloud", "readonly");
        Jedis missing = jedisWithUsers("default", "cachecloud");
        when(redisCenter.getAdminJedis(eq("10.0.0.1"), anyInt(), anyString())).thenReturn(full);
        when(redisCenter.getAdminJedis(eq("10.0.0.2"), anyInt(), anyString())).thenReturn(missing);

        assertFalse(center.isAclSet(1L));
    }

    @Test
    void falseWhenAdminUserCannotAuth() {
        when(instanceDao.getInstListByAppId(1L)).thenReturn(Arrays.asList(
                node("10.0.0.1", InstanceStatusEnum.GOOD_STATUS.getStatus())));
        when(redisCenter.getAdminJedis(eq("10.0.0.1"), anyInt(), anyString())).thenReturn(null);

        assertFalse(center.isAclSet(1L));
    }

    @Test
    void skipsOfflineNodes() {
        when(instanceDao.getInstListByAppId(1L)).thenReturn(Arrays.asList(
                node("10.0.0.1", InstanceStatusEnum.GOOD_STATUS.getStatus()),
                node("10.0.0.9", InstanceStatusEnum.OFFLINE_STATUS.getStatus())));
        Jedis full = jedisWithUsers("default", "cachecloud", "readonly");
        when(redisCenter.getAdminJedis(eq("10.0.0.1"), anyInt(), anyString())).thenReturn(full);

        assertTrue(center.isAclSet(1L));
        verify(redisCenter, never()).getAdminJedis(eq("10.0.0.9"), anyInt(), anyString());
    }

    @Test
    void falseWhenNoInstances() {
        when(instanceDao.getInstListByAppId(1L)).thenReturn(Arrays.asList());

        assertFalse(center.isAclSet(1L));
    }
}

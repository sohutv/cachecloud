package com.sohu.cache.redis.impl;

import com.sohu.cache.constant.AclUserEnum;
import com.sohu.cache.entity.AppDesc;
import com.sohu.cache.redis.RedisCenter;
import com.sohu.cache.web.service.ResourceService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.test.util.ReflectionTestUtils;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.Protocol;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import redis.clients.jedis.exceptions.JedisDataException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class RedisDeployCenterAclRetryTest {
    @Test
    void copiesExistingAclFromReplicaToRestartedMaster() {
        RedisDeployCenterImpl deploy = new RedisDeployCenterImpl();
        RedisCenter redis = mock(RedisCenter.class);
        ResourceService resources = mock(ResourceService.class);
        ReflectionTestUtils.setField(deploy, "redisCenter", redis);
        ReflectionTestUtils.setField(deploy, "resourceService", resources);
        AppDesc app = new AppDesc();
        app.setVersionId(7);
        when(resources.checkRedisVersionGreater(eq(7), any(int[].class))).thenReturn(true);
        Jedis destination = mock(Jedis.class);
        Jedis replica = mock(Jedis.class);
        when(redis.getJedis("10.0.0.1", 6379, app.getAppPassword())).thenReturn(destination);
        when(redis.getAdminJedis("10.0.0.2", 6379, app.getAclAdminPassword())).thenReturn(replica);
        // ACL GETUSER 原始应答: redis 6.x 为数组, 7.x 的 keys/commands 为字符串
        List<Object> reply = Arrays.<Object>asList(
                "flags", Collections.singletonList("on"),
                "passwords", Collections.singletonList("original-hash"),
                "commands", "+@all",
                "keys", "~*",
                "channels", "");
        when(replica.sendCommand(eq(Protocol.Command.ACL), eq("GETUSER"), anyString())).thenReturn(reply);

        assertTrue(deploy.copyInstanceAcl(1L, app, "10.0.0.1", 6379, "10.0.0.2", 6379));
        verify(replica).sendCommand(Protocol.Command.ACL, "GETUSER", AclUserEnum.ADMIN.getUsername());
        verify(destination).aclSetUser(AclUserEnum.DEFAULT.getUsername(), "on", "#original-hash", "~*", "+@all");
        verify(destination).configRewrite();
    }

    @Test
    void exhaustedLoadingRetriesMustNotReportAclCopySuccess() {
        RedisDeployCenterImpl deploy = new RedisDeployCenterImpl();
        RedisCenter redis = mock(RedisCenter.class);
        ResourceService resources = mock(ResourceService.class);
        ReflectionTestUtils.setField(deploy, "redisCenter", redis);
        ReflectionTestUtils.setField(deploy, "resourceService", resources);
        AppDesc app = new AppDesc();
        app.setVersionId(7);
        when(resources.checkRedisVersionGreater(eq(7), any(int[].class))).thenReturn(true);
        Jedis destination = mock(Jedis.class);
        Jedis source = mock(Jedis.class);
        when(redis.getJedis("10.0.0.1", 6379, app.getAppPassword())).thenReturn(destination);
        when(redis.getAdminJedis("10.0.0.2", 6379, app.getAclAdminPassword())).thenReturn(source);
        when(source.sendCommand(eq(Protocol.Command.ACL), eq("GETUSER"), anyString()))
                .thenThrow(new JedisDataException("LOADING Redis is loading the dataset in memory"));
        when(redis.checkLoadFinish(destination, 5)).thenReturn(true);

        assertFalse(deploy.copyInstanceAcl(1L, app, "10.0.0.1", 6379, "10.0.0.2", 6379));
        verify(destination, never()).configRewrite();
    }

    @Test
    void copyFailsRatherThanSilentlySkippingMissingSourceAcl() {
        RedisDeployCenterImpl deploy = new RedisDeployCenterImpl();
        RedisCenter redis = mock(RedisCenter.class);
        ResourceService resources = mock(ResourceService.class);
        ReflectionTestUtils.setField(deploy, "redisCenter", redis);
        ReflectionTestUtils.setField(deploy, "resourceService", resources);
        AppDesc app = new AppDesc();
        app.setVersionId(7);
        when(resources.checkRedisVersionGreater(eq(7), any(int[].class))).thenReturn(true);
        Jedis destination = mock(Jedis.class);
        Jedis slave = mock(Jedis.class);
        when(redis.getJedis("10.0.0.1", 6379, app.getAppPassword())).thenReturn(destination);
        when(redis.getAdminJedis("10.0.0.2", 6379, app.getAclAdminPassword())).thenReturn(slave);

        assertFalse(deploy.copyInstanceAcl(1L, app, "10.0.0.1", 6379, "10.0.0.2", 6379));
        verify(slave).sendCommand(Protocol.Command.ACL, "GETUSER", AclUserEnum.DEFAULT.getUsername());
        verify(destination, never()).aclSetUser(anyString(), any(String[].class));
    }

    @Test
    void usesAdminWhenDefaultUserWasRestrictedInEarlierAttempt() {
        RedisDeployCenterImpl deploy = new RedisDeployCenterImpl();
        RedisCenter redis = mock(RedisCenter.class);
        ResourceService resources = mock(ResourceService.class);
        ReflectionTestUtils.setField(deploy, "redisCenter", redis);
        ReflectionTestUtils.setField(deploy, "resourceService", resources);
        AppDesc app = new AppDesc();
        app.setVersionId(7);
        app.setPkey("test-pkey");
        when(resources.checkRedisVersionGreater(eq(7), any(int[].class))).thenReturn(true);
        when(resources.getRedisVersion(7)).thenReturn("7.2.4");
        Jedis defaultUser = mock(Jedis.class);
        Jedis admin = mock(Jedis.class);
        when(redis.getJedis("10.0.0.1", 6379, app.getAppPassword())).thenReturn(defaultUser);
        when(redis.getAdminJedis("10.0.0.1", 6379, app.getAclAdminPassword())).thenReturn(admin);
        when(defaultUser.aclSetUser(eq(AclUserEnum.ADMIN.getUsername()), ArgumentMatchers.<String>any()))
                .thenThrow(new JedisDataException("NOPERM this user has no permissions to run ACL"));

        assertTrue(deploy.setInstanceAcl(1L, app, "10.0.0.1", 6379));
        verify(admin).aclSetUser(eq(AclUserEnum.ADMIN.getUsername()), ArgumentMatchers.<String>any());
        verify(admin).configRewrite();
    }
}
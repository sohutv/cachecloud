package com.sohu.cache.redis.util;

import org.apache.commons.lang.StringUtils;
import redis.clients.jedis.Connection;
import redis.clients.jedis.Jedis;

import java.util.List;

/**
 * @Author: zengyizhao
 * @DateTime: 2021/11/25 17:43
 * @Description:
 */
public class JedisUtil {

    public static final String SENTINEL_FLUSH_CONFIG = "flushconfig";

    public static List<LatencyItem> latencyLatest(Jedis jedis){
        Connection connection = jedis.getClient();
        connection.sendCommand(Command.LATENCY, Keyword.LATEST.raw);
        List<LatencyItem> latencyItems = LatencyItem.from(connection.getObjectMultiBulkReply());
        return latencyItems;
    }

    public static String sentinelFlushConfig(Jedis jedis){
        Connection connection = jedis.getClient();
        connection.sendCommand(Command.SENTINEL, SENTINEL_FLUSH_CONFIG);
        return connection.getStatusCodeReply();
    }

    private static final String JEDIS_CONNECTION_PREFIX = "Jedis{Connection{DefaultJedisSocketFactory{";

    /**
     * jedis 4 及以上版本无法从 jedis 获取 host 和 port，改为从 toString 解析。
     * 格式：Jedis{Connection{DefaultJedisSocketFactory{host:port}}}
     */
    public static String getHostPort(Jedis jedis){
        String hostAndPort = null;
        String jedisConnectionStr = jedis.toString();
        if(StringUtils.isNotBlank(jedisConnectionStr) && jedisConnectionStr.startsWith(JEDIS_CONNECTION_PREFIX)){
            hostAndPort = jedisConnectionStr.substring(JEDIS_CONNECTION_PREFIX.length(), jedisConnectionStr.length() - 3);
        }
        return hostAndPort;
    }

    public static String getHost(Jedis jedis){
        String hostAndPort = getHostPort(jedis);
        if(StringUtils.isNotBlank(hostAndPort) && hostAndPort.lastIndexOf(":") > -1){
            return hostAndPort.substring(0, hostAndPort.lastIndexOf(":"));
        }
        return null;
    }

    public static int getPort(Jedis jedis){
        String hostAndPort = getHostPort(jedis);
        if(StringUtils.isNotBlank(hostAndPort) && hostAndPort.lastIndexOf(":") > -1){
            return Integer.valueOf(hostAndPort.substring(hostAndPort.lastIndexOf(":") + 1));
        }
        return 0;
    }

}

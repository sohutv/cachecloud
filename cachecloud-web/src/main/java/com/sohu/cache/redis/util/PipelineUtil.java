package com.sohu.cache.redis.util;

import redis.clients.jedis.Pipeline;
import redis.clients.jedis.Protocol;
import redis.clients.jedis.Response;
import redis.clients.jedis.util.SafeEncoder;

/**
 * @Author: zengyizhao
 * @DateTime: 2021/11/25 17:45
 * @Description:
 */
public class PipelineUtil {

    public static Response<Object> latencyHistory(Pipeline pipeline, String event){
        return pipeline.sendCommand(Command.LATENCY, Keyword.HISTORY.raw, SafeEncoder.encode(event));
    }

    public static Response<Object> latencyReset(Pipeline pipeline, String event){
        return pipeline.sendCommand(Command.LATENCY, joinParameters(Keyword.RESET.raw, SafeEncoder.encodeMany(event)));
    }

    public static Response<Object> clusterCountKeysInSlot(Pipeline pipeline, int slot){
        byte[][] args = new byte[2][];
        args[0] = Protocol.ClusterKeyword.COUNTKEYSINSLOT.getRaw();
        args[1] = SafeEncoder.encode(String.valueOf(slot));
        return pipeline.sendCommand(Command.CLUSTER, args);
    }

    public static Response<Object> objectIdletime(Pipeline pipeline, String key) {
        return pipeline.sendCommand(Command.OBJECT, Keyword.IDLETIME.raw, SafeEncoder.encode(key));
    }

    public static Response<Object> memoryUsage(Pipeline pipeline, String key){
        return pipeline.sendCommand(Command.MEMORY, Keyword.USAGE.raw, SafeEncoder.encode(key));
    }

    private static byte[][] joinParameters(byte[] first, byte[][] rest) {
        byte[][] result = new byte[rest.length + 1][];
        result[0] = first;
        System.arraycopy(rest, 0, result, 1, rest.length);
        return result;
    }
}

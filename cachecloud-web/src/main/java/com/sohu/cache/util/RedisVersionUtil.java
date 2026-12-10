package com.sohu.cache.util;

import com.sohu.cache.entity.SystemResource;

import java.util.stream.IntStream;

/**
 * @Author: zengyizhao
 * @CreateTime: 2026/10/14 16:22
 * @Description:
 * @Version: 1.0
 */
public class RedisVersionUtil {

    public static int[] getRedisVersion(String redisName){
        int[] version = new int[3];
        if (redisName != null && redisName.contains("-")) {
            String[] nameArr = redisName.split("-");
            if (nameArr != null && nameArr.length == 2) {
                redisName = nameArr[1];
            }
        }
        String[] versionArr = redisName.split("\\.");
        if (versionArr != null && versionArr.length == 3) {
            for (int i = 0; i < versionArr.length; i++) {
                version[i] = Integer.valueOf(versionArr[i]);
            }
        }
        return version;
    }

    public static boolean isVersionLower(int[] currentVersion, int[] compareVersion) {
        if (currentVersion == null || currentVersion.length != 3
                || compareVersion == null || compareVersion.length != 3) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (currentVersion[i] < compareVersion[i]) {
                return true;
            }
            if (currentVersion[i] > compareVersion[i]) {
                return false;
            }
        }
        return false;
    }

    public static boolean isVersionEqual(int[] currentVersion, int[] compareVersion) {
        if (currentVersion == null || currentVersion.length != 3
                || compareVersion == null || compareVersion.length != 3) {
            return false;
        }
        return IntStream.range(0, 3).allMatch(i -> currentVersion[i] == compareVersion[i]);
    }

}

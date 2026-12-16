package com.sohu.cache.util;

import com.sohu.cache.entity.SystemResource;
import com.sohu.cache.web.enums.SshAuthTypeEnum;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * cachecloud常量
 */
public class ConstUtils {
    public static final String NOTICE_TITLE = "【CacheCloud】状态通知";

    /**
     * 应用类型区分
     * 2: Redis Cluster
     * 6: Redis Standalone
     * 5: Redis+Sentinel
     * 7: Redis+Twemproxy
     * 8: Pika+Sentinel
     * 9: Pika+Twemproxy
     */
    public static final int CACHE_TYPE_REDIS_CLUSTER = 2;
    public static final int CACHE_REDIS_SENTINEL = 5;
    public static final int CACHE_REDIS_STANDALONE = 6;
    public static final int CACHE_REDIS_TWEMPROXY = 7;
    public static final int CACHE_PIKA_SENTINEL = 8;
    public static final int CACHE_PIKA_TWEMPROXY = 9;

    // 数据源名称
    public static final String REDIS = "redis";
    public static final String MACHINE = "machine";

    //mysql收集数据的时间字段
    public static final String COLLECT_TIME = "CollectTime";

    // 容量转换
    public static final int _1024 = 1024;

    // 表示空字符串
    public static final String EMPTY = "";

    //SSO clientId
    public static final String SSO_CLIENT = "clientId";

    /**
     * 服务端版本
     */
    public static final String CACHECLOUD_VERSION = "3.2.0";
    /**
     * 逗号
     */
    public static final String COMMA = ",";
    /**
     * 换行
     */
    public static final String NEXT_LINE = "\n";
    /**
     * 空格
     */
    public static final String SPACE = " ";
    /**
     * 冒号
     */
    public static final String COLON = ":";
    /**
     * 井号
     */
    public static final String POUND = "#";
    /**
     * 分号
     */
    public static final String SEMICOLON = ";";
    /**
     * at @
     */
    public static final String AT = "@";
    /**
     * 内部错误
     */
    public static final String INNER_ERROR = "cachecloud_inner_error";
    /**
     * 登录跳转参数
     */
    public final static String RREDIRECT_URL_PARAM = "redirectUrl";
    /**
     * redis默认启动路径
     */
    public final static String REDIS_DEFAULT_DIR = "/opt/cachecloud/redis";
    /**
     * redis安装基准目录
     */
    public static final String REDIS_INSTALL_BASE_DIR = "/opt/cachecloud";
    public static final String REDIS_COMPILE_BASE_DIR = "/opt/cachecloud/compile/";
    /**
     * pika 安装基准目录,挂载ssd
     */
    public static final String PIKA_INSTALL_BASE_DIR = "/opt/cachecloud/pika";
    /**
     * nutcracker当期版本
     */
    public static final String DEFAULT_NUTCRACKER_CUR_VERSION = "0.4.1";
    /**
     * redis migrate tool当期版本
     */
    public static final String DEFAULT_RMT_CUR_VERSION = "1.0";
    /**
     * codis当期版本
     */
    public static final String DEFAULT_CODIS_CUR_VERSION = "3.2.2";
    /**
     * pika当期版本
     */
    public static final String DEFAULT_PIKA_CUR_VERSION = "3.0.3";
    /**
     * slave相对于master节点端口增值
     */
    public static final int SLAVE_PORT_INCREASE = 1000;
    /**
     * 机器报警阀值
     */
    public static final double DEFAULT_MEMORY_USAGE_RATIO_THRESHOLD = 85.0;
    /**
     * 机器磁盘报警阀值
     */
    public static final double DEFAULT_DISK_USAGE_RATIO_THRESHOLD = 70.0;
    /**
     * 应用客户端连接数报警阀值
     */
    public static final int DEFAULT_APP_CLIENT_CONN_THRESHOLD = 2000;
    /**
     * 机器统一的用户名、密码、端口
     */
    public static final String DEFAULT_USERNAME = "cachecloud";
    public static final String DEFAULT_PASSWORD = "cachecloud";
    public static final String DEFAULT_USER_LOGIN_ENCRY_KEY = "97c9d9de0a2dbd64";
    public static final String DEFAULT_USER_PASSWORD = "89750bfb62c09ba4f7dfe8b7e45ca31f";
    public static final int DEFAULT_SSH_PORT_DEFAULT = 22;
    /**
     * ssh授权方式：参考SshAuthTypeEnum
     */
    public static final int DEFAULT_SSH_AUTH_TYPE = SshAuthTypeEnum.PUBLIC_KEY.getValue();
    /**
     * public key pem
     */
    public static final String DEFAULT_PUBLIC_KEY_PEM = "/opt/ssh/id_rsa";
    public static final String DEFAULT_PUBLIC_USERNAME = "cachecloud";
    public static final String MEMCACHE_USER = "memcached_server";
    public static final String MEMCACHE_KEY_PEM = "/home/redis_server/cachecloud/cachecloud/memcache_server_key/id_rsa";

    /**
     * 管理员相关
     */
    public static final String DEFAULT_SUPER_ADMIN_NAME = "admin";
    public static final String DEFAULT_SUPER_ADMIN_PASS = "admin";
    public static final String DEFAULT_SUPER_ADMINS = "admin";

    /**
     * redis-migrate-tool端口
     */
    public static final int DEFAULT_REDIS_MIGRATE_TOOL_PORT = 8888;
    /**
     * redis server基准端口
     */
    public static final int DEFAULT_REDIS_SERVER_BASE_PORT = 6400;
    /**
     * redis sentinel基准端口
     */
    public static final int DEFAULT_REDIS_SENTINEL_BASE_PORT = 26379;

    /**
     * 1是session,2是cookie(参考UserLoginTypeEnum)
     */
    public static final int DEFAULT_USER_LOGIN_TYPE = 2;
    /**
     * cachecloud根目录，这个要与cachecloud-init.sh脚本中的目录一致
     */
    public static final String DEFAULT_CACHECLOUD_BASE_DIR = "/opt";
    /**
     * 是否定期清理各种统计数据：(详见CleanUpStatisticsJob)
     */
    public static final boolean DEFAULT_WHETHER_SCHEDULE_CLEAN_DATA = true;
    /**
     * appkey秘钥
     */
    public static final String DEFAULT_APP_SECRET_BASE_KEY = "cachecloud-2014";
    /**
     * 机器性能统计周期(分钟)
     */
    public static final int DEFAULT_MACHINE_STATS_CRON_MINUTE = 1;

    //应用自动扩容与内存审计（判断是否可缩容）相关 start
    /**
     * 后台自动处理用户
     */
    public static final long DEFAULT_BOT_USER_ID = 0;

    public static long BOT_USER_ID = ConstUtils.DEFAULT_BOT_USER_ID;

    /**
     * 自动扩容最大允许分片内存大小
     */
    public static final long DEFAULT_REDIS_EXPAND_CAPACITY_LIMIT = 8L * 1024 * 1024 * 1024;

    public static long REDIS_EXPAND_CAPACITY_LIMIT = ConstUtils.DEFAULT_REDIS_EXPAND_CAPACITY_LIMIT;

    /**
     * 应用上线多少天之后，可判断缩容
     */
    public static final int DEFAULT_REDIS_REDUCE_CAPACITY_BUFFER_TIME = 15;

    public static int REDIS_REDUCE_CAPACITY_BUFFER_TIME = ConstUtils.DEFAULT_REDIS_REDUCE_CAPACITY_BUFFER_TIME;

    /**
     * 应用缩容预计处理时间
     */
    public static final int DEFAULT_REDIS_REDUCE_CAPACITY_SCHEDULE_TIME = 15;

    public static int REDIS_REDUCE_CAPACITY_SCHEDULE_TIME = ConstUtils.DEFAULT_REDIS_REDUCE_CAPACITY_SCHEDULE_TIME;

    /**
     * 应用缩容审计告警，是否发送应用负责人
     */
    public static final boolean DEFAULT_REDIS_REDUCE_CAPACITY_SENDMAIL = false;

    public static boolean REDIS_REDUCE_CAPACITY_SENDMAIL = ConstUtils.DEFAULT_REDIS_REDUCE_CAPACITY_SENDMAIL;

    /**
     * 应用扩容告警，是否发送应用负责人
     */
    public static final boolean DEFAULT_REDIS_EXPAND_CAPACITY_SENDMAIL = false;

    public static boolean REDIS_EXPAND_CAPACITY_SENDMAIL = ConstUtils.DEFAULT_REDIS_EXPAND_CAPACITY_SENDMAIL;

    /**
     * 应用内存使用近几天最大值，用于判断是否有峰值
     */
    public static final int DEFAULT_REDIS_MEM_USED_MAX_DAYS = 3;

    public static int REDIS_MEM_USED_MAX_DAYS = ConstUtils.DEFAULT_REDIS_MEM_USED_MAX_DAYS;
    /**
     * 分片内存缩容最小值（低于不可缩容）
     */
    public static final long DEFAULT_REDIS_REDUCE_CAPACITY_SHARDING_MEM = 125L * 1024 * 1024 * 1024 / 1000 ;

    public static long REDIS_REDUCE_CAPACITY_SHARDING_MEM = ConstUtils.DEFAULT_REDIS_REDUCE_CAPACITY_SHARDING_MEM ;

    /**
     * 分片内存缩容——报警内存最小缩容容量
     */
    public static final long DEFAULT_REDIS_REDUCE_CAPACITY_MEM_MIN = 5L * 1024 * 1024 * 1024 / 10;

    public static long REDIS_REDUCE_CAPACITY_MEM_MIN = ConstUtils.DEFAULT_REDIS_REDUCE_CAPACITY_MEM_MIN;

    /**
     * 分片内存扩容步长
     */
    public static final long DEFAULT_REDIS_EXPAND_CAPACITY_STEP = 125L * 1024 * 1024 * 1024 / 1000 ;

    public static long REDIS_EXPAND_CAPACITY_STEP = ConstUtils.DEFAULT_REDIS_EXPAND_CAPACITY_STEP ;

    /**
     * 应用内存扩容AppAutoCapacityServiceImpl.ExpandConfig
     */
    public static final String DEFAULT_REDIS_EXPAND_CAPACITY_CONFIG = "0,3,0,85,20,1000;3,5,10,85,20,200;5,10,10,85,15,200;10,20,10,85,10,150;20,40,5,90,10,50;40,80,5,95,5,30;80,120,3,95,5,20;120,1000,1,95,0,0";

    public static String REDIS_EXPAND_CAPACITY_CONFIG = ConstUtils.DEFAULT_REDIS_EXPAND_CAPACITY_CONFIG;

    /**
     * redis 各版本用户的acl配置
     */
    public static final String DEFAULT_REDIS_VERSION_ACL_USER_COMMON_RULE = "{\"default\":[\"allchannels\",\"allkeys\", \"allcommands\"],\"cachecloud\":[\"on\",\">%s\",\"~*\",\"allchannels\",\"+@all\"],\"readonly\":[\"on\",\">%s\",\"allkeys\",\"-@all\",\"+@read\"]}";

    public static final String DEFAULT_REDIS_VERSION_ACL_USER_SPECIAL_RULE = "{\"6.2\":{\"default\":{\"include\":[],\"exclude\":[]},\"cachecloud\":{\"include\":[],\"exclude\":[]},\"readonly\":{\"include\":[],\"exclude\":[]}},\"7.0\":{\"default\":{\"include\":[],\"exclude\":[]},\"cachecloud\":{\"include\":[],\"exclude\":[]},\"readonly\":{\"include\":[],\"exclude\":[]}},\"7.4\":{\"default\":{\"include\":[],\"exclude\":[]},\"cachecloud\":{\"include\":[],\"exclude\":[]},\"readonly\":{\"include\":[],\"exclude\":[]}},\"8.0\":{\"default\":{\"include\":[],\"exclude\":[]},\"cachecloud\":{\"include\":[],\"exclude\":[]},\"readonly\":{\"include\":[],\"exclude\":[]}},\"8.2\":{\"default\":{\"include\":[],\"exclude\":[]},\"cachecloud\":{\"include\":[],\"exclude\":[]},\"readonly\":{\"include\":[],\"exclude\":[]}},\"8.4\":{\"default\":{\"include\":[],\"exclude\":[]},\"cachecloud\":{\"include\":[],\"exclude\":[]},\"readonly\":{\"include\":[],\"exclude\":[]}}}";

    public static String REDIS_VERSION_ACL_USER_COMMON_RULE = DEFAULT_REDIS_VERSION_ACL_USER_COMMON_RULE;

    public static String REDIS_VERSION_ACL_USER_SPECIAL_RULE = DEFAULT_REDIS_VERSION_ACL_USER_SPECIAL_RULE;


    /**
     * 应用内存扩容开关
     */
    public static final boolean DEFAULT_REDIS_EXPAND_CAPACITY_OPEN_FLAG = false;

    public static boolean REDIS_EXPAND_CAPACITY_OPEN_FLAG = ConstUtils.DEFAULT_REDIS_EXPAND_CAPACITY_OPEN_FLAG;
    //应用自动扩容与内存审计（判断是否可缩容）相关 end


    /**
     * rdb文件物理机存储路径
     */
    public static final String DEFAULT_RDB_MACHINE_DIR = "/data/redis/data/";

    public static String RDB_MACHINE_DIR = ConstUtils.DEFAULT_RDB_MACHINE_DIR;

    /**
     * redis 版本
     */
    public static Map<Integer, SystemResource> REDIS_RESOURCE = new HashMap<>();

    /**
     * 应用持久化主从特殊配置
     */
    public static final String DEFAULT_APP_PERSISTENCE_CONFIG_MAP = "[" +
            "{" +
            "\"isMaster\":\"true\"," +
            "\"persistenceMap\":{" +
            "\"0\":{" +
            "\"appendonly\":\"yes\"," +
            "\"appendfsync\":\"everysec\"" +
            "}," +
            "\"1\":{" +
            "\"appendonly\":\"yes\"," +
            "\"appendfsync\":\"no\"" +
            "}," +
            "\"2\":{" +
            "\"appendonly\":\"no\"" +
            "}," +
            "\"3\":{" +
            "\"appendonly\":\"no\"" +
            "}" +
            "}" +
            "}," +
            "{" +
            "\"isMaster\":\"false\"," +
            "\"persistenceMap\":{" +
            "\"0\":{" +
            "\"appendonly\":\"yes\"," +
            "\"appendfsync\":\"everysec\"" +
            "}," +
            "\"1\":{" +
            "\"appendonly\":\"yes\"," +
            "\"appendfsync\":\"everysec\"" +
            "}," +
            "\"2\":{" +
            "\"appendonly\":\"yes\"," +
            "\"appendfsync\":\"everysec\"" +
            "}," +
            "\"3\":{" +
            "\"appendonly\":\"no\"" +
            "}" +
            "}" +
            "}" +
            "]";

    public static String APP_PERSISTENCE_CONFIG_MAP = ConstUtils.DEFAULT_APP_PERSISTENCE_CONFIG_MAP;

    /**
     * big key阈值
     */
    public static final int DEFAULT_STRING_MAX_LENGTH = 100 * 1024;
    public static final int DEFAULT_HASH_MAX_LENGTH = 50000;
    public static final int DEFAULT_LIST_MAX_LENGTH = 50000;
    public static final int DEFAULT_SET_MAX_LENGTH = 50000;
    public static final int DEFAULT_ZSET_MAX_LENGTH = 50000;
    public static double MEMORY_USAGE_RATIO_THRESHOLD = DEFAULT_MEMORY_USAGE_RATIO_THRESHOLD;
    public static double DISK_USAGE_RATIO_THRESHOLD = DEFAULT_DISK_USAGE_RATIO_THRESHOLD;
    public static int APP_CLIENT_CONN_THRESHOLD = DEFAULT_APP_CLIENT_CONN_THRESHOLD;
    public static String USERNAME = DEFAULT_USERNAME;
    public static String PASSWORD = DEFAULT_PASSWORD;
    public static int SSH_PORT_DEFAULT = DEFAULT_SSH_PORT_DEFAULT;
    public static int SSH_AUTH_TYPE = DEFAULT_SSH_AUTH_TYPE;

    public static int SSH_CONNECTION_TIMEOUT = 5000;
    public static String PUBLIC_KEY_PEM = DEFAULT_PUBLIC_KEY_PEM;
    public static String PUBLIC_USERNAME = DEFAULT_PUBLIC_USERNAME;
    public static String SUPER_ADMIN_NAME = DEFAULT_SUPER_ADMIN_NAME;
    public static String SUPER_ADMIN_PASS = DEFAULT_SUPER_ADMIN_PASS;
    public static String SUPER_ADMINS = DEFAULT_SUPER_ADMINS;
    public static String USER_LOGIN_ENCRY_KEY = DEFAULT_USER_LOGIN_ENCRY_KEY;
    public static List<String> SUPER_MANAGER;
    /**
     * 联系人
     */
    public static String CONTACT;

    /**
     * redis-migrate-tool相关路径
     */
    public static String REDIS_MIGRATE_TOOL_HOME;
    /**
     * redis-shake相关路径
     */
    public static String REDIS_SHAKE_HOME;
    /**
     * redis-full-check相关
     */
    public static String REDIS_FULL_CHECK_HOME;
    public static int REDIS_MIGRATE_TOOL_PORT = DEFAULT_REDIS_MIGRATE_TOOL_PORT;
    public static int REDIS_SERVER_BASE_PORT = DEFAULT_REDIS_SERVER_BASE_PORT;
    public static int REDIS_SENTINEL_BASE_PORT = DEFAULT_REDIS_SENTINEL_BASE_PORT;
    public static int USER_LOGIN_TYPE = DEFAULT_USER_LOGIN_TYPE;
    /**
     * cookie登录方式所需要的域
     */
    public static String CACHECLOUD_BASE_DIR = DEFAULT_CACHECLOUD_BASE_DIR;
    public static boolean WHETHER_SCHEDULE_CLEAN_DATA = DEFAULT_WHETHER_SCHEDULE_CLEAN_DATA;
    public static String APP_SECRET_BASE_KEY = DEFAULT_APP_SECRET_BASE_KEY;
    public static int MACHINE_STATS_CRON_MINUTE = DEFAULT_MACHINE_STATS_CRON_MINUTE;
    /**
     * 领导邮件
     */
    public static List<String> LEADER_EMAIL_LIST;
    public static String NUTCRACKER_CUR_VERSION = DEFAULT_NUTCRACKER_CUR_VERSION;
    public static String RMT_CUR_VERSION = DEFAULT_RMT_CUR_VERSION;
    public static String CODIS_CUR_VERSION = DEFAULT_CODIS_CUR_VERSION;
    public static String PIKA_CUR_VERSION = DEFAULT_PIKA_CUR_VERSION;
    /**
     * 内部redis配置
     */
    public static volatile String CACHECLOUD_INTERNAL_REDIS_SENTINELS = "";
    public static volatile String CACHECLOUD_INTERNAL_REDIS_MASTERNAME = "";
    public static volatile String CACHECLOUD_INTERNAL_REDIS_PASSWORD = "";
    public static int STRING_MAX_LENGTH = DEFAULT_STRING_MAX_LENGTH;
    public static int HASH_MAX_LENGTH = DEFAULT_HASH_MAX_LENGTH;
    public static int LIST_MAX_LENGTH = DEFAULT_LIST_MAX_LENGTH;
    public static int SET_MAX_LENGTH = DEFAULT_SET_MAX_LENGTH;
    public static int ZSET_MAX_LENGTH = DEFAULT_ZSET_MAX_LENGTH;

    public static String getRedisMigrateToolCmd(String name) {
        return ConstUtils.getRedisToolDir(name) + "src/redis-migrate-tool";
    }

    public static String getRedisShakeStartCmd() {
        return "sh " + REDIS_SHAKE_HOME + "start.sh";
    }

    public static String getRedisShakeLinuxCmd(String name) {
        return ConstUtils.getRedisToolDir(name) + "redis-shake.linux";
    }

    public static String getRedisShakeStopCmd() {
        return "sh " + REDIS_SHAKE_HOME + "stop.sh";
    }

    public static String getRedisFullCheckDir() {
        return REDIS_FULL_CHECK_HOME;
    }

    public static String getRedisFullCheckResultDir() {
        return REDIS_FULL_CHECK_HOME + "data/";
    }

    public static String getRedisFullCheckMetricDir() {
        return REDIS_FULL_CHECK_HOME + "metric/";
    }

    public static String getRedisFullCheckLogDir() {
        return REDIS_FULL_CHECK_HOME + "logs/";
    }

    public static String getRedisFullCheckCmd() {
        return REDIS_FULL_CHECK_HOME + "redis-full-check";
    }

    public static String getRedisMigrateToolDir() {
        return REDIS_MIGRATE_TOOL_HOME + "data/";
    }

    public static String getRedisShakeDir() {
        return REDIS_SHAKE_HOME;
    }

    public static String getRedisShakePidDir(String name) {
        return ConstUtils.getRedisToolDir(name) + "pid/";
    }

    public static String getRedisShakeLogsDir(String name) {
        return ConstUtils.getRedisToolDir(name) + "logs/";
    }

    public static String getRedisShakeConfDir(String name) {
        return ConstUtils.getRedisToolDir(name) + "conf/";
    }

    public static String getRedisShakeHttpPort() {
        return "9320";
    }

    /**
     * 空闲key
     *
     * @param appId
     * @param auditId
     * @return
     */
    public static String getRedisServerIdleKey(long appId, long auditId) {
        return String.format("cc:key:idle:%s:%s", appId, auditId);
    }

    /**
     * key类型
     *
     * @param appId
     * @param auditId
     * @return
     */
    public static String getRedisServerTypeKey(long appId, long auditId) {
        return String.format("cc:key:type:%s:%s", appId, auditId);
    }

    /**
     * key ttl
     *
     * @param appId
     * @param auditId
     * @return
     */
    public static String getRedisServerTtlKey(long appId, long auditId) {
        return String.format("cc:key:ttl:%s:%s", appId, auditId);
    }

    /**
     * value size
     *
     * @param appId
     * @param auditId
     * @return
     */
    public static String getRedisServerValueSizeKey(long appId, long auditId) {
        return String.format("cc:key:valueSize:%s:%s", appId, auditId);
    }

    /**
     * 生成taskflowId
     *
     * @param taskFlowId
     * @return
     */
    public static String getTaskFlowRedisKey(String taskFlowId) {
        return "cc:taskflow:" + taskFlowId;
    }


    public static String getInstanceScanKey(long taskId, String hostPort) {
        return String.format("cc:key:scan:%s:%s", taskId, hostPort);
    }

    public static String getInstanceDelKey(long taskId, String hostPort) {
        return String.format("cc:key:del:%s:%s", taskId, hostPort);
    }

    public static String getInstanceBigKey(long taskId, String hostPort) {
        return String.format("cc:key:bigkey:%s:%s", taskId, hostPort);
    }

    public static String getInstanceIdleKey(long taskId, String hostPort) {
        return String.format("cc:key:idlekey:%s:%s", taskId, hostPort);
    }

    public static String getInstanceHotKey(long taskId, String hostPort) {
        return String.format("cc:key:hotkey:%s:%s", taskId, hostPort);
    }

    public static String getInstanceSlotAnalysis(long taskId, String hostPort) {
        return String.format("cc:key:slotAnalysis:%s:%s", taskId, hostPort);
    }

    public static String getInstanceScanClean(long taskId, String hostPort) {
        return String.format("cc:key:scanClean:%s:%s", taskId, hostPort);
    }

    public static String getScanClean(long taskId) {
        return String.format("cc:key:scanClean:%s", taskId);
    }

    public static String getRedisDir(String versionName){
        return String.format("%s/%s", REDIS_INSTALL_BASE_DIR, versionName);
    }

    public static String getRedisToolDir(String versionName){
        return String.format("%s/%s/", REDIS_INSTALL_BASE_DIR, versionName);
    }
}



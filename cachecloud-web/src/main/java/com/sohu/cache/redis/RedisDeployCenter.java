package com.sohu.cache.redis;

import com.sohu.cache.constant.ClusterOperateResult;
import com.sohu.cache.entity.AppDesc;
import com.sohu.cache.entity.InstanceInfo;
import com.sohu.cache.web.enums.RedisOperateEnum;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.Jedis;

import java.util.List;
import java.util.Map;

/**
 * redis 部署配置
 * Created by yijunzhang on 14-7-1.
 */
public interface RedisDeployCenter {

    /**
     * 部署cluster 集群
     *
     * @param appId        应用id
     * @param clusterNodes redis实例集合
     * @param maxMemory    实例最大内存,单位MB
     * @return 实例是否部署成功
     */
    public boolean deployClusterInstance(long appId, List<RedisClusterNode> clusterNodes, int maxMemory);

    public boolean startCluster(final long appId, Map<Jedis, Jedis> clusterMap);

    public boolean startClusterMaster(final long appId, Map<Jedis, Jedis> clusterMap);

    public boolean startClusterSlave(final long appId, Map<Jedis, Jedis> clusterMap);

    /**
     * 部署redis sentinel实例 实例组
     *
     * @param appId        应用id
     * @param masterHost   主节点地址
     * @param slaveHost    从节点地址
     * @param maxMemory    实例最大内存,单位MB
     * @param sentinelList sentinel-host列表
     * @param
     * @return 实例是否部署成功
     */
    public boolean deploySentinelInstance(long appId, String masterHost, String slaveHost, int maxMemory,
                                          List<String> sentinelList);

    /**
     * 部署Standalone redis实例
     *
     * @param appId     应用id
     * @param host      节点地址
     * @param maxMemory 实例最大内存,单位MB
     * @return 实例是否部署成功
     */
    public boolean deployStandaloneInstance(long appId, String host, int maxMemory);

    /**
     * 修改app下所有实例的配置
     *
     * @param appId
     * @param parameter
     * @param value
     * @return
     */
    public boolean modifyAppConfig(long appId, String parameter, String value);

    /**
     * 修改实例配置
     *
     * @param appId
     * @param host
     * @param port
     * @param parameter
     * @param value
     * @return
     */
    public boolean modifyInstanceConfig(long appId, String host, int port, String parameter, String value);

    /**
     * 获取实例配置
     * @param appId
     * @param host
     * @param port
     * @param parameter
     * @return
     */
    public String getInstanceConfig(final long appId, final String host, final int port, final String parameter);


    /**
     * 为应用appId添加sentinel服务器
     *
     * @param appId
     * @param sentinelHost
     * @return
     */
    public boolean addSentinel(long appId, String sentinelHost) throws Exception;

    /**
     * 为主节点添加从节点
     *
     * @param appId
     * @param masterInstanceId
     * @param slaveHost
     * @return
     */
    public boolean addSlave(long appId, int masterInstanceId, String slaveHost) throws Exception;

    /**
     * 为主节点添加从节点
     *
     * @param appDesc
     * @param masterHost
     * @param masterPort
     * @param mem 单位Mb
     * @param slaveInstance 配置有slaveHost，添加成功，将设置slavePort
     * @return
     */
    public boolean addSlave(AppDesc appDesc, String masterHost, int masterPort, int mem, InstanceInfo slaveInstance) throws Exception;

    String genSlaveIp(long appId, int instanceId) throws Exception;

    /**
     * 填充集群中失败的slots，添加一个master节点
     *
     * @param appId
     * @param instanceId
     * @param masterHost
     * @return
     * @throws Exception
     */
    public RedisOperateEnum addSlotsFailMaster(long appId, int instanceId, String masterHost) throws Exception;

    /**
     * 创建一个redis实例
     *
     * @param appDesc
     * @param host
     * @param port
     * @param maxMemory
     * @return
     */
    public boolean createRunNode(AppDesc appDesc, String host, Integer port, int maxMemory, boolean isCluster);


    /**
     * 获取Redis执行的runshell
     *
     * @param host
     * @param port
     * @param redisDir
     * @return
     */
    public String getRedisRunShell(boolean isCluster, String host, int port, String redisDir);

    /**
     * 获取Sentinel执行的runshell
     *
     * @param host
     * @param port
     * @param redisDir
     * @return
     */
    public String getSentinelRunShell(String host, int port, String redisDir);

    /**
     * <p>
     * Description: 生成新配置
     * </p>
     *
     * @param
     * @return
     * @author chenshi
     * @version 1.0
     * @date 2018/9/12
     */
    public boolean bornConfigAndRunNode(AppDesc appDesc, InstanceInfo instanceInfo, String host, Integer port, int maxMemory, boolean isCluster);

    /**
     * 生成新配置并启动节点
     * @param isAclMeet 启动后是否需要(重新)设置 acl
     */
    public boolean bornConfigAndRunNode(AppDesc appDesc, InstanceInfo instanceInfo, String host, Integer port, int maxMemory, boolean isCluster, boolean isAclMeet);

    /**
     * sentinel类型应用执行Failover,主从切换
     *
     * @param appId
     * @return
     */
    public boolean sentinelFailover(long appId) throws Exception;

    /**
     * sentinel类型应用执行Reset,重置状态
     *
     * @param appId
     * @return
     */
    public boolean sentinelReset(long appId) throws Exception;

    /**
     * cluster类型应用执行Failover,主从切换,只能在从节点执行
     *
     * @param appId
     * @param slaveInstanceId
     * @param failoverParam
     * @return
     */
    public boolean clusterFailover(long appId, int slaveInstanceId, String failoverParam) throws Exception;

    /**
     * 根据 host port进行
     * @param appId
     * @param failoverParam
     * @return
     * @throws Exception
     */
    public boolean clusterFailover(long appId, HostAndPort hostAndPort, String failoverParam) throws Exception;

    /**
     * 检查是否具备forget的条件
     *
     * @param appId
     * @param forgetInstanceId
     * @return
     */
    public ClusterOperateResult checkClusterForget(Long appId, int forgetInstanceId);

    /**
     * 删除节点
     *
     * @param appId
     * @param delNodeInstanceId
     * @return
     */
    public ClusterOperateResult delNode(Long appId, int delNodeInstanceId);

    /**
     * 应用级别配置密码并将密码更新到应用信息中。
     * 步骤:
     * 1:根据应用类型设置密码
     * 2:确保配置持久化
     * 3:更新密码pkey到应用信息中
     * 4:检查所有节点密码是否一致。
     *
     * @param appId
     * @param pkey  如果为空，表示清空密码，默认传递appId
     * @return
     */
    public boolean fixPassword(Long appId, String pkey);

    /**
     * 应用级别配置密码并将密码更新到应用信息中。
     * 步骤:
     * 1:根据应用类型设置密码
     * 2:确保配置持久化
     * 3:更新密码pkey到应用信息中
     * 4:检查所有节点密码是否一致。
     *
     * @param appId
     * @param password  如果为空，表示默认逻辑，默认传递appId，也可传自定义密码
     * @param customPwdFlag  是否为自定义密码
     * @param initRedisFlag  是否为初始redis服务
     * @return
     */
    public boolean fixPassword(Long appId, String password, Boolean customPwdFlag, boolean initRedisFlag);


        /**
         * 检查应用密码是否有效并且一致
         *
         * @param appId
         * @return
         */
    public boolean checkAuths(Long appId);

    /**
     * slaveof 用管理员
     *
     * @param appId
     * @param masterHost
     * @param masterPort
     * @param slaveHost
     * @param slavePort
     * @return
     */
    public boolean slaveOf(final long appId, final String masterHost, final int masterPort, final String slaveHost,
                           final int slavePort);

    /**
     * 设置acl
     * @param appId
     * @return
     */
    boolean setInstanceAcl(Long appId, AppDesc appDesc, String host, Integer port);

    /** 把源节点的 acl 用户复制到目标节点 */
    boolean copyInstanceAcl(Long appId, AppDesc appDesc, String destinationHost, Integer destinationPort,
                            String sourceHost, Integer sourcePort);

    boolean setAcl(Long appId);

    /**
     * 应用所有在线节点是否均已存在预置的 3 个 acl 用户（default / cachecloud / readonly）
     * @param appId
     * @return
     */
    boolean isAclSet(Long appId);

    /**
     * 用默认用户slaveof
     * @param appId
     * @param masterHost
     * @param masterPort
     * @param slaveHost
     * @param slavePort
     * @return
     */
    public boolean slaveOfByDefaultUser(final long appId, final String masterHost, final int masterPort, final String slaveHost,
                           final int slavePort);

    /**
     * 添加实例，是否可以指定rdb，及slots
     * @param appId
     * @param newInstHost
     * @param newInstPort
     * @param pointedRdb 是否已在目录下导入了rdb
     * @param mem        实例最大内存（与runInstId 必须至少一个不为空）
     * @param runInstId  运行实例信息
     * @param slots
     * @return
     */
    public boolean addInstanceToUnhealthyApp(long appId, final String newInstHost, final Integer newInstPort,
                                             final boolean pointedRdb, Integer mem, final int[] slots, Integer runInstId);
}

package com.sohu.cache.constant;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: zengyizhao
 * @CreateTime: 2023/5/4 15:44
 * @Description: acl 用户rule 常量
 * @Version: 1.0
 */
public class AclRuleConstant {

    protected static List<String> defaultAclUserRule = new ArrayList<>();
    protected static List<String> adminAclUserRule = new ArrayList<>();
    protected static List<String> readOnlyAclUserRule = new ArrayList<>();

    static {
        defaultAclUserRule.add("-flushdb");
        defaultAclUserRule.add("-flushall");
        defaultAclUserRule.add("-save");
        defaultAclUserRule.add("-bgsave");
        defaultAclUserRule.add("-bgrewriteaof");
        defaultAclUserRule.add("-shutdown");
        defaultAclUserRule.add("-monitor");
        defaultAclUserRule.add("-debug");
        defaultAclUserRule.add("-slaveof");
//        defaultAclUserRule.add("-failover"); // 6.2.0
        defaultAclUserRule.add("-config");
        defaultAclUserRule.add("+config|get");
        defaultAclUserRule.add("-module");
        defaultAclUserRule.add("-acl");//6.0.0
        defaultAclUserRule.add("-client");
        defaultAclUserRule.add("+client|caching");//6.0.0
        defaultAclUserRule.add("+client|getname");
        defaultAclUserRule.add("+client|getredir");//6.0.0
        defaultAclUserRule.add("+client|id");
        defaultAclUserRule.add("+client|info");// 6.2.0
        defaultAclUserRule.add("+client|list");
        defaultAclUserRule.add("+client|no-evict");//7.0.0
        defaultAclUserRule.add("+client|no-touch");//7.2.0
        defaultAclUserRule.add("+client|pause");
        defaultAclUserRule.add("+client|reply");
        defaultAclUserRule.add("+client|setinfo");//7.2.0
        defaultAclUserRule.add("+client|setname");
        defaultAclUserRule.add("+client|tracking");//6.0.0
        defaultAclUserRule.add("+client|trackinginfo");// 6.2.0
        defaultAclUserRule.add("+client|unblock");
        defaultAclUserRule.add("+client|unpause");// 6.2.0
        defaultAclUserRule.add("-script");
        defaultAclUserRule.add("+script|exists");
        defaultAclUserRule.add("+script|kill");
        defaultAclUserRule.add("+script|load");

        adminAclUserRule.add("on");
        adminAclUserRule.add(">%s");
        adminAclUserRule.add("~*");
//        adminAclUserRule.add("&*");
        adminAclUserRule.add("+@all");

        readOnlyAclUserRule.add("on");
        readOnlyAclUserRule.add(">%s");
        readOnlyAclUserRule.add("allkeys");
        readOnlyAclUserRule.add("-@all");
        readOnlyAclUserRule.add("+@read");
    }

}

package com.sohu.cache.constant;


import com.alibaba.fastjson2.JSONObject;
import com.sohu.cache.util.ConstUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: zengyizhao
 * @DateTime: 2023/5/4 9:30
 * @Description: acl 用户枚举
 */
public enum AclUserEnum {
    DEFAULT(0, "default"), // 默认用户
    ADMIN(1, "cachecloud"), // 管理员
    READONLY(2, "readonly"); // 只读用户

    int type;
    String username;

    private AclUserEnum(int type, String username) {
        this.type = type;
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public static List<String> getAclRule(AclUserEnum aclUserEnum, String redisVersion){
        List<String> rule = new ArrayList<>();
        String commonRule = ConstUtils.REDIS_VERSION_ACL_USER_COMMON_RULE;
        Map<String, Object> map = JSONObject.parseObject(commonRule, Map.class);
        if(map != null){
            rule = (List<String>) map.get(aclUserEnum.username);
        }
        if(CollectionUtils.isEmpty(rule)){
            if(aclUserEnum.type == 0){
                rule = AclRuleConstant.defaultAclUserRule;
            }
            if(aclUserEnum.type == 1){
                rule = AclRuleConstant.adminAclUserRule;
            }
            if(aclUserEnum.type == 2){
                rule = AclRuleConstant.readOnlyAclUserRule;
            }
        }
        if(StringUtils.isNotEmpty(redisVersion)){
            redisVersion = redisVersion.substring(0, redisVersion.lastIndexOf("."));
            String redisVersionAclUserRule = ConstUtils.REDIS_VERSION_ACL_USER_SPECIAL_RULE;
            Map<String, Object> specialMap = JSONObject.parseObject(redisVersionAclUserRule, Map.class);
            if(specialMap != null){
                Map<String, Object> aclRules = (Map<String, Object>) specialMap.get(redisVersion);
                if(aclRules != null){
                    Map<String, Object> redisSpecialRules = (Map<String, Object>) aclRules.get(aclUserEnum.username);
                    List<String> includeRule = (List<String>) redisSpecialRules.get("include");
                    List<String> excludeRule = (List<String>) redisSpecialRules.get("exclude");
                    if(CollectionUtils.isNotEmpty(rule)){
                        if(CollectionUtils.isNotEmpty(includeRule)){
                            rule.addAll(includeRule);
                        }
                        if(CollectionUtils.isNotEmpty(excludeRule)){
                            rule.removeAll(excludeRule);
                        }
                        rule = rule.stream().distinct().collect(Collectors.toList());
                    }
                }
            }
        }
        return rule;
    }

}

package com.xueyi.common.web.config.properties;

import com.xueyi.common.core.utils.core.ArrayUtil;
import com.xueyi.common.core.utils.core.CollUtil;
import com.xueyi.common.core.utils.core.MapUtil;
import lombok.Getter;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 租户表控制配置
 *
 * @author xueyi
 */
@Configuration
@ConfigurationProperties(prefix = "xueyi.tenant")
public class TenantProperties implements BeanPostProcessor {

    /** 全局忽略租户控制 */
    @Getter
    private static Boolean ignoreTenant = Boolean.FALSE;

    /** 公共表（List注入） */
    private static String[] commonTable;

    /** 公共表（Map映射注入） */
    private static Map<String, List<String>> commonTableMap;

    /** 最终公共表 */
    @Getter
    private static final Map<String, Boolean> finalCommonTable = new HashMap<>();

    /** 非租户表（List注入） */
    private static String[] excludeTable;

    /** 非租户表（Map映射注入） */
    private static Map<String, List<String>> excludeTableMap;

    /** 最终非租户表 */
    @Getter
    private static final Map<String, Boolean> finalExcludeTable = new HashMap<>();

    public void setIgnoreTenant(Boolean ignoreTenant) {
        TenantProperties.ignoreTenant = ignoreTenant;
    }

    public void setCommonTable(String[] commonTable) {
        if (ArrayUtil.isEmpty(commonTable)) {
            return;
        }
        Arrays.stream(commonTable).forEach(item -> finalCommonTable.put(item, Boolean.TRUE));
    }

    public void setCommonTableMap(Map<String, List<String>> commonTableMap) {
        if (MapUtil.isEmpty(commonTableMap)) {
            return;
        }
        commonTableMap.values().stream()
                .filter(CollUtil::isNotEmpty).flatMap(Collection::stream)
                .forEach(item -> finalCommonTable.put(item, Boolean.TRUE));
    }

    public void setExcludeTableMap(Map<String, List<String>> excludeTableMap) {
        if (MapUtil.isEmpty(excludeTableMap)) {
            return;
        }
        excludeTableMap.values().stream()
                .filter(CollUtil::isNotEmpty).flatMap(Collection::stream)
                .forEach(item -> finalExcludeTable.put(item, Boolean.TRUE));
    }

    public void setExcludeTable(String[] excludeTable) {
        if (ArrayUtil.isEmpty(excludeTable)) {
            return;
        }
        Arrays.stream(excludeTable).forEach(item -> finalExcludeTable.put(item, Boolean.TRUE));
    }
}
package com.xueyi.common.core.constant.basic;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 环境通用常量
 *
 * @author xueyi
 */
public class EvnConstants {

    /** 环境类型 */
    @Getter
    @AllArgsConstructor
    public enum EvnType {

        DEV("dev", "开发环境"),
        TEST("testing", "测试环境"),
        UAT("uat", "UAT环境"),
        PROD("prod", "生产环境");

        private final String code;
        private final String info;

    }
}

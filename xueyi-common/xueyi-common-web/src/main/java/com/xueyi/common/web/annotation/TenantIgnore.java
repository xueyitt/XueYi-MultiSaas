package com.xueyi.common.web.annotation;

import com.xueyi.common.core.constant.basic.SecurityConstants;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 租户控制过滤注解
 *
 * @author xueyi
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface TenantIgnore {

    /**
     * 仅租管租户忽略租户控制
     * <p>
     * false为所有租户都忽略租户控制
     * true为仅租管租户忽略租户控制
     */
    boolean onlyLessor() default false;

    /**
     * 指定账户类型控制
     * <p>
     * 默认为空数组：标识所有账户类型都忽略控制
     * 设置值后：仅指定的账户类型才忽略控制，其他账户类型继续控制
     */
    SecurityConstants.AccountType[] accountTypes() default {};
}
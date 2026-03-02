package com.xueyi.common.liquibase.annotation;

import com.xueyi.common.liquibase.config.LiquibaseConfig;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 启用Liquibase配置注解
 *
 * @author xueyi
 */
@Documented
@Target({ElementType.TYPE})
@Import(LiquibaseConfig.class)
@Retention(RetentionPolicy.RUNTIME)
public @interface EnableLiquibase {
}
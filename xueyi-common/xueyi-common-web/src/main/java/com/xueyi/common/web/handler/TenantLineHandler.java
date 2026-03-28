package com.xueyi.common.web.handler;

import com.xueyi.common.core.constant.basic.SecurityConstants;
import com.xueyi.common.core.constant.basic.TenantConstants;
import com.xueyi.common.core.context.SecurityContextHolder;
import com.xueyi.common.core.utils.core.ArrayUtil;
import com.xueyi.common.core.utils.core.BooleanUtil;
import com.xueyi.common.core.utils.core.ObjectUtil;
import com.xueyi.common.security.utils.SecurityUtils;
import com.xueyi.common.web.annotation.TenantIgnore;
import com.xueyi.common.web.config.properties.TenantProperties;
import com.xueyi.common.web.handler.basic.BasicLineHandler;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;

/**
 * 租户处理器
 *
 * @author xueyi
 */
@Aspect
@Component
public class TenantLineHandler implements BasicLineHandler {

    /**
     * 通过ThreadLocal记录控制相关的属性值
     */
    private final ThreadLocal<TenantIgnore> threadLocal = new ThreadLocal<>();

    /**
     * 清空当前线程上次保存的控制信息
     */
    @After("@annotation(com.xueyi.common.web.annotation.TenantIgnore) || @within(com.xueyi.common.web.annotation.TenantIgnore)")
    private void clearThreadLocal() {
        threadLocal.remove();
    }

    /**
     * 是否存在注解，如果存在就获取（优先获取方法级别注解，其次获取类级别注解）
     */
    @Before(value = "@annotation(com.xueyi.common.web.annotation.TenantIgnore) || @within(com.xueyi.common.web.annotation.TenantIgnore)")
    private void doBefore(JoinPoint joinPoint) {
        // 优先级 1: 通过反射方式重新获取方法上的注解（兜底策略）
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        TenantIgnore tenantIgnore = method.getAnnotation(TenantIgnore.class);
        if (ObjectUtil.isNull(tenantIgnore)) {
            // 优先级 2: 通过反射方式重新获取类上的注解（最终兜底）
            Class<?> targetClass = joinPoint.getTarget().getClass();
            tenantIgnore = targetClass.getAnnotation(TenantIgnore.class);
        }
        Optional.ofNullable(tenantIgnore).ifPresent(threadLocal::set);
    }

    /**
     * 获取租户字段名
     * 默认字段名叫: tenant_id
     *
     * @return 租户字段名
     */
    @Override
    public String getTenantIdColumn() {
        return TenantConstants.TENANT_ID;
    }

    /**
     * 租户表租户控制
     *
     * @return 租户值
     */
    public Expression getTenantId() {
        return new LongValue(SecurityUtils.getEnterpriseId());
    }

    /**
     * 根据表名判断是否忽略拼接多租户条件
     * <p>
     * 默认都要进行解析并拼接多租户条件
     *
     * @param tableName 表名
     * @return 是否忽略, true:表示忽略，false:需要解析并拼接多租户条件
     */
    @Override
    public boolean ignoreTable(String tableName) {
        if (BooleanUtil.isTrue(TenantProperties.getIgnoreTenant())) {
            return Boolean.TRUE;
        } else if (isTenantTable(tableName)) {
            if (SecurityContextHolder.getTenantIgnore()) {
                return Boolean.TRUE;
            } else {
                TenantIgnore tenantIgnore = threadLocal.get();
                if (ObjectUtil.isNull(tenantIgnore)) {
                    return Boolean.FALSE;
                }

                // 检查账户类型是否匹配（如果配置了指定类型）
                if (!matchAccountType(tenantIgnore)) {
                    return Boolean.FALSE;
                }

                // 如果配置了仅租管租户生效，则判断当前租户是否为租管租户
                if (BooleanUtil.isTrue(tenantIgnore.onlyLessor())) {
                    return SecurityUtils.isAdminTenant();
                }

                // 否则直接按 tenantLine 配置执行
                return Boolean.TRUE;
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 检查当前账户类型是否匹配注解配置
     *
     * @param tenantIgnore 租户控制注解
     * @return true:匹配（允许控制），false:不匹配（跳过控制）
     */
    private boolean matchAccountType(TenantIgnore tenantIgnore) {
        SecurityConstants.AccountType[] accountTypes = tenantIgnore.accountTypes();

        // 如果未配置指定类型，表示所有类型都控制
        if (ArrayUtil.isEmpty(accountTypes)) {
            return Boolean.TRUE;
        }

        // 获取当前账户类型
        SecurityConstants.AccountType currentAccountType = SecurityUtils.getAccountType();
        if (ObjectUtil.isNull(currentAccountType)) {
            return Boolean.FALSE;
        }

        // 检查当前账户类型是否在允许的列表中
        return Arrays.asList(accountTypes).contains(currentAccountType);
    }
}

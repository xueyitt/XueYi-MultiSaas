package com.xueyi.common.core.utils.perms;

import com.xueyi.common.core.constant.basic.SecurityConstants;
import com.xueyi.common.core.context.SecurityContextHolder;
import com.xueyi.common.core.utils.core.ObjectUtil;

/**
 * 权限控制工具类
 *
 * @author xueyi
 */
public class PermissionUtil {

    /**
     * 序列化时权限过滤
     *
     * @param value 待过滤的值
     * @return 允许访问返回原值，否则返回 null
     */
    public static <T> T serializeByPermission(T value) {
        if (ObjectUtil.isNotNull(value) && isEnterprisePermitted()) {
            return value;
        }
        return null;
    }

    /**
     * 检查企业访问权限
     * <p>内部调用或租管级租户返回 true</p>
     *
     * @return true-有权限，false-无权限
     */
    public static boolean isEnterprisePermitted() {
        // 内部调用
        if (SecurityContextHolder.isInner()) {
            return true;
        }
        // 租管级租户
        return isLessorPermitted();
    }

    /**
     * 检查是否为租管级租户
     *
     * @return true-是租管级租户，false-非租管级租户
     */
    public static boolean isLessorPermitted() {
        return SecurityConstants.TenantType.isLessor(SecurityContextHolder.getIsLessor());
    }
}

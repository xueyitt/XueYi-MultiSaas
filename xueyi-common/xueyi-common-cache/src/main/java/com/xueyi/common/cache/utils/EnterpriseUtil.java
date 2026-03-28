package com.xueyi.common.cache.utils;

import com.xueyi.common.cache.service.CacheService;
import com.xueyi.common.core.constant.basic.SecurityConstants;
import com.xueyi.common.core.context.SecurityContextHolder;
import com.xueyi.common.core.utils.core.ArrayUtil;
import com.xueyi.common.core.utils.core.BooleanUtil;
import com.xueyi.common.core.utils.core.CollUtil;
import com.xueyi.common.core.utils.core.ObjectUtil;
import com.xueyi.common.core.utils.core.SpringUtil;
import com.xueyi.common.core.utils.perms.PermissionUtil;
import com.xueyi.common.core.web.model.SysEnterprise;
import com.xueyi.common.core.web.tenant.model.IEnterpriseModel;
import com.xueyi.tenant.api.tenant.constant.TenantConstants;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 企业缓存管理工具类
 *
 * @author xueyi
 */
@Slf4j
public class EnterpriseUtil {

    private static CacheService cacheService;

    private static CacheService getCacheService() {
        if (ObjectUtil.isNull(cacheService)) {
            cacheService = SpringUtil.getBean(CacheService.class);
        }
        return cacheService;
    }

    /**
     * 获取企业缓存信息
     *
     * @param id 企业Id
     * @return 企业信息对象
     */
    public static SysEnterprise getEnterpriseCache(Long id) {
        if (ObjectUtil.equalsAny(id, SecurityConstants.COMMON_TENANT_ID, SecurityConstants.EMPTY_TENANT_ID)) {
            return null;
        }
        return getCacheService().getCacheMapValue(TenantConstants.CacheType.TE_TENANT_KEY, id);
    }

    /**
     * 批量获取企业缓存信息
     *
     * @param ids 企业Ids
     * @return 企业信息对象
     */
    public static List<SysEnterprise> getEnterpriseCache(Collection<Long> ids) {
        List<Long> idList = ids.stream()
                .filter(item -> !ObjectUtil.equalsAny(item, SecurityConstants.COMMON_TENANT_ID, SecurityConstants.EMPTY_TENANT_ID))
                .distinct()
                .toList();
        if (CollUtil.isEmpty(idList)) {
            return new ArrayList<>();
        }
        return getCacheService().getCacheMapValue(TenantConstants.CacheType.TE_TENANT_KEY, idList);
    }

    /**
     * 获取企业缓存信息Map
     *
     * @return 企业信息对象Map
     */
    public static Map<String, SysEnterprise> getEnterpriseCache() {
        return getCacheService().getCacheMap(TenantConstants.CacheType.TE_TENANT_KEY);
    }

    /**
     * 通过企业账号获取企业缓存信息
     *
     * @param enterpriseName 企业账号
     * @return 企业信息对象
     */
    public static SysEnterprise getEnterpriseCache(String enterpriseName) {
        Long enterpriseId = getCacheService().getCacheMapValue(TenantConstants.CacheType.TE_ENTERPRISE_SYSTEM_NAME_KEY, enterpriseName);
        return getEnterpriseCache(enterpriseId);
    }

    /**
     * 循环全部租户执行方法 | Consumer
     *
     * @param consumer ConsumerFun
     */
    public static void handleEnterpriseForeachFunc(Consumer<SysEnterprise> consumer) {
        EnterpriseUtil.getEnterpriseCache().forEach((id, enterpriseInfo) ->
                SecurityContextHolder.setEnterpriseIdFun(enterpriseInfo.getId(), () -> consumer.accept(enterpriseInfo)));
    }

    /**
     * 批量构建企业信息（租管级账号控制）
     * <p>仅租管级租户且账号类型在检查列表中时才填充企业详情</p>
     *
     * @param dataList          数据列表
     * @param checkAccountTypes 需要检查的账号类型数组
     * @return 填充企业信息后的数据列表
     */
    public static <T extends IEnterpriseModel, Coll extends Collection<T>> Coll buildWithEnterpriseByLessorAccount(Coll dataList, SecurityConstants.AccountType... checkAccountTypes) {
        if (BooleanUtil.isFalse(shouldBuildEnterprise(checkAccountTypes))) {
            return dataList;
        }
        return buildWithEnterprise(dataList);
    }

    /**
     * 批量构建企业信息
     * <p>根据企业 ID 批量加载企业缓存信息并填充到数据对象中</p>
     *
     * @param dataList 数据列表
     * @return 填充企业信息后的数据列表
     */
    public static <T extends IEnterpriseModel, Coll extends Collection<T>> Coll buildWithEnterprise(Coll dataList) {
        if (CollUtil.isEmpty(dataList)) {
            return dataList;
        }
        List<Long> enterpriseIdList = dataList.stream()
                .map(IEnterpriseModel::getEnterpriseId)
                .filter(ObjectUtil::isNotNull)
                .distinct()
                .toList();
        Map<Long, SysEnterprise> enterpriseMap = getEnterpriseCache(enterpriseIdList).stream()
                .map(cacheInfo -> {
                    SysEnterprise enterpriseInfo = new SysEnterprise();
                    enterpriseInfo.setId(cacheInfo.getId());
                    enterpriseInfo.setName(cacheInfo.getName());
                    enterpriseInfo.setSystemName(cacheInfo.getSystemName());
                    enterpriseInfo.setNick(cacheInfo.getNick());
                    return enterpriseInfo;
                })
                .collect(Collectors.toMap(SysEnterprise::getId, Function.identity(), (v1, v2) -> v1));
        dataList.forEach(dataInfo -> Optional.ofNullable(dataInfo.getEnterpriseId())
                .map(enterpriseMap::get)
                .ifPresent(dataInfo::setEnterpriseInfo));
        return dataList;
    }

    /**
     * 单个构建企业信息（租管级账号控制）
     * <p>仅租管级租户且账号类型在检查列表中时才填充企业详情</p>
     *
     * @param dataInfo          数据对象
     * @param checkAccountTypes 需要检查的账号类型数组
     * @return 填充企业信息后的数据对象
     */
    public static <T extends IEnterpriseModel> T buildWithEnterpriseByLessorAccount(T dataInfo, SecurityConstants.AccountType... checkAccountTypes) {
        if (BooleanUtil.isFalse(shouldBuildEnterprise(checkAccountTypes))) {
            return dataInfo;
        }
        return buildWithEnterprise(dataInfo);
    }

    /**
     * 单个构建企业信息
     * <p>根据企业 ID 加载企业缓存信息并填充到数据对象中</p>
     *
     * @param dataInfo 数据对象
     * @return 填充企业信息后的数据对象
     */
    public static <T extends IEnterpriseModel> T buildWithEnterprise(T dataInfo) {
        if (ObjectUtil.isNull(dataInfo)) {
            return dataInfo;
        }
        Optional.of(dataInfo)
                .filter(item -> ObjectUtil.isNotNull(item.getEnterpriseId()))
                .map(IEnterpriseModel::getEnterpriseId)
                .map(EnterpriseUtil::getEnterpriseCache)
                .filter(ObjectUtil::isNotNull)
                .map(cacheInfo -> {
                    SysEnterprise enterpriseInfo = new SysEnterprise();
                    enterpriseInfo.setId(cacheInfo.getId());
                    enterpriseInfo.setName(cacheInfo.getName());
                    enterpriseInfo.setSystemName(cacheInfo.getSystemName());
                    enterpriseInfo.setNick(cacheInfo.getNick());
                    return enterpriseInfo;
                })
                .ifPresent(dataInfo::setEnterpriseInfo);
        return dataInfo;
    }

    /**
     * 判断是否需要构建企业信息
     * 仅租管级租户且账号类型不在检查列表中时才需要构建
     *
     * @param checkAccountTypes 需要检查的账号类型数组
     * @return true-需要构建，false-不需要构建
     */
    private static boolean shouldBuildEnterprise(SecurityConstants.AccountType... checkAccountTypes) {
        if (!PermissionUtil.isLessorPermitted()) {
            return Boolean.FALSE;
        }
        SecurityConstants.AccountType accountType = SecurityConstants.AccountType.getByCodeElseNull(SecurityContextHolder.getAccountType());
        return (ArrayUtil.isEmpty(checkAccountTypes) || (ObjectUtil.isNotNull(accountType) && ArrayUtil.contains(checkAccountTypes, accountType)));
    }
}

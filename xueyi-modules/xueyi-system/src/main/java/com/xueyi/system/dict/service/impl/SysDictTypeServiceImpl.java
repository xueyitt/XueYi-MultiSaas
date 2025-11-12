package com.xueyi.system.dict.service.impl;

import com.xueyi.common.cache.model.CacheModel;
import com.xueyi.common.core.constant.basic.BaseConstants;
import com.xueyi.common.core.constant.basic.DictConstants;
import com.xueyi.common.core.constant.basic.OperateConstants;
import com.xueyi.common.core.constant.basic.SecurityConstants;
import com.xueyi.common.core.constant.basic.TenantConstants;
import com.xueyi.common.core.context.SecurityContextHolder;
import com.xueyi.common.core.exception.ServiceException;
import com.xueyi.common.core.utils.core.CollUtil;
import com.xueyi.common.core.utils.core.MapUtil;
import com.xueyi.common.core.utils.core.ObjectUtil;
import com.xueyi.common.core.utils.core.StrUtil;
import com.xueyi.common.core.web.entity.base.BasisEntity;
import com.xueyi.common.redis.constant.RedisConstants;
import com.xueyi.common.security.utils.SecurityUserUtils;
import com.xueyi.common.security.utils.SecurityUtils;
import com.xueyi.common.web.annotation.TenantIgnore;
import com.xueyi.common.web.correlate.contant.CorrelateConstants;
import com.xueyi.common.web.entity.service.impl.BaseServiceImpl;
import com.xueyi.system.api.dict.constant.ConfigConstants;
import com.xueyi.system.api.dict.domain.dto.SysDictDataDto;
import com.xueyi.system.api.dict.domain.dto.SysDictTypeDto;
import com.xueyi.system.api.dict.domain.po.SysDictTypePo;
import com.xueyi.system.api.dict.domain.query.SysDictTypeQuery;
import com.xueyi.system.dict.domain.correlate.SysDictTypeCorrelate;
import com.xueyi.system.dict.manager.ISysDictTypeManager;
import com.xueyi.system.dict.service.ISysDictDataService;
import com.xueyi.system.dict.service.ISysDictTypeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统服务|字典模块|字典类型管理 业务层处理
 *
 * @author xueyi
 */
@Service
public class SysDictTypeServiceImpl extends BaseServiceImpl<SysDictTypeQuery, SysDictTypeDto, SysDictTypeCorrelate, ISysDictTypeManager> implements ISysDictTypeService {

    @Resource
    private ISysDictDataService dictDataService;

    /** 缓存定义 */
    @Override
    public CacheModel getCacheModel() {
        return new CacheModel(ConfigConstants.CacheType.SYS_DICT_KEY);
    }

    /**
     * 默认方法关联配置定义
     */
    @Override
    protected Map<CorrelateConstants.ServiceType, SysDictTypeCorrelate> defaultCorrelate() {
        return new HashMap<>() {{
            put(CorrelateConstants.ServiceType.CACHE_REFRESH, SysDictTypeCorrelate.CACHE_REFRESH);
            put(CorrelateConstants.ServiceType.DELETE, SysDictTypeCorrelate.BASE_DEL);
        }};
    }

    /**
     * 查询数据对象列表|数据权限|附加数据
     *
     * @param query 数据查询对象
     * @return 数据对象集合
     */
    @Override
    public List<SysDictTypeDto> selectListScope(SysDictTypeQuery query) {
        return subCorrelates(selectList(query), SysDictTypeCorrelate.EN_INFO_SELECT);
    }

    /**
     * 根据Id查询单条数据对象
     *
     * @param id Id
     * @return 数据对象
     */
    @Override
    public SysDictTypeDto selectById(Serializable id) {
        return subCorrelates(baseManager.selectById(id), SysDictTypeCorrelate.EN_INFO_SELECT);
    }

    /**
     * 根据Id查询单条数据对象|全局
     *
     * @param id Id
     * @return 数据对象
     */
    @Override
    @TenantIgnore
    public SysDictTypeDto selectByIdIgnore(Serializable id) {
        return selectById(id);
    }

    /**
     * 更新缓存数据
     */
    @Override
    public Boolean syncCache() {
        Long enterpriseId = SecurityUtils.getEnterpriseId();
        List<SysDictTypeDto> enterpriseTypeList = baseManager.selectList(null);
        subCorrelates(enterpriseTypeList, getBasicCorrelate(CorrelateConstants.ServiceType.CACHE_REFRESH));
        SecurityContextHolder.setEnterpriseId(SecurityConstants.COMMON_TENANT_ID.toString());
        List<SysDictTypeDto> commonTypeList = baseManager.selectList(null);
        subCorrelates(commonTypeList, getBasicCorrelate(CorrelateConstants.ServiceType.CACHE_REFRESH));
        SecurityContextHolder.setEnterpriseId(enterpriseId.toString());
        Map<String, SysDictTypeDto> enterpriseTypeMap = MapUtil.buildListToMap(enterpriseTypeList, SysDictTypePo::getCode, Function.identity());
        List<SysDictTypeDto> addTypeList = new ArrayList<>();
        List<SysDictDataDto> addDataList = new ArrayList<>();
        Set<Long> delIdList = new HashSet<>();
        commonTypeList.forEach(type -> {
            if (StrUtil.equals(DictConstants.DicCacheType.OVERALL.getCode(), type.getCacheType())) {
                return;
            }
            SysDictTypeDto enterpriseType = enterpriseTypeMap.get(type.getCode());
            if (ObjectUtil.isNull(type.getSubList())) {
                type.setSubList(new ArrayList<>());
            }
            if (ObjectUtil.isNull(enterpriseType)) {
                addTypeList.add(type);
                addDataList.addAll(type.getSubList());
            } else {
                if (ObjectUtil.isNull(enterpriseType.getSubList())) {
                    enterpriseType.setSubList(new ArrayList<>());
                }
                Set<String> enterpriseValues = enterpriseType.getSubList().stream().map(SysDictDataDto::getValue).collect(Collectors.toSet());
                Set<String> commonValues = type.getSubList().stream().map(SysDictDataDto::getValue).collect(Collectors.toSet());
                if (StrUtil.equals(DictConstants.DicDataType.READ.getCode(), type.getDataType()) || StrUtil.equals(DictConstants.DicDataType.INCREASE.getCode(), type.getDataType())) {
                    Set<String> increaseValues = new HashSet<>(commonValues);
                    increaseValues.removeAll(enterpriseValues);
                    Map<String, SysDictDataDto> commonDataMap = MapUtil.buildListToMap(type.getSubList(), SysDictDataDto::getValue, Function.identity());
                    increaseValues.forEach(item -> addDataList.add(commonDataMap.get(item)));
                }
                if (StrUtil.equals(DictConstants.DicDataType.READ.getCode(), type.getDataType()) || StrUtil.equals(DictConstants.DicDataType.SUBTRACT.getCode(), type.getDataType())) {
                    Map<String, Long> commonDataMap = MapUtil.buildListToMap(enterpriseType.getSubList(), SysDictDataDto::getValue, SysDictDataDto::getId);
                    Set<String> subtractValues = new HashSet<>(enterpriseValues);
                    subtractValues.removeAll(commonValues);
                    subtractValues.forEach(item -> delIdList.add(commonDataMap.get(item)));
                }
            }
        });
        if (CollUtil.isNotEmpty(addTypeList)) {
            addTypeList.forEach(BasisEntity::initId);
            baseManager.insertBatch(addTypeList);
        }
        if (CollUtil.isNotEmpty(addDataList)) {
            addDataList.forEach(BasisEntity::initId);
            dictDataService.insertBatch(addDataList);
        }
        if (CollUtil.isNotEmpty(delIdList)) {
            dictDataService.deleteByIds(delIdList);
        }
        return Boolean.TRUE;
    }

    /**
     * 校验字典编码是否唯一
     *
     * @param Id       字典类型Id
     * @param dictCode 字典类型编码
     * @return 结果|true/false 唯一/不唯一
     */
    @Override
    @TenantIgnore
    public boolean checkDictCodeUnique(Long Id, String dictCode) {
        return ObjectUtil.isNotNull(baseManager.checkDictCodeUnique(ObjectUtil.isNull(Id) ? BaseConstants.NONE_ID : Id, dictCode));
    }

    /**
     * 单条操作 - 开始处理
     *
     * @param operate 服务层 - 操作类型
     * @param newDto  新数据对象（删除时不存在）
     * @param id      Id集合（非删除时不存在）
     */
    @Override
    protected SysDictTypeDto startHandle(OperateConstants.ServiceType operate, SysDictTypeDto newDto, Serializable id) {
        SysDictTypeDto originDto = SecurityContextHolder.setTenantIgnoreFun(() -> {
            SysDictTypeDto info = super.startHandle(operate, newDto, id);
            return subCorrelates(info, SysDictTypeCorrelate.EN_INFO_SELECT);
        });
        switch (operate) {
            case ADD -> {
                if (StrUtil.equals(DictConstants.DicCacheType.TENANT.getCode(), newDto.getCacheType()) || StrUtil.equals(DictConstants.DicCacheType.OVERALL.getCode(), newDto.getCacheType())) {
                    newDto.setTenantId(TenantConstants.COMMON_TENANT_ID);
                }
                if (ObjectUtil.notEqual(newDto.getTenantId(), SecurityUtils.getEnterpriseId())) {
                    if (SecurityUserUtils.isAdminTenant()) {
                        SecurityContextHolder.setEnterpriseId(newDto.getTenantId().toString());
                    } else {
                        throw new ServiceException("新增字典失败，无权限！");
                    }
                }
            }
            case EDIT, EDIT_STATUS -> {
                if (ObjectUtil.notEqual(originDto.getTenantId(), SecurityUtils.getEnterpriseId())) {
                    if (SecurityUserUtils.isAdminTenant()) {
                        SecurityContextHolder.setEnterpriseId(originDto.getTenantId().toString());
                    } else {
                        throw new ServiceException("修改字典失败，无权限！");
                    }
                }
            }
            case DELETE -> {
                if (SecurityUserUtils.isAdminTenant()) {
                    SecurityContextHolder.setTenantIgnore();
                }
            }
        }
        return originDto;
    }

    /**
     * 单条操作 - 结束处理
     *
     * @param operate   服务层 - 操作类型
     * @param row       操作数据条数
     * @param originDto 源数据对象（新增时不存在）
     * @param newDto    新数据对象（删除时不存在）
     */
    @Override
    protected void endHandle(OperateConstants.ServiceType operate, int row, SysDictTypeDto originDto, SysDictTypeDto newDto) {
        switch (operate) {
            case DELETE -> {
                if (SecurityUserUtils.isAdminTenant()) {
                    SecurityContextHolder.clearTenantIgnore();
                }
            }
            case ADD, EDIT, EDIT_STATUS -> SecurityContextHolder.rollLastEnterpriseId();
        }
        super.endHandle(operate, row, originDto, newDto);
    }

    /**
     * 批量操作 - 开始处理
     *
     * @param operate 服务层 - 操作类型
     * @param newList 新数据对象集合（删除时不存在）
     * @param idList  Id集合（非删除时不存在）
     */
    @Override
    protected List<SysDictTypeDto> startBatchHandle(OperateConstants.ServiceType operate, Collection<SysDictTypeDto> newList, Collection<? extends Serializable> idList) {
        List<SysDictTypeDto> originList = super.startBatchHandle(operate, newList, idList);
        if (operate == OperateConstants.ServiceType.BATCH_DELETE) {
            if (SecurityUserUtils.isAdminTenant()) {
                SecurityContextHolder.setTenantIgnore();
            }
        }
        return originList;
    }

    /**
     * 批量操作 - 结束处理
     *
     * @param operate    服务层 - 操作类型
     * @param rows       操作数据条数
     * @param originList 源数据对象集合（新增时不存在）
     * @param newList    新数据对象集合（删除时不存在）
     */
    @Override
    protected void endBatchHandle(OperateConstants.ServiceType operate, int rows, Collection<SysDictTypeDto> originList, Collection<SysDictTypeDto> newList) {
        if (operate == OperateConstants.ServiceType.BATCH_DELETE) {
            if (SecurityUserUtils.isAdminTenant()) {
                SecurityContextHolder.clearTenantIgnore();
            }
        }
        super.endBatchHandle(operate, rows, originList, newList);
    }

    /**
     * 清空缓存数据
     */
    @Override
    public void clearCache() {
        Collection<String> keys = redisService.keys(ConfigConstants.CacheKey.DICT_KEY.getCacheName(StrUtil.ASTERISK));
        if (CollUtil.isNotEmpty(keys)) {
            redisService.deleteObject(keys);
        }
    }

    /**
     * 缓存更新
     *
     * @param operate          服务层 - 操作类型
     * @param cacheOperateType 缓存操作类型
     * @param dto              数据对象
     * @param dtoList          数据对象集合
     * @param cacheKey         缓存编码
     * @param isTenant         租户级缓存
     * @param cacheKeyFun      缓存键定义方法
     * @param cacheValueFun    缓存值定义方法
     */
    @Override
    public void refreshCache(OperateConstants.ServiceType operate, RedisConstants.OperateType cacheOperateType, SysDictTypeDto dto, Collection<SysDictTypeDto> dtoList,
                             String cacheKey, Boolean isTenant, Function<? super SysDictTypeDto, String> cacheKeyFun, Function<? super SysDictTypeDto, Object> cacheValueFun) {
        // 默认缓存管理方法
        super.refreshCache(operate, cacheOperateType, dto, dtoList, cacheKey, isTenant, SysDictTypeDto::getCode, SysDictTypeDto::getSubList);
        // 路由缓存管理方法
        if (SecurityUtils.isCommonTenant()) {
            ConfigConstants.CacheType routeCacheKey = ConfigConstants.CacheType.ROUTE_DICT_KEY;
            super.refreshCache(operate, cacheOperateType, dto, dtoList, routeCacheKey.getCode(), routeCacheKey.getIsTenant(), SysDictTypeDto::getCode, Function.identity());
        }
    }
}
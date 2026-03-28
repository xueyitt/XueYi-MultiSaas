package com.xueyi.common.core.utils.data;

import com.xueyi.common.core.utils.core.CollUtil;
import com.xueyi.common.core.web.entity.base.BaseEntity;

import java.util.Collection;
import java.util.Optional;

/**
 * 数据处理工具类
 *
 * @author xueyi
 */
public class DataUtil {

    /**
     * 清空数据操作信息
     *
     * @param dataInfo 数据对象
     */
    public static <T extends BaseEntity> void clearOperateInfo(T dataInfo) {
        Optional.ofNullable(dataInfo)
                .ifPresent(info -> {
                    info.setCreateBy(null);
                    info.setCreateName(null);
                    info.setCreateTime(null);
                    info.setUpdateBy(null);
                    info.setUpdateName(null);
                    info.setUpdateTime(null);
                });
    }

    /**
     * 批量清空数据操作信息
     *
     * @param dataList 数据对象集合
     */
    public static <T extends BaseEntity, Coll extends Collection<T>> void clearOperateInfo(Coll dataList) {
        Optional.ofNullable(dataList)
                .filter(CollUtil::isNotEmpty)
                .ifPresent(list -> list.forEach(DataUtil::clearOperateInfo));
    }
}

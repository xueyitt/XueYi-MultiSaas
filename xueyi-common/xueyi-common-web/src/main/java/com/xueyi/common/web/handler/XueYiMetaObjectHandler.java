package com.xueyi.common.web.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.xueyi.common.core.constant.basic.EntityConstants;
import com.xueyi.common.core.utils.core.ObjectUtil;
import com.xueyi.common.security.utils.SecurityUtils;
import org.apache.ibatis.reflection.MetaObject;

import java.util.function.Supplier;

/**
 * 自动填充处理器
 *
 * @author xueyi
 */
public class XueYiMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        fillFieldIfEmpty(metaObject, EntityConstants.CREATE_BY, SecurityUtils::getUserId, Long.class);
        fillFieldIfEmpty(metaObject, EntityConstants.CREATE_NAME, SecurityUtils::getNickName, String.class);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        fillField(metaObject, EntityConstants.UPDATE_BY, SecurityUtils::getUserId, Long.class);
        fillField(metaObject, EntityConstants.UPDATE_NAME, SecurityUtils::getNickName, String.class);
    }

    /**
     * 填充字段值
     *
     * @param metaObject    MetaObject 对象
     * @param fieldName     字段名称
     * @param valueSupplier 值提供函数
     * @param fieldType     字段类型
     * @param <T>           字段类型泛型
     */
    private <T> void fillField(MetaObject metaObject, String fieldName, Supplier<T> valueSupplier, Class<T> fieldType) {
        if (metaObject.hasSetter(fieldName)) {
            this.strictInsertFill(metaObject, fieldName, valueSupplier, fieldType);
        }
    }

    /**
     * 填充字段值（仅在字段值为 null 时填充）
     *
     * @param metaObject    MetaObject 对象
     * @param fieldName     字段名称
     * @param valueSupplier 值提供函数
     * @param fieldType     字段类型
     * @param <T>           字段类型泛型
     */
    private <T> void fillFieldIfEmpty(MetaObject metaObject, String fieldName, Supplier<T> valueSupplier, Class<T> fieldType) {
        if (metaObject.hasSetter(fieldName)) {
            ObjectUtil.setObjIfNull(metaObject.getValue(fieldName), () ->
                    this.strictInsertFill(metaObject, fieldName, valueSupplier, fieldType)
            );
        }
    }
}
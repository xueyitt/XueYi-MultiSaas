package com.xueyi.common.core.web.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.xueyi.common.core.utils.perms.PermissionUtil;
import lombok.SneakyThrows;

/**
 * 租户标识序列化器
 *
 * @author xueyi
 */
public class EnterpriseValueSerializer<T> extends JsonSerializer<T> {

    /**
     * 数据值序列化
     * 内部请求or租管租户允许返回
     *
     * @param value    数据值
     * @param gen      序列化器
     * @param provider 序列化器提供者
     */
    @Override
    @SneakyThrows
    public void serialize(T value, JsonGenerator gen, SerializerProvider provider) {
        gen.writeObject(PermissionUtil.serializeByPermission(value));
    }
}
package com.xueyi.common.web.method;

import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.xueyi.common.web.enums.SqlMethod;
import org.apache.ibatis.mapping.MappedStatement;

/**
 * 批量插入忽略异常 方法体
 *
 * @author xueyi
 */
public class InsertBatchIgnoreMethod extends InsertBatchMethod {

    public InsertBatchIgnoreMethod() {
        super(SqlMethod.INSERT_BATCH_IGNORE.getMethod());
    }

    @Override
    public MappedStatement injectMappedStatement(Class<?> mapperClass, Class<?> modelClass, TableInfo tableInfo) {
        return insertBatchWithSqlMethod(mapperClass, modelClass, tableInfo, SqlMethod.INSERT_BATCH_IGNORE);
    }
}
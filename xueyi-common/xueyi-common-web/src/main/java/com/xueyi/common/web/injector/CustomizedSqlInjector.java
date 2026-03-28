package com.xueyi.common.web.injector;

import com.baomidou.mybatisplus.core.injector.AbstractMethod;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.github.yulichang.injector.MPJSqlInjector;
import com.xueyi.common.web.method.InsertBatchIgnoreMethod;
import com.xueyi.common.web.method.InsertBatchMethod;
import com.xueyi.common.web.method.UpdateBatchMethod;
import org.apache.ibatis.session.Configuration;

import java.util.List;

/**
 * sql注入器
 *
 * @author xueyi
 */
public class CustomizedSqlInjector extends MPJSqlInjector {

    @Override
    public List<AbstractMethod> getMethodList(Configuration configuration, Class<?> mapperClass, TableInfo tableInfo) {
        List<AbstractMethod> methodList = super.getMethodList(configuration, mapperClass, tableInfo);
        methodList.add(new InsertBatchMethod());
        methodList.add(new InsertBatchIgnoreMethod());
        methodList.add(new UpdateBatchMethod());
        return methodList;
    }
}

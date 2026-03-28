package com.xueyi.common.core.web.tenant.model;

import com.xueyi.common.core.web.model.SysEnterprise;

/**
 * 企业模型接口
 *
 * @author xueyi
 */
public interface IEnterpriseModel {

    /**
     * 获取企业Id
     *
     * @return 企业Id
     */
    Long getEnterpriseId();

    /**
     * 设置企业Id
     *
     * @param enterpriseId 企业Id
     */
    void setEnterpriseId(Long enterpriseId);

    /**
     * 获取企业Id列表
     *
     * @return 企业Id列表
     */
    Long[] getEnterpriseIds();

    /**
     * 获取企业信息
     *
     * @return 企业信息对象
     */
    SysEnterprise getEnterpriseInfo();

    /**
     * 设置企业信息
     *
     * @param enterpriseInfo 企业信息对象
     */
    void setEnterpriseInfo(SysEnterprise enterpriseInfo);
}

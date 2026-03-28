package com.xueyi.common.core.web.tenant.common;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.xueyi.common.core.web.entity.common.CBasisEntity;
import com.xueyi.common.core.web.model.SysEnterprise;
import com.xueyi.common.core.web.serializer.EnterpriseValueSerializer;
import com.xueyi.common.core.web.tenant.model.IEnterpriseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * Basis 租户混合基类
 *
 * @author xueyi
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TCBasisEntity extends CBasisEntity implements IEnterpriseModel {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 租户Id */
    @JsonSerialize(using = EnterpriseValueSerializer.class)
    @TableField(value = "tenant_id", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    protected Long enterpriseId;

    /** 企业信息 */
    @TableField(exist = false)
    @JsonSerialize(using = EnterpriseValueSerializer.class)
    protected SysEnterprise enterpriseInfo;

    /** 租户Id */
    @TableField(exist = false)
    protected Long[] enterpriseIds;

}

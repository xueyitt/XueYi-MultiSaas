package com.xueyi.common.core.web.tenant.base;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.xueyi.common.core.web.entity.base.TreeEntity;
import com.xueyi.common.core.web.model.SysEnterprise;
import com.xueyi.common.core.web.serializer.EnterpriseValueSerializer;
import com.xueyi.common.core.web.tenant.model.IEnterpriseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * Tree 租户基类
 *
 * @param <D> Dto
 * @author xueyi
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TTreeEntity<D> extends TreeEntity<D> implements IEnterpriseModel {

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

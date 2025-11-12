package com.xueyi.system.authority.service;

import com.xueyi.common.web.entity.service.ITreeService;
import com.xueyi.system.api.authority.domain.dto.SysMenuDto;
import com.xueyi.system.api.authority.domain.query.SysMenuQuery;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 系统服务|权限模块|菜单管理 服务层
 *
 * @author xueyi
 */
public interface ISysMenuService extends ITreeService<SysMenuQuery, SysMenuDto> {

    /**
     * 根据Id查询菜单信息
     *
     * @param id Id
     * @return 菜单数据对象
     */
    SysMenuDto selectInfoById(Serializable id);

    /**
     * 根据模块Id查询菜单路由
     *
     * @param moduleId 模块Id
     * @param version  菜单版本号
     * @param menuIds  菜单Ids
     * @return 菜单列表
     */
    List<SysMenuDto> getRoutes(Long moduleId, String version, Collection<Long> menuIds);


    /**
     * 获取企业有权限且状态正常的菜单
     *
     * @param authGroupIds 企业权限组Id集合
     * @param roleIds      角色Id集合
     * @param isLessor     租户标识
     * @param userType     用户标识
     * @return 菜单对象集合
     */
    List<SysMenuDto> selectEnterpriseList(Set<Long> authGroupIds, Set<Long> roleIds, String isLessor, String userType);

    /**
     * 查询当前登录用户可见的指定版本号菜单列表
     *
     * @param version 菜单版本号
     * @return 菜单对象集合
     */
    List<SysMenuDto> selectListToCurrentLoginUser(String version);
}

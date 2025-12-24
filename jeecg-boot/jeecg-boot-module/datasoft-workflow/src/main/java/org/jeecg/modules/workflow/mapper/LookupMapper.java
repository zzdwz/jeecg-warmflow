package org.jeecg.modules.workflow.mapper;

import org.jeecg.modules.system.entity.SysUser;

import java.util.List;

public interface LookupMapper {
    /**
     * 根据角色编码查询用户列表
     * @param roleCode
     * @return
     */
    List<SysUser> getUserListByRoleCode(String roleCode);

    /**
     * 根据部门编码查询用户列表
     * @param orgCode
     * @return
     */
    List<SysUser> getUserListByOrgCode(String orgCode);
}

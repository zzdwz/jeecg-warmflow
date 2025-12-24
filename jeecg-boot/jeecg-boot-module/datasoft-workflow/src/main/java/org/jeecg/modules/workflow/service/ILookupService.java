package org.jeecg.modules.workflow.service;

import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.entity.SysUser;

import java.util.List;

/**
 * 工作流模块的组织信息查询服务
 * 将对 Jeecg 源码的增强方法（按编码/用户名批量查询）解耦到工作流模块
 */
public interface ILookupService {

    /**
     * 根据角色编码批量查询角色
     * @param roleCodes 逗号分隔的角色编码
     * @return 角色列表
     */
    List<SysRole> listRolesByCodes(String roleCodes);

    /**
     * 根据部门编码批量查询部门
     * @param orgCodes 逗号分隔的部门编码
     * @return 部门列表
     */
    List<SysDepart> listDepartsByOrgCodes(String orgCodes);

    /**
     * 根据用户名批量查询用户
     * @param usernames 逗号分隔的用户名
     * @return 用户列表
     */
    List<SysUser> listUsersByUsernames(String usernames);

    /**
     * 根据用户名获取用户真实姓名
     * @param username 用户名
     * @return 用户真实姓名
     */
    String getRealNameByUserName(String username);

    /**
     * 根据部门编码获取部门名称
     * @param orgNo 部门编码
     * @return 部门名称
     */
    String getDeptNameByOrgNo(String orgNo);

    /**
     * 根据角色编码获取角色名称
     * @param roleCode 角色编码
     * @return 角色名称
     */
    String getRoleNameByRoleCode(String roleCode);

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


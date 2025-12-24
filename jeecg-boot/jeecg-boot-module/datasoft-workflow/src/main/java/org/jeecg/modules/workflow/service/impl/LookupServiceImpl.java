package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.mapper.SysDepartMapper;
import org.jeecg.modules.system.mapper.SysRoleMapper;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.common.enums.TaskAssigneeEnum;
import org.jeecg.modules.workflow.constant.CacheConstant;
import org.jeecg.modules.workflow.mapper.LookupMapper;
import org.jeecg.modules.workflow.service.ILookupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@ConditionalOnEnable
@Service
public class LookupServiceImpl implements ILookupService {

    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private SysDepartMapper sysDepartMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private LookupMapper lookupMapper;

    @Override
    public List<SysRole> listRolesByCodes(String roleCodes) {
        if (StrUtil.isBlank(roleCodes)) {
            return Collections.emptyList();
        }
        List<String> codes = Arrays.stream(roleCodes.split(SymbolConstant.COMMA))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (codes.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SysRole> query = new LambdaQueryWrapper<>();
        query.in(SysRole::getRoleCode, codes);
        return sysRoleMapper.selectList(query);
    }

    @Override
    public List<SysDepart> listDepartsByOrgCodes(String orgCodes) {
        if (StrUtil.isBlank(orgCodes)) {
            return Collections.emptyList();
        }
        List<String> codes = Arrays.stream(orgCodes.split(SymbolConstant.COMMA))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (codes.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
        query.in(SysDepart::getOrgCode, codes);
        return sysDepartMapper.selectList(query);
    }

    @Override
    public List<SysUser> listUsersByUsernames(String usernames) {
        if (StrUtil.isBlank(usernames)) {
            return Collections.emptyList();
        }
        List<String> names = Arrays.stream(usernames.split(SymbolConstant.COMMA))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (names.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<SysUser> query = new LambdaQueryWrapper<>();
        query.in(SysUser::getUsername, names);
        return sysUserMapper.selectList(query);
    }

    @Override
    @Cacheable(value = CacheConstant.CACHE_KEY_USER_NAME,key = "#username", unless = "#result == null ")
    public String getRealNameByUserName(String username) {
        if (StrUtil.isBlank(username)) {
            return null;
        }
        SysUser sysUser = sysUserMapper.getUserByName(username);
        if (sysUser == null) {
            return null;
        }
        return StrUtil.isNotBlank(sysUser.getRealname()) ? sysUser.getRealname() : null;
    }

    @Override
    @Cacheable(value = CacheConstant.CACHE_KEY_ORG_NO,key = "#orgNo", unless = "#result == null ")
    public String getDeptNameByOrgNo(String orgNo) {
        if (StrUtil.isBlank(orgNo)) {
            return null;
        }
        LambdaQueryWrapper<SysDepart> query = new LambdaQueryWrapper<>();
        query.eq(SysDepart::getOrgCode, orgNo);
        SysDepart sysDepart = sysDepartMapper.selectOne(query);
        if (sysDepart == null) {
            return null;
        }
        return StrUtil.isNotBlank(sysDepart.getDepartName()) ? TaskAssigneeEnum.DEPT.getCode() + sysDepart.getDepartName() : null;
    }

    @Override
    @Cacheable(value = CacheConstant.CACHE_KEY_ROLE_CODE,key = "#roleCode", unless = "#result == null ")
    public String getRoleNameByRoleCode(String roleCode) {
        if (StrUtil.isBlank(roleCode)) {
            return null;
        }
        LambdaQueryWrapper<SysRole> query = new LambdaQueryWrapper<>();
        query.eq(SysRole::getRoleCode, roleCode);
        SysRole sysRole = sysRoleMapper.selectOne(query);
        if (sysRole == null) {
            return null;
        }
        return StrUtil.isNotBlank(sysRole.getRoleName()) ? TaskAssigneeEnum.ROLE.getCode() + sysRole.getRoleName() : null;
    }

    @Override
    public List<SysUser> getUserListByRoleCode(String roleCode) {
        return lookupMapper.getUserListByRoleCode(roleCode);
    }

    @Override
    public List<SysUser> getUserListByOrgCode(String orgCode) {
        return lookupMapper.getUserListByOrgCode(orgCode);
    }
}


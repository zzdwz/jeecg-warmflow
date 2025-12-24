package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.dromara.warm.flow.ui.dto.HandlerFunDto;
import org.dromara.warm.flow.ui.dto.HandlerQuery;
import org.dromara.warm.flow.ui.dto.TreeFunDto;
import org.dromara.warm.flow.ui.service.HandlerSelectService;
import org.dromara.warm.flow.ui.vo.HandlerFeedBackVo;
import org.dromara.warm.flow.ui.vo.HandlerSelectVo;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.entity.SysRole;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.service.ISysDepartService;
import org.jeecg.modules.system.service.ISysRoleService;
import org.jeecg.modules.system.service.ISysUserService;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.common.enums.TaskAssigneeEnum;
import org.jeecg.modules.workflow.service.IFlwTaskAssigneeService;
import org.jeecg.modules.workflow.service.ILookupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 流程设计器-办理人权限选择接口实现
 *
 * 按照 Warm-Flow 示例，结合 JeecgBoot 3.8 的系统用户、角色、部门数据结构实现。
 * 
 * @author wz
 */
@ConditionalOnEnable
@Slf4j
@Service
public class FlwTaskAssigneeServiceImpl implements IFlwTaskAssigneeService, HandlerSelectService {

    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysRoleService sysRoleService;
    @Autowired
    private ISysDepartService sysDepartService;
    @Autowired
    private ILookupService lookupService;

    @Override
    public List<String> getHandlerType() {
        // 返回 Warm-Flow UI 需要的页签名称（与枚举描述保持一致）
        return TaskAssigneeEnum.getAssigneeTypeList();
    }

    @Override
    public HandlerSelectVo getHandlerSelect(HandlerQuery query) {
        if (query == null || StrUtil.isBlank(query.getHandlerType())) {
            return new HandlerSelectVo();
        }
        TaskAssigneeEnum type = TaskAssigneeEnum.fromDesc(query.getHandlerType());
        switch (type) {
            case ROLE:
                return getRole(query);
            case DEPT:
                return getDept(query);
            case USER:
                return getUser(query);
            default:
                // 其他类型（如 SpEL）由前端或其他逻辑处理，此处返回空结构
                return new HandlerSelectVo();
        }
    }

    /**
     * 获取角色列表
     */
    private HandlerSelectVo getRole(HandlerQuery query) {
        int pageNum = Objects.requireNonNullElse(query.getPageNum(), 1);
        int pageSize = Objects.requireNonNullElse(query.getPageSize(), 10);

        Page<SysRole> page = new Page<>(pageNum, pageSize);
        QueryWrapper<SysRole> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(query.getHandlerCode())) {
            wrapper.lambda().like(SysRole::getRoleCode, query.getHandlerCode());
        }
        if (StrUtil.isNotBlank(query.getHandlerName())) {
            wrapper.lambda().like(SysRole::getRoleName, query.getHandlerName());
        }

        IPage<SysRole> rolePage = sysRoleService.page(page, wrapper);
        List<SysRole> roleList = rolePage.getRecords();
        long total = rolePage.getTotal();

        HandlerFunDto<SysRole> handlerFunDto = new HandlerFunDto<>(roleList, total)
                .setStorageId(role -> TaskAssigneeEnum.ROLE.getCode() + role.getRoleCode())
                .setHandlerCode(SysRole::getRoleCode)
                .setHandlerName(SysRole::getRoleName)
                .setCreateTime(role -> DateUtils.formatDate(role.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));

        return getHandlerSelectVo(handlerFunDto);
    }

    /**
     * 获取部门列表
     */
    private HandlerSelectVo getDept(HandlerQuery query) {
        int pageNum = Objects.requireNonNullElse(query.getPageNum(), 1);
        int pageSize = Objects.requireNonNullElse(query.getPageSize(), 10);

        Page<SysDepart> page = new Page<>(pageNum, pageSize);
        QueryWrapper<SysDepart> wrapper = new QueryWrapper<>();
        if (StrUtil.isNotBlank(query.getHandlerName())) {
            wrapper.lambda().like(SysDepart::getDepartName, query.getHandlerName());
        }
        if (StrUtil.isNotBlank(query.getGroupId())) {
            // 选中左侧部门树节点时：展示本级及所有下级部门
            String currentDepId = query.getGroupId();
            List<String> subDepIds = sysDepartService.getSubDepIdsByDepId(currentDepId);
            if (subDepIds == null || subDepIds.isEmpty()) {
                subDepIds = Collections.singletonList(currentDepId);
            } else if (!subDepIds.contains(currentDepId)) {
                // 防御性：确保包含当前部门
                subDepIds.add(currentDepId);
            }
            wrapper.lambda().in(SysDepart::getId, subDepIds);
        }

        IPage<SysDepart> departPage = sysDepartService.page(page, wrapper);
        List<SysDepart> deptList = departPage.getRecords();
        long total = departPage.getTotal();

        HandlerFunDto<SysDepart> handlerFunDto = new HandlerFunDto<>(deptList, total)
                .setStorageId(dept -> TaskAssigneeEnum.DEPT.getCode() + dept.getOrgCode())
                .setHandlerCode(SysDepart::getOrgCode)
                .setHandlerName(SysDepart::getDepartName)
                .setCreateTime(dept -> DateUtils.formatDate(dept.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));

        // 左侧树：返回全部部门构成的树形结构
        List<SysDepart> allDeparts = sysDepartService.list();
        TreeFunDto<SysDepart> treeFunDto = new TreeFunDto<>(allDeparts)
                .setId(SysDepart::getId)
                .setName(SysDepart::getDepartName)
                .setParentId(SysDepart::getParentId);

        return getHandlerSelectVo(handlerFunDto, treeFunDto);
    }

    /**
     * 获取用户列表，并构建左侧部门树结构
     */
    private HandlerSelectVo getUser(HandlerQuery query) {
        int pageNum = Objects.requireNonNullElse(query.getPageNum(), 1);
        int pageSize = Objects.requireNonNullElse(query.getPageSize(), 10);

        Page<SysUser> page = new Page<>(pageNum, pageSize);
        IPage<SysUser> userPage;

        // 如果选择了左侧部门树节点，则按部门查询用户；否则按条件查询全部用户
        if (StrUtil.isNotBlank(query.getGroupId())) {
            String username = query.getHandlerCode();
            String departId = query.getGroupId();
            // 查询当前部门及其所有下级部门的ID集合
            List<String> departIds = sysDepartService.getSubDepIdsByDepId(departId);
            if (departIds == null || departIds.isEmpty()) {
                departIds = Collections.singletonList(departId);
            } else if (!departIds.contains(departId)) {
                // 防御性：确保包含当前部门
                departIds.add(departId);
            }
            userPage = sysUserService.getUserByDepIds(page, departIds, username);
        } else {
            QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
            if (StrUtil.isNotBlank(query.getHandlerCode())) {
                wrapper.lambda().like(SysUser::getUsername, query.getHandlerCode());
            }
            if (StrUtil.isNotBlank(query.getHandlerName())) {
                wrapper.lambda().like(SysUser::getRealname, query.getHandlerName());
            }
            // 创建时间范围过滤（支持开始和结束时间分别传入或同时传入）
            if (StrUtil.isNotBlank(query.getBeginTime())
                    && StrUtil.isNotBlank(query.getEndTime())) {
                wrapper.lambda().between(SysUser::getCreateTime,
                        query.getBeginTime(),
                        query.getEndTime());
            }

            userPage = sysUserService.page(page, wrapper);
        }

        List<SysUser> userList = userPage.getRecords();
        long total = userPage.getTotal();

        // 获取用户所属部门名称映射，用于 groupName 展示
        Map<String, String> depNameMap;
        if (userList.isEmpty()) {
            depNameMap = Collections.emptyMap();
        } else {
            List<String> userIds = userList.stream().map(SysUser::getId).collect(Collectors.toList());
            depNameMap = sysUserService.getDepNamesByUserIds(userIds);
        }

        HandlerFunDto<SysUser> handlerFunDto = new HandlerFunDto<>(userList, total)
                .setStorageId(SysUser::getUsername)
                .setHandlerCode(SysUser::getUsername)
                .setHandlerName(SysUser::getRealname)
                .setCreateTime(user -> DateUtils.formatDate(user.getCreateTime(), "yyyy-MM-dd HH:mm:ss"))
                .setGroupName(user -> depNameMap.getOrDefault(user.getId(), ""));

        // 构建左侧部门树结构
        List<SysDepart> allDeparts = sysDepartService.list();
        TreeFunDto<SysDepart> treeFunDto = new TreeFunDto<>(allDeparts)
                .setId(SysDepart::getId)
                .setName(SysDepart::getDepartName)
                .setParentId(SysDepart::getParentId);

        return getHandlerSelectVo(handlerFunDto, treeFunDto);
    }

    /**
     * 办理人权限名称回显：通过入库主键集合 storageIds，按原顺序回显名称。
     * 覆盖默认实现，直接分组查询角色、部门、用户，性能更优。
     */
    @Override
    public List<HandlerFeedBackVo> handlerFeedback(List<String> storageIds) {
        List<HandlerFeedBackVo> handlerFeedBackVos = new java.util.ArrayList<>();
        if (CollUtil.isEmpty(storageIds)) {
            return handlerFeedBackVos;
        }


        List<String> roleIdList = new java.util.ArrayList<>();
        List<String> deptIdList = new java.util.ArrayList<>();
        List<String> userIdList = new java.util.ArrayList<>();

        for (String storageId : storageIds) {
            if (StrUtil.startWith(storageId, TaskAssigneeEnum.ROLE.getCode())) {
                roleIdList.add(StrUtil.replace(storageId, TaskAssigneeEnum.ROLE.getCode(), ""));
            } else if (StrUtil.startWith(storageId, TaskAssigneeEnum.DEPT.getCode())) {
                deptIdList.add(StrUtil.replace(storageId, TaskAssigneeEnum.DEPT.getCode(), ""));
            } else {
                // 其他情况视为用户ID（无前缀）
                userIdList.add(storageId);
            }
        }

        Map<String, String> authMap = new java.util.HashMap<>();
        // 角色名称：键为 "role:{roleCode}"
        if (CollUtil.isNotEmpty(roleIdList)) {
            List<SysRole> roleList = lookupService.listRolesByCodes(StrUtil.join(SymbolConstant.COMMA, roleIdList));
            authMap.putAll(roleList.stream().collect(Collectors.toMap(
                    role -> TaskAssigneeEnum.ROLE.getCode() + role.getRoleCode(),
                    SysRole::getRoleName)));
        }

        // 部门名称：键为 "dept:{orgCode}"
        if (CollUtil.isNotEmpty(deptIdList)) {
            List<SysDepart> deptList = lookupService.listDepartsByOrgCodes(StrUtil.join(SymbolConstant.COMMA, deptIdList));
            authMap.putAll(deptList.stream().collect(Collectors.toMap(
                    dept -> TaskAssigneeEnum.DEPT.getCode() + dept.getOrgCode(),
                    SysDepart::getDepartName)));
        }

        // 用户名称：键为 "{id}"
        if (CollUtil.isNotEmpty(userIdList)) {
            List<SysUser> userList = lookupService.listUsersByUsernames(StrUtil.join(SymbolConstant.COMMA, userIdList));
            authMap.putAll(userList.stream().collect(Collectors.toMap(
                    user -> String.valueOf(user.getUsername()),
                    SysUser::getRealname)));
        }

        // 按原顺序回显
        for (String storageId : storageIds) {
            handlerFeedBackVos.add(new HandlerFeedBackVo(storageId,
                    MapUtil.isEmpty(authMap) ? "" : authMap.get(storageId)));
        }

        return handlerFeedBackVos;
    }

}

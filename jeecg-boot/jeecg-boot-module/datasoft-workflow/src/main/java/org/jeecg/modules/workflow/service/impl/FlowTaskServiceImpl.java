package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.dromara.warm.flow.core.entity.Instance;
import org.dromara.warm.flow.core.entity.Task;
import org.dromara.warm.flow.core.service.DefService;
import org.dromara.warm.flow.core.service.InsService;
import org.dromara.warm.flow.core.service.TaskService;
import org.dromara.warm.flow.core.utils.StreamUtils;
import org.dromara.warm.flow.orm.entity.FlowHisTask;
import org.dromara.warm.flow.orm.entity.FlowNode;
import org.dromara.warm.flow.orm.entity.FlowTask;
import org.dromara.warm.flow.orm.entity.FlowUser;
import org.dromara.warm.flow.orm.mapper.FlowHisTaskMapper;
import org.dromara.warm.flow.orm.mapper.FlowNodeMapper;
import org.dromara.warm.flow.orm.mapper.FlowUserMapper;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.common.enums.TaskAssigneeEnum;
import org.jeecg.modules.workflow.domain.bo.FlowTaskBo;
import org.jeecg.modules.workflow.domain.vo.FlowCopyVo;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;
import org.jeecg.modules.workflow.domain.vo.NodeExtVo;
import org.jeecg.modules.workflow.handle.WarmFlowPermissionHandler;
import org.jeecg.modules.workflow.mapper.FlwTaskMapper;
import org.jeecg.modules.workflow.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务 服务层实现
 *
 * @author wz
 */
@ConditionalOnEnable
@Slf4j
@Service
public class FlowTaskServiceImpl implements IFlowTaskService {

        @Autowired
        private InsService insService;

        @Autowired
        private TaskService taskService;

        @Autowired
        private DefService defService;

        @Autowired
        private IFlwNodeExtService flwNodeExtService;

        @Autowired
        private FlwTaskMapper flwTaskMapper;

        @Autowired
        private FlowNodeMapper flowNodeMapper;

        @Autowired
        private WarmFlowPermissionHandler warmFlowPermissionHandler;

        @Autowired
        private ILookupService lookupService;

        @Autowired
        private FlowHisTaskMapper flowHisTaskMapper;

        @Autowired
        private FlowUserMapper flowUserMapper;

        @Autowired
        private IFlowApproveService flowApproveService;

        @Autowired
        private IFlowVariablesService flowVariablesService;


        @Override
        public IPage<FlowTaskVo> myTodo(FlowTaskBo flowTask, Integer pageNo, Integer pageSize) {
                LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                Page<FlowTaskVo> page = new Page<>(pageNo, pageSize);
                QueryWrapper<FlowTaskBo> wrapper = new QueryWrapper<>();

                Optional.ofNullable(flowTask).ifPresent(ft -> {
                        Optional.ofNullable(ft.getFlowName()).filter(StrUtil::isNotBlank)
                                        .ifPresent(v -> wrapper.like("d.flow_name", v));
                        Optional.ofNullable(ft.getNodeName()).filter(StrUtil::isNotBlank)
                                        .ifPresent(v -> wrapper.like("t.node_name", v));
                        Optional.ofNullable(ft.getCategory()).filter(StrUtil::isNotBlank)
                                        .ifPresent(v -> wrapper.eq("d.category", v));
                        Optional.ofNullable(ft.getInstanceId()).ifPresent(v -> wrapper.eq("t.instance_id", v));
                        Optional.ofNullable(ft.getFlowCreateBy()).filter(StrUtil::isNotEmpty)
                                        .ifPresent(list -> wrapper.eq("i.create_by", list));
                        Optional.ofNullable(ft.getTaskCreateBy()).filter(StrUtil::isNotEmpty)
                                        .ifPresent(list -> wrapper.eq("t.create_by", list));
                });

                List<String> permissionList = Optional.ofNullable(warmFlowPermissionHandler.permissions())
                                .orElseGet(ArrayList::new)
                                .stream()
                                .filter(StrUtil::isNotBlank)
                                .collect(Collectors.toList());

                if (CollUtil.isNotEmpty(permissionList)) {
                        String inSql = permissionList.stream()
                                        .map(s -> "'" + s.replace("'", "''") + "'")
                                        .collect(Collectors.joining(","));
                        wrapper.apply(
                                        "exists (select 1 from flow_user u where u.del_flag='0' and u.type in ('1','2','3') and u.associated = t.id and u.processed_by in ("
                                                        + inSql + "))");
                }

                wrapper.eq("t.node_type", 1);
                wrapper.eq("t.del_flag", '0');

                IPage<FlowTaskVo> pageResult = flwTaskMapper.getListRunTask(page, wrapper);
                List<FlowTaskVo> records = pageResult.getRecords();
                if (CollUtil.isNotEmpty(records)) {
                        for (FlowTaskVo vo : records) {
                                String pb = vo.getProcessedBys();
                                if (StrUtil.isBlank(pb)) {
                                        continue;
                                }
                                List<String> names = Arrays.stream(pb.split(SymbolConstant.COMMA))
                                                .map(String::trim)
                                                .filter(StrUtil::isNotBlank)
                                                .map(s -> {
                                                        if (StrUtil.startWith(s, TaskAssigneeEnum.DEPT.getCode())) {
                                                                String orgNo = StrUtil.replace(s,
                                                                                TaskAssigneeEnum.DEPT.getCode(), "");
                                                                return lookupService.getDeptNameByOrgNo(orgNo);
                                                        } else if (StrUtil.startWith(s,
                                                                        TaskAssigneeEnum.ROLE.getCode())) {
                                                                String roleCode = StrUtil.replace(s,
                                                                                TaskAssigneeEnum.ROLE.getCode(), "");
                                                                return lookupService.getRoleNameByRoleCode(roleCode);
                                                        } else {
                                                                return lookupService.getRealNameByUserName(s);
                                                        }
                                                })
                                                .filter(StrUtil::isNotBlank)
                                                .collect(Collectors.toList());
                                if (CollUtil.isNotEmpty(names)) {
                                        vo.setProcessedBys(names.stream()
                                                        .collect(Collectors.joining(SymbolConstant.COMMA)));
                                }
                        }
                }
                return pageResult;
        }

        @Override
        public void pass(Long taskId, String message, java.util.Map<String, Object> variable) {
                // 设置会签通过率
                Map <String, Object> varObj = getCounterPassRate(taskId);
                if (CollUtil.isNotEmpty(varObj)) {
                        variable.putAll(varObj);
                };
                taskService.pass(taskId, message, variable);
        }

        /**
         * 这个退回的方法存在问题，如果退回到第一个节点，则办理人会丢失，这个方法需要修复
         * issues https://gitee.com/dromara/warm-flow/issues/IBLK73
         */
        @Override
        @Transactional(rollbackFor = Exception.class)
        public void reject(Long taskId, String message, Map<String, Object> variable) {

                Instance instance = taskService.reject(taskId, message, variable);

                // 修复退回到第一个节点时丢失办理人的问题
                this.handleRejectToFirstNode(instance.getId());
        }

        /**
         * 修复退回到第一个节点时丢失办理人的问题
         *
         * @param instanceId 流程实例ID
         */
        private void handleRejectToFirstNode(Long instanceId) {
                // 1. 找到流程定义的第一个任务节点 (通过历史记录中最早的 nodeType=1 的节点确定)
                LambdaQueryWrapper<FlowHisTask> firstNodeQuery = new LambdaQueryWrapper<>();
                firstNodeQuery.eq(FlowHisTask::getInstanceId, instanceId)
                                .eq(FlowHisTask::getNodeType, 1) // 1: 审批节点
                                .orderByAsc(FlowHisTask::getCreateTime)
                                .orderByAsc(FlowHisTask::getId)
                                .last("limit 1");
                FlowHisTask firstHisTask = flowHisTaskMapper.selectOne(firstNodeQuery);

                if (firstHisTask != null) {
                        String firstNodeCode = firstHisTask.getNodeCode();

                        // 2. 获取当前实例的活动任务 (退回后的任务)
                        List<Task> tasks = taskService.list(new FlowTask().setInstanceId(instanceId));
                        for (Task task : tasks) {
                                FlowTask flowTask = (FlowTask) task;

                                // 3. 判断当前任务是否是第一个节点
                                if (StrUtil.equals(flowTask.getNodeCode(), firstNodeCode)) {
                                        // 4. 查询该节点的最新历史记录 (获取最近一次的办理人)
                                        LambdaQueryWrapper<FlowHisTask> query = new LambdaQueryWrapper<>();
                                        query.eq(FlowHisTask::getInstanceId, instanceId)
                                                        .eq(FlowHisTask::getNodeCode, flowTask.getNodeCode())
                                                        .orderByDesc(FlowHisTask::getCreateTime)
                                                        .last("limit 1");

                                        FlowHisTask latestHisTask = flowHisTaskMapper.selectOne(query);
                                        if (latestHisTask != null && StrUtil.isNotBlank(latestHisTask.getApprover())) {
                                                // 5. 插入 flow_user 记录
                                                FlowUser flowUser = new FlowUser();
                                                flowUser.setAssociated(flowTask.getId());
                                                flowUser.setProcessedBy(latestHisTask.getApprover());
                                                flowUser.setType("1"); // 待办人
                                                flowUser.setCreateTime(new Date());
                                                flowUser.setDelFlag("0");
                                                flowUserMapper.insert(flowUser);
                                        }
                                }
                        }
                }
        }

        @Override
        public FlowTaskVo getTaskById(Long taskId) {
                FlowTaskVo flowTaskVo = flwTaskMapper.getFlowTaskById(taskId);
                if (ObjectUtil.isNull(flowTaskVo)) {
                        return null;
                }
                Instance instance = insService.getById(flowTaskVo.getInstanceId());

                FlowNode flowNode = this.getByNodeCode(flowTaskVo.getNodeCode(), instance.getDefinitionId());
                if (ObjectUtil.isNull(flowNode)) {
                        throw new NullPointerException("当前【" + flowTaskVo.getNodeCode() + "】节点编码不存在");
                }
                NodeExtVo nodeExtVo = flwNodeExtService.parseNodeExt(flowNode.getExt(), instance.getVariableMap());
                // 设置按钮权限
                if (CollUtil.isNotEmpty(nodeExtVo.getButtonPermissions())) {
                        flowTaskVo.setButtonList(nodeExtVo.getButtonPermissions());
                } else {
                        List<String> permissions = new ArrayList<>();
                        flowTaskVo.setPermissionList(permissions);
                }
                // 设置抄送
                if (CollUtil.isNotEmpty(nodeExtVo.getCopySettings())) {
                        List<FlowCopyVo> list = StreamUtils.toList(nodeExtVo.getCopySettings(), x -> new FlowCopyVo(x));
                        flowTaskVo.setCopyList(list);
                } else {
                        flowTaskVo.setCopyList(new ArrayList<>());
                }
                // 设置变量
                if (CollUtil.isNotEmpty(nodeExtVo.getVariables())) {
                        flowTaskVo.setVarList(nodeExtVo.getVariables());
                } else {
                        flowTaskVo.setVarList(new HashMap<>());
                }
                // 设置是否是审批表单
                flowTaskVo.setIsApprovalForm(nodeExtVo.getIsApprovalForm());
                // 设置预警时限
                flowTaskVo.setEarlyWarningTimeLimit(nodeExtVo.getEarlyWarningTimeLimit());
                // 设置超期时限
                flowTaskVo.setOverdueTimeLimit(nodeExtVo.getOverdueTimeLimit());

                return flowTaskVo;
        }

        @Override
        @Transactional(rollbackFor = Exception.class)
        public boolean checkAndLock(Long taskId) {
                FlowTaskVo flowTaskVo = this.getTaskById(taskId);
                if (flowTaskVo == null) {
                        throw new JeecgBootException("任务不存在");
                }
                // 1. 检查协作方式 (node_ratio > 0 表示会签或票签，不加锁)
                String nodeRatio = flowTaskVo.getNodeRatio();
                if (NumberUtil.isNumber(nodeRatio) && NumberUtil.parseDouble(nodeRatio) > 0) {
                        return true;
                }

                // 2. 检查锁
                LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                String currentUsername = user.getUsername();
                String lockBy = flowTaskVo.getLockBy();



                if (StrUtil.isEmpty(lockBy)) {
                        // 加锁
                        flwTaskMapper.updateLock(taskId, currentUsername);
                        return true;
                }

                if (StrUtil.equals(lockBy, currentUsername)) {
                        return true;
                }

                // 被其他人锁定
                String lockName = lookupService.getRealNameByUserName(lockBy); // 获取真实姓名
                throw new JeecgBootException(
                                "该任务当前由 [" + (lockName != null ? lockName : lockBy) + "] 正在处理中，请稍后再试或联系对方解锁。");
        }

        @Override
        @Transactional(rollbackFor = Exception.class)
        public void unlock(Long taskId) {
                flwTaskMapper.updateLock(taskId, null);
        }

        @Override
        public FlowNode getByNodeCode(String nodeCode, Long definitionId) {
                return flowNodeMapper.selectOne(new LambdaQueryWrapper<FlowNode>()
                                .eq(FlowNode::getNodeCode, nodeCode)
                                .eq(FlowNode::getDefinitionId, definitionId));
        }

        /**
         * 计算会签通过率
         * @param taskId
         */
        private Map<String, Object> getCounterPassRate(Long taskId){
            Map<String, Object> resultMap = new HashMap<>();
            FlowTaskVo flowTaskVo = this.getTaskById(taskId);
            //如果是会签节点
            if (flowTaskVo != null && flowTaskVo.getNodeType() == 1 ) {
                    String nodeRatio = flowTaskVo.getNodeRatio();
                    if (NumberUtil.isNumber(nodeRatio) && NumberUtil.parseDouble(nodeRatio) > 0) {
                            float rate = flowApproveService.getPassRate(flowTaskVo.getInstanceId(), taskId);
                            resultMap.put("counterPassRate", rate);
                    }

            }
            return resultMap;
        }
}

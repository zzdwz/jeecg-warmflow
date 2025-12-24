package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.dromara.warm.flow.core.dto.FlowParams;
import org.dromara.warm.flow.core.entity.Instance;
import org.dromara.warm.flow.core.entity.Task;
import org.dromara.warm.flow.core.service.InsService;
import org.dromara.warm.flow.core.service.TaskService;
import org.dromara.warm.flow.orm.entity.FlowInstance;
import org.dromara.warm.flow.orm.entity.FlowTask;
import org.dromara.warm.flow.orm.mapper.FlowInstanceMapper;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.service.IFlowInstanceService;
import org.jeecg.modules.workflow.service.IFlowTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程实例 服务层实现
 *
 * @author wz
 */
@ConditionalOnEnable
@Slf4j
@Service
public class FlowInstanceServiceImpl implements IFlowInstanceService {

    @Autowired(required = false)
    private InsService insService;

    @Autowired
    private FlowInstanceMapper flowInstanceMapper;

    @Autowired
    private TaskService taskService;

    @Autowired
    private IFlowTaskService flowTaskService;

    @Override
    public Instance start(String businessId, FlowParams flowParams) {
        // 获取已有流程实例
        FlowInstance flowInstance = flowInstanceMapper.selectOne(new LambdaQueryWrapper<>(FlowInstance.class)
                .eq(FlowInstance::getBusinessId, businessId));
        if (ObjectUtil.isNotNull(flowInstance)) {
            throw new RuntimeException("流程实例已存在,不能重复发起流程");
        }
        return insService.start(businessId, flowParams);
    }

    @Override
    @Transactional
    public Long startAndSubmit(String businessId, String flowCode, Map<String, Object> variables) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        FlowParams flowParams = FlowParams.build()
                .flowCode(flowCode)
                .handler(sysUser.getUsername());

        if (variables == null) {
            variables = new HashMap<>();
        }
        flowParams.variable(variables);

        // 发起流程
        Instance instance = this.start(businessId, flowParams);
        Long instanceId = instance.getId();

        // 获取任务列表
        List<Task> taskList = taskService.list(new FlowTask().setInstanceId(instanceId));
        if (taskList.isEmpty()) {
            throw new RuntimeException("第一个任务未找到");
        }
        if (taskList.size() > 1) {
            throw new RuntimeException("第一个任务有多个");
        }

        Task task = taskList.get(0);

        flowTaskService.pass(task.getId(), "提交申请", null);

        return instanceId;
    }

    @Override
    public void termination(Long instanceId, String message) {
        taskService.terminationByInsId(instanceId, FlowParams.build().message(message));
    }


}

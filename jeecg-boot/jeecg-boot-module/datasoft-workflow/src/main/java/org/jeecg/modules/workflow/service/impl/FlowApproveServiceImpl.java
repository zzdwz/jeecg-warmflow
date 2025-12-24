package org.jeecg.modules.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.domain.entity.FlowApprove;
import org.jeecg.modules.workflow.mapper.FlowApproveMapper;
import org.jeecg.modules.workflow.service.IFlowApproveService;
import org.jeecg.modules.workflow.service.IFlowVariablesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 流程审批表
 * @Author: jeecg-boot
 * @Date: 2025-12-10
 * @Version: V1.0
 */
@ConditionalOnEnable
@Service
public class FlowApproveServiceImpl extends ServiceImpl<FlowApproveMapper, FlowApprove> implements IFlowApproveService {

    @Autowired
    IFlowVariablesService flowVariablesService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFlowApprove(FlowApprove flowApprove) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser != null) {
            flowApprove.setSysOrgCode(sysUser.getOrgCode());
        }
        this.save(flowApprove);

        // 设置审批结果变量 流程条件变量
        Map<String, Object> variables = new HashMap<>();
        variables.put("approveResult", flowApprove.getApproveResult());
        flowVariablesService.setVariables(flowApprove.getInstanceId(), variables);

    }

    @Override
    public float getPassRate(Long instanceId, Long taskId) {
        long passCount = this.count(new LambdaQueryWrapper<FlowApprove>().eq(FlowApprove::getInstanceId, instanceId)
                .eq(FlowApprove::getTaskId, taskId).eq(FlowApprove::getApproveResult, "1"));
        long totalCount = this.count(new LambdaQueryWrapper<FlowApprove>().eq(FlowApprove::getInstanceId, instanceId)
                .eq(FlowApprove::getTaskId, taskId));
        return totalCount > 0 ? (float) passCount / totalCount : 1;
    }
}

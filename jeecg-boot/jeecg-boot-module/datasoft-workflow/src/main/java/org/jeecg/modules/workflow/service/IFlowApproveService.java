package org.jeecg.modules.workflow.service;

import org.jeecg.modules.workflow.domain.entity.FlowApprove;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 流程审批表
 * @Author: jeecg-boot
 * @Date: 2025-12-10
 * @Version: V1.0
 */
public interface IFlowApproveService extends IService<FlowApprove> {

    /**
     * 添加流程审批
     * 
     * @param flowApprove
     */
    void addFlowApprove(FlowApprove flowApprove);

    /**
     * 获取通过率
     *
     * @param instanceId
     * @param taskId
     * @return
     */
    float getPassRate(Long instanceId, Long taskId);
}
package org.jeecg.modules.workflow.service;

import org.dromara.warm.flow.core.dto.FlowParams;
import org.dromara.warm.flow.core.entity.Instance;

/**
 * 流程实例相关服务接口
 */
public interface IFlowInstanceService {
    /**
     * 启动流程
     *
     * @param businessId 业务ID
     * @param flowParams 流程参数
     * @return 流程实例
     */
    Instance start(String businessId,
            FlowParams flowParams);

    /**
     * 发起流程并自动提交第一个任务
     *
     * @param businessId 业务ID
     * @param flowCode   流程编码
     * @param variables  流程变量
     * @return 实例ID
     */
    Long startAndSubmit(String businessId, String flowCode, java.util.Map<String, Object> variables);

    /**
     * 终止流程
     *
     * @param instanceId 实例ID
     */
    void termination(Long instanceId, String message);


}
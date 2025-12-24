package org.jeecg.modules.workflow.service;

public interface IFlowVariablesService {
    /**
     * 设置流程变量
     *
     * @param instanceId 实例ID
     * @param variables  流程变量
     */
    void setVariables(Long instanceId, java.util.Map<String, Object> variables);
}

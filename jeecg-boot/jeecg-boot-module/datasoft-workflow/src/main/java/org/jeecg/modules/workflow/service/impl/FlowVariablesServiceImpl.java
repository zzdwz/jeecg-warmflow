package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import org.dromara.warm.flow.core.FlowEngine;
import org.dromara.warm.flow.core.entity.Instance;
import org.dromara.warm.flow.core.service.InsService;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.mapper.FlowVariablesMapper;
import org.jeecg.modules.workflow.service.IFlowVariablesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author wangzhen
 * @Description
 * @Date create in 2025-12-14 14-19
 */
@ConditionalOnEnable
@Slf4j
@Service
public class FlowVariablesServiceImpl implements IFlowVariablesService {

    @Autowired(required = false)
    private InsService insService;
    @Autowired
    FlowVariablesMapper flowVariablesMapper;
    @Override
    public void setVariables(Long instanceId, Map<String, Object> variables) {
        if (variables == null || variables.isEmpty()) {
            return;
        }
        Instance instance = insService.getById(instanceId);
        if (ObjectUtil.isNull(instance)) {
            throw new RuntimeException("流程实例不存在");
        }
        Map<String, Object> variableMap = instance.getVariableMap();
        if (ObjectUtil.isNull(variableMap)) {
            variableMap = new HashMap<>();
        } else {
            variableMap = new HashMap<>(variableMap);
        }
        variableMap.putAll(variables);

        flowVariablesMapper.setVariables(instanceId, FlowEngine.jsonConvert.objToStr((variableMap)));

    }
}

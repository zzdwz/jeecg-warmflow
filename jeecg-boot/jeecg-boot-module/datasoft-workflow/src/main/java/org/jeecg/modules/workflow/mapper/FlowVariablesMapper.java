package org.jeecg.modules.workflow.mapper;

import org.apache.ibatis.annotations.Param;

public interface FlowVariablesMapper {
    void setVariables(@Param("instanceId") Long instanceId, @Param("variablesToJson") String variablesToJson);
}

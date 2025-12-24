package org.jeecg.modules.workflow.listener.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;

/**
 * @Author wangzhen
 * @Description
 * @Date create in 2025-12-13 23-43
 */
@Data
@AllArgsConstructor
public class SetWarningOverTimeEvent {
    private FlowTaskVo flowTaskVo;
}

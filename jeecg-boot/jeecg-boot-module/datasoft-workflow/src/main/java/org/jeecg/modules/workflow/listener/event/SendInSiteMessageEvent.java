package org.jeecg.modules.workflow.listener.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;

/**
 * @Author wangzhen
 * @给任务节点的任务抄送者发送站内消息
 * @Date create in 2025-12-13 14-14
 */
@Data
@AllArgsConstructor
public class SendInSiteMessageEvent {
    private FlowTaskVo flowTaskVo;
}

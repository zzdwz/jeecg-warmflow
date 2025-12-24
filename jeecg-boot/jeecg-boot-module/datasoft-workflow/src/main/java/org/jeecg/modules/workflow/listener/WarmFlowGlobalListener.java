package org.jeecg.modules.workflow.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.dromara.warm.flow.core.listener.GlobalListener;
import org.dromara.warm.flow.core.listener.ListenerVariable;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;
import org.jeecg.modules.workflow.listener.event.SendInSiteMessageEvent;
import org.jeecg.modules.workflow.listener.event.SetWarningOverTimeEvent;
import org.jeecg.modules.workflow.service.IFlowTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * @Author wangzhen
 * @warmflow全局监听
 * @Date create in 2025-12-13 14-31
 */
@ConditionalOnEnable
@Component
public class WarmFlowGlobalListener implements GlobalListener {
    @Autowired
    ApplicationContext applicationContext;
    @Autowired
    IFlowTaskService flowTaskService;

    @Override
    public void start(ListenerVariable listenerVariable) {
        GlobalListener.super.start(listenerVariable);
    }

    @Override
    public void assignment(ListenerVariable listenerVariable) {
        GlobalListener.super.assignment(listenerVariable);
    }

    @Override
    public void finish(ListenerVariable listenerVariable) {
        // 如果是中间节点
        if (listenerVariable.getTask() != null && listenerVariable.getTask().getNodeType() == 1) {
            FlowTaskVo flowTaskVo = flowTaskService.getTaskById(listenerVariable.getTask().getId());
            // 如果任务被锁定，则解锁
            if (StrUtil.isNotBlank(flowTaskVo.getLockBy())) {
                flowTaskService.unlock(listenerVariable.getTask().getId());
            }
            // 如果抄送对象不为空，，则发布发送站内消息事件
            if (CollUtil.isNotEmpty(flowTaskVo.getCopyList())) {
                applicationContext.publishEvent(new SendInSiteMessageEvent(flowTaskVo));
            }
        }
    }

    @Override
    public void create(ListenerVariable listenerVariable) {
        if (listenerVariable.getTask() != null && listenerVariable.getTask().getNodeType() == 1) {
            FlowTaskVo flowTaskVo = flowTaskService.getTaskById(listenerVariable.getTask().getId());
            if (StrUtil.isNotBlank(flowTaskVo.getEarlyWarningTimeLimit())
                    || StrUtil.isNotBlank(flowTaskVo.getOverdueTimeLimit())) {
                // 发布设置预警超时事件
                applicationContext.publishEvent(new SetWarningOverTimeEvent(flowTaskVo));
            }
        }
    }

    @Override
    public void notify(String type, ListenerVariable listenerVariable) {
        GlobalListener.super.notify(type, listenerVariable);
    }
}

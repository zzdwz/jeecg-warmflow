package org.jeecg.modules.workflow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.dromara.warm.flow.orm.entity.FlowNode;
import org.jeecg.modules.workflow.domain.bo.FlowTaskBo;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;
import java.util.Map;

/**
 * 任务相关服务接口
 */
public interface IFlowTaskService {

    /**
     * 我的待办列表
     * 
     * @param flowTask
     * @param pageNo
     * @param pageSize
     * @return
     */
    IPage<FlowTaskVo> myTodo(FlowTaskBo flowTask, Integer pageNo, Integer pageSize);

    /**
     * 办理通过当前任务
     * 
     * @param taskId   任务ID
     * @param message  审批意见
     * @param variable 流程变量
     */
    void pass(Long taskId, String message, Map<String, Object> variable);

    /**
     * 办理驳回当前任务
     *
     * @param taskId   任务ID
     * @param message  审批意见
     * @param variable 流程变量
     */
    void reject(Long taskId, String message, Map<String, Object> variable);
    /**
     * 按照任务id查询任务
     *
     * @param taskId 任务id
     * @return 结果
     */
    FlowTaskVo getTaskById(Long taskId);

    /**
     * 按照节点编码查询节点
     *
     * @param nodeCode     节点编码
     * @param definitionId 流程定义id
     * @return 节点
     */
    FlowNode getByNodeCode(String nodeCode, Long definitionId);

    /**
     * 检查并锁定任务
     * @param taskId
     * @return
     */
    boolean checkAndLock(Long taskId);

    /**
     * 解锁任务
     * @param taskId
     */
    void unlock(Long taskId);
}

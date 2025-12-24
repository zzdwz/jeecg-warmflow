package org.jeecg.modules.workflow.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.workflow.domain.bo.FlowTaskBo;
import org.jeecg.modules.workflow.domain.vo.FlowHisTaskVo;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;

/**
 * 任务信息Mapper接口
 *
 * @author may
 * @date 2024-03-02
 */
public interface FlwTaskMapper {

    /**
     * 获取待办信息
     *
     * @param page         分页
     * @param queryWrapper 条件
     * @return 结果
     */
    Page<FlowTaskVo> getListRunTask(@Param("page") Page<FlowTaskVo> page,
            @Param(Constants.WRAPPER) Wrapper<FlowTaskBo> queryWrapper);



    /**
     * 更新任务锁定人
     *
     * @param taskId 任务ID
     * @param lockBy 锁定人
     */
    void updateLock(@Param("taskId") Long taskId, @Param("lockBy") String lockBy);

    /**
     * 更新任务预警时间
     *
     * @param taskId 任务ID
     * @param earlyWarningTime 预警时间
     */
    void updateEarlyWarningTime(@Param("taskId") Long taskId, @Param("earlyWarningTime") java.util.Date earlyWarningTime);

    /**
     * 更新任务预警时间
     *
     * @param taskId 任务ID
     * @param overdueTime 超期时间
     */
    void updateOverdueTime(@Param("taskId") Long taskId, @Param("overdueTime") java.util.Date overdueTime);


    /**
     * 根据ID获取任务详情
     * 
     * @param taskId
     * @return
     */
    FlowTaskVo getFlowTaskById(@Param("taskId") Long taskId);
}

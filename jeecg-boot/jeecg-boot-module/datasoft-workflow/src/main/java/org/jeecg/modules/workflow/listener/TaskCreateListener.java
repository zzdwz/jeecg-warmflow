package org.jeecg.modules.workflow.listener;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;
import org.jeecg.modules.workflow.listener.event.SetWarningOverTimeEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.jeecg.modules.workflow.mapper.FlwTaskMapper;
import org.jeecg.modules.workflow.service.IFlowHolidayService;

import java.util.Calendar;
import java.util.Date;
import java.text.SimpleDateFormat;

/**
 * @Author wangzhen
 * @任务创建事件
 * @Date create in 2025-12-14 00-11
 */
@ConditionalOnEnable
@Slf4j
@Component
public class TaskCreateListener {

    @Autowired
    private IFlowHolidayService flowHolidayService;

    @Autowired
    private FlwTaskMapper flwTaskMapper;

    /**
     * 监听设置预警超时事件
     * 
     * @param event
     */
    @EventListener(SetWarningOverTimeEvent.class)
    public void setWarningOverTime(SetWarningOverTimeEvent event) {
        try {
            FlowTaskVo flowTaskVo = event.getFlowTaskVo();
            if (StrUtil.isNotBlank(flowTaskVo.getEarlyWarningTimeLimit())
                    && NumberUtil.isInteger(flowTaskVo.getEarlyWarningTimeLimit())) {
                Integer earlyWarningTimeLimit = Integer.parseInt(flowTaskVo.getEarlyWarningTimeLimit());
                Date createTime = flowTaskVo.getCreateTime();
                if (createTime != null) {
                    Date earlyWarningTime = calculateWarningOverdueTime(createTime, earlyWarningTimeLimit);
                    // 更新预警时间
                    flwTaskMapper.updateEarlyWarningTime(flowTaskVo.getId(), earlyWarningTime);
                }
            }
            if (StrUtil.isNotBlank(flowTaskVo.getOverdueTimeLimit())
                    && NumberUtil.isInteger(flowTaskVo.getOverdueTimeLimit())) {
                Integer overdueTimeLimit = Integer.parseInt(flowTaskVo.getOverdueTimeLimit());
                Date createTime = flowTaskVo.getCreateTime();
                if (createTime != null) {
                    Date overdueTime = calculateWarningOverdueTime(createTime, overdueTimeLimit);
                    // 添加超时时间
                    flwTaskMapper.updateOverdueTime(flowTaskVo.getId(), overdueTime);
                }
            }
        } catch (Exception e) {
            log.error("设置预警超时时间失败", e);
        }
    }

    /**
     * 计算预警时间
     * 
     * @param createTime 创建时间
     * @param limitHours 时限(小时)
     * @return 预警时间
     */
    private Date calculateWarningOverdueTime(Date createTime, int limitHours) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(createTime);

        // 1. 调整开始时间到有效工作时间
        adjustToValidWorkTime(cal);

        // 转换时限为毫秒
        long remainingMillis = limitHours * 60L * 60L * 1000L;

        while (remainingMillis > 0) {
            // 当前时间的下班时间 (当天 18:00:00)
            Calendar endOfDay = (Calendar) cal.clone();
            endOfDay.set(Calendar.HOUR_OF_DAY, 18);
            endOfDay.set(Calendar.MINUTE, 0);
            endOfDay.set(Calendar.SECOND, 0);
            endOfDay.set(Calendar.MILLISECOND, 0);

            long diff = endOfDay.getTimeInMillis() - cal.getTimeInMillis();

            if (diff <= 0) {
                // 如果当前时间已经是18:00或更晚（理论上adjustToValidWorkTime会处理，但防万一）
                moveToNextWorkDayStart(cal);
                continue;
            }

            if (remainingMillis <= diff) {
                // 剩余时间在当天能休完
                cal.add(Calendar.MILLISECOND, (int) remainingMillis);
                remainingMillis = 0;
            } else {
                // 当天时间不够，消耗掉当天剩余时间
                remainingMillis -= diff;
                // 移动到下一个工作日9:00
                moveToNextWorkDayStart(cal);
            }
        }
        return cal.getTime();
    }

    /**
     * 调整到有效工作时间
     * 
     * @param cal
     */
    private void adjustToValidWorkTime(Calendar cal) {
        boolean changed = true;
        while (changed) {
            changed = false;
            // 1. 检查周末
            int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                moveToNextDayStart(cal);
                changed = true;
                continue;
            }

            // 2. 检查节假日
            String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime());
            if (flowHolidayService.isHolidyByDate(dateStr)) {
                moveToNextDayStart(cal);
                changed = true;
                continue;
            }

            // 3. 检查时间段 (9:00 - 18:00)
            int hour = cal.get(Calendar.HOUR_OF_DAY);
            if (hour < 9) {
                cal.set(Calendar.HOUR_OF_DAY, 9);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
            } else if (hour >= 18) {
                moveToNextDayStart(cal);
                changed = true;
                continue;
            }
        }
    }

    /**
     * 移动到下一天起始时间 (00:00)
     */
    private void moveToNextDayStart(Calendar cal) {
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
    }

    /**
     * 移动到下一个有效工作日的9:00
     */
    private void moveToNextWorkDayStart(Calendar cal) {
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 9);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        adjustToValidWorkTime(cal);
    }
}

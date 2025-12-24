package org.jeecg.modules.workflow.service;

import org.jeecg.modules.workflow.domain.entity.FlowHoliday;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 节假日表
 * @Author: jeecg-boot
 * @Date:   2025-12-12
 * @Version: V1.0
 */
public interface IFlowHolidayService extends IService<FlowHoliday> {

    /**
     * 根据年份生成节假日数据
     * @param year 年份
     */
    void createHolidyByYear(String year);

    /**
     * 判断指定日期是否为节假日
     * @param date 日期
     * @return true:是节假日, false:不是
     */
    boolean isHolidyByDate(String date);
}

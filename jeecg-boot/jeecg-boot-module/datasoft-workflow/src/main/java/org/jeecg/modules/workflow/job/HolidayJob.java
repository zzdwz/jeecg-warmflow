package org.jeecg.modules.workflow.job;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecg.modules.workflow.service.IFlowHolidayService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * @Author wangzhen
 * @Description
 * @Date create in 2025-12-13 00-14
 */
public class HolidayJob implements Job {

    IFlowHolidayService flowHolidayService;

    void createHoliday(String parameter) {
        String year = "";
        if (StrUtil.isNotBlank(parameter)) {
            JSONObject jsonObject = JSON.parseObject(parameter);
            year = jsonObject.getString("year");
            if (StrUtil.isBlank(year)) {
                year = String.valueOf(DateUtil.year(DateUtil.date()));
            }
        }else {
            year = String.valueOf(DateUtil.year(DateUtil.date()));
        }
        flowHolidayService.createHolidyByYear(year);
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        flowHolidayService = SpringContextUtils.getBean(IFlowHolidayService.class);
        String parameter = jobExecutionContext.getJobDetail().getJobDataMap().getString("parameter");
        createHoliday(parameter);
    }

}

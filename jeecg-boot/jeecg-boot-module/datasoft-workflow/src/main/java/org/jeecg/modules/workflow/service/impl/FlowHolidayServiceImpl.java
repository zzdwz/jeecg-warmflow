package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xkcoding.http.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.constant.CacheConstant;
import org.jeecg.modules.workflow.domain.entity.FlowHoliday;
import org.jeecg.modules.workflow.mapper.FlowHolidayMapper;
import org.jeecg.modules.workflow.service.IFlowHolidayService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description: 节假日表
 * @Author: jeecg-boot
 * @Date:   2025-12-12
 * @Version: V1.0
 */
@ConditionalOnEnable
@Service
@Slf4j
public class FlowHolidayServiceImpl extends ServiceImpl<FlowHolidayMapper, FlowHoliday> implements IFlowHolidayService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createHolidyByYear(String year) {
        String url = "https://api.jiejiariapi.com/v1/holidays/" + year;
        String response;
        try {
            response = HttpUtil.get(url);
        } catch (Exception e) {
            log.error("获取节假日数据失败", e);
            throw new JeecgBootException("获取节假日数据失败: " + e.getMessage());
        }

        if (response == null || response.isEmpty()) {
            throw new JeecgBootException("获取节假日数据为空");
        }

        // 解析JSON
        // 返回格式: {"2025-01-01": {"date": "2025-01-01", "name": "元旦", "isOffDay": true}, ...}
        JSONObject jsonObject = JSON.parseObject(response);
        
        List<FlowHoliday> holidayList = new ArrayList<>();
        
        for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
            JSONObject dayInfo = JSON.parseObject(entry.getValue().toString());
            Boolean isOffDay = dayInfo.getBoolean("isOffDay");

            // 只有 isOffDay 为 true 才视为节假日（休息日）
            if (Boolean.TRUE.equals(isOffDay)) {
                String date = dayInfo.getString("date");
                String name = dayInfo.getString("name");

                FlowHoliday holiday = new FlowHoliday();
                holiday.setTYear(year);
                holiday.setTDate(date);
                holiday.setTName(name);
                holidayList.add(holiday);
            }
        }

        // 删除该年份的旧数据
        this.remove(new LambdaQueryWrapper<FlowHoliday>().eq(FlowHoliday::getTYear, year));

        // 批量插入新数据
        if (CollUtil.isNotEmpty(holidayList)) {
            this.saveBatch(holidayList);
        }
    }

    @Override
    @Cacheable(value = CacheConstant.CACHE_KEY_HOLIDAY,key = "#date", unless = "#result == null ")
    public boolean isHolidyByDate(String date) {
        long count = this.count(new LambdaQueryWrapper<FlowHoliday>().eq(FlowHoliday::getTDate, date));
        return count > 0;
    }
}

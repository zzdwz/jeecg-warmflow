package org.jeecg.modules.workflow.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 节假日表
 * @Author: jeecg-boot
 * @Date: 2025-12-12
 * @Version: V1.0
 */
@Data
@TableName("flow_holiday")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "节假日表")
public class FlowHoliday implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 年份 */
    private java.lang.String tYear;

    /** 日期 */
    private java.lang.String tDate;

    /** 名称 */
    private java.lang.String tName;
}

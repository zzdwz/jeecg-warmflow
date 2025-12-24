package org.jeecg.modules.test.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 请假表实体
 * 
 * @Author: wz
 */
@Data
public class TestLeaveVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Schema(description = "主键ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 流程实例ID */
    @Schema(description = "流程实例ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long instanceId;

    /** 创建人 */
    @Schema(description = "创建人")
    @Excel(name = "创建人", width = 15)
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    private String createBy;

    /** 创建时间 */
    @Schema(description = "创建时间")
    @Excel(name = "创建时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新人 */
    @Schema(description = "更新人")
    @Excel(name = "更新人", width = 15)
    private String updateBy;

    /** 更新时间 */
    @Schema(description = "更新时间")
    @Excel(name = "更新时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 所属部门 */
    @Schema(description = "所属部门")
    @Excel(name = "所属部门", width = 15)
    private String sysOrgCode;

    /** 开始时间 */
    @Schema(description = "开始时间")
    @Excel(name = "开始时间", width = 20, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    /** 结束时间 */
    @Schema(description = "结束时间")
    @Excel(name = "结束时间", width = 20, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    @Schema(description = "请假天数")
    @Excel(name = "请假天数", width = 15)
    private Integer leaveDays;

    /** 备注 */
    @Schema(description = "请假事由")
    @Excel(name = "请假事由", width = 30)
    private String remark;

    /** 流程状态 */
    @Dict(dicCode = "wf_flow_status")
    private String flowStatus;
}
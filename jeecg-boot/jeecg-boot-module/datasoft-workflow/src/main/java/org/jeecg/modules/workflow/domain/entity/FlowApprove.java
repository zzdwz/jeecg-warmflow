package org.jeecg.modules.workflow.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Description: 流程审批表
 * @Author: jeecg-boot
 * @Date:   2025-12-10
 * @Version: V1.0
 */
@Data
@TableName("flow_approve")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="流程审批表")
public class FlowApprove implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键id*/
	@TableId(type = IdType.AUTO)
    private java.lang.Long id;
	/**审批结果（字典编码approve_result）*/
	@Excel(name = "审批结果", width = 15)
    @Dict(dicCode = "approve_result")
    private java.lang.String approveResult;
	/**审批意见*/
	@Excel(name = "审批意见", width = 15)
    private java.lang.String approveComment;
	/**对应flow_instance表的id*/
	@Excel(name = "流程实例标识", width = 15)
    private java.lang.Long instanceId;
	/**对应flow_task表的id*/
	@Excel(name = "活动实例标识", width = 15)
    @Dict(dictTable = "flow_task", dicText = "node_name", dicCode = "id")
    private java.lang.Long taskId;
	/**创建人*/
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    private java.lang.String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private java.util.Date createTime;
	/**更新人*/
    private java.lang.String updateBy;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private java.util.Date updateTime;
    /**所属部门*/
    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "org_code")
    private java.lang.String sysOrgCode;
    /**租户标识*/
    private java.lang.String tenantId;
}

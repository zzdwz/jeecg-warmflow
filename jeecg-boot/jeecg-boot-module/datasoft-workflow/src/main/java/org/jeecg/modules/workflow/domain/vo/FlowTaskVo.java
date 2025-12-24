package org.jeecg.modules.workflow.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 工作流任务VO
 */
@Data
public class FlowTaskVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 流程分类 */
    @Dict(dictTable = "sys_category", dicCode = "id", dicText = "name")
    private String category;

    /** 流程名称 */
    private String flowName;

    /** 流程编码 */
    private String flowCode;

    /** 流程版本 */
    private String version;

    /** 节点名称 */
    private String nodeName;

    /** 节点编码 */
    private String nodeCode;

    /** 业务说明 */
    private String businessTitle;

    /** 节点类型 */
    private Integer nodeType;

    /** 实例ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long instanceId;

    /** 业务ID */
    private String businessId;

    /** 流程申请人 */
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    private String flowCreateBy;

    /** 任务创建人 */
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    private String taskCreateBy;

    /**
     * 协作方式(1审批 2转办 3委派 4会签 5票签 6加签 7减签)
     */
    private Integer cooperateType;

    /**
     * 节点比例 (大于0表示会签或票签)
     */
    private String nodeRatio;

    /** 流程状态 */
    @Dict(dicCode = "wf_flow_status")
    private String flowStatus;

    /** 任务状态 */
    @Dict(dicCode = "wf_flow_status")
    private String taskStatus;

    /** 处理人 */
    private String processedBys;

    /** 创建时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 表单路径 */
    private String formPath;

    /** 权限列表 */
    private List<String> permissionList;

    /************************** 以下为flow_task表中自行扩展字段********************************/

    /**
     * 锁定人
     */
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    private String lockBy;

    /**
     * 预警时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date earlyWarningTime;

    /**
     * 超期时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date overdueTime;

    /************************** 以下为扩展属性 ********************************/

    /**
     * 按钮权限
     */
    private List<ButtonPermissionVo> buttonList;

    /**
     * 抄送对象 ID 集合
     * <p>
     * 根据扩展属性中 CopySettingEnum 类型的数据生成，存储需要抄送的对象 ID
     */
    private List<FlowCopyVo> copyList;

    /**
     * 自定义参数 Map
     * <p>
     * 根据扩展属性中 VariablesEnum 类型的数据生成，存储 key=value 格式的自定义参数
     */
    private Map<String, String> varList;

    /**
     * 是否审批表单
     */
    private String isApprovalForm;

    /**
     * 预警时间限制
     */
    private String earlyWarningTimeLimit;

    /**
     * 超期时间限制
     */
    private String overdueTimeLimit;
}

package org.jeecg.modules.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 按钮权限枚举
 *
 * @author AprilWind
 */
@Getter
@AllArgsConstructor
public enum ButtonPermissionEnum implements NodeExtEnum {

    /**
     * 是否弹窗选人
     */
    //POP("是否弹窗选人", "pop", false),

    /**
     * 是否能委托
     */
    TRUST("委托", "trust", false),

    /**
     * 是否能转办
     */
    TRANSFER("转办", "transfer", false),

    /**
     * 是否能抄送
     */
    COPY("抄送", "copy", false),

    /**
     * 是否显示退回
     */
    BACK("退回", "back", false),

    /**
     * 是否能加签
     */
    ADD_SIGN("加签", "addSign", false),

    /**
     * 是否能减签
     */
    SUB_SIGN("减签", "subSign", false),

    /**
     * 是否能上传附件
     */
    //FILE("是否能上传附件", "file", true),

    /**
     * 是否能终止
     */
    TERMINATION("终止", "termination", false);



    private final String label;
    private final String value;
    private final boolean selected;

}


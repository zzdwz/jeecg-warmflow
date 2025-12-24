package org.jeecg.modules.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 是否审批表单枚举
 *
 * @author AprilWind
 */
@Getter
@AllArgsConstructor
public enum IsApprovalFormEnum implements NodeExtEnum {
    /**
     * 是
     */
    YES("是", "1", false),
    /**
     * 否
     */
    NO("否", "0", true);

    private final String label;
    private final String value;
    private final boolean selected;

}

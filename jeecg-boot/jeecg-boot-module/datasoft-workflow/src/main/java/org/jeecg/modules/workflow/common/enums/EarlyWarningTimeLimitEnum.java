package org.jeecg.modules.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author wangzhen
 * @预警时限
 * @Date create in 2025-12-13 13-10
 */
@Getter
@AllArgsConstructor
public enum EarlyWarningTimeLimitEnum implements NodeExtEnum{
    ;
    private final String label;
    private final String value;
    private final boolean selected;
}

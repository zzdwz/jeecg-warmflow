package org.jeecg.modules.workflow.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author wangzhen
 * @超期时限
 * @Date create in 2025-12-13 13-15
 */
@Getter
@AllArgsConstructor
public enum OverdueTimeLimitEnum  implements  NodeExtEnum{
    ;
    private final String label;
    private final String value;
    private final boolean selected;
}

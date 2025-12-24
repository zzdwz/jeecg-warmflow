package org.jeecg.modules.workflow.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 抄送对象
 *
 * @author AprilWind
 */
@Data
public class FlowCopyVo implements Serializable {

    private String userName;

    public FlowCopyVo(String userName) {
        this.userName = userName;
    }
}

package org.jeecg.modules.workflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.service.IFlowInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@ConditionalOnEnable
@Slf4j
@Tag(name = "流程实例")
@RestController
@RequestMapping("/workflow/instance")
public class FlowInstanceController {

    @Autowired
    IFlowInstanceService flowTaskService;

    @Operation(summary = "终止流程")
    @PostMapping(value = "/termination")
    public Result<String> termination(@RequestBody java.util.Map<String, Object> payload) {
        Object instanceIdObj = payload.get("instanceId");
        Long instanceId = instanceIdObj instanceof Number ? ((Number) instanceIdObj).longValue()
                : Long.valueOf(instanceIdObj.toString());
        String message = payload.get("message") == null ? null : payload.get("message").toString();
        Object varObj = payload.get("variable");
        java.util.Map<String, Object> variable = varObj instanceof java.util.Map
                ? (java.util.Map<String, Object>) varObj
                : new java.util.HashMap<>();
        flowTaskService.termination(instanceId, message);
        return Result.OK("success");
    }

}
package org.jeecg.modules.workflow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.domain.bo.FlowTaskBo;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;
import org.jeecg.modules.workflow.service.IFlowTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
@ConditionalOnEnable
@Slf4j
@Tag(name = "工作流任务")
@RestController
@RequestMapping("/workflow/task")
public class FlowTaskController {

    @Autowired
    private IFlowTaskService flowTaskService;

    @Operation(summary = "我的待办列表")
    @GetMapping(value = "/myTodo")
    public Result<IPage<FlowTaskVo>> myTodo(FlowTaskBo flowTask,
                                            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.OK(flowTaskService.myTodo(flowTask, pageNo, pageSize));
    }

    @Operation(summary = "办理通过")
    @PostMapping(value = "/pass")
    public Result<String> pass(@RequestBody java.util.Map<String, Object> payload) {
        Object taskIdObj = payload.get("taskId");
        Long taskId = taskIdObj instanceof Number ? ((Number) taskIdObj).longValue()
                : Long.valueOf(taskIdObj.toString());
        String message = payload.get("message") == null ? null : payload.get("message").toString();
        Object varObj = payload.get("variable");
        java.util.Map<String, Object> variable = varObj instanceof java.util.Map
                ? (java.util.Map<String, Object>) varObj
                : new java.util.HashMap<>();
        flowTaskService.pass(taskId, message, variable);
        return Result.OK("success");
    }

    @Operation(summary = "办理驳回")
    @PostMapping(value = "/reject")
    public Result<String> reject(@RequestBody java.util.Map<String, Object> payload) {
        Object taskIdObj = payload.get("taskId");
        Long taskId = taskIdObj instanceof Number ? ((Number) taskIdObj).longValue()
                : Long.valueOf(taskIdObj.toString());
        String message = payload.get("message") == null ? null : payload.get("message").toString();
        Object varObj = payload.get("variable");
        java.util.Map<String, Object> variable = varObj instanceof java.util.Map
                        ? (java.util.Map<String, Object>) varObj
                        : new java.util.HashMap<>();
        flowTaskService.reject(taskId, message, variable);
        return Result.OK("success");

    }

    /**
     * 根据taskId查询任务信息
     *
     * @param taskId 任务id
     */
    @GetMapping("/getTask")
    public Result<FlowTaskVo> getTask(@RequestParam(name = "taskId") Long taskId) {
        return Result.OK(flowTaskService.getTaskById(taskId));
    }

    /**
     * 检查并锁定任务
     * @param taskId
     * @return
     */
    @GetMapping("/checkAndLock")
    public Result<Boolean> checkAndLock(@RequestParam(name = "taskId") Long taskId) {
        return Result.OK(flowTaskService.checkAndLock(taskId));
    }

    /**
     * 解锁任务
     * @param taskId
     * @return
     */
    @GetMapping("/unlock")
    public Result<String> unlock(@RequestParam(name = "taskId") Long taskId) {
        flowTaskService.unlock(taskId);
        return Result.OK("解锁成功");
    }
}

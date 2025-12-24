package org.jeecg.modules.workflow.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.dromara.warm.flow.orm.entity.FlowDefinition;
import org.jeecg.boot.starter.lock.annotation.JRepeat;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.domain.vo.FlowDefinitionVo;
import org.jeecg.modules.workflow.service.IFlowDefinitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
@ConditionalOnEnable
@Slf4j
@Tag(name = "流程定义")
@RestController
@RequestMapping("/workflow/definition")
public class FlowDefinitionController {

    @Autowired
    private IFlowDefinitionService workflowService;


    /**
     * 获取已发布流程定义列表
     * @param flowDefinition
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "获取已发布流程定义列表", operateType = CommonConstant.OPERATE_TYPE_1)
    @Operation(summary = "获取已发布流程定义列表")
    @GetMapping("/listPublishFlowDefinition")
    public Result<IPage<FlowDefinitionVo>> listPublishFlowDefinition(
                FlowDefinition flowDefinition, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                HttpServletRequest req) {
        return Result.OK(workflowService.listPublishFlowDefinition(flowDefinition, pageNo, pageSize));
    }

    /**
     * 获取已发布流程定义列表
     * @param flowDefinition
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    @AutoLog(value = "获取未发布流程定义列表", operateType = CommonConstant.OPERATE_TYPE_1)
    @Operation(summary = "获取未发布流程定义列表")
    @GetMapping("/listUnPublishFlowDefinition")
    public Result<IPage<FlowDefinitionVo>> listUnPublishFlowDefinition(
            FlowDefinition flowDefinition, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        return Result.OK(workflowService.listUnPublishFlowDefinition(flowDefinition, pageNo, pageSize));
    }

    /**
     * 新增流程定义
     *
     * @param flowDefinition 参数
     */
    @AutoLog(value = "新增流程定义", operateType = CommonConstant.OPERATE_TYPE_2)
    @Operation(summary = "新增流程定义")
    @RequiresPermissions("org.jeecg.modules.workflow.definition:add")
    @PostMapping("/add")
    @JRepeat(lockKey = "'flow:add:' + #flowDefinition.flowCode", lockTime = 5)
    public Result<Boolean> add(@RequestBody FlowDefinition flowDefinition) {
        return Result.OK(workflowService.add(flowDefinition));
    }

    @AutoLog(value = "修改流程定义", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "修改流程定义")
    @RequiresPermissions("org.jeecg.modules.workflow.definition:update")
    @PutMapping("/update")
    @JRepeat(lockKey = "'flow:update:' + #flowDefinition.flowCode", lockTime = 5)
    public Result<Boolean> update(@RequestBody FlowDefinition flowDefinition) {
        return Result.OK(workflowService.update(flowDefinition));
    }

    @AutoLog(value = "发布流程定义", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "发布流程定义")
    @RequiresPermissions("org.jeecg.modules.workflow.definition:publish")
    @PutMapping("/publish")
    @JRepeat(lockKey = "'flow:publish:' + #id", lockTime = 5)
    public Result<Boolean> publish(@RequestParam Long id) {
        return Result.OK(workflowService.publish(id));
    }

    @AutoLog(value = "取消发布流程定义", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "取消发布流程定义")
    @RequiresPermissions("org.jeecg.modules.workflow.definition:unPublish")
    @PutMapping("/unPublish")
    @JRepeat(lockKey = "'flow:unPublish:' + #id", lockTime = 5)
    public Result<Boolean> unPublish(@RequestParam Long id) {
        return Result.OK(workflowService.unPublish(id));
    }

    @AutoLog(value = "激活挂起流程定义", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "激活挂起流程定义")
    @RequiresPermissions("org.jeecg.modules.workflow.definition:active")
    @PutMapping("/active")
    @JRepeat(lockKey = "'flow:active:' + #id", lockTime = 5)
    public Result<Boolean> active(@RequestParam Long id, @RequestParam boolean active) {
        return Result.OK(workflowService.active(id, active));
    }

    @AutoLog(value = "删除流程定义", operateType = CommonConstant.OPERATE_TYPE_4)
    @Operation(summary = "删除流程定义")
    @RequiresPermissions("org.jeecg.modules.workflow.definition:delete")
    @DeleteMapping("/delete")
    @JRepeat(lockKey = "'flow:delete:' + #id", lockTime = 5)
    public Result<Boolean> delete(@RequestParam Long id) {
        return Result.OK(workflowService.delete(id));
    }

    @AutoLog(value = "复制流程定义", operateType = CommonConstant.OPERATE_TYPE_1)
    @Operation(summary = "复制流程定义")
    @RequiresPermissions("org.jeecg.modules.workflow.definition:copy")
    @PostMapping("/copy")
    @JRepeat(lockKey = "'flow:copy:' + #id", lockTime = 5)
    public Result<Boolean> copy(@RequestParam Long id) {
        return Result.OK(workflowService.copy(id));
    }

}
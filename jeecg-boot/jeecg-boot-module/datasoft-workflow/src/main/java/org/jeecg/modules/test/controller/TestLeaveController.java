package org.jeecg.modules.test.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.modules.test.domain.entity.TestLeave;
import org.jeecg.modules.test.domain.vo.TestLeaveVo;
import org.jeecg.modules.test.service.ITestLeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@Tag(name = "请假管理")
@RestController
@RequestMapping("/test/testLeave")
public class TestLeaveController extends JeecgController<TestLeave, ITestLeaveService> {

    @Autowired
    private ITestLeaveService testLeaveService;

    /**
     * 分页查询（支持开始/结束日期条件）
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询请假记录")
    public Result<?> list(TestLeaveVo testLeave,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            HttpServletRequest req) {
        IPage<TestLeaveVo> pageList = testLeaveService.pageListVo(testLeave, pageNo, pageSize, req.getParameterMap());
        pageList.getRecords().forEach(item -> {
            item.setFlowStatus(item.getFlowStatus() == null ? "draft" : item.getFlowStatus());
        });
        return Result.OK(pageList);
    }

    /**
     * 新增
     */
    @PostMapping("/add")
    @AutoLog(value = "新增请假记录", operateType = CommonConstant.OPERATE_TYPE_2)
    @Operation(summary = "新增请假记录")
    public Result<?> add(@RequestBody TestLeave testLeave) {
        testLeaveService.add(testLeave);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     */
    @RequestMapping(value = "/edit", method = { RequestMethod.PUT, RequestMethod.POST })
    @AutoLog(value = "编辑请假记录", operateType = CommonConstant.OPERATE_TYPE_3)
    @Operation(summary = "编辑请假记录")
    public Result<?> edit(@RequestBody TestLeave testLeave) {
        testLeaveService.edit(testLeave);
        return Result.OK("编辑成功!");
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete")
    @AutoLog(value = "删除请假记录", operateType = CommonConstant.OPERATE_TYPE_4)
    @Operation(summary = "删除请假记录")
    public Result<?> delete(@RequestParam(name = "id") Long id) {
        testLeaveService.deleteById(id);
        return Result.OK("删除成功！");
    }

    /**
     * 通过ID查询
     */
    @GetMapping("/queryById")
    @Operation(summary = "通过ID查询请假记录")
    public Result<?> queryById(@RequestParam(name = "id") Long id) {
        TestLeave data = testLeaveService.getByIdSafe(id);
        return Result.OK(data);
    }

    /**
     * 提交并完成任务
     */
    @PostMapping("/submitAndComplete")
    @AutoLog(value = "提交并完成任务", operateType = CommonConstant.OPERATE_TYPE_2)
    @Operation(summary = "提交并完成任务")
    public Result<?> submitAndComplete(@RequestBody TestLeave testLeave) {
        try {
            testLeaveService.submitAndComplete(testLeave);
            return Result.OK("提交成功！");
        } catch (Exception e) {
            return Result.error("提交失败:" + e.getMessage());
        }
    }
}
package org.jeecg.modules.workflow.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.domain.entity.FlowApprove;
import org.jeecg.modules.workflow.service.IFlowApproveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Description: 流程审批表
 * @Author: jeecg-boot
 * @Date: 2025-12-10
 * @Version: V1.0
 */
@ConditionalOnEnable
@Tag(name = "流程审批表")
@RestController
@RequestMapping("/workflow/flowApprove")
@Slf4j
public class FlowApproveController extends JeecgController<FlowApprove, IFlowApproveService> {
	@Autowired
	private IFlowApproveService flowApproveService;

	/**
	 * 分页列表查询
	 *
	 * @param flowApprove
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */

	@Operation(summary = "流程审批表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<FlowApprove>> queryPageList(FlowApprove flowApprove,
			@RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
			@RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
			HttpServletRequest req) {
		QueryWrapper<FlowApprove> queryWrapper = QueryGenerator.initQueryWrapper(flowApprove, req.getParameterMap());
		Page<FlowApprove> page = new Page<FlowApprove>(pageNo, pageSize);
		LambdaQueryWrapper<FlowApprove> lambdaQuery = queryWrapper.lambda();
		lambdaQuery.orderByDesc(FlowApprove::getCreateTime);
		IPage<FlowApprove> pageList = flowApproveService.page(page, lambdaQuery);
		return Result.OK(pageList);
	}

	/**
	 * 添加
	 *
	 * @param flowApprove
	 * @return
	 */
	@AutoLog(value = "流程审批表-添加", operateType = CommonConstant.OPERATE_TYPE_2)
	@Operation(summary = "流程审批表-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody FlowApprove flowApprove) {
		flowApproveService.addFlowApprove(flowApprove);
		return Result.OK("添加成功！");
	}
}
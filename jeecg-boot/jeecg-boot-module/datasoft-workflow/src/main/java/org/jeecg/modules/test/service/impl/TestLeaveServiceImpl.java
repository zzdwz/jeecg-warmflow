package org.jeecg.modules.test.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.test.domain.entity.TestLeave;
import org.jeecg.modules.test.domain.vo.TestLeaveVo;
import org.jeecg.modules.test.mapper.TestLeaveMapper;
import org.jeecg.modules.test.service.ITestLeaveService;
import org.jeecg.modules.workflow.service.IFlowInstanceService;
import org.jeecg.modules.workflow.service.IFlowVariablesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class TestLeaveServiceImpl extends ServiceImpl<TestLeaveMapper, TestLeave> implements ITestLeaveService {

    @Autowired
    private IFlowInstanceService flowInstanceService;
    @Autowired
    private IFlowVariablesService flowVariablesService;


    @Override
    public IPage<TestLeaveVo> pageListVo(TestLeaveVo testLeaveVo, Integer pageNo, Integer pageSize,
            Map<String, String[]> params) {
        Page<TestLeaveVo> page = new Page<>(pageNo == null ? 1 : pageNo, pageSize == null ? 10 : pageSize);
        var queryWrapper = QueryGenerator.initQueryWrapper(testLeaveVo, params);
        return this.baseMapper.pageListVo(page, queryWrapper);
    }

    @Override
    public void add(TestLeave testLeave) {
        // 先处理业务表
        if (ObjectUtil.isNotNull(testLeave.getStartDate()) && ObjectUtil.isNotNull(testLeave.getEndDate())) {
            long day = DateUtil.betweenDay(testLeave.getStartDate(), testLeave.getEndDate(), true);
            // 截止日期也算一天
            testLeave.setLeaveDays((int) day + 1);
        }
        this.save(testLeave);

    }

    @Override
    public void edit(TestLeave testLeave) {
        // 先处理业务表
        if (ObjectUtil.isNotNull(testLeave.getStartDate()) && ObjectUtil.isNotNull(testLeave.getEndDate())) {
            long day = DateUtil.betweenDay(testLeave.getStartDate(), testLeave.getEndDate(), true);
            // 截止日期也算一天
            testLeave.setLeaveDays((int) day + 1);
        }
        this.updateById(testLeave);

        TestLeave newTestLeave = this.getById(testLeave.getId());
        if (ObjectUtil.isNotNull(newTestLeave.getInstanceId())) {
            Map<String, Object> variableMap = new HashMap<>();
            variableMap.put("leaveDays", newTestLeave.getLeaveDays());
            flowVariablesService.setVariables(newTestLeave.getInstanceId(), variableMap);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        if (ObjectUtil.isNull(id)) {
            return false;
        }
        return this.removeById(id);
    }

    @Override
    public TestLeave getByIdSafe(Long id) {
        if (ObjectUtil.isNull(id)) {
            return null;
        }
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAndComplete(TestLeave testLeave) {

        Map<String, Object> variableMap = new HashMap<>();
        variableMap.put("leaveDays", testLeave.getLeaveDays());

        Long instanceId = flowInstanceService.startAndSubmit(testLeave.getId().toString(), "leave", variableMap);

        // 保存流程实例ID
        testLeave.setInstanceId(instanceId);
        this.updateById(testLeave);

    }
}
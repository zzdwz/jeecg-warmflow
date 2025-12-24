package org.jeecg.modules.test.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.test.domain.entity.TestLeave;
import org.jeecg.modules.test.domain.vo.TestLeaveVo;

import java.util.Map;

/**
 * TestLeave Service
 */
public interface ITestLeaveService extends IService<TestLeave> {

    /**
     * 分页查询 Vo（支持 QueryGenerator 参数与日期范围）
     */
    IPage<TestLeaveVo> pageListVo(TestLeaveVo testLeaveVo, Integer pageNo, Integer pageSize, Map<String, String[]> params);

    /** 新增 */
    void add(TestLeave testLeave);

    /** 编辑 */
    void edit(TestLeave testLeave);

    /** 删除 */
    boolean deleteById(Long id);

    /** 通过ID查询（含空值校验） */
    TestLeave getByIdSafe(Long id);

    /** 提交并完成 */
    void submitAndComplete(TestLeave testLeave);
}
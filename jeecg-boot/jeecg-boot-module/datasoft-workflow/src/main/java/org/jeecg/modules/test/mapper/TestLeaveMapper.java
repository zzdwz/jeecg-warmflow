package org.jeecg.modules.test.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.test.domain.entity.TestLeave;
import org.jeecg.modules.test.domain.vo.TestLeaveVo;

/**
 * TestLeave Mapper
 */
public interface TestLeaveMapper extends BaseMapper<TestLeave> {

    /**
     * 分页查询 Vo
     * 
     * @param page
     * @param queryWrapper
     * @return
     */
    IPage<TestLeaveVo> pageListVo(IPage<TestLeaveVo> page, @Param(Constants.WRAPPER) Wrapper<TestLeaveVo> queryWrapper);
}
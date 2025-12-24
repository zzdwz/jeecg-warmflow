package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.dromara.warm.flow.core.enums.PublishStatus;
import org.dromara.warm.flow.core.service.DefService;
import org.dromara.warm.flow.orm.entity.FlowDefinition;
import org.dromara.warm.flow.orm.mapper.FlowDefinitionMapper;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.domain.vo.FlowDefinitionVo;
import org.jeecg.modules.workflow.service.IFlowDefinitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
/**
 * 流程设计器-流程定义
 *
 * @author wz
 */
@ConditionalOnEnable
@Slf4j
@Service
public class FlowDefinitionServiceImpl extends ServiceImpl<FlowDefinitionMapper, FlowDefinition>
        implements IFlowDefinitionService {

    @Autowired
    private DefService defService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean add(FlowDefinition flowDefinition) {
        return defService.checkAndSave(flowDefinition);
    }

    @Override
    public IPage<FlowDefinitionVo> listPublishFlowDefinition(FlowDefinition flowDefinition, Integer pageNo,
            Integer pageSize) {
        LambdaQueryWrapper<FlowDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlowDefinition::getIsPublish, PublishStatus.PUBLISHED.getKey());
        if (StrUtil.isNotBlank(flowDefinition.getFlowName())) {
            wrapper.like(FlowDefinition::getFlowName, flowDefinition.getFlowName());
        }
        if (StrUtil.isNotBlank(flowDefinition.getFlowCode())) {
            wrapper.like(FlowDefinition::getFlowCode, flowDefinition.getFlowCode());
        }
        if (StrUtil.isNotBlank(flowDefinition.getCategory())) {
            wrapper.eq(FlowDefinition::getCategory, flowDefinition.getCategory());
        }
        Page<FlowDefinition> page = new Page<>(pageNo, pageSize);
        IPage<FlowDefinition> pageResult = this.page(page, wrapper);
        IPage<FlowDefinitionVo> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(),
                pageResult.getTotal());
        voPage.setRecords(BeanUtil.copyToList(pageResult.getRecords(), FlowDefinitionVo.class));
        return voPage;
    }

    @Override
    public IPage<FlowDefinitionVo> listUnPublishFlowDefinition(FlowDefinition flowDefinition, Integer pageNo, Integer pageSize) {
        LambdaQueryWrapper<FlowDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlowDefinition::getIsPublish, PublishStatus.UNPUBLISHED.getKey());
        if (StrUtil.isNotBlank(flowDefinition.getFlowName())) {
            wrapper.like(FlowDefinition::getFlowName, flowDefinition.getFlowName());
        }
        if (StrUtil.isNotBlank(flowDefinition.getFlowCode())) {
            wrapper.like(FlowDefinition::getFlowCode, flowDefinition.getFlowCode());
        }
        if (StrUtil.isNotBlank(flowDefinition.getCategory())) {
            wrapper.eq(FlowDefinition::getCategory, flowDefinition.getCategory());
        }

        Page<FlowDefinition> page = new Page<>(pageNo, pageSize);
        IPage<FlowDefinition> pageResult = this.page(page, wrapper);
        IPage<FlowDefinitionVo> voPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(),
                pageResult.getTotal());
        voPage.setRecords(BeanUtil.copyToList(pageResult.getRecords(), FlowDefinitionVo.class));
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean active(Long id, boolean active) {
        if (active){
            return defService.active(id);
        }else {
            return defService.unActive(id);
        }
    }

    @Override
    public boolean update(FlowDefinition flowDefinition) {
        return defService.updateById(flowDefinition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publish(Long id) {
        return defService.publish( id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unPublish(Long id) {
        return defService.unPublish(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        List<Long> ids = List.of(id);
        return defService.removeDef(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean copy(Long id) {
        return defService.copyDef( id);
    }
}
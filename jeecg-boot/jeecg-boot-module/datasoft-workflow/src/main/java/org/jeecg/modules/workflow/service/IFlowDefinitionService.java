package org.jeecg.modules.workflow.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.dromara.warm.flow.orm.entity.FlowDefinition;
import org.jeecg.modules.workflow.domain.vo.FlowDefinitionVo;

/**
 * 流程定义相关服务接口
 */
public interface IFlowDefinitionService extends IService<FlowDefinition> {
  /**
   * 添加流程定义
   * @param flowDefinition
   * @return
   */
   boolean add(FlowDefinition flowDefinition);

   /**
   * 获取已发布流程定义列表
   * @param flowDefinition
   * @param pageNo
   * @param pageSize
   * @return
   */
   IPage<FlowDefinitionVo> listPublishFlowDefinition(FlowDefinition flowDefinition, Integer pageNo,
                                                     Integer pageSize);

   /**
   * 获取未发布流程定义列表
   * @param flowDefinition
   * @param pageNo
   * @param pageSize
   * @return
   */
   IPage<FlowDefinitionVo> listUnPublishFlowDefinition(FlowDefinition flowDefinition, Integer pageNo, Integer pageSize);

   /**
   * 激活流程定义
   * @param id
   * @param active
   */
   boolean active(Long id, boolean  active);

   /**
   * 修改流程定义
   * @param flowDefinition
   */
   boolean update(FlowDefinition flowDefinition);

   /**
   * 发布流程定义
   * @param id
   */
   boolean publish(Long id);

   /**
   * 取消发布流程定义
   * @param id
   */
   boolean unPublish(Long id);

   /**
   * 删除流程定义
   * @param id
   */
   boolean delete(Long id);

   /**
   * 复制流程定义
   * @param id
   */
   boolean copy(Long id);
}
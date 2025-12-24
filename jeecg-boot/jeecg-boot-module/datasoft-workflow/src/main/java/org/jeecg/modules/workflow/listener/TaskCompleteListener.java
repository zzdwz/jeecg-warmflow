package org.jeecg.modules.workflow.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.dto.message.MessageDTO;
import org.jeecg.common.constant.enums.MessageTypeEnum;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.common.enums.TaskAssigneeEnum;
import org.jeecg.modules.workflow.domain.vo.FlowCopyVo;
import org.jeecg.modules.workflow.domain.vo.FlowTaskVo;
import org.jeecg.modules.workflow.listener.event.SendInSiteMessageEvent;
import org.jeecg.modules.workflow.service.ILookupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author wangzhen
 * @任务传递结束事件
 * @Date create in 2025-12-13 14-09
 */
@ConditionalOnEnable
@Slf4j
@Component
public class TaskCompleteListener {

    @Autowired
    ILookupService lookupService;

    @Autowired
    ISysBaseAPI sysBaseApi;

    /**
     * 监听发送站内消息事件
     * @param event
     */
    @EventListener(SendInSiteMessageEvent.class)
    public void sendInSiteMessage(SendInSiteMessageEvent event) {
        try {
            FlowTaskVo flowTaskVo = event.getFlowTaskVo();
            List<FlowCopyVo> users = flowTaskVo.getCopyList();
            if (CollUtil.isEmpty(users)) {
                return;
            }
            Set<String> toUserSet = new HashSet<>();
            for (FlowCopyVo user : users) {
                String assignee = user.getUserName();
                if (StrUtil.isBlank(assignee)) {
                    continue;
                }
                if (assignee.startsWith(TaskAssigneeEnum.ROLE.getCode())) {
                    String roleCode = assignee.substring(TaskAssigneeEnum.ROLE.getCode().length());
                    List<SysUser> list = lookupService.getUserListByRoleCode(roleCode);
                    if (CollUtil.isNotEmpty(list)) {
                        toUserSet.addAll(list.stream().map(SysUser::getUsername).collect(Collectors.toList()));
                    }
                } else if (assignee.startsWith(TaskAssigneeEnum.DEPT.getCode())) {
                    String orgCode = assignee.substring(TaskAssigneeEnum.DEPT.getCode().length());
                    List<SysUser> list = lookupService.getUserListByOrgCode(orgCode);
                    if (CollUtil.isNotEmpty(list)) {
                        toUserSet.addAll(list.stream().map(SysUser::getUsername).collect(Collectors.toList()));
                    }
                } else {
                    toUserSet.add(assignee);
                }
            }
            List<String> toUsers = new ArrayList<>(toUserSet);
            if (CollUtil.isEmpty(toUsers)){
                return;
            }
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

            MessageDTO messageDTO = new MessageDTO();
            messageDTO.setFromUser(loginUser.getRealname());
            messageDTO.setToUser(CollUtil.join(toUsers, ","));
            messageDTO.setToAll(false);
            messageDTO.setTemplateCode("task_copymsg_templete");
            messageDTO.setTitle("任务推送通知");
            messageDTO.setType(MessageTypeEnum.XT.getType());
            messageDTO.setIsMarkdown( true);

            Map msgMap = new HashMap();
            msgMap.put("ts_date", DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
            msgMap.put("ts_content", "[" + flowTaskVo.getFlowName() + "]" + " - [" + flowTaskVo.getNodeName()+"] 任务结束");
            messageDTO.setData(msgMap);
            sysBaseApi.sendTemplateMessage(messageDTO);

        } catch (Exception e) {
            log.error("发送站内消息失败", e);
        }

    }


}

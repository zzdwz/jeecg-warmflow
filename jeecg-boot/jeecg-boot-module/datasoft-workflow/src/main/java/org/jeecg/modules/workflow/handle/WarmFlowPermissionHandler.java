package org.jeecg.modules.workflow.handle;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.shiro.SecurityUtils;
import org.dromara.warm.flow.core.handler.PermissionHandler;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ConditionalOnEnable
@Component
public class WarmFlowPermissionHandler implements PermissionHandler {

    @Override
    public List<String> permissions() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        if (!(principal instanceof LoginUser)) {
            return CollUtil.newArrayList();
        }
        LoginUser user = (LoginUser) principal;
        List<String> list = new ArrayList<>();
        if (StrUtil.isNotBlank(user.getUsername())) {
            list.add(user.getUsername());
        }
        if (StrUtil.isNotBlank(user.getOrgCode())) {
            list.add("dept:" + user.getOrgCode());
        }
        if (StrUtil.isNotBlank(user.getRoleCode())) {
            List<String> roles = Arrays.asList(user.getRoleCode().split(SymbolConstant.COMMA));
            if (CollUtil.isNotEmpty(roles)) {
                for (String role : roles) {
                    if (StrUtil.isNotBlank(role)) {
                        list.add("role:" + role);
                    }
                }
            }
        }
        return list;
    }

    @Override
    public String getHandler() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        if (principal instanceof LoginUser) {
            LoginUser user = (LoginUser) principal;
            return user.getUsername();
        }
        return null;
    }
}


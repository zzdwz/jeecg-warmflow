package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.warm.flow.core.FlowEngine;
import org.dromara.warm.flow.core.utils.CollUtil;
import org.dromara.warm.flow.core.utils.ExpressionUtil;
import org.dromara.warm.flow.core.utils.StringUtils;
import org.dromara.warm.flow.ui.service.NodeExtService;
import org.dromara.warm.flow.ui.vo.NodeExt;
import org.jeecg.common.constant.SymbolConstant;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.system.service.ISysDictService;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.common.enums.*;
import org.jeecg.modules.workflow.domain.vo.ButtonPermissionVo;
import org.jeecg.modules.workflow.domain.vo.NodeExtVo;
import org.jeecg.modules.workflow.service.IFlwNodeExtService;
import org.jeecg.modules.workflow.utils.JsonUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 流程设计器-节点扩展属性
 *
 * @author wz
 */
@ConditionalOnEnable
@Slf4j
@RequiredArgsConstructor
@Service
public class FlwNodeExtServiceImpl implements NodeExtService, IFlwNodeExtService {

    /**
     * 存储不同 dictType 对应的配置信息
     */
    private static final Map<String, Map<String, Object>> CHILD_NODE_MAP;

    static {
        CHILD_NODE_MAP = Map.of(
                CopySettingEnum.class.getSimpleName(),
                Map.of(
                        "label", "抄送对象",
                        "type", 5,
                        "must", false,
                        "multiple", false,
                        "desc", "设置该节点的抄送办理人"),
                VariablesEnum.class.getSimpleName(),
                Map.of(
                        "label", "自定义参数",
                        "type", 2,
                        "must", false,
                        "multiple", false,
                        "desc", "节点执行时可设置自定义参数，多个参数以逗号分隔，如：key1=value1,key2=value2"),
                EarlyWarningTimeLimitEnum.class.getSimpleName(),
                Map.of(
                        "label", "预警时限(小时)",
                        "type", 1,
                        "must", false,
                        "multiple", false,
                        "desc", "设置任务预警时限"),
                OverdueTimeLimitEnum.class.getSimpleName(),
                Map.of(
                        "label", "超期时限(小时)",
                        "type", 1,
                        "must", false,
                        "multiple", false,
                        "desc", "设置任务超期时限"),
                IsApprovalFormEnum.class.getSimpleName(),
                Map.of(
                        "label", "是否审批表单",
                        "type", 4,
                        "must", false,
                        "multiple", false,
                        "desc", "设置该节点是否为审批表单"),
                ButtonPermissionEnum.class.getSimpleName(),
                Map.of(
                        "label", "权限按钮",
                        "type", 4,
                        "must", false,
                        "multiple", true,
                        "desc", "控制该节点的按钮权限"));
    }

    private final ISysDictService sysDictService;

    /**
     * 获取节点扩展属性
     *
     * @return 节点扩展属性列表
     */
    @Override
    public List<NodeExt> getNodeExt() {
        List<NodeExt> nodeExtList = new ArrayList<>();
        // 构建基础设置页面
        nodeExtList.add(buildNodeExt("wf_basic_tab", "基础设置", 1,
                List.of(IsApprovalFormEnum.class, EarlyWarningTimeLimitEnum.class, OverdueTimeLimitEnum.class,
                        CopySettingEnum.class, VariablesEnum.class)));
        // 构建按钮权限页面
        nodeExtList.add(buildNodeExt("wf_button_tab", "权限", 2,
                List.of(ButtonPermissionEnum.class)));

        /*
         * 使用数据字典进行配置
         * 构建“测试”页签，包含两个下拉框：性别（dictType=sex）与权限按钮（枚举）
         * nodeExtList.add(buildNodeExt("wf_test_tab", "测试", 2,
         * List.of(
         * buildChildNode("sex", "性别", false)
         * )));
         * 
         */
        return nodeExtList;
    }

    /**
     * 构建一个 `NodeExt` 对象
     *
     * @param code    唯一编码
     * @param name    名称（新页签时，作为页签名称）
     * @param type    节点类型（1: 基础设置，2: 新页签）
     * @param sources 数据来源（枚举类或字典类型）
     * @return 构建的 `NodeExt` 对象
     */
    @SuppressWarnings("unchecked cast")
    private NodeExt buildNodeExt(String code, String name, int type, List<Object> sources) {
        NodeExt nodeExt = new NodeExt();
        nodeExt.setCode(code);
        nodeExt.setType(type);
        nodeExt.setName(name);
        nodeExt.setChilds(sources.stream()
                .map(source -> {
                    if (source instanceof Class<?> clazz && NodeExtEnum.class.isAssignableFrom(clazz)) {
                        return buildChildNode((Class<? extends NodeExtEnum>) clazz);
                    } else if (source instanceof NodeExt.ChildNode cn) {
                        return cn;
                    }
                    return null;
                })
                .filter(ObjectUtil::isNotNull)
                .toList());
        return nodeExt;
    }

    /**
     * 根据枚举类型构建一个 `ChildNode` 对象
     *
     * @param enumClass 枚举类，必须实现 `NodeExtEnum` 接口
     * @return 构建的 `ChildNode` 对象
     */
    private NodeExt.ChildNode buildChildNode(Class<? extends NodeExtEnum> enumClass) {
        if (!enumClass.isEnum()) {
            return null;
        }
        String simpleName = enumClass.getSimpleName();
        NodeExt.ChildNode childNode = new NodeExt.ChildNode();
        Map<String, Object> map = CHILD_NODE_MAP.get(simpleName);
        // 编码，此json中唯
        childNode.setCode(simpleName);
        // label名称
        childNode.setLabel(Convert.toStr(map.get("label")));
        // 1：输入框 2：文本域 3：下拉框 4：选择框 5：用户选择器
        childNode.setType(Convert.toInt(map.get("type"), 1));
        // 是否必填
        childNode.setMust(Convert.toBool(map.get("must"), false));
        // 是否多选
        childNode.setMultiple(Convert.toBool(map.get("multiple"), true));
        // 描述
        childNode.setDesc(Convert.toStr(map.get("desc"), null));
        // 字典，下拉框和复选框时用到
        childNode.setDict(Arrays.stream(enumClass.getEnumConstants())
                .map(NodeExtEnum.class::cast)
                .map(x -> new NodeExt.DictItem(x.getLabel(), x.getValue(), x.isSelected())).toList());
        return childNode;
    }

    /**
     * 根据字典类型与自定义标签构建 ChildNode
     */

    private NodeExt.ChildNode buildChildNode(String dictType, String label, boolean multiple) {
        List<DictModel> dictItems = sysDictService.queryEnableDictItemsByCode(dictType);
        if (dictItems == null) {
            return null;
        }
        NodeExt.ChildNode childNode = new NodeExt.ChildNode();
        childNode.setCode(dictType);
        childNode.setLabel(label);
        childNode.setType(3);
        childNode.setMust(false);
        childNode.setMultiple(multiple);
        childNode.setDesc(null);
        childNode.setDict(dictItems.stream()
                .map(x -> new NodeExt.DictItem(x.getText(), x.getValue(), false))
                .toList());
        return childNode;
    }

    /**
     * 按逗号分割字符串，但保留 #{...} 表达式和字符串常量中的逗号
     */
    private static List<String> spelSmartSplit(String str) {
        List<String> result = new ArrayList<>();
        if (str == null || str.trim().isEmpty()) {
            return result;
        }

        StringBuilder token = new StringBuilder();
        // #{...} 的嵌套深度
        int depth = 0;
        // 是否在字符串常量中（" 或 '）
        boolean inString = false;
        // 当前字符串引号类型
        char stringQuote = 0;

        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);

            // 检测进入 SpEL 表达式 #{...}
            if (!inString && c == '#' && depth == 0 && checkNext(str, i, '{')) {
                depth++;
                token.append("#{");
                // 跳过 {
                i++;
                continue;
            }

            // 在表达式中遇到 { 或 } 改变嵌套深度
            if (!inString && depth > 0) {
                if (c == '{') {
                    depth++;
                } else if (c == '}') {
                    depth--;
                }
                token.append(c);
                continue;
            }

            // 检测字符串开始/结束
            if (depth > 0 && (c == '"' || c == '\'')) {
                if (!inString) {
                    inString = true;
                    stringQuote = c;
                } else if (stringQuote == c) {
                    inString = false;
                }
                token.append(c);
                continue;
            }

            // 外层逗号才分割
            if (c == ',' && depth == 0 && !inString) {
                String part = token.toString().trim();
                if (!part.isEmpty()) {
                    result.add(part);
                }
                token.setLength(0);
                continue;
            }

            token.append(c);
        }

        // 添加最后一个
        String part = token.toString().trim();
        if (!part.isEmpty()) {
            result.add(part);
        }

        return result;
    }

    private static boolean checkNext(String str, int index, char expected) {
        return index + 1 < str.length() && str.charAt(index + 1) == expected;
    }

    @Override
    public NodeExtVo parseNodeExt(String ext, Map<String, Object> variable) {
        NodeExtVo nodeExtVo = new NodeExtVo();

        // 解析 JSON 为 Dict 列表
        List<Dict> nodeExtMap = JsonUtils.parseArrayMap(ext);
        if (ObjectUtil.isEmpty(nodeExtMap)) {
            return nodeExtVo;
        }

        for (Dict nodeExt : nodeExtMap) {
            String code = nodeExt.getStr("code");
            String value = nodeExt.getStr("value");

            if (ButtonPermissionEnum.class.getSimpleName().equals(code)) {
                // 解析按钮权限
                // 将 value 拆分为 Set<String>，便于精确匹配
                Set<String> buttonSet = StringUtils.str2Set(value, SymbolConstant.COMMA);

                // 获取按钮字典配置
                NodeExt.ChildNode childNode = buildChildNode(ButtonPermissionEnum.class);

                // 构建 ButtonPermissionVo 列表
                List<ButtonPermissionVo> buttonList = Optional.ofNullable(childNode)
                        .map(NodeExt.ChildNode::getDict)
                        .orElse(List.of())
                        .stream()
                        .map(dict -> new ButtonPermissionVo(dict.getValue(), dict.getLabel(),
                                buttonSet.contains(dict.getValue())))
                        .toList();

                nodeExtVo.setButtonPermissions(buttonList);

            } else if (CopySettingEnum.class.getSimpleName().equals(code)) {
                List<String> permissions = spelSmartSplit(value).stream()
                        .map(s -> {
                            List<String> result = ExpressionUtil.evalVariable(s, variable);
                            if (CollUtil.isNotEmpty(result)) {
                                return result;
                            }
                            return Collections.singletonList(s);
                        }).filter(Objects::nonNull)
                        .flatMap(List::stream)
                        .distinct()
                        .collect(Collectors.toList());
                List<String> copySettings = FlowEngine.permissionHandler().convertPermissions(permissions);
                // 解析抄送对象 ID 集合
                nodeExtVo.setCopySettings(new HashSet<>(copySettings));

            } else if (VariablesEnum.class.getSimpleName().equals(code)) {
                // 解析自定义参数
                // 将 key=value 字符串拆分为 Map
                Map<String, String> variables = StrUtil.split(value, ",", true, true).stream()
                        .map(s -> StrUtil.splitToArray(s, "="))
                        .filter(arr -> arr.length == 2)
                        .collect(Collectors.toMap(arr -> arr[0], arr -> arr[1]));
                nodeExtVo.setVariables(variables);
            } else if (IsApprovalFormEnum.class.getSimpleName().equals(code)) {
                // 解析是否审批表单
                nodeExtVo.setIsApprovalForm(value);
            } else if (EarlyWarningTimeLimitEnum.class.getSimpleName().equals(code)) {
                // 解析预警时限
                if (StrUtil.isNotBlank(value)) {
                    nodeExtVo.setEarlyWarningTimeLimit(value);
                }
            } else if (OverdueTimeLimitEnum.class.getSimpleName().equals(code)) {
                // 解析超期时限
                if (StrUtil.isNotBlank(value)) {
                    nodeExtVo.setOverdueTimeLimit(value);
                }
            } else {
                // 未知扩展类型，记录日志
                log.warn("未知扩展类型：code={}, value={}", code, value);
            }
        }
        return nodeExtVo;
    }
}

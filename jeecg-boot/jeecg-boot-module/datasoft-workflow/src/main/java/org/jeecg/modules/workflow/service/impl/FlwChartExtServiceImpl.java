package org.jeecg.modules.workflow.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.warm.flow.core.dto.DefJson;
import org.dromara.warm.flow.core.dto.NodeJson;
import org.dromara.warm.flow.core.dto.PromptContent;
import org.dromara.warm.flow.core.enums.NodeType;
import org.dromara.warm.flow.core.utils.MapUtil;
import org.dromara.warm.flow.core.utils.StreamUtils;
import org.dromara.warm.flow.orm.entity.FlowHisTask;
import org.dromara.warm.flow.orm.mapper.FlowHisTaskMapper;
import org.dromara.warm.flow.ui.service.ChartExtService;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.system.entity.SysDepart;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.service.ISysDictService;
import org.jeecg.modules.workflow.common.ConditionalOnEnable;
import org.jeecg.modules.workflow.service.ILookupService;
import org.jeecg.modules.workflow.utils.DateUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 流程图提示信息
 *
 * @author AprilWind
 */
@ConditionalOnEnable
@Slf4j
@RequiredArgsConstructor
@Service
public class FlwChartExtServiceImpl implements ChartExtService {

        private final ISysDictService dictService;
        private final FlowHisTaskMapper flowHisTaskMapper;
        private final ILookupService lookupService;

        @Value("${warm-flow.node-tooltip:true}")
        private boolean nodeTooltip;

        // 对应 RuoYi 的 FlowConstant.WF_TASK_STATUS，这里定义为常量，请确保字典中有此编码
        private static final String WF_TASK_STATUS = "wf_flow_status";

        /**
         * 设置流程图提示信息
         *
         * @param defJson 流程定义json对象
         */
        @Override
        public void execute(DefJson defJson) {
                // 配置关闭，直接返回，不渲染悬浮窗
                if (!nodeTooltip) {
                        return;
                }

                // 根据流程实例ID查询所有相关的历史任务列表
                List<FlowHisTask> flowHisTasks = this.getHisTaskGroupedByNode(defJson.getInstance().getId());
                if (CollUtil.isEmpty(flowHisTasks)) {
                        return;
                }

                // 按节点编号（nodeCode）对历史任务进行分组
                Map<String, List<FlowHisTask>> groupedByNode = StreamUtils.groupByKey(flowHisTasks,
                                FlowHisTask::getNodeCode);

                // 批量查询所有审批人的用户信息
                // Jeecg 用户 ID 为 String 类型
                List<String> userIds = flowHisTasks.stream()
                                .map(FlowHisTask::getApprover)
                                .filter(StrUtil::isNotBlank)
                                .distinct()
                                .collect(Collectors.toList());

                List<SysUser> userList = CollUtil.isNotEmpty(userIds)
                                ? lookupService.listUsersByUsernames(String.join(",", userIds))
                                : Collections.emptyList();

                // 将查询到的用户列表转换为以用户ID为key的映射
                Map<String, SysUser> userMap = userList.stream()
                                .collect(Collectors.toMap(SysUser::getUsername, Function.identity(), (k1, k2) -> k1));

                // 批量查询部门信息 (通过 orgCode)
                Set<String> orgCodes = userList.stream()
                                .map(SysUser::getOrgCode)
                                .filter(StrUtil::isNotBlank)
                                .collect(Collectors.toSet());

                Map<String, String> deptMap = new HashMap<>();
                if (CollUtil.isNotEmpty(orgCodes)) {
                        List<SysDepart> departList = lookupService.listDepartsByOrgCodes(String.join(",", orgCodes));
                        deptMap = departList.stream()
                                        .collect(Collectors.toMap(SysDepart::getOrgCode, SysDepart::getDepartName,
                                                        (k1, k2) -> k1));
                }

                // 获取数据字典
                List<DictModel> dictModels = dictService.queryDictItemsByCode(WF_TASK_STATUS);
                Map<String, String> dictType = dictModels.stream()
                                .collect(Collectors.toMap(DictModel::getValue, DictModel::getText, (k1, k2) -> k1));

                for (NodeJson nodeJson : defJson.getNodeList()) {
                        List<FlowHisTask> taskList = groupedByNode.get(nodeJson.getNodeCode());
                        if (CollUtil.isEmpty(taskList)) {
                                continue;
                        }

                        // 按审批人分组去重，保留最新处理记录，最终转换成 List
                        List<FlowHisTask> latestPerApprover = taskList.stream()
                                        .collect(Collectors.collectingAndThen(
                                                        Collectors.toMap(
                                                                        FlowHisTask::getApprover,
                                                                        Function.identity(),
                                                                        (oldTask, newTask) -> newTask.getUpdateTime()
                                                                                        .after(oldTask.getUpdateTime())
                                                                                                        ? newTask
                                                                                                        : oldTask,
                                                                        LinkedHashMap::new),
                                                        map -> new ArrayList<>(map.values())));

                        // 处理当前节点的扩展信息
                        this.processNodeExtInfo(nodeJson, latestPerApprover, userMap, deptMap, dictType);
                }
        }

        /**
         * 初始化流程图提示信息
         *
         * @param defJson 流程定义json对象
         */
        @Override
        public void initPromptContent(DefJson defJson) {
                // 配置关闭，直接返回，不渲染悬浮窗
                if (!nodeTooltip) {
                        return;
                }

                defJson.setTopText("流程名称: " + defJson.getFlowName());
                defJson.getNodeList().forEach(nodeJson -> {
                        nodeJson.setPromptContent(
                                        new PromptContent()
                                                        // 提示信息
                                                        .setInfo(
                                                                        CollUtil.newArrayList(
                                                                                        new PromptContent.InfoItem()
                                                                                                        .setPrefix("任务名称: ")
                                                                                                        .setContent(nodeJson
                                                                                                                        .getNodeName())
                                                                                                        .setContentStyle(
                                                                                                                        Map.of(
                                                                                                                                        "border",
                                                                                                                                        "1px solid #d1e9ff",
                                                                                                                                        "backgroundColor",
                                                                                                                                        "#e8f4ff",
                                                                                                                                        "padding",
                                                                                                                                        "4px 8px",
                                                                                                                                        "borderRadius",
                                                                                                                                        "4px"))
                                                                                                        .setRowStyle(Map.of(
                                                                                                                        "fontWeight",
                                                                                                                        "bold",
                                                                                                                        "margin",
                                                                                                                        "0 0 6px 0",
                                                                                                                        "padding",
                                                                                                                        "0 0 8px 0",
                                                                                                                        "borderBottom",
                                                                                                                        "1px solid #ccc"))))
                                                        // 弹窗样式
                                                        .setDialogStyle(MapUtil.mergeAll(
                                                                        "position", "absolute",
                                                                        "backgroundColor", "#fff",
                                                                        "border", "1px solid #ccc",
                                                                        "borderRadius", "4px",
                                                                        "boxShadow", "0 2px 8px rgba(0, 0, 0, 0.15)",
                                                                        "padding", "8px 12px",
                                                                        "fontSize", "14px",
                                                                        "zIndex", "1000",
                                                                        "maxWidth", "500px",
                                                                        "maxHeight", "400px",
                                                                        "overflowY", "auto",
                                                                        "overflowX", "hidden",
                                                                        "color", "#333",
                                                                        "pointerEvents", "auto",
                                                                        "scrollbarWidth", "thin")));
                });
        }

        /**
         * 处理节点的扩展信息，构建用于流程图悬浮提示的内容
         *
         * @param nodeJson 当前流程节点对象，包含节点基础信息和提示内容容器
         * @param taskList 当前节点关联的历史审批任务列表，用于生成提示信息
         * @param userMap  用户信息映射表，key 为用户ID，value 为用户对象
         * @param deptMap  部门信息映射表，key 为OrgCode，value 为部门名称
         * @param dictType 数据字典映射表，key 为字典项编码，value 为对应显示值
         */
        private void processNodeExtInfo(NodeJson nodeJson, List<FlowHisTask> taskList, Map<String, SysUser> userMap,
                        Map<String, String> deptMap, Map<String, String> dictType) {

                // 获取节点提示内容对象中的 info 列表，用于追加提示项
                List<PromptContent.InfoItem> info = nodeJson.getPromptContent().getInfo();

                // 遍历所有任务记录，构建提示内容
                for (FlowHisTask task : taskList) {
                        SysUser sysUser = userMap.get(task.getApprover());
                        if (ObjectUtil.isEmpty(sysUser)) {
                                continue;
                        }

                        // 查询用户所属部门名称
                        String deptName = deptMap.getOrDefault(sysUser.getOrgCode(), "");

                        // 添加标题项，如：👤 张三（市场部）
                        String prefix = StrUtil.format("👥 {}（{}）", sysUser.getRealname(), deptName);
                        info.add(new PromptContent.InfoItem()
                                        .setPrefix(prefix)
                                        .setPrefixStyle(Map.of(
                                                        "fontWeight", "bold",
                                                        "fontSize", "15px",
                                                        "color", "#333"))
                                        .setRowStyle(Map.of(
                                                        "margin", "8px 0",
                                                        "borderBottom", "1px dashed #ccc")));

                        // 添加具体信息项：账号、耗时、时间
                        info.add(buildInfoItem("用户账号", sysUser.getUsername()));
                        // 注意：task.getFlowStatus() 可能是 Integer，需要转 String
                        String statusVal = Convert.toStr(task.getFlowStatus());
                        info.add(buildInfoItem("办理状态", dictType.getOrDefault(statusVal, statusVal)));
                        info.add(buildInfoItem("办理耗时",
                                        DateUtils.getTimeDifference(task.getUpdateTime(), task.getCreateTime())));
                        info.add(buildInfoItem("办理时间", org.jeecg.common.util.DateUtils.date2Str(task.getUpdateTime(),
                                        org.jeecg.common.util.DateUtils.datetimeFormat.get())));
                        if (StrUtil.isNotBlank(task.getMessage())) {
                                info.add(buildInfoItem("处理原因", task.getMessage()));
                        }

                }
        }

        /**
         * 构建单条提示内容对象 InfoItem，用于悬浮窗显示（key: value）
         *
         * @param key   字段名（作为前缀）
         * @param value 字段值
         * @return 提示项对象
         */
        private PromptContent.InfoItem buildInfoItem(String key, String value) {
                return new PromptContent.InfoItem()
                                // 前缀
                                .setPrefix(key + ": ")
                                // 前缀样式
                                .setPrefixStyle(Map.of(
                                                "textAlign", "right",
                                                "color", "#444",
                                                "userSelect", "none",
                                                "display", "inline-block",
                                                "width", "100px",
                                                "paddingRight", "8px",
                                                "fontWeight", "500",
                                                "fontSize", "14px",
                                                "lineHeight", "24px",
                                                "verticalAlign", "middle"))
                                // 内容
                                .setContent(value)
                                // 内容样式
                                .setContentStyle(Map.of(
                                                "backgroundColor", "#f7faff",
                                                "color", "#005cbf",
                                                "padding", "4px 8px",
                                                "fontSize", "14px",
                                                "borderRadius", "4px",
                                                "whiteSpace", "normal",
                                                "border", "1px solid #d0e5ff",
                                                "userSelect", "text",
                                                "lineHeight", "20px"))
                                // 行样式
                                .setRowStyle(Map.of(
                                                "color", "#222",
                                                "alignItems", "center",
                                                "display", "flex",
                                                "marginBottom", "6px",
                                                "fontWeight", "400",
                                                "fontSize", "14px"));
        }

        /**
         * 根据流程实例ID获取历史任务列表
         *
         * @param instanceId 流程实例ID
         * @return 历史任务列表
         */
        public List<FlowHisTask> getHisTaskGroupedByNode(Long instanceId) {
                LambdaQueryWrapper<FlowHisTask> wrapper = Wrappers.lambdaQuery();
                wrapper.eq(FlowHisTask::getInstanceId, instanceId)
                                .eq(FlowHisTask::getNodeType, NodeType.BETWEEN.getKey())
                                .orderByDesc(FlowHisTask::getUpdateTime);
                return flowHisTaskMapper.selectList(wrapper);
        }

}

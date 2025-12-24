<template>
  <div class="flex flex-col size-full bg-white">
    <!-- Top Button Bar -->
    <div class="flex justify-between items-center p-2 border-b shrink-0">
      <div class="flex items-center px-2">
        <div class="flex items-center text-[#1890ff] font-bold">
          <ClusterOutlined class="mr-2" />
          <span>{{ taskInfo.flowName }}</span>
        </div>
        <RightOutlined class="mx-3 text-xs text-gray-400" />
        <div class="flex items-center text-[#1890ff] font-bold">
          <FormOutlined class="mr-2" />
          <span>{{ taskInfo.nodeName }}</span>
        </div>
      </div>
      <div class="flex items-center space-x-2">
        <a-button type="primary" :loading="loading" @click="handlePass">提交</a-button>
        <a-button @click="handleBack">返回</a-button>

        <a-divider type="vertical" class="h-6 bg-gray-300 mx-2" v-if="hasAnyPermission" />

        <!-- Dynamic Permission Buttons -->
        <template v-for="btn in permissionButtons" :key="btn.code">
          <a-button @click="handleBtnClick(btn.code)">{{ btn.label }}</a-button>
        </template>
      </div>
    </div>

    <!-- Form Container -->
    <div class="flex-1 overflow-hidden p-4 relative">
      <a-tabs v-model:activeKey="activeKey" class="size-full bg-white">
        <a-tab-pane key="1" tab="任务详情" class="size-full overflow-auto">
          <div class="size-full" style="border: 1px solid #bd1616">
            <component
              :is="renderedComponent"
              ref="formRef"
              :taskId="taskRecord.id"
              :businessId="taskRecord.businessId"
              :instanceId="taskRecord.instanceId"
              :innerForm="props.activeComp"
            />
          </div>
        </a-tab-pane>
        <a-tab-pane key="history" tab="审批历史" v-if="taskInfo.isApprovalForm === '1'" class="size-full overflow-auto">
          <HisApprove :taskId="taskRecord.id" :businessId="taskRecord.businessId" :instanceId="taskRecord.instanceId" />
        </a-tab-pane>
        <a-tab-pane key="2" tab="流程进度">
          <div class="size-full overflow-hidden">
            <FlowPreview ref="flowPreviewRef" :instance-id="taskInfo.instanceId" />
          </div>
        </a-tab-pane>
      </a-tabs>
    </div>
    <!-- Generic Reason Modal -->
    <ReasonModal v-model:visible="reasonModalVisible" :title="reasonModalTitle" :loading="loading" @ok="handleReasonSubmit" />
  </div>
</template>

<script lang="ts" setup>
  import { ref, computed, onMounted, watch } from 'vue';
  import { passTask, rejectTask, getTask, terminateFlow } from './task.api';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { Divider, Tabs, TabPane, Modal } from 'ant-design-vue';
  import { ClusterOutlined, RightOutlined, FormOutlined } from '@ant-design/icons-vue';
  import { useUserStoreWithOut } from '/@/store/modules/user';
  import FlowPreview from '../processView/flow-preview.vue';
  import ReasonModal from './components/ReasonModal.vue';
  import Approve from '/@/views/workflow/approve/Approve.vue';
  import HisApprove from '/@/views/workflow/approve/HisApprove.vue';

  const props = defineProps({
    taskRecord: { type: Object, required: true },
    activeComp: { type: Object, required: true },
  });

  const emit = defineEmits(['back', 'success']);
  const { createMessage } = useMessage();
  const ADivider = Divider;
  const ATabs = Tabs;
  const ATabPane = TabPane;
  const userStore = useUserStoreWithOut();

  const formRef = ref<any>(null);
  const flowPreviewRef = ref<any>(null);
  const loading = ref(false);
  const permissionButtons = ref<any[]>([]);
  const taskInfo = ref<any>(props.taskRecord || {});
  const activeKey = ref('1');
  const renderedComponent = ref<any>(props.activeComp);

  // 通用原因对话框状态
  const reasonModalVisible = ref(false);
  const reasonModalTitle = ref('');
  const reasonAction = ref<((reason: string) => Promise<void>) | null>(null);

  onMounted(async () => {
    if (props.taskRecord?.id) {
      try {
        const res = await getTask({ taskId: props.taskRecord.id });
        if (res) {
          taskInfo.value = res;

          // 根据 isApprovalForm 判断是否显示审批表单
          if (res.isApprovalForm === '1') {
            renderedComponent.value = Approve;
          } else {
            renderedComponent.value = props.activeComp;
          }

          if (res.buttonList) {
            permissionButtons.value = res.buttonList
              .filter((btn) => btn.show) //过滤掉不显示的按钮
              .map((btn) => ({
                code: btn.code, // Pass code as parameter
                label: btn.value, // Display value
                ...btn,
              }));
          }
        }
      } catch (e) {
        console.error('Failed to fetch task details:', e);
      }
    }
  });

  const hasAnyPermission = computed(() => permissionButtons.value.length > 0);

  watch(activeKey, (key) => {
    if (key === '2') {
      setTimeout(() => {
        flowPreviewRef.value?.adaptive?.();
      }, 200);
    }
  });

  function handleBack() {
    emit('back');
  }

  function handleBtnClick(key: string) {
    if (key === 'back') {
      handleReject();
    } else if (key === 'termination') {
      handleTermination();
    } else {
      createMessage.info(`点击了 ${key} (功能暂未实现)`);
    }
  }

  // 通用原因提交处理
  async function handleReasonSubmit(reason: string) {
    if (reasonAction.value) {
      await reasonAction.value(reason);
    }
  }

  function handleReject() {
    Modal.confirm({
      title: '确认退回',
      content: '确定要退回当前任务吗？',
      okText: '确认',
      cancelText: '取消',
      onOk: () => {
        reasonModalTitle.value = '确认退回';
        reasonAction.value = async (reason) => {
          try {
            loading.value = true;
            const res = await rejectTask({
              taskId: props.taskRecord.id,
              message: reason,
              variable: {},
            });

            if (res.data && (res.data.code === 200 || res.data.success)) {
              createMessage.success('退回成功');
              reasonModalVisible.value = false;
              emit('success');
            } else {
              createMessage.warning(res.data?.message || '退回失败');
            }
          } catch (e: any) {
            console.error(e);
          } finally {
            loading.value = false;
          }
        };
        reasonModalVisible.value = true;
      },
    });
  }

  function handleTermination() {
    Modal.confirm({
      title: '确认终止',
      content: '确定要终止当前流程吗？',
      okText: '确认',
      cancelText: '取消',
      onOk: () => {
        reasonModalTitle.value = '终止流程';
        reasonAction.value = async (reason) => {
          try {
            loading.value = true;
            const res = await terminateFlow({
              instanceId: taskInfo.value.instanceId,
              message: reason,
              variable: {},
            });

            if (res.data && (res.data.code === 200 || res.data.success)) {
              createMessage.success('终止成功');
              reasonModalVisible.value = false;
              emit('success');
            } else {
              createMessage.warning(res.data?.message || '终止失败');
            }
          } catch (e: any) {
            console.error(e);
          } finally {
            loading.value = false;
          }
        };
        reasonModalVisible.value = true;
      },
    });
  }

  async function handlePass() {
    if (!formRef.value) return;

    // Check if pass method exists
    if (!formRef.value.processPass) {
      createMessage.warning('表单组件缺少 processPass 方法');
      return;
    }

    try {
      loading.value = true;
      // Call form's pass method
      // Expecting boolean or Promise<boolean>
      const result = await formRef.value.processPass();

      if (result === true) {
        // Call backend
        const res = await passTask({
          taskId: props.taskRecord.id,
          message: '任务处理', // Default message
          variable: {},
        });

        if (res.data && (res.data.code === 200 || res.data.success)) {
          createMessage.success('办理成功');
          emit('success');
        } else {
          createMessage.warning(res.data?.message || '办理失败');
        }
      } else {
        // Form validation failed or returned false
        createMessage.warning('请检查表单填写');
      }
    } catch (e: any) {
      console.error(e);
      // createMessage.error(e.message || '办理失败');
    } finally {
      loading.value = false;
    }
  }
</script>
<style scoped>
  :deep(.ant-tabs-content-holder) {
    display: flex;
    flex-direction: column;
    flex: 1;
    overflow: hidden;
  }

  :deep(.ant-tabs-content) {
    flex: 1;
    height: 100%;
  }

  :deep(.ant-tabs) {
    display: flex;
    flex-direction: column;
    height: 100%;
  }
</style>

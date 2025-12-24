<template>
  <div class="size-full">
    <div v-if="!processing" class="size-full">
      <BasicTable @register="registerTable">
        <template #instanceId="{ text, record }">
          <div style="display: flex; align-items: center; justify-content: center">
            <Tooltip
              v-if="record.lockBy && userStore.getUserInfo?.username && record.lockBy !== userStore.getUserInfo?.username"
              :title="`当前任务被【 ${record.lockBy_dictText} 】锁定`"
            >
              <LockOutlined style="color: red; margin-right: 5px" />
            </Tooltip>
            <span>{{ text }}</span>
          </div>
        </template>
        <template #flowStatus="{ record, text }">
          <span class="cursor-pointer" @click="handlePreview(record)">
            <a-tag :color="getFlowStatusColor(record.flowStatus)">{{ text }}</a-tag>
          </span>
        </template>
        <template #processedBys="{ text }">
          <div class="processedBys-tags">
            <template v-for="(item, idx) in parseProcessedBys(text)" :key="item.label + item.color + '-' + idx">
              <a-tag class="processedBys-tag" :color="item.color">{{ item.label }}</a-tag>
              <span v-if="(idx + 1) % 3 === 0" class="processedBys-break"></span>
            </template>
          </div>
        </template>
        <template #action="{ record }">
          <TableAction :actions="getTableAction(record)" />
        </template>
      </BasicTable>
    </div>
    <div v-else class="size-full">
      <TaskHandle :task-record="activeRecord" :active-comp="activeComp" @back="handleBack" @success="handleSuccess" />
    </div>
    <BasicModal @register="registerPreviewModal" title="流程进度" width="800px" :footer="null" :defaultFullscreen="true">
      <div style="height: 100%">
        <FlowPreview v-if="previewInstanceId" :instance-id="previewInstanceId" />
      </div>
    </BasicModal>
  </div>
</template>

<script lang="ts" name="workFlow-myTodo" setup>
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { getMyTodo, passTask, checkAndLock, unlock } from './task.api';
  import { columns, searchFormSchema } from './task.data';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { ref, defineAsyncComponent } from 'vue';
  import TaskHandle from './TaskHandle.vue';
  import { useUserStore } from '/@/store/modules/user';
  import { LockOutlined } from '@ant-design/icons-vue';
  import { Tooltip } from 'ant-design-vue';
  import FlowPreview from '../processView/flow-preview.vue';
  import { getFlowStatusColor } from '../utils/flowUtils';
  import { useModal, BasicModal } from '/@/components/Modal';

  const viewModules = import.meta.glob('/src/views/**/*.{vue,tsx}');
  const userStore = useUserStore();

  const [registerTable, { reload }] = useTable({
    api: getMyTodo,
    columns,
    formConfig: {
      labelWidth: 120,
      schemas: searchFormSchema,
      actionColOptions: {
        span: 6,
        style: { paddingLeft: '20px' },
      },
    },
    canResize: true,
    useSearchForm: true,
    showTableSetting: true,
    pagination: {
      pageSize: 20,
      pageSizeOptions: ['10', '20', '30', '40'],
    },
    scroll: { x: 'max-content' },

    bordered: true,
    rowClassName: (record) => {
      const now = new Date().getTime();
      const earlyWarningTime = record.earlyWarningTime ? new Date(record.earlyWarningTime).getTime() : 0;
      const overdueTime = record.overdueTime ? new Date(record.overdueTime).getTime() : 0;

      if (overdueTime > 0 && now >= overdueTime) {
        return 'row-overdue';
      }
      if (earlyWarningTime > 0 && now >= earlyWarningTime) {
        return 'row-warning';
      }
      return '';
    },
    showIndexColumn: false,
    actionColumn: {
      width: 180,
      title: '操作',
      dataIndex: 'action',
      slots: { customRender: 'action' },
      fixed: 'right',
    },
  });

  const processing = ref(false);
  const activeComp = ref<any>(null);
  const activeRecord = ref<Recordable | null>(null);
  const { createMessage } = useMessage();
  const [registerPreviewModal, { openModal: openPreviewModal }] = useModal();
  const previewInstanceId = ref('');

  function parseProcessedBys(text?: string | string[]) {
    const arr = Array.isArray(text) ? text : (text || '').split(/[,]/);
    return arr
      .map((s) => s.trim())
      .filter((s) => !!s)
      .map((s) => {
        let color = 'green';
        let label = s;
        if (/^dept:/i.test(s)) {
          color = 'purple';
          label = s.replace(/^dept:/i, '').trim();
        } else if (/^role:/i.test(s)) {
          color = 'orange';
          label = s.replace(/^role:/i, '').trim();
        }
        return { label, color };
      });
  }

  function getTableAction(record: Recordable) {
    const actions: any[] = [
      {
        label: '办理',
        onClick: handleProcess.bind(null, record),
      },
    ];

    // 解锁按钮显示条件：lockBy 有值且等于当前登录用户名
    const currentUsername = userStore.getUserInfo?.username;
    if (record.lockBy && currentUsername && record.lockBy === currentUsername) {
      actions.push({
        label: '解锁',
        popConfirm: {
          title: '确认解锁该任务？',
          confirm: handleUnlock.bind(null, record),
        },
      });
    }

    return actions;
  }

  async function handleUnlock(record: Recordable) {
    try {
      const res = await unlock({ taskId: record.id });
      if (res.data && (res.data.code === 200 || res.data.success)) {
        createMessage.success('解锁成功');
        reload();
      } else {
        createMessage.warning('解锁失败');
      }
    } catch (e) {
      console.error(e);
    }
  }

  function handlePreview(record: Recordable) {
    if (record.instanceId) {
      previewInstanceId.value = record.instanceId;
      openPreviewModal(true);
    } else {
      createMessage.warning('流程实例ID不存在');
    }
  }

  function resolveCompByFormPath(fp?: string) {
    const path = (fp || '').trim();
    if (!path) return null;
    const base = '/src/views' + (path.startsWith('/') ? path : '/' + path);
    const vueKey = base + '.vue';
    const tsxKey = base + '.tsx';
    const loader = (viewModules as any)[vueKey] || (viewModules as any)[tsxKey];
    if (!loader) return null;
    return defineAsyncComponent(loader);
  }

  async function handleProcess(record: Recordable) {
    const res = await checkAndLock({ taskId: record.id });
    if (res.data && (res.data.code === 200 || res.data.success)) {
      const comp = resolveCompByFormPath(record.formPath);
      if (!comp) {
        createMessage.warning('找不到表单页面：' + (record.formPath || ''));
        return;
      }
      activeComp.value = comp;
      activeRecord.value = record;
      processing.value = true;
    } else {
      createMessage.warning(res.data.message);
      return;
    }
  }

  async function handleBack() {
    if (activeRecord.value) {
      // 尝试解锁（忽略错误，因为任务可能已完成）
      try {
        await unlock({ taskId: activeRecord.value.id });
      } catch (e) {
        // ignore
      }
    }
    processing.value = false;
    activeComp.value = null;
    activeRecord.value = null;
    reload();
  }

  function handleSuccess() {
    handleBack();
  }
</script>

<style scoped>
  .processedBys-tags {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 8px 8px;
  }
  .processedBys-tag {
    margin: 0;
  }
  .processedBys-break {
    flex-basis: 100%;
    height: 0;
  }

  :deep(.row-warning) {
    background-color: #fffbe6; /* 浅黄色 */
  }
  :deep(.row-overdue) {
    background-color: #fff1f0; /* 浅红色 */
  }
</style>

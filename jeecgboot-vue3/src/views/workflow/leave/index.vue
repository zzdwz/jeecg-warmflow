<template>
  <BasicTable @register="registerTable">
    <template #tableTitle>
      <a-button type="primary" @click="handleCreate">新增申请</a-button>
    </template>
    <template #flowStatus="{ record, text }">
      <span v-if="record.flowStatus !== 'draft' && !!record.instanceId" class="cursor-pointer" @click="handlePreview(record)">
        <a-tag :color="getFlowStatusColor(record.flowStatus)">{{ text }}</a-tag>
      </span>
      <a-tag v-else :color="getFlowStatusColor(record.flowStatus)">{{ text || '未提交' }}</a-tag>
    </template>
  </BasicTable>

  <LeaveModal @register="registerModal" @success="reload" />
  <BasicModal @register="registerPreviewModal" title="流程进度" width="800px" :footer="null" :defaultFullscreen="true">
    <div style="height: 100%">
      <FlowPreview v-if="previewInstanceId" :instance-id="previewInstanceId" />
    </div>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { h, ref } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { BasicTable, useTable, TableAction } from '/@/components/Table';
  import { useModal, BasicModal } from '/@/components/Modal';
  import { Tag } from 'ant-design-vue';
  import FlowPreview from '../processView/flow-preview.vue';
  import { getFlowStatusColor } from '../utils/flowUtils';

  import LeaveModal from './components/LeaveModal.vue';
  import { columns, searchFormSchema } from './leave.data';
  import { queryLeaveListApi, deleteLeaveApi, submitAndCompleteApi } from './leave.api';

  const { createMessage } = useMessage();

  const [registerModal, { openModal }] = useModal();
  const [registerPreviewModal, { openModal: openPreviewModal }] = useModal();
  const previewInstanceId = ref('');

  const [registerTable, { reload }] = useTable({
    api: queryLeaveListApi,
    columns,
    fetchSetting: {
      pageField: 'pageNo',
      sizeField: 'pageSize',
      listField: 'records',
      totalField: 'total',
    },
    formConfig: {
      labelWidth: 100,
      schemas: searchFormSchema,
      baseColProps: { span: 6 },
      actionColOptions: {
        style: { paddingLeft: '20px' },
      },
    },
    useSearchForm: true,
    showTableSetting: true,
    striped: true,
    bordered: true,
    canResize: true,
    rowKey: 'id',
    actionColumn: {
      width: 220,
      title: '操作',
      dataIndex: 'action',
      fixed: 'right',
      customRender: ({ record }) => {
        // 判断是否已提交流程（有流程实例ID则认为已提交）
        const isSubmitted = !!record.instanceId;
        return h(TableAction, {
          actions: [
            {
              label: '提交',
              disabled: isSubmitted,
              title: isSubmitted ? '流程已提交' : '',
              popConfirm: {
                title: '确认提交该请假申请？',
                placement: 'left',
                confirm: () => handleSubmit(record),
              },
            },
            {
              label: '编辑',
              disabled: isSubmitted,
              title: isSubmitted ? '流程已提交，禁止编辑' : '',
              onClick: () => handleEdit(record),
            },
            {
              label: '删除',
              color: 'error',
              disabled: isSubmitted,
              title: isSubmitted ? '流程已提交，禁止删除' : '',
              popConfirm: {
                title: '确认删除该请假申请？',
                placement: 'left',
                confirm: () => handleDelete(record),
              },
            },
          ],
        });
      },
    },
    toolbar: true,
    showIndexColumn: true,
    handleSearchInfoFn: (params) => params,
  });

  function handlePreview(record: Record<string, any>) {
    previewInstanceId.value = record.instanceId;
    openPreviewModal(true, {});
  }

  function handleCreate() {
    openModal(true, {
      record: null,
    });
  }

  function handleEdit(record: Record<string, any>) {
    openModal(true, {
      record,
    });
  }

  async function handleSubmit(record: Record<string, any>) {
    try {
      const resp = await submitAndCompleteApi(record);
      const success = resp?.success !== false;
      const msg = resp?.message || '提交成功';
      if (success) {
        createMessage.success(msg);
        reload();
      } else {
        createMessage.error(msg || '提交失败');
      }
    } catch (e: any) {
      createMessage.error(e?.message || '提交失败');
    }
  }

  async function handleDelete(record: Record<string, any>) {
    try {
      const resp = await deleteLeaveApi(record.id);
      const success = resp?.success !== false;
      const msg = resp?.message || '删除成功';
      if (success) {
        createMessage.success(msg);
        reload();
      } else {
        createMessage.error(msg || '删除失败');
      }
    } catch (e: any) {
      createMessage.error(e?.message || '删除失败');
    }
  }
</script>

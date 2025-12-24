<template>
  <div class="p-2">
    <!-- 已发布列表 -->
    <BasicTable v-show="publishFilter === 'published'" @register="registerTablePublished">
      <template #tableTitle>
        <a-space>
          <a-radio-group v-model:value="publishFilter" button-style="solid" @change="handleFilterChange">
            <a-radio-button :value="'published'">已发布流程</a-radio-button>
            <a-radio-button :value="'unpublished'">未发布流程</a-radio-button>
          </a-radio-group>
          <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleCreate">新增</a-button>
        </a-space>
      </template>
      <template #action="{ record }">
        <TableAction :actions="getTableAction(record)" :dropDownActions="getMoreAction(record)" />
      </template>
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'activityStatus'">
          <a-switch
            :checked="record.activityStatus === 1"
            checked-children="激活"
            un-checked-children="挂起"
            @change="(checked) => handleToggleActive(record, checked)"
          />
        </template>
        <template v-else-if="column.dataIndex === 'isPublish'">
          <a-tag class="pd-tag pd-tag--success">已发布</a-tag>
        </template>
      </template>
    </BasicTable>

    <!-- 未发布列表 -->
    <BasicTable v-show="publishFilter === 'unpublished'" @register="registerTableUnpublished">
      <template #tableTitle>
        <a-space>
          <a-radio-group v-model:value="publishFilter" button-style="solid" @change="handleFilterChange">
            <a-radio-button :value="'published'">已发布流程</a-radio-button>
            <a-radio-button :value="'unpublished'">未发布流程</a-radio-button>
          </a-radio-group>
          <a-button type="primary" preIcon="ant-design:plus-outlined" @click="handleCreate">新增</a-button>
        </a-space>
      </template>
      <template #action="{ record }">
        <TableAction :actions="getTableAction(record)" :dropDownActions="getMoreAction(record)" />
      </template>
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'activityStatus'">
          <a-switch
            :checked="record.activityStatus === 1"
            checked-children="激活"
            un-checked-children="挂起"
            @change="(checked) => handleToggleActive(record, checked)"
          />
        </template>
        <template v-else-if="column.dataIndex === 'isPublish'">
          <a-tag class="pd-tag pd-tag--warning">未发布</a-tag>
        </template>
      </template>
    </BasicTable>

    <ProcessDefinitionModal @register="registerModal" @success="handleModalSuccess" />
  </div>
</template>

<script lang="ts" name="workflow-process-definition" setup>
  import { ref } from 'vue';
  import { useRouter } from 'vue-router';
  import { BasicTable, TableAction } from '/@/components/Table';
  import { useListPage } from '/@/hooks/system/useListPage';
  import { useModal } from '/@/components/Modal';
  import { columns, searchFormSchema } from './processDefinition.data';
  import {
    listPublishFlowDefinition,
    listUnPublishFlowDefinition,
    remove,
    active as activeApi,
    publish as publishApi,
    unPublish as unPublishApi,
    copyOne,
    exportOne,
  } from './processDefinition.api';
  import ProcessDefinitionModal from './components/ProcessDefinitionModal.vue';
  import { useMessage } from '/@/hooks/web/useMessage';

  const { createMessage } = useMessage();
  const publishFilter = ref<'published' | 'unpublished'>('published');
  const router = useRouter();

  const [registerModal, { openModal }] = useModal();

  // 已发布表格
  const { tableContext: tableContextPublished } = useListPage({
    tableProps: {
      api: (params) => listPublishFlowDefinition({ ...params }),
      columns,
      canResize: false,
      actionColumn: { width: 220 },
      formConfig: {
        labelWidth: 90,
        schemas: searchFormSchema,
      },
    },
  });
  const [registerTablePublished, { reload: reloadPublished }] = tableContextPublished;

  // 未发布表格
  const { tableContext: tableContextUnpublished } = useListPage({
    tableProps: {
      api: (params) => listUnPublishFlowDefinition({ ...params }),
      columns,
      canResize: false,
      actionColumn: { width: 220 },
      formConfig: {
        labelWidth: 90,
        schemas: searchFormSchema,
      },
    },
  });
  const [registerTableUnpublished, { reload: reloadUnpublished }] = tableContextUnpublished;

  function handleCreate() {
    openModal(true, { isUpdate: false });
  }

  function handleEdit(record: Recordable) {
    openModal(true, { isUpdate: true, record });
  }

  function handleView(record: Recordable) {
    router.push({ name: 'ProcessViewer', params: { id: record.id } });
  }

  async function handleRemove(record: Recordable) {
    const res = await remove(record.id);
    if (res && res.success) {
      createMessage.success('流程已删除');
      reloadCurrent();
    } else {
      createMessage.error(res?.message || '删除失败');
    }
  }

  async function handleToggleActive(record: Recordable, checked: boolean) {
    const res = await activeApi({ id: record.id, active: checked });
    if (res && res.success) {
      createMessage.success(checked ? '流程已激活' : '流程已挂起');
      reloadCurrent();
    } else {
      // 当后端 success 不为 true 时，展示后端的 message
      createMessage.error(res?.message || '操作失败');
    }
  }

  async function handlePublish(record: Recordable) {
    const res = await publishApi(record.id);
    if (res && res.success) {
      createMessage.success('流程已发布');
      reloadCurrent();
    } else {
      createMessage.error(res?.message || '发布失败');
    }
  }

  async function handleUnPublish(record: Recordable) {
    const res = await unPublishApi(record.id);
    if (res && res.success) {
      createMessage.success('流程已取消发布');
      reloadCurrent();
    } else {
      createMessage.error(res?.message || '取消发布失败');
    }
  }

  async function handleCopy(record: Recordable) {
    const res = await copyOne(record.id);
    if (res && res.success) {
      createMessage.success('流程已复制');
      reloadCurrent();
    } else {
      createMessage.error(res?.message || '复制失败');
    }
  }

  async function handleExport(record: Recordable) {
    await exportOne(record.id);
  }

  function handleDesign(record: Recordable) {
    router.push({ name: 'ProcessDesigner', params: { id: record.id } });
  }

  function reloadCurrent() {
    publishFilter.value === 'published' ? reloadPublished() : reloadUnpublished();
  }

  function handleFilterChange() {
    reloadCurrent();
  }

  function handleModalSuccess(payload?: { isUpdate?: boolean }) {
    if (payload?.isUpdate) {
      // 编辑成功：仅刷新当前激活表格
      reloadCurrent();
    } else {
      // 新增成功：切到未发布并刷新
      publishFilter.value = 'unpublished';
      reloadUnpublished();
    }
  }

  function getTableAction(record: Recordable) {
    const baseActions = [
      {
        label: '编辑信息',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleEdit(record),
      },
      {
        label: '删除流程',
        type: 'dashed',
        color: 'error',
        ghost: true,
        popConfirm: {
          title: '确定删除该流程吗？',
          confirm: () => handleRemove(record),
        },
      },
      {
        label: '复制流程',
        type: 'dashed',
        class: 'action-blue',
        popConfirm: {
          title: '确定复制该流程吗？',
          confirm: () => handleCopy(record),
        },
      },
      {
        label: '导出流程',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleExport(record),
      },
    ];

    // 未发布列表：将“编辑信息”和“设计流程”置于“发布流程”之前
    if (publishFilter.value === 'unpublished') {
      const designAction = {
        label: '设计流程',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleDesign(record),
      };
      const deployAction = {
        label: '发布流程',
        type: 'dashed',
        class: 'action-blue',
        popConfirm: {
          title: '确定发布该流程吗？',
          confirm: () => handlePublish(record),
        },
      };
      // 在第1位插入“设计流程”（编辑信息后面）
      baseActions.splice(1, 0, designAction);
      // 在第2位插入“发布流程”（设计流程后面）
      baseActions.splice(2, 0, deployAction);
    } else {
      // 已发布列表显示查看流程
      baseActions.unshift({
        label: '查看流程',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleView(record),
      });
      // 已发布列表增加“取消发布”按钮，置于“查看流程”之后
      const unPublishAction = {
        label: '取消发布',
        type: 'dashed',
        class: 'action-blue',
        popConfirm: {
          title: '确定取消流程发布吗？',
          confirm: () => handleUnPublish(record),
        },
      };
      baseActions.splice(1, 0, unPublishAction);
      // 已发布列表取消“编辑信息”按钮
      const editIndex = baseActions.findIndex((a) => a.label === '编辑信息');
      if (editIndex > -1) baseActions.splice(editIndex, 1);
    }
    // 主操作最多显示4个
    return baseActions.slice(0, 4);
  }

  function getMoreAction(record: Recordable) {
    // 与 getTableAction 保持同样的顺序与构造
    const actions = [
      {
        label: '编辑信息',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleEdit(record),
      },
      {
        label: '删除流程',
        type: 'dashed',
        color: 'error',
        ghost: true,
        popConfirm: {
          title: '确定删除该流程吗？',
          confirm: () => handleRemove(record),
        },
      },
      {
        label: '复制流程',
        type: 'dashed',
        class: 'action-blue',
        popConfirm: {
          title: '确定复制该流程吗？',
          confirm: () => handleCopy(record),
        },
      },
      {
        label: '导出流程',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleExport(record),
      },
    ];

    if (publishFilter.value === 'unpublished') {
      const designAction = {
        label: '设计流程',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleDesign(record),
      };
      const deployAction = {
        label: '发布流程',
        type: 'dashed',
        class: 'action-blue',
        popConfirm: {
          title: '确定发布该流程吗？',
          confirm: () => handlePublish(record),
        },
      };
      // 保持下拉操作顺序：编辑信息、设计流程、发布流程
      actions.splice(1, 0, designAction);
      actions.splice(2, 0, deployAction);
    } else {
      actions.unshift({
        label: '查看流程',
        type: 'dashed',
        class: 'action-blue',
        onClick: () => handleView(record),
      });
      // 已发布下拉操作中增加“取消发布”，紧随“查看流程”之后
      const unPublishAction = {
        label: '取消发布',
        type: 'dashed',
        class: 'action-blue',
        popConfirm: {
          title: '确定取消流程发布吗？',
          confirm: () => handleUnPublish(record),
        },
      };
      actions.splice(1, 0, unPublishAction);
      // 已发布列表取消“编辑信息”下拉项
      const editIndex = actions.findIndex((a) => a.label === '编辑信息');
      if (editIndex > -1) actions.splice(editIndex, 1);
    }

    // 收纳超过4个的其余操作到下拉
    return actions.slice(4);
  }
</script>

<style scoped lang="less">
  /* 让虚线按钮文字与边框显示为主题蓝色，仅作用于本页 */
  :deep(.action-blue.ant-btn-dashed) {
    color: @primary-color;
    border-color: @primary-color;
  }
  :deep(.action-blue.ant-btn-dashed:hover),
  :deep(.action-blue.ant-btn-dashed:focus) {
    color: @primary-color;
    border-color: @primary-color;
  }

  /* 发布状态标签样式：未发布-柔和黄底，已发布-柔和绿底 */
  .pd-tag {
    border: none;
    padding: 2px 8px;
    border-radius: 6px;
    font-size: 12px;
    line-height: 18px;
  }
  .pd-tag--success {
    background-color: #eaffdb; /* slightly deeper than Ant Green-1 */
    color: #389e0d; /* Ant Green-7 */
  }
  .pd-tag--warning {
    background-color: #fffbe6; /* Ant Yellow-1 */
    color: #d48806; /* Ant Yellow-7 */
  }
</style>

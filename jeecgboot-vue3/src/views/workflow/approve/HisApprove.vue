<template>
  <BasicTable @register="registerTable" />
</template>

<script lang="ts" setup>
  import { reactive, watch, defineProps } from 'vue';
  import { BasicTable, useTable, BasicColumn } from '/@/components/Table';
  import { getFlowApproveList } from './approve.api';

  const props = defineProps({
    taskId: { type: [String, Number] },
    businessId: { type: [String, Number] },
    instanceId: { type: [String, Number] },
  });

  const columns: BasicColumn[] = [
    { title: '审批时间', dataIndex: 'createTime', width: 150, sorter: true },
    { title: '任务名称', dataIndex: 'taskId_dictText', width: 160 },
    { title: '审批部门', dataIndex: 'sysOrgCode_dictText', width: 180 },
    { title: '审批人', dataIndex: 'createBy_dictText', width: 100 },
    {
      title: '审批结果',
      dataIndex: 'approveResult_dictText',
      width: 100,
    },
    { title: '审批意见', dataIndex: 'approveComment' },
  ];

  const searchInfo = reactive({
    instanceId: props.instanceId,
    column: 'createTime',
    order: 'desc',
  });

  const [registerTable, { reload }] = useTable({
    api: getFlowApproveList,
    columns,
    fetchSetting: {
      pageField: 'pageNo',
      sizeField: 'pageSize',
      listField: 'records',
      totalField: 'total',
    },
    //showTableSetting: true,
    striped: true,
    canResize: true,
    bordered: true,
    resizeHeightOffset: 20,
    showIndexColumn: true,
    useSearchForm: false,
    searchInfo,
    rowKey: 'id',
  });

  watch(
    () => props.instanceId,
    (val) => {
      searchInfo.instanceId = val;
      reload();
    },
    { immediate: true }
  );
</script>

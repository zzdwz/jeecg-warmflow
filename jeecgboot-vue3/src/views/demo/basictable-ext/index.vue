<template>
  <div style="height: 70%; width: 80%; border: 1px solid red">
    <EnhancedTable @register="registerTable" :fullToParent="true" :minHeight="180">
      <template #expandedRowRender="{ record }"> 演示拓展 id: {{ record.id }} 客户端类型: {{ record.clientType }} </template>
    </EnhancedTable>
  </div>
</template>

<script lang="ts" setup>
  import { EnhancedTable } from '/@/components/EnhancedTable';
  import { useTable } from '/@/components/Table';
  import { columns, searchFormSchema } from './syslog.data';
  import { querySysLogListApi } from './syslog.api';

  // 参照 leave 的模式搭建：分页字段、列表字段对齐后端
  const [registerTable] = useTable({
    title: '系统日志列表',
    api: querySysLogListApi,
    columns,

    formConfig: {
      labelWidth: 100,
      schemas: searchFormSchema,
      baseColProps: { span: 6 },
    },
    useSearchForm: true,
    showTableSetting: true,
    striped: true,
    canResize: true,
    rowKey: 'id',
    showIndexColumn: true,
    // 表尾合计栏：统计当前页的记录条数
    showSummary: true,
    summaryFunc: (tableData: Record<string, any>[]) => {
      const total = Array.isArray(tableData) ? tableData.length : 0;
      const totalCost = Array.isArray(tableData) ? tableData.reduce((s, r) => s + Number(r?.costTime ?? 0), 0) : 0;
      return [
        {
          // 第一列显示“合计”
          createBy: '合计(笔)',
          // 第二列显示总计行数
          createTime: total,
        },
        {
          // 第一列展示说明
          createBy: '合计耗时(毫秒)',
          // 在耗时列展示汇总值
          costTime: totalCost,
        },
      ];
    },
    // 将创建时间范围映射为后端能识别的 Begin/End 参数
    handleSearchInfoFn: (params) => {
      const p: Record<string, any> = { ...params };
      if (p.createTimeRange && Array.isArray(p.createTimeRange)) {
        const [begin, end] = p.createTimeRange;
        p.createTime_begin = begin;
        p.createTime_end = end;
        delete p.createTimeRange;
      }
      return p;
    },
  });
</script>

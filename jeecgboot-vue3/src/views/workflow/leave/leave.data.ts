import type { BasicColumn } from '/@/components/Table';
import type { FormSchema } from '/@/components/Form';

export const columns: BasicColumn[] = [
  { title: '创建人', dataIndex: 'createBy_dictText', width: 120 },
  { title: '创建时间', dataIndex: 'createTime', width: 180 },
  { title: '开始时间', dataIndex: 'startDate', width: 180 },
  { title: '结束时间', dataIndex: 'endDate', width: 180 },
  { title: '请假天数', dataIndex: 'leaveDays', width: 180 },
  {
    title: '流程状态',
    dataIndex: 'flowStatus_dictText',
    width: 180,
    slots: { customRender: 'flowStatus' },
  },
  { title: '请假事由', dataIndex: 'remark', width: 200 },
];

export const searchFormSchema: FormSchema[] = [
  {
    field: 'createBy',
    label: '创建人',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'startDate',
    label: '开始时间',
    component: 'DatePicker',
    colProps: { span: 6 },
    componentProps: {
      showTime: false,
      valueFormat: 'YYYY-MM-DD',
      format: 'YYYY-MM-DD',
    },
  },
  {
    field: 'endDate',
    label: '结束时间',
    component: 'DatePicker',
    colProps: { span: 6 },
    componentProps: {
      showTime: false,
      valueFormat: 'YYYY-MM-DD',
      format: 'YYYY-MM-DD',
    },
  },
];

export const formSchema: FormSchema[] = [
  {
    field: 'id',
    label: '主键ID',
    component: 'Input',
    show: false,
  },
  {
    field: 'startDate',
    label: '开始时间',
    component: 'DatePicker',
    required: true,
    componentProps: {
      showTime: false,
      valueFormat: 'YYYY-MM-DD',
      format: 'YYYY-MM-DD',
    },
  },
  {
    field: 'endDate',
    label: '结束时间',
    component: 'DatePicker',
    required: true,
    componentProps: {
      showTime: false,
      valueFormat: 'YYYY-MM-DD',
      format: 'YYYY-MM-DD',
    },
  },
  {
    field: 'remark',
    label: '备注',
    component: 'InputTextArea',
    componentProps: {
      rows: 3,
      maxlength: 300,
      showCount: true,
    },
  },
];

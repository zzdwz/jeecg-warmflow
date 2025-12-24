import type { BasicColumn } from '/@/components/Table';
import type { FormSchema } from '/@/components/Form';

const logTypeMap: Record<number, string> = {
  1: '登录日志',
  2: '操作日志',
};

const operateTypeMap: Record<number, string> = {
  1: '查询',
  2: '添加',
  3: '修改',
  4: '删除',
  5: '导入',
  6: '导出',
};

const clientTypeMap: Record<string, string> = {
  pc: '电脑端',
  app: '手机端',
  h5: '移动网页端',
};

export const columns: BasicColumn[] = [
  { title: '创建人', dataIndex: 'createBy', width: 120 },
  { title: '创建时间', dataIndex: 'createTime', width: 180 },
  { title: '用户名称', dataIndex: 'username', width: 160 },
  { title: '用户账户', dataIndex: 'userid', width: 160 },
  {
    title: '日志类型',
    dataIndex: 'logType',
    width: 120,
    customRender: ({ text }) => logTypeMap[text as number] || text,
  },
  {
    title: '操作类型',
    dataIndex: 'operateType',
    width: 120,
    customRender: ({ text }) => operateTypeMap[text as number] || text,
  },
  {
    title: '客户端类型',
    dataIndex: 'clientType',
    width: 140,
    customRender: ({ text }) => clientTypeMap[(text || '').toString()] || text,
  },
  { title: 'IP', dataIndex: 'ip', width: 140 },
  { title: '耗时(毫秒)', dataIndex: 'costTime', width: 120 },
  { title: '请求类型', dataIndex: 'requestType', width: 100 },
  { title: '请求方法', dataIndex: 'method', width: 160 },
  { title: '请求路径', dataIndex: 'requestUrl', width: 280 },
  { title: '日志内容', dataIndex: 'logContent', width: 400 },
];

export const searchFormSchema: FormSchema[] = [
  {
    field: 'keyWord',
    label: '日志关键词',
    component: 'Input',
    colProps: { span: 6 },
    componentProps: { placeholder: '匹配日志内容' },
  },
  {
    field: 'userid',
    label: '用户账户',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'username',
    label: '用户名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'ip',
    label: 'IP',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'requestUrl',
    label: '请求路径',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'requestType',
    label: '请求类型',
    component: 'Select',
    colProps: { span: 6 },
    componentProps: {
      options: [
        { label: 'GET', value: 'GET' },
        { label: 'POST', value: 'POST' },
        { label: 'PUT', value: 'PUT' },
        { label: 'DELETE', value: 'DELETE' },
      ],
      allowClear: true,
    },
  },
  {
    field: 'logType',
    label: '日志类型',
    component: 'Select',
    colProps: { span: 6 },
    componentProps: {
      options: [
        { label: '登录日志', value: 1 },
        { label: '操作日志', value: 2 },
      ],
      allowClear: true,
    },
  },
  {
    field: 'operateType',
    label: '操作类型',
    component: 'Select',
    colProps: { span: 6 },
    componentProps: {
      options: [
        { label: '查询', value: 1 },
        { label: '添加', value: 2 },
        { label: '修改', value: 3 },
        { label: '删除', value: 4 },
        { label: '导入', value: 5 },
        { label: '导出', value: 6 },
      ],
      allowClear: true,
    },
  },
  {
    field: 'clientType',
    label: '客户端类型',
    component: 'Select',
    colProps: { span: 6 },
    componentProps: {
      options: [
        { label: '电脑端', value: 'pc' },
        { label: '手机端', value: 'app' },
        { label: '移动网页端', value: 'h5' },
      ],
      allowClear: true,
    },
  },
  {
    field: 'createTimeRange',
    label: '创建时间',
    component: 'RangePicker',
    colProps: { span: 12 },
    componentProps: {
      showTime: true,
      valueFormat: 'YYYY-MM-DD HH:mm:ss',
      format: 'YYYY-MM-DD HH:mm:ss',
    },
  },
];

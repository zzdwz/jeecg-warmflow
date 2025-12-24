import { BasicColumn } from '/@/components/Table';
import { FormSchema } from '/@/components/Table';

export const columns: BasicColumn[] = [
  {
    title: '流程编号',
    dataIndex: 'instanceId',
    width: 180,
    align: 'center',
    slots: { customRender: 'instanceId' },
  },
  {
    title: '流程分类',
    dataIndex: 'category_dictText',
    width: 90,
  },
  {
    title: '流程名称',
    dataIndex: 'flowName',
    width: 180,
  },
  {
    title: '版本号',
    dataIndex: 'version',
    width: 60,
    customRender: ({ text }) => {
      if (text === undefined || text === null || text === '') {
        return '';
      }
      return `V${text}.0`;
    },
  },
  {
    title: '流程申请人',
    dataIndex: 'flowCreateBy_dictText',
    width: 90,
  },
  {
    title: '任务名称',
    dataIndex: 'nodeName',
    width: 180,
  },
  {
    title: '任务创建人',
    dataIndex: 'taskCreateBy_dictText',
    width: 90,
  },

  {
    title: '流程状态',
    dataIndex: 'flowStatus_dictText',
    width: 80,
    slots: { customRender: 'flowStatus' },
  },

  {
    title: '办理人',
    dataIndex: 'processedBys',
    width: 250,
    slots: { customRender: 'processedBys' },
  },
  {
    title: '任务创建时间',
    dataIndex: 'createTime',
    width: 140,
  },
  {
    title: '任务预警时间',
    dataIndex: 'earlyWarningTime',
    width: 140,
  },
  {
    title: '任务超期时间',
    dataIndex: 'overdueTime',
    width: 140,
  },
  {
    title: '业务描述',
    dataIndex: 'businessTitle',
    width: 620,
  },
];

export const searchFormSchema: FormSchema[] = [
  {
    field: 'instanceId',
    label: '流程编号',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'flowName',
    label: '流程名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'nodeName',
    label: '任务名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'category',
    label: '流程分类',
    component: 'JCategorySelect',
    componentProps: {
      pcode: 'FlowCode',
      placeholder: '请选择流程分类',
    },
    colProps: { span: 6 },
  },
  {
    label: '流程申请人',
    field: 'flowCreateBy',
    component: 'UserSelect',
    colProps: { span: 3 },
    componentProps: {
      store: 'username',
      mode: 'default',
    },
  },
  {
    label: '任务创建人',
    field: 'taskCreateBy',
    component: 'UserSelect',
    colProps: { span: 3 },
    componentProps: {
      store: 'username',
      mode: 'default',
    },
  },
];

import type { BasicColumn } from '/@/components/Table';
import type { FormSchema } from '/@/components/Form';

export const columns: BasicColumn[] = [
  { title: '流程分类', dataIndex: 'category_dictText', width: 80 },
  { title: '流程名称', dataIndex: 'flowName', width: 220 },
  { title: '流程编号', dataIndex: 'flowCode', width: 80 },
  {
    title: '版本号',
    dataIndex: 'version',
    width: 40,
    customRender: ({ text }) => {
      if (text === undefined || text === null || text === '') {
        return '';
      }
      return `V${text}.0`;
    },
  },
  { title: '激活状态', dataIndex: 'activityStatus', width: 60 },
  { title: '发布状态', dataIndex: 'isPublish', width: 60 },
];

export const searchFormSchema: FormSchema[] = [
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
    field: 'flowName',
    label: '流程名称',
    component: 'Input',
    colProps: { span: 6 },
  },
  {
    field: 'flowCode',
    label: '流程编号',
    component: 'Input',
    colProps: { span: 6 },
  },
];

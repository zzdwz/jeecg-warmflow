import type { AppRouteModule } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

const workflow: AppRouteModule = {
  path: '/workflow',
  name: 'Workflow',
  component: LAYOUT,
  redirect: '/workflow/processDefinition',
  meta: {
    orderNo: 50,
    icon: 'ant-design:deployment-unit-outlined',
    title: '工作流',
  },
  children: [
    {
      path: 'processDefinition',
      name: 'ProcessDefinition',
      component: () => import('/@/views/workflow/processDefinition/index.vue'),
      meta: {
        title: '流程定义',
      },
    },
    {
      path: 'processDesigner/:id',
      name: 'ProcessDesigner',
      component: () => import('/@/views/workflow/processDefinition/WarmflowDesigner.vue'),
      meta: {
        title: '设计流程',
        hideMenu: true,
      },
    },
    {
      path: 'processViewer/:id',
      name: 'ProcessViewer',
      component: () => import('/@/views/workflow/processDefinition/WarmflowDesigner.vue'),
      meta: {
        title: '查看流程',
        hideMenu: true,
      },
    },
  ],
};

export default workflow;
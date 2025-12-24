import type { AppRouteRecordRaw } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

export const AI_ROUTE: AppRouteRecordRaw = {
  path: '',
  name: 'ai-parent',
  component: LAYOUT,
  meta: {
    title: 'ai',
  },
  children: [
    {
      path: '/ai',
      name: 'ai',
      component: () => import('/@/views/dashboard/ai/index.vue'),
      meta: {
        title: 'AI助手',
      },
    },
  ],
};

// 为工作流设计器/查看器注册隐藏静态路由，避免后台菜单未包含导致无法匹配
export const WARMFLOW_ROUTES: AppRouteRecordRaw = {
  path: '',
  name: 'warmflow-parent',
  component: LAYOUT,
  meta: {
    title: 'warmflow',
  },
  children: [
    {
      path: '/workflow/processDesigner/:id',
      name: 'ProcessDesigner',
      component: () => import('/@/views/workflow/processDefinition/WarmflowDesigner.vue'),
      meta: {
        title: '设计流程',
        hideMenu: true,
        hideBreadcrumb: true,
        currentActiveMenu: '/workflow/processDefinition',
      },
    },
    {
      path: '/workflow/processViewer/:id',
      name: 'ProcessViewer',
      component: () => import('/@/views/workflow/processDefinition/WarmflowDesigner.vue'),
      meta: {
        title: '查看流程',
        hideMenu: true,
        hideBreadcrumb: true,
        currentActiveMenu: '/workflow/processDefinition',
      },
    },
  ],
};

export const staticRoutesList = [AI_ROUTE, WARMFLOW_ROUTES];

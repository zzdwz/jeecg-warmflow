import { defHttp } from '/@/utils/http/axios';

enum Api {
  MyTodo = '/workflow/task/myTodo',
  Pass = '/workflow/task/pass',
  Reject = '/workflow/task/reject',
  GetTask = '/workflow/task/getTask',
  Termination = '/workflow/instance/termination',
  CheckAndLock = '/workflow/task/checkAndLock',
  Unlock = '/workflow/task/unlock',
}

/**
 * 检查并锁定任务
 * @param params { taskId }
 */
export const checkAndLock = (params) => {
  return defHttp.get({ url: Api.CheckAndLock, params }, { isReturnNativeResponse: true });
};

/**
 * 解锁任务
 * @param params { taskId }
 */
export const unlock = (params) => {
  return defHttp.get({ url: Api.Unlock, params }, { isReturnNativeResponse: true });
};

/**
 * 根据taskId查询任务信息
 * @param params { taskId }
 */
export const getTask = (params) => {
  return defHttp.get({ url: Api.GetTask, params });
};

/**
 * 我的待办
 * @param params
 */
export const getMyTodo = (params) => {
  return defHttp.get({ url: Api.MyTodo, params });
};

/**
 * 办理通过
 * @param data { taskId, message, variable }
 */
export const passTask = (data) => {
  return defHttp.post({ url: Api.Pass, data }, { isReturnNativeResponse: true });
};

/**
 * 办理驳回
 * @param data { taskId, message, variable }
 */
export const rejectTask = (data) => {
  return defHttp.post({ url: Api.Reject, data }, { isReturnNativeResponse: true });
};

/**
 * 终止流程
 * @param data { instanceId, message, variable }
 */
export const terminateFlow = (data) => {
  return defHttp.post({ url: Api.Termination, data }, { isReturnNativeResponse: true });
};

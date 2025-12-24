import { defHttp } from '/@/utils/http/axios';

// 请假申请模块 API 路径，按后端控制器对齐
const BASE_PATH = '/test/testLeave';

export const leaveApi = {
  list: `${BASE_PATH}/list`,
  add: `${BASE_PATH}/add`,
  edit: `${BASE_PATH}/edit`,
  delete: `${BASE_PATH}/delete`,
  queryById: `${BASE_PATH}/queryById`,
  submitAndComplete: `${BASE_PATH}/submitAndComplete`,
};

// 列表查询
export function queryLeaveListApi(params?: Record<string, any>) {
  return defHttp.get({ url: leaveApi.list, params });
}

// 提交并完成任务
export function submitAndCompleteApi(params: Record<string, any>) {
  return defHttp.post({ url: leaveApi.submitAndComplete, params }, { isTransformResponse: false });
}

// 新增
export function addLeaveApi(params: Record<string, any>) {
  return defHttp.post({ url: leaveApi.add, params }, { isTransformResponse: false });
}

// 编辑
export function editLeaveApi(params: Record<string, any>) {
  return defHttp.put({ url: leaveApi.edit, params }, { isTransformResponse: false });
}

// 删除（支持 id 作为 URL 参数）
export function deleteLeaveApi(id: string | number) {
  return defHttp.delete({ url: leaveApi.delete, params: { id } }, { isTransformResponse: false, joinParamsToUrl: true });
}

// 按 ID 查询
export function queryLeaveByIdApi(id: string | number) {
  return defHttp.get({ url: leaveApi.queryById, params: { id } }, { joinParamsToUrl: true });
}

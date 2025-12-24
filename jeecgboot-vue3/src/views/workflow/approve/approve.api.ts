import { defHttp } from '/@/utils/http/axios';

enum Api {
  list = '/workflow/flowApprove/list',
  add = '/workflow/flowApprove/add',
}

/**
 * 添加流程审批
 * @param params
 */
export const saveFlowApprove = (params) => defHttp.post({ url: Api.add, params }, { isTransformResponse: false });

/**
 * 查询流程审批列表
 * @param params
 */
export const getFlowApproveList = (params) => defHttp.get({ url: Api.list, params });

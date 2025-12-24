import { defHttp } from '/@/utils/http/axios';

// 说明：这里的接口路径为占位，后续可根据后端实际接口进行调整
enum Api {
  listPublishFlowDefinition = '/workflow/definition/listPublishFlowDefinition',
  listUnPublishFlowDefinition = '/workflow/definition/listUnPublishFlowDefinition',

  save = '/workflow/definition/add',
  update = '/workflow/definition/update',
  remove = '/workflow/definition/delete',
  active = '/workflow/definition/active',
  deploy = '/workflow/definition/deploy',
  publish = '/workflow/definition/publish',
  unPublish = '/workflow/definition/unPublish',
  copy = '/workflow/definition/copy',
  export = '/workflow/definition/export',
}

// 列表接口：分别查询已发布与未发布流程定义
export const listPublishFlowDefinition = (params) => defHttp.get({ url: Api.listPublishFlowDefinition, params });
export const listUnPublishFlowDefinition = (params) => defHttp.get({ url: Api.listUnPublishFlowDefinition, params });

export const saveOrUpdate = (params) => {
  return params?.id
    ? defHttp.put({ url: Api.update, params }, { isTransformResponse: false })
    : defHttp.post({ url: Api.save, params }, { isTransformResponse: false });
};

// 删除流程定义：返回原始响应以获取 success/message
export const remove = (id: string | number) =>
  defHttp.delete({ url: Api.remove, params: { id } }, { joinParamsToUrl: true, isTransformResponse: false });

export const active = (params: { id: string | number; active: boolean }) =>
  defHttp.put({ url: Api.active, params }, { joinParamsToUrl: true, isTransformResponse: false });

export const deploy = (id: string) => defHttp.post({ url: Api.deploy, params: { id } });

// 流程发布：按照后端 @PutMapping("/publish") 要求，参数通过 URL 传递
export const publish = (id: string | number) =>
  defHttp.put({ url: Api.publish, params: { id } }, { joinParamsToUrl: true, isTransformResponse: false });

// 取消发布：后端地址 /unPublish，请求参数与发布一致
export const unPublish = (id: string | number) =>
  defHttp.put({ url: Api.unPublish, params: { id } }, { joinParamsToUrl: true, isTransformResponse: false });

// 复制流程定义：返回完整响应以读取 success/message
export const copyOne = (id: string | number) =>
  defHttp.post({ url: Api.copy, params: { id } }, { joinParamsToUrl: true, isTransformResponse: false });

export const exportOne = (id: string) => defHttp.get({ url: Api.export, params: { id } }, { isTransformResponse: false });

import { defHttp } from '/@/utils/http/axios';

// 系统日志模块 API 路径，按后端控制器对齐
const BASE_PATH = '/sys/log';

export const sysLogApi = {
  list: `${BASE_PATH}/list`,
};

// 列表查询（支持分页与搜索参数透传）
export function querySysLogListApi(params?: Record<string, any>) {
  return defHttp.get({ url: sysLogApi.list, params });
}

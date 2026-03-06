import { defHttp } from '/@/utils/http/axios';

enum Api {
  search = '/sys/discovery/search',
}

/**
 * 统一发现查询接口
 */
export const searchDiscovery = (params?: any) => {
  return defHttp.get({ url: Api.search, params });
};

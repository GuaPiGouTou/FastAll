import request from '@/utils/request'

export function getAppList(params = {}) {
  return request({
    url: '/api/app',
    method: 'get',
    params: {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 100,
      keyword: params.keyword || '',
      status: params.status ?? null
    }
  })
}

export function getAppDetail(id) {
  return request({
    url: `/api/app/${id}`,
    method: 'get'
  })
}

export function createApp(data) {
  return request({
    url: '/api/app',
    method: 'post',
    data
  })
}

export function updateApp(data) {
  return request({
    url: '/api/app',
    method: 'put',
    data
  })
}

export function deleteApp(id) {
  return request({
    url: `/api/app/${id}`,
    method: 'delete'
  })
}
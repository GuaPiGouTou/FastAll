import request from '@/utils/request'

export function changePassword(data) {
  return request({
    url: '/api/user/change-password',
    method: 'post',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/api/user/info',
    method: 'get'
  })
}

export function updateUserInfo(data) {
  return request({
    url: '/api/user/update',
    method: 'put',
    data
  })
}

export function getLoginHistory(params) {
  return request({
    url: '/api/user/login-history',
    method: 'get',
    params
  })
}

export function bindEmail(data) {
  return request({
    url: '/api/user/bind-email',
    method: 'post',
    data
  })
}

export function bindPhone(data) {
  return request({
    url: '/api/user/bind-phone',
    method: 'post',
    data
  })
}

export function updateAvatar(data) {
  return request({
    url: '/api/user/avatar',
    method: 'post',
    data
  })
}

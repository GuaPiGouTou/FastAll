import request from '@/utils/request'

export function getTaskList(params) {
  return request({
    url: '/api/task/list',
    method: 'get',
    params
  })
}

export function getTaskDetail(taskId) {
  return request({
    url: `/api/task/detail/${taskId}`,
    method: 'get'
  })
}

export function installTask(data) {
  return request({
    url: '/api/task/install',
    method: 'post',
    data
  })
}

export function restartTask(taskId) {
  return request({
    url: `/api/task/restart/${taskId}`,
    method: 'post'
  })
}

export function resumeTask(taskId) {
  return request({
    url: `/api/task/resume/${taskId}`,
    method: 'post'
  })
}

export function pauseTask(taskId) {
  return request({
    url: `/api/task/pause/${taskId}`,
    method: 'post'
  })
}

export function stopTask(taskId) {
  return request({
    url: `/api/task/stop/${taskId}`,
    method: 'post'
  })
}

export function deleteTask(taskId) {
  return request({
    url: `/api/task/delete/${taskId}`,
    method: 'delete'
  })
}

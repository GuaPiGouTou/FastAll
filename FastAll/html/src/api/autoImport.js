import request from '@/utils/request'

/**
 * 获取可操作文件列表
 */
export function getImportFiles() {
  return request({
    url: '/api/auto-import/files',
    method: 'get'
  })
}

/**
 * 获取指定excel文件的表头字段列表
 * @param path 文件路径
 */
export function getFileHead(path) {
  return request({
    url: '/api/auto-import/file-head',
    method: 'get',
    params: { path }
  })
}

/**
 * 获取指定excel文件的数据行
 * @param path 文件路径
 */
export function getFileData(path) {
  return request({
    url: '/api/auto-import/file-data',
    method: 'get',
    params: { path }
  })
}

/**
 * 执行文件导入
 * @param data 导入参数
 */
export function executeImport(data) {
  return request({
    url: '/api/auto-import/execute',
    method: 'post',
    data
  })
}

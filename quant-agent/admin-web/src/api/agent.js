import request from '@/utils/request'

export function getAgentTaskList() {
  return request({
    url: '/agent/task/list',
    method: 'get'
  })
}

export function getAgentTaskById(id) {
  return request({
    url: `/agent/task/${id}`,
    method: 'get'
  })
}

export function createAgentTask(data) {
  return request({
    url: '/agent/task',
    method: 'post',
    data
  })
}

export function updateAgentTask(data) {
  return request({
    url: '/agent/task',
    method: 'put',
    data
  })
}

export function deleteAgentTask(id) {
  return request({
    url: `/agent/task/${id}`,
    method: 'delete'
  })
}

export function runAgentTask(id) {
  return request({
    url: `/agent/task/run/${id}`,
    method: 'post'
  })
}

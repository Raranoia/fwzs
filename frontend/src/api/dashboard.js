import request from './request'

export function getOverview() {
  return request({
    url: '/dashboard/overview',
    method: 'get',
  })
}


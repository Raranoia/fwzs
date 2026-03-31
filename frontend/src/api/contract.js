import request from './request'

export function listMyContracts(params) {
  return request({
    url: '/contracts/my',
    method: 'get',
    params,
  })
}

export function getContractDetail(id) {
  return request({
    url: `/contracts/${id}`,
    method: 'get',
  })
}

export function editContract(id, data) {
  return request({
    url: `/contracts/${id}`,
    method: 'put',
    data,
  })
}

export function confirmContract(id) {
  return request({
    url: `/contracts/${id}/confirm`,
    method: 'post',
  })
}

export function cancelContract(id) {
  return request({
    url: `/contracts/${id}/cancel`,
    method: 'post',
  })
}

export function deleteContract(id) {
  return request({
    url: `/contracts/${id}`,
    method: 'delete',
  })
}

export function downloadContractDocx(id) {
  return request({
    url: `/contracts/${id}/docx`,
    method: 'get',
    responseType: 'blob',
  })
}


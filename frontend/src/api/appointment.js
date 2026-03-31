import request from './request'

export function makeAppointment(data) {
  return request({
    url: '/appointments',
    method: 'post',
    data,
  })
}

export function listMyAppointments(params) {
  return request({
    url: '/appointments/my',
    method: 'get',
    params,
  })
}

export function cancelAppointment(id) {
  return request({
    url: `/appointments/${id}/cancel`,
    method: 'post',
  })
}

export function acceptAppointment(id) {
  return request({
    url: `/appointments/${id}/accept`,
    method: 'post',
  })
}

export function rejectAppointment(id) {
  return request({
    url: `/appointments/${id}/reject`,
    method: 'post',
  })
}

export function deleteAppointment(id) {
  return request({
    url: `/appointments/${id}`,
    method: 'delete',
  })
}


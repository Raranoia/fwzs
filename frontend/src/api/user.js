import request from './request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data,
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data,
  })
}

export function getCurrentUser() {
  return request({
    url: '/auth/me',
    method: 'get',
  })
}

export function getCaptcha() {
  return request({
    url: '/auth/captcha',
    method: 'get',
  })
}

export function updateProfile(data) {
  return request({
    url: '/auth/profile',
    method: 'post',
    data,
  })
}

export function changePassword(data) {
  return request({
    url: '/auth/change-password',
    method: 'post',
    data,
  })
}
export function adminListUsers(params) {
  return request({
    url: '/users',
    method: 'get',
    params,
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/users/${id}/status`,
    method: 'post',
    params: { status },
  })
}

export function updateUserRole(id, role) {
  return request({
    url: `/users/${id}/role`,
    method: 'post',
    params: { role },
  })
}

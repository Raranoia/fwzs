import request from './request'

export function listMessages(params) {
  return request({
    url: '/messages',
    method: 'get',
    params,
  })
}

export function markMessageRead(id) {
  return request({
    url: `/messages/${id}/read`,
    method: 'post',
  })
}

export function deleteMessage(id) {
  return request({
    url: `/messages/${id}`,
    method: 'delete',
  })
}

export function unreadCount() {
  return request({
    url: '/messages/unread-count',
    method: 'get',
  })
}

export function readAllMessages() {
  return request({
    url: '/messages/read-all',
    method: 'post',
  })
}


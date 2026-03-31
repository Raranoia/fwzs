import request from './request'

export function searchHouses(data) {
  return request({
    url: '/houses/search',
    method: 'post',
    data,
  })
}

export function getHouseDetail(id) {
  return request({
    url: `/houses/${id}`,
    method: 'get',
  })
}

export function createHouse(data) {
  return request({
    url: '/houses',
    method: 'post',
    data,
  })
}

export function updateHouse(id, data) {
  return request({
    url: `/houses/${id}`,
    method: 'put',
    data,
  })
}

export function toggleFavorite(houseId) {
  return request({
    url: `/favorites/${houseId}/toggle`,
    method: 'post',
  })
}

export function listFavorites(params) {
  return request({
    url: '/favorites/my',
    method: 'get',
    params,
  })
}

export function deleteFavorite(id) {
  return request({
    url: `/favorites/${id}`,
    method: 'delete',
  })
}

export function adminListHouses(params) {
  return request({
    url: '/houses/admin/list',
    method: 'get',
    params,
  })
}

export function adminPendingHouseCount() {
  return request({
    url: '/houses/admin/pending-count',
    method: 'get',
  })
}

export function auditHouse(id, pass, comment) {
  return request({
    url: `/houses/${id}/audit`,
    method: 'post',
    params: { pass, comment },
  })
}

export function listMyHouses(params) {
  return request({
    url: '/houses/my',
    method: 'get',
    params,
  })
}

export function offShelfHouse(id) {
  return request({
    url: `/houses/${id}/off-shelf`,
    method: 'post',
  })
}

export function deleteHouse(id) {
  return request({
    url: `/houses/${id}`,
    method: 'delete',
  })
}

export function uploadHouseImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/files/upload/house',
    method: 'post',
    data: formData,
  })
}

export function updateHouseImages(id, imageUrls) {
  return request({
    url: `/houses/${id}/images`,
    method: 'put',
    data: imageUrls,
  })
}

export function recommendHouses() {
  return request({
    url: '/houses/recommend',
    method: 'get',
  })
}

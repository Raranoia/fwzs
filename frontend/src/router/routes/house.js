export default [
  {
    path: '/houses',
    name: 'HouseList',
    component: () => import('../../views/house/HouseList.vue'),
  },
  {
    path: '/houses/:id',
    name: 'HouseDetail',
    component: () => import('../../views/house/HouseDetail.vue'),
  },
  {
    path: '/publish',
    name: 'PublishHouse',
    component: () => import('../../views/house/PublishHouse.vue'),
  },
  {
    path: '/publish/:id',
    name: 'EditHouse',
    component: () => import('../../views/house/PublishHouse.vue'),
  },
  {
    path: '/my-houses',
    name: 'ManageHouses',
    component: () => import('../../views/house/ManageHouses.vue'),
  },
]


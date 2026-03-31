export default [
  {
    path: '/orders',
    name: 'OrderList',
    component: () => import('../../views/order/OrderList.vue'),
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('../../views/order/OrderDetail.vue'),
  },
]


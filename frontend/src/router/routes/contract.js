export default [
  {
    path: '/contracts',
    name: 'ContractList',
    component: () => import('../../views/contract/ContractList.vue'),
  },
  {
    path: '/contracts/:id',
    name: 'ContractDetail',
    component: () => import('../../views/contract/ContractDetail.vue'),
  },
]


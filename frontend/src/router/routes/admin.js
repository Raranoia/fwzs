export default [
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('../../views/admin/Dashboard.vue'),
    meta: { roles: [2] },
  },
  {
    path: '/admin/house-audit',
    name: 'HouseAudit',
    component: () => import('../../views/admin/HouseAudit.vue'),
    meta: { roles: [2] },
  },
  {
    path: '/admin/users',
    name: 'UserManagement',
    component: () => import('../../views/admin/UserManagement.vue'),
    meta: { roles: [2] },
  },
]


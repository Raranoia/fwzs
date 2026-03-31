export default [
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../../views/user/Profile.vue'),
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../../views/user/Favorites.vue'),
  },
  {
    path: '/messages',
    name: 'MessageCenter',
    component: () => import('../../views/common/MessageCenter.vue'),
  },
]


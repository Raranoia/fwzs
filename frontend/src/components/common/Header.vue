<template>
  <div class="header">
    <div class="left">
      <span class="logo">房屋租售平台</span>
    </div>
    <div class="right">
      <template v-if="userInfo">
        <el-dropdown>
          <span class="el-dropdown-link">
            <el-avatar size="small" class="avatar">
              {{ userInfo.nickname?.[0] || userInfo.username?.[0] || 'U' }}
            </el-avatar>
            <span class="username">{{ roleText }}</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="goProfile">个人中心</el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
      <template v-else>
        <el-button type="primary" size="small" @click="goLogin">登录</el-button>
        <el-button size="small" @click="goRegister">注册</el-button>
      </template>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { unreadCount } from '../../api/message'

const store = useStore()
const router = useRouter()

const userInfo = computed(() => store.state.user.info)

const roleText = computed(() => {
  const r = userInfo.value?.role
  if (r === 1) return '房东'
  if (r === 2) return '管理员'
  return '用户'
})

onMounted(() => {
  if (!userInfo.value && store.state.user.token) {
    store.dispatch('user/fetchUserInfo').catch(() => {})
  }
  if (store.state.user.token) {
    unreadCount()
      .then((c) => store.commit('app/SET_UNREAD_MESSAGE_COUNT', c || 0))
      .catch(() => store.commit('app/SET_UNREAD_MESSAGE_COUNT', 0))
  }
})

const goLogin = () => {
  router.push('/login')
}

const goRegister = () => {
  router.push('/register')
}

const goProfile = () => {
  router.push('/profile')
}

const handleLogout = () => {
  store.dispatch('user/logout')
  router.push('/login')
}
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  padding: 0 20px;
  background-color: #0b3d91;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  box-shadow: 0 1px 10px rgba(11, 61, 145, 0.25);
  width: 100%;
  box-sizing: border-box;
}
.logo {
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
}
.right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.avatar {
  margin-right: 6px;
}
.username {
  font-size: 14px;
  color: #e5e7eb;
}

/* Element Plus dropdown trigger/menus are rendered inside sub-components */
:deep(.el-dropdown-link) {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: inherit;
}

:deep(.el-dropdown-menu) {
  background-color: #0f172a;
  border: 1px solid rgba(255, 255, 255, 0.08);
}
:deep(.el-dropdown-item) {
  color: #e5e7eb;
}
:deep(.el-dropdown-item:hover) {
  background-color: rgba(64, 158, 255, 0.18);
  color: #ffffff;
}
</style>


<template>
  <!-- 登录 / 注册使用独立布局，不展示头部和侧边栏 -->
  <div v-if="isAuthPage" class="auth-layout">
    <router-view />
  </div>

  <!-- 其余页面使用主布局 -->
  <div v-else class="layout">
    <el-container>
      <el-header height="60px">
        <Header />
      </el-header>
      <el-container>
        <el-aside width="200px" class="sidebar">
          <Sidebar />
        </el-aside>
        <el-main class="main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Header from './components/common/Header.vue'
import Sidebar from './components/common/Sidebar.vue'

const route = useRoute()
const isAuthPage = computed(() => route.name === 'Login' || route.name === 'Register')
</script>

<style scoped>
.layout {
  height: 100vh;
}
.auth-layout {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
}
.sidebar {
  border-right: 1px solid #f0f0f0;
  background-color: #eaf6ff;
}
.main {
  background-color: #f5f7fa;
  padding: 16px;
  box-sizing: border-box;
}

:deep(.el-header) {
  padding: 0 !important;
  background-color: #0b3d91 !important;
}
</style>

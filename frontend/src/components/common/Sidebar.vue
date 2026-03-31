<template>
  <el-menu
    class="sidebar-menu"
    :default-active="activeMenu"
    router
    background-color="#eaf6ff"
    text-color="#333"
    active-text-color="#409eff"
  >
    <el-menu-item index="/home">首页</el-menu-item>
    <el-menu-item index="/houses">房源列表</el-menu-item>

    <!-- 仅房东：发布与管理房源 -->
    <el-menu-item v-if="role === 1" index="/publish">发布房源</el-menu-item>
    <el-menu-item v-if="role === 1" index="/my-houses">房源管理</el-menu-item>

    <!-- 登录用户通用：预约、订单、合同、收藏、消息 -->
    <template v-if="isLoggedIn">
      <el-menu-item index="/appointments">预约管理</el-menu-item>
      <el-menu-item index="/orders">订单管理</el-menu-item>
      <el-menu-item index="/contracts">合同管理</el-menu-item>
      <el-menu-item index="/favorites">我的收藏</el-menu-item>
      <el-menu-item index="/messages">
        <span class="menu-text-wrap">
          <span class="menu-text">消息中心</span>
          <span v-if="unread > 0" class="menu-corner-badge">{{ unread }}</span>
        </span>
      </el-menu-item>
    </template>

    <!-- 仅管理员：后台管理 -->
    <el-menu-item v-if="role === 2" index="/admin/dashboard">后台数据</el-menu-item>
    <el-menu-item v-if="role === 2" index="/admin/house-audit">
      <span class="menu-text-wrap">
        <span class="menu-text">房源审核</span>
        <span v-if="pendingAudit > 0" class="menu-corner-badge">{{ pendingAudit }}</span>
      </span>
    </el-menu-item>
    <el-menu-item v-if="role === 2" index="/admin/users">用户管理</el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useStore } from 'vuex'

const route = useRoute()
const store = useStore()

const activeMenu = computed(() => route.path)
const userInfo = computed(() => store.state.user.info)
const role = computed(() => userInfo.value?.role ?? 0) // 0 客户, 1 房东, 2 管理员
const isLoggedIn = computed(() => !!store.state.user.token)
const unread = computed(() => store.state.app.unreadMessageCount || 0)
const pendingAudit = computed(() => store.state.app.pendingHouseAuditCount || 0)
</script>

<style scoped>
.sidebar-menu {
  height: calc(100vh - 60px);
  border-right: none;
}
.menu-text {
  display: inline-block;
}

/* 让角标稳定显示在“文字右上角” */
.menu-text-wrap {
  position: relative;
  display: inline-flex;
  align-items: center;
}
.menu-corner-badge {
  /* 让角标跟随文字，同一行显示在“文字右侧” */
  position: static;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  margin-left: 10px;
  border-radius: 999px;
  background: #f43f5e;
  color: #fff;
  font-size: 12px;
  line-height: 18px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(244, 63, 94, 0.25);
}

/* Element Plus styles are inside Shadow DOM-like structures, so we use :deep */
:deep(.el-menu-item) {
  color: #333;
}
:deep(.el-menu-item:hover) {
  background-color: rgba(64, 158, 255, 0.08) !important;
}
:deep(.el-menu-item.is-active) {
  background-color: rgba(64, 158, 255, 0.16) !important;
  color: #409eff !important;
}
:deep(.el-menu) {
  border-right: none;
}

/* 兼容旧样式（如果页面仍残留 badge-corner 选择器） */
:deep(.badge-corner) {
  display: inline-flex;
}
</style>


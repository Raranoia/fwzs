<template>
  <div class="page-card">
    <h2 class="title">用户管理</h2>

    <el-form :inline="true" :model="query" style="margin-bottom: 12px">
      <el-form-item label="角色">
        <el-select v-model="query.role" placeholder="全部" clearable style="width: 140px">
          <el-option :value="0" label="客户" />
          <el-option :value="1" label="房东" />
          <el-option :value="2" label="管理员" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
          <el-option :value="1" label="正常" />
          <el-option :value="0" label="禁用" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="list" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="role" label="角色" width="120">
        <template #default="scope">
          <el-select v-model="scope.row.role" size="small" @change="changeRole(scope.row)">
            <el-option :value="0" label="客户" />
            <el-option :value="1" label="房东" />
            <el-option :value="2" label="管理员" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="scope">
          <el-switch
            v-model="scope.row.status"
            :active-value="1"
            :inactive-value="0"
            @change="changeStatus(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="registerTime" label="注册时间" width="180" />
    </el-table>

    <div style="margin-top: 16px; text-align: right">
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="pageNo"
        :page-size="pageSize"
        :total="total"
        @current-change="onPageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { adminListUsers, updateUserStatus, updateUserRole } from '../../api/user'

const list = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)
const query = reactive({
  role: null,
  status: null,
})

const loadData = async () => {
  const res = await adminListUsers({
    pageNo: pageNo.value,
    pageSize: pageSize.value,
    role: query.role,
    status: query.status,
  })
  list.value = res.records || []
  total.value = res.total || 0
}

onMounted(loadData)

const onPageChange = (p) => {
  pageNo.value = p
  loadData()
}

const changeStatus = async (row) => {
  await updateUserStatus(row.id, row.status)
  ElMessage.success('状态已更新')
}

const changeRole = async (row) => {
  await updateUserRole(row.id, row.role)
  ElMessage.success('角色已更新')
}
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
</style>

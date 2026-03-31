<template>
  <div class="page-card">
    <h2 class="title">消息中心</h2>
    <div style="margin-bottom: 10px; display: flex; justify-content: space-between; align-items: center">
      <el-radio-group v-model="isRead" @change="onFilterChange" size="small">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button :label="0">未读</el-radio-button>
        <el-radio-button :label="1">已读</el-radio-button>
      </el-radio-group>
      <el-button size="small" type="primary" plain @click="onReadAll">全部已读</el-button>
    </div>
    <el-table :data="list" style="width: 100%; margin-top: 12px">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="messageType" label="类型" width="120" />
      <el-table-column prop="createTime" label="时间" width="180" />
      <el-table-column label="状态" width="80">
        <template #default="scope">
          <el-tag v-if="scope.row.isRead === 0" type="danger" size="small">未读</el-tag>
          <el-tag v-else type="success" size="small">已读</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" link @click="view(scope.row)">查看</el-button>
          <el-button
            v-if="scope.row.isRead === 0"
            type="success"
            link
            @click="markRead(scope.row)"
          >
            标记已读
          </el-button>
          <el-button type="danger" link @click="onDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="pageNo"
        :page-size="pageSize"
        :total="total"
        @current-change="onPageChange"
      />
    </div>
    <el-dialog v-model="dialogVisible" title="消息详情" width="400px">
      <p>{{ current?.content }}</p>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { listMessages, markMessageRead, deleteMessage, readAllMessages, unreadCount } from '../../api/message'
import { useStore } from 'vuex'

const list = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)
const isRead = ref(null)

const dialogVisible = ref(false)
const current = ref(null)
const store = useStore()

const loadData = async () => {
  const res = await listMessages({
    pageNo: pageNo.value,
    pageSize: pageSize.value,
    isRead: isRead.value,
  })
  list.value = res.records || []
  total.value = res.total || 0
}

onMounted(loadData)

const onPageChange = (p) => {
  pageNo.value = p
  loadData()
}

const onFilterChange = () => {
  pageNo.value = 1
  loadData()
}

const view = (row) => {
  current.value = row
  dialogVisible.value = true
}

const markRead = async (row) => {
  await markMessageRead(row.id)
  // 同步侧边栏红点
  const c = await unreadCount().catch(() => 0)
  store.commit('app/SET_UNREAD_MESSAGE_COUNT', c || 0)
  loadData()
}

const onDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该消息吗？', '删除消息', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })
  await deleteMessage(row.id)
  ElMessage.success('消息已删除')
  const c = await unreadCount().catch(() => 0)
  store.commit('app/SET_UNREAD_MESSAGE_COUNT', c || 0)
  loadData()
}

const onReadAll = async () => {
  await readAllMessages()
  ElMessage.success('已全部标记为已读')
  store.commit('app/SET_UNREAD_MESSAGE_COUNT', 0)
  pageNo.value = 1
  loadData()
}
</script>

<style scoped>
.title {
  margin-bottom: 12px;
}
.pager {
  margin-top: 16px;
  text-align: right;
}
</style>


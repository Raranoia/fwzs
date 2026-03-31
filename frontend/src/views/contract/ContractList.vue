<template>
  <div class="page-card">
    <h2 class="title">我的合同</h2>
    <el-table :data="list" style="width: 100%">
      <el-table-column prop="contractNo" label="合同编号" />
      <el-table-column prop="houseId" label="房源ID" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <span v-if="scope.row.contractStatus === 0">草稿</span>
          <span v-else-if="scope.row.contractStatus === 1">待签署</span>
          <span v-else-if="scope.row.contractStatus === 2">已完成</span>
          <span v-else-if="scope.row.contractStatus === 3">已终止</span>
          <span v-else>未知</span>
        </template>
      </el-table-column>
      <el-table-column prop="transactionDate" label="交易日期" width="120" />
      <el-table-column label="操作" width="260">
        <template #default="scope">
          <el-button type="primary" link @click="goDetail(scope.row.id)">详情</el-button>
          <el-button
            v-if="scope.row.contractStatus === 0 || scope.row.contractStatus === 1"
            type="primary"
            link
            @click="goEdit(scope.row.id)"
          >
            编辑
          </el-button>
          <el-button
            v-if="scope.row.contractStatus === 1 && scope.row.landlordEdited && scope.row.tenantEdited"
            type="success"
            link
            @click="onConfirm(scope.row)"
          >
            确认
          </el-button>
          <el-button
            v-if="scope.row.contractStatus === 0 || scope.row.contractStatus === 1"
            type="danger"
            link
            @click="onCancel(scope.row)"
          >
            取消
          </el-button>
          <el-button
            v-if="scope.row.contractStatus === 3"
            type="danger"
            link
            @click="onDelete(scope.row)"
          >
            删除
          </el-button>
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
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMyContracts, confirmContract, cancelContract, deleteContract } from '../../api/contract'

const router = useRouter()
const list = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  const res = await listMyContracts({ pageNo: pageNo.value, pageSize: pageSize.value })
  list.value = res.records || []
  total.value = res.total || 0
}

onMounted(loadData)

const onPageChange = (p) => {
  pageNo.value = p
  loadData()
}

const goDetail = (id) => {
  router.push(`/contracts/${id}`)
}

const goEdit = (id) => {
  router.push(`/contracts/${id}`)
}

const onConfirm = async (row) => {
  await ElMessageBox.confirm(
    '确认后合同将视为双方达成一致，系统将根据该合同金额更新订单状态和房源状态。该合同不具备严格的法律效力，仅为双方确定基本信息，建议线下签署正式合同。',
    '确认合同',
    {
      type: 'warning',
      confirmButtonText: '确认',
      cancelButtonText: '取消',
    },
  )
  await confirmContract(row.id)
  ElMessage.success('合同已确认，交易完成')
  loadData()
}

const onCancel = async (row) => {
  await ElMessageBox.confirm('确定要取消该合同吗？对应订单将变为已取消状态。', '取消合同', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })
  await cancelContract(row.id)
  ElMessage.success('合同已取消')
  loadData()
}

const onDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该合同吗？对应订单也将一起删除。', '删除合同', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  })
  await deleteContract(row.id)
  ElMessage.success('合同已删除')
  loadData()
}
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
.pager {
  margin-top: 16px;
  text-align: right;
}
</style>


<template>
  <div class="page-card">
    <h2 class="title">我的订单</h2>
    <el-table :data="list" style="width: 100%">
      <el-table-column prop="orderNo" label="订单号" />
      <el-table-column prop="houseId" label="房源ID" width="100" />
      <el-table-column label="类型" width="80">
        <template #default="scope">
          <span>{{ scope.row.orderType === 2 ? '买卖' : '租赁' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="totalAmount" label="金额" width="120" />
      <el-table-column label="支付状态" width="100">
        <template #default="scope">
          <span v-if="scope.row.paymentStatus === 1">已支付</span>
          <span v-else-if="scope.row.paymentStatus === 2">已取消</span>
          <span v-else>待处理</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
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
import { listMyOrders } from '../../api/order'

const list = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  const res = await listMyOrders({ pageNo: pageNo.value, pageSize: pageSize.value })
  list.value = res.records || []
  total.value = res.total || 0
}

onMounted(loadData)

const onPageChange = (p) => {
  pageNo.value = p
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


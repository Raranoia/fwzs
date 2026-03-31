<template>
  <div class="page-card" v-if="order">
    <h2 class="title">订单详情</h2>
    <el-descriptions :column="2" border>
      <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="房源ID">{{ order.houseId }}</el-descriptions-item>
      <el-descriptions-item label="类型">
        {{ order.orderType === 2 ? '买卖' : '租赁' }}
      </el-descriptions-item>
      <el-descriptions-item label="金额">{{ order.totalAmount }}</el-descriptions-item>
      <el-descriptions-item label="支付状态">
        <span v-if="order.paymentStatus === 1">已支付</span>
        <span v-else-if="order.paymentStatus === 2">已取消</span>
        <span v-else>待处理</span>
      </el-descriptions-item>
      <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { listMyOrders } from '../../api/order'

const route = useRoute()
const order = ref(null)

const loadData = async () => {
  const res = await listMyOrders({ pageNo: 1, pageSize: 100 })
  order.value = (res.records || []).find((x) => String(x.id) === String(route.params.id))
}

onMounted(loadData)
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
</style>


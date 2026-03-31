<template>
  <div class="page-card">
    <h2 class="title">平台数据概览</h2>
    <el-row :gutter="16">
      <el-col :span="6">
        <el-card>
          <div>用户总数</div>
          <div class="num">{{ data.userCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div>房源总数</div>
          <div class="num">{{ data.houseCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div>订单总数</div>
          <div class="num">{{ data.orderCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div>成交订单数</div>
          <div class="num">{{ data.paidOrderCount }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="8">
        <el-card>
          <div class="chart-title">用户角色分布</div>
          <div ref="userRoleEl" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div class="chart-title">交易数据（数量/成交额）</div>
          <div ref="tradeEl" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div class="chart-title">房源数据（状态/均价）</div>
          <div ref="houseEl" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, onMounted, ref, onBeforeUnmount } from 'vue'
import { getOverview } from '../../api/dashboard'
import * as echarts from 'echarts'

const data = reactive({
  userCount: 0,
  houseCount: 0,
  orderCount: 0,
  rentOrderCount: 0,
  saleOrderCount: 0,
  customerCount: 0,
  landlordCount: 0,
  adminCount: 0,
  pendingCount: 0,
  onShelfCount: 0,
  offShelfCount: 0,
  paidOrderCount: 0,
  rentDealAmount: 0,
  saleDealAmount: 0,
  avgRentPrice: 0,
  avgSalePrice: 0,
})

const userRoleEl = ref()
const tradeEl = ref()
const houseEl = ref()

let userRoleChart
let tradeChart
let houseChart

const renderCharts = () => {
  if (!userRoleEl.value || !tradeEl.value || !houseEl.value) return

  userRoleChart ||= echarts.init(userRoleEl.value)
  tradeChart ||= echarts.init(tradeEl.value)
  houseChart ||= echarts.init(houseEl.value)

  userRoleChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#475569' } },
    textStyle: { color: '#111827' },
    series: [
      {
        type: 'pie',
        radius: ['35%', '65%'],
        data: [
          { name: '客户', value: data.customerCount },
          { name: '房东', value: data.landlordCount },
          { name: '管理员', value: data.adminCount },
        ],
      },
    ],
  })

  tradeChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: { bottom: 0, textStyle: { color: '#475569' } },
    textStyle: { color: '#111827' },
    xAxis: {
      type: 'category',
      data: ['租赁', '售卖'],
      axisLabel: { color: '#475569' },
      axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.5)' } },
    },
    yAxis: [
      {
        type: 'value',
        name: '数量',
        axisLabel: { color: '#475569' },
        axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.5)' } },
      },
      {
        type: 'value',
        name: '成交额',
        axisLabel: { color: '#475569' },
        axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.5)' } },
      },
    ],
    series: [
      {
        name: '订单数量',
        type: 'bar',
        data: [data.rentOrderCount, data.saleOrderCount],
      },
      {
        name: '成交金额',
        type: 'line',
        yAxisIndex: 1,
        data: [Number(data.rentDealAmount || 0), Number(data.saleDealAmount || 0)],
      },
    ],
  })

  houseChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: { bottom: 0, textStyle: { color: '#475569' } },
    textStyle: { color: '#111827' },
    xAxis: {
      type: 'category',
      data: ['待审核', '已上架', '已下架', '租赁均价', '售卖均价'],
      axisLabel: { color: '#475569' },
      axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.5)' } },
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#475569' },
      axisLine: { lineStyle: { color: 'rgba(148, 163, 184, 0.5)' } },
    },
    series: [
      {
        name: '数值',
        type: 'bar',
        data: [
          data.pendingCount,
          data.onShelfCount,
          data.offShelfCount,
          Number(data.avgRentPrice || 0),
          Number(data.avgSalePrice || 0),
        ],
      },
    ],
  })
}

const loadData = async () => {
  const res = await getOverview()
  Object.assign(data, res || {})
  renderCharts()
}

onMounted(loadData)

const onResize = () => {
  userRoleChart?.resize()
  tradeChart?.resize()
  houseChart?.resize()
}

window.addEventListener('resize', onResize)
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  userRoleChart?.dispose()
  tradeChart?.dispose()
  houseChart?.dispose()
})
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
.num {
  font-size: 20px;
  margin-top: 8px;
}
.chart-title {
  font-weight: 600;
  margin-bottom: 8px;
}
.chart {
  height: 320px;
  width: 100%;
}
</style>


<template>
  <div class="page-card">
    <h2 class="title">预约管理</h2>
    <el-table :data="list" style="width: 100%">
      <el-table-column prop="houseId" label="房源ID" width="100" />
      <el-table-column prop="appointmentTime" label="预约时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag type="warning" v-if="scope.row.status === 0">待处理</el-tag>
          <el-tag type="success" v-else-if="scope.row.status === 1">已接受</el-tag>
          <el-tag type="info" v-else>已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="userPhone" label="用户联系电话" width="160" />
      <el-table-column prop="ownerPhone" label="房东联系电话" width="160" />
      <el-table-column label="操作" width="260">
        <template #default="scope">
          <el-button type="primary" link @click="openHouseDetail(scope.row)">查看房源</el-button>
          <el-button
            v-if="canCancel(scope.row)"
            type="primary"
            link
            @click="onCancel(scope.row)"
          >
            取消
          </el-button>
          <el-button
            v-if="canAccept(scope.row)"
            type="success"
            link
            @click="onAccept(scope.row)"
          >
            接受
          </el-button>
          <el-button
            v-if="canReject(scope.row)"
            type="danger"
            link
            @click="onReject(scope.row)"
          >
            拒绝
          </el-button>
          <el-button
            v-if="canDelete(scope.row)"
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

    <el-dialog v-model="detailVisible" title="房源详情" width="640px">
      <div v-if="detail" class="detail-content">
        <h3>{{ detail.title }}</h3>
        <p class="detail-row"><span class="label">类型：</span>{{ detail.listingType === 2 ? '售卖' : '租赁' }}</p>
        <p class="detail-row"><span class="label">地址：</span>{{ [detail.province, detail.city, detail.district, detail.address].filter(Boolean).join(' ') }}</p>
        <p class="detail-row"><span class="label">户型：</span>{{ detail.houseType || '-' }}</p>
        <p class="detail-row"><span class="label">租房方式：</span>{{ detail.rentMode || '-' }}</p>
        <p class="detail-row"><span class="label">房屋装修：</span>{{ detail.decoration || '-' }}</p>
        <p class="detail-row"><span class="label">楼层：</span>{{ detail.floorLevel || '-' }}</p>
        <p class="detail-row"><span class="label">朝向：</span>{{ detail.orientation || '-' }}</p>
        <p class="detail-row"><span class="label">其他：</span>{{ detail.amenities || '-' }}</p>
        <p class="detail-row"><span class="label">面积：</span>{{ detail.area }} ㎡</p>
        <p class="detail-row"><span class="label">价格：</span><span class="price-num">{{ detail.price }}</span> {{ detail.priceUnit || (detail.listingType === 2 ? '元' : '元/月') }}</p>
        <p class="detail-row"><span class="label">描述：</span>{{ detail.description || '-' }}</p>
        <div v-if="detail.images && detail.images.length" class="detail-images">
          <el-image v-for="(img, i) in detail.images" :key="i" :src="getImageUrl(img.imageUrl)" fit="cover" style="width: 100px; height: 80px; margin-right: 8px;" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { listMyAppointments, cancelAppointment, acceptAppointment, rejectAppointment, deleteAppointment } from '../../api/appointment'
import { getHouseDetail } from '../../api/house'
import request from '../../api/request'

const list = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)
const store = useStore()
const detailVisible = ref(false)
const detail = ref(null)

const userInfo = computed(() => store.state.user.info || {})

const getImageUrl = (path) => {
  if (!path || path.startsWith('http')) return path || ''
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return base + (path.startsWith('/') ? path : '/' + path)
}

const loadData = async () => {
  const res = await listMyAppointments({ pageNo: pageNo.value, pageSize: pageSize.value })
  list.value = res.records || []
  total.value = res.total || 0
}

onMounted(loadData)

const onPageChange = (p) => {
  pageNo.value = p
  loadData()
}

const canOperate = (row) => row.status !== 2

const canCancel = (row) => canOperate(row) && userInfo.value.id && row.userId === userInfo.value.id

const canAccept = (row) => canOperate(row) && userInfo.value.role === 1 && row.ownerId === userInfo.value.id

const canReject = canAccept

const canDelete = (row) => row.status === 2 && userInfo.value.id && row.userId === userInfo.value.id

const openHouseDetail = async (row) => {
  detail.value = await getHouseDetail(row.houseId)
  detailVisible.value = true
}

const onCancel = async (row) => {
  await cancelAppointment(row.id)
  ElMessage.success('已取消预约')
  loadData()
}

const onAccept = async (row) => {
  await acceptAppointment(row.id)
  ElMessage.success('已接受预约，房源已加入对方收藏')
  loadData()
}

const onReject = async (row) => {
  await rejectAppointment(row.id)
  ElMessage.success('已拒绝预约')
  loadData()
}

const onDelete = async (row) => {
  await deleteAppointment(row.id)
  ElMessage.success('已删除')
  loadData()
}
</script>

<style scoped>
.title { margin-bottom: 16px; }
.pager { margin-top: 16px; text-align: right; }
.detail-content h3 { margin-bottom: 12px; }
.detail-row { margin: 8px 0; }
.detail-row .label { color: #666; }
.price-num { color: #f56c6c; }
.detail-images { margin-top: 12px; display: flex; flex-wrap: wrap; }
</style>

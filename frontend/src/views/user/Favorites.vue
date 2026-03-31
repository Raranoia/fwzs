<template>
  <div class="page-card">
    <h2 class="title">我的收藏</h2>
    <el-table :data="list" style="width: 100%">
      <el-table-column prop="houseId" label="房源ID" width="100" />
      <el-table-column prop="createTime" label="收藏时间" width="180" />
      <el-table-column prop="title" label="房源标题" />
      <el-table-column label="价格" width="140">
        <template #default="scope">
          <span class="price-num">{{ scope.row.price }}</span>
          <span class="price-unit">{{ scope.row.priceUnit || (scope.row.listingType === 2 ? '元' : '元/月') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="320">
        <template #default="scope">
          <el-button type="primary" link @click="openDetail(scope.row)">查看房源</el-button>
          <el-button
            v-if="scope.row.listingType === 1"
            type="success"
            link
            @click="doCreateOrder(scope.row, 1)"
          >
            租赁
          </el-button>
          <el-button
            v-if="scope.row.listingType === 2"
            type="danger"
            link
            @click="doCreateOrder(scope.row, 2)"
          >
            购买
          </el-button>
          <el-button type="warning" link @click="cancelFav(scope.row)">取消收藏</el-button>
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
import { ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listFavorites, toggleFavorite, deleteFavorite, getHouseDetail } from '../../api/house'
import { createOrder } from '../../api/order'
import request from '../../api/request'

const list = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const detail = ref(null)
const store = useStore()
const router = useRouter()

const getImageUrl = (path) => {
  if (!path || path.startsWith('http')) return path || ''
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return base + (path.startsWith('/') ? path : '/' + path)
}

const loadData = async () => {
  const res = await listFavorites({ pageNo: pageNo.value, pageSize: pageSize.value })
  list.value = res.records || []
  total.value = res.total || 0
}

onMounted(loadData)

const onPageChange = (p) => {
  pageNo.value = p
  loadData()
}

const openDetail = async (row) => {
  detail.value = await getHouseDetail(row.houseId)
  detailVisible.value = true
}

const cancelFav = async (row) => {
  await deleteFavorite(row.id)
  ElMessage.success('已取消收藏')
  loadData()
}

const onDelete = async (row) => {
  await deleteFavorite(row.id)
  ElMessage.success('已删除')
  loadData()
}

const doCreateOrder = async (row, orderType) => {
  const user = store.state.user.info
  if (!user) {
    ElMessage.error('请先登录')
    return
  }
  if ((row.listingType === 1 && orderType !== 1) || (row.listingType === 2 && orderType !== 2)) {
    ElMessage.error('当前房源类型与操作不匹配')
    return
  }
  if (user.role === 1 && user.id === row.ownerId) {
    ElMessage.warning('不能对自己发布的房源进行租赁或购买')
    return
  }
  try {
    const res = await createOrder(row.houseId, orderType)
    ElMessage.success('订单已创建，已生成合同草稿，请完善并确认')
    if (res?.contractId) {
      router.push(`/contracts/${res.contractId}`)
    }
    loadData()
  } catch (_) {
    // 错误已由 request 拦截器提示
  }
}
</script>

<style scoped>
.title { margin-bottom: 16px; }
.pager { margin-top: 16px; text-align: right; }
.price-num { color: #f56c6c; }
.price-unit { margin-left: 4px; color: #666; font-size: 12px; }
.detail-content h3 { margin-bottom: 12px; }
.detail-row { margin: 8px 0; }
.detail-row .label { color: #666; }
.detail-images { margin-top: 12px; display: flex; flex-wrap: wrap; }
</style>

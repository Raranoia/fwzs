<template>
  <div class="page-card" v-if="detail">
    <div class="header">
      <div>
        <h2>{{ detail.title }}</h2>
        <p class="sub">
          {{ detail.city }} · {{ detail.district }} · {{ detail.address }} |
          {{ detail.houseType }} | {{ detail.area }} ㎡
        </p>
        <div class="tags" v-if="tags.length">
          <el-tag v-for="t in tags" :key="t" size="small" style="margin-right: 8px; margin-top: 6px">{{ t }}</el-tag>
        </div>
      </div>
      <div class="price">
        <span class="num">{{ detail.price }}</span>
        <span class="unit">{{ detail.priceUnit || (detail.listingType === 2 ? '元' : '元/月') }}</span>
      </div>
    </div>

    <div v-if="detail.images?.length" class="gallery">
      <el-image
        v-for="img in detail.images"
        :key="img.id || img.imageUrl"
        :src="getImageUrl(img.imageUrl)"
        style="width: 180px; height: 130px; border-radius: 8px"
        fit="cover"
      />
    </div>

    <div class="actions">
      <el-button v-if="detail.listingType === 1" type="primary" @click="createOrder(1)">预约租赁下单</el-button>
      <el-button v-if="detail.listingType === 2" type="success" @click="createOrder(2)">预约购买下单</el-button>
      <el-button :type="favorited ? 'warning' : 'info'" @click="toggleFav">
        {{ favorited ? '取消收藏' : '收藏' }}
      </el-button>
    </div>

    <el-divider />

    <el-descriptions :column="2" border>
      <el-descriptions-item label="类型">{{ detail.listingType === 2 ? '售卖' : '租赁' }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ statusText(detail.status) }}</el-descriptions-item>
      <el-descriptions-item label="省份">{{ detail.province || '-' }}</el-descriptions-item>
      <el-descriptions-item label="城市">{{ detail.city || '-' }}</el-descriptions-item>
      <el-descriptions-item label="区县">{{ detail.district || '-' }}</el-descriptions-item>
      <el-descriptions-item label="详细地址">{{ detail.address || '-' }}</el-descriptions-item>
      <el-descriptions-item label="面积">{{ detail.area }} ㎡</el-descriptions-item>
      <el-descriptions-item label="价格">{{ detail.price }} {{ detail.priceUnit || (detail.listingType === 2 ? '元' : '元/月') }}</el-descriptions-item>
      <el-descriptions-item label="户型">{{ detail.houseType || '-' }}</el-descriptions-item>
      <el-descriptions-item label="租房方式">{{ detail.rentMode || '-' }}</el-descriptions-item>
      <el-descriptions-item label="房屋装修">{{ detail.decoration || '-' }}</el-descriptions-item>
      <el-descriptions-item label="楼层">{{ detail.floorLevel || '-' }}</el-descriptions-item>
      <el-descriptions-item label="朝向">{{ detail.orientation || '-' }}</el-descriptions-item>
      <el-descriptions-item label="其他" :span="2">{{ detail.amenities || '-' }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getHouseDetail, toggleFavorite } from '../../api/house'
import { createOrder as createOrderApi } from '../../api/order'
import request from '../../api/request'

const route = useRoute()
const router = useRouter()
const store = useStore()

const detail = ref(null)
const favorited = ref(false)

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return path.startsWith('/') ? base + path : base + '/' + path
}

const tags = computed(() => {
  const d = detail.value || {}
  const arr = []
  if (d.rentMode) arr.push(d.rentMode)
  if (d.decoration) arr.push(d.decoration)
  if (d.floorLevel) arr.push(d.floorLevel)
  if (d.orientation) arr.push(d.orientation)
  const amen = (d.amenities || '').split(',').map((s) => s.trim()).filter(Boolean)
  return arr.concat(amen)
})

const statusText = (s) => {
  if (s === 1) return '待审核'
  if (s === 2) return '已上架'
  if (s === 3) return '已下架'
  if (s === 4) return '已租'
  if (s === 5) return '已售'
  return s == null ? '-' : String(s)
}

const loadDetail = async () => {
  const id = route.params.id
  detail.value = await getHouseDetail(id)
}

onMounted(loadDetail)

const toggleFav = async () => {
  if (!detail.value) return
  await toggleFavorite(detail.value.id)
  favorited.value = !favorited.value
  ElMessage.success(favorited.value ? '已收藏' : '已取消收藏')
}

const createOrder = async (orderType) => {
  const d = detail.value
  if (!d) return
  const user = store.state.user.info
  if (!user) {
    ElMessage.error('请先登录后再下单')
    return
  }
  // 类型保护：租赁房源只能租，售卖房源只能买
  if ((d.listingType === 1 && orderType !== 1) || (d.listingType === 2 && orderType !== 2)) {
    ElMessage.error('当前房源类型与操作不匹配')
    return
  }
  // 房东不能对自己房源下单
  if (user.role === 1 && user.id === d.ownerId) {
    ElMessage.warning('不能对自己发布的房源进行租赁或购买')
    return
  }
  try {
    const res = await createOrderApi(d.id, orderType)
    ElMessage.success('订单已创建，已生成合同草稿，请完善并确认')
    if (res?.contractId) {
      router.push(`/contracts/${res.contractId}`)
    } else {
      router.push('/contracts')
    }
  } catch (_) {
    // 错误已由 request 拦截器提示
  }
}
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
}
.sub {
  color: #666;
}
.tags {
  display: flex;
  flex-wrap: wrap;
}
.gallery {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.price {
  text-align: right;
}
.price .num {
  font-size: 24px;
  color: #f56c6c;
}
.price .unit {
  margin-left: 4px;
}
.actions {
  margin-top: 12px;
  display: flex;
  gap: 12px;
}
</style>


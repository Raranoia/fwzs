<template>
  <div class="page-card">
    <h2 class="title">发布的房源</h2>
    <el-table :data="sortedList" style="width: 100%">
      <el-table-column label="主图" width="120">
        <template #default="scope">
          <el-image
            v-if="scope.row.mainImageUrl"
            :src="getImageUrl(scope.row.mainImageUrl)"
            style="width: 96px; height: 72px; border-radius: 8px"
            fit="cover"
          />
          <div v-else class="img-fallback">无图</div>
        </template>
      </el-table-column>
      <el-table-column prop="province" label="省份" width="100" />
      <el-table-column prop="city" label="城市" width="100" />
      <el-table-column prop="district" label="区县" width="100" />
      <el-table-column prop="listingType" label="类型" width="90">
        <template #default="scope">
          <span>{{ scope.row.listingType === 2 ? '售卖' : '租赁' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="价格" width="140">
        <template #default="scope">
          <span class="price-num">{{ scope.row.price }}</span>
          <span class="price-unit">{{ scope.row.priceUnit || (scope.row.listingType === 2 ? '元' : '元/月') }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag type="success" v-if="scope.row.status === 2">已上架</el-tag>
          <el-tag type="warning" v-else-if="scope.row.status === 1">待审核</el-tag>
          <el-tag type="info" v-else-if="scope.row.status === 3">已下架</el-tag>
          <el-tag type="primary" v-else-if="scope.row.status === 4">已租</el-tag>
          <el-tag type="danger" v-else-if="scope.row.status === 5">已售</el-tag>
          <el-tag v-else>其他</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <el-button type="primary" link @click="onView(scope.row)">查看</el-button>
          <el-button
            v-if="scope.row.status === 2"
            type="primary"
            link
            @click="edit(scope.row)"
          >
            编辑
          </el-button>
          <el-button
            v-if="scope.row.status === 2"
            type="warning"
            link
            @click="onOffShelf(scope.row)"
          >
            下架
          </el-button>
          <el-button
            v-if="[3, 4, 5].includes(scope.row.status)"
            type="danger"
            link
            @click="onDelete(scope.row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailVisible" title="查看房源信息" width="720px">
      <div v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="房源ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="标题">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ detail.listingType === 2 ? '售卖' : '租赁' }}</el-descriptions-item>
          <el-descriptions-item label="面积">{{ detail.area }} ㎡</el-descriptions-item>
          <el-descriptions-item label="价格">{{ detail.price }} {{ detail.priceUnit || '' }}</el-descriptions-item>
          <el-descriptions-item label="付款方式">{{ detail.paymentMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="户型">{{ detail.houseType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="租房方式">{{ detail.rentMode || '-' }}</el-descriptions-item>
          <el-descriptions-item label="房屋装修">{{ detail.decoration || '-' }}</el-descriptions-item>
          <el-descriptions-item label="楼层">{{ detail.floorLevel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="朝向">{{ detail.orientation || '-' }}</el-descriptions-item>
          <el-descriptions-item label="其他" :span="2">{{ detail.amenities || '-' }}</el-descriptions-item>
          <el-descriptions-item label="地址" :span="2">
            {{ detail.province }} {{ detail.city }} {{ detail.district }} {{ detail.address }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div v-if="detail.images?.length" style="margin-top: 12px; display: flex; flex-wrap: wrap; gap: 8px">
          <el-image
            v-for="img in detail.images"
            :key="img.id || img.imageUrl"
            :src="getImageUrl(img.imageUrl)"
            style="width: 120px; height: 90px"
            fit="cover"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listMyHouses, offShelfHouse, deleteHouse, getHouseDetail } from '../../api/house'
import request from '../../api/request'

const router = useRouter()
const list = ref([])
const detailVisible = ref(false)
const detail = ref(null)

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return path.startsWith('/') ? base + path : base + '/' + path
}

const sortedList = computed(() => {
  const orderMap = { 2: 1, 1: 2, 3: 3, 4: 4, 5: 5 }
  return [...list.value].sort((a, b) => {
    const oa = orderMap[a.status] || 6
    const ob = orderMap[b.status] || 6
    if (oa !== ob) return oa - ob
    if (a.createTime && b.createTime && a.createTime !== b.createTime) {
      return a.createTime < b.createTime ? 1 : -1
    }
    return (b.id || 0) - (a.id || 0)
  })
})

const loadData = async () => {
  const res = await listMyHouses({ pageNo: 1, pageSize: 100 })
  list.value = res.records || []
}

onMounted(loadData)

const edit = (row) => {
  router.push(`/publish/${row.id}`)
}

const onView = async (row) => {
  detail.value = await getHouseDetail(row.id)
  detailVisible.value = true
}

const onOffShelf = async (row) => {
  await ElMessageBox.confirm('确认下架该房源？', '下架确认', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await offShelfHouse(row.id)
  ElMessage.success('已下架')
  loadData()
}

const onDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该房源？删除后不可恢复。', '删除确认', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning',
  })
  await deleteHouse(row.id)
  ElMessage.success('已删除')
  loadData()
}
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
.price-num { color: #f56c6c; font-weight: 500; }
.price-unit { margin-left: 4px; color: #666; font-size: 12px; }
.img-fallback {
  width: 96px;
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f2f3f5;
  color: #999;
  border-radius: 8px;
}
</style>

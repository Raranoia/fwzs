<template>
  <div class="page-card">
    <h2 class="title">房源审核</h2>

    <el-table :data="list" style="width: 100%">
      <el-table-column prop="houseId" label="房源ID" width="100" />
      <el-table-column prop="ownerUsername" label="房东" width="140" />
      <el-table-column label="房源类型" width="120">
        <template #default="scope">
          <span>{{ scope.row.listingType === 2 ? '售卖' : '租赁' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="scope">
          <span v-if="scope.row.status === 1">待审核</span>
          <span v-else-if="scope.row.status === 2">已上架</span>
          <span v-else-if="scope.row.status === 3">已下架</span>
          <span v-else-if="scope.row.status === 4">已租</span>
          <span v-else-if="scope.row.status === 5">已售</span>
          <span v-else>未知</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="scope">
          <el-button type="primary" link @click="onView(scope.row)">查看</el-button>
          <el-button type="success" link @click="doAudit(scope.row, true)">通过</el-button>
          <el-button type="danger" link @click="doAudit(scope.row, false)">驳回</el-button>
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
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { adminListHouses, auditHouse, getHouseDetail, adminPendingHouseCount } from '../../api/house'
import request from '../../api/request'
import { useStore } from 'vuex'

const list = ref([])
const pageNo = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailVisible = ref(false)
const detail = ref(null)
const store = useStore()

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return path.startsWith('/') ? base + path : base + '/' + path
}

const loadData = async () => {
  const res = await adminListHouses({
    status: 1,
    pageNo: pageNo.value,
    pageSize: pageSize.value,
  })
  list.value = res.records || []
  total.value = res.total || 0
  const c = await adminPendingHouseCount().catch(() => 0)
  store.commit('app/SET_PENDING_HOUSE_AUDIT_COUNT', c || 0)
}

onMounted(loadData)

const onPageChange = (p) => {
  pageNo.value = p
  loadData()
}

const doAudit = async (row, pass) => {
  let comment = ''
  if (!pass) {
    comment = await ElMessageBox.prompt('请输入驳回原因', '驳回审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
    }).then((r) => r.value).catch(() => '')
    if (!comment) return
  }
  await auditHouse(row.id, pass, comment)
  ElMessage.success(pass ? '已通过审核' : '已驳回')
  loadData()
}

const onView = async (row) => {
  detail.value = await getHouseDetail(row.houseId)
  detailVisible.value = true
}
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
</style>

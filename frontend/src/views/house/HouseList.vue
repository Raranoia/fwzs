<template>
  <div class="page-card">
    <el-tabs v-model="activeTab" @tab-change="onTabChange">
      <el-tab-pane label="租房列表" name="rent" />
      <el-tab-pane label="买房列表" name="buy" />
    </el-tabs>

    <div class="toolbar">
      <el-form :model="query" label-width="90px">
        <!-- 第1行：省份、城市、区县 -->
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="省份">
              <el-input v-model="query.province" placeholder="省份" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市">
              <el-input v-model="query.city" placeholder="城市" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县">
              <el-input v-model="query.district" placeholder="区县" clearable />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第2行：户型、面积、楼层、朝向 -->
        <el-row :gutter="12">
          <el-col :span="6">
            <el-form-item label="户型">
              <el-select v-model="query.houseType" placeholder="全部" clearable>
                <el-option value="一室" label="一室" />
                <el-option value="二室" label="二室" />
                <el-option value="三室" label="三室" />
                <el-option value="四室" label="四室" />
                <el-option value="四室以上" label="四室以上" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="面积">
              <el-select v-model="areaPreset" placeholder="请选择" clearable style="width: 200px" @change="applyAreaPreset">
                <el-option value="lt50" label="50平米以下" />
                <el-option value="50-70" label="50平米-70平米" />
                <el-option value="70-90" label="70平米-90平米" />
                <el-option value="90-120" label="90平米-120平米" />
                <el-option value="gt120" label="120平米以上" />
                <el-option value="custom" label="自定义区间" />
              </el-select>
              <div v-if="areaPreset === 'custom'" class="range">
                <el-input-number v-model="query.minArea" :min="0" :controls="false" placeholder="最小" />
                <span class="sep">-</span>
                <el-input-number v-model="query.maxArea" :min="0" :controls="false" placeholder="最大" />
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="楼层">
              <el-select v-model="query.floorLevel" placeholder="全部" clearable>
                <el-option value="高" label="高" />
                <el-option value="中" label="中" />
                <el-option value="低" label="低" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="朝向">
              <el-select v-model="query.orientation" placeholder="全部" clearable>
                <el-option value="东" label="东" />
                <el-option value="南" label="南" />
                <el-option value="西" label="西" />
                <el-option value="北" label="北" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第3行：租金/总价、方式/装修、其他 -->
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item :label="activeTab === 'buy' ? '总价' : '租金'">
              <el-select v-model="pricePreset" placeholder="请选择" clearable style="width: 220px" @change="applyPricePreset">
                <el-option v-if="activeTab === 'rent'" value="lt1000" label="1000以下" />
                <el-option v-if="activeTab === 'rent'" value="1000-2000" label="1000-2000" />
                <el-option v-if="activeTab === 'rent'" value="2000-3000" label="2000-3000" />
                <el-option v-if="activeTab === 'rent'" value="gt3000" label="3000以上" />

                <el-option v-if="activeTab === 'buy'" value="lt20" label="20万以下" />
                <el-option v-if="activeTab === 'buy'" value="20-40" label="20万-40万" />
                <el-option v-if="activeTab === 'buy'" value="40-60" label="40万-60万" />
                <el-option v-if="activeTab === 'buy'" value="60-80" label="60万-80万" />
                <el-option v-if="activeTab === 'buy'" value="80-100" label="80万-100万" />
                <el-option v-if="activeTab === 'buy'" value="gt100" label="100万以上" />
                <el-option value="custom" label="自定义区间" />
              </el-select>
              <div v-if="pricePreset === 'custom'" class="range">
                <el-input-number v-model="query.minPrice" :min="0" :controls="false" placeholder="最小" />
                <span class="sep">-</span>
                <el-input-number v-model="query.maxPrice" :min="0" :controls="false" placeholder="最大" />
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item v-if="activeTab === 'rent'" label="方式">
              <el-select v-model="query.rentMode" placeholder="全部" clearable>
                <el-option value="整租" label="整租" />
                <el-option value="合租" label="合租" />
              </el-select>
            </el-form-item>
            <el-form-item v-else label="房屋装修">
              <el-select v-model="query.decoration" placeholder="全部" clearable>
                <el-option value="毛胚" label="毛胚" />
                <el-option value="已装修" label="已装修" />
                <el-option value="精修" label="精修" />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="8">
            <el-form-item label="其他">
              <el-checkbox-group v-model="amenities" @change="syncAmenities">
                <el-checkbox label="独卫" />
                <el-checkbox label="近地铁" />
                <el-checkbox label="带阳台" />
              </el-checkbox-group>
            </el-form-item>
          </el-col>
        </el-row>

        <div class="actions">
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button @click="onReset">重置</el-button>
        </div>
      </el-form>
    </div>

    <el-row :gutter="12">
      <el-col v-for="h in list" :key="h.id" :span="8">
        <el-card shadow="hover" class="house-card">
          <div class="card-body">
            <div class="img-wrap">
              <el-image
                :src="getImageUrl(h.mainImageUrl)"
                fit="cover"
                style="width: 160px; height: 120px; border-radius: 8px"
              >
                <template #error>
                  <div class="img-fallback">无图</div>
                </template>
              </el-image>
            </div>
            <div class="meta">
              <div class="addr">{{ [h.province, h.city, h.district, h.address].filter(Boolean).join(' ') }}</div>
              <div class="sub">面积：{{ h.area }} ㎡</div>
              <div class="price">
                <span class="price-num">{{ h.price }}</span>
                <span class="price-unit">{{ h.priceUnit || (h.listingType === 2 ? '元' : '元/月') }}</span>
              </div>
              <div class="ops">
                <el-button type="primary" link @click="openDetail(h)">查看</el-button>
                <el-button type="primary" link @click="openAppointment(h)">预约</el-button>
                <el-button type="primary" link @click="doToggleFav(h)">收藏</el-button>
                <el-button v-if="h.listingType === 1" type="primary" link @click="doCreateOrder(h, 1)">租赁</el-button>
                <el-button v-else type="primary" link @click="doCreateOrder(h, 2)">购买</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="pager">
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="query.pageNo"
        :page-size="query.pageSize"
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
          <el-image
            v-for="(img, i) in detail.images"
            :key="i"
            :src="getImageUrl(img.imageUrl)"
            fit="cover"
            style="width: 100px; height: 80px; margin-right: 8px;"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { searchHouses, toggleFavorite, getHouseDetail } from '../../api/house'
import request from '../../api/request'
import { makeAppointment } from '../../api/appointment'
import { createOrder as createOrderApi } from '../../api/order'

const router = useRouter()
const store = useStore()
const list = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detail = ref(null)

const getImageUrl = (path) => {
  if (!path || path.startsWith('http')) return path || ''
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return base + (path.startsWith('/') ? path : '/' + path)
}

const query = reactive({
  keyword: '',
  province: '',
  city: '',
  district: '',
  houseType: '',
  minArea: null,
  maxArea: null,
  minPrice: null,
  maxPrice: null,
  rentMode: '',
  floorLevel: '',
  orientation: '',
  decoration: '',
  amenities: '',
  listingType: 1,
  pageNo: 1,
  pageSize: 10,
})

const activeTab = ref('rent')
const pricePreset = ref(null)
const areaPreset = ref(null)
const amenities = ref([])

// 记录租房/买房分别的筛选条件，切换 tab 时互不覆盖
const rentState = reactive({
  province: '',
  city: '',
  district: '',
  houseType: '',
  minArea: null,
  maxArea: null,
  minPrice: null,
  maxPrice: null,
  rentMode: '',
  floorLevel: '',
  orientation: '',
  decoration: '',
  amenitiesArr: [],
  pricePreset: null,
  areaPreset: null,
})

const buyState = reactive({
  province: '',
  city: '',
  district: '',
  houseType: '',
  minArea: null,
  maxArea: null,
  minPrice: null,
  maxPrice: null,
  rentMode: '',
  floorLevel: '',
  orientation: '',
  decoration: '',
  amenitiesArr: [],
  pricePreset: null,
  areaPreset: null,
})

// 用于区分“上一个 tab”和当前 tab
const lastTab = ref('rent')

const syncAmenities = () => {
  query.amenities = amenities.value.join(',')
}

const saveTabState = (tab) => {
  const target = tab === 'rent' ? rentState : buyState
  target.province = query.province
  target.city = query.city
  target.district = query.district
  target.houseType = query.houseType
  target.minArea = query.minArea
  target.maxArea = query.maxArea
  target.minPrice = query.minPrice
  target.maxPrice = query.maxPrice
  target.floorLevel = query.floorLevel
  target.orientation = query.orientation
  target.rentMode = tab === 'rent' ? query.rentMode : ''
  target.decoration = tab === 'buy' ? query.decoration : ''
  target.amenitiesArr = [...amenities.value]
  target.pricePreset = pricePreset.value
  target.areaPreset = areaPreset.value
}

const restoreTabState = (tab) => {
  const source = tab === 'rent' ? rentState : buyState
  query.province = source.province
  query.city = source.city
  query.district = source.district
  query.houseType = source.houseType
  query.minArea = source.minArea
  query.maxArea = source.maxArea
  query.minPrice = source.minPrice
  query.maxPrice = source.maxPrice
  query.floorLevel = source.floorLevel
  query.orientation = source.orientation
  query.rentMode = tab === 'rent' ? source.rentMode : ''
  query.decoration = tab === 'buy' ? source.decoration : ''

  pricePreset.value = source.pricePreset
  areaPreset.value = source.areaPreset
  amenities.value = [...(source.amenitiesArr || [])]
  syncAmenities()
}

const applyPricePreset = () => {
  if (!pricePreset.value) {
    query.minPrice = null
    query.maxPrice = null
    return
  }
  if (pricePreset.value === 'custom') return
  // rent: 元/月, buy: 万（这里直接按数值传给后端；买房价格建议你按“元”存库时再换算）
  const mapRent = {
    lt1000: [0, 999],
    '1000-2000': [1000, 2000],
    '2000-3000': [2000, 3000],
    gt3000: [3000, null],
  }
  const mapBuy = {
    lt20: [0, 200000],
    '20-40': [200000, 400000],
    '40-60': [400000, 600000],
    '60-80': [600000, 800000],
    '80-100': [800000, 1000000],
    gt100: [1000000, null],
  }
  const [min, max] = (activeTab.value === 'rent' ? mapRent : mapBuy)[pricePreset.value] || [null, null]
  query.minPrice = min
  query.maxPrice = max
}

const applyAreaPreset = () => {
  if (!areaPreset.value) {
    query.minArea = null
    query.maxArea = null
    return
  }
  if (areaPreset.value === 'custom') return
  const map = {
    lt50: [0, 50],
    '50-70': [50, 70],
    '70-90': [70, 90],
    '90-120': [90, 120],
    gt120: [120, null],
  }
  const [min, max] = map[areaPreset.value] || [null, null]
  query.minArea = min
  query.maxArea = max
}

const loadData = async () => {
  const res = await searchHouses(query)
  list.value = res.records || []
  total.value = res.total || 0
}

onMounted(() => {
  // 初始化时按默认租房 tab 加载对应状态
  restoreTabState('rent')
  lastTab.value = 'rent'
  loadData()
})

const onTabChange = (newTab) => {
  // 保存上一个 tab 的筛选条件
  saveTabState(lastTab.value)

  // 切换当前 tab 的类型并恢复对应筛选条件
  query.listingType = newTab === 'buy' ? 2 : 1
  query.pageNo = 1
  restoreTabState(newTab)

  lastTab.value = newTab
  loadData()
}

const onSearch = () => {
  query.pageNo = 1
  syncAmenities()
  loadData()
}

const onReset = () => {
  // 只重置当前 tab 的条件，另一套条件保持
  const target = activeTab.value === 'rent' ? rentState : buyState
  Object.assign(target, {
    province: '',
    city: '',
    district: '',
    houseType: '',
    minArea: null,
    maxArea: null,
    minPrice: null,
    maxPrice: null,
    rentMode: '',
    floorLevel: '',
    orientation: '',
    decoration: '',
    amenitiesArr: [],
    pricePreset: null,
    areaPreset: null,
  })

  restoreTabState(activeTab.value)
  query.pageNo = 1
  onSearch()
}

const onPageChange = (p) => {
  query.pageNo = p
  loadData()
}

const openDetail = async (row) => {
  detail.value = await getHouseDetail(row.id)
  detailVisible.value = true
}

const openAppointment = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入预约时间（格式：YYYY-MM-DD HH:mm）', '预约看房', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).catch(() => ({ value: '' }))
  if (!value) return
  const input = value.trim().replace('：', ':')
  const m = input.match(/^(\d{4})-(\d{1,2})-(\d{1,2})\s+(\d{1,2}):(\d{1,2})$/)
  if (!m) {
    ElMessage.error('时间格式不正确，请按 YYYY-MM-DD HH:mm 输入')
    return
  }
  const [, y, mo, d, hh, mm] = m
  const iso = y + '-' + mo.padStart(2, '0') + '-' + d.padStart(2, '0') + 'T' + hh.padStart(2, '0') + ':' + mm.padStart(2, '0') + ':00'
  await makeAppointment({ houseId: row.id, appointmentTime: iso })
  ElMessage.success('预约已提交，请等待房东确认')
}

const doToggleFav = async (row) => {
  await toggleFavorite(row.id)
  ElMessage.success('操作成功，已更新收藏')
}

const doCreateOrder = async (row, orderType) => {
  const user = store.state.user.info
  if (!user) {
    ElMessage.error('请先登录后再下单')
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
    const res = await createOrderApi(row.id, orderType)
    ElMessage.success('订单已创建，已生成合同草稿，请完善并确认')
    if (res?.contractId) {
      router.push(`/contracts/${res.contractId}`)
    }
  } catch (_) {
    // 错误已由 request 拦截器提示
  }
}
</script>

<style scoped>
.toolbar {
  margin-bottom: 12px;
  padding: 16px 18px;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 12px;
  background: #ffffff;
}
.pager { margin-top: 16px; text-align: right; }
.price-num { color: #f56c6c; font-weight: 500; }
.price-unit { margin-left: 4px; color: #666; font-size: 12px; }
.detail-content h3 {
  margin-bottom: 12px;
  font-size: 18px;
}
.detail-row { margin: 8px 0; }
.detail-row .label { color: #666; }
.detail-images { margin-top: 12px; display: flex; flex-wrap: wrap; }
.actions { display: flex; gap: 12px; margin-top: 12px; }
.range {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-left: 10px;
  margin-top: 6px;
}
.sep { color: #999; }
.house-card { margin-bottom: 12px; }
.card-body { display: flex; gap: 12px; }
.meta { flex: 1; min-width: 0; }
.addr { font-weight: 600; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.sub { color: #666; font-size: 12px; margin-top: 6px; }
.price { margin-top: 8px; }
.ops { margin-top: 10px; display: flex; gap: 8px; flex-wrap: wrap; }
.img-fallback { width: 160px; height: 120px; display:flex; align-items:center; justify-content:center; background:#f2f3f5; color:#999; border-radius:8px; }
</style>

<template>
  <div class="page-card">
    <h2 class="title">{{ isEdit ? '编辑房源' : '发布房源' }}</h2>
    <el-form ref="formRef" :model="form" label-width="100px">
      <el-form-item label="标题">
        <el-input v-model="form.title" placeholder="请输入标题" />
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="form.listingType" placeholder="请选择">
          <el-option :value="1" label="租赁" />
          <el-option :value="2" label="售卖" />
        </el-select>
      </el-form-item>
      <el-form-item label="省份">
        <el-input v-model="form.province" placeholder="省份" />
      </el-form-item>
      <el-form-item label="城市">
        <el-input v-model="form.city" placeholder="城市" />
      </el-form-item>
      <el-form-item label="区县">
        <el-input v-model="form.district" placeholder="区县" />
      </el-form-item>
      <el-form-item label="详细地址">
        <el-input v-model="form.address" placeholder="详细地址" />
      </el-form-item>
      <el-form-item label="户型">
        <el-input v-model="form.houseType" placeholder="如 3室2厅" />
      </el-form-item>
      <el-form-item label="面积(㎡)">
        <el-input-number v-model="form.area" :min="0" />
      </el-form-item>
      <el-form-item label="价格">
        <el-input-number v-model="form.price" :min="0" />
      </el-form-item>
      <el-form-item label="价格单位">
        <el-input v-model="form.priceUnit" :placeholder="form.listingType === 2 ? '元' : '元/月'" />
      </el-form-item>
      <el-form-item label="付款方式">
        <el-input v-model="form.paymentMethod" placeholder="如 月付/季付" />
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="4" placeholder="房源描述" />
      </el-form-item>

      <el-form-item label="标签">
        <div style="display: flex; flex-wrap: wrap; gap: 12px">
          <el-select v-if="form.listingType === 1" v-model="form.rentMode" placeholder="租房方式" clearable style="width: 160px">
            <el-option value="整租" label="整租" />
            <el-option value="合租" label="合租" />
          </el-select>
          <el-select v-if="form.listingType === 2" v-model="form.decoration" placeholder="房屋装修" clearable style="width: 160px">
            <el-option value="毛胚" label="毛胚" />
            <el-option value="已装修" label="已装修" />
            <el-option value="精修" label="精修" />
          </el-select>
          <el-select v-model="form.floorLevel" placeholder="楼层" clearable style="width: 140px">
            <el-option value="高" label="高" />
            <el-option value="中" label="中" />
            <el-option value="低" label="低" />
          </el-select>
          <el-select v-model="form.orientation" placeholder="朝向" clearable style="width: 140px">
            <el-option value="东" label="东" />
            <el-option value="南" label="南" />
            <el-option value="西" label="西" />
            <el-option value="北" label="北" />
          </el-select>
        </div>
        <div style="margin-top: 10px">
          <div style="margin-bottom: 6px; color: #666; font-size: 12px">其他（可多选）</div>
          <el-checkbox-group v-model="amenities">
            <el-checkbox label="独卫" />
            <el-checkbox label="近地铁" />
            <el-checkbox label="带阳台" />
          </el-checkbox-group>
          <div style="margin-top: 8px; display: flex; gap: 8px; align-items: center">
            <el-input v-model="amenityInput" placeholder="编辑标签（回车添加）" style="width: 240px" @keyup.enter="addAmenity" />
            <el-button @click="addAmenity">添加</el-button>
          </div>
          <div v-if="amenities.length" style="margin-top: 8px; display: flex; flex-wrap: wrap; gap: 8px">
            <el-tag v-for="t in amenities" :key="t" closable @close="removeAmenity(t)">{{ t }}</el-tag>
          </div>
        </div>
      </el-form-item>

      <el-form-item label="图片">
        <el-upload
          :file-list="fileList"
          :http-request="handleUpload"
          list-type="picture-card"
          :on-preview="handlePreview"
          :on-remove="handleRemove"
          accept="image/*"
        >
          <el-icon><Plus /></el-icon>
          <template #file="{ file }">
            <div style="position: relative; width: 100%; height: 100%">
              <img :src="file.url" style="width: 100%; height: 100%; object-fit: cover" />
              <div v-if="file.url === mainImageUrl" style="position:absolute; left:6px; top:6px; background:#409eff; color:#fff; font-size:12px; padding:2px 6px; border-radius:4px;">
                主图
              </div>
              <div style="position:absolute; right:6px; top:6px; display:flex; gap:6px">
                <el-button
                  size="small"
                  type="primary"
                  plain
                  style="padding: 2px 6px"
                  @click.stop="handlePreview(file)"
                >
                  查看
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  plain
                  style="padding: 2px 6px"
                  @click.stop="handleRemove(file)"
                >
                  删除
                </el-button>
              </div>
              <el-button
                size="small"
                type="primary"
                plain
                style="position:absolute; right:6px; bottom:6px;"
                @click.stop="setMain(file)"
              >
                设为主图
              </el-button>
            </div>
          </template>
        </el-upload>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit" :loading="submitting">{{ isEdit ? '保存' : '发布' }}</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { createHouse, updateHouse, getHouseDetail, uploadHouseImage, updateHouseImages } from '../../api/house'
import request from '../../api/request'

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return path.startsWith('/') ? base + path : base + '/' + path
}

const route = useRoute()
const router = useRouter()
const formRef = ref()
const submitting = ref(false)

const isEdit = ref(false)
const houseId = ref(null)

const form = reactive({
  title: '',
  listingType: 1,
  province: '',
  city: '',
  district: '',
  address: '',
  houseType: '',
  area: 0,
  price: 0,
  priceUnit: '',
  paymentMethod: '',
  description: '',
  rentMode: '',
  decoration: '',
  floorLevel: '',
  orientation: '',
  amenities: '',
})

const imageUrls = ref([])
const fileList = ref([])
const mainImageUrl = ref('')

const amenities = ref([])
const amenityInput = ref('')

const addAmenity = () => {
  const t = (amenityInput.value || '').trim()
  if (!t) return
  if (!amenities.value.includes(t)) {
    amenities.value.push(t)
  }
  amenityInput.value = ''
}

const removeAmenity = (t) => {
  const idx = amenities.value.indexOf(t)
  if (idx >= 0) amenities.value.splice(idx, 1)
}

watch(() => form.listingType, (v) => {
  // 按类型自动设置默认价格单位
  form.priceUnit = v === 2 ? '元' : '元/月'
  // 类型切换时清理专有标签
  if (v === 1) {
    form.decoration = ''
  } else {
    form.rentMode = ''
  }
}, { immediate: true })

const loadDetail = async (id) => {
  const d = await getHouseDetail(id)
  form.title = d.title || ''
  form.listingType = d.listingType ?? 1
  form.province = d.province || ''
  form.city = d.city || ''
  form.district = d.district || ''
  form.address = d.address || ''
  form.houseType = d.houseType || ''
  form.area = d.area ?? 0
  form.price = d.price ?? 0
  form.priceUnit = d.priceUnit || (d.listingType === 2 ? '元' : '元/月')
  form.paymentMethod = d.paymentMethod || ''
  form.description = d.description || ''
  form.rentMode = d.rentMode || ''
  form.decoration = d.decoration || ''
  form.floorLevel = d.floorLevel || ''
  form.orientation = d.orientation || ''
  amenities.value = (d.amenities || '').split(',').map(s => s.trim()).filter(Boolean)
  if (d.images && d.images.length) {
    imageUrls.value = d.images.map(i => i.imageUrl)
    fileList.value = d.images.map((i, idx) => ({
      url: getImageUrl(i.imageUrl),
      name: `img-${idx}`,
      // 确保删除时 uid 可用（编辑态加载的 fileList 之前缺少 uid 会导致删除逻辑不稳定）
      uid: `${i.imageUrl}-${idx}`,
    }))
    mainImageUrl.value = getImageUrl(d.images.find(x => x.isMain === 1)?.imageUrl || d.images[0].imageUrl)
  }
}

onMounted(async () => {
  const id = route.params.id
  if (id) {
    isEdit.value = true
    houseId.value = Number(id)
    await loadDetail(houseId.value)
  } else {
    form.priceUnit = '元/月'
  }
})

const handleUpload = async ({ file, onSuccess, onError }) => {
  try {
    const url = await uploadHouseImage(file)
    imageUrls.value.push(url)
    const item = {
      url: getImageUrl(url),
      name: file.name,
      uid: file.uid,
    }
    fileList.value.push(item)
    if (!mainImageUrl.value) {
      mainImageUrl.value = item.url
    }
    onSuccess?.(url, file)
  } catch (e) {
    onError?.(e)
    // 错误详情已由 request 拦截器提示，这里不再重复弹“上传失败”
  }
}

const setMain = (file) => {
  if (!file?.url) return
  mainImageUrl.value = file.url
  // 让主图排到第一张，后端会将第 1 张设为 is_main=1
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  const rawUrl = file.url.replace(base, '')?.replace('http://localhost:8080', '')
  const idx = imageUrls.value.findIndex(u => u === rawUrl || getImageUrl(u) === file.url)
  if (idx > 0) {
    const [u] = imageUrls.value.splice(idx, 1)
    imageUrls.value.unshift(u)
    const [f] = fileList.value.splice(idx, 1)
    fileList.value.unshift(f)
  }
}

const handleRemove = (uploadFile) => {
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  const absUrl = uploadFile.url
  const rawUrl =
    (absUrl ? absUrl.replace(base, '').replace('http://localhost:8080', '') : '') ||
    uploadFile.response

  // 从 imageUrls 移除（以“绝对 URL”优先匹配，确保不会漏删）
  imageUrls.value = imageUrls.value.filter((u) => {
    const uAbs = getImageUrl(u)
    return u !== rawUrl && uAbs !== absUrl
  })

  // 同步移除 fileList（用 uid/url 双条件兜底）
  fileList.value = fileList.value.filter((f) => {
    return f.uid !== uploadFile.uid && f.url !== absUrl
  })

  // 更新主图
  if (mainImageUrl.value && mainImageUrl.value === absUrl) {
    mainImageUrl.value = fileList.value[0]?.url || ''
  }
}

const handlePreview = (uploadFile) => {
  window.open(uploadFile.url, '_blank')
}

const onSubmit = async () => {
  if (!form.title?.trim()) {
    ElMessage.error('请输入标题')
    return
  }
  submitting.value = true
  try {
    form.amenities = amenities.value.join(',')
    if (isEdit.value && houseId.value) {
      await updateHouse(houseId.value, form)
      await updateHouseImages(houseId.value, [...imageUrls.value])
      ElMessage.success('保存成功，编辑的已上架房源需重新审核')
      router.push('/my-houses')
    } else {
      const id = await createHouse(form)
      await updateHouseImages(id, [...imageUrls.value])
      ElMessage.success('发布成功，等待审核')
      router.push('/my-houses')
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
</style>

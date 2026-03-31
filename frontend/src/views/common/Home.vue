<template>
  <div class="page-card">
    <h2 class="title">欢迎使用房屋租售平台</h2>

    <div v-if="recommendList.length" class="recommend-section">
      <div class="recommend-header">推荐房源</div>
      <el-carousel height="220px" indicator-position="outside" autoplay>
        <el-carousel-item v-for="item in recommendList" :key="item.id">
          <div class="rec-slide" @click="goDetail(item.id)">
            <div class="rec-img-wrap">
              <img class="rec-img" :src="getImageUrl(item.mainImageUrl)" alt="房源主图" />
            </div>
            <div class="rec-content">
              <div class="rec-type">
                {{ item.listingType === 1 ? '租赁' : '售卖' }}
              </div>
              <div class="rec-addr">
                {{ item.province }} {{ item.city }} {{ item.district }} {{ item.address }}
              </div>
              <div class="rec-price">
                {{ item.price }} {{ item.priceUnit || (item.listingType === 1 ? '元/月' : '元') }}
              </div>
              <div class="rec-actions">
                <el-button type="primary" link @click.stop="goDetail(item.id)">
                  查看详情
                </el-button>
              </div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <el-carousel height="260px" indicator-position="outside" autoplay>
      <el-carousel-item>
        <div class="slide s1">
          <div class="slide-title">租房更省心</div>
          <div class="slide-sub">多维筛选，快速找到合适房源</div>
        </div>
      </el-carousel-item>
      <el-carousel-item>
        <div class="slide s2">
          <div class="slide-title">买房更放心</div>
          <div class="slide-sub">成交信息透明，流程更清晰</div>
        </div>
      </el-carousel-item>
      <el-carousel-item>
        <div class="slide s3">
          <div class="slide-title">在线预约与交易</div>
          <div class="slide-sub">预约看房、合同确认、消息提醒一站式</div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="actions">
      <el-button type="primary" @click="$router.push('/houses')">立即找房</el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../../api/request'
import { recommendHouses } from '../../api/house'

const router = useRouter()
const recommendList = ref([])

const getImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  const base = request.defaults.baseURL || 'http://localhost:8080/api'
  return url.startsWith('/') ? base + url : base + '/' + url
}

const goDetail = (id) => {
  router.push(`/houses/${id}`)
}

const loadRecommend = async () => {
  try {
    const res = await recommendHouses()
    recommendList.value = Array.isArray(res) ? res : (res || [])
  } catch (e) {
    // 失败不影响首页其他内容
    recommendList.value = []
  }
}

onMounted(() => {
  loadRecommend()
})
</script>

<style scoped>
.title { margin-bottom: 12px; }
.actions { margin-top: 14px; }
.recommend-section {
  margin-bottom: 14px;
}
.recommend-header {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 10px;
}
.rec-slide {
  height: 220px;
  border-radius: 10px;
  background: #ffffff;
  display: flex;
  cursor: pointer;
  overflow: hidden;
  border: 1px solid #eef2f7;
}
.rec-img-wrap {
  width: 38%;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}
.rec-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.rec-content {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}
.rec-type {
  font-size: 14px;
  font-weight: 700;
  color: #0b3d91;
  margin-bottom: 8px;
}
.rec-addr {
  color: #374151;
  font-size: 13px;
  line-height: 1.5;
  margin-bottom: 10px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}
.rec-price {
  font-size: 18px;
  font-weight: 800;
  color: #f43f5e;
  margin-bottom: 10px;
}
.rec-actions {
  margin-top: auto;
}
.slide {
  height: 260px;
  border-radius: 10px;
  padding: 24px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.slide-title { font-size: 28px; font-weight: 700; margin-bottom: 8px; }
.slide-sub { font-size: 14px; opacity: 0.92; }
.s1 { background: linear-gradient(135deg, #409eff, #67c23a); }
.s2 { background: linear-gradient(135deg, #e6a23c, #f56c6c); }
.s3 { background: linear-gradient(135deg, #909399, #409eff); }
</style>


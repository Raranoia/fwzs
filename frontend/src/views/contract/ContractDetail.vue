<template>
  <div class="page-card" v-if="contract">
    <h2 class="title">合同详情 / 编辑</h2>
    <el-form label-width="120px">
      <el-divider>基本信息</el-divider>
      <el-form-item label="合同编号">
        <span>{{ contract.contractNo }}</span>
      </el-form-item>
      <el-form-item label="房源ID">
        <span>{{ contract.houseId }}</span>
      </el-form-item>
      <el-form-item label="合同类型">
        <span>{{ contract.contractType === 2 ? '房屋买卖合同' : '房屋租赁合同' }}</span>
      </el-form-item>
      <el-form-item label="状态">
        <span v-if="contract.contractStatus === 0">草稿</span>
        <span v-else-if="contract.contractStatus === 1">待签署</span>
        <span v-else-if="contract.contractStatus === 2">已完成</span>
        <span v-else-if="contract.contractStatus === 3">已终止</span>
        <span v-else>未知</span>
      </el-form-item>

      <el-divider>甲方（房东）信息</el-divider>
      <el-form-item label="姓名">
        <span>{{ contract.landlordName || '-' }}</span>
      </el-form-item>
      <el-form-item label="身份证号">
        <span>{{ contract.landlordIdCard || '-' }}</span>
      </el-form-item>
      <el-form-item label="联系电话">
        <span>{{ contract.landlordPhone || '-' }}</span>
      </el-form-item>
      <el-form-item label="联系地址">
        <span>{{ contract.landlordAddress || '-' }}</span>
      </el-form-item>

      <el-divider>乙方（租客/买家）信息</el-divider>
      <el-form-item label="姓名">
        <span>{{ contract.tenantName || '-' }}</span>
      </el-form-item>
      <el-form-item label="身份证号">
        <span>{{ contract.tenantIdCard || '-' }}</span>
      </el-form-item>
      <el-form-item label="联系电话">
        <span>{{ contract.tenantPhone || '-' }}</span>
      </el-form-item>
      <el-form-item label="联系地址">
        <span>{{ contract.tenantAddress || '-' }}</span>
      </el-form-item>

      <el-divider>房屋信息</el-divider>
      <el-form-item label="房屋地址">
        <span>{{ contract.houseFullAddress || '-' }}</span>
      </el-form-item>
      <el-form-item label="房屋面积">
        <span>{{ contract.houseArea || '-' }} ㎡</span>
      </el-form-item>

      <template v-if="contract.contractType === 1">
        <el-divider>租赁信息</el-divider>
        <el-form-item label="租赁开始日期">
          <el-date-picker
            v-model="form.rentStartDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            :disabled="!canEdit"
          />
        </el-form-item>
        <el-form-item label="租赁结束日期">
          <el-date-picker
            v-model="form.rentEndDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            :disabled="!canEdit"
          />
        </el-form-item>
        <el-form-item label="租赁时间（月）">
          <el-input-number
            v-model="form.rentMonths"
            :min="1"
            :disabled="!canEdit"
          />
        </el-form-item>
        <el-form-item label="租金总额">
          <span>{{ contract.rentAmount ?? '-' }}</span>
        </el-form-item>
      </template>
      <template v-else>
        <el-divider>成交信息</el-divider>
        <el-form-item label="成交价">
          <el-input-number
            v-model="form.salePrice"
            :min="0"
            :disabled="!canEdit"
          />
        </el-form-item>
      </template>

      <el-divider>其他</el-divider>
      <el-form-item label="房东签署时间">
        <span>{{ contract.landlordSignTime || '-' }}</span>
      </el-form-item>
      <el-form-item label="租客签署时间">
        <span>{{ contract.tenantSignTime || '-' }}</span>
      </el-form-item>
      <el-form-item label="合同文件">
        <el-button
          type="primary"
          size="small"
          @click="downloadDocx"
        >
          下载 DOCX
        </el-button>
      </el-form-item>

      <el-form-item v-if="canEdit">
        <el-button type="primary" :loading="saving" @click="onSave">保存编辑</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getContractDetail, editContract, downloadContractDocx } from '../../api/contract'

const route = useRoute()
const contract = ref(null)
const form = reactive({
  rentStartDate: '',
  rentEndDate: '',
  rentMonths: 1,
  salePrice: null,
})
const saving = ref(false)

const canEdit = computed(() => {
  return contract.value && (contract.value.contractStatus === 0 || contract.value.contractStatus === 1)
})

const loadData = async () => {
  const id = route.params.id
  contract.value = await getContractDetail(id)
  if (contract.value.contractType === 1) {
    form.rentStartDate = contract.value.rentStartDate || ''
    form.rentEndDate = contract.value.rentEndDate || ''
    form.rentMonths = contract.value.rentMonths || 1
  } else {
    form.salePrice = contract.value.salePrice
  }
}

const downloadDocx = async () => {
  const id = route.params.id
  const blob = await downloadContractDocx(id)
  const fileName = `${contract.value?.contractNo || 'contract'}.docx`
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = fileName
  document.body.appendChild(a)
  a.click()
  a.remove()
  window.URL.revokeObjectURL(url)
}

const onSave = async () => {
  if (!canEdit.value) {
    return
  }
  const id = route.params.id
  const payload = {
    contractType: contract.value.contractType,
  }
  if (contract.value.contractType === 1) {
    payload.rentStartDate = form.rentStartDate || null
    payload.rentEndDate = form.rentEndDate || null
    payload.rentMonths = form.rentMonths || 1
  } else {
    payload.salePrice = form.salePrice
  }
  saving.value = true
  try {
    await editContract(id, payload)
    ElMessage.success('已保存合同编辑')
    await loadData()
  } finally {
    saving.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
</style>


<template>
  <div class="page-card" v-if="form">
    <h2 class="title">个人中心</h2>
    <div class="action-bar">
      <el-button type="primary" @click="onEditInfo" v-if="!editingInfo">修改信息</el-button>
      <el-button @click="onCancelEdit" v-else>取消修改</el-button>
      <el-button type="warning" class="ml8" @click="showPwdDialog = true">修改密码</el-button>
    </div>
    <el-form :model="form" label-width="90px" style="max-width: 720px">
      <el-form-item label="用户名">
        <el-input v-model="form.username" placeholder="请输入用户名" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="昵称">
        <el-input v-model="form.nickname" placeholder="请输入昵称" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email" placeholder="请输入邮箱" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" placeholder="请输入手机号" :disabled="!editingInfo" />
      </el-form-item>
      <el-divider content-position="left">详细信息</el-divider>
      <el-form-item label="真实姓名">
        <el-input v-model="form.realName" placeholder="请输入真实姓名" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="身份证号">
        <el-input v-model="form.idCard" placeholder="请输入身份证号" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="省份">
        <el-input v-model="form.province" placeholder="省份" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="城市">
        <el-input v-model="form.city" placeholder="城市" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="区县">
        <el-input v-model="form.district" placeholder="区县" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="详细地址">
        <el-input v-model="form.detailAddress" placeholder="详细地址" :disabled="!editingInfo" />
      </el-form-item>
      <el-form-item label="默认地址">
        <el-switch
          v-model="form.defaultAddress"
          :active-value="true"
          :inactive-value="false"
          :disabled="!editingInfo"
        />
      </el-form-item>
      <el-form-item label="角色">
        <el-tag>{{ roleText }}</el-tag>
      </el-form-item>
      <el-form-item v-if="editingInfo">
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </el-form-item>
    </el-form>
  </div>
  <div v-else class="page-card">请先登录。</div>

  <el-dialog v-model="showPwdDialog" title="修改密码" width="400px" destroy-on-close>
    <el-form :model="pwdForm" label-width="90px">
      <el-form-item label="旧密码">
        <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
      </el-form-item>
      <el-form-item label="确认新密码">
        <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="showPwdDialog = false">取 消</el-button>
      <el-button type="primary" :loading="changingPwd" @click="onChangePassword">确 定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updateProfile, changePassword } from '../../api/user'

const store = useStore()
const router = useRouter()
const userInfo = computed(() => store.state.user.info)
const form = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  realName: '',
  idCard: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  defaultAddress: true,
})
const saving = ref(false)
const editingInfo = ref(false)

const showPwdDialog = ref(false)
const changingPwd = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

onMounted(async () => {
  if (!userInfo.value && store.state.user.token) {
    await store.dispatch('user/fetchUserInfo').catch(() => {})
  }
  if (userInfo.value) {
    Object.assign(form, {
      username: userInfo.value.username,
      nickname: userInfo.value.nickname,
      email: userInfo.value.email,
      phone: userInfo.value.phone,
      realName: userInfo.value.realName,
      idCard: userInfo.value.idCard,
      province: userInfo.value.province,
      city: userInfo.value.city,
      district: userInfo.value.district,
      detailAddress: userInfo.value.detailAddress,
      defaultAddress: userInfo.value.defaultAddress === 0 ? false : true,
    })
  }
})

const roleText = computed(() => {
  if (!userInfo.value) return '-'
  if (userInfo.value.role === 1) return '房东'
  if (userInfo.value.role === 2) return '管理员'
  return '客户'
})

const onEditInfo = () => {
  editingInfo.value = true
}

const onCancelEdit = () => {
  editingInfo.value = false
  if (userInfo.value) {
    Object.assign(form, {
      username: userInfo.value.username,
      nickname: userInfo.value.nickname,
      email: userInfo.value.email,
      phone: userInfo.value.phone,
      realName: userInfo.value.realName,
      idCard: userInfo.value.idCard,
      province: userInfo.value.province,
      city: userInfo.value.city,
      district: userInfo.value.district,
      detailAddress: userInfo.value.detailAddress,
      defaultAddress: userInfo.value.defaultAddress === 0 ? false : true,
    })
  }
}

const onSave = async () => {
  if (!editingInfo.value) return
  if (!form.username?.trim()) {
    ElMessage.error('用户名不能为空')
    return
  }
  saving.value = true
  try {
    await updateProfile({
      username: form.username,
      nickname: form.nickname,
      email: form.email,
      phone: form.phone,
      realName: form.realName,
      idCard: form.idCard,
      province: form.province,
      city: form.city,
      district: form.district,
      detailAddress: form.detailAddress,
      defaultAddress: form.defaultAddress,
    })
    // 更新 store 中的用户信息
    await store.dispatch('user/fetchUserInfo')
    ElMessage.success('保存成功')
    editingInfo.value = false
  } finally {
    saving.value = false
  }
}

const onChangePassword = async () => {
  if (!pwdForm.oldPassword || !pwdForm.newPassword || !pwdForm.confirmPassword) {
    ElMessage.error('请完整填写密码信息')
    return
  }
  if (pwdForm.newPassword === pwdForm.oldPassword) {
    ElMessage.error('新密码不能与旧密码相同')
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }
  changingPwd.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword,
      confirmPassword: pwdForm.confirmPassword,
    })
    ElMessage.success('密码修改成功，请重新登录')
    showPwdDialog.value = false
    await store.dispatch('user/logout')
    router.push('/login')
  } finally {
    changingPwd.value = false
  }
}
</script>

<style scoped>
.title {
  margin-bottom: 16px;
}
.action-bar {
  margin-bottom: 16px;
}
.ml8 {
  margin-left: 8px;
}
</style>


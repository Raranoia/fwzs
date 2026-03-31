<template>
  <div class="page-card login-page">
    <h2 class="title">用户登录</h2>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input v-model="form.password" type="password" placeholder="请输入密码" />
      </el-form-item>
      <el-form-item label="验证码" prop="captchaCode">
        <el-input
          v-model="form.captchaCode"
          placeholder="请输入验证码"
          style="width: 160px; margin-right: 8px"
        />
        <span class="captcha-text" @click="loadCaptcha">{{ captchaText }}</span>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="onSubmit">登录</el-button>
        <el-button link @click="goRegister">没有账号？去注册</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCaptcha } from '../../api/user'

const store = useStore()
const router = useRouter()
const route = useRoute()

const formRef = ref()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  captchaId: '',
  captchaCode: '',
})

const captchaText = ref('')

const loadCaptcha = async () => {
  const res = await getCaptcha()
  form.captchaId = res.captchaId
  captchaText.value = res.code
}

onMounted(loadCaptcha)

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaCode: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
}

const onSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await store.dispatch('user/login', form)
      await store.dispatch('user/fetchUserInfo')
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/home'
      router.push(redirect)
    } finally {
      loading.value = false
    }
  })
}

const goRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-page {
  max-width: 420px;
  margin: 60px auto;
}
.title {
  text-align: center;
  margin-bottom: 24px;
}
.captcha-text {
  display: inline-block;
  padding: 6px 10px;
  border-radius: 4px;
  background-color: #f5f5f5;
  cursor: pointer;
  user-select: none;
}
</style>


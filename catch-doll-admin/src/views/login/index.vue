<template>
  <div class="login-container">
    <div class="login-brand">
      <div class="brand-badge">电商运营后台</div>
      <h1>抓娃娃设备交易平台</h1>
      <p>统一管理商品、订单、收款和售后，让设备交易流程更清晰。</p>
      <div class="brand-metrics">
        <div>
          <strong>商品</strong>
          <span>上架与库存</span>
        </div>
        <div>
          <strong>订单</strong>
          <span>支付与履约</span>
        </div>
        <div>
          <strong>资金</strong>
          <span>对公与提现</span>
        </div>
      </div>
    </div>
    <el-card class="login-card" shadow="never">
      <div class="login-header">
        <h2>抓娃娃商城后台</h2>
        <p>请输入管理员、商家或验机师账号密码</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="密码" :prefix-icon="Lock" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { Lock, User } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { getUserRole, setToken, setUserInfo } from '@/utils/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true

  try {
    const res = await request({
      url: '/user/login',
      method: 'POST',
      data: form
    })

    const token = res.data?.token || res.data?.accessToken || ''
    const userInfo = res.data?.user || res.data?.userInfo || null

    setToken(token)
    setUserInfo(userInfo)

    ElMessage.success('登录成功')
    const role = getUserRole()
    if (role === 2) {
      router.push('/merchant/dashboard')
    } else if (role === 5) {
      router.push('/inspector/tasks')
    } else {
      router.push('/dashboard')
    }
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 56px;
  padding: 32px;
  background:
    linear-gradient(135deg, rgba(255, 90, 31, 0.95), rgba(255, 138, 61, 0.86)),
    #ff5a1f;
}

.login-brand {
  width: min(520px, 46vw);
  color: #fff;
}

.brand-badge {
  display: inline-flex;
  margin-bottom: 18px;
  padding: 8px 14px;
  border: 1px solid rgba(255, 255, 255, 0.38);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  font-size: 14px;
}

.login-brand h1 {
  margin: 0 0 14px;
  font-size: 42px;
  line-height: 1.18;
  letter-spacing: 0;
}

.login-brand p {
  max-width: 460px;
  margin: 0;
  color: rgba(255, 255, 255, 0.88);
  font-size: 17px;
  line-height: 1.8;
}

.brand-metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-top: 30px;
}

.brand-metrics div {
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.14);
}

.brand-metrics strong,
.brand-metrics span {
  display: block;
}

.brand-metrics strong {
  font-size: 18px;
}

.brand-metrics span {
  margin-top: 6px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
}

.login-card {
  width: 420px;
  border: 0;
  border-radius: 8px;
  box-shadow: 0 20px 60px rgba(127, 29, 29, 0.18);
}

.login-header {
  text-align: center;
  margin-bottom: 24px;
}

.login-header h2 {
  margin: 0 0 8px;
  color: var(--cd-title);
}

.login-header p {
  margin: 0;
  color: var(--cd-muted);
}

.login-btn {
  width: 100%;
  height: 40px;
  font-weight: 700;
}

@media (max-width: 900px) {
  .login-container {
    flex-direction: column;
    align-items: stretch;
    gap: 24px;
  }

  .login-brand {
    width: 100%;
  }

  .login-brand h1 {
    font-size: 32px;
  }

  .login-card {
    width: 100%;
  }
}

@media (max-width: 520px) {
  .login-container {
    padding: 20px;
  }

  .brand-metrics {
    grid-template-columns: 1fr;
  }
}
</style>

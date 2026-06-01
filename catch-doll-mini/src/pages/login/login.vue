<template>
  <view class="page">
    <view class="login-hero">
      <view class="hero-title">欢迎回来</view>
      <view class="hero-subtitle">登录后继续下单、查看订单和售后进度</view>
    </view>
    <view class="form login-card">
      <input v-model="form.username" class="input" placeholder="用户名" />
      <input v-model="form.password" class="input" password placeholder="密码" />
      <view class="button" @click="submit">登录</view>
    </view>
  </view>
</template>

<script setup>
import { reactive } from 'vue'
import { api } from '@/utils/api'

const form = reactive({ username: '', password: '' })

const submit = async () => {
  const data = await api.login(form)
  uni.setStorageSync('token', data.token)
  uni.setStorageSync('userInfo', data.user || data)
  uni.showToast({ title: '登录成功', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 300)
}
</script>

<style scoped>
.login-hero {
  padding: 40rpx 8rpx 28rpx;
}

.hero-title {
  color: #1f2937;
  font-size: 44rpx;
  font-weight: 800;
}

.hero-subtitle {
  margin-top: 10rpx;
  color: #6b7280;
  font-size: 26rpx;
}

.login-card {
  padding: 28rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}
</style>

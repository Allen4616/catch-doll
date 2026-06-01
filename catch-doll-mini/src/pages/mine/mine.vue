<template>
  <view class="page mine-page">
    <view class="profile-card" @click="handleProfileTap">
      <view class="avatar-wrap">
        <image v-if="avatarUrl" class="avatar" :src="avatarUrl" mode="aspectFill" />
        <view v-else class="avatar-placeholder">我</view>
      </view>
      <view class="profile-info">
        <view class="profile-name">{{ displayName }}</view>
        <view class="profile-desc">{{ accountDesc }}</view>
        <view v-if="isLoggedIn" class="profile-tag">普通用户</view>
      </view>
      <view v-if="!isLoggedIn" class="login-button" @click.stop="goLogin">立即登录</view>
    </view>

    <view class="section-card">
      <view class="section-head">
        <view class="section-title">我的订单</view>
        <view class="section-link" @click="goOrder('/pages/order/list')">全部订单 ></view>
      </view>
      <view class="order-grid">
        <view
          v-for="item in orderEntries"
          :key="item.label"
          class="order-entry"
          @click="goOrder(item.url)"
        >
          <view class="entry-icon">{{ item.icon }}</view>
          <view class="entry-label">{{ item.label }}</view>
        </view>
      </view>
    </view>

    <view class="asset-grid">
      <view
        v-for="item in assetEntries"
        :key="item.label"
        class="asset-entry"
        @click="item.action"
      >
        <view class="asset-value">
          {{ item.value }}
          <text v-if="item.badge" class="asset-badge">{{ item.badge }}</text>
        </view>
        <view class="asset-label">{{ item.label }}</view>
      </view>
    </view>

    <view class="section-card">
      <view class="section-title service-title">常用服务</view>
      <view
        v-for="item in serviceEntries"
        :key="item.label"
        class="service-row"
        :class="{ disabled: item.disabled }"
        @click="item.action"
      >
        <view class="service-left">
          <view class="service-icon">{{ item.icon }}</view>
          <view>
            <view class="service-label">{{ item.label }}</view>
            <view class="service-desc">{{ item.desc }}</view>
          </view>
        </view>
        <view class="service-arrow">{{ item.disabled ? '建设中' : '>' }}</view>
      </view>
    </view>

    <view class="support-card">
      <view class="support-title">帮助与保障</view>
      <view class="support-desc">订单问题可在售后进度中跟踪处理，优惠券、消息、积分和客服能力会陆续开放。</view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '@/utils/api'

const token = ref('')
const userInfo = ref({})
const messageUnreadCount = ref(null)

const isLoggedIn = computed(() => Boolean(token.value))
const avatarUrl = computed(() => userInfo.value.avatar || userInfo.value.avatarUrl || '')
const displayName = computed(() => {
  if (!isLoggedIn.value) return '登录后查看订单与权益'
  return userInfo.value.nickname ||
    userInfo.value.nickName ||
    userInfo.value.username ||
    userInfo.value.name ||
    maskPhone(userInfo.value.phone) ||
    '已登录用户'
})
const accountDesc = computed(() => {
  if (!isLoggedIn.value) return '统一管理订单、地址、购物车和售后服务'
  if (userInfo.value.phone) return maskPhone(userInfo.value.phone)
  if (userInfo.value.id || userInfo.value.userId) return `ID: ${userInfo.value.id || userInfo.value.userId}`
  return '账号资料已同步'
})

const orderEntries = [
  { label: '待付款', url: '/pages/order/list?status=0', icon: '付' },
  { label: '待发货', url: '/pages/order/list?status=1', icon: '发' },
  { label: '待收货', url: '/pages/order/list?status=2', icon: '收' },
  { label: '售后', url: '/pages/order/list?status=5', icon: '退' }
]

const messageUnreadText = computed(() => {
  if (!isLoggedIn.value || !messageUnreadCount.value) return ''
  return messageUnreadCount.value > 99 ? '99+' : String(messageUnreadCount.value)
})

const assetEntries = computed(() => [
  { label: '优惠券', value: '--', action: () => showComingSoon('优惠券') },
  { label: '积分', value: '--', action: () => showComingSoon('积分') },
  { label: '消息', value: messageUnreadText.value || '--', badge: messageUnreadText.value, action: () => goMessageCenter() }
])

const serviceEntries = [
  {
    label: '收货地址',
    desc: '管理常用收货信息',
    icon: '址',
    action: () => goAddress()
  },
  {
    label: '购物车',
    desc: '查看已选商品并结算',
    icon: '车',
    action: () => goCart()
  },
  {
    label: '售后/退款',
    desc: '查看售后进度并从订单发起申请',
    icon: '售',
    action: () => goRefund()
  },
  {
    label: '客服',
    desc: '功能建设中，可先通过订单售后反馈问题',
    icon: '客',
    disabled: true,
    action: () => showComingSoon('客服')
  }
]

function loadUserState() {
  token.value = uni.getStorageSync('token') || ''
  userInfo.value = uni.getStorageSync('userInfo') || {}
  loadMessageUnreadCount()
}

async function loadMessageUnreadCount() {
  messageUnreadCount.value = null
  if (!isLoggedIn.value) return
  try {
    const data = await api.messageList({ page: 1, size: 1, isRead: 0 })
    const total = Number(data?.total ?? data?.totalCount ?? data?.count ?? data?.records?.length ?? 0)
    messageUnreadCount.value = total > 0 ? total : 0
  } catch (error) {
    messageUnreadCount.value = null
  }
}

function maskPhone(phone) {
  const value = String(phone || '')
  if (value.length < 7) return value
  return `${value.slice(0, 3)}****${value.slice(-4)}`
}

function requireAccount() {
  if (isLoggedIn.value) return true
  uni.showToast({ title: '请先登录', icon: 'none' })
  setTimeout(() => {
    uni.navigateTo({ url: '/pages/login/login' })
  }, 300)
  return false
}

function goLogin() {
  uni.navigateTo({ url: '/pages/login/login' })
}

function handleProfileTap() {
  if (!isLoggedIn.value) {
    goLogin()
    return
  }
  uni.showToast({ title: '账号资料功能建设中', icon: 'none' })
}

function goOrder(url = '/pages/order/list') {
  if (!requireAccount()) return
  uni.navigateTo({ url })
}

function goAddress() {
  if (!requireAccount()) return
  uni.navigateTo({ url: '/pages/address/list' })
}

function goCart() {
  if (!requireAccount()) return
  uni.switchTab({ url: '/pages/cart/cart' })
}

function goRefund() {
  if (!requireAccount()) return
  uni.navigateTo({ url: '/pages/order/list?status=5' })
}

function goMessageCenter() {
  if (!requireAccount()) return
  uni.navigateTo({ url: '/pages/message/list' })
}

function showComingSoon(name) {
  if (!requireAccount()) return
  uni.showToast({ title: `${name}功能建设中`, icon: 'none' })
}

onShow(loadUserState)
</script>

<style scoped>
.mine-page {
  padding-bottom: 40rpx;
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  min-height: 220rpx;
  padding: 28rpx;
  box-sizing: border-box;
  color: #fff;
  background: linear-gradient(135deg, #ff5a1f 0%, #ff8a3d 100%);
  border-radius: 20rpx;
  box-shadow: 0 14rpx 32rpx rgba(255, 90, 31, 0.24);
}

.avatar-wrap,
.avatar,
.avatar-placeholder {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  flex: 0 0 96rpx;
}

.avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ff5a1f;
  font-size: 42rpx;
  font-weight: 800;
  background: #fff;
}

.profile-info {
  flex: 1;
  min-width: 0;
}

.profile-name {
  font-size: 38rpx;
  font-weight: 800;
  line-height: 1.25;
}

.profile-desc {
  margin-top: 10rpx;
  color: rgba(255, 255, 255, 0.82);
  font-size: 24rpx;
  line-height: 1.45;
}

.profile-tag {
  display: inline-flex;
  align-items: center;
  min-height: 36rpx;
  margin-top: 14rpx;
  padding: 0 14rpx;
  color: #8a320f;
  font-size: 22rpx;
  font-weight: 700;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 999rpx;
}

.login-button {
  flex: 0 0 auto;
  min-height: 64rpx;
  padding: 0 22rpx;
  display: flex;
  align-items: center;
  color: #ff5a1f;
  font-size: 24rpx;
  font-weight: 800;
  background: #fff;
  border-radius: 999rpx;
}

.section-card,
.support-card {
  margin-top: 20rpx;
  padding: 24rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.section-title {
  color: #1d2939;
  font-size: 30rpx;
  font-weight: 800;
}

.section-link {
  color: #98a2b3;
  font-size: 24rpx;
}

.order-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12rpx;
  margin-top: 24rpx;
}

.order-entry {
  min-height: 116rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10rpx;
}

.entry-icon,
.service-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ff5a1f;
  font-weight: 800;
  background: #fff1e8;
  border-radius: 50%;
}

.entry-icon {
  width: 52rpx;
  height: 52rpx;
  font-size: 24rpx;
}

.entry-label {
  color: #4b5563;
  font-size: 24rpx;
  line-height: 1.2;
}

.asset-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  margin-top: 20rpx;
}

.asset-entry {
  min-height: 120rpx;
  padding: 18rpx 12rpx;
  text-align: center;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
  box-sizing: border-box;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}

.asset-value {
  position: relative;
  color: #ff5a1f;
  font-size: 34rpx;
  font-weight: 800;
}

.asset-badge {
  position: absolute;
  top: -14rpx;
  right: 18rpx;
  min-width: 32rpx;
  height: 32rpx;
  padding: 0 8rpx;
  color: #fff;
  background: #f04438;
  border-radius: 999rpx;
  font-size: 20rpx;
  line-height: 32rpx;
  box-sizing: border-box;
}

.asset-label {
  margin-top: 8rpx;
  color: #667085;
  font-size: 24rpx;
}

.service-title {
  margin-bottom: 8rpx;
}

.service-row {
  min-height: 92rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  border-bottom: 1rpx solid #edf0f5;
}

.service-row:last-child {
  border-bottom: 0;
}

.service-row.disabled {
  opacity: 0.72;
}

.service-left {
  display: flex;
  align-items: center;
  gap: 18rpx;
  min-width: 0;
}

.service-icon {
  width: 44rpx;
  height: 44rpx;
  flex: 0 0 44rpx;
  font-size: 22rpx;
}

.service-label {
  color: #1d2939;
  font-size: 28rpx;
  font-weight: 700;
}

.service-desc {
  margin-top: 6rpx;
  color: #98a2b3;
  font-size: 22rpx;
  line-height: 1.35;
}

.service-arrow {
  flex: 0 0 auto;
  color: #98a2b3;
  font-size: 24rpx;
}

.support-title {
  color: #1d2939;
  font-size: 28rpx;
  font-weight: 800;
}

.support-desc {
  margin-top: 10rpx;
  color: #667085;
  font-size: 24rpx;
  line-height: 1.6;
}
</style>

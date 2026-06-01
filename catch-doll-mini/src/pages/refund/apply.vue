<template>
  <view class="page">
    <view class="refund-head">
      <view class="title">申请售后</view>
      <view class="muted">请保留问题描述和凭证，平台将按订单状态处理</view>
    </view>
    <view class="form refund-form">
      <input v-model="form.refundAmount" class="input" type="digit" placeholder="退款金额" />
      <input v-model="form.refundReason" class="input" placeholder="退款原因" />
      <input v-model="form.refundDesc" class="input" placeholder="问题描述" />
      <input v-model="form.images" class="input" placeholder="凭证图片URL" />
      <view class="button" @click="submit">提交售后</view>
    </view>
  </view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app'
import { reactive } from 'vue'
import { api, requireLogin } from '@/utils/api'

const form = reactive({ orderId: null, refundType: 1, refundAmount: '', refundReason: '', refundDesc: '', images: '' })

const submit = async () => {
  if (!requireLogin()) return
  await api.applyRefund({ ...form, refundAmount: Number(form.refundAmount) })
  uni.showToast({ title: '售后已提交', icon: 'success' })
  setTimeout(() => uni.navigateBack(), 300)
}

onLoad((options) => {
  form.orderId = Number(options.orderId)
  form.refundAmount = options.amount || ''
})
</script>

<style scoped>
.refund-head,
.refund-form {
  padding: 24rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}

.refund-head {
  margin-bottom: 20rpx;
  border-color: #ffe2d4;
  background: #fff7f2;
}
</style>

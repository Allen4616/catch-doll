<template>
  <view class="page message-detail-page">
    <view v-if="loading" class="item detail-loading">消息加载中...</view>

    <view v-else-if="errorMessage" class="empty-state detail-empty">
      <view class="empty-title">消息加载失败</view>
      <view class="empty-desc">{{ errorMessage }}</view>
      <view class="button empty-action" @click="loadDetail">重新加载</view>
    </view>

    <view v-else class="detail-stack">
      <view class="item detail-card">
        <view class="detail-tags">
          <text class="tag">{{ message.typeName }}</text>
          <text class="tag read-tag">{{ message.isRead ? '已读' : '未读' }}</text>
        </view>
        <view class="detail-title">{{ message.title }}</view>
        <view class="detail-time">{{ message.createTimeText }}</view>
        <view class="detail-content">{{ message.content }}</view>
      </view>

      <view class="item link-card">
        <view class="section-title">关联内容</view>
        <view class="link-desc">{{ linkDesc }}</view>
        <view v-if="canOpenLink" class="button link-action" @click="openBusinessLink">查看关联内容</view>
        <view v-else class="button secondary link-action" @click="showUnavailable">关联内容暂不可查看</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, requireLogin } from '@/utils/api'

const messageId = ref(null)
const message = ref(normalizeMessage())
const loading = ref(false)
const errorMessage = ref('')

const typeMeta = {
  1: { name: '系统通知' },
  2: { name: '订单通知' },
  3: { name: '售后通知' },
  4: { name: '活动通知' }
}

const linkTypeText = {
  1: '订单详情',
  2: '售后进度',
  3: '商品详情',
  4: '优惠券权益',
  5: '活动专区'
}

const canOpenLink = computed(() => {
  return Boolean(message.value.linkId && [1, 2, 3, 4, 5].includes(Number(message.value.linkType)))
})

const linkDesc = computed(() => {
  if (!message.value.linkType || !message.value.linkId) return '这是一条纯文本通知，可在当前页面查看完整内容。'
  return `${linkTypeText[message.value.linkType] || '关联业务'}：${message.value.linkId}`
})

function normalizeMessage(raw = {}) {
  const type = typeMeta[Number(raw.messageType)] || typeMeta[1]
  const isRead = raw.isRead === true || raw.isRead === 1 || raw.isRead === '1'
  return {
    ...raw,
    id: raw.id,
    title: raw.title || '未知消息',
    content: raw.content || '暂无内容',
    isRead,
    messageType: Number(raw.messageType || 1),
    typeName: type.name,
    linkType: Number(raw.linkType || 0),
    linkId: raw.linkId,
    createTimeText: formatTime(raw.createTime)
  }
}

async function loadDetail() {
  if (!requireLogin()) return
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await api.messageDetail(messageId.value)
    message.value = normalizeMessage(data)
    if (!message.value.isRead) {
      await api.markMessageRead(messageId.value)
      message.value.isRead = true
    }
  } catch (error) {
    errorMessage.value = error?.message || '消息详情暂时无法查看'
  } finally {
    loading.value = false
  }
}

function openBusinessLink() {
  const linkType = Number(message.value.linkType)
  const linkId = message.value.linkId
  if (linkType === 1) {
    uni.navigateTo({ url: `/pages/order/detail?id=${linkId}` })
    return
  }
  if (linkType === 2) {
    uni.navigateTo({ url: `/pages/order/list?status=5&relatedId=${linkId}` })
    return
  }
  if (linkType === 3) {
    uni.navigateTo({ url: `/pages/goods/detail?id=${linkId}` })
    return
  }
  if (linkType === 4) {
    uni.switchTab({ url: '/pages/index/index' })
    uni.showToast({ title: '请在首页优惠券模块查看权益', icon: 'none' })
    return
  }
  if (linkType === 5) {
    uni.switchTab({ url: '/pages/index/index' })
    uni.showToast({ title: '请在首页活动专区查看', icon: 'none' })
    return
  }
  showUnavailable()
}

function showUnavailable() {
  uni.showToast({ title: '关联内容暂不可查看', icon: 'none' })
}

function formatTime(value) {
  if (!value) return '时间待同步'
  const normalized = String(value).replace('T', ' ')
  return normalized.length > 16 ? normalized.slice(0, 16) : normalized
}

onLoad((options) => {
  messageId.value = options.id
  loadDetail()
})
</script>

<style scoped>
.message-detail-page {
  padding-bottom: 40rpx;
}

.detail-stack {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.detail-card {
  padding: 30rpx 28rpx;
}

.detail-tags {
  display: flex;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.read-tag {
  color: #12b76a;
  background: #ecfdf3;
}

.detail-title {
  color: #1d2939;
  font-size: 36rpx;
  font-weight: 900;
  line-height: 48rpx;
  word-break: break-all;
}

.detail-time {
  margin-top: 14rpx;
  color: #98a2b3;
  font-size: 24rpx;
}

.detail-content {
  margin-top: 28rpx;
  color: #4b5563;
  font-size: 28rpx;
  line-height: 48rpx;
  white-space: pre-wrap;
  word-break: break-all;
}

.link-card {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.section-title {
  color: #1d2939;
  font-size: 30rpx;
  font-weight: 800;
}

.link-desc {
  color: #667085;
  font-size: 25rpx;
  line-height: 40rpx;
  word-break: break-all;
}

.link-action {
  width: 260rpx;
}

.detail-loading,
.detail-empty {
  margin-top: 120rpx;
  color: #667085;
  text-align: center;
}

.empty-action {
  width: 240rpx;
  margin: 24rpx auto 0;
}
</style>

<template>
  <view class="page message-list-page">
    <scroll-view scroll-x class="filter-scroll">
      <view class="filter-row">
        <view
          v-for="item in filters"
          :key="item.key"
          class="filter-chip"
          :class="{ active: currentFilter === item.key }"
          @click="switchFilter(item.key)"
        >
          {{ item.label }}
        </view>
      </view>
    </scroll-view>

    <view class="action-bar">
      <view>
        <view class="bar-title">{{ currentFilterMeta.title }}</view>
        <view class="bar-desc">{{ unreadCount > 0 ? `未读 ${unreadCount} 条` : '暂无未读' }}</view>
      </view>
      <view class="read-all" :class="{ disabled: unreadCount === 0 }" @click="handleReadAll">全部已读</view>
    </view>

    <view v-if="loading && !messages.length" class="skeleton-list">
      <view v-for="item in 4" :key="item" class="skeleton-card"></view>
    </view>

    <view v-else-if="errorMessage && !messages.length" class="empty-state message-empty">
      <view class="empty-title">消息加载失败，请检查网络后重试</view>
      <view class="empty-desc">{{ errorMessage }}</view>
      <view class="button empty-action" @click="reload">重新加载</view>
    </view>

    <view v-else-if="messages.length" class="list">
      <view
        v-for="item in messages"
        :key="item.id"
        class="item message-card"
        :class="{ unread: !item.isRead }"
        @click="goDetail(item)"
      >
        <view class="message-icon" :class="item.typeClass">{{ item.typeShort }}</view>
        <view class="message-main">
          <view class="message-head">
            <view class="message-title">{{ item.title }}</view>
            <view class="message-head-actions">
              <view v-if="!item.isRead" class="unread-badge">未读</view>
              <view class="more-action" @click.stop="openMessageActions(item)">更多</view>
            </view>
          </view>
          <view class="message-content">{{ item.content }}</view>
          <view class="message-meta">
            <view class="meta-text">
              <text>{{ item.typeName }}</text>
              <text>{{ item.createTimeText }}</text>
            </view>
            <view class="detail-link" @click.stop="goDetail(item)">查看详情</view>
          </view>
        </view>
      </view>
      <view v-if="errorMessage" class="bottom-error" @click="loadMessages">加载失败，点此重试</view>
      <view v-else-if="finished" class="bottom-tip">没有更多消息了</view>
      <view v-else-if="loading" class="bottom-tip">加载中...</view>
    </view>

    <view v-else class="empty-state message-empty">
      <view class="empty-title">{{ emptyState.title }}</view>
      <view class="empty-desc">{{ emptyState.desc }}</view>
      <view class="button empty-action" @click="handleEmptyAction">{{ emptyState.action }}</view>
    </view>
  </view>
</template>

<script setup>
import { onLoad, onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, requireLogin } from '@/utils/api'

const page = ref(1)
const pageSize = 10
const total = ref(0)
const unreadCount = ref(0)
const loading = ref(false)
const finished = ref(false)
const errorMessage = ref('')
const loginEmptyTitle = '登录后查看消息'
const messages = ref([])
const currentFilter = ref('all')

const typeMeta = {
  1: { name: '系统通知', short: '系', className: 'system' },
  2: { name: '订单通知', short: '单', className: 'order' },
  3: { name: '售后通知', short: '售', className: 'refund' },
  4: { name: '活动通知', short: '活', className: 'activity' }
}

const filters = [
  { key: 'all', label: '全部', title: '全部消息' },
  { key: 'unread', label: '未读', title: '未读消息', isRead: 0 },
  { key: 'read', label: '已读', title: '已读消息', isRead: 1 },
  { key: 'system', label: '系统', title: '系统通知', messageType: 1 },
  { key: 'order', label: '订单', title: '订单通知', messageType: 2 },
  { key: 'refund', label: '售后', title: '售后通知', messageType: 3 },
  { key: 'activity', label: '活动', title: '活动通知', messageType: 4 }
]

const currentFilterMeta = computed(() => filters.find((item) => item.key === currentFilter.value) || filters[0])
const emptyState = computed(() => {
  const titleMap = {
    all: '暂无消息',
    unread: '暂无未读消息',
    read: '暂无已读消息',
    system: '暂无系统通知',
    order: '暂无订单通知',
    refund: '暂无售后通知',
    activity: '暂无活动通知'
  }
  return {
    title: titleMap[currentFilter.value] || '暂无消息',
    desc: currentFilter.value === 'all' ? '订单、支付和售后进展会显示在这里' : '当前筛选下还没有新通知',
    action: currentFilter.value === 'all' ? '去首页' : '查看全部'
  }
})

function normalizeMessage(raw = {}) {
  const type = typeMeta[Number(raw.messageType)] || typeMeta[1]
  const isRead = raw.isRead === true || raw.isRead === 1 || raw.isRead === '1'
  return {
    ...raw,
    id: raw.id,
    title: raw.title || '未知消息',
    content: raw.content || raw.summary || '暂无内容',
    isRead,
    messageType: Number(raw.messageType || 1),
    typeName: type.name,
    typeShort: type.short,
    typeClass: type.className,
    linkType: Number(raw.linkType || 0),
    linkId: raw.linkId,
    createTimeText: formatTime(raw.createTime)
  }
}

function normalizeList(data) {
  const records = Array.isArray(data) ? data : (data?.records || data?.list || [])
  total.value = Number(data?.total ?? data?.totalCount ?? records.length)
  return records.map(normalizeMessage)
}

function buildQuery() {
  const meta = currentFilterMeta.value
  const query = { page: page.value, size: pageSize }
  if (meta.messageType) query.messageType = meta.messageType
  if (meta.isRead !== undefined) query.isRead = meta.isRead
  return query
}

async function loadUnreadCount() {
  try {
    const data = await api.messageList({ page: 1, size: 1, isRead: 0 })
    const records = data?.records || data?.list || []
    unreadCount.value = Number(data?.total ?? data?.totalCount ?? records.length ?? 0)
  } catch (error) {
    unreadCount.value = 0
  }
}

async function loadMessages(reset = false) {
  if (!requireLogin()) {
    errorMessage.value = loginEmptyTitle
    return
  }
  if (loading.value || (finished.value && !reset)) return
  if (reset) {
    page.value = 1
    finished.value = false
    errorMessage.value = ''
  }
  loading.value = true
  try {
    const data = await api.messageList(buildQuery())
    const nextRecords = normalizeList(data)
    messages.value = page.value === 1 ? nextRecords : messages.value.concat(nextRecords)
    const loaded = messages.value.length
    finished.value = nextRecords.length < pageSize || (total.value > 0 && loaded >= total.value)
    page.value += 1
    errorMessage.value = ''
    await loadUnreadCount()
  } catch (error) {
    errorMessage.value = error?.message || '消息加载失败，请检查网络后重试'
  } finally {
    loading.value = false
    uni.stopPullDownRefresh()
  }
}

function reload() {
  loadMessages(true)
}

function switchFilter(key) {
  if (currentFilter.value === key) return
  currentFilter.value = key
  loadMessages(true)
}

async function handleRead(item) {
  await api.markMessageRead(item.id)
  item.isRead = true
  await loadUnreadCount()
}

async function openMessageActions(item) {
  const itemList = item.isRead ? ['删除消息'] : ['标记已读', '删除消息']
  try {
    const result = await uni.showActionSheet({ itemList })
    const selected = itemList[result.tapIndex]
    if (selected === '标记已读') {
      await handleRead(item)
      return
    }
    if (selected === '删除消息') {
      await handleDelete(item)
    }
  } catch (error) {
    // 用户取消更多操作时，UniApp 会进入 reject 分支。
  }
}

async function handleReadAll() {
  if (unreadCount.value === 0) return
  const result = await uni.showModal({
    title: '全部已读',
    content: '确认将所有未读消息全部标记为已读？',
    confirmText: '确认'
  })
  if (!result.confirm) return
  await api.markAllMessagesRead()
  uni.showToast({ title: '已全部标记为已读', icon: 'success' })
  loadMessages(true)
}

async function handleDelete(item) {
  const result = await uni.showModal({
    title: '删除消息',
    content: '删除后该消息将不再显示，确认删除？',
    confirmText: '删除'
  })
  if (!result.confirm) return
  await api.deleteMessage(item.id)
  messages.value = messages.value.filter((message) => message.id !== item.id)
  if (!item.isRead) await loadUnreadCount()
}

function goDetail(item) {
  uni.navigateTo({ url: `/pages/message/detail?id=${item.id}` })
}

function handleEmptyAction() {
  if (currentFilter.value === 'all') {
    uni.switchTab({ url: '/pages/index/index' })
    return
  }
  switchFilter('all')
}

function formatTime(value) {
  if (!value) return '时间待同步'
  const normalized = String(value).replace('T', ' ')
  return normalized.length > 16 ? normalized.slice(0, 16) : normalized
}

onLoad((options) => {
  if (options.messageType) {
    const matched = filters.find((item) => String(item.messageType) === String(options.messageType))
    if (matched) currentFilter.value = matched.key
  }
})

onShow(() => loadMessages(true))
onPullDownRefresh(() => loadMessages(true))
onReachBottom(() => loadMessages())
</script>

<style scoped>
.message-list-page {
  padding-bottom: 40rpx;
}

.filter-scroll {
  white-space: nowrap;
  margin-bottom: 18rpx;
}

.filter-row {
  display: flex;
  gap: 12rpx;
}

.filter-chip {
  flex: 0 0 auto;
  padding: 14rpx 24rpx;
  color: #667085;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.filter-chip.active {
  color: #fff;
  background: #ff5a1f;
  border-color: #ff5a1f;
}

.action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
  margin-bottom: 20rpx;
  padding: 22rpx 24rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
}

.bar-title {
  color: #1d2939;
  font-size: 30rpx;
  font-weight: 800;
}

.bar-desc {
  margin-top: 6rpx;
  color: #98a2b3;
  font-size: 23rpx;
}

.read-all {
  flex: 0 0 auto;
  color: #ff5a1f;
  font-size: 25rpx;
  font-weight: 800;
}

.read-all.disabled {
  color: #98a2b3;
}

.message-card {
  display: flex;
  gap: 18rpx;
  min-height: 120rpx;
}

.message-card.unread {
  border-left: 6rpx solid #ff5a1f;
}

.message-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56rpx;
  height: 56rpx;
  flex: 0 0 56rpx;
  color: #fff;
  background: #2563eb;
  border-radius: 50%;
  font-size: 24rpx;
  font-weight: 800;
}

.message-icon.order {
  background: #ff5a1f;
}

.message-icon.refund {
  background: #f79009;
}

.message-icon.activity {
  background: #12b76a;
}

.message-main {
  flex: 1;
  min-width: 0;
}

.message-head,
.message-head-actions,
.message-meta,
.meta-text {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.message-head {
  justify-content: space-between;
}

.message-title {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  color: #1d2939;
  font-size: 28rpx;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.message-card:not(.unread) .message-title {
  font-weight: 500;
}

.message-head-actions {
  flex: 0 0 auto;
}

.unread-badge {
  min-width: 56rpx;
  padding: 6rpx 12rpx;
  color: #ff5a1f;
  background: #fff1e8;
  border-radius: 999rpx;
  font-size: 20rpx;
  font-weight: 800;
  line-height: 1;
  text-align: center;
}

.more-action {
  min-height: 44rpx;
  padding: 0 12rpx;
  display: flex;
  align-items: center;
  color: #667085;
  background: #f8fafc;
  border-radius: 8rpx;
  font-size: 22rpx;
  font-weight: 700;
}

.message-content {
  display: -webkit-box;
  overflow: hidden;
  margin-top: 12rpx;
  color: #4b5563;
  font-size: 25rpx;
  line-height: 38rpx;
  text-overflow: ellipsis;
  word-break: break-all;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.message-card:not(.unread) .message-content {
  color: #98a2b3;
}

.message-meta {
  justify-content: space-between;
  margin-top: 14rpx;
  color: #98a2b3;
  font-size: 22rpx;
}

.meta-text {
  min-width: 0;
  flex: 1;
}

.detail-link {
  flex: 0 0 auto;
  color: #ff5a1f;
  font-size: 22rpx;
  font-weight: 800;
}

.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.skeleton-card {
  height: 150rpx;
  background: linear-gradient(90deg, #fff 0%, #f2f4f7 50%, #fff 100%);
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
}

.message-empty {
  margin-top: 120rpx;
}

.empty-action {
  width: 240rpx;
  margin: 24rpx auto 0;
}

.bottom-tip,
.bottom-error {
  padding: 24rpx 0;
  color: #98a2b3;
  font-size: 24rpx;
  text-align: center;
}

.bottom-error {
  color: #f04438;
}
</style>

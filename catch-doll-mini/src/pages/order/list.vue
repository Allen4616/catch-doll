<template>
  <view class="page order-list-page">
    <view class="order-tabs">
      <view
        v-for="item in filters"
        :key="item.label"
        class="tab-item"
        :class="{ active: status === item.value }"
        @click="switchStatus(item.value)"
      >
        {{ item.label }}
      </view>
    </view>

    <view v-if="orders.length" class="list">
      <view v-for="item in orders" :key="item.id" class="item order-card" @click="goDetail(item.id)">
        <view class="order-card-head">
          <view class="order-no">订单号 {{ item.orderNo || item.id }}</view>
          <view class="status-tag" :class="statusClass(item.orderStatus)">{{ statusText[item.orderStatus] || '未知状态' }}</view>
        </view>

        <view class="goods-summary">
          <image v-if="item.goodsImage" class="goods-image" :src="resolveAssetUrl(item.goodsImage)" mode="aspectFill" />
          <view v-else class="goods-image goods-placeholder">订单</view>
          <view class="goods-info">
            <view class="goods-name">{{ item.goodsName || summaryName(item) }}</view>
            <view class="muted">{{ quantityText(item) }}</view>
            <view v-if="item.createTime" class="muted">下单时间 {{ item.createTime }}</view>
          </view>
        </view>

        <view class="order-tip">{{ statusTip(item) }}</view>

        <view class="order-foot">
          <view>
            <view class="muted amount-label">{{ amountLabel(item) }}</view>
            <view class="price">¥{{ formatAmount(item.payAmount) }}</view>
          </view>
          <view class="action-group">
            <view class="button ghost order-action" @click.stop="goDetail(item.id)">查看详情</view>
            <view
              class="button order-action primary-action"
              :class="getOrderPrimaryAction(item).variant"
              @click.stop="handlePrimaryAction(item)"
            >
              {{ getOrderPrimaryAction(item).label }}
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-else class="empty-state order-empty">
      <view class="empty-title">{{ emptyState.title }}</view>
      <view class="empty-desc">{{ emptyState.desc }}</view>
      <view class="button empty-action" @click="handleEmptyAction">{{ emptyState.action }}</view>
    </view>
  </view>
</template>

<script setup>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, requireLogin, resolveAssetUrl } from '@/utils/api'

const status = ref(undefined)
const orders = ref([])
const filters = [
  { label: '全部', value: undefined },
  { label: '待付款', value: 0 },
  { label: '待发货', value: 1 },
  { label: '待收货', value: 2 },
  { label: '售后', value: 5 }
]

const statusText = {
  0: '待支付',
  1: '待发货',
  2: '待收货',
  3: '已完成',
  4: '已取消',
  5: '退款中',
  6: '已退款',
  7: '待确认运费',
  8: '待确认收款'
}

const emptyCopy = {
  undefined: { title: '暂无订单', desc: '去挑选设备、配件或耗材，下单后会显示在这里', action: '去首页逛逛' },
  0: { title: '暂无待付款订单', desc: '已提交未付款的订单会显示在这里', action: '去购物车' },
  1: { title: '暂无待发货订单', desc: '商家确认后会进入发货流程', action: '查看全部' },
  2: { title: '暂无待收货订单', desc: '已发货订单会显示物流与确认收货入口', action: '查看全部' },
  5: { title: '暂无售后记录', desc: '退款、退货或售后申请会显示在这里', action: '查看全部' }
}

const emptyState = computed(() => emptyCopy[String(status.value)] || emptyCopy.undefined)

const getOrderPrimaryAction = (order) => {
  if (order.payStatus === 6) return { label: '重新上传凭证', variant: 'danger' }
  if (order.orderStatus === 8 && order.payStatus === 5) return { label: '查看审核进度', variant: 'secondary' }

  const actionMap = {
    0: { label: '去支付', variant: 'success' },
    1: { label: '查看发货进度', variant: 'secondary' },
    2: { label: '确认收货', variant: 'success' },
    3: { label: '再买一单', variant: 'secondary' },
    4: { label: '查看详情', variant: 'ghost' },
    5: { label: '售后进度', variant: 'warning' },
    6: { label: '查看退款', variant: 'ghost' },
    7: { label: '等待商家确认', variant: 'disabled' },
    8: { label: '查看凭证', variant: 'secondary' }
  }
  return actionMap[order.orderStatus] || { label: '查看详情', variant: 'ghost' }
}

const statusTip = (order) => {
  if (order.payStatus === 6) return '对公凭证被拒绝，可重新上传凭证后提交审核'
  const tips = {
    0: '请尽快完成支付，也可提交对公转账凭证',
    1: '商家正在备货，请等待发货',
    2: '商品已发货，收到货后请确认收货',
    3: '订单已完成，可查看订单信息',
    4: order.closeReason || '订单已取消，如仍需购买请重新下单',
    5: '售后处理中，请关注审核结果',
    6: '退款已完成',
    7: '商家确认运费后可继续支付',
    8: '对公凭证审核中，请等待平台确认'
  }
  return tips[order.orderStatus] || '查看详情了解订单进度'
}

const statusClass = (orderStatus) => ({
  0: 'status-warn',
  1: 'status-info',
  2: 'status-blue',
  3: 'status-success',
  4: 'status-gray',
  5: 'status-danger',
  6: 'status-gray',
  7: 'status-warn',
  8: 'status-info'
}[orderStatus] || 'status-gray')

const summaryName = (order) => {
  if (order.items?.length) return order.items[0].goodsName || '查看详情了解商品明细'
  return '查看详情了解商品明细'
}

const quantityText = (order) => {
  if (order.quantity) return `共 ${order.quantity} 件`
  if (order.items?.length) {
    const total = order.items.reduce((sum, item) => sum + Number(item.quantity || 0), 0)
    return total > 0 ? `共 ${total} 件` : `共 ${order.items.length} 件商品`
  }
  return '商品明细以详情页为准'
}

const amountLabel = (order) => order.orderStatus === 0 ? '应付' : '实付'
const formatAmount = (amount) => Number(amount || 0).toFixed(2)

const switchStatus = (value) => {
  status.value = value
  loadData()
}

const loadData = async () => {
  if (!requireLogin()) return
  const data = await api.orderList({ page: 1, size: 50, status: status.value })
  orders.value = data.records || []
}

const goDetail = (id, focus = '') => {
  const query = focus ? `&focus=${focus}` : ''
  uni.navigateTo({ url: `/pages/order/detail?id=${id}${query}` })
}

const handlePrimaryAction = (order) => {
  const action = getOrderPrimaryAction(order)
  if (action.variant === 'disabled') {
    uni.showToast({ title: '等待商家确认后再继续操作', icon: 'none' })
    goDetail(order.id)
    return
  }
  if (order.orderStatus === 2) {
    goDetail(order.id, 'receive')
    return
  }
  if (order.orderStatus === 3 && order.goodsId) {
    uni.navigateTo({ url: `/pages/goods/detail?id=${order.goodsId}` })
    return
  }
  goDetail(order.id, action.label.includes('凭证') || action.label.includes('支付') ? 'payment' : '')
}

const handleEmptyAction = () => {
  if (status.value === undefined) {
    uni.switchTab({ url: '/pages/index/index' })
    return
  }
  if (status.value === 0) {
    uni.switchTab({ url: '/pages/cart/cart' })
    return
  }
  switchStatus(undefined)
}

onLoad((options) => {
  if (options.status !== undefined && options.status !== '') {
    status.value = Number(options.status)
  }
})

onShow(loadData)
</script>

<style scoped>
.order-list-page {
  padding-bottom: 40rpx;
}

.order-tabs {
  display: flex;
  gap: 12rpx;
  overflow-x: auto;
  padding: 12rpx;
  margin-bottom: 20rpx;
  background: #fff;
  border-radius: 16rpx;
  border: 1rpx solid #edf0f5;
}

.tab-item {
  flex: 0 0 auto;
  padding: 14rpx 22rpx;
  color: #6b7280;
  background: #f6f7fb;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.tab-item.active {
  color: #fff;
  background: #ff5a1f;
}

.order-card {
  gap: 18rpx;
}

.order-card-head,
.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.order-no {
  flex: 1;
  min-width: 0;
  color: #1d2939;
  font-size: 26rpx;
  font-weight: 800;
  word-break: break-all;
}

.goods-summary {
  display: flex;
  gap: 18rpx;
  padding: 18rpx 0;
  border-top: 1rpx solid #edf0f5;
  border-bottom: 1rpx solid #edf0f5;
}

.goods-image {
  width: 132rpx;
  height: 132rpx;
  flex: 0 0 132rpx;
  border-radius: 14rpx;
  background: #fff1e8;
}

.goods-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ff5a1f;
  font-size: 24rpx;
  font-weight: 800;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.goods-name {
  color: #1d2939;
  font-size: 28rpx;
  font-weight: 800;
  line-height: 1.45;
}

.order-tip {
  color: #667085;
  font-size: 24rpx;
  line-height: 1.5;
}

.amount-label {
  margin-bottom: 4rpx;
}

.action-group {
  display: flex;
  justify-content: flex-end;
  gap: 12rpx;
  flex-wrap: wrap;
}

.order-action {
  min-height: 60rpx;
  padding: 0 22rpx;
  font-size: 24rpx;
}

.primary-action.success {
  color: #fff;
  background: #ff5a1f;
}

.primary-action.secondary,
.button.secondary {
  color: #ff5a1f;
  background: #fff1e8;
}

.primary-action.warning {
  color: #b45309;
  background: #fff7ed;
}

.primary-action.danger {
  color: #fff;
  background: #ef4444;
}

.primary-action.ghost,
.button.ghost {
  color: #4b5563;
  background: #fff;
  border: 1rpx solid #edf0f5;
}

.primary-action.disabled {
  color: #98a2b3;
  background: #f2f4f7;
}

.status-warn {
  color: #b45309;
  background: #fff7ed;
}

.status-info,
.status-blue {
  color: #2563eb;
  background: #eff6ff;
}

.status-success {
  color: #16a34a;
  background: #f0fdf4;
}

.status-danger {
  color: #ef4444;
  background: #fef2f2;
}

.status-gray {
  color: #667085;
  background: #f2f4f7;
}

.order-empty {
  margin-top: 120rpx;
}

.empty-action {
  width: 240rpx;
  margin: 24rpx auto 0;
}
</style>

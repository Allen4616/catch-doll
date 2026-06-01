<template>
  <view class="page order-detail-page">
    <view class="item status-head-card" :class="statusClass(order.orderStatus)">
      <view class="status-title-row">
        <view>
          <view class="status-title">{{ statusMeta.title }}</view>
          <view class="status-desc">{{ statusMeta.desc }}</view>
        </view>
        <view class="status-tag">{{ statusText[order.orderStatus] || '未知状态' }}</view>
      </view>
      <view class="status-summary">
        <view>
          <view class="muted">订单号</view>
          <view class="summary-value">{{ order.orderNo || '-' }}</view>
        </view>
        <view>
          <view class="muted">应付金额</view>
          <view class="price summary-price">¥{{ formatAmount(order.payAmount) }}</view>
        </view>
      </view>
    </view>

    <view class="item order-timeline">
      <view class="section-title">订单时间线</view>
      <view v-if="timelineNotice" class="timeline-notice">{{ timelineNotice }}</view>
      <view class="timeline-list">
        <view
          v-for="(node, index) in timelineNodes"
          :key="`${node.title}-${index}`"
          class="timeline-node"
          :class="{ current: index === timelineNodes.length - 1, abnormal: node.abnormal }"
        >
          <view class="timeline-dot"></view>
          <view class="timeline-content">
            <view class="timeline-title">{{ node.title }}</view>
            <view v-if="node.desc" class="muted">{{ node.desc }}</view>
            <view v-if="node.time" class="timeline-time">{{ node.time }}</view>
            <view v-if="node.source" class="timeline-source">{{ node.source }}</view>
          </view>
        </view>
      </view>
    </view>

    <view class="item order-info-card">
      <view class="section-title">收货信息</view>
      <view class="info-line">收货人：{{ order.receiverName || '-' }} {{ order.receiverPhone || '' }}</view>
      <view class="info-line">{{ order.receiverAddress || '暂无收货地址' }}</view>
    </view>

    <view class="list order-goods">
      <view v-for="item in order.items || []" :key="item.id" class="item goods-card">
        <view class="row">
          <image class="image" :src="resolveAssetUrl(item.goodsImage)" mode="aspectFill" />
          <view class="goods-info">
            <view class="title">{{ item.goodsName }}</view>
            <view class="price">¥{{ formatAmount(item.price) }} x {{ item.quantity }}</view>
          </view>
        </view>
      </view>
    </view>

    <view class="item amount-card">
      <view class="section-title">金额明细</view>
      <view class="amount-line">
        <text>商品金额</text>
        <text>¥{{ formatAmount(order.totalAmount || order.payAmount) }}</text>
      </view>
      <view class="amount-line">
        <text>运费</text>
        <text>{{ order.orderStatus === 7 ? '待商家确认' : `¥${formatAmount(order.freight)}` }}</text>
      </view>
      <view class="amount-line">
        <text>优惠抵扣</text>
        <text>-¥{{ formatAmount(order.discountAmount) }}</text>
      </view>
      <view class="amount-line total">
        <text>应付金额</text>
        <text>¥{{ formatAmount(order.payAmount) }}</text>
      </view>
    </view>

    <view
      class="form pay-panel"
      :class="{ 'focused-action': focusTarget === 'payment' }"
      v-if="canOnlinePay || canSubmitPublicTransfer || publicTransferStatusText"
    >
      <view class="section-title">支付与凭证</view>
      <view class="muted public-transfer-state" v-if="publicTransferStatusText">{{ publicTransferStatusText }}</view>
      <view class="voucher-line" v-if="order.payVoucherUrl">凭证：{{ order.payVoucherUrl }}</view>
      <view class="toolbar">
        <view v-if="canOnlinePay" class="button success" @click="payOnline">去支付</view>
        <view v-if="canSubmitPublicTransfer" class="button secondary" @click="chooseVoucher">
          {{ order.payStatus === 6 ? '重新上传凭证' : '上传对公凭证' }}
        </view>
      </view>
      <input v-if="canSubmitPublicTransfer" v-model="voucherUrl" class="input voucher-input" placeholder="凭证 URL" />
      <view v-if="canSubmitPublicTransfer" class="button" @click="submitVoucher">
        {{ order.payStatus === 6 ? '重新提交对公凭证' : '提交对公凭证' }}
      </view>
    </view>

    <view class="bottom-actions" :class="{ 'focused-action': focusTarget === 'receive' }">
      <view v-if="[1, 2].includes(order.orderStatus)" class="button secondary" @click="goRefund">申请售后</view>
      <view class="button" :class="bottomPrimaryAction.variant" @click="handleBottomPrimaryAction">
        {{ bottomPrimaryAction.label }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, resolveAssetUrl } from '@/utils/api'

const order = ref({})
const orderId = ref(null)
const voucherUrl = ref('')
const timelineNodes = ref([])
const timelineNotice = ref('')
const focusTarget = ref('')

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

const statusDesc = {
  0: { title: '待支付', desc: '请在订单有效期内完成支付或提交对公凭证' },
  1: { title: '待发货', desc: '商家正在处理订单，请等待发货' },
  2: { title: '待收货', desc: '商品已发货，收到货后请确认收货' },
  3: { title: '交易完成', desc: '订单已完成，可查看订单信息' },
  4: { title: '订单已取消', desc: '如仍需购买，请重新下单' },
  5: { title: '售后处理中', desc: '平台会根据申请与凭证处理售后' },
  6: { title: '退款完成', desc: '款项已按原支付方式或平台规则处理' },
  7: { title: '待确认运费', desc: '商家确认运费后可继续支付' },
  8: { title: '待确认收款', desc: '对公凭证审核中，请等待平台确认' }
}

const operatorText = {
  1: '用户操作',
  2: '商家处理',
  3: '系统/平台处理'
}

const statusMeta = computed(() => {
  if (order.value.payStatus === 6) {
    return { title: '凭证被拒绝', desc: '对公凭证未通过审核，可重新上传后提交' }
  }
  return statusDesc[order.value.orderStatus] || { title: '订单详情', desc: '查看订单状态和履约进度' }
})

const canOnlinePay = computed(() => order.value.orderStatus === 0 && order.value.payType !== 3 && order.value.payStatus !== 6)
const canSubmitPublicTransfer = computed(() => order.value.orderStatus === 0 || order.value.payStatus === 6)
const publicTransferStatusText = computed(() => {
  if (order.value.orderStatus === 8 && order.value.payStatus === 5) return '对公凭证审核中，请等待平台确认收款。'
  if (order.value.payStatus === 6) return '对公凭证被拒绝，请根据原因重新上传凭证。'
  if (canSubmitPublicTransfer.value) return '上传转账凭证后进入审核中。'
  return ''
})

const bottomPrimaryAction = computed(() => {
  if (order.value.payStatus === 6) return { label: '重新上传凭证', variant: 'danger' }
  const actionMap = {
    0: { label: '去支付', variant: 'success' },
    1: { label: '查看发货进度', variant: 'secondary' },
    2: { label: '确认收货', variant: 'success' },
    3: { label: '再买一单', variant: 'secondary' },
    4: { label: '返回首页', variant: 'secondary' },
    5: { label: '查看售后进度', variant: 'warning' },
    6: { label: '查看退款', variant: 'secondary' },
    7: { label: '等待商家确认', variant: 'disabled' },
    8: { label: '查看凭证', variant: 'secondary' }
  }
  return actionMap[order.value.orderStatus] || { label: '查看订单', variant: 'secondary' }
})

const statusClass = (orderStatus) => ({
  0: 'head-warn',
  1: 'head-info',
  2: 'head-blue',
  3: 'head-success',
  4: 'head-gray',
  5: 'head-danger',
  6: 'head-gray',
  7: 'head-warn',
  8: 'head-info'
}[orderStatus] || 'head-gray')

const formatAmount = (amount) => Number(amount || 0).toFixed(2)

const loadData = async () => {
  order.value = await api.orderDetail(orderId.value)
  voucherUrl.value = order.value.payVoucherUrl || ''
  await loadTimeline()
}

const loadTimeline = async () => {
  timelineNotice.value = ''
  try {
    const data = await api.orderLog(orderId.value)
    const logs = normalizeLogs(data)
    if (logs.length) {
      timelineNodes.value = logs.map(logToTimelineNode).sort((a, b) => String(a.time || '').localeCompare(String(b.time || '')))
      return
    }
    timelineNotice.value = '状态记录暂不可用，已根据订单信息生成基础时间线'
  } catch (error) {
    timelineNotice.value = '状态记录暂不可用，已根据订单信息生成基础时间线'
  }
  timelineNodes.value = buildFallbackTimeline(order.value)
}

const normalizeLogs = (data) => {
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.records)) return data.records
  if (Array.isArray(data?.list)) return data.list
  return []
}

const logToTimelineNode = (log) => {
  const title = log.remark || statusText[log.newStatus] || '订单状态更新'
  return {
    title,
    desc: log.oldStatus !== undefined && log.newStatus !== undefined
      ? `${statusText[log.oldStatus] || '上一状态'} → ${statusText[log.newStatus] || '当前状态'}`
      : '',
    time: log.createTime,
    source: operatorText[log.operatorType] || '平台记录',
    abnormal: [4, 5, 6].includes(Number(log.newStatus))
  }
}

const buildFallbackTimeline = (detail) => {
  const nodes = []
  nodes.push({
    title: '订单创建',
    desc: '订单已提交，等待后续处理',
    time: detail.createTime,
    source: '平台记录'
  })
  if (detail.freightConfirmTime) {
    nodes.push({ title: '商家已确认运费', desc: '可继续支付或提交对公凭证', time: detail.freightConfirmTime, source: '商家处理' })
  }
  if (detail.payTime) {
    nodes.push({ title: '支付成功', desc: '订单进入履约流程', time: detail.payTime, source: '用户操作' })
  }
  if (detail.payConfirmTime) {
    nodes.push({ title: '平台确认收款', desc: '对公收款已确认', time: detail.payConfirmTime, source: '平台记录' })
  }
  if (detail.shipTime) {
    nodes.push({ title: '商家已发货', desc: shippingText(detail), time: detail.shipTime, source: '商家处理' })
  }
  nodes.push({
    title: statusText[detail.orderStatus] || '当前状态',
    desc: statusMeta.value.desc || '查看当前订单进度',
    time: detail.updateTime || detail.createTime,
    source: '平台记录',
    abnormal: [4, 5, 6].includes(Number(detail.orderStatus)) || detail.payStatus === 6
  })
  return nodes
}

const shippingText = (detail) => {
  const company = detail.shipCompany || '物流信息'
  const no = detail.shipNo ? ` ${detail.shipNo}` : ''
  return `${company}${no}`
}

const parsePayParams = (payment) => {
  if (!payment || !payment.payParams) return {}
  if (typeof payment.payParams === 'string') return JSON.parse(payment.payParams)
  return payment.payParams
}

const payOnline = async () => {
  const payment = await api.payOrder(orderId.value)
  const payParams = parsePayParams(payment)
  await uni.requestPayment({
    timeStamp: payParams.timeStamp,
    nonceStr: payParams.nonceStr,
    package: payParams.package,
    signType: payParams.signType || 'HMAC-SHA256',
    paySign: payParams.paySign
  })
  uni.showToast({ title: '支付请求已提交', icon: 'success' })
  loadData()
}

const chooseVoucher = async () => {
  const res = await uni.chooseImage({ count: 1 })
  const url = await api.uploadImage(res.tempFilePaths[0])
  voucherUrl.value = typeof url === 'string' ? url : url.url
  focusTarget.value = 'payment'
  uni.showToast({ title: '凭证已选择，请继续点击提交凭证', icon: 'none' })
}

const submitVoucher = async () => {
  if (!voucherUrl.value) {
    uni.showToast({ title: '请先上传凭证', icon: 'none' })
    return
  }
  await api.submitPublicTransfer({ orderId: orderId.value, voucherUrl: voucherUrl.value, transferAmount: order.value.payAmount })
  uni.showToast({ title: '凭证已提交', icon: 'success' })
  loadData()
}

const confirmReceive = async () => {
  const result = await uni.showModal({
    title: '确认收货',
    content: '请确认已收到商品，确认后订单将进入完成状态。',
    confirmText: '确认收货'
  })
  if (!result.confirm) return
  await api.confirmOrder(orderId.value)
  uni.showToast({ title: '已确认收货', icon: 'success' })
  loadData()
}

const handleBottomPrimaryAction = () => {
  if (order.value.payStatus === 6) {
    chooseVoucher()
    return
  }
  if (order.value.orderStatus === 0 && canOnlinePay.value) {
    payOnline()
    return
  }
  if (order.value.orderStatus === 2) {
    confirmReceive()
    return
  }
  if (order.value.orderStatus === 3 && order.value.items?.[0]?.goodsId) {
    uni.navigateTo({ url: `/pages/goods/detail?id=${order.value.items[0].goodsId}` })
    return
  }
  if (order.value.orderStatus === 4) {
    uni.switchTab({ url: '/pages/index/index' })
    return
  }
  if (order.value.orderStatus === 7) {
    uni.showToast({ title: '等待商家确认运费', icon: 'none' })
    return
  }
  uni.showToast({ title: bottomPrimaryAction.value.label, icon: 'none' })
}

const goRefund = () => uni.navigateTo({ url: `/pages/refund/apply?orderId=${orderId.value}&amount=${order.value.payAmount}` })

onLoad((options) => {
  orderId.value = Number(options.id)
  focusTarget.value = options.focus || ''
  loadData()
})
</script>

<style scoped>
.order-detail-page {
  padding-bottom: calc(150rpx + env(safe-area-inset-bottom));
}

.status-head-card {
  margin-bottom: 20rpx;
  border: 0;
}

.status-title-row,
.status-summary,
.amount-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
}

.status-title {
  color: #1d2939;
  font-size: 36rpx;
  font-weight: 900;
}

.status-desc {
  margin-top: 10rpx;
  color: #4b5563;
  font-size: 25rpx;
  line-height: 1.5;
}

.status-summary {
  margin-top: 28rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid rgba(255, 255, 255, 0.7);
}

.summary-value {
  color: #1d2939;
  font-size: 26rpx;
  font-weight: 800;
  word-break: break-all;
}

.summary-price {
  font-size: 36rpx;
}

.head-warn {
  background: #fff7ed;
}

.head-info,
.head-blue {
  background: #eff6ff;
}

.head-success {
  background: #f0fdf4;
}

.head-danger {
  background: #fef2f2;
}

.head-gray {
  background: #f2f4f7;
}

.section-title {
  color: #1d2939;
  font-size: 30rpx;
  font-weight: 900;
}

.order-timeline,
.order-info-card,
.amount-card {
  margin-bottom: 20rpx;
}

.timeline-notice {
  margin-top: 14rpx;
  padding: 14rpx 18rpx;
  color: #b45309;
  background: #fff7ed;
  border-radius: 12rpx;
  font-size: 24rpx;
}

.timeline-list {
  margin-top: 22rpx;
}

.timeline-node {
  position: relative;
  display: flex;
  gap: 18rpx;
  padding-bottom: 28rpx;
}

.timeline-node::before {
  content: '';
  position: absolute;
  left: 11rpx;
  top: 24rpx;
  bottom: 0;
  width: 2rpx;
  background: #edf0f5;
}

.timeline-node:last-child {
  padding-bottom: 0;
}

.timeline-node:last-child::before {
  display: none;
}

.timeline-dot {
  position: relative;
  z-index: 1;
  width: 24rpx;
  height: 24rpx;
  flex: 0 0 24rpx;
  margin-top: 6rpx;
  border-radius: 50%;
  background: #d0d5dd;
}

.timeline-node.current .timeline-dot {
  background: #ff5a1f;
}

.timeline-node.abnormal .timeline-dot {
  background: #ef4444;
}

.timeline-content {
  flex: 1;
  min-width: 0;
}

.timeline-title {
  color: #1d2939;
  font-size: 27rpx;
  font-weight: 800;
}

.timeline-time,
.timeline-source {
  margin-top: 6rpx;
  color: #98a2b3;
  font-size: 23rpx;
}

.info-line {
  margin-top: 12rpx;
  color: #4b5563;
  font-size: 26rpx;
  line-height: 1.5;
  word-break: break-all;
}

.order-goods {
  margin-bottom: 20rpx;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.amount-line {
  margin-top: 14rpx;
  color: #4b5563;
  font-size: 26rpx;
}

.amount-line.total {
  padding-top: 16rpx;
  border-top: 1rpx solid #edf0f5;
  color: #1d2939;
  font-weight: 900;
}

.pay-panel {
  margin-top: 20rpx;
  padding: 24rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 16rpx;
}

.public-transfer-state {
  margin: 16rpx 0;
  color: #b45309;
}

.voucher-line {
  margin: 12rpx 0 18rpx;
  color: #f59e0b;
  font-size: 24rpx;
  word-break: break-all;
}

.voucher-input {
  word-break: break-all;
}

.bottom-actions {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 20;
  display: flex;
  gap: 16rpx;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #edf0f5;
  box-shadow: 0 -10rpx 28rpx rgba(15, 23, 42, 0.06);
}

.bottom-actions .button {
  flex: 1;
}

.focused-action {
  border-color: #ff5a1f;
  box-shadow: 0 0 0 4rpx rgba(255, 90, 31, 0.1), 0 10rpx 28rpx rgba(15, 23, 42, 0.06);
}

.button.success {
  color: #fff;
  background: #ff5a1f;
}

.button.secondary {
  color: #ff5a1f;
  background: #fff1e8;
}

.button.warning {
  color: #b45309;
  background: #fff7ed;
}

.button.danger {
  color: #fff;
  background: #ef4444;
}

.button.disabled {
  color: #98a2b3;
  background: #f2f4f7;
}
</style>

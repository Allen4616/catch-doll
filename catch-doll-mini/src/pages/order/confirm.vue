<template>
  <view class="page confirm-page">
    <view class="item address-card" @click="chooseAddress">
      <template v-if="address">
        <view class="section-title">收货地址</view>
        <view class="title">{{ address.receiverName }} {{ address.receiverPhone }}</view>
        <view class="muted address-detail">{{ fullAddress }}</view>
      </template>
      <template v-else>
        <view class="section-title">选择/新增地址</view>
        <view class="title">还没有收货地址</view>
        <view class="muted">点击选择/新增地址，用于本次订单配送</view>
      </template>
    </view>

    <view v-if="isSplitOrder" class="item split-order">
      <view class="section-title">跨店拆单</view>
      <view class="muted">本次包含 {{ shopCount }} 个店铺，提交后会按店铺自动拆成多个订单。</view>
    </view>

    <view class="item">
      <view class="section-title">商品清单</view>
      <view v-for="item in items" :key="item.goodsId" class="goods-row">
        <image class="image goods-image" :src="resolveAssetUrl(item.goodsImage)" mode="aspectFill" />
        <view class="goods-info">
          <view class="title goods-title">{{ item.goodsName }}</view>
          <view class="muted">x{{ item.quantity }}</view>
          <view class="price">¥{{ lineAmount(item) }}</view>
        </view>
      </view>
    </view>

    <view class="item">
      <view class="amount-row">
        <text>支付方式</text>
        <text>{{ payTypeText }}</text>
      </view>
      <view class="pay-actions">
        <view class="pay-option" :class="{ active: payType === 1 }" @click="selectPayType(1)">微信支付</view>
        <view class="pay-option" :class="{ active: payType === 3 }" @click="selectPayType(3)">对公转账</view>
      </view>
      <view class="amount-row">
        <text>商品金额</text>
        <text>¥{{ total }}</text>
      </view>
      <view v-if="availableCoupons.length && canUseCoupon" class="coupon-list">
        <view class="coupon-title">优惠券</view>
        <view
          class="coupon-item"
          :class="{ active: noCouponSelected }"
          @click="selectNoCoupon"
        >
          <text>不使用优惠券</text>
          <text>¥0.00</text>
        </view>
        <view
          v-for="coupon in availableCoupons"
          :key="coupon.id"
          class="coupon-item"
          :class="{ active: selectedCoupon?.id === coupon.id }"
          @click="selectCoupon(coupon)"
        >
          <text>{{ coupon.couponName }}</text>
          <text>-¥{{ coupon.couponValue }}</text>
        </view>
      </view>
      <view v-if="isSplitOrder" class="coupon-warning">跨店订单暂不使用整单优惠券，避免优惠券被多个子订单重复核销。</view>
      <view class="amount-row">
        <text>优惠抵扣</text>
        <text>-¥{{ discountAmount }}</text>
      </view>
      <view class="amount-row">
        <text>运费</text>
        <text>{{ pendingFreight ? '待商家确认' : `¥${freightAmount}` }}</text>
      </view>
      <view class="amount-row amount-strong">
        <text>最终应付</text>
        <text>¥{{ payableAmount }}</text>
      </view>
      <textarea v-model="buyerRemark" class="remark-input" placeholder="订单备注（选填）" />
      <view v-if="submitError" class="submit-error">
        <text>{{ submitError }}</text>
        <text class="retry-link" @click="retrySubmit">重试提交</text>
      </view>
    </view>

    <view class="footer">
      <view>
        <view class="muted">合计</view>
        <view class="price total-price">¥{{ payableAmount }}</view>
      </view>
      <button class="button" :class="{ disabled: submitting }" :disabled="submitting" @click="submitOrder">
        {{ submitting ? '提交中' : (address ? '提交订单' : '填写地址') }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { computed, ref, watch } from 'vue'
import { api, requireLogin, resolveAssetUrl } from '@/utils/api'

const draft = ref(null)
const address = ref(null)
const items = ref([])
const payType = ref(1)
const buyerRemark = ref('')
const submitError = ref('')
const availableCoupons = ref([])
const selectedCoupon = ref(null)
const submitting = ref(false)

const total = computed(() => items.value.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1), 0).toFixed(2))
const pendingFreight = computed(() => items.value.some(item => Number(item.freightType) === 3 || item.pendingFreight))
const freightAmount = computed(() => {
  if (pendingFreight.value) return '0.00'
  return items.value.reduce((sum, item) => {
    const freight = Number(item.freightAmount ?? item.fixedFreightAmount ?? item.freight ?? 0)
    return sum + freight
  }, 0).toFixed(2)
})
const noCouponSelected = computed(() => !selectedCoupon.value)
const fullAddress = computed(() => address.value ? `${address.value.province || ''}${address.value.city || ''}${address.value.district || ''}${address.value.detailAddress || ''}` : '')
const shopCount = computed(() => new Set(items.value.map(item => item.shopId || 'default')).size)
const isSplitOrder = computed(() => shopCount.value > 1)
const canUseCoupon = computed(() => !isSplitOrder.value)
const effectiveDiscountAmount = computed(() => canUseCoupon.value && selectedCoupon.value ? getCouponDiscount(selectedCoupon.value, total.value) : 0)
const discountAmount = computed(() => effectiveDiscountAmount.value.toFixed(2))
const payableAmount = computed(() => (Number(total.value) - Number(effectiveDiscountAmount.value) + Number(freightAmount.value)).toFixed(2))
const payTypeText = computed(() => payType.value === 3 ? '对公转账' : '微信支付')

const lineAmount = (item) => (Number(item.price || 0) * Number(item.quantity || 1)).toFixed(2)

const normalizeAddressList = (data) => {
  if (Array.isArray(data)) return data
  return data?.list || data?.records || []
}

const getCouponDiscount = (coupon, orderAmount) => {
  const amount = Number(orderAmount || 0)
  const value = Number(coupon?.couponValue || 0)
  if (Number(coupon?.couponType) === 2) {
    return Math.min(amount, Math.max(0, amount - amount * (value / 10)))
  }
  return Math.min(amount, Math.max(0, value))
}

const loadAvailableCoupons = async () => {
  try {
    availableCoupons.value = await api.getAvailableCoupons(total.value)
    selectedCoupon.value = canUseCoupon.value ? (availableCoupons.value[0] || null) : null
  } catch (e) {
    availableCoupons.value = []
    selectedCoupon.value = null
  }
}

const loadDraft = () => {
  const value = uni.getStorageSync('checkoutDraft')
  if (!value || !Array.isArray(value.items) || !value.items.length) {
    uni.showToast({ title: '请先选择商品', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 300)
    return
  }
  draft.value = value
  items.value = value.items
  payType.value = value.payType || 1
  submitError.value = ''
  loadAvailableCoupons()
}

const loadAddress = async () => {
  const selected = uni.getStorageSync('checkoutAddress')
  const data = await api.addressList()
  const list = normalizeAddressList(data)
  if (selected?.id) {
    const latestSelected = list.find(item => item.id === selected.id)
    if (latestSelected) {
      address.value = latestSelected
      uni.setStorageSync('checkoutAddress', latestSelected)
      return
    }
    uni.removeStorageSync('checkoutAddress')
  }

  address.value = list.find(item => item.isDefault === 1) || list[0] || null
}

const chooseAddress = () => {
  uni.navigateTo({ url: '/pages/address/list?select=1&from=checkout' })
}

const selectPayType = (value) => {
  payType.value = value
}

const selectCoupon = (coupon) => {
  if (!canUseCoupon.value) {
    selectedCoupon.value = null
    uni.showToast({ title: '跨店订单暂不使用优惠券', icon: 'none' })
    return
  }
  selectedCoupon.value = coupon
}

const selectNoCoupon = () => {
  selectedCoupon.value = null
}

const retrySubmit = () => {
  submitError.value = ''
  submitOrder()
}

const submitOrder = async () => {
  if (submitting.value) return
  if (!requireLogin()) return
  if (!address.value) {
    chooseAddress()
    return
  }
  submitting.value = true

  const groups = {}
  items.value.forEach(item => {
    const key = item.shopId || 'default'
    if (!groups[key]) groups[key] = []
    groups[key].push(item)
  })

  try {
    submitError.value = ''
    const effectiveCouponId = canUseCoupon.value ? (selectedCoupon.value?.id || null) : null
    const tasks = Object.keys(groups).map((key) => {
      const groupItems = groups[key]
      return api.createOrder({
        address: address.value,
        items: groupItems.map(item => ({ goodsId: item.goodsId, quantity: item.quantity })),
        cartItemIds: draft.value?.source === 'cart' ? groupItems.map(item => item.id).filter(Boolean) : [],
        payType: payType.value,
        buyerUserType: draft.value?.buyerUserType || 1,
        enterpriseInvoiceFlag: draft.value?.enterpriseInvoiceFlag || 0,
        remark: buyerRemark.value,
        userCouponId: effectiveCouponId
      })
    })

    const orders = await Promise.all(tasks)
    uni.removeStorageSync('checkoutDraft')
    uni.removeStorageSync('checkoutAddress')
    uni.showToast({ title: '订单已创建', icon: 'success' })
    setTimeout(() => {
      if (orders.length === 1 && orders[0]?.id) {
        uni.redirectTo({ url: `/pages/order/detail?id=${orders[0].id}` })
        return
      }
      uni.redirectTo({ url: `/pages/order/list?status=${payType.value === 3 ? 8 : 0}` })
    }, 300)
  } catch (err) {
    submitError.value = err?.message || '订单提交失败，请检查库存、地址或网络后重试'
  } finally {
    submitting.value = false
  }
}

watch(isSplitOrder, (value) => {
  if (value) selectedCoupon.value = null
})

onShow(() => {
  if (!requireLogin()) return
  loadDraft()
  loadAddress()
})
</script>

<style scoped>
.confirm-page {
  padding-bottom: 140rpx;
}

.address-card,
.split-order {
  margin-bottom: 20rpx;
}

.split-order {
  background: #fff7ed;
  border-color: #fed7aa;
}

.section-title {
  margin-bottom: 16rpx;
  color: #1f2937;
  font-size: 30rpx;
  font-weight: 800;
}

.address-detail {
  margin-top: 8rpx;
}

.goods-row {
  display: flex;
  gap: 18rpx;
  padding: 18rpx 0;
  border-top: 1rpx solid #edf0f5;
}

.goods-row:first-of-type {
  border-top: 0;
}

.goods-image {
  flex: 0 0 auto;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.goods-title {
  font-size: 28rpx;
  line-height: 40rpx;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 10rpx 0;
  color: #374151;
  font-size: 28rpx;
}

.pay-actions {
  display: flex;
  gap: 16rpx;
  margin: 12rpx 0 18rpx;
}

.pay-option {
  padding: 12rpx 22rpx;
  color: #6b7280;
  background: #f3f4f6;
  border-radius: 999rpx;
  font-size: 26rpx;
}

.pay-option.active {
  color: #fff;
  background: #ff5a1f;
}

.coupon-list {
  margin: 16rpx 0;
}

.coupon-title {
  margin-bottom: 10rpx;
  color: #374151;
  font-size: 28rpx;
  font-weight: 800;
}

.coupon-item {
  display: flex;
  justify-content: space-between;
  margin-top: 10rpx;
  padding: 14rpx 18rpx;
  color: #92400e;
  background: #fff7ed;
  border: 1rpx solid #fed7aa;
  border-radius: 8rpx;
  font-size: 26rpx;
}

.coupon-item.active {
  color: #ff5a1f;
  border-color: #ff5a1f;
  background: #fff1e8;
}

.coupon-warning {
  margin: 10rpx 0;
  color: #b45309;
  font-size: 24rpx;
  line-height: 34rpx;
}

.amount-strong {
  margin-top: 8rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #edf0f5;
  font-weight: 900;
}

.remark-input {
  width: 100%;
  min-height: 120rpx;
  margin-top: 18rpx;
  padding: 18rpx;
  font-size: 26rpx;
  background: #f8fafc;
  border-radius: 8rpx;
  box-sizing: border-box;
}

.submit-error {
  display: flex;
  justify-content: space-between;
  gap: 16rpx;
  margin-top: 16rpx;
  color: #dc2626;
  font-size: 26rpx;
}

.retry-link {
  flex: 0 0 auto;
  color: #ff5a1f;
  font-weight: 800;
}

.footer {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #edf0f5;
}

.footer .button {
  min-width: 240rpx;
}

.total-price {
  font-size: 38rpx;
}
</style>

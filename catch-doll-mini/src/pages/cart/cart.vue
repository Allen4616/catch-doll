<template>
  <view class="page cart-page">
    <view v-if="cartItems.length" class="list">
      <view class="cart-summary">
        <view class="summary-main">
          <view class="select-all-action" @click="toggleSelectAll">
            <view class="select-dot" :class="{ active: allSelected }">{{ allSelected ? '✓' : '' }}</view>
            <text>{{ allSelected ? '取消全选' : '全选' }}</text>
          </view>
          <text class="selected-count">已选 {{ selectedItems.length }} 件</text>
        </view>
        <text v-if="invalidItems.length" class="summary-warning">{{ invalidItems.length }} 件不可结算</text>
      </view>

      <view v-for="item in cartItems" :key="item.id" class="item cart-item">
        <view class="row cart-row">
          <view class="cart-main" @click="toggleSelect(item)">
            <view
              class="select-dot"
              :class="{ active: selectedCartIds.includes(item.id), disabled: !isItemSelectable(item) }"
            >
              {{ selectedCartIds.includes(item.id) ? '✓' : '' }}
            </view>
            <image class="goods-image" :src="getItemImage(item)" mode="aspectFill" />
            <view class="goods-info">
              <view class="title">{{ item.goodsName || item.name || '商品' }}</view>
              <view v-if="item.skuText || item.specText" class="muted">{{ item.skuText || item.specText }}</view>
              <view class="tag-row">
                <text v-if="item.freightType === 3" class="mini-tag">运费待确认</text>
                <text v-if="getInvalidReason(item)" class="mini-tag invalid-tag">{{ getInvalidReason(item) }}</text>
              </view>
              <view class="goods-bottom">
                <view>
                  <view class="price">¥{{ formatAmount(item.price) }}</view>
                  <view v-if="getItemStock(item) !== null" class="stock-text">库存 {{ getItemStock(item) }} 件</view>
                </view>
                <view class="quantity-stepper" @click.stop>
                  <view
                    class="stepper-button"
                    :class="{ disabled: Number(item.quantity || 1) <= 1 || isUpdating(item.id) || !canEditQuantity(item) }"
                    @click="changeQuantity(item, -1)"
                  >-</view>
                  <view class="quantity-value">{{ Number(item.quantity || 1) }}</view>
                  <view
                    class="stepper-button"
                    :class="{ disabled: isReachStockLimit(item) || isUpdating(item.id) || !canEditQuantity(item) }"
                    @click="changeQuantity(item, 1)"
                  >+</view>
                </view>
              </view>
            </view>
          </view>
          <view class="button danger remove-button" @click.stop="remove(item.id)">删除</view>
        </view>
      </view>
    </view>

    <view v-else class="empty-state">
      <view class="empty-title">购物车为空</view>
      <view class="empty-desc">当前没有待结算商品，可以先去分类页挑选商品。</view>
      <view class="empty-actions">
        <view class="button" @click="goCategory">去分类找货</view>
        <view class="empty-link" @click="goHome">返回首页</view>
      </view>
    </view>

    <view v-if="cartItems.length" class="footer">
      <view class="footer-select" @click="toggleSelectAll">
        <view class="select-dot" :class="{ active: allSelected }">{{ allSelected ? '✓' : '' }}</view>
        <text>全选</text>
      </view>
      <view class="footer-total">
        <view class="muted">应付合计</view>
        <view class="price total-price">¥{{ total }}</view>
      </view>
      <view class="button checkout-button" :class="{ disabled: !selectedItems.length }" @click="checkout">
        去结算({{ selectedItems.length }})
      </view>
    </view>
  </view>
</template>

<script setup>
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, requireLogin } from '@/utils/api'

const cartItems = ref([])
const selectedCartIds = ref([])
const updatingItemIds = ref([])
const deletingItemId = ref(null)

const validItems = computed(() => cartItems.value.filter(item => isItemSelectable(item)))
const invalidItems = computed(() => cartItems.value.filter(item => !isItemSelectable(item)))
const selectedItems = computed(() => cartItems.value.filter(item => selectedCartIds.value.includes(item.id) && isItemSelectable(item)))
const allSelected = computed(() => validItems.value.length > 0 && validItems.value.every(item => selectedCartIds.value.includes(item.id)))
const total = computed(() => selectedItems.value.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 1), 0).toFixed(2))

const loadCart = async () => {
  if (!requireLogin()) return
  const data = await api.cartList()
  cartItems.value = data.records || data.list || data || []
  selectedCartIds.value = validItems.value.map(item => item.id)
}

const getItemStock = (item) => {
  const stock = item.stock ?? item.goodsStock ?? item.skuStock
  if (stock === undefined || stock === null || stock === '') return null
  const value = Number(stock)
  return Number.isFinite(value) ? value : null
}

const getItemImage = (item) => item.goodsImage || item.goodsCover || item.coverImage || '/static/logo.png'

const formatAmount = (value) => Number(value || 0).toFixed(2)

const isShelfOn = (item) => {
  const status = item.status ?? item.goodsStatus ?? item.shelfStatus
  if (status === undefined || status === null || status === '') return true
  if (typeof status === 'string') {
    return !['0', '2', 'OFF', 'OFF_SHELF', 'SOLD_OUT', 'DISABLED', 'INVALID', 'offline', 'sold_out'].includes(status)
  }
  return ![0, 2, false].includes(status)
}

const getInvalidReason = (item) => {
  if (!item.id || !item.goodsId) return '失效'
  if (!isShelfOn(item)) return '已失效'
  const price = Number(item.price)
  if (!Number.isFinite(price) || price <= 0) return '价格异常'
  const quantity = Number(item.quantity || 1)
  if (quantity < 1) return '数量异常'
  const stock = getItemStock(item)
  if (stock !== null && stock <= 0) return '售罄'
  if (stock !== null && quantity > stock) return '库存不足'
  return ''
}

const isItemSelectable = (item) => !getInvalidReason(item)

const canEditQuantity = (item) => {
  const reason = getInvalidReason(item)
  return !reason || reason === '库存不足'
}

const isUpdating = (id) => updatingItemIds.value.includes(id)

const isReachStockLimit = (item) => {
  const stock = getItemStock(item)
  return stock !== null && Number(item.quantity || 1) >= stock
}

const showToast = (title) => {
  uni.showToast({ title, icon: 'none' })
}

const showConfirm = (options) => new Promise((resolve) => {
  uni.showModal({
    ...options,
    success: (res) => resolve(Boolean(res.confirm)),
    fail: () => resolve(false)
  })
})

const changeQuantity = async (item, delta) => {
  if (!canEditQuantity(item)) {
    showToast(getInvalidReason(item) || '商品不可结算')
    return
  }
  if (isUpdating(item.id)) return

  const currentQuantity = Number(item.quantity || 1)
  const nextQuantity = currentQuantity + delta
  if (nextQuantity < 1) {
    showToast('至少购买 1 件')
    return
  }

  const stock = getItemStock(item)
  if (stock !== null && nextQuantity > stock) {
    showToast('库存不足')
    return
  }

  updatingItemIds.value = updatingItemIds.value.concat(item.id)
  try {
    await api.updateCart({ id: item.id, quantity: nextQuantity })
    cartItems.value = cartItems.value.map(cartItem => (
      cartItem.id === item.id ? { ...cartItem, quantity: nextQuantity } : cartItem
    ))
    selectedCartIds.value = selectedCartIds.value.filter(id => validItems.value.some(validItem => validItem.id === id))
  } catch (error) {
    showToast('数量更新失败，请重试')
  } finally {
    updatingItemIds.value = updatingItemIds.value.filter(id => id !== item.id)
  }
}

const remove = async (id) => {
  if (deletingItemId.value) return
  const confirmed = await showConfirm({
    title: '删除商品',
    content: '确定从购物车移除该商品吗？',
    confirmText: '删除',
    confirmColor: '#F04438'
  })
  if (!confirmed) return

  deletingItemId.value = id
  try {
    await api.deleteCart(id)
    cartItems.value = cartItems.value.filter(item => item.id !== id)
    selectedCartIds.value = selectedCartIds.value.filter(itemId => itemId !== id)
  } catch (error) {
    showToast('删除失败，请重试')
  } finally {
    deletingItemId.value = null
  }
}

const goCategory = () => {
  uni.switchTab({ url: '/pages/category/category' })
}

const goHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

const toggleSelect = (item) => {
  if (!isItemSelectable(item)) {
    showToast(getInvalidReason(item) || '商品不可结算')
    return
  }
  selectedCartIds.value = selectedCartIds.value.includes(item.id)
    ? selectedCartIds.value.filter(id => id !== item.id)
    : selectedCartIds.value.concat(item.id)
}

const toggleSelectAll = () => {
  selectedCartIds.value = allSelected.value ? [] : validItems.value.map(item => item.id)
}

const checkout = () => {
  if (!requireLogin()) return
  if (!selectedItems.value.length) {
    uni.showToast({ title: '请先选择商品', icon: 'none' })
    return
  }

  uni.setStorageSync('checkoutDraft', {
    source: 'cart',
    payType: 1,
    buyerUserType: 1,
    enterpriseInvoiceFlag: 0,
    items: selectedItems.value.map(item => ({
      id: item.id,
      goodsId: item.goodsId,
      shopId: item.shopId,
      goodsName: item.goodsName,
      goodsImage: item.goodsCover || item.goodsImage,
      price: item.price,
      quantity: item.quantity,
      skuId: item.skuId,
      skuText: item.skuText || item.specText,
      freightType: item.freightType,
      fixedFreightAmount: item.fixedFreightAmount ?? item.freight
    })),
    cartItemIds: selectedItems.value.map(item => item.id)
  })
  uni.navigateTo({ url: '/pages/order/confirm?source=cart' })
}

onLoad(async (options) => {
  if (options.goodsId && requireLogin()) {
    await api.addCart({ goodsId: Number(options.goodsId), quantity: 1 })
  }
})

onShow(loadCart)
</script>

<style scoped>
.cart-page {
  padding-bottom: 180rpx;
}

.cart-item .row {
  align-items: flex-start;
}

.cart-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 14rpx 20rpx;
  color: #374151;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
}

.summary-main {
  display: flex;
  align-items: center;
  gap: 20rpx;
  min-width: 0;
}

.select-all-action,
.footer-select {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.selected-count {
  color: #1f2937;
  font-weight: 700;
}

.summary-warning {
  flex: 0 0 auto;
  color: #f04438;
  font-size: 24rpx;
}

.cart-row {
  gap: 16rpx;
}

.cart-main {
  display: flex;
  gap: 16rpx;
  align-items: flex-start;
  flex: 1;
  min-width: 0;
}

.select-dot {
  flex: 0 0 42rpx;
  width: 42rpx;
  height: 42rpx;
  color: #fff;
  text-align: center;
  line-height: 42rpx;
  border: 2rpx solid #d1d5db;
  border-radius: 50%;
}

.select-dot.active {
  background: #ff5a1f;
  border-color: #ff5a1f;
}

.select-dot.disabled {
  background: #f2f4f7;
  border-color: #d0d5dd;
}

.goods-image {
  flex: 0 0 156rpx;
  width: 156rpx;
  height: 156rpx;
  background: #f2f4f7;
  border-radius: 12rpx;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
  margin: 8rpx 0;
}

.mini-tag {
  padding: 4rpx 10rpx;
  color: #ff5a1f;
  font-size: 22rpx;
  background: #fff1e8;
  border-radius: 999rpx;
}

.invalid-tag {
  color: #f04438;
  background: #fff1f0;
}

.goods-bottom {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12rpx;
  margin-top: 10rpx;
}

.stock-text {
  margin-top: 4rpx;
  color: #98a2b3;
  font-size: 22rpx;
}

.quantity-stepper {
  display: flex;
  align-items: center;
  overflow: hidden;
  border: 1rpx solid #eaecf0;
  border-radius: 999rpx;
}

.stepper-button,
.quantity-value {
  min-width: 58rpx;
  height: 58rpx;
  text-align: center;
  line-height: 58rpx;
}

.stepper-button {
  color: #1d2939;
  font-size: 34rpx;
  background: #f9fafb;
}

.stepper-button.disabled,
.checkout-button.disabled {
  color: #98a2b3;
  background: #eaecf0;
}

.quantity-value {
  min-width: 72rpx;
  color: #1d2939;
  font-size: 26rpx;
  font-weight: 700;
}

.remove-button {
  min-width: 120rpx;
  color: #f04438;
  background: #fff;
  border: 1rpx solid #fecdca;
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

.footer-total {
  flex: 1;
  min-width: 0;
}

.footer .button {
  min-width: 220rpx;
}

.total-price {
  font-size: 36rpx;
}

.empty-actions {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  margin-top: 22rpx;
}

.empty-actions .button {
  min-width: 260rpx;
}

.empty-link {
  color: #667085;
  font-size: 24rpx;
  font-weight: 700;
}
</style>

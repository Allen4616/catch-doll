<template>
  <view class="page detail-page">
    <view class="media-panel">
      <swiper
        class="media-swiper"
        :current="mediaCurrent"
        :indicator-dots="false"
        :autoplay="false"
        @change="onMediaChange"
      >
        <swiper-item v-for="(media, index) in mediaList" :key="`${media.type}-${index}`">
          <video
            v-if="media.type === 'video'"
            class="media-video"
            :src="media.url"
            :poster="cover"
            controls
            @error="onVideoError"
          />
          <image
            v-else-if="media.url"
            class="media-image"
            :src="media.url"
            mode="aspectFill"
            @click="previewImage(index)"
          />
          <view v-else class="media-placeholder">暂无图片</view>
        </swiper-item>
      </swiper>
      <view v-if="hasVideo" class="video-badge">视频</view>
      <view v-if="imageCount > 1" class="media-count">{{ mediaCurrent + 1 }}/{{ mediaList.length }}</view>
    </view>

    <view class="item goods-panel">
      <view class="row">
        <view class="price detail-price">￥{{ displayPrice }}</view>
        <view class="status-tag" :class="{ danger: isSoldOut }">{{ stockHint }}</view>
      </view>
      <view class="title detail-title">{{ goodsTitle }}</view>
      <view v-if="goods.summary || goods.sellingPoint" class="summary">
        {{ goods.summary || goods.sellingPoint }}
      </view>
      <view class="tag-row">
        <text class="tag" v-if="goods.supportPublicTransfer">支持对公转账</text>
        <text class="tag" v-if="goods.certificationLabel">{{ goods.certificationLabel }}</text>
        <text class="tag" :class="{ warning: goods.freightType === 3 }">{{ freightText }}</text>
      </view>
    </view>

    <view class="item service-panel">
      <view class="section-title">服务承诺</view>
      <view class="promise-grid">
        <view class="promise-item" v-for="promise in servicePromises" :key="promise.label">
          <view class="promise-label">{{ promise.label }}</view>
          <view class="promise-value">{{ promise.value }}</view>
        </view>
      </view>
    </view>

    <view class="item quantity-panel">
      <view class="row">
        <view>
          <view class="section-title compact">购买数量</view>
          <view class="quantity-hint">{{ stockHint }}</view>
        </view>
        <view class="stepper">
          <button
            class="step-button"
            :disabled="quantity <= 1 || !canPurchase"
            @click="decreaseQuantity"
          >-</button>
          <input
            class="quantity-input"
            type="number"
            :value="quantity"
            :disabled="!canPurchase"
            @input="onQuantityInput"
            @blur="normalizeQuantity"
          />
          <button
            class="step-button"
            :disabled="!canIncreaseQuantity || !canPurchase"
            @click="increaseQuantity"
          >+</button>
        </view>
      </view>
      <view v-if="skuList.length" class="sku-options">
        <view class="sku-label">选择规格</view>
        <view class="sku-chip-row">
          <view
            v-for="sku in skuList"
            :key="sku.id || sku.skuId || sku.specName"
            class="sku-chip"
            :class="{ active: selectedSku?.id === sku.id || selectedSku?.skuId === sku.skuId, disabled: Number(sku.stock ?? sku.inventory ?? 0) === 0 }"
            @click="selectSku(sku)"
          >
            {{ sku.specName || sku.skuName || sku.name || '默认规格' }}
          </view>
        </view>
      </view>
      <view class="sku-row">
        <text class="sku-label">规格</text>
        <text class="sku-value">{{ skuText }}</text>
      </view>
    </view>

    <view class="item detail-panel">
      <view class="section-title">商品详情</view>
      <view class="detail-text">{{ goods.description || goods.detail || '商品详情持续完善中，下单前可咨询客服确认设备成色与交付说明。' }}</view>
    </view>

    <view v-if="recommendList.length" class="recommend-section">
      <view class="section-title recommend-title">相关推荐</view>
      <view class="recommend-grid">
        <view
          class="recommend-card"
          v-for="item in recommendList"
          :key="item.id"
          @click="openRecommend(item)"
        >
          <image class="recommend-image" :src="getGoodsCover(item)" mode="aspectFill" />
          <view class="recommend-name">{{ item.goodsName || item.name }}</view>
          <view class="price recommend-price">￥{{ item.price || 0 }}</view>
        </view>
      </view>
    </view>

    <view class="toolbar buy-bar">
      <view class="tool-entry" @click="goCart">购物车</view>
      <view class="tool-entry" @click="contactService">客服</view>
      <button
        class="button secondary action-button"
        :class="{ disabled: !canPurchase }"
        :disabled="!canPurchase || actionLoading"
        @click="addToCart"
      >加入购物车</button>
      <button
        class="button action-button"
        :class="{ disabled: !canPurchase }"
        :disabled="!canPurchase || actionLoading"
        @click="buyNow"
      >{{ buyButtonText }}</button>
    </view>
  </view>
</template>

<script setup>
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, requireLogin, resolveAssetUrl } from '@/utils/api'

const goods = ref({})
const quantity = ref(1)
const mediaCurrent = ref(0)
const actionLoading = ref(false)
const recommendList = ref([])
const selectedSku = ref(null)

const goodsTitle = computed(() => goods.value.goodsName || goods.value.name || '商品详情')
const displayPrice = computed(() => selectedSku.value?.price ?? selectedSku.value?.salePrice ?? goods.value.price ?? goods.value.salePrice ?? 0)
const rawStock = computed(() => selectedSku.value?.stock ?? selectedSku.value?.inventory ?? goods.value.stock ?? goods.value.inventory)
const isValidPrice = computed(() => Number(displayPrice.value) > 0)
const maxQuantity = computed(() => {
  const stock = Number(rawStock.value)
  return Number.isFinite(stock) && stock >= 0 ? stock : null
})
const isOffShelf = computed(() => {
  const status = goods.value.status ?? goods.value.shelfStatus
  return [0, '0', 'off', 'OFF', 'disabled', 'DISABLED', '下架'].includes(status)
})
const isSoldOut = computed(() => isOffShelf.value || maxQuantity.value === 0)
const skuList = computed(() => normalizeSkuList(goods.value.skuList || goods.value.skus || goods.value.specs))
const requiresSku = computed(() => skuList.value.length > 1)
const canPurchase = computed(() => !isSoldOut.value && !!goods.value.id && quantity.value >= 1 && (!requiresSku.value || !!selectedSku.value))
const canIncreaseQuantity = computed(() => maxQuantity.value === null || quantity.value < maxQuantity.value)
const stockHint = computed(() => {
  if (isOffShelf.value) return '商品已下架'
  if (maxQuantity.value === 0) return '暂时缺货'
  if (maxQuantity.value === null) return '库存以下单确认为准'
  if (maxQuantity.value <= 3) return `库存紧张，仅剩 ${maxQuantity.value} 件`
  return `库存 ${maxQuantity.value} 件`
})
const freightText = computed(() => {
  if (goods.value.freightType === 3) return '运费待商家确认'
  const amount = goods.value.fixedFreightAmount ?? goods.value.freight
  return amount === undefined || amount === null ? '运费以订单确认为准' : `运费 ￥${amount}`
})
const buyButtonText = computed(() => {
  if (isOffShelf.value) return '已下架'
  if (maxQuantity.value === 0) return '暂时缺货'
  if (goods.value.freightType === 3) return '确认运费后购买'
  return '立即购买'
})
const servicePromises = computed(() => {
  const promises = [
    { label: '运费', value: freightText.value },
    { label: '售后', value: goods.value.afterSalePolicy || '支持售后申请' }
  ]
  if (goods.value.supportPublicTransfer) {
    promises.push({ label: '支付', value: '支持对公转账' })
  }
  if (goods.value.certificationLabel) {
    promises.push({ label: '认证', value: goods.value.certificationLabel })
  }
  return promises
})
const skuText = computed(() => {
  if (selectedSku.value) return selectedSku.value.specName || selectedSku.value.skuName || selectedSku.value.name || '已选规格'
  if (goods.value.skuText) return goods.value.skuText
  if (goods.value.specName) return goods.value.specName
  return requiresSku.value ? '请选择商品规格' : '默认规格'
})
const imageUrls = computed(() => normalizeImages(goods.value.images || goods.value.imageList || goods.value.coverImage))
const videoUrl = computed(() => resolveAssetUrl(goods.value.videoUrl || goods.value.inspectionVideoUrl || ''))
const hasVideo = computed(() => !!videoUrl.value)
const mediaList = computed(() => {
  const images = imageUrls.value.map((url) => ({ type: 'image', url }))
  if (hasVideo.value) return [{ type: 'video', url: videoUrl.value }, ...images]
  return images.length ? images : [{ type: 'image', url: '' }]
})
const imageCount = computed(() => mediaList.value.length)
const cover = computed(() => imageUrls.value[0] || '')

function normalizeImages(images) {
  if (Array.isArray(images)) {
    return images.map((item) => resolveAssetUrl(item.url || item)).filter(Boolean)
  }
  return String(images || '')
    .split(',')
    .map((item) => resolveAssetUrl(item.trim()))
    .filter(Boolean)
}

function normalizeSkuList(list) {
  if (!Array.isArray(list)) return []
  return list.filter(Boolean)
}

function selectSku(sku) {
  const stock = Number(sku.stock ?? sku.inventory ?? 0)
  if (Number.isFinite(stock) && stock === 0) {
    uni.showToast({ title: '该规格暂时缺货', icon: 'none' })
    return
  }
  selectedSku.value = sku
  quantity.value = clampQuantity(quantity.value)
}

function getGoodsCover(item) {
  const images = normalizeImages(item.images || item.imageList || item.coverImage || item.goodsImage)
  return images[0] || ''
}

function clampQuantity(value) {
  const next = Number.parseInt(value, 10)
  let normalized = Number.isFinite(next) && next > 0 ? next : 1
  if (maxQuantity.value !== null) {
    normalized = Math.min(normalized, Math.max(maxQuantity.value, 1))
  }
  return normalized
}

function normalizeQuantity() {
  quantity.value = clampQuantity(quantity.value)
}

function onQuantityInput(event) {
  quantity.value = clampQuantity(event.detail?.value)
}

function decreaseQuantity() {
  if (quantity.value <= 1) return
  quantity.value -= 1
}

function increaseQuantity() {
  if (!canIncreaseQuantity.value) {
    uni.showToast({ title: '库存不足', icon: 'none' })
    return
  }
  quantity.value += 1
}

function validatePurchase() {
  normalizeQuantity()
  if (!goods.value.id) {
    uni.showToast({ title: '商品信息异常', icon: 'none' })
    return false
  }
  if (!goodsTitle.value || goodsTitle.value === '商品详情') {
    uni.showToast({ title: '商品名称异常', icon: 'none' })
    return false
  }
  if (!isValidPrice.value) {
    uni.showToast({ title: '商品价格异常', icon: 'none' })
    return false
  }
  if (requiresSku.value && !selectedSku.value) {
    uni.showToast({ title: '请选择商品规格', icon: 'none' })
    return false
  }
  if (isSoldOut.value) {
    uni.showToast({ title: stockHint.value, icon: 'none' })
    return false
  }
  if (maxQuantity.value !== null && quantity.value > maxQuantity.value) {
    uni.showToast({ title: '库存不足，请调整数量', icon: 'none' })
    return false
  }
  return true
}

async function addToCart() {
  if (!validatePurchase()) return
  if (!requireLogin()) return
  actionLoading.value = true
  try {
    await api.addCart({ goodsId: goods.value.id, skuId: selectedSku.value?.id || selectedSku.value?.skuId || goods.value.skuId, quantity: quantity.value })
    uni.showToast({ title: '已加入购物车', icon: 'success' })
  } finally {
    actionLoading.value = false
  }
}

async function buyNow() {
  if (!validatePurchase()) return
  if (!requireLogin()) return
  uni.setStorageSync('checkoutDraft', {
    source: 'buyNow',
    payType: goods.value.supportPublicTransfer ? 3 : 1,
    buyerUserType: goods.value.supportPublicTransfer ? 2 : 1,
    enterpriseInvoiceFlag: goods.value.supportPublicTransfer ? 1 : 0,
    items: [{
      goodsId: goods.value.id,
      shopId: goods.value.shopId,
      goodsName: goodsTitle.value,
      goodsImage: cover.value,
      price: displayPrice.value,
      quantity: quantity.value,
      skuId: selectedSku.value?.id || selectedSku.value?.skuId || goods.value.skuId,
      skuText: skuText.value,
      freightType: goods.value.freightType,
      fixedFreightAmount: goods.value.fixedFreightAmount ?? goods.value.freight
    }]
  })
  uni.navigateTo({ url: '/pages/order/confirm?source=buyNow' })
}

function onMediaChange(event) {
  mediaCurrent.value = event.detail.current || 0
}

function previewImage(index) {
  const urls = imageUrls.value
  if (!urls.length) return
  const current = hasVideo.value ? Math.max(index - 1, 0) : index
  uni.previewImage({ urls, current: urls[current] || urls[0] })
}

function onVideoError() {
  uni.showToast({ title: '视频暂不可播放', icon: 'none' })
  mediaCurrent.value = hasVideo.value && imageUrls.value.length ? 1 : 0
}

function goCart() {
  uni.switchTab({ url: '/pages/cart/cart' })
}

function contactService() {
  uni.showToast({ title: '客服功能建设中', icon: 'none' })
}

function openRecommend(item) {
  if (!item.id) return
  uni.navigateTo({ url: `/pages/goods/detail?id=${item.id}` })
}

async function loadRecommendations() {
  try {
    const params = {
      categoryId: goods.value.recommendCategoryId || goods.value.categoryId,
      pageNum: 1,
      pageSize: 6
    }
    const result = await api.goodsList(params)
    const list = Array.isArray(result)
      ? result
      : (result?.records || result?.list || result?.rows || [])
    recommendList.value = list
      .filter((item) => item.id && item.id !== goods.value.id)
      .slice(0, 4)
  } catch (error) {
    recommendList.value = []
  }
}

onLoad(async (options) => {
  goods.value = await api.goodsDetail(options.id)
  if (skuList.value.length === 1) selectedSku.value = skuList.value[0]
  quantity.value = clampQuantity(quantity.value)
  await loadRecommendations()
})
</script>

<style scoped>
.detail-page {
  padding: 0 0 156rpx;
}

.media-panel {
  position: relative;
  margin: -24rpx -24rpx 20rpx;
  background: #eef2f7;
}

.media-swiper,
.media-image,
.media-video,
.media-placeholder {
  width: 100%;
  height: 620rpx;
}

.media-image,
.media-video {
  display: block;
  background: #eef2f7;
}

.media-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #98a2b3;
  font-size: 26rpx;
}

.video-badge,
.media-count {
  position: absolute;
  bottom: 20rpx;
  padding: 8rpx 18rpx;
  color: #fff;
  background: rgba(17, 24, 39, 0.72);
  border-radius: 999rpx;
  font-size: 22rpx;
}

.video-badge {
  left: 24rpx;
}

.media-count {
  right: 24rpx;
}

.goods-panel,
.service-panel,
.quantity-panel,
.detail-panel {
  margin: 0 24rpx 18rpx;
}

.detail-price {
  font-size: 46rpx;
}

.detail-title {
  margin-top: 16rpx;
  line-height: 44rpx;
}

.summary {
  margin-top: 10rpx;
  color: #667085;
  font-size: 24rpx;
  line-height: 36rpx;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-top: 18rpx;
}

.tag.warning {
  color: #b45309;
  background: #fff7d6;
}

.status-tag.danger {
  color: #f04438;
  background: #fff1f0;
}

.section-title {
  margin-bottom: 16rpx;
  color: #1d2939;
  font-size: 30rpx;
  font-weight: 800;
}

.section-title.compact {
  margin-bottom: 8rpx;
}

.promise-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14rpx;
}

.promise-item {
  padding: 16rpx;
  background: #f9fafb;
  border-radius: 8rpx;
}

.promise-label,
.quantity-hint,
.sku-label {
  color: #98a2b3;
  font-size: 24rpx;
}

.promise-value,
.sku-value {
  margin-top: 8rpx;
  color: #4b5563;
  font-size: 24rpx;
}

.stepper {
  display: flex;
  align-items: center;
  overflow: hidden;
  border: 1rpx solid #edf0f5;
  border-radius: 999rpx;
  background: #fff;
}

.step-button {
  width: 64rpx;
  height: 60rpx;
  padding: 0;
  line-height: 60rpx;
  color: #1d2939;
  background: #f9fafb;
  border: 0;
  border-radius: 0;
  font-size: 30rpx;
}

.step-button[disabled] {
  color: #98a2b3;
  background: #f2f4f7;
}

.quantity-input {
  width: 78rpx;
  height: 60rpx;
  color: #1d2939;
  text-align: center;
  font-weight: 800;
}

.sku-row {
  display: flex;
  justify-content: space-between;
  gap: 24rpx;
  margin-top: 22rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #edf0f5;
}

.sku-options {
  margin-top: 22rpx;
  padding-top: 18rpx;
  border-top: 1rpx solid #edf0f5;
}

.sku-chip-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 12rpx;
}

.sku-chip {
  padding: 12rpx 20rpx;
  color: #4b5563;
  background: #f9fafb;
  border: 1rpx solid #edf0f5;
  border-radius: 999rpx;
  font-size: 24rpx;
}

.sku-chip.active {
  color: #ff5a1f;
  background: #fff1e8;
  border-color: #ff5a1f;
}

.sku-chip.disabled {
  color: #98a2b3;
  background: #f2f4f7;
}

.detail-text {
  color: #4b5563;
  font-size: 26rpx;
  line-height: 42rpx;
}

.recommend-section {
  margin: 4rpx 24rpx 24rpx;
}

.recommend-title {
  margin: 20rpx 0 16rpx;
}

.recommend-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16rpx;
}

.recommend-card {
  overflow: hidden;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
}

.recommend-image {
  width: 100%;
  height: 220rpx;
  background: #eef2f7;
}

.recommend-name {
  min-height: 72rpx;
  padding: 16rpx 16rpx 0;
  color: #1d2939;
  font-size: 26rpx;
  line-height: 36rpx;
}

.recommend-price {
  padding: 8rpx 16rpx 18rpx;
  font-size: 30rpx;
}

.buy-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 10;
  display: grid;
  grid-template-columns: 82rpx 82rpx 1fr 1fr;
  gap: 12rpx;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #edf0f5;
}

.tool-entry {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 72rpx;
  color: #4b5563;
  background: #f9fafb;
  border-radius: 8rpx;
  font-size: 22rpx;
}

.action-button {
  min-width: 0;
  min-height: 72rpx;
  padding: 0 12rpx;
  border: 0;
  border-radius: 8rpx;
  font-size: 26rpx;
  line-height: 72rpx;
}

.action-button.disabled {
  color: #98a2b3;
  background: #eaecf0;
}
</style>

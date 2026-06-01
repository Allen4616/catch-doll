<template>
  <view class="category-shell">
    <view class="category-topbar">
      <view class="topbar-row">
        <view>
          <view class="topbar-title">商品分类</view>
          <view class="topbar-subtitle">按分类、价格和库存快速找货</view>
        </view>
        <view class="topbar-action" @click="goCart">购物车</view>
      </view>
      <view class="search-bar">
        <text class="search-icon">⌕</text>
        <input
          v-model="searchKeyword"
          class="search-input"
          placeholder="搜索商品名称"
          confirm-type="search"
          @confirm="loadGoods"
        />
        <view v-if="normalizedKeyword" class="search-clear" @click="clearSearch">清</view>
        <view class="search-button" @click="loadGoods">搜索</view>
      </view>
    </view>

    <view class="brand-card notice-strip category-brief">
      <view class="brief-main">
        <text class="brief-title">抓娃娃商城</text>
        <text class="brief-desc">正品设备、配件与售后服务</text>
      </view>
      <view class="brief-stats">
        <text v-for="item in brandStats" :key="item.label" class="brief-stat">{{ item.value }} {{ item.label }}</text>
      </view>
    </view>

    <view class="category-layout">
      <scroll-view scroll-y class="category-menu">
        <view
          v-for="item in categories"
          :key="item.id"
          class="category-menu-item"
          :class="{ active: activeCategoryId === item.id }"
          @click="selectCategory(item)"
        >
          <text class="menu-marker"></text>
          <text class="menu-name">{{ categoryName(item) }}</text>
        </view>
      </scroll-view>

      <scroll-view scroll-y class="goods-panel">
        <view class="panel-head">
          <view>
            <view class="panel-title">{{ activeCategoryName }}</view>
            <view class="panel-desc">{{ visibleGoods.length }} 件可选商品</view>
          </view>
          <view class="panel-chip" :class="{ active: filters.inStock }" @click="toggleInStock">
            有库存
          </view>
        </view>

        <view class="sort-filter-bar">
          <view
            v-for="option in sortOptions"
            :key="option.value"
            class="sort-tab"
            :class="{ active: activeSort === option.value }"
            @click="selectSort(option.value)"
          >
            {{ option.label }}
          </view>
          <view class="filter-trigger" :class="{ active: activeFilterCount }" @click="openFilterDrawer">
            筛选{{ activeFilterCount ? activeFilterCount : '' }}
          </view>
        </view>

        <scroll-view v-if="selectedFilterChips.length" scroll-x class="selected-filter-bar">
          <view class="selected-filter-track">
            <view
              v-for="chip in selectedFilterChips"
              :key="chip.key"
              class="selected-filter-chip"
              @click="removeFilterChip(chip)"
            >
              {{ chip.label }} ×
            </view>
            <view class="selected-filter-clear" @click="clearFilters">清空</view>
          </view>
        </scroll-view>

        <view v-if="visibleGoods.length" class="goods-list">
          <view
            v-for="item in visibleGoods"
            :key="item.id"
            class="goods-card"
            :class="{ disabled: !hasStock(item) }"
            @click="goDetail(item.id)"
          >
            <image class="goods-cover" :src="cover(item)" mode="aspectFill" />
            <view class="goods-info">
              <view class="goods-title">{{ item.goodsName || item.name }}</view>
              <view class="goods-tags">
                <text
                  v-for="tag in goodsCardTags(item)"
                  :key="tag.key"
                  class="goods-tag"
                  :class="tag.type"
                >
                  {{ tag.label }}
                </text>
              </view>
              <view class="goods-bottom">
                <view>
                  <view class="goods-price">￥{{ formatPrice(item.price) }}</view>
                  <view class="goods-stock">库存 {{ stockText(item) }}</view>
                </view>
                <view
                  class="add-cart"
                  :class="{ disabled: !hasStock(item) }"
                  @click.stop="addToCart(item)"
                >
                  {{ hasStock(item) ? '+' : '缺' }}
                </view>
              </view>
            </view>
          </view>
        </view>

        <view v-else class="empty-state category-empty">
          <view class="empty-title">暂无匹配商品</view>
          <view class="empty-desc">当前分类下没有符合条件的商品，可以减少筛选条件后继续找货。</view>
          <view class="hot-keywords">
            <text class="hot-label">可尝试</text>
            <text
              v-for="keyword in popularKeywords"
              :key="keyword"
              class="hot-keyword"
            >{{ keyword }}</text>
          </view>
          <view class="empty-actions">
            <view v-if="hasActiveFilters" class="button empty-primary" @click="clearFilters">清空筛选</view>
            <view v-else class="button empty-primary" @click="loadGoods">重新加载商品</view>
            <view v-if="normalizedKeyword" class="empty-text-action" @click="clearSearch">清空搜索词</view>
          </view>
        </view>
      </scroll-view>
    </view>

    <view v-if="filterDrawerVisible" class="filter-mask" @click="closeFilterDrawer"></view>
    <view v-if="filterDrawerVisible" class="filter-drawer">
      <view class="drawer-head">
        <view>
          <view class="drawer-title">筛选</view>
          <view class="drawer-desc">当前分类和搜索词会继续生效</view>
        </view>
        <view class="drawer-close" @click="closeFilterDrawer">×</view>
      </view>

      <view v-if="selectedFilterChips.length" class="drawer-selected">
        <view
          v-for="chip in selectedFilterChips"
          :key="chip.key"
          class="selected-filter-chip"
          @click="removeFilterChip(chip)"
        >
          {{ chip.label }} ×
        </view>
      </view>

      <view class="filter-section">
        <view class="filter-title">价格区间</view>
        <view class="price-row">
          <input v-model="filters.minPrice" class="price-input" type="number" placeholder="最低价" />
          <view class="price-separator">-</view>
          <input v-model="filters.maxPrice" class="price-input" type="number" placeholder="最高价" />
        </view>
        <view v-if="priceError" class="filter-error">最低价不能高于最高价</view>
      </view>

      <view class="filter-section">
        <view class="filter-title">库存</view>
        <view class="option-row">
          <view class="option-chip" :class="{ active: !filters.inStock }" @click="filters.inStock = false">全部</view>
          <view class="option-chip" :class="{ active: filters.inStock }" @click="filters.inStock = true">有库存</view>
        </view>
      </view>

      <view class="filter-section">
        <view class="filter-title">认证</view>
        <view class="option-row">
          <view class="option-chip" :class="{ active: filters.certified === '' }" @click="filters.certified = ''">全部</view>
          <view class="option-chip" :class="{ active: filters.certified === 'true' }" @click="filters.certified = 'true'">已认证</view>
          <view class="option-chip" :class="{ active: filters.certified === 'false' }" @click="filters.certified = 'false'">未认证</view>
        </view>
      </view>

      <view class="filter-section">
        <view class="filter-title">运费类型</view>
        <view class="option-row">
          <view
            v-for="option in freightOptions"
            :key="option.value"
            class="option-chip"
            :class="{ active: filters.freightType === option.value }"
            @click="filters.freightType = option.value"
          >
            {{ option.label }}
          </view>
        </view>
      </view>

      <view class="filter-section">
        <view class="filter-title">商品类型</view>
        <view class="option-row">
          <view
            v-for="option in goodsTypeOptions"
            :key="option.value"
            class="option-chip"
            :class="{ active: filters.goodsType === option.value }"
            @click="filters.goodsType = option.value"
          >
            {{ option.label }}
          </view>
        </view>
      </view>

      <view class="drawer-footer">
        <view class="drawer-button secondary" @click="clearFilters">重置</view>
        <view class="drawer-button" :class="{ disabled: priceError }" @click="applyFilters">查看商品</view>
      </view>
    </view>

    <view class="cart-fab" @click="goCart">
      <view class="cart-icon">购</view>
      <view class="cart-text">购物车</view>
      <view v-if="cartCount" class="cart-badge">{{ cartCount }}</view>
    </view>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, requireLogin, resolveAssetUrl } from '@/utils/api'

const categories = ref([])
const goods = ref([])
const activeCategoryId = ref(undefined)
const searchKeyword = ref('')
const cartCount = ref(0)
const activeSort = ref('comprehensive')
const filterDrawerVisible = ref(false)
const filters = ref({
  minPrice: '',
  maxPrice: '',
  inStock: false,
  certified: '',
  freightType: '',
  goodsType: ''
})

const popularKeywords = ['娃娃机', '主板', '摇杆', '礼品']
const brandStats = [
  { label: '分类', value: '精选' },
  { label: '配送', value: '快速' },
  { label: '服务', value: '售后' }
]
const sortOptions = [
  { label: '综合', value: 'comprehensive' },
  { label: '价格升', value: 'price_asc' },
  { label: '价格降', value: 'price_desc' },
  { label: '销量', value: 'sales' }
]
const freightOptions = [
  { label: '全部', value: '' },
  { label: '固定运费', value: '1' },
  { label: '运费待确认', value: '3' }
]
const goodsTypeOptions = [
  { label: '全部', value: '' },
  { label: '新机整机', value: '1' },
  { label: '配件', value: '2' },
  { label: '二手设备', value: '3' }
]

const categoryName = (item) => item.categoryName || item.name || '分类'
const flatten = (items = []) => items.flatMap((item) => [item].concat(flatten(item.children || [])))
const normalizeList = (data) => data.records || data.list || data || []
const normalizeGoods = (data) => normalizeList(data).map((item) => ({ ...item }))
const toNumber = (value) => value === '' || value === undefined || value === null ? undefined : Number(value)
const cover = (item) => resolveAssetUrl((item.images || item.coverImage || '').split(',')[0])
const goodsTypeLabel = (value) => goodsTypeOptions.find((item) => item.value === String(value))?.label || '商品'
const formatPrice = (value) => Number(value || 0).toFixed(2).replace(/\.00$/, '')
const stockValue = (item = {}) => item.stock ?? item.goodsStock ?? item.skuStock ?? item.inventory ?? item.availableStock
const stockText = (item) => {
  const value = stockValue(item)
  return value === undefined || value === null || value === '' ? '-' : value
}
const hasStock = (item) => Number(stockValue(item) || 0) > 0
const isCertified = (item) => Boolean(
  item.certified ||
  item.isCertified ||
  item.qualityCertified ||
  Number(item.certificationStatus || 0) === 1 ||
  Number(item.authStatus || 0) === 1
)
const cannotSettle = (item) => !hasStock(item) || item.canSettle === false || item.canCheckout === false
const goodsCardTags = (item) => {
  const tags = []
  if (cannotSettle(item)) {
    tags.push({ key: 'unavailable', label: hasStock(item) ? '不可结算' : '暂时缺货', type: 'danger' })
  }
  if (Number(item.freightType) === 3) tags.push({ key: 'freight', label: '运费待确认', type: 'warning' })
  if (isCertified(item)) tags.push({ key: 'certified', label: '已认证', type: 'success' })
  tags.push({ key: 'goodsType', label: goodsTypeLabel(item.goodsType), type: '' })
  return tags.slice(0, 2)
}

const activeCategory = computed(() => categories.value.find((item) => item.id === activeCategoryId.value) || categories.value[0])
const activeCategoryName = computed(() => activeCategory.value ? categoryName(activeCategory.value) : '全部商品')
const normalizedKeyword = computed(() => searchKeyword.value.trim())
const minPriceValue = computed(() => toNumber(filters.value.minPrice))
const maxPriceValue = computed(() => toNumber(filters.value.maxPrice))
const priceError = computed(() => (
  minPriceValue.value !== undefined &&
  maxPriceValue.value !== undefined &&
  minPriceValue.value > maxPriceValue.value
))
const hasActiveFilters = computed(() => selectedFilterChips.value.length > 0)
const activeFilterCount = computed(() => selectedFilterChips.value.length)
const visibleGoods = computed(() => goods.value)
const selectedFilterChips = computed(() => {
  const chips = []
  if (filters.value.minPrice || filters.value.maxPrice) {
    const min = filters.value.minPrice || '不限'
    const max = filters.value.maxPrice || '不限'
    chips.push({ key: 'price', label: `${min}-${max} 元` })
  }
  if (filters.value.inStock) chips.push({ key: 'inStock', label: '有库存' })
  if (filters.value.certified === 'true') chips.push({ key: 'certified', label: '已认证' })
  if (filters.value.certified === 'false') chips.push({ key: 'certified', label: '未认证' })
  const freight = freightOptions.find((item) => item.value === filters.value.freightType)
  if (freight?.value) chips.push({ key: 'freightType', label: freight.label })
  const type = goodsTypeOptions.find((item) => item.value === filters.value.goodsType)
  if (type?.value) chips.push({ key: 'goodsType', label: type.label })
  return chips
})

const buildGoodsListParams = () => {
  const params = {
    page: 1,
    size: 20,
    keyword: normalizedKeyword.value,
    categoryId: activeCategoryId.value,
    status: 1,
    sortBy: activeSort.value
  }
  if (filters.value.minPrice !== '') params.minPrice = minPriceValue.value
  if (filters.value.maxPrice !== '') params.maxPrice = maxPriceValue.value
  if (filters.value.inStock) params.inStock = true
  if (filters.value.certified !== '') params.certified = filters.value.certified === 'true'
  if (filters.value.freightType !== '') params.freightType = Number(filters.value.freightType)
  if (filters.value.goodsType !== '') params.goodsType = Number(filters.value.goodsType)
  return params
}

const filterByAdvancedCriteria = (items) => items.filter((item) => {
  const price = Number(item.price || 0)
  if (minPriceValue.value !== undefined && price < minPriceValue.value) return false
  if (maxPriceValue.value !== undefined && price > maxPriceValue.value) return false
  if (filters.value.inStock && !hasStock(item)) return false
  if (filters.value.certified === 'true' && !isCertified(item)) return false
  if (filters.value.certified === 'false' && isCertified(item)) return false
  if (filters.value.freightType && Number(item.freightType) !== Number(filters.value.freightType)) return false
  if (filters.value.goodsType && Number(item.goodsType) !== Number(filters.value.goodsType)) return false
  return true
})

const sortGoodsLocally = (items) => {
  const sorted = [...items]
  if (activeSort.value === 'price_asc') {
    sorted.sort((a, b) => Number(a.price || 0) - Number(b.price || 0))
  } else if (activeSort.value === 'price_desc') {
    sorted.sort((a, b) => Number(b.price || 0) - Number(a.price || 0))
  } else if (activeSort.value === 'sales') {
    sorted.sort((a, b) => Number(b.sales || b.saleCount || 0) - Number(a.sales || a.saleCount || 0))
  }
  return sorted
}

const applyLocalFallback = (items) => sortGoodsLocally(filterByAdvancedCriteria(items))

const loadCategories = async () => {
  const data = await api.categoryTree().catch(() => [])
  categories.value = flatten(Array.isArray(data) ? data : normalizeList(data))
  if (!activeCategoryId.value && categories.value.length) {
    activeCategoryId.value = categories.value[0].id
  }
}

const loadGoods = async () => {
  if (priceError.value) {
    uni.showToast({ title: '最低价不能高于最高价', icon: 'none' })
    return
  }
  const data = await api.goodsList(buildGoodsListParams()).catch(() => ({ records: [] }))
  goods.value = applyLocalFallback(normalizeGoods(data))
}

const clearSearch = async () => {
  searchKeyword.value = ''
  await loadGoods()
}

const resetSearchFallback = async (keyword) => {
  searchKeyword.value = keyword
  await loadGoods()
}

const clearFilters = async () => {
  filters.value = {
    minPrice: '',
    maxPrice: '',
    inStock: false,
    certified: '',
    freightType: '',
    goodsType: ''
  }
  await loadGoods()
}

const removeFilterChip = async (chip) => {
  if (chip.key === 'price') {
    filters.value.minPrice = ''
    filters.value.maxPrice = ''
  } else if (chip.key === 'inStock') {
    filters.value.inStock = false
  } else {
    filters.value[chip.key] = ''
  }
  await loadGoods()
}

const openFilterDrawer = () => {
  filterDrawerVisible.value = true
}

const closeFilterDrawer = () => {
  filterDrawerVisible.value = false
}

const applyFilters = async () => {
  if (priceError.value) return
  filterDrawerVisible.value = false
  await loadGoods()
}

const toggleInStock = async () => {
  filters.value.inStock = !filters.value.inStock
  await loadGoods()
}

const selectSort = async (sortBy) => {
  activeSort.value = sortBy
  await loadGoods()
}

const loadCartCount = async () => {
  const data = await api.cartList().catch(() => [])
  const items = normalizeList(data)
  cartCount.value = items.reduce((sum, item) => sum + Number(item.quantity || 1), 0)
}

const selectCategory = async (item) => {
  activeCategoryId.value = item.id
  await loadGoods()
}

const goDetail = (id) => {
  uni.navigateTo({ url: '/pages/goods/detail?id=' + id })
}

const goCart = () => {
  uni.switchTab({ url: '/pages/cart/cart' })
}

const addToCart = async (item) => {
  if (!hasStock(item)) return
  if (!requireLogin()) return
  await api.addCart({ goodsId: item.id, quantity: 1 })
  uni.showToast({ title: '已加入购物车', icon: 'success' })
  await loadCartCount()
}

onShow(async () => {
  await loadCategories()
  await loadGoods()
  loadCartCount().catch(() => {})
})
</script>

<style scoped>
.category-shell {
  position: relative;
  min-height: 100vh;
  padding-bottom: 120rpx;
  background: #f7f8fa;
}

.category-topbar {
  padding: 28rpx 24rpx 24rpx;
  color: #1d2939;
  background: #fff;
  border-bottom: 1rpx solid #eaecf0;
}

.topbar-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
}

.topbar-title {
  font-size: 36rpx;
  font-weight: 800;
  line-height: 46rpx;
}

.topbar-subtitle {
  margin-top: 6rpx;
  color: #667085;
  font-size: 23rpx;
}

.topbar-action {
  flex-shrink: 0;
  min-height: 56rpx;
  padding: 0 20rpx;
  display: flex;
  align-items: center;
  color: #ff5a1f;
  background: #fff1e8;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 24rpx;
  padding: 10rpx 12rpx 10rpx 20rpx;
  background: #f7f8fa;
  border: 1rpx solid #eaecf0;
  border-radius: 999rpx;
}

.search-icon {
  color: #98a2b3;
  font-size: 30rpx;
  line-height: 1;
}

.search-input {
  flex: 1;
  min-width: 0;
  height: 58rpx;
  color: #1d2939;
  font-size: 26rpx;
}

.search-clear {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #667085;
  background: #fff;
  border-radius: 50%;
  font-size: 22rpx;
}

.search-button {
  min-width: 104rpx;
  height: 58rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: #ff5a1f;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.category-brief {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14rpx;
  margin: 16rpx 24rpx 14rpx;
  padding: 12rpx 16rpx;
  background: #fff7e8;
  border: 1rpx solid #ffe0ad;
  border-radius: 8rpx;
}

.brief-main,
.brief-stats {
  min-width: 0;
  display: flex;
  align-items: center;
}

.brief-main {
  gap: 10rpx;
  flex: 1;
}

.brief-title {
  flex-shrink: 0;
  color: #1d2939;
  font-size: 24rpx;
  font-weight: 800;
}

.brief-desc {
  min-width: 0;
  color: #92400e;
  font-size: 22rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.brief-stats {
  gap: 8rpx;
  flex-shrink: 0;
}

.brief-stat {
  color: #ff5a1f;
  font-size: 20rpx;
  font-weight: 800;
  white-space: nowrap;
}

.category-layout {
  display: flex;
  gap: 18rpx;
  height: calc(100vh - 300rpx);
  min-height: 680rpx;
  padding: 0 24rpx;
  box-sizing: border-box;
}

.category-menu {
  width: 176rpx;
  flex-shrink: 0;
  background: #fff;
  border: 1rpx solid #eaecf0;
  border-radius: 8rpx;
}

.category-menu-item {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 92rpx;
  padding: 0 16rpx 0 20rpx;
  color: #4b5563;
  font-size: 24rpx;
  font-weight: 700;
  box-sizing: border-box;
}

.category-menu-item.active {
  color: #ff5a1f;
  background: #fff1e8;
}

.menu-marker {
  width: 6rpx;
  height: 34rpx;
  margin-right: 12rpx;
  background: transparent;
  border-radius: 999rpx;
}

.category-menu-item.active .menu-marker {
  background: #ff5a1f;
}

.menu-name {
  flex: 1;
  min-width: 0;
  line-height: 32rpx;
}

.goods-panel {
  flex: 1;
  min-width: 0;
}

.panel-head,
.sort-filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
  margin-bottom: 14rpx;
  padding: 16rpx 18rpx;
  background: #fff;
  border: 1rpx solid #eaecf0;
  border-radius: 8rpx;
}

.panel-title {
  color: #1d2939;
  font-size: 30rpx;
  font-weight: 800;
}

.panel-desc {
  margin-top: 4rpx;
  color: #98a2b3;
  font-size: 22rpx;
}

.panel-chip,
.sort-tab,
.filter-trigger {
  flex-shrink: 0;
  min-height: 48rpx;
  padding: 0 14rpx;
  display: flex;
  align-items: center;
  color: #667085;
  background: #f7f8fa;
  border-radius: 999rpx;
  font-size: 21rpx;
  font-weight: 700;
}

.panel-chip.active,
.sort-tab.active,
.filter-trigger.active {
  color: #ff5a1f;
  background: #fff1e8;
}

.selected-filter-bar {
  margin-bottom: 14rpx;
  white-space: nowrap;
}

.selected-filter-track,
.drawer-selected,
.option-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
}

.selected-filter-track {
  flex-wrap: nowrap;
}

.selected-filter-chip,
.selected-filter-clear,
.option-chip {
  min-height: 44rpx;
  padding: 0 16rpx;
  display: inline-flex;
  align-items: center;
  color: #ff5a1f;
  background: #fff1e8;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 700;
}

.selected-filter-clear {
  color: #667085;
  background: #fff;
  border: 1rpx solid #eaecf0;
}

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.goods-card {
  display: flex;
  gap: 16rpx;
  padding: 16rpx;
  background: #fff;
  border: 1rpx solid #eaecf0;
  border-radius: 8rpx;
  box-shadow: 0 10rpx 24rpx rgba(15, 23, 42, 0.05);
}

.goods-card.disabled {
  opacity: 0.72;
}

.goods-cover {
  width: 154rpx;
  height: 154rpx;
  flex-shrink: 0;
  background: #eef2f7;
  border-radius: 8rpx;
}

.goods-info {
  flex: 1;
  min-width: 0;
}

.goods-title {
  min-height: 64rpx;
  color: #1d2939;
  font-size: 26rpx;
  font-weight: 800;
  line-height: 32rpx;
}

.goods-tags {
  display: flex;
  flex-wrap: nowrap;
  gap: 8rpx;
  height: 36rpx;
  margin: 10rpx 0;
  overflow: hidden;
}

.goods-tag {
  min-height: 32rpx;
  max-width: 132rpx;
  padding: 0 10rpx;
  display: inline-flex;
  align-items: center;
  flex: 0 1 auto;
  color: #ff5a1f;
  background: #fff1e8;
  border-radius: 999rpx;
  font-size: 20rpx;
  line-height: 32rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-tag.warning {
  color: #b54708;
  background: #fff7e8;
}

.goods-tag.success {
  color: #027a48;
  background: #ecfdf3;
}

.goods-tag.danger {
  color: #b42318;
  background: #fef3f2;
}

.goods-bottom {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 12rpx;
}

.goods-price {
  color: #ff5a1f;
  font-size: 30rpx;
  font-weight: 900;
}

.goods-stock {
  margin-top: 4rpx;
  color: #98a2b3;
  font-size: 21rpx;
}

.add-cart {
  width: 54rpx;
  height: 54rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: #ff5a1f;
  border-radius: 50%;
  font-size: 34rpx;
  font-weight: 700;
  line-height: 1;
}

.add-cart.disabled {
  color: #667085;
  background: #eaecf0;
  font-size: 22rpx;
}

.category-empty {
  margin-top: 30rpx;
}

.hot-keywords {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 12rpx;
  margin-top: 18rpx;
}

.hot-label,
.hot-keyword {
  min-height: 44rpx;
  padding: 0 18rpx;
  display: inline-flex;
  align-items: center;
  color: #ff5a1f;
  background: #fff1e8;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 700;
}

.hot-label {
  color: #667085;
  background: #f3f4f6;
}

.empty-actions {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14rpx;
  margin-top: 22rpx;
}

.empty-primary {
  width: 260rpx;
}

.empty-text-action {
  color: #667085;
  font-size: 24rpx;
  font-weight: 700;
}

.filter-mask {
  position: fixed;
  inset: 0;
  z-index: 30;
  background: rgba(15, 23, 42, 0.36);
}

.filter-drawer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 31;
  max-height: 82vh;
  padding: 26rpx 24rpx calc(28rpx + env(safe-area-inset-bottom));
  overflow-y: auto;
  background: #fff;
  border-top-left-radius: 24rpx;
  border-top-right-radius: 24rpx;
  box-sizing: border-box;
}

.drawer-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
}

.drawer-title {
  color: #1d2939;
  font-size: 34rpx;
  font-weight: 800;
}

.drawer-desc {
  margin-top: 4rpx;
  color: #667085;
  font-size: 22rpx;
}

.drawer-close {
  width: 58rpx;
  height: 58rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #667085;
  background: #f7f8fa;
  border-radius: 50%;
  font-size: 34rpx;
}

.drawer-selected {
  margin-top: 22rpx;
}

.filter-section {
  margin-top: 28rpx;
}

.filter-title {
  margin-bottom: 14rpx;
  color: #1d2939;
  font-size: 26rpx;
  font-weight: 800;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.price-input {
  flex: 1;
  min-width: 0;
  height: 70rpx;
  padding: 0 20rpx;
  color: #1d2939;
  background: #f7f8fa;
  border: 1rpx solid #eaecf0;
  border-radius: 8rpx;
  font-size: 24rpx;
  box-sizing: border-box;
}

.price-separator {
  color: #98a2b3;
}

.filter-error {
  margin-top: 10rpx;
  color: #f04438;
  font-size: 22rpx;
}

.option-chip {
  color: #4b5563;
  background: #f7f8fa;
}

.option-chip.active {
  color: #ff5a1f;
  background: #fff1e8;
}

.drawer-footer {
  position: sticky;
  bottom: 0;
  display: flex;
  gap: 16rpx;
  margin-top: 32rpx;
  padding-top: 18rpx;
  background: #fff;
}

.drawer-button {
  flex: 1;
  height: 82rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: #ff5a1f;
  border-radius: 8rpx;
  font-size: 28rpx;
  font-weight: 800;
}

.drawer-button.secondary {
  color: #ff5a1f;
  background: #fff1e8;
}

.drawer-button.disabled {
  opacity: 0.45;
}

.cart-fab {
  position: fixed;
  right: 24rpx;
  bottom: calc(128rpx + env(safe-area-inset-bottom));
  z-index: 20;
  width: 112rpx;
  height: 112rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: #ff5a1f;
  border-radius: 50%;
  box-shadow: 0 16rpx 30rpx rgba(255, 90, 31, 0.28);
}

.cart-icon {
  font-size: 28rpx;
  line-height: 1;
}

.cart-text {
  margin-top: 4rpx;
  font-size: 19rpx;
  font-weight: 700;
}

.cart-badge {
  position: absolute;
  top: -6rpx;
  right: -6rpx;
  min-width: 34rpx;
  height: 34rpx;
  padding: 0 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #ff5a1f;
  background: #fff;
  border: 2rpx solid #ff5a1f;
  border-radius: 999rpx;
  font-size: 20rpx;
  font-weight: 800;
  box-sizing: border-box;
}
</style>

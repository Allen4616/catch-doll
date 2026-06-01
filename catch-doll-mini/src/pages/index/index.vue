<template>
  <view class="page">
    <view v-if="homeModules.length" class="module-stack">
      <view
        v-for="module in homeModules"
        :key="module.id || module.moduleCode"
        class="home-module"
      >
        <view v-if="module.moduleType === 'HERO'" class="home-hero">
          <view>
            <view class="hero-title">{{ module.title || '深粮多喜商城' }}</view>
            <view class="hero-subtitle">{{ module.subTitle || '品质好粮油，一站选购' }}</view>
          </view>
          <view class="hero-badge">{{ moduleContent(module).badge || '正品保障' }}</view>
        </view>

        <video
          v-else-if="module.moduleType === 'VIDEO'"
          class="module-video"
          :src="resolveAssetUrl(moduleContent(module).videoUrl)"
          :poster="resolveAssetUrl(moduleContent(module).coverUrl)"
          controls
          object-fit="cover"
        />

        <scroll-view
          v-else-if="module.moduleType === 'BANNER'"
          scroll-x
          class="banner-scroll"
        >
          <view
            v-for="(banner, index) in moduleBanners(module)"
            :key="index"
            class="banner-card"
            @click="goLink(banner)"
          >
            <image
              v-if="banner.imageUrl"
              class="banner-image"
              :src="resolveAssetUrl(banner.imageUrl)"
              mode="aspectFill"
            />
            <view v-else class="banner-placeholder">{{ banner.title || module.title || '图片广告' }}</view>
          </view>
        </scroll-view>

        <view v-else-if="module.moduleType === 'NOTICE'" class="notice-strip">
          <text class="notice-icon">公告</text>
          <text class="notice-text">{{ moduleContent(module).text || module.title || '欢迎选购商城好物' }}</text>
        </view>

        <view v-else-if="module.moduleType === 'CATEGORY_NAV'" class="category-nav">
          <view
            v-for="(item, index) in moduleCategories(module)"
            :key="index"
            class="category-item"
            @click="goCategory(item)"
          >
            <image
              v-if="item.iconUrl"
              class="category-icon"
              :src="resolveAssetUrl(item.iconUrl)"
              mode="aspectFit"
            />
            <view v-else class="category-icon text-icon">{{ item.name?.slice(0, 1) || '类' }}</view>
            <view class="category-name">{{ item.name || '商品分类' }}</view>
          </view>
        </view>

        <view v-else-if="module.moduleType === 'TITLE_TEXT'" class="module-section title-text-module">
          <view class="section-title">{{ module.title || moduleContent(module).title || '精选推荐' }}</view>
          <view class="title-text-desc">{{ module.subTitle || moduleContent(module).text || '暂无内容' }}</view>
        </view>

        <scroll-view
          v-else-if="module.moduleType === 'IMAGE_AD'"
          scroll-x
          class="banner-scroll"
        >
          <view
            v-for="(item, index) in moduleBanners(module)"
            :key="index"
            class="banner-card"
            @click="goLink(item)"
          >
            <image
              v-if="item.imageUrl"
              class="banner-image"
              :src="resolveAssetUrl(item.imageUrl)"
              mode="aspectFill"
            />
            <view v-else class="banner-placeholder">{{ item.title || module.title || '图片广告' }}</view>
          </view>
        </scroll-view>

        <view v-else-if="module.moduleType === 'DIVIDER'" class="module-divider">
          <view class="divider-line"></view>
          <view v-if="module.title || moduleContent(module).text" class="divider-text">{{ module.title || moduleContent(module).text }}</view>
          <view class="divider-line"></view>
        </view>

        <view v-else-if="module.moduleType === 'SEARCH_BAR'" class="toolbar search-bar">
          <input v-model="keyword" class="input" :placeholder="moduleContent(module).placeholder || '搜索商品、分类'" confirm-type="search" @confirm="loadGoods" />
          <view class="button" @click="loadGoods">{{ moduleContent(module).buttonText || '搜索' }}</view>
        </view>

        <view
          v-else-if="module.moduleType === 'GOODS_LIST' || module.moduleType === 'GOODS_GRID' || module.moduleType === 'GOODS_GROUP' || module.moduleType === 'PERSONAL_RECOMMEND'"
          class="module-section"
        >
          <view class="section-head">
            <view class="section-title">{{ module.title || (module.moduleType === 'PERSONAL_RECOMMEND' ? '猜你喜欢' : '精选商品') }}</view>
          </view>
          <view v-if="moduleGoods(module).length" class="goods-grid">
            <view v-for="item in moduleGoods(module)" :key="item.id" class="goods-card" @click="goDetail(item.id)">
              <image class="goods-image" :src="cover(item)" mode="aspectFill" />
              <view class="goods-body">
                <view class="goods-title">{{ item.goodsName || item.name }}</view>
                <view class="goods-meta">{{ goodsMeta(item) }}</view>
                <view class="goods-foot">
                  <view class="price">￥{{ formatPrice(item.price) }}</view>
                  <view class="goods-action" @click.stop="goDetail(item.id)">详情</view>
                </view>
              </view>
            </view>
          </view>
          <view v-else class="inline-empty">暂无内容</view>
        </view>

        <view v-else-if="module.moduleType === 'COUPON'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '优惠券' }}</view>
            <view class="muted">{{ module.subTitle || '领券后下单更优惠' }}</view>
          </view>
          <view v-if="moduleCoupons(module).length" class="coupon-list">
            <view v-for="(item, index) in moduleCoupons(module)" :key="item.id || index" class="coupon-card" @click="goLink(item)">
              <view class="coupon-value">{{ item.amount || item.value || item.discount || '优惠' }}</view>
              <view class="coupon-info">
                <view class="coupon-title">{{ item.title || item.name || '商城优惠券' }}</view>
                <view class="muted">{{ item.desc || item.threshold || '领取后使用' }}</view>
              </view>
              <view class="coupon-action">{{ item.buttonText || '领取' }}</view>
            </view>
          </view>
          <view v-else class="inline-empty">暂无优惠券</view>
        </view>

        <view v-else-if="module.moduleType === 'LIMITED_DISCOUNT'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '限时折扣' }}</view>
            <view class="muted">{{ module.subTitle || '限时优惠，售完即止' }}</view>
          </view>
          <view v-if="moduleMarketingItems(module).length" class="activity-list">
            <view v-for="(item, index) in moduleMarketingItems(module)" :key="item.id || index" class="activity-card" @click="goLink(item)">
              <image v-if="item.imageUrl || item.coverImage" class="activity-image" :src="resolveAssetUrl(item.imageUrl || item.coverImage)" mode="aspectFill" />
              <view class="activity-main">
                <view class="activity-title">{{ item.title || item.name || item.goodsName || '限时优惠' }}</view>
                <view class="muted">{{ item.desc || item.timeText || '暂无活动' }}</view>
                <view class="price">{{ item.price || item.discountPrice || item.tag || '限时价' }}</view>
              </view>
            </view>
          </view>
          <view v-else class="inline-empty">暂无活动</view>
        </view>

        <view v-else-if="module.moduleType === 'GROUP_BUY'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '拼团专区' }}</view>
            <view class="muted">{{ module.subTitle || '好友一起买更划算' }}</view>
          </view>
          <view v-if="moduleMarketingItems(module).length" class="activity-list">
            <view v-for="(item, index) in moduleMarketingItems(module)" :key="item.id || index" class="activity-card" @click="goLink(item)">
              <image v-if="item.imageUrl || item.coverImage" class="activity-image" :src="resolveAssetUrl(item.imageUrl || item.coverImage)" mode="aspectFill" />
              <view class="activity-main">
                <view class="activity-title">{{ item.title || item.name || item.goodsName || '拼团好物' }}</view>
                <view class="muted">{{ item.people || item.groupSize || 2 }}人成团</view>
                <view class="price">{{ item.price || item.groupPrice || '拼团价' }}</view>
              </view>
            </view>
          </view>
          <view v-else class="inline-empty">暂无活动</view>
        </view>

        <view v-else-if="module.moduleType === 'SECKILL'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '秒杀专区' }}</view>
            <view class="muted">{{ module.subTitle || moduleContent(module).timeText || '限时抢购' }}</view>
          </view>
          <view v-if="moduleMarketingItems(module).length" class="activity-list">
            <view v-for="(item, index) in moduleMarketingItems(module)" :key="item.id || index" class="activity-card" @click="goLink(item)">
              <image v-if="item.imageUrl || item.coverImage" class="activity-image" :src="resolveAssetUrl(item.imageUrl || item.coverImage)" mode="aspectFill" />
              <view class="activity-main">
                <view class="activity-title">{{ item.title || item.name || item.goodsName || '秒杀商品' }}</view>
                <view class="muted">{{ item.timeText || '即将开始' }}</view>
                <view class="price">{{ item.price || item.seckillPrice || '秒杀价' }}</view>
              </view>
            </view>
          </view>
          <view v-else class="inline-empty">暂无活动</view>
        </view>

        <view v-else-if="module.moduleType === 'RICH_TEXT'" class="module-section rich-text-module">
          <rich-text v-if="moduleRichText(module)" :nodes="moduleRichText(module)" />
          <view v-else class="inline-empty">暂无内容</view>
        </view>

        <view v-else-if="module.moduleType === 'CONTENT_CARD'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '内容精选' }}</view>
            <view class="muted">{{ module.subTitle || '为你推荐商城动态' }}</view>
          </view>
          <view v-if="moduleItems(module).length" class="content-card-list">
            <view v-for="(item, index) in moduleItems(module)" :key="item.id || index" class="content-card" @click="goLink(item)">
              <image v-if="item.imageUrl || item.coverImage" class="content-image" :src="resolveAssetUrl(item.imageUrl || item.coverImage)" mode="aspectFill" />
              <view class="content-title">{{ item.title || item.name || '内容卡片' }}</view>
              <view class="muted">{{ item.desc || item.summary || '暂无内容' }}</view>
            </view>
          </view>
          <view v-else class="inline-empty">暂无内容</view>
        </view>

        <view v-else-if="module.moduleType === 'FANS_GROWTH'" class="module-section member-panel">
          <view>
            <view class="section-title">{{ module.title || '粉丝福利' }}</view>
            <view class="muted">{{ module.subTitle || moduleContent(module).desc || '关注后解锁更多福利' }}</view>
          </view>
          <view class="button" @click="goLink(moduleContent(module))">{{ moduleContent(module).buttonText || '立即参与' }}</view>
        </view>

        <view v-else-if="module.moduleType === 'LIVE'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '直播推荐' }}</view>
            <view class="muted">{{ module.subTitle || '好物讲解进行中' }}</view>
          </view>
          <view v-if="moduleMarketingItems(module).length" class="live-list">
            <view v-for="(item, index) in moduleMarketingItems(module)" :key="item.id || index" class="live-card" @click="goLink(item)">
              <image v-if="item.imageUrl || item.coverImage" class="live-cover" :src="resolveAssetUrl(item.imageUrl || item.coverImage)" mode="aspectFill" />
              <view class="live-info">
                <view class="activity-title">{{ item.title || item.name || '直播间' }}</view>
                <view class="muted">{{ item.statusText || '即将开放' }}</view>
              </view>
            </view>
          </view>
          <view v-else class="inline-empty">即将开放</view>
        </view>

        <view v-else-if="module.moduleType === 'MEMBER_CARD'" class="module-section member-card">
          <view>
            <view class="section-title">{{ module.title || '会员中心' }}</view>
            <view class="muted">{{ module.subTitle || moduleContent(module).desc || '会员专享权益' }}</view>
          </view>
          <view class="member-badge">{{ moduleContent(module).level || 'VIP' }}</view>
        </view>

        <view v-else-if="module.moduleType === 'CUSTOM_FORM'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '信息收集' }}</view>
            <view class="muted">{{ module.subTitle || '提交需求后客服将联系你' }}</view>
          </view>
          <view v-if="moduleItems(module).length" class="form-field-list">
            <view v-for="(item, index) in moduleItems(module)" :key="item.id || index" class="form-field">{{ item.label || item.name || '表单字段' }}</view>
          </view>
          <view v-else class="inline-empty">暂无内容</view>
        </view>

        <view v-else-if="module.moduleType === 'STORE_SERVICE'" class="module-section">
          <view class="section-head">
            <view class="section-title">{{ module.title || '门店服务' }}</view>
            <view class="muted">{{ module.subTitle || '到店自提、客服咨询与售后服务' }}</view>
          </view>
          <view v-if="moduleItems(module).length" class="service-grid">
            <view v-for="(item, index) in moduleItems(module)" :key="item.id || index" class="service-item" @click="goLink(item)">
              <view class="service-icon">{{ (item.name || item.title || '服').slice(0, 1) }}</view>
              <view class="service-name">{{ item.name || item.title || '门店服务' }}</view>
            </view>
          </view>
          <view v-else class="inline-empty">即将开放</view>
        </view>
      </view>
    </view>

    <view v-if="fallbackHome">
      <view class="home-hero">
        <view>
          <view class="hero-title">深粮多喜商城</view>
          <view class="hero-subtitle">粮油礼盒、米面干货和优选好物一站购齐</view>
        </view>
        <view class="hero-badge">正品保障</view>
      </view>

      <view class="toolbar search-bar">
        <input v-model="keyword" class="input" placeholder="搜索商品、分类" confirm-type="search" @confirm="loadGoods" />
        <view class="button" @click="loadGoods">搜索</view>
      </view>

      <view class="section-head">
        <view class="section-title">推荐商品</view>
      </view>
      <view v-if="goods.length" class="goods-grid">
        <view v-for="item in goods" :key="item.id" class="goods-card" @click="goDetail(item.id)">
          <image class="goods-image" :src="cover(item)" mode="aspectFill" />
          <view class="goods-body">
            <view class="goods-title">{{ item.goodsName || item.name }}</view>
            <view class="goods-meta">{{ goodsMeta(item) }}</view>
            <view class="goods-foot">
              <view class="price">￥{{ formatPrice(item.price) }}</view>
              <view class="goods-action" @click.stop="goDetail(item.id)">详情</view>
            </view>
          </view>
        </view>
      </view>
      <view v-else class="empty-state">
        <view class="empty-title">暂无匹配商品</view>
        <view class="empty-desc">换个关键词，或从分类继续浏览</view>
        <view class="button" @click="loadGoods">重新加载</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { api, resolveAssetUrl } from '@/utils/api'

const keyword = ref('')
const goods = ref([])
const homeModules = ref([])

const fallbackHome = computed(() => homeModules.value.length === 0)

const normalizeList = (data) => data?.records || data?.list || data || []
const cover = (item = {}) => resolveAssetUrl(String(item.images || item.coverImage || item.imageUrl || '').split(',')[0])
const formatPrice = (value) => Number(value || 0).toFixed(2).replace(/\.00$/, '')
const goodsMeta = (item = {}) => {
  if (item.stock !== undefined && item.stock !== null && item.stock !== '') {
    return `库存 ${item.stock}`
  }
  const tags = Array.isArray(item.tags)
    ? item.tags
    : String(item.tags || item.tag || item.label || '').split(',')
  return tags.map((tag) => String(tag).trim()).find(Boolean) || '在售'
}

const supportedModuleTypes = [
  'HERO',
  'VIDEO',
  'BANNER',
  'NOTICE',
  'TITLE_TEXT',
  'IMAGE_AD',
  'DIVIDER',
  'SEARCH_BAR',
  'GOODS_LIST',
  'GOODS_GRID',
  'GOODS_GROUP',
  'CATEGORY_NAV',
  'COUPON',
  'LIMITED_DISCOUNT',
  'GROUP_BUY',
  'SECKILL',
  'RICH_TEXT',
  'CONTENT_CARD',
  'FANS_GROWTH',
  'PERSONAL_RECOMMEND',
  'LIVE',
  'MEMBER_CARD',
  'CUSTOM_FORM',
  'STORE_SERVICE'
]

const isSupportedModuleType = (type) => supportedModuleTypes.includes(type)

const parseModuleContent = (rawContent) => {
  if (!rawContent) {
    return {}
  }
  if (typeof rawContent === 'string') {
    try {
      const parsed = JSON.parse(rawContent)
      return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? parsed : {}
    } catch (error) {
      return {}
    }
  }
  if (typeof rawContent === 'object' && !Array.isArray(rawContent)) {
    return { ...rawContent }
  }
  return {}
}

const normalizeHomeModule = (module = {}) => {
  if (!module || typeof module !== 'object' || !isSupportedModuleType(module.moduleType)) {
    return null
  }
  return {
    ...module,
    __content: parseModuleContent(module.contentJson || module.content || module.config || {})
  }
}

const normalizeHomeModules = (modules) => normalizeList(modules)
  .map(normalizeHomeModule)
  .filter((module) => module && Number(module.status ?? 1) === 1)
  .sort((left, right) => {
    const leftSort = Number(left.sort ?? left.sortNo ?? 0)
    const rightSort = Number(right.sort ?? right.sortNo ?? 0)
    if (leftSort !== rightSort) {
      return leftSort - rightSort
    }
    return Number(left.id ?? 0) - Number(right.id ?? 0)
  })

const moduleContent = (module) => {
  return module && module.__content ? module.__content : parseModuleContent(module?.contentJson || module?.content || module?.config || {})
}

const moduleBanners = (module) => {
  const content = moduleContent(module)
  return content.items?.length ? content.items : [{ title: module.title, imageUrl: content.imageUrl, linkUrl: content.linkUrl }]
}

const moduleCategories = (module) => {
  const content = moduleContent(module)
  return content.items?.length ? content.items : []
}

const moduleItems = (module) => {
  const content = moduleContent(module)
  return Array.isArray(content.items) && content.items.length ? content.items : []
}

const moduleGoods = (module) => {
  const content = moduleContent(module)
  if (Array.isArray(content.goods) && content.goods.length) {
    return content.goods
  }
  if (Array.isArray(content.items) && content.items.length) {
    return content.items
  }
  return goods.value.slice(0, Number(content.limit || 6))
}

const moduleCoupons = (module) => {
  const content = moduleContent(module)
  if (content.coupons?.length) {
    return content.coupons
  }
  return content.items?.length ? content.items : []
}

const moduleMarketingItems = (module) => {
  const content = moduleContent(module)
  if (content.items?.length) {
    return content.items
  }
  if (content.activities?.length) {
    return content.activities
  }
  return content.goods?.length ? content.goods : []
}

const moduleRichText = (module) => {
  const content = moduleContent(module)
  return content.html || content.richText || content.text || ''
}

const loadHomeModules = async () => {
  const data = await api.homeModules().catch(() => [])
  homeModules.value = normalizeHomeModules(data)
}

const loadGoods = async () => {
  const categoryId = uni.getStorageSync('categoryId') || undefined
  const data = await api.goodsList({ page: 1, size: 20, keyword: keyword.value, categoryId, status: 1 })
  uni.removeStorageSync('categoryId')
  goods.value = normalizeList(data)
}

const showInvalidLinkToast = () => {
  uni.showToast({ title: '暂不支持该跳转', icon: 'none' })
}

const isSafeMiniProgramPath = (url = '') => /^\/pages\/[A-Za-z0-9_/-]+(\?[^#\s]*)?$/.test(url)

const goDetail = (id) => {
  if (!id) {
    showInvalidLinkToast()
    return
  }
  uni.navigateTo({ url: `/pages/goods/detail?id=${id}` })
}

const goCategory = (item) => {
  if (!item?.categoryId) {
    showInvalidLinkToast()
    return
  }
  uni.setStorageSync('categoryId', item.categoryId)
  uni.switchTab({ url: '/pages/category/category' })
}

const goLink = (item = {}) => {
  if (item.goodsId) {
    goDetail(item.goodsId)
    return
  }
  if (item.categoryId) {
    goCategory(item)
    return
  }
  if (item.linkUrl && isSafeMiniProgramPath(item.linkUrl)) {
    uni.navigateTo({ url: item.linkUrl })
    return
  }
  showInvalidLinkToast()
}

onShow(() => {
  Promise.all([loadHomeModules(), loadGoods()]).catch(() => {})
})
</script>

<style scoped>
.module-stack {
  display: flex;
  flex-direction: column;
  gap: 22rpx;
}

.home-module {
  width: 100%;
}

.home-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  margin-bottom: 24rpx;
  color: #fff;
  background: linear-gradient(135deg, #df2f2f 0%, #f05a28 100%);
  border-radius: 8rpx;
}

.hero-title {
  font-size: 40rpx;
  font-weight: 800;
}

.hero-subtitle {
  margin-top: 8rpx;
  font-size: 24rpx;
  opacity: 0.9;
}

.hero-badge {
  padding: 10rpx 18rpx;
  color: #df2f2f;
  background: #fff;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.module-video {
  width: 100%;
  height: 360rpx;
  overflow: hidden;
  background: #111827;
  border-radius: 8rpx;
}

.banner-scroll {
  white-space: nowrap;
}

.banner-card {
  display: inline-block;
  width: 680rpx;
  height: 270rpx;
  margin-right: 18rpx;
  overflow: hidden;
  border-radius: 8rpx;
  background: #e5e7eb;
}

.banner-image,
.banner-placeholder {
  width: 100%;
  height: 100%;
}

.banner-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: #16a34a;
  font-size: 36rpx;
  font-weight: 800;
}

.notice-strip {
  display: flex;
  align-items: center;
  gap: 14rpx;
  padding: 16rpx 18rpx;
  background: #fff7ed;
  border: 1rpx solid #fed7aa;
  border-radius: 8rpx;
}

.notice-icon {
  flex-shrink: 0;
  padding: 4rpx 10rpx;
  color: #fff;
  background: #f05a28;
  border-radius: 6rpx;
  font-size: 22rpx;
  font-weight: 700;
}

.notice-text {
  min-width: 0;
  color: #92400e;
  font-size: 24rpx;
  line-height: 34rpx;
}

.category-nav {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18rpx;
  padding: 20rpx;
  background: #fff;
  border-radius: 8rpx;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  min-width: 0;
}

.category-icon {
  width: 92rpx;
  height: 92rpx;
  border-radius: 50%;
  background: #fee2e2;
}

.text-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #df2f2f;
  font-size: 34rpx;
  font-weight: 800;
}

.category-name {
  max-width: 100%;
  overflow: hidden;
  color: #374151;
  font-size: 24rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.module-section {
  padding: 20rpx;
  background: #fff;
  border-radius: 8rpx;
}

.search-bar {
  padding: 16rpx;
  background: #fff;
  border-radius: 8rpx;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}

.search-bar .input {
  flex: 1;
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16rpx;
  margin: 28rpx 0 16rpx;
}

.section-title {
  color: #1f2937;
  font-size: 34rpx;
  font-weight: 800;
}

.goods-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18rpx;
}

.goods-card {
  overflow: hidden;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}

.goods-image {
  width: 100%;
  height: 240rpx;
  background: #eef2f7;
}

.goods-body {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  padding: 18rpx;
}

.goods-title {
  display: -webkit-box;
  height: 76rpx;
  overflow: hidden;
  color: #1f2937;
  font-size: 28rpx;
  font-weight: 700;
  line-height: 38rpx;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.goods-meta {
  overflow: hidden;
  color: #6b7280;
  font-size: 24rpx;
  line-height: 34rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.goods-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10rpx;
}

.goods-action {
  flex-shrink: 0;
  color: #df2f2f;
  font-size: 24rpx;
  font-weight: 700;
}

.title-text-module {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.title-text-desc,
.rich-text-module {
  color: #4b5563;
  font-size: 26rpx;
  line-height: 40rpx;
}

.module-divider {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 8rpx 4rpx;
}

.divider-line {
  flex: 1;
  height: 1rpx;
  background: #e5e7eb;
}

.divider-text {
  flex-shrink: 0;
  color: #9ca3af;
  font-size: 24rpx;
}

.inline-empty {
  padding: 28rpx 20rpx;
  color: #9ca3af;
  background: #f9fafb;
  border: 1rpx dashed #d1d5db;
  border-radius: 8rpx;
  font-size: 26rpx;
  text-align: center;
}

.coupon-list,
.activity-list,
.content-card-list,
.live-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.coupon-card,
.activity-card,
.live-card {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 18rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
}

.coupon-value {
  flex-shrink: 0;
  width: 132rpx;
  color: #df2f2f;
  font-size: 34rpx;
  font-weight: 800;
  text-align: center;
}

.coupon-info,
.activity-main,
.live-info {
  flex: 1;
  min-width: 0;
}

.coupon-title,
.activity-title,
.content-title {
  overflow: hidden;
  color: #1f2937;
  font-size: 28rpx;
  font-weight: 700;
  line-height: 38rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.coupon-action {
  flex-shrink: 0;
  padding: 8rpx 18rpx;
  color: #fff;
  background: #df2f2f;
  border-radius: 999rpx;
  font-size: 24rpx;
}

.activity-image {
  flex-shrink: 0;
  width: 132rpx;
  height: 132rpx;
  background: #eef2f7;
  border-radius: 8rpx;
}

.content-card {
  padding: 18rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
}

.content-image {
  width: 100%;
  height: 220rpx;
  margin-bottom: 14rpx;
  background: #eef2f7;
  border-radius: 8rpx;
}

.member-panel,
.member-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
}

.member-badge {
  flex-shrink: 0;
  padding: 12rpx 20rpx;
  color: #92400e;
  background: #fef3c7;
  border-radius: 8rpx;
  font-size: 28rpx;
  font-weight: 800;
}

.live-cover {
  flex-shrink: 0;
  width: 180rpx;
  height: 110rpx;
  background: #111827;
  border-radius: 8rpx;
}

.form-field-list,
.service-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14rpx;
}

.form-field,
.service-item {
  padding: 18rpx;
  color: #374151;
  background: #f9fafb;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
  font-size: 26rpx;
}

.service-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.service-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 56rpx;
  height: 56rpx;
  color: #df2f2f;
  background: #fee2e2;
  border-radius: 50%;
  font-weight: 800;
}

.service-name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>

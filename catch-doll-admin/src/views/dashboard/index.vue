<template>
  <div class="dashboard">
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :md="6" v-for="item in stats" :key="item.label">
        <el-card shadow="never" class="stat-card">
          <div class="stat-icon" :style="{ color: item.color, background: item.bg }">
            <el-icon :size="22"><component :is="item.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-value">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-note">{{ item.note }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="dashboard-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="item in todoCards" :key="item.label">
        <div class="task-card" :class="{ primary: item.primary }" @click="goOrderQueue(item.orderStatus)">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
          <em>{{ item.note }}</em>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="dashboard-row">
      <el-col :xs="24" :lg="10">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>运营概览</span>
            </div>
          </template>
          <div class="overview">
            <div class="overview-item">
              <span class="overview-label">商品上架率</span>
              <span class="overview-value">{{ goodsOnlineRate }}</span>
            </div>
            <div class="overview-item">
              <span class="overview-label">待确认运费</span>
              <span class="overview-value">{{ pendingFreightConfirmCount }}</span>
            </div>
            <div class="overview-item">
              <span class="overview-label">待确认收款</span>
              <span class="overview-value">{{ pendingCollectionConfirmCount }}</span>
            </div>
            <div class="overview-item">
              <span class="overview-label">退款处理中</span>
              <span class="overview-value">{{ pendingRefundCount }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="14">
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>最新订单</span>
              <el-button text @click="goOrderQueue(null)">查看全部</el-button>
            </div>
          </template>
          <el-table :data="latestOrders" size="small" empty-text="暂无订单数据">
            <el-table-column prop="orderNo" label="订单号" min-width="180" />
            <el-table-column prop="payAmount" label="实付金额" width="100" />
            <el-table-column label="订单状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getOrderTagType(row.orderStatus)" size="small">
                  {{ getOrderStatusText(row.orderStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Goods, List, Shop, User } from '@element-plus/icons-vue'
import { getGoodsList } from '@/api/goods'
import { getOrderList } from '@/api/order'
import { getNoticeList } from '@/api/notice'
import { getDashboardOverview, getDashboardTodo } from '@/api/stat'

const router = useRouter()
const goodsTotal = ref(0)
const goodsOnline = ref(0)
const shopTotal = ref(0)
const userTotal = ref(0)
const orderTotal = ref(0)
const pendingShipmentCount = ref(0)
const pendingCollectionConfirmCount = ref(0)
const pendingFreightConfirmCount = ref(0)
const pendingRefundCount = ref(0)
const pendingShopCount = ref(0)
const activeNoticeCount = ref(0)
const latestOrders = ref([])

const pendingOrderCount = computed(() =>
  pendingShipmentCount.value +
  pendingCollectionConfirmCount.value +
  pendingFreightConfirmCount.value +
  pendingRefundCount.value
)

const stats = computed(() => [
  { label: '商品总数', value: goodsTotal.value, icon: Goods, color: '#ff5a1f', bg: '#fff1e8', note: `上架率 ${goodsOnlineRate.value}` },
  { label: '店铺数量', value: shopTotal.value, icon: Shop, color: '#16a34a', bg: '#eaf8ef', note: `${pendingShopCount.value} 个待审核` },
  { label: '订单总数', value: orderTotal.value, icon: List, color: '#2563eb', bg: '#eaf1ff', note: `${pendingOrderCount.value} 个关键待办` },
  { label: '用户数量', value: userTotal.value, icon: User, color: '#ef4444', bg: '#fff1f2', note: `${activeNoticeCount.value} 条公告生效` }
])

const todoCards = computed(() => [
  { label: '待确认运费', value: pendingFreightConfirmCount.value, orderStatus: 7, note: '商家确认后买家才能继续付款', primary: true },
  { label: '待确认收款', value: pendingCollectionConfirmCount.value, orderStatus: 8, note: '对公凭证需要及时审核' },
  { label: '待发货', value: pendingShipmentCount.value, orderStatus: 1, note: '已付款订单需要尽快履约' },
  { label: '退款中', value: pendingRefundCount.value, orderStatus: 5, note: '售后单需要优先响应' }
])

const goodsOnlineRate = computed(() => {
  if (!goodsTotal.value) return '0%'
  return `${Math.round((goodsOnline.value / goodsTotal.value) * 100)}%`
})

const getRecords = (res) => res?.data?.records || res?.data || []
const getTotal = (res) => Number(res?.data?.total || getRecords(res).length || 0)

const getOrderStatusText = (status) => ({
  0: '待支付',
  1: '待发货',
  2: '待收货',
  3: '已完成',
  4: '已取消',
  5: '退款中',
  6: '已退款',
  7: '待确认运费',
  8: '待确认收款'
}[status] || '未知')

const getOrderTagType = (status) => ({
  0: 'warning',
  1: '',
  2: 'info',
  3: 'success',
  4: 'info',
  5: 'danger',
  6: 'danger',
  7: 'warning',
  8: 'warning'
}[status] || 'info')

const goOrderQueue = (orderStatus) => {
  router.push({ path: '/order', query: orderStatus === null ? {} : { orderStatus } })
}

const loadData = async () => {
  const [overviewRes, todoRes, goodsRes, orderRes, noticeRes] = await Promise.all([
    getDashboardOverview(),
    getDashboardTodo(),
    getGoodsList({ page: 1, size: 999 }),
    getOrderList({ page: 1, size: 8 }),
    getNoticeList()
  ])

  const goodsRecords = getRecords(goodsRes)
  const orderRecords = getRecords(orderRes)
  const noticeRecords = getRecords(noticeRes)
  const todo = todoRes.data || {}

  goodsTotal.value = Number(overviewRes.data?.goodsCount || getTotal(goodsRes))
  goodsOnline.value = Number(overviewRes.data?.onlineGoodsCount || goodsRecords.filter(item => Number(item.status) === 1).length)
  shopTotal.value = Number(overviewRes.data?.shopCount || 0)
  userTotal.value = Number(overviewRes.data?.userCount || 0)
  orderTotal.value = Number(overviewRes.data?.orderCount || getTotal(orderRes))
  pendingShipmentCount.value = Number(todo.pendingShipmentCount || 0)
  pendingCollectionConfirmCount.value = Number(todo.pendingCollectionConfirmCount || 0)
  pendingFreightConfirmCount.value = Number(todo.pendingFreightConfirmCount || 0)
  pendingRefundCount.value = Number(todo.pendingRefundCount || 0)
  pendingShopCount.value = Number(todo.pendingShopCount || 0)
  activeNoticeCount.value = noticeRecords.filter(item => Number(item.status) === 1).length
  latestOrders.value = orderRecords.slice(0, 5)
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.dashboard-row {
  margin-top: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  min-height: 118px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: var(--cd-title);
}

.stat-label {
  margin-top: 4px;
  color: var(--cd-muted);
}

.stat-note {
  margin-top: 6px;
  color: var(--cd-primary);
  font-size: 12px;
}

.task-card {
  min-height: 110px;
  padding: 18px;
  border: 1px solid #ffe0cc;
  border-radius: 8px;
  background: #fff8f3;
  cursor: pointer;
}

.task-card.primary {
  color: #fff;
  background: linear-gradient(135deg, var(--cd-primary), var(--cd-orange));
  border-color: transparent;
}

.task-card span,
.task-card strong,
.task-card em {
  display: block;
}

.task-card span {
  color: inherit;
  font-size: 14px;
}

.task-card strong {
  margin-top: 8px;
  color: inherit;
  font-size: 30px;
  line-height: 1;
}

.task-card em {
  margin-top: 10px;
  color: inherit;
  opacity: 0.78;
  font-style: normal;
  font-size: 13px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.overview {
  display: grid;
  gap: 14px;
}

.overview-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-radius: 8px;
  background: #fff8f3;
}

.overview-label {
  color: var(--cd-muted);
}

.overview-value {
  font-weight: 700;
  color: var(--cd-title);
}
</style>

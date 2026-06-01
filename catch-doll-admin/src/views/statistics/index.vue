<template>
  <div class="statistics">
    <section class="page-head">
      <div>
        <p>运营仪表盘</p>
        <h2>GMV、订单和基础规模趋势</h2>
      </div>
      <div class="head-kpi">累计 GMV ¥{{ gmv }}</div>
    </section>

    <el-row :gutter="16">
      <el-col :span="6" v-for="item in cards" :key="item.label">
        <el-card shadow="hover" class="metric-card">
          <div class="card-note">{{ item.note }}</div>
          <div class="card-value">{{ item.value }}</div>
          <div class="card-label">{{ item.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="statistics-trend">
      <template #header>近 7 天交易趋势</template>
      <el-table :data="trend" border>
        <el-table-column prop="date" label="日期" />
        <el-table-column prop="orderCount" label="支付订单数" />
        <el-table-column prop="gmv" label="GMV" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getDashboardOverview, getDashboardTrend } from '@/api/stat'

const goodsTotal = ref(0)
const orderTotal = ref(0)
const shopTotal = ref(0)
const userTotal = ref(0)
const gmv = ref(0)
const trend = ref([])

const cards = computed(() => [
  { label: '累计 GMV', value: `¥${gmv.value}`, note: '核心交易额' },
  { label: '订单总数', value: orderTotal.value, note: '交易活跃度' },
  { label: '商品总数', value: goodsTotal.value, note: '供给规模' },
  { label: '店铺总数', value: shopTotal.value, note: '商家覆盖' },
  { label: '用户总数', value: userTotal.value, note: '买家规模' }
])

const loadData = async () => {
  const [overviewRes, trendRes] = await Promise.all([
    getDashboardOverview(),
    getDashboardTrend()
  ])
  goodsTotal.value = Number(overviewRes.data?.goodsCount || 0)
  orderTotal.value = Number(overviewRes.data?.orderCount || 0)
  shopTotal.value = Number(overviewRes.data?.shopCount || 0)
  userTotal.value = Number(overviewRes.data?.userCount || 0)
  gmv.value = overviewRes.data?.gmv || 0
  trend.value = trendRes.data || []
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.statistics-trend { margin-top: 16px; }
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 22px;
  margin-bottom: 16px;
  background: linear-gradient(135deg, #fff7f2 0%, #fff 70%);
  border: 1px solid #ffe2d4;
  border-radius: 8px;
}

.page-head p {
  margin-bottom: 6px;
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.page-head h2 {
  margin: 0;
  color: var(--cd-title);
  font-size: 20px;
}

.head-kpi {
  color: var(--cd-primary);
  font-size: 22px;
  font-weight: 800;
}

.metric-card {
  min-height: 126px;
}

.card-note {
  color: var(--cd-muted);
  font-size: 12px;
}

.card-value {
  margin-top: 10px;
  font-size: 28px;
  font-weight: 800;
  color: var(--cd-title);
}

.card-label {
  margin-top: 6px;
  color: #6b7280;
}
</style>

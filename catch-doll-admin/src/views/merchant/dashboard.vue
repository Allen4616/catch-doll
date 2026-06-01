<template>
  <div>
    <el-alert v-if="!shop" title="当前账号尚未绑定店铺或店铺资料加载失败" type="warning" :closable="false" />
    <div v-else class="shop-card">
      <div>
        <span>商家工作台</span>
        <h3>{{ shop.shopName }}</h3>
        <p>联系人：{{ shop.contactName || shop.contactPhone || '-' }}</p>
      </div>
      <el-tag :type="shop.auditStatus === 1 ? 'success' : 'warning'">{{ auditText[shop.auditStatus] || '-' }}</el-tag>
    </div>

    <el-row :gutter="16" class="cards">
      <el-col :xs="24" :sm="12" :md="6" v-for="item in cards" :key="item.label">
        <el-card shadow="never" class="metric-card">
          <div class="value">{{ item.value }}</div>
          <div class="label">{{ item.label }}</div>
          <div class="note">{{ item.note }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getMerchantDashboard } from '@/api/merchant'
import { useMerchantShop } from './shared'

const { shop, loadShop } = useMerchantShop()
const dashboard = ref({})
const auditText = { 0: '待审核', 1: '已通过', 2: '已拒绝' }

const cards = computed(() => [
  { label: '今日 GMV', value: `¥${dashboard.value.todayGmv || 0}`, note: '今日成交额' },
  { label: '待发货订单', value: dashboard.value.pendingShipmentCount || 0, note: '优先履约' },
  { label: '待处理售后', value: dashboard.value.pendingRefundCount || 0, note: '及时响应' },
  { label: '账户余额', value: `¥${dashboard.value.accountBalance || 0}`, note: '可提现余额' }
])

onMounted(async () => {
  const currentShop = await loadShop()
  if (!currentShop) return
  const res = await getMerchantDashboard(currentShop.id)
  dashboard.value = res.data || {}
})
</script>

<style scoped>
.cards { margin-top: 16px; }
.shop-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  border-radius: 8px;
  color: #fff;
  background: linear-gradient(135deg, var(--cd-primary), var(--cd-orange));
  box-shadow: var(--cd-shadow);
}

.shop-card span {
  font-size: 13px;
  opacity: 0.86;
}

.shop-card h3 {
  margin: 8px 0 6px;
  font-size: 24px;
}

.shop-card p {
  margin: 0;
  opacity: 0.86;
}

.metric-card {
  min-height: 118px;
}

.value { font-size: 28px; font-weight: 800; color: var(--cd-title); }
.label { margin-top: 6px; color: var(--cd-muted); }
.note { margin-top: 8px; color: var(--cd-primary); font-size: 12px; }
</style>

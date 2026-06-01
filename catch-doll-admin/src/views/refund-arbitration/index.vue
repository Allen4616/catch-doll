<template>
  <div class="page">
    <section class="risk-hero">
      <div>
        <p class="eyebrow">售后仲裁台</p>
        <h2>优先处理平台介入和高金额退款</h2>
        <p>退款金额、凭证、商家备注和仲裁动作集中展示，降低误判成本。</p>
      </div>
      <el-button type="primary" :icon="Refresh" @click="loadData">刷新</el-button>
    </section>

    <section class="audit-summary">
      <button
        v-for="item in summaryCards"
        :key="item.status"
        class="audit-card"
        :class="{ active: query.status === item.status }"
        type="button"
        @click="setStatus(item.status)"
      >
        <span>{{ item.label }}</span>
        <strong>{{ item.count }}</strong>
        <em>{{ item.note }}</em>
      </button>
    </section>

    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <el-select v-model="query.status" clearable placeholder="全部状态" style="width: 180px" @change="loadData">
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-button @click="setStatus(undefined)">全部售后</el-button>
      </div>
    </el-card>

    <el-table :data="tableData" border v-loading="loading">
      <el-table-column label="订单与责任方" min-width="240">
        <template #default="{ row }">
          <div class="strong-text">{{ row.orderNo }}</div>
          <div class="muted-text">店铺 #{{ row.shopId }} · 用户 #{{ row.userId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="退款金额" width="150">
        <template #default="{ row }">
          <div class="amount">¥{{ row.refundAmount || 0 }}</div>
        </template>
      </el-table-column>
      <el-table-column label="原因与凭证" min-width="260">
        <template #default="{ row }">
          <div class="strong-text">{{ row.refundReason || '-' }}</div>
          <div class="voucher-text">{{ row.images || '暂无凭证' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="150">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)" effect="light">{{ refundStatusText[row.status] || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="handleRemark" label="商家备注" min-width="160" show-overflow-tooltip />
      <el-table-column prop="adminRemark" label="仲裁备注" min-width="160" show-overflow-tooltip />
      <el-table-column label="风险动作" width="190" fixed="right">
        <template #default="{ row }">
          <div class="action-cell">
            <el-button v-if="[2, 4].includes(row.status)" type="success" @click="arbitrate(row, 1)">通过退款</el-button>
            <el-button v-if="[2, 4].includes(row.status)" type="danger" plain @click="arbitrate(row, 2)">拒绝退款</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { ElMessageBox } from 'element-plus/es/components/message-box/index.mjs'
import { Refresh } from '@element-plus/icons-vue'
import { arbitrateRefund, getAdminRefundList } from '@/api/refund'
import { refundStatusText } from '@/views/merchant/shared'

const statusOptions = Object.entries(refundStatusText).map(([value, label]) => ({
  value: Number(value),
  label
}))
const query = reactive({ status: undefined })
const tableData = ref([])
const loading = ref(false)

const countByStatus = (status) => tableData.value.filter(item => Number(item.status) === status).length
const summaryCards = computed(() => [
  { label: '商家拒绝', status: 2, count: countByStatus(2), note: '需平台判断' },
  { label: '平台仲裁中', status: 4, count: countByStatus(4), note: '当前处理重点' },
  { label: '退款完成', status: 5, count: countByStatus(5), note: '结果回看' }
])

const statusTag = (status) => ({
  0: 'info',
  1: 'warning',
  2: 'danger',
  3: 'success',
  4: 'warning',
  5: 'success',
  6: 'danger'
}[status] || 'info')

const setStatus = (status) => {
  query.status = status
  loadData()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminRefundList({ page: 1, size: 100, status: query.status })
    tableData.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

const arbitrate = async (row, action) => {
  const { value } = await ElMessageBox.prompt('请输入仲裁备注', action === 1 ? '仲裁通过' : '仲裁拒绝', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputValue: action === 1 ? '平台仲裁通过' : '平台仲裁拒绝'
  })
  await arbitrateRefund({ id: row.id, action, remark: value })
  ElMessage.success('仲裁结果已提交')
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page {
  min-width: 0;
}

.risk-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 22px 24px;
  margin-bottom: 16px;
  border: 1px solid #ffe2d4;
  border-radius: 8px;
  background: linear-gradient(135deg, #fff7f2 0%, #fff 72%);
}

.eyebrow {
  margin-bottom: 6px;
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.risk-hero h2 {
  margin: 0 0 8px;
  color: var(--cd-title);
  font-size: 22px;
}

.risk-hero p {
  color: var(--cd-muted);
  font-size: 13px;
}

.audit-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 16px;
}

.audit-card {
  padding: 16px;
  text-align: left;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
  cursor: pointer;
}

.audit-card.active {
  border-color: var(--cd-primary);
  box-shadow: 0 8px 24px rgba(255, 90, 31, 0.14);
}

.audit-card span {
  color: var(--cd-text);
  font-weight: 700;
}

.audit-card strong {
  display: block;
  margin: 8px 0;
  color: var(--cd-title);
  font-size: 28px;
}

.audit-card em {
  color: var(--cd-muted);
  font-size: 12px;
  font-style: normal;
}

.toolbar-card {
  margin-bottom: 16px;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.amount {
  color: var(--cd-danger);
  font-size: 20px;
  font-weight: 800;
}

.strong-text {
  color: var(--cd-title);
  font-weight: 700;
}

.muted-text,
.voucher-text {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
}

.voucher-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.action-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.action-cell .el-button {
  margin-left: 0;
}
</style>

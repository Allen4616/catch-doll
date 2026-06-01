<template>
  <div class="page">
    <section class="risk-hero">
      <div>
        <p class="eyebrow">资金审核台</p>
        <h2>提现申请按风险和打款状态处理</h2>
        <p>优先看待审核、待打款和失败回退，金额与银行信息集中展示。</p>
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
        <el-button @click="setStatus(undefined)">全部申请</el-button>
      </div>
    </el-card>

    <el-table :data="tableData" border v-loading="loading" row-class-name="risk-row">
      <el-table-column prop="id" label="提现ID" width="90" />
      <el-table-column label="店铺与收款账户" min-width="250">
        <template #default="{ row }">
          <div class="strong-text">店铺 #{{ row.shopId }}</div>
          <div class="muted-text">{{ row.accountName || '-' }} · {{ row.bankName || '-' }}</div>
          <div class="muted-text">{{ row.bankAccount || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="金额" width="190">
        <template #default="{ row }">
          <div class="amount">¥{{ row.actualAmount || row.amount || 0 }}</div>
          <div class="muted-text">申请 ¥{{ row.amount || 0 }} · 手续费 ¥{{ row.fee || 0 }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="130">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)" effect="light">{{ statusText[row.status] || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <div class="action-cell">
            <el-button v-if="row.status === 0" type="success" @click="audit(row, true)">通过</el-button>
            <el-button v-if="row.status === 0" type="danger" plain @click="audit(row, false)">拒绝</el-button>
            <el-button v-if="row.status === 1" type="primary" @click="markPaid(row)">确认已打款</el-button>
            <el-button v-if="[1, 3].includes(row.status)" type="warning" plain @click="markFailed(row)">打款失败</el-button>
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
import {
  auditMerchantWithdraw,
  confirmMerchantWithdrawPaid,
  getAdminWithdrawList,
  markMerchantWithdrawFailed
} from '@/api/merchant'

const statusText = {
  0: '待审核',
  1: '待打款',
  2: '已拒绝',
  3: '已打款',
  4: '打款失败'
}
const statusOptions = Object.entries(statusText).map(([value, label]) => ({
  value: Number(value),
  label
}))
const query = reactive({ status: undefined })
const tableData = ref([])
const loading = ref(false)

const countByStatus = (status) => tableData.value.filter(item => Number(item.status) === status).length
const summaryCards = computed(() => [
  { label: '待审核', status: 0, count: countByStatus(0), note: '先判断可提现' },
  { label: '待打款', status: 1, count: countByStatus(1), note: '资金出款队列' },
  { label: '打款失败', status: 4, count: countByStatus(4), note: '需回看原因' }
])

const statusTag = (status) => ({
  0: 'warning',
  1: 'primary',
  2: 'danger',
  3: 'success',
  4: 'danger'
}[status] || 'info')

const setStatus = (status) => {
  query.status = status
  loadData()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAdminWithdrawList({ page: 1, size: 100, status: query.status })
    tableData.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

const promptRemark = async (title, value) => {
  const result = await ElMessageBox.prompt('请输入处理备注', title, {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputValue: value
  })
  return result.value
}

const audit = async (row, approved) => {
  const remark = await promptRemark(approved ? '审核通过' : '审核拒绝', approved ? '提现审核通过' : '提现审核拒绝')
  await auditMerchantWithdraw({ withdrawId: row.id, approved, remark })
  ElMessage.success('审核结果已提交')
  loadData()
}

const markPaid = async (row) => {
  const remark = await promptRemark('确认打款', '提现已打款')
  await confirmMerchantWithdrawPaid({ withdrawId: row.id, remark })
  ElMessage.success('打款状态已更新')
  loadData()
}

const markFailed = async (row) => {
  const remark = await promptRemark('打款失败', '提现打款失败')
  await markMerchantWithdrawFailed({ withdrawId: row.id, remark })
  ElMessage.success('资金已回退')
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
  color: var(--cd-primary);
  font-size: 20px;
  font-weight: 800;
}

.strong-text {
  color: var(--cd-title);
  font-weight: 700;
}

.muted-text {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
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

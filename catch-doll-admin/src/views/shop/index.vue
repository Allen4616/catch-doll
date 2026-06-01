<template>
  <div class="shop-page">
    <section class="audit-hero">
      <div>
        <p class="eyebrow">商家入驻</p>
        <h2>店铺审核工作台</h2>
        <p class="hero-desc">集中处理店铺资料、联系方式和结算信息，优先完成待审核申请。</p>
      </div>
      <div class="hero-metrics">
        <div class="metric-card highlight">
          <span>待审核</span>
          <strong>{{ auditSummary.pending }}</strong>
        </div>
        <div class="metric-card">
          <span>本页店铺</span>
          <strong>{{ tableData.length }}</strong>
        </div>
      </div>
    </section>

    <el-card class="filter-card" shadow="never">
      <div class="toolbar">
        <el-input v-model="searchParams.keyword" clearable placeholder="搜索店铺名称" style="width: 240px" @change="handleSearch" />
        <el-select v-model="searchParams.auditStatus" clearable placeholder="审核状态" style="width: 150px" @change="handleSearch">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
        </el-select>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="tableData" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="店铺信息" min-width="220">
        <template #default="{ row }">
          <div class="shop-cell">
            <div class="shop-avatar">{{ (row.shopName || '店').slice(0, 1) }}</div>
            <div>
              <div class="shop-name">{{ row.shopName || '-' }}</div>
              <div class="shop-desc">{{ row.shopDesc || '暂无店铺简介' }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="contactPhone" label="联系电话" width="140" />
      <el-table-column label="审核状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getAuditTagType(row.auditStatus)">
            {{ getAuditStatusText(row.auditStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="auditTime" label="审核时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link :loading="actionLoading" @click="handleDetail(row)">详情</el-button>
          <el-button v-if="row.auditStatus === 0" type="success" link :loading="actionLoading" @click="handleAudit(row, 1)">通过</el-button>
          <el-button v-if="row.auditStatus === 0" type="danger" link :loading="actionLoading" @click="handleAudit(row, 2)">拒绝</el-button>
        </template>
      </el-table-column>
      </el-table>
    </el-card>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <el-drawer v-model="detailVisible" title="店铺详情" size="560px">
      <div v-if="detailData" class="drawer-content">
        <div class="drawer-shop-card">
          <div class="shop-avatar large">{{ (detailData.shopName || '店').slice(0, 1) }}</div>
          <div>
            <h3>{{ detailData.shopName || '-' }}</h3>
            <el-tag :type="getAuditTagType(detailData.auditStatus)">
              {{ getAuditStatusText(detailData.auditStatus) }}
            </el-tag>
          </div>
        </div>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="联系人电话">{{ detailData.contactPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核备注">{{ detailData.auditRemark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="店铺描述">{{ detailData.shopDesc || '-' }}</el-descriptions-item>
          <el-descriptions-item label="银行卡号">{{ detailData.bankAccount || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开户行">{{ detailData.bankName || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { ElMessageBox } from 'element-plus/es/components/message-box/index.mjs'
import { auditShop, getShopDetail, getShopList } from '@/api/shop'

const tableData = ref([])
const loading = ref(false)
const actionLoading = ref(false)
const detailVisible = ref(false)
const detailData = ref(null)
const searchParams = reactive({
  keyword: '',
  auditStatus: null
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const auditSummary = computed(() => ({
  pending: tableData.value.filter((item) => Number(item.auditStatus) === 0).length
}))

const getAuditStatusText = (status) => {
  const map = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  }
  return map[status] || '未知'
}

const getAuditTagType = (status) => {
  const map = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return map[status] || 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getShopList({
      page: pagination.page,
      size: pagination.size,
      ...searchParams
    })

    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (error) {
    tableData.value = []
    pagination.total = 0
    throw error
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData().catch(() => {})
}

const handleDetail = async (row) => {
  actionLoading.value = true
  try {
    const res = await getShopDetail(row.id)
    detailData.value = res.data || row
    detailVisible.value = true
  } finally {
    actionLoading.value = false
  }
}

const handleAudit = async (row, status) => {
  const actionText = status === 1 ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确认${actionText}店铺“${row.shopName}”的入驻申请吗？`, '审核确认', {
    type: 'warning'
  })
  actionLoading.value = true
  try {
    await auditShop({ id: row.id, auditStatus: status, auditRemark: '' })
    ElMessage.success(`已${actionText}`)
    await loadData()
  } finally {
    actionLoading.value = false
  }
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.shop-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.audit-hero {
  display: flex;
  align-items: stretch;
  justify-content: space-between;
  gap: 24px;
  padding: 24px;
  color: #fff;
  background: linear-gradient(135deg, #ff5a1f 0%, #ff8a3d 100%);
  border-radius: var(--cd-radius);
  box-shadow: var(--cd-shadow);
}

.eyebrow {
  margin-bottom: 8px;
  font-size: 13px;
  font-weight: 600;
  opacity: 0.86;
}

.audit-hero h2 {
  margin: 0;
  font-size: 24px;
  line-height: 1.25;
}

.hero-desc {
  margin-top: 8px;
  color: rgba(255, 255, 255, 0.86);
}

.hero-metrics {
  display: grid;
  grid-template-columns: repeat(2, 120px);
  gap: 12px;
}

.metric-card {
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-height: 92px;
  padding: 16px;
  color: var(--cd-title);
  background: rgba(255, 255, 255, 0.92);
  border-radius: var(--cd-radius);
}

.metric-card span {
  color: var(--cd-muted);
  font-size: 13px;
}

.metric-card strong {
  margin-top: 8px;
  font-size: 28px;
  color: var(--cd-primary);
}

.filter-card,
.table-card {
  border: 0;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.shop-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.shop-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 40px;
  width: 40px;
  height: 40px;
  color: #fff;
  font-weight: 700;
  background: var(--cd-primary);
  border-radius: var(--cd-radius);
}

.shop-avatar.large {
  flex-basis: 56px;
  width: 56px;
  height: 56px;
  font-size: 22px;
}

.shop-name {
  color: var(--cd-title);
  font-weight: 600;
}

.shop-desc {
  max-width: 360px;
  margin-top: 4px;
  overflow: hidden;
  color: var(--cd-muted);
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.drawer-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.drawer-shop-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  background: #fff8f3;
  border: 1px solid #ffd7c2;
  border-radius: var(--cd-radius);
}

.drawer-shop-card h3 {
  margin: 0 0 8px;
  color: var(--cd-title);
}

@media (max-width: 900px) {
  .audit-hero {
    flex-direction: column;
  }

  .hero-metrics {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>

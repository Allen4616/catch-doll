<template>
  <div class="merchant-cert-page">
    <section class="page-banner">
      <div>
        <p>商品验机</p>
        <h2>认证申请记录</h2>
        <span>查看商品认证进度、验机要求和平台审核备注。</span>
      </div>
      <div class="banner-count">
        <strong>{{ tableData.length }}</strong>
        <span>本页申请</span>
      </div>
    </section>

    <el-card class="table-card" shadow="never">
      <el-table :data="tableData" border>
      <el-table-column label="申请信息" min-width="220">
        <template #default="{ row }">
          <div class="apply-cell">
            <div class="apply-no">{{ row.applyNo || '-' }}</div>
            <div class="apply-meta">商品ID {{ row.goodsId || '-' }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="goodsId" label="商品ID" width="90" />
      <el-table-column label="认证类型" width="120">
        <template #default="{ row }">
          <el-tag effect="plain">{{ getTypeText(row.certificationType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ statusText[row.status] || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="inspectionRequirements" label="验机要求" min-width="180" />
      <el-table-column prop="auditRemark" label="审核备注" min-width="160" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getCertificationList } from '@/api/certification'

const tableData = ref([])
const statusText = { 0: '待分配', 1: '待验机', 2: '待审核', 3: '已通过', 4: '已拒绝' }
const getStatusType = (status) => ({ 0: 'warning', 1: 'info', 2: 'warning', 3: 'success', 4: 'danger' }[status] || 'info')
const getTypeText = (type) => (type === 2 ? '线下实物' : '线上视频')

onMounted(async () => {
  const res = await getCertificationList({ page: 1, size: 100 })
  tableData.value = res.data?.records || []
})
</script>

<style scoped>
.merchant-cert-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.page-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 22px 24px;
  color: #fff;
  background: linear-gradient(135deg, #ff5a1f 0%, #ff8a3d 100%);
  border-radius: var(--cd-radius);
  box-shadow: var(--cd-shadow);
}

.page-banner p {
  margin-bottom: 8px;
  font-size: 13px;
  font-weight: 700;
  opacity: 0.9;
}

.page-banner h2 {
  margin: 0 0 8px;
  font-size: 24px;
}

.page-banner span {
  color: rgba(255, 255, 255, 0.86);
}

.banner-count {
  min-width: 120px;
  padding: 14px 18px;
  text-align: center;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: var(--cd-radius);
}

.banner-count strong {
  display: block;
  font-size: 28px;
}

.table-card {
  border: 0;
}

.apply-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.apply-no {
  color: var(--cd-title);
  font-weight: 600;
}

.apply-meta {
  color: var(--cd-muted);
  font-size: 12px;
}
</style>

<template>
  <div class="public-transfer-page">
    <div class="task-banner">
      <div>
        <span class="task-label">对公收款工作台</span>
        <h3>待确认收款订单</h3>
        <p>核对凭证、金额和备注后再确认收款，拒绝时需填写明确原因。</p>
      </div>
      <strong>{{ tableData.length }}</strong>
    </div>

    <el-table :data="tableData" border class="transfer-table">
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="userId" label="用户ID" width="90" />
      <el-table-column prop="shopId" label="商家ID" width="90" />
      <el-table-column label="待确认金额" width="130">
        <template #default="{ row }">
          <span class="price">¥{{ row.transferAmount || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="voucherUrl" label="支付凭证" min-width="180" show-overflow-tooltip />
      <el-table-column prop="voucherRemark" label="凭证备注" min-width="160" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="success" @click="handleAudit(row, true)">确认收款</el-button>
          <el-button link type="danger" @click="handleAudit(row, false)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { ElMessageBox } from 'element-plus/es/components/message-box/index.mjs'
import { auditPublicTransfer, getPublicTransferList } from '@/api/publicTransfer'

const tableData = ref([])

const loadData = async () => {
  const res = await getPublicTransferList({ page: 1, size: 100, status: 0 })
  tableData.value = res.data?.records || []
}

const handleAudit = async (row, approved) => {
  const remark = approved
    ? '对公转账审核通过'
    : (await ElMessageBox.prompt('请输入拒绝原因', '拒绝对公转账', {
        confirmButtonText: '提交',
        cancelButtonText: '取消',
        inputValue: '未收到有效款项'
      })).value
  await auditPublicTransfer(row.id, approved, remark)
  ElMessage.success(approved ? '已确认收款' : '已拒绝收款')
  loadData().catch(() => {})
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.task-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 22px;
  color: #fff;
  border-radius: 8px;
  background: linear-gradient(135deg, var(--cd-primary), var(--cd-orange));
  box-shadow: var(--cd-shadow);
}

.task-label {
  display: inline-flex;
  margin-bottom: 8px;
  padding: 4px 10px;
  border: 1px solid rgba(255, 255, 255, 0.34);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  font-size: 12px;
}

.task-banner h3 {
  margin: 0 0 6px;
  font-size: 22px;
}

.task-banner p {
  margin: 0;
  color: rgba(255, 255, 255, 0.86);
}

.task-banner strong {
  font-size: 42px;
  line-height: 1;
}

.transfer-table {
  margin-top: 16px;
}

.price {
  color: var(--cd-primary);
  font-weight: 800;
}
</style>

<template>
  <div>
    <el-table :data="tableData" border>
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="refundReason" label="原因" min-width="160" />
      <el-table-column prop="refundAmount" label="金额" width="100" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">{{ refundStatusText[row.status] || '-' }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" link type="success" @click="handle(row, 1)">同意</el-button>
          <el-button v-if="row.status === 0" link type="danger" @click="handle(row, 2)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { getMerchantRefundList } from '@/api/merchant'
import { handleMerchantRefund } from '@/api/refund'
import { refundStatusText, useMerchantShop } from './shared'

const { loadShop } = useMerchantShop()
const shopId = ref(null)
const tableData = ref([])

const loadData = async () => {
  const res = await getMerchantRefundList({ shopId: shopId.value, page: 1, size: 100 })
  tableData.value = res.data?.records || []
}

const handle = async (row, action) => {
  await handleMerchantRefund({ id: row.id, action, remark: action === 1 ? '商家同意退款' : '商家拒绝退款' })
  ElMessage.success('已处理')
  loadData()
}

onMounted(async () => {
  const shop = await loadShop()
  if (!shop) return
  shopId.value = shop.id
  loadData()
})
</script>

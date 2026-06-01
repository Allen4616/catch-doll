<template>
  <div>
    <el-table :data="tableData" border>
      <el-table-column prop="goodsName" label="商品" min-width="180" />
      <el-table-column prop="price" label="价格" width="100" />
      <el-table-column prop="stock" label="库存" width="90" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">{{ statusText[row.status] || '-' }}</template>
      </el-table-column>
      <el-table-column prop="certificationLabel" label="认证标签" width="140" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getMerchantGoodsList } from '@/api/merchant'
import { useMerchantShop } from './shared'

const { loadShop } = useMerchantShop()
const tableData = ref([])
const statusText = { 0: '待审核', 1: '已上架', 2: '已下架', 3: '已拒绝' }

onMounted(async () => {
  const shop = await loadShop()
  if (!shop) return
  const res = await getMerchantGoodsList({ shopId: shop.id, page: 1, size: 100 })
  tableData.value = res.data?.records || []
})
</script>

<template>
  <div class="merchant-orders">
    <div class="page-tip">
      <div>
        <h3>订单履约</h3>
        <p>优先处理待确认运费和待发货订单，保持交易链路顺畅。</p>
      </div>
      <span>{{ pendingFreightCount }} 个待确认运费 / {{ pendingShipCount }} 个待发货</span>
    </div>

    <el-table :data="tableData" border class="orders-table">
      <el-table-column prop="orderNo" label="订单号" min-width="180" />
      <el-table-column prop="goodsName" label="商品" min-width="160" />
      <el-table-column label="实付" width="110">
        <template #default="{ row }">
          <span class="price">￥{{ row.payAmount || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="运费" width="110">
        <template #default="{ row }">
          <span>￥{{ row.freight || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="130">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.orderStatus)">{{ orderStatusText[row.orderStatus] || '-' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="receiverName" label="收货人" width="110" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button v-if="row.orderStatus === 7" type="warning" size="small" @click="openFreight(row)">确认运费</el-button>
          <el-button v-else-if="row.orderStatus === 1" type="primary" size="small" @click="openShip(row)">发货</el-button>
          <span v-else class="muted-action">无需处理</span>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="freightVisible" title="确认订单运费" width="420px">
      <el-form :model="freightForm" label-width="90px">
        <el-form-item label="运费金额">
          <el-input-number v-model="freightForm.freightAmount" :min="0" :precision="2" :step="10" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="freightForm.remark" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="freightVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFreight">确认运费</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="shipVisible" title="订单发货" width="420px">
      <el-form :model="shipForm" label-width="90px">
        <el-form-item label="物流公司"><el-input v-model="shipForm.shipCompany" /></el-form-item>
        <el-form-item label="物流单号"><el-input v-model="shipForm.shipNo" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { getMerchantOrderList } from '@/api/merchant'
import { confirmFreight, shipOrder } from '@/api/order'
import { orderStatusText, useMerchantShop } from './shared'

const { loadShop } = useMerchantShop()
const shopId = ref(null)
const tableData = ref([])
const currentOrder = ref(null)
const shipVisible = ref(false)
const freightVisible = ref(false)
const shipForm = reactive({ shipCompany: '', shipNo: '' })
const freightForm = reactive({ freightAmount: 0, remark: '' })
const pendingShipCount = computed(() => tableData.value.filter(item => Number(item.orderStatus) === 1).length)
const pendingFreightCount = computed(() => tableData.value.filter(item => Number(item.orderStatus) === 7).length)

const loadData = async () => {
  const res = await getMerchantOrderList({ shopId: shopId.value, page: 1, size: 100 })
  tableData.value = res.data?.records || []
}

const statusTagType = (status) => {
  if (status === 7) return 'warning'
  if (status === 1) return 'success'
  return 'info'
}

const openFreight = (row) => {
  currentOrder.value = row
  freightForm.freightAmount = Number(row.freight || 0)
  freightForm.remark = ''
  freightVisible.value = true
}

const submitFreight = async () => {
  await confirmFreight(currentOrder.value.id, {
    freightAmount: freightForm.freightAmount,
    remark: freightForm.remark
  })
  ElMessage.success('运费已确认')
  freightVisible.value = false
  loadData()
}

const openShip = (row) => {
  currentOrder.value = row
  shipForm.shipCompany = ''
  shipForm.shipNo = ''
  shipVisible.value = true
}

const submitShip = async () => {
  await shipOrder(currentOrder.value.id, shipForm)
  ElMessage.success('已发货')
  shipVisible.value = false
  loadData()
}

onMounted(async () => {
  const shop = await loadShop()
  if (!shop) return
  shopId.value = shop.id
  loadData()
})
</script>

<style scoped>
.page-tip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 18px;
  color: #fff;
  border-radius: 8px;
  background: linear-gradient(135deg, var(--cd-primary), var(--cd-orange));
  box-shadow: var(--cd-shadow);
}

.page-tip h3 {
  margin: 0 0 6px;
  font-size: 20px;
}

.page-tip p {
  margin: 0;
  opacity: 0.86;
}

.page-tip span {
  font-weight: 800;
}

.orders-table {
  background: #fff;
}

.price {
  color: var(--cd-primary);
  font-weight: 800;
}

.muted-action {
  color: var(--cd-muted);
  font-size: 13px;
}
</style>

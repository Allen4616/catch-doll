<template>
  <div class="order-page">
    <div class="priority-panel">
      <button
        v-for="item in priorityTabs"
        :key="item.label"
        class="priority-card"
        :class="{ active: searchParams.orderStatus === item.value }"
        @click="setOrderStatus(item.value)"
      >
        <span>{{ item.label }}</span>
        <strong>{{ item.count }}</strong>
        <em>{{ item.note }}</em>
      </button>
    </div>

    <div class="status-tabs">
      <button
        v-for="item in statusTabs"
        :key="item.label"
        class="status-tab"
        :class="{ active: searchParams.orderStatus === item.value }"
        @click="setOrderStatus(item.value)"
      >
        {{ item.label }}
      </button>
    </div>

    <div class="toolbar">
      <el-select v-model="searchParams.orderStatus" clearable placeholder="订单状态" style="width: 160px" @change="handleSearch">
        <el-option label="待支付" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="待收货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
        <el-option label="退款中" :value="5" />
        <el-option label="已退款" :value="6" />
        <el-option label="待确认运费" :value="7" />
        <el-option label="待确认收款" :value="8" />
      </el-select>
    </div>

    <el-table :data="tableData" border class="order-table">
      <el-table-column label="订单" min-width="210">
        <template #default="{ row }">
          <div class="order-no">{{ row.orderNo }}</div>
          <div class="order-sub">用户 {{ row.userId }} · 店铺 {{ row.shopId }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="totalAmount" label="订单金额" width="110" />
      <el-table-column label="实付金额" width="120">
        <template #default="{ row }">
          <span class="price">¥{{ row.payAmount || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="freight" label="运费" width="100" />
      <el-table-column label="支付方式" width="120">
        <template #default="{ row }">
          {{ getPayTypeText(row.payType) }}
        </template>
      </el-table-column>
      <el-table-column label="订单状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getOrderTagType(row.orderStatus)">
            {{ getOrderStatusText(row.orderStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="收货信息" min-width="160">
        <template #default="{ row }">
          <div class="receiver">{{ row.receiverName || '-' }}</div>
          <div class="order-sub">{{ row.receiverPhone || '-' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="loadData"
      />
    </div>

    <el-drawer v-model="detailVisible" title="订单详情" size="620px">
      <el-descriptions v-if="detailData" :column="1" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">{{ getOrderStatusText(detailData.orderStatus) }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">{{ detailData.totalAmount || '-' }}</el-descriptions-item>
        <el-descriptions-item label="优惠抵扣">{{ detailData.discountAmount || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">{{ detailData.payAmount || '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ getPayTypeText(detailData.payType) }}</el-descriptions-item>
        <el-descriptions-item label="运费">{{ detailData.freight || '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付状态">{{ getPayStatusText(detailData.payStatus) }}</el-descriptions-item>
        <el-descriptions-item label="对公状态">{{ getPublicTransferStateText(detailData) }}</el-descriptions-item>
        <el-descriptions-item label="支付凭证">{{ detailData.payVoucherUrl || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detailData.receiverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.receiverPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货地址">{{ detailData.receiverAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单备注">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="drawer-section">
        <div class="drawer-title">商品明细</div>
        <el-table :data="detailItems" size="small" border empty-text="暂无商品明细">
          <el-table-column prop="goodsName" label="商品名称" min-width="180" />
          <el-table-column prop="price" label="单价" width="90" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="totalPrice" label="小计" width="100" />
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getOrderDetail, getOrderList } from '@/api/order'

const route = useRoute()
const tableData = ref([])
const detailVisible = ref(false)
const detailData = ref(null)
const detailItems = ref([])
const searchParams = reactive({
  orderStatus: null
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const pendingFreightConfirmCount = computed(() => tableData.value.filter(item => Number(item.orderStatus) === 7).length)
const pendingCollectionConfirmCount = computed(() => tableData.value.filter(item => Number(item.orderStatus) === 8).length)
const pendingShipmentCount = computed(() => tableData.value.filter(item => Number(item.orderStatus) === 1).length)
const pendingRefundCount = computed(() => tableData.value.filter(item => Number(item.orderStatus) === 5).length)

const priorityTabs = computed(() => [
  { label: '待确认运费', value: 7, count: pendingFreightConfirmCount.value, note: '影响买家继续付款' },
  { label: '待确认收款', value: 8, count: pendingCollectionConfirmCount.value, note: '对公凭证待审核' },
  { label: '待发货', value: 1, count: pendingShipmentCount.value, note: '已付款待履约' },
  { label: '退款中', value: 5, count: pendingRefundCount.value, note: '售后需响应' }
])

const statusTabs = [
  { label: '全部订单', value: null },
  { label: '待支付', value: 0 },
  { label: '待发货', value: 1 },
  { label: '待收货', value: 2 },
  { label: '待确认运费', value: 7 },
  { label: '待确认收款', value: 8 },
  { label: '退款中', value: 5 }
]

const getOrderStatusText = (status) => ({
  0: '待支付',
  1: '待发货',
  2: '待收货',
  3: '已完成',
  4: '已取消',
  5: '退款中',
  6: '已退款',
  7: '待确认运费',
  8: '待确认收款'
}[status] || '未知')

const getOrderTagType = (status) => ({
  0: 'warning',
  1: '',
  2: 'info',
  3: 'success',
  4: 'info',
  5: 'danger',
  6: 'danger',
  7: 'warning',
  8: 'warning'
}[status] || 'info')

const getPayTypeText = (value) => ({ 1: '微信支付', 2: '支付宝', 3: '对公转账' }[value] || '-')
const getPayStatusText = (value) => ({ 0: '待支付', 1: '支付中', 2: '已支付', 3: '已关闭', 4: '支付失败', 5: '待审核', 6: '已拒绝' }[value] || '-')
const getPublicTransferStateText = (row) => {
  if (Number(row?.payType) !== 3) return '-'
  if (Number(row?.payStatus) === 6) return '被拒绝可重传'
  if (Number(row?.orderStatus) === 8 || Number(row?.payStatus) === 5) return '审核中'
  if (!row?.payVoucherUrl) return '待提交凭证'
  return '-'
}

const applyRouteQuery = () => {
  const raw = route.query.orderStatus
  searchParams.orderStatus = raw === undefined ? null : Number(raw)
}

const loadData = async () => {
  const res = await getOrderList({
    page: pagination.page,
    size: pagination.size,
    ...searchParams
  })

  tableData.value = res.data?.records || []
  pagination.total = res.data?.total || 0
}

const handleSearch = () => {
  pagination.page = 1
  loadData().catch(() => {})
}

const setOrderStatus = (status) => {
  searchParams.orderStatus = status
  handleSearch()
}

const handleDetail = async (row) => {
  const res = await getOrderDetail(row.id)
  detailData.value = res.data || row
  detailItems.value = res.data?.items || res.data?.orderItems || row.items || []
  detailVisible.value = true
}

watch(() => route.query.orderStatus, () => {
  applyRouteQuery()
  handleSearch()
})

onMounted(() => {
  applyRouteQuery()
  loadData().catch(() => {})
})
</script>

<style scoped>
.priority-panel {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 12px;
}

.priority-card {
  padding: 14px 16px;
  text-align: left;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
}

.priority-card.active {
  border-color: #ffd6bf;
  background: var(--cd-primary-soft);
}

.priority-card span,
.priority-card strong,
.priority-card em {
  display: block;
}

.priority-card strong {
  margin: 8px 0;
  color: var(--cd-primary);
  font-size: 26px;
}

.priority-card em {
  color: var(--cd-muted);
  font-style: normal;
  font-size: 12px;
}

.toolbar {
  display: flex;
  gap: 12px;
  padding: 16px;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
  background: #fff;
  box-shadow: var(--cd-shadow);
}

.status-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.status-tab {
  padding: 8px 14px;
  color: var(--cd-text);
  border: 1px solid var(--cd-line);
  border-radius: 999px;
  background: #fff;
  cursor: pointer;
}

.status-tab.active {
  color: var(--cd-primary);
  border-color: #ffd6bf;
  background: var(--cd-primary-soft);
  font-weight: 700;
}

.order-table {
  margin-top: 16px;
}

.order-no,
.receiver {
  color: var(--cd-title);
  font-weight: 700;
}

.order-sub {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
}

.price {
  color: var(--cd-primary);
  font-weight: 800;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.drawer-section {
  margin-top: 20px;
}

.drawer-title {
  margin-bottom: 12px;
  font-weight: 600;
}
</style>

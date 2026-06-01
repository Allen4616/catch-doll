<template>
  <div class="goods-page">
    <div class="toolbar">
      <el-button type="primary" @click="$router.push('/goods/add')">新增商品</el-button>
      <el-select v-model="searchParams.status" clearable placeholder="商品状态" style="width: 140px" @change="handleSearch">
        <el-option label="待审核" :value="0" />
        <el-option label="已上架" :value="1" />
        <el-option label="已下架" :value="2" />
        <el-option label="已拒绝" :value="3" />
      </el-select>
    </div>

    <el-table :data="tableData" border class="goods-table">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="商品" min-width="280">
        <template #default="{ row }">
          <div class="goods-cell">
            <el-image class="goods-cover" :src="getFirstImage(row)" fit="cover">
              <template #error>
                <div class="goods-cover empty">无图</div>
              </template>
            </el-image>
            <div>
              <div class="goods-name">{{ row.goodsName || '未命名商品' }}</div>
              <div class="goods-sub">ID {{ row.id }} · {{ row.shopName || '平台商品' }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="商品类型" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.goodsType === 1">新机整机</el-tag>
          <el-tag v-else-if="row.goodsType === 2" type="info">配件</el-tag>
          <el-tag v-else type="warning">二手设备</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="价格" width="110">
        <template #default="{ row }">
          <span class="price">¥{{ row.price || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="90" />
      <el-table-column prop="sales" label="销量" width="90" />
      <el-table-column label="质量" width="120">
        <template #default="{ row }">
          <el-tag :type="validateGoodsQuality(row).blockingQualityItems.length ? 'danger' : 'success'">
            {{ validateGoodsQuality(row).score }}%
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="$router.push(`/goods/edit/${row.id}`)">编辑</el-button>
          <el-button type="info" link @click="handlePreviewQuality(row)">预览</el-button>
          <el-button v-if="row.status !== 1" type="success" link @click="handleStatusChange(row, 1)">上架</el-button>
          <el-button v-if="row.status === 1" type="warning" link @click="handleStatusChange(row, 2)">下架</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="qualityDialogVisible" title="发布质量检查" width="640px">
      <template v-if="activeQuality">
        <el-alert
          v-if="activeQuality.blockingQualityItems.length"
          type="error"
          show-icon
          :closable="false"
          title="存在阻断项，不能直接上架"
        />
        <el-alert v-else type="success" show-icon :closable="false" title="阻断项已通过，可继续上架" />
        <div class="dialog-section">
          <h4>阻断项</h4>
          <div v-if="!activeQuality.blockingQualityItems.length" class="empty-text">暂无阻断项</div>
          <div v-for="item in activeQuality.blockingQualityItems" :key="item.key" class="quality-row blocker">
            <el-tag type="danger">必须处理</el-tag>
            <span>{{ item.label }}：{{ item.message }}</span>
          </div>
        </div>
        <div class="dialog-section">
          <h4>风险项</h4>
          <div v-if="!activeQuality.riskQualityItems.length" class="empty-text">暂无风险项</div>
          <div v-for="item in activeQuality.riskQualityItems" :key="item.key" class="quality-row risk">
            <el-tag type="warning">风险项</el-tag>
            <span>{{ item.label }}：{{ item.message }}</span>
          </div>
        </div>
        <div class="dialog-preview">
          <div v-if="getFirstImage(activeGoods)" class="dialog-image" :style="{ backgroundImage: `url(${getFirstImage(activeGoods)})` }" />
          <div v-else class="dialog-image empty">待上传主图</div>
          <div>
            <strong>{{ activeGoods?.goodsName || '商品名称待完善' }}</strong>
            <p>¥{{ activeGoods?.price || 0 }} · 库存 {{ activeGoods?.stock || 0 }}</p>
            <p>{{ getFreightText(activeGoods) }}</p>
          </div>
        </div>
      </template>
      <template #footer>
        <el-button @click="qualityDialogVisible = false">关闭</el-button>
        <el-button v-if="activeQuality?.blockingQualityItems.length" type="primary" @click="goImproveGoods">去完善</el-button>
        <el-button v-else-if="pendingPublishStatus === 1" type="success" @click="confirmQualityPublish">确认上架</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { ElMessageBox } from 'element-plus/es/components/message-box/index.mjs'
import { deleteGoods, getGoodsList, updateGoodsStatus } from '@/api/goods'

const router = useRouter()
const tableData = ref([])
const qualityDialogVisible = ref(false)
const activeGoods = ref(null)
const pendingPublishStatus = ref(null)
const searchParams = reactive({
  status: 1
})
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const activeQuality = computed(() => (activeGoods.value ? validateGoodsQuality(activeGoods.value) : null))

const getImages = (row) =>
  String(row?.images || row?.coverImage || row?.imageUrl || '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)

const getFirstImage = (row) => getImages(row)[0] || ''

const getFreightText = (row) => {
  if (row?.freightType === 1) return '包邮'
  if (row?.freightType === 2) return row.freightDesc || '固定运费'
  if (row?.freightType === 3) return row.freightDesc || '运费待确认'
  return '运费待配置'
}

const validateGoodsQuality = (row) => {
  const blockingQualityItems = []
  const riskQualityItems = []

  if (!String(row.goodsName || '').trim()) blockingQualityItems.push({ key: 'name', label: '名称', message: '请填写商品名称。' })
  if (!row.categoryId && !row.categoryName) blockingQualityItems.push({ key: 'category', label: '分类', message: '请选择商品分类。' })
  if (Number(row.price || 0) <= 0) blockingQualityItems.push({ key: 'price', label: '价格', message: '售价必须大于 0。' })
  if (Number(row.stock || 0) <= 0) blockingQualityItems.push({ key: 'stock', label: '库存', message: '库存为 0 时不可上架。' })
  if (!getImages(row).length) blockingQualityItems.push({ key: 'image', label: '主图', message: '请至少配置 1 张商品主图。' })
  if (!row.freightType) riskQualityItems.push({ key: 'freight', label: '运费', message: '建议补充运费配置。' })
  if (String(row.goodsDesc || '').trim().length < 20) riskQualityItems.push({ key: 'desc', label: '描述', message: '商品描述偏短。' })
  if (!String(row.servicePromise || '').trim()) riskQualityItems.push({ key: 'service', label: '服务承诺', message: '建议补充服务承诺。' })
  if (!String(row.videoUrl || '').trim()) riskQualityItems.push({ key: 'video', label: '视频', message: '建议补充商品视频。' })

  return {
    blockingQualityItems,
    riskQualityItems,
    score: Math.max(0, 100 - blockingQualityItems.length * 18 - riskQualityItems.length * 7)
  }
}

const getStatusText = (status) => {
  const map = {
    0: '待审核',
    1: '已上架',
    2: '已下架',
    3: '已拒绝'
  }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'danger'
  }
  return map[status] || 'info'
}

const loadData = async () => {
  const res = await getGoodsList({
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

const handlePreviewQuality = (row) => {
  activeGoods.value = row
  pendingPublishStatus.value = null
  qualityDialogVisible.value = true
}

const handleStatusChange = async (row, status) => {
  if (status === 1) {
    const quality = validateGoodsQuality(row)
    activeGoods.value = row
    pendingPublishStatus.value = status
    if (quality.blockingQualityItems.length || quality.riskQualityItems.length) {
      qualityDialogVisible.value = true
      return
    }
  }

  await updateGoodsStatus({ id: row.id, status })
  ElMessage.success(status === 1 ? '上架成功' : '下架成功')
  loadData()
}

const confirmQualityPublish = async () => {
  if (!activeGoods.value) return
  await updateGoodsStatus({ id: activeGoods.value.id, status: 1 })
  ElMessage.success('上架成功')
  qualityDialogVisible.value = false
  pendingPublishStatus.value = null
  loadData()
}

const goImproveGoods = () => {
  if (!activeGoods.value) return
  router.push(`/goods/edit/${activeGoods.value.id}`)
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除商品“${row.goodsName}”吗？`, '删除确认', {
    type: 'warning'
  })
  await deleteGoods(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
  background: #fff;
  box-shadow: var(--cd-shadow);
}

.goods-table {
  margin-top: 16px;
}

.goods-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.goods-cover {
  width: 54px;
  height: 54px;
  flex: 0 0 auto;
  border-radius: 8px;
  background: var(--cd-primary-soft);
}

.goods-cover.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--cd-primary);
  font-size: 12px;
}

.goods-name {
  color: var(--cd-title);
  font-weight: 700;
  line-height: 1.4;
}

.goods-sub {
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

.dialog-section {
  margin-top: 16px;
}

.dialog-section h4 {
  margin: 0 0 8px;
  color: var(--cd-title);
}

.quality-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 8px 0;
  border-bottom: 1px solid var(--cd-line);
}

.empty-text {
  color: var(--cd-muted);
  font-size: 13px;
}

.dialog-preview {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding: 12px;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
}

.dialog-image {
  width: 96px;
  height: 96px;
  flex: 0 0 auto;
  border-radius: 8px;
  background-position: center;
  background-size: cover;
}

.dialog-image.empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--cd-muted);
  background: #f2f4f7;
  font-size: 12px;
}

.dialog-preview p {
  margin: 6px 0 0;
  color: var(--cd-muted);
}
</style>

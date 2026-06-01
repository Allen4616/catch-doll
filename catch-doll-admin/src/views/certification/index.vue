<template>
  <div class="cert-page">
    <section class="cert-hero">
      <div>
        <p class="eyebrow">商品认证</p>
        <h2>验机与审核任务台</h2>
        <p>把分配、验机、审核三个状态放到同一个处理视图，减少来回切换。</p>
      </div>
      <div class="status-grid">
        <button
          v-for="item in statusCards"
          :key="item.value"
          class="status-card"
          :class="{ active: searchParams.status === item.value }"
          type="button"
          @click="selectStatus(item.value)"
        >
          <span>{{ item.label }}</span>
          <strong>{{ item.count }}</strong>
        </button>
      </div>
    </section>

    <section class="impact-card">
      <div class="impact-title">影响范围</div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="影响位置">小程序商品详情、商家认证申请、商品平台已验标签</el-descriptions-item>
        <el-descriptions-item label="影响用户">买家、商家、验机师、平台审核员</el-descriptions-item>
        <el-descriptions-item label="生效规则">审核通过后商品详情会展示平台已验标签；拒绝后商家需重新补充资料</el-descriptions-item>
        <el-descriptions-item label="缓存提示">认证标签可能随商品详情缓存延迟刷新，审核后需复查商品页</el-descriptions-item>
        <el-descriptions-item label="风险提示">通过后商品详情会展示平台已验标签，拒绝后会影响商品信任背书</el-descriptions-item>
        <el-descriptions-item label="审计信息">最后修改、审核时间无接口数据时显示“暂无记录”</el-descriptions-item>
      </el-descriptions>
    </section>

    <el-card class="filter-card" shadow="never">
      <div class="toolbar">
        <el-select v-model="searchParams.status" clearable placeholder="认证状态" style="width: 180px" @change="handleSearch">
          <el-option label="待分配" :value="0" />
          <el-option label="待验机" :value="1" />
          <el-option label="待审核" :value="2" />
          <el-option label="已通过" :value="3" />
          <el-option label="已拒绝" :value="4" />
        </el-select>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table :data="tableData" border>
      <el-table-column label="申请单" min-width="220">
        <template #default="{ row }">
          <div class="apply-cell">
            <div class="apply-no">{{ row.applyNo || '-' }}</div>
            <div class="apply-meta">商品 {{ row.goodsId || '-' }} / 商家 {{ row.shopId || '-' }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="goodsId" label="商品ID" width="100" />
      <el-table-column prop="shopId" label="商家ID" width="100" />
      <el-table-column prop="certificationType" label="认证类型" width="140">
        <template #default="{ row }">
          <el-tag effect="plain">{{ getTypeText(row.certificationType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="appointTime" label="预约时间" width="180" />
      <el-table-column prop="createTime" label="申请时间" width="180" />
      <el-table-column label="前台位置" min-width="210">
        <template #default="{ row }">
          <div>{{ frontendLocation(row) }}</div>
          <div class="muted-text">小程序商品详情 / 商家认证申请</div>
        </template>
      </el-table-column>
      <el-table-column label="发布状态" width="120">
        <template #default="{ row }">
          <el-tag :type="Number(row.status) === 3 ? 'success' : 'info'">{{ publishState(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后修改" min-width="180">
        <template #default="{ row }">{{ auditText(row) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button v-if="row.status === 0" link type="warning" @click="openAssign(row)">分配</el-button>
          <el-button v-if="row.status === 2" link type="success" @click="handleAudit(row, true)">通过</el-button>
          <el-button v-if="row.status === 2" link type="danger" @click="handleAudit(row, false)">拒绝</el-button>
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

    <el-drawer v-model="detailVisible" title="认证详情" size="660px">
      <div v-if="detailData" class="drawer-content">
        <div class="drawer-summary">
          <div>
            <span>申请单号</span>
            <strong>{{ detailData.applyNo || '-' }}</strong>
          </div>
          <el-tag :type="getStatusType(detailData.status)" size="large">
            {{ getStatusText(detailData.status) }}
          </el-tag>
        </div>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="认证类型">{{ getTypeText(detailData.certificationType) }}</el-descriptions-item>
          <el-descriptions-item label="验机视频">{{ detailData.inspectionVideoUrl || '-' }}</el-descriptions-item>
          <el-descriptions-item label="验机要求">{{ detailData.inspectionRequirements || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核备注">{{ detailData.auditRemark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <div class="drawer-section">
        <div class="drawer-title">最新验机报告</div>
        <el-descriptions v-if="reportData" :column="1" border>
          <el-descriptions-item label="报告编号">{{ reportData.reportNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="验机结论">{{ getInspectionResultText(reportData.inspectionResult) }}</el-descriptions-item>
          <el-descriptions-item label="报告内容">{{ reportData.reportContent || '-' }}</el-descriptions-item>
          <el-descriptions-item label="建议">{{ reportData.suggestion || '-' }}</el-descriptions-item>
        </el-descriptions>
        <el-empty v-else description="暂无验机报告" />
      </div>
    </el-drawer>

    <el-dialog v-model="assignVisible" title="分配验机师" width="420px">
      <el-form label-width="90px">
        <el-form-item label="验机师ID">
          <el-input v-model="assignForm.inspectorId" placeholder="输入验机师用户ID" />
        </el-form-item>
        <el-form-item label="预约时间">
          <el-date-picker
            v-model="assignForm.appointTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择预约时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="assignForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { ElMessageBox } from 'element-plus/es/components/message-box/index.mjs'
import { assignCertification, auditCertification, getCertificationDetail, getCertificationList, getInspectionReportDetail } from '@/api/certification'

const tableData = ref([])
const detailVisible = ref(false)
const detailData = ref(null)
const reportData = ref(null)
const assignVisible = ref(false)
const currentRow = ref(null)

const searchParams = reactive({ status: null })
const pagination = reactive({ page: 1, size: 10, total: 0 })
const assignForm = reactive({ inspectorId: '', appointTime: '', remark: '' })

const getStatusText = (status) => ({ 0: '待分配', 1: '待验机', 2: '待审核', 3: '已通过', 4: '已拒绝' }[status] || '未知')
const getStatusType = (status) => ({ 0: 'warning', 1: '', 2: 'info', 3: 'success', 4: 'danger' }[status] || 'info')
const getTypeText = (type) => ({ 1: '线上视频认证', 2: '线下实物认证' }[type] || '-')
const getInspectionResultText = (value) => ({ 1: '通过', 2: '不通过', 3: '建议复检' }[value] || '-')
const frontendLocation = (row) => Number(row.status) === 3 ? '小程序商品详情平台已验标签' : '商家认证申请进度'
const publishState = (row) => Number(row.status) === 3 ? '已展示' : '未展示'
const auditText = (row) => row.auditTime || row.updateTime || row.appointTime || row.createTime || '暂无记录'

const statusCards = computed(() => [
  { value: 0, label: '待分配', count: countByStatus(0) },
  { value: 1, label: '待验机', count: countByStatus(1) },
  { value: 2, label: '待审核', count: countByStatus(2) },
  { value: 3, label: '已通过', count: countByStatus(3) }
])

const countByStatus = (status) => tableData.value.filter((item) => Number(item.status) === status).length

const selectStatus = (status) => {
  searchParams.status = searchParams.status === status ? null : status
  handleSearch()
}

const loadData = async () => {
  const res = await getCertificationList({
    page: pagination.page,
    size: pagination.size,
    ...searchParams
  })
  tableData.value = res.data?.records || []
  pagination.total = Number(res.data?.total || 0)
}

const handleSearch = () => {
  pagination.page = 1
  loadData().catch(() => {})
}

const handleDetail = async (row) => {
  const [detailRes, reportRes] = await Promise.allSettled([
    getCertificationDetail(row.id),
    getInspectionReportDetail(row.id)
  ])
  detailData.value = detailRes.status === 'fulfilled' ? detailRes.value.data : row
  reportData.value = reportRes.status === 'fulfilled' ? reportRes.value.data : null
  detailVisible.value = true
}

const openAssign = (row) => {
  currentRow.value = row
  assignForm.inspectorId = ''
  assignForm.appointTime = ''
  assignForm.remark = ''
  assignVisible.value = true
}

const submitAssign = async () => {
  if (!currentRow.value) return
  await assignCertification(currentRow.value.id, {
    inspectorId: Number(assignForm.inspectorId),
    appointTime: assignForm.appointTime,
    remark: assignForm.remark
  })
  ElMessage.success('分配成功')
  assignVisible.value = false
  loadData().catch(() => {})
}

const handleAudit = async (row, approved) => {
  await ElMessageBox.confirm(
    approved
      ? `通过后商品详情会展示平台已验标签，买家会看到该商品已完成平台认证。确认通过“${row.applyNo || row.id}”吗？`
      : `拒绝后商家认证申请会进入已拒绝状态，需要重新补充资料或重新申请。确认拒绝“${row.applyNo || row.id}”吗？`,
    approved ? '通过认证影响确认' : '拒绝认证影响确认',
    { type: approved ? 'success' : 'warning' }
  )
  await auditCertification(row.id, {
    approved,
    remark: approved ? '审核通过' : '审核拒绝',
    certificationLabel: approved ? '平台已验' : ''
  })
  ElMessage.success(approved ? '已通过' : '已拒绝')
  loadData().catch(() => {})
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.cert-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cert-hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 520px);
  gap: 20px;
  align-items: stretch;
  padding: 24px;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: var(--cd-radius);
  box-shadow: var(--cd-shadow);
}

.eyebrow {
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.cert-hero h2 {
  margin: 8px 0;
  color: var(--cd-title);
  font-size: 24px;
}

.cert-hero p {
  color: var(--cd-muted);
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}

.status-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  justify-content: center;
  min-height: 88px;
  padding: 14px;
  color: var(--cd-text);
  text-align: left;
  cursor: pointer;
  background: #fafafa;
  border: 1px solid var(--cd-line);
  border-radius: var(--cd-radius);
}

.status-card.active {
  color: var(--cd-primary);
  background: var(--cd-primary-soft);
  border-color: #ffd7c2;
}

.status-card span {
  font-size: 13px;
}

.status-card strong {
  color: var(--cd-title);
  font-size: 26px;
}

.filter-card,
.table-card {
  border: 0;
}

.impact-card {
  padding: 18px 20px;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: var(--cd-radius);
  box-shadow: var(--cd-shadow);
}

.impact-title {
  margin-bottom: 12px;
  color: var(--cd-title);
  font-size: 16px;
  font-weight: 800;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.muted-text {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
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

.drawer-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px;
  background: #fff8f3;
  border: 1px solid #ffd7c2;
  border-radius: var(--cd-radius);
}

.drawer-summary span {
  display: block;
  margin-bottom: 6px;
  color: var(--cd-muted);
  font-size: 13px;
}

.drawer-summary strong {
  color: var(--cd-title);
  font-size: 18px;
}

.drawer-section {
  margin-top: 20px;
}

.drawer-title {
  margin-bottom: 12px;
  color: var(--cd-title);
  font-weight: 600;
}

@media (max-width: 1100px) {
  .cert-hero {
    grid-template-columns: 1fr;
  }
}
</style>

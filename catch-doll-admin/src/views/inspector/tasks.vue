<template>
  <div class="inspection-page">
    <section class="page-hero">
      <div>
        <p class="eyebrow">验机任务台</p>
        <h2>按优先级处理预约与报告</h2>
        <p class="hero-note">待接单、已预约、验机中和待提交报告集中展示，减少验机师来回筛选。</p>
      </div>
      <el-button type="primary" @click="loadData">刷新任务</el-button>
    </section>

    <section class="summary-grid">
      <button
        v-for="item in summaryCards"
        :key="item.status"
        class="summary-card"
        :class="{ active: query.taskStatus === item.status }"
        type="button"
        @click="setStatus(item.status)"
      >
        <span class="summary-label">{{ item.label }}</span>
        <strong>{{ item.count }}</strong>
        <span class="summary-note">{{ item.note }}</span>
      </button>
    </section>

    <el-card shadow="never" class="filter-card">
      <el-form inline>
        <el-form-item label="状态筛选">
          <el-select v-model="query.taskStatus" clearable style="width: 180px" @change="loadData">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button @click="setStatus(undefined)">全部任务</el-button></el-form-item>
      </el-form>
    </el-card>

    <el-table :data="tableData" border class="task-table" row-class-name="task-row">
      <el-table-column prop="id" label="任务ID" width="90" />
      <el-table-column label="任务信息" min-width="190">
        <template #default="{ row }">
          <div class="task-title">申请 #{{ row.applyId }}</div>
          <div class="task-sub">商品 #{{ row.goodsId }}</div>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="150">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.taskStatus)" effect="light">
            {{ statusText[row.taskStatus] || '-' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="预约与联系人" min-width="240">
        <template #default="{ row }">
          <div class="strong-text">{{ row.planTime || '待预约' }}</div>
          <div class="task-sub">{{ row.contactName || '-' }} {{ row.contactPhone || '' }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="验机地址" min-width="220" show-overflow-tooltip />
      <el-table-column label="下一步操作" width="280" fixed="right">
        <template #default="{ row }">
          <div class="action-cell">
            <el-button v-if="row.taskStatus === 0" type="primary" @click="accept(row)">立即接单</el-button>
            <el-button v-if="row.taskStatus === 1" type="primary" plain @click="openSchedule(row)">预约验机</el-button>
            <el-button v-if="row.taskStatus === 1 || row.taskStatus === 2" type="warning" plain @click="start(row)">开始验机</el-button>
            <el-button v-if="row.taskStatus === 2 || row.taskStatus === 3" type="success" @click="openReport(row)">提交报告</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="scheduleVisible" title="预约验机" width="420px">
      <el-date-picker
        v-model="planTime"
        type="datetime"
        value-format="YYYY-MM-DDTHH:mm:ss"
        placeholder="选择预约时间"
        style="width: 100%"
      />
      <template #footer>
        <el-button @click="scheduleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSchedule">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reportVisible" title="提交验机报告" width="560px">
      <el-form :model="reportForm" label-width="90px">
        <el-form-item label="验机结论">
          <el-select v-model="reportForm.inspectionResult" style="width: 100%">
            <el-option label="通过" value="PASS" />
            <el-option label="不通过" value="FAIL" />
            <el-option label="需复核" value="RECHECK" />
          </el-select>
        </el-form-item>
        <el-form-item label="报告内容"><el-input v-model="reportForm.reportContent" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="图片地址"><el-input v-model="reportForm.reportImages" placeholder="多个地址用英文逗号分隔" /></el-form-item>
        <el-form-item label="视频地址"><el-input v-model="reportForm.reportVideoUrl" /></el-form-item>
        <el-form-item label="建议"><el-input v-model="reportForm.suggestion" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReport">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import {
  acceptInspectionTask,
  createInspectionReport,
  getInspectionTaskList,
  scheduleInspectionTask,
  startInspectionTask
} from '@/api/inspection'

const tableData = ref([])
const query = reactive({ taskStatus: undefined })
const currentTask = ref(null)
const scheduleVisible = ref(false)
const reportVisible = ref(false)
const planTime = ref('')
const reportForm = reactive({
  taskId: null,
  inspectionResult: 'PASS',
  reportContent: '',
  reportImages: '',
  reportVideoUrl: '',
  suggestion: ''
})

const statusText = {
  0: '待接单',
  1: '已接单',
  2: '已预约',
  3: '验机中',
  4: '已完成',
  5: '已取消'
}

const statusOptions = Object.entries(statusText).map(([value, label]) => ({ value: Number(value), label }))

const statusTag = (status) => ({
  0: 'warning',
  1: 'primary',
  2: 'warning',
  3: 'danger',
  4: 'success',
  5: 'info'
}[status] || 'info')

const countByStatus = (status) => tableData.value.filter(item => Number(item.taskStatus) === status).length

const summaryCards = computed(() => [
  { label: '待接单', status: 0, count: countByStatus(0), note: '优先响应' },
  { label: '已预约', status: 2, count: countByStatus(2), note: '按时间到场' },
  { label: '验机中', status: 3, count: countByStatus(3), note: '处理中' },
  { label: '待提交报告', status: 3, count: countByStatus(3), note: '完成后提交' }
])

const setStatus = (status) => {
  query.taskStatus = status
  loadData()
}

const loadData = async () => {
  const params = { page: 1, size: 100 }
  if (query.taskStatus !== undefined && query.taskStatus !== '') {
    params.taskStatus = query.taskStatus
  }
  const res = await getInspectionTaskList(params)
  tableData.value = res.data?.records || []
}

const accept = async (row) => {
  await acceptInspectionTask(row.id)
  ElMessage.success('已接单')
  loadData()
}

const openSchedule = (row) => {
  currentTask.value = row
  planTime.value = row.planTime || ''
  scheduleVisible.value = true
}

const submitSchedule = async () => {
  await scheduleInspectionTask(currentTask.value.id, planTime.value)
  ElMessage.success('已预约')
  scheduleVisible.value = false
  loadData()
}

const start = async (row) => {
  await startInspectionTask(row.id)
  ElMessage.success('已开始验机')
  loadData()
}

const openReport = (row) => {
  currentTask.value = row
  reportForm.taskId = row.id
  reportForm.inspectionResult = 'PASS'
  reportForm.reportContent = ''
  reportForm.reportImages = ''
  reportForm.reportVideoUrl = ''
  reportForm.suggestion = ''
  reportVisible.value = true
}

const submitReport = async () => {
  await createInspectionReport(reportForm)
  ElMessage.success('报告已提交')
  reportVisible.value = false
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.inspection-page {
  min-width: 0;
}

.page-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 22px 24px;
  margin-bottom: 18px;
  border: 1px solid #ffe2d4;
  border-radius: 8px;
  background: linear-gradient(135deg, #fff7f2 0%, #ffffff 68%);
}

.eyebrow {
  margin-bottom: 6px;
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.page-hero h2 {
  margin: 0 0 8px;
  color: var(--cd-title);
  font-size: 22px;
}

.hero-note,
.task-sub {
  color: var(--cd-muted);
  font-size: 13px;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.summary-card {
  padding: 16px;
  text-align: left;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
  cursor: pointer;
}

.summary-card.active {
  border-color: var(--cd-primary);
  box-shadow: 0 8px 24px rgba(255, 90, 31, 0.14);
}

.summary-card strong {
  display: block;
  margin: 8px 0;
  color: var(--cd-title);
  font-size: 28px;
}

.summary-label {
  color: var(--cd-text);
  font-weight: 700;
}

.summary-note {
  color: var(--cd-muted);
  font-size: 12px;
}

.filter-card {
  margin-bottom: 16px;
}

.filter-card :deep(.el-form-item) {
  margin-bottom: 0;
}

.task-title,
.strong-text {
  color: var(--cd-title);
  font-weight: 700;
}

.action-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.action-cell .el-button {
  margin-left: 0;
}

@media (max-width: 1200px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>

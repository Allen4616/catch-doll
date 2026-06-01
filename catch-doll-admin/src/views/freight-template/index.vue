<template>
  <div class="freight-page">
    <section class="page-head">
      <div>
        <p>运费模板</p>
        <h2>按计费方式、适用范围和启用状态查看规则</h2>
      </div>
      <el-button type="primary" @click="openCreate">新建模板</el-button>
    </section>

    <section class="impact-card">
      <div class="impact-title">影响范围</div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="影响位置">小程序确认订单、商品详情运费说明、商家确认运费流程</el-descriptions-item>
        <el-descriptions-item label="影响用户">买家、商家运营、客服</el-descriptions-item>
        <el-descriptions-item label="生效规则">启用后可被商品运费配置引用；禁用或删除会影响后续订单运费计算</el-descriptions-item>
        <el-descriptions-item label="缓存提示">小程序端可能存在短时缓存，建议修改后检查确认订单页展示</el-descriptions-item>
        <el-descriptions-item label="风险提示">删除后使用该模板的商品和订单运费规则会受影响</el-descriptions-item>
        <el-descriptions-item label="审计信息">最后修改无接口数据时显示“暂无记录”</el-descriptions-item>
      </el-descriptions>
    </section>

    <el-table :data="tableData" border>
      <el-table-column label="模板摘要" min-width="260">
        <template #default="{ row }">
          <div class="template-name">{{ row.templateName }}</div>
          <div class="muted-text">归属 #{{ row.ownerId || '-' }} · {{ row.remark || '暂无备注' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="计费方式" width="140">
        <template #default="{ row }">
          <el-tag type="warning">{{ getChargeModeText(row.chargeMode) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="适用范围" width="120">
        <template #default="{ row }">
          {{ row.templateScope === 2 ? '公共' : '私有' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="前台位置" min-width="220">
        <template #default="{ row }">
          <div>{{ frontendLocation(row) }}</div>
          <div class="muted-text">商品详情运费说明 / 确认订单运费计算</div>
        </template>
      </el-table-column>
      <el-table-column label="发布状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ publishState(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后修改" min-width="180">
        <template #default="{ row }">{{ auditText(row) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="warning" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-drawer v-model="detailVisible" title="模板详情" size="680px">
      <el-descriptions v-if="detailData" :column="1" border>
        <el-descriptions-item label="模板名称">{{ detailData.templateName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计费方式">{{ getChargeModeText(detailData.chargeMode) }}</el-descriptions-item>
        <el-descriptions-item label="范围">{{ detailData.templateScope === 2 ? '公共' : '私有' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div class="drawer-section">
        <div class="drawer-title">规则列表</div>
        <el-table :data="ruleData" size="small" border>
          <el-table-column prop="regionName" label="地区" min-width="140" />
          <el-table-column prop="firstUnit" label="首量" width="90" />
          <el-table-column prop="firstAmount" label="首费" width="90" />
          <el-table-column prop="additionalUnit" label="续量" width="90" />
          <el-table-column prop="additionalAmount" label="续费" width="90" />
        </el-table>
      </div>
    </el-drawer>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑模板' : '新建模板'" width="420px">
      <el-alert
        class="dialog-impact"
        title="修改运费模板会影响商品详情运费说明、小程序确认订单金额和商家确认运费流程。"
        type="warning"
        show-icon
        :closable="false"
      />
      <el-form label-width="90px">
        <el-form-item label="模板名称">
          <el-input v-model="form.templateName" />
        </el-form-item>
        <el-form-item label="计费方式">
          <el-select v-model="form.chargeMode" style="width: 100%">
            <el-option label="按件" :value="1" />
            <el-option label="按重量" :value="2" />
            <el-option label="按体积" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="模板范围">
          <el-select v-model="form.templateScope" style="width: 100%">
            <el-option label="私有" :value="1" />
            <el-option label="公共" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { ElMessageBox } from 'element-plus/es/components/message-box/index.mjs'
import { createFreightTemplate, deleteFreightTemplate, getFreightTemplateDetail, getFreightTemplateList, getFreightTemplateRules, updateFreightTemplate } from '@/api/freightTemplate'

const tableData = ref([])
const detailVisible = ref(false)
const detailData = ref(null)
const ruleData = ref([])
const dialogVisible = ref(false)

const form = reactive({
  id: null,
  templateName: '',
  chargeMode: 1,
  templateScope: 1,
  status: 1,
  remark: ''
})

const getChargeModeText = (value) => ({ 1: '按件', 2: '按重量', 3: '按体积' }[value] || '-')
const frontendLocation = (row) => row.templateScope === 2 ? '小程序确认订单公共运费模板' : '商家商品运费模板'
const publishState = (row) => row.status === 1 ? '已启用' : '已停用'
const auditText = (row) => row.updateTime || row.updatedAt || row.createTime || '暂无记录'

const resetForm = () => {
  form.id = null
  form.templateName = ''
  form.chargeMode = 1
  form.templateScope = 1
  form.status = 1
  form.remark = ''
}

const loadData = async () => {
  const res = await getFreightTemplateList({ page: 1, size: 100 })
  tableData.value = res.data?.records || []
}

const openCreate = () => {
  resetForm()
  dialogVisible.value = true
}

const openEdit = (row) => {
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDetail = async (row) => {
  const [detailRes, ruleRes] = await Promise.all([
    getFreightTemplateDetail(row.id),
    getFreightTemplateRules(row.id)
  ])
  detailData.value = detailRes.data || row
  ruleData.value = ruleRes.data || []
  detailVisible.value = true
}

const submitForm = async () => {
  const payload = { ...form }
  if (payload.id) {
    await updateFreightTemplate(payload)
  } else {
    await createFreightTemplate(payload)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData().catch(() => {})
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(
    `删除后使用该模板的商品和订单运费规则会受影响，“${row.templateName}”将不再可选。确认删除吗？`,
    '删除运费模板影响确认',
    { type: 'warning' }
  )
  await deleteFreightTemplate(row.id)
  ElMessage.success('删除成功')
  loadData().catch(() => {})
}

onMounted(() => {
  loadData().catch(() => {})
})
</script>

<style scoped>
.freight-page {
  min-width: 0;
}

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 22px;
  margin-bottom: 16px;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
}

.page-head p {
  margin-bottom: 6px;
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.page-head h2 {
  margin: 0;
  color: var(--cd-title);
  font-size: 20px;
}

.impact-card {
  padding: 18px 20px;
  margin-bottom: 16px;
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: 8px;
}

.impact-title {
  margin-bottom: 12px;
  color: var(--cd-title);
  font-size: 16px;
  font-weight: 800;
}

.template-name {
  color: var(--cd-title);
  font-weight: 700;
}

.muted-text {
  margin-top: 4px;
  color: var(--cd-muted);
  font-size: 12px;
}

.toolbar { display: flex; gap: 12px; }
.dialog-impact { margin-bottom: 16px; }
.drawer-section { margin-top: 20px; }
.drawer-title { margin-bottom: 12px; font-weight: 600; }
</style>

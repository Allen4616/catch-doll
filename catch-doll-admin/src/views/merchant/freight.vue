<template>
  <div class="freight-page">
    <section class="page-banner">
      <div>
        <p>履约设置</p>
        <h2>运费模板</h2>
        <span>按商品配送策略维护计费方式，让下单费用更清晰。</span>
      </div>
      <el-button type="primary" class="banner-action" @click="openCreate">新增模板</el-button>
    </section>

    <el-card class="table-card" shadow="never">
      <el-table :data="tableData" border>
      <el-table-column label="模板名称" min-width="220">
        <template #default="{ row }">
          <div class="template-cell">
            <div class="template-icon">运</div>
            <div>
              <div class="template-name">{{ row.templateName || '-' }}</div>
              <div class="template-meta">{{ row.remark || '暂无备注' }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="计费方式" width="120">
        <template #default="{ row }">
          <el-tag effect="plain">{{ getChargeModeText(row.chargeMode) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="180" />
      </el-table>
    </el-card>

    <el-dialog v-model="visible" title="新增运费模板" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="模板名称"><el-input v-model="form.templateName" /></el-form-item>
        <el-form-item label="计费方式">
          <el-select v-model="form.chargeMode" style="width: 100%">
            <el-option label="按件" :value="1" />
            <el-option label="按重量" :value="2" />
            <el-option label="按体积" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus/es/components/message/index.mjs'
import { createFreightTemplate, getFreightTemplateList } from '@/api/freightTemplate'
import { useMerchantShop } from './shared'

const { loadShop } = useMerchantShop()
const shopId = ref(null)
const tableData = ref([])
const visible = ref(false)
const form = reactive({ templateName: '', chargeMode: 1, status: 1, remark: '' })
const getChargeModeText = (mode) => ({ 1: '按件', 2: '按重量', 3: '按体积' }[mode] || '-')
const getStatusText = (status) => (status === 1 ? '启用' : '停用')

const loadData = async () => {
  const res = await getFreightTemplateList({ page: 1, size: 100, ownerId: shopId.value })
  tableData.value = res.data?.records || []
}

const openCreate = () => {
  form.templateName = ''
  form.chargeMode = 1
  form.status = 1
  form.remark = ''
  visible.value = true
}

const submit = async () => {
  await createFreightTemplate(form)
  ElMessage.success('已保存')
  visible.value = false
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
.freight-page {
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
  background: #fff;
  border: 1px solid var(--cd-line);
  border-radius: var(--cd-radius);
  box-shadow: var(--cd-shadow);
}

.page-banner p {
  margin-bottom: 8px;
  color: var(--cd-primary);
  font-size: 13px;
  font-weight: 700;
}

.page-banner h2 {
  margin: 0 0 8px;
  color: var(--cd-title);
  font-size: 24px;
}

.page-banner span {
  color: var(--cd-muted);
}

.banner-action {
  min-width: 104px;
}

.table-card {
  border: 0;
}

.template-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.template-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex: 0 0 40px;
  width: 40px;
  height: 40px;
  color: var(--cd-primary);
  font-weight: 700;
  background: var(--cd-primary-soft);
  border-radius: var(--cd-radius);
}

.template-name {
  color: var(--cd-title);
  font-weight: 600;
}

.template-meta {
  max-width: 360px;
  margin-top: 4px;
  overflow: hidden;
  color: var(--cd-muted);
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
